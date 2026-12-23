# 11-Docker 容器化与生产部署方案

- **文档目的**：明确本项目是否引入 Docker、引入到哪一层、生产环境长什么样，以及配置基线与落地顺序。
- **适用范围**：`erp-backend`（5 个 Maven 模块）、`erp-frontend`、`database/`、`deploy/`、`scripts/`。
- **文档状态**：方案讨论稿（未落地）。第 8 节遗留 4 个待决事项，拍板前不产生任何仓库代码改动。
- **前置依据**：`AGENTS.md` 第 8 节开发环境、`application-{dev|test|prod}.yml`、`database/init/00_schema.sql`、`docs/ERP系统开发技术选型.md`。

---

## 1. 结论摘要

1. **引入 Docker，但分层引入**：PostgreSQL 与 Redis 进容器，应用（后端 `mvn spring-boot:run`、前端 `pnpm dev`）保持本地进程，日常开发不容器化应用。
2. **生产形态按「单机 Compose」起步**，具备平滑升级到「应用/数据分离」的路径；当前阶段不引入 Kubernetes。
3. **Docker 本身不是上线瓶颈**，真正阻塞生产的两项是：`00_schema.sql` 为 DROP+CREATE 全量脚本（缺增量迁移机制）、附件为容器内本地路径（缺持久化/对象存储抽象）。这两项必须单独立项，不与容器化混在同一批改动里。
4. 配置层面已有良好基础：`application-prod.yml` 全环境变量、`/actuator/health` 已放行、`RequestContextUtil` 已支持 `X-Forwarded-For`，容器化不需要改动配置结构。

---

## 2. 现状盘点

| # | 项 | 现状 | 对容器化的影响 |
|---|----|------|----------------|
| 1 | Dockerfile | 后端、前端均无 | 需新建 |
| 2 | compose 文件 | 无 | 需新建 |
| 3 | `deploy/` | 空目录（README 已规划为部署配置） | 视为预留位置，直接使用 |
| 4 | `scripts/` | 空目录 | 放 `db-reset.sh`、`backup-db.sh` |
| 5 | 本机运行时 | PostgreSQL 18.7 原生 5432、Redis 8.0.5 原生 6379 | 端口冲突需决策（见第 8 节） |
| 6 | 历史容器 | `erp-postgres`（postgres:16-alpine）已停用约 2 个月 | 建议删除，不在其上续命（版本落后于本机 18.7） |
| 7 | 同机其他容器 | 存在多套 `smt-*` 容器（pg/redis/kafka/minio 等） | Compose 必须显式 `name:`，避免项目名冲突 |
| 8 | `application-dev.yml` | 数据源硬编码 `localhost:5432` | 若容器错开端口，需参数化（唯一需改的 dev 配置） |
| 9 | `application-prod.yml` | `${DB_HOST}` / `${REDIS_HOST}` / `${REDIS_PASSWORD}` 全环境变量 | 直接吃容器环境变量，无需改结构 |
| 10 | `application-test.yml` | 已支持 `${DB_HOST:localhost}` / `${DB_PORT:5432}`，Redis 用 db1 | 容器化测试库无需改配置 |
| 11 | 健康检查 | 已引入 `spring-boot-starter-actuator`，`SecurityConfig` 放行 `/actuator/health` | 可直接用于 compose `healthcheck` |
| 12 | 客户端 IP | `RequestContextUtil.resolveClientIp()` 优先取 `X-Forwarded-For` | 代码已就绪，但 Nginx 必须显式透传并防伪造 |
| 13 | 数据库版本管理 | 仅 `00_schema.sql`（DROP+CREATE）+ `01_seed.sql` | **缺增量迁移机制，生产升级不可用** |
| 14 | 附件存储 | `ERP_ATTACHMENT_STORE_PATH`，默认 `/tmp/erp-attachments` | 容器重建即丢失，**生产必须持久化** |

---

## 3. 范围边界

### 3.1 本次要做

- 开发/测试基础设施容器化：PostgreSQL + Redis 一份 compose，一条命令拉起。
- 生产部署编排：Nginx + 前端静态站 + 后端 API 容器 + 数据库 + Redis + 附件持久化。
- 镜像构建：后端多阶段 Maven → JRE，前端 pnpm 构建 → Nginx 托管。
- 配套脚本：库重置、库备份。

### 3.2 明确不做

| 不做项 | 原因 |
|--------|------|
| 日常开发把后端放进容器 | 破坏 IDE 断点调试与热重载，每次改动要走镜像层，净负担 |
| 前端开发态容器化 | Vite HMR 在容器内无收益，`pnpm dev` 保留 |
| Kubernetes / Helm | 模块化单体 + 单客户私有化场景，运维成本远大于收益 |
| 在容器里跑 Maven 单元测试 | 现有 `mvn test` 与本机环境已稳定，不引入第二套执行链 |
| 引入 Nacos/Sentinel/网关等微服务组件 | 属微服务阶段事项，与容器化无关 |

---

## 4. 生产形态选型

### 4.1 三种形态对比

| 形态 | 典型场景 | 组成 | 主要代价 |
|------|----------|------|----------|
| A. 单机 Compose | 客户内网私有化部署、几十人并发（MTO 离散制造最常见） | 1 台 8C16G 服务器：Nginx + 前端 + 后端 + PostgreSQL + Redis | 单点；发布与维护需要停机窗口 |
| B. 应用/数据分离 | 需要滚动发布、数据更保命 | 应用机跑容器（后端 1~2 副本 + 前端），PostgreSQL 独立机或云托管，Redis 独立，附件上 MinIO/S3 | 多一台机器与网络配置成本 |
| C. Kubernetes | 多租户 SaaS | 一整套集群编排 | 当前阶段纯负担 |

**结论**：以 A 为第一期目标，架构上不为 A 写死（应用无状态、配置全环境变量、附件路径可外置），需要时升级到 B 不触碰业务代码。

### 4.2 目标拓扑（形态 A/B 公共骨架）

```
                    ┌──────────────────────────┐
                    │        用户浏览器         │
                    └────────────┬─────────────┘
                                 │ 443 / 80
                    ┌────────────▼─────────────┐
                    │   Nginx（唯一对外入口）    │
                    │  TLS 终止 · 静态资源 · /api │
                    └───────┬──────────┬───────┘
                            │          │
              ┌─────────────▼──┐  ┌────▼─────────────┐
              │  前端构建产物   │  │  后端 API 容器    │
              │  (Vue dist)    │  │  erp-bootstrap    │
              └────────────────┘  └────┬─────────────┘
                                       │ 仅容器内网
                    ┌──────────────────┼──────────────────┐
              ┌─────▼──────┐    ┌──────▼─────┐    ┌───────▼──────┐
              │PostgreSQL 18│    │  Redis 8   │    │   附件存储    │
              │ erp_db      │    │ 限流 · 缓存 │    │ 卷 / 对象存储 │
              └─────────────┘    └────────────┘    └──────────────┘
```

关键约束：

- 对外只暴露 `80/443`；后端 8080、PG 5432、Redis 6379 均**不映射到主机端口**。
- 前端与 `/api` 同域，规避 CORS，也避免 JWT 跨域携带问题。
- 数据库备份、日志采集、监控进程独立于应用容器运行，不与被保护对象同生命周期。

---

## 5. 关键设计决策

### D1 分层边界

**决策**：基础设施（PG/Redis）容器化；应用在开发期本地运行，在部署期容器化。

**理由**：开发期容器化应用会让「改代码 → 编译 → 重建镜像 → 起容器」取代即时的 IDE 热加载，且与集成测试 `mvn test -Pit -pl erp-bootstrap -am` 的现有链路冲突。

**验收口径**：开发机只需 `docker compose up -d` + `mvn spring-boot:run` + `pnpm dev` 三条命令即可完成全栈联调。

### D2 镜像与版本

**决策**：镜像 tag 使用 `<版本号>-<git 短 sha>`，禁止 `latest`；私有 registry（Harbor 或内网 registry）托管。

**理由**：`latest` 无法回滚、无法确认线上到底跑的是哪次提交。

**验收口径**：任一生产容器可通过 `docker inspect` 反查出对应的 git 提交。

### D3 网络与端口

**决策**：单 bridge 网络 `erp-net`；仅 Nginx 映射主机 80/443；其余服务以 service name 互访（`postgres`、`redis`、`backend`）。

**理由**：数据库暴露到主机会被内网扫描；service name 互访使 compose 内地址与主机无关。

**验收口径**：主机上 `ss -lntp` 只看到 80/443（及 SSH）；容器内 `pg`/`redis` 无法从主机直连。

### D4 反向代理与客户端 IP

**决策**：Nginx 统一 `proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for`，并仅在反代层信任来源；后端保持现有 `RequestContextUtil.resolveClientIp()`。

**理由**：登录限流按 IP 计数（`LoginRateLimitStrategy`）。若不透传 XFF，所有请求都会被识别成 Nginx 的 IP，登录接口的 `login-rate-limit-per-minute=10` 会退化为「全站共享一个桶」，既是功能异常也是安全隐患。

**风险补充**：`X-Forwarded-For` 可被客户端伪造，若后端直接采信会绕过限流。生产必须保证只有 Nginx 能访问后端端口（compose 内网即可满足），并考虑在 Nginx 侧对入站 XFF 做覆盖而非追加。

**验收口径**：经反代登录时，审计日志 `operate_ip` 与限流日志记录的是真实客户端 IP。

### D5 数据库迁移机制（最高优先级缺口）

**决策**：引入增量迁移机制（推荐 Flyway），现有 `00_schema.sql` 整理为 `V1__baseline`，后续变更新增 `V2__`、`V3__`；`00_schema.sql` 仅保留「首次建库/测试库重建」用途。

**理由**：`00_schema.sql` 开头明确是 DROP + CREATE，可重复执行但**会清空数据**。生产升级时执行它等于删库。

**待定**：Flyway 与「编号 SQL + 手工流水线」二选一，见 8.3。

**验收口径**：从版本 N 升级到 N+1 的流程中，不存在任何 DROP TABLE / DROP DATABASE 语句作用于生产库。

### D6 备份与恢复

**决策**：每日 `pg_dump -Fc` + 保留 14/30 天 + 异地/对象存储留存；重要客户再开 WAL 归档做 PITR。Redis 不做业务级备份（缓存 + 限流计数，丢失不影响数据正确性）。

**理由**：单机形态下数据库是唯一不可再生资产；容器只是进程，重建成本为零。

**验收口径**：上线前完成一次「从备份恢复到空实例并成功启动应用」的演练，并记录恢复耗时。

### D7 附件持久化

**决策**：第一期用命名卷挂载 `ERP_ATTACHMENT_STORE_PATH`，并在部署约束中写明「后端固定单副本」；第二期抽象 `AttachmentStorage` 接口（本地实现 + S3/MinIO 实现），生产切对象存储。

**理由**：默认路径 `/tmp/erp-attachments` 在容器重建、镜像升级、节点迁移时必然丢失；多副本时各副本附件互不可见。

**验收口径**：容器 `down` 后重建，历史附件仍可下载；切换对象存储时不改业务调用方。

### D8 副本数与有状态点

**决策**：第一期后端固定 1 副本。

**理由**：JWT 无状态可以水平扩展，但当前有两处有状态点：`@Scheduled` 定时任务（多副本会重复执行）、本地附件目录。扩副本前必须先解决这两点（定时任务加 Redis 分布式锁或 ShedLock，附件外置）。

**验收口径**：部署文档明确写「单副本」并在扩容前完成上述前置条件。

### D9 配置与密钥

**决策**：`.env`（已被 `.gitignore` 的 `*.env` 规则排除）+ `.env.example` 入仓；生产密钥不写进镜像、不写进 compose 文件。

必填项：

| 变量 | 说明 |
|------|------|
| `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USERNAME` / `DB_PASSWORD` | `application-prod.yml` 已引用 |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` | `application-prod.yml` 已引用 |
| `ERP_JWT_SECRET` | 不少于 32 字节随机值，禁止使用默认值 |
| `ERP_ADMIN_USERNAME` / `ERP_ADMIN_PASSWORD` | 内置超管，首次启动生效 |
| `ERP_SYSTEM_ADMIN_USERNAME` / `ERP_SYSTEM_ADMIN_PASSWORD` | 系统管理员 |
| `ERP_ATTACHMENT_STORE_PATH` | 与卷挂载点一致 |

**验收口径**：`git log -p` 与镜像层中均检索不到任何生产口令明文。

### D10 时区

**决策**：容器 `TZ=Asia/Shanghai`、JVM `-Duser.timezone=Asia/Shanghai`、PostgreSQL `PGTZ=Asia/Shanghai` 三处同时设置。

**理由**：容器默认 UTC，而 `application.yml` 的 Jackson 时区与业务时间字段均按东八区设计；任一处缺失都会造成 `create_time` 偏移 8 小时，且此类问题排查成本极高。

**验收口径**：容器内执行 `date` 与数据库 `now()` 均返回东八区时间。

### D11 日志与健康检查

**决策**：容器日志启用轮转（`max-size=20m`、`max-file=5`）；`healthcheck` 调用 `/actuator/health`；`restart: unless-stopped`。

**理由**：日志不轮转会打满磁盘导致数据库不可写；healthcheck 配合 `depends_on: condition: service_healthy` 可避免后端先于数据库就绪而启动失败。

**验收口径**：人为 `docker kill` 后端容器后自动拉起，且日志目录大小稳定。

### D12 资源限制与 JVM

**决策**：容器设置内存上限，JVM 使用 `-XX:MaxRAMPercentage=70~75`，不写死 `-Xmx`。

**理由**：写死 `-Xmx` 在小规格机器上会浪费或 OOM；`MaxRAMPercentage` 跟随容器限额自适应。

**验收口径**：压测下容器无 OOMKilled，JVM 堆曲线稳定。

---

## 6. 配置基线（示意，未落地）

以下内容为方案示意，用于评审结构，不代表已写入仓库。

### 6.1 开发/测试基础设施 `deploy/docker-compose.infra.yml`

```yaml
name: north30-erp                 # 显式项目名，避免与同机 smt-* 容器冲突

services:
  postgres:
    image: postgres:18-alpine     # 对齐本机 18.7，避免跨大版本 dump 不可恢复
    environment:
      POSTGRES_DB: erp_db
      POSTGRES_USER: erp_user
      POSTGRES_PASSWORD: ${DB_PASSWORD}
      TZ: Asia/Shanghai
      PGTZ: Asia/Shanghai
    ports:
      - "15432:5432"              # 端口策略见 8.1
    volumes:
      - erp-pgdata:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U erp_user -d erp_db"]
      interval: 10s
      timeout: 5s
      retries: 5

  redis:
    image: redis:8-alpine
    command: ["redis-server", "--requirepass", "${REDIS_PASSWORD}", "--appendonly", "yes"]
    ports:
      - "16379:6379"
    volumes:
      - erp-redisdata:/data
    healthcheck:
      test: ["CMD-SHELL", "redis-cli -a ${REDIS_PASSWORD} ping | grep PONG"]
      interval: 10s
      timeout: 5s
      retries: 5

volumes:
  erp-pgdata:
  erp-redisdata:
```

> 注意：`/docker-entrypoint-initdb.d` 仅在数据卷为空的首次启动执行。因此建表不挂在初始化目录，统一由 `scripts/db-reset.sh` 显式执行（`database/init/00_schema.sql` 本身可重复执行）。

### 6.2 测试库初始化

复用现有脚本顺序，不新增 SQL 内容：

1. `database/init/00_schema.sql` 作用于 `erp_db`
2. `database/init/01_seed.sql` 作用于 `erp_db`
3. `database/test/00_create_database.sql` 建 `erp_test_db`
4. 步骤 1、2 再作用于 `erp_test_db`

菜单与 admin 账号由 `AdminInitializer` 启动时幂等种入，脚本不重复写入。

### 6.3 生产编排 `deploy/docker-compose.app.yml`

服务与职责：

| 服务 | 镜像来源 | 端口 | 依赖 |
|------|----------|------|------|
| `nginx` | 官方 `nginx:alpine` + 挂载前端产物与 `nginx.conf` | 80/443 | `backend` |
| `backend` | 自建 `erp-backend:<ver>-<sha>` | 不映射 | `postgres`、`redis`（service_healthy） |
| `postgres` | `postgres:18-alpine` | 不映射 | — |
| `redis` | `redis:8-alpine` | 不映射 | — |

### 6.4 Nginx 关键配置点

- `root` 指向前端产物目录，`try_files $uri $uri/ /index.html`（Vue Router history 模式必需）
- `location /api/ { proxy_pass http://backend:8080; }`，与 `vite.config.ts` 的 `/api` 代理行为一致，不做路径重写
- `proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for`、`X-Forwarded-Proto`、`Host`
- 上传接口 `client_max_body_size` 不小于 25MB（与 `spring.servlet.multipart.max-request-size` 对齐）
- 静态资源 `Cache-Control: public, max-age=31536000, immutable`（带 hash 文件名），`index.html` 不缓存

### 6.5 后端 `Dockerfile` 要点

- 多阶段：`maven:3.9-eclipse-temurin-21` 构建 → `eclipse-temurin:21-jre-alpine` 运行
- 先只拷贝各模块 `pom.xml` 执行 `mvn -B -q dependency:go-offline`，再拷贝源码，避免改代码打穿依赖层缓存
- 仅保留 `erp-bootstrap` 的 repackage 产物（唯一含 `spring-boot-maven-plugin` 的模块）
- 以非 root 用户运行，暴露 8080

### 6.6 前端 `Dockerfile` 要点

- `node:22-alpine` + corepack 启用 pnpm（与仓库 `pnpm-workspace.yaml`、`pnpm-lock.yaml` 对齐）
- 构建产物为纯静态，最终镜像基于 `nginx:alpine`，不保留 Node 运行时

### 6.7 生产 compose 环境变量

沿用 `application-prod.yml` 已声明的变量名，不新增配置项；`SPRING_PROFILES_ACTIVE=prod` 由 compose 注入。

---

## 7. 落地阶段与文件清单

| 阶段 | 交付物 | 验收 |
|------|--------|------|
| P1 开发基础设施 | `deploy/docker-compose.infra.yml`、`deploy/.env.example`、`scripts/db-reset.sh` | 本机停掉原生 PG/Redis 后，`mvn spring-boot:run` 与集成测试均通过 |
| P2 生产编排 | `deploy/docker-compose.app.yml`、`deploy/nginx.conf`、`deploy/.env.example`（生产项） | 内网单机完成一次全栈启动并用真实浏览器走通登录 |
| P3 镜像构建 | `erp-backend/Dockerfile`、`erp-frontend/Dockerfile`、`.dockerignore` | 镜像可重复构建，tag 含 git sha |
| P4 备份脚本 | `scripts/backup-db.sh` | 备份文件可成功恢复至空实例 |
| P5 增量迁移 | Flyway 或编号迁移脚本（独立排期，不与 P1-P4 同批） | 从 N 升级到 N+1 无 DROP 语句 |
| P6 CI | 构建并推送镜像至 registry | 推送产物可被生产 `docker compose pull` 拉取 |

依赖关系：P1 与 P2 相互独立；P5 可并行启动但不阻塞 P1-P4；P3 依赖 P2 的变量口径。

---

## 8. 待决事项

### 8.1 端口策略

| 选项 | 做法 | 影响 |
|------|------|------|
| A（推荐，共存） | 容器映射 `15432` / `16379` | 需将 `application-dev.yml` 数据源改为 `${DB_PORT:5432}` 形式，一次改动长期共存，本机原生服务可同时保留 |
| B（复用） | 容器占用 `5432` / `6379`，停用本机原生服务 | dev 配置零改动，但本机 PG/Redis 与容器只能二选一 |

生产侧无此问题：容器间走 service name，主机仅暴露 80/443。

### 8.2 现有数据处置

- 方案一（推荐）：新卷 + 重放 `00_schema.sql` + `01_seed.sql`，admin 由启动初始化器种入，顺带验证脚本可执行性。
- 方案二：`pg_dump -Fc` 导出后恢复；注意源为 18.7，目标镜像必须同为 18.x，否则无法恢复。

### 8.3 迁移工具选型

| 选项 | 优点 | 缺点 |
|------|------|------|
| Flyway | 启动时自动校验、有 `flyway_schema_history`、与 Boot 4 原生兼容 | 需把现有全量脚本整理为 baseline，一次性成本 |
| 编号 SQL + 手工流水线 | 零依赖、完全可控 | 依赖人工纪律，易漏执行、无校验和 |

### 8.4 生产 PostgreSQL 是否容器化

| 选项 | 适用 |
|------|------|
| 容器托管 PG（同机） | 部署简单、环境一致；需可靠备份 + 单点接受 |
| 宿主机直装 PG / 云托管 | 数据更保命、升级路径清晰；多一份环境差异 |

---

## 9. 上线检查单

上线前逐项确认，任一项未通过不得发布：

- [ ] `ERP_JWT_SECRET` 已替换为不少于 32 字节的随机值
- [ ] `ERP_ADMIN_PASSWORD`、`ERP_SYSTEM_ADMIN_PASSWORD` 已替换默认值，且首登已改密
- [ ] 生产库已执行迁移机制，未执行过 `00_schema.sql`
- [ ] 数据库已配置每日备份，并完成一次恢复演练
- [ ] 附件目录已挂载持久化卷，部署文档已声明后端单副本
- [ ] Nginx 已透传 `X-Forwarded-For`，且后端端口未暴露到主机
- [ ] 三处时区均已设置为 `Asia/Shanghai`
- [ ] `application-prod.yml` 的 `springdoc` 已关闭（默认已关）
- [ ] 容器日志轮转已生效
- [ ] 仅 80/443 对主机及内网开放
- [ ] 镜像 tag 携带 git sha，可回滚到上一版本
- [ ] 健康检查 `depends_on: service_healthy` 生效，冷启动无惊群失败

---

## 10. 风险登记

| # | 风险 | 影响 | 应对 |
|---|------|------|------|
| 1 | 生产执行全量 DDL 脚本 | 数据清空 | D5，迁移机制落地前禁止生产执行 `00_schema.sql` |
| 2 | 附件存于容器内 | 升级/重建丢文件 | D7，命名卷 + 单副本，二期对象存储 |
| 3 | XFF 未透传或被伪造 | 限流失效 / 可被绕过 | D4，仅反代可达后端 + Nginx 覆盖入站 XFF |
| 4 | 多副本启用定时任务 | 任务重复执行 | D8，扩容前加分布式锁 |
| 5 | 日志无限增长 | 磁盘打满导致数据库不可写 | D11，日志轮转 |
| 6 | 镜像使用 `latest` | 无法回滚定位 | D2，tag 带 git sha |
| 7 | 时区不一致 | 业务时间偏移 8 小时 | D10，三处统一设置 |
| 8 | 与本机其他容器端口/项目名冲突 | 启动失败或误操作 | 显式 `name:` + 端口与 `smt-*` 错开 |

---

## 11. 附：常用命令速查（落地后生效）

```bash
# 开发基础设施
docker compose -f deploy/docker-compose.infra.yml up -d
docker compose -f deploy/docker-compose.infra.yml ps

# 库重置（重建 erp_db 与 erp_test_db）
bash scripts/db-reset.sh

# 生产发布
docker compose -f deploy/docker-compose.app.yml pull
docker compose -f deploy/docker-compose.app.yml up -d
docker compose -f deploy/docker-compose.app.yml ps
```

> 数据库重建后必须重启后端进程；admin 账号、菜单树、内置角色由 `AdminInitializer` 自动幂等种入，无需手工执行种子数据。
