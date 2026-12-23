# 12-CI/CD 流水线方案

- **文档目的**：为 North30 ERP 设计提交门禁、主干校验、制品构建与交付发布四条流水线，明确触发条件、执行内容、仓库配置与落地顺序。
- **适用范围**：`erp-backend`（5 个 Maven 模块）、`erp-frontend`、`database/`、`deploy/`、GitHub 仓库配置。
- **文档状态**：方案讨论稿（未落地）。仓库当前无任何 CI 配置文件。
- **关联文档**：`11-Docker容器化与生产部署方案.md`（镜像构建与部署形态）、`05-API集成测试代码实施方案.md`（集成测试库与验收口径）、`AGENTS.md` 第 7 节（Git 规则）。

---

## 1. 现状

| 项 | 现状 |
|----|------|
| CI 配置 | 无。仓库内不存在 `.github/workflows`、`Jenkinsfile`、`.gitlab-ci.yml`、`.circleci`、`.drone.yml` |
| Git Hooks | `.git/hooks` 仅有示例文件，无自定义钩子 |
| 远端 | `git@github.com:north30-dev/north30-erp-project.git`（GitHub） |
| 分支模型 | `main` + `feature/*`，`main` 受保护，由项目负责人手动合并（`AGENTS.md` 7） |
| 后端测试 | 日常 `mvn test`；集成测试 `mvn test -Pit -pl erp-bootstrap -am`，需真实 PostgreSQL + Redis |
| 前端构建 | `pnpm build`（内含 `vue-tsc -b` 类型检查），包管理器 `pnpm@12.15.0`，Node 22 |
| 镜像 | 无 Dockerfile（见文档 11 的 P3） |

结论：CI/CD 完全缺失，所有校验目前依赖本地人工执行。

---

## 2. 目标与分层

四条流水线，职责单一，禁止合并成一个巨型 workflow。

| 层 | 流水线 | 触发条件 | 执行内容 | 是否阻塞合并 |
|----|--------|----------|----------|--------------|
| L1 提交门禁 | `backend-ci` | PR → `main`；push 到 `feature/*` | 单元测试 | 是 |
| L1 提交门禁 | `frontend-ci` | 同上（前端路径） | `pnpm build`（含类型检查） | 是 |
| L2 主干校验 | `backend-ci`（集成测试 job） | push 到 `main`；PR → `main` 时按需 | API 集成测试（双跑验幂等） | 是 |
| L3 制品构建 | `release` | push tag `v*`；`workflow_dispatch` | 构建后端/前端镜像推 GHCR | 否 |
| L4 交付发布 | `deliver` | `workflow_dispatch`（人工确认） | 产出离线交付包 / SSH 部署至自有环境 | 否 |

设计原则：

1. **质量门禁只跑在 PR 与 main**，`feature/*` 的 push 只跑轻量单测，避免为每次提交付集成测试的完整环境成本。
2. **同分支新提交取消旧执行**（`concurrency.cancel-in-progress`），防止排队积压。
3. **路径过滤**：只改前端不触发后端集成测试，反之亦然。
4. **流水线不负责合并**：不实现 auto-merge，与 `AGENTS.md` 7「由用户手动合并」一致。

---

## 3. 触发矩阵

| 变更内容 | backend 单测 | backend 集成测试 | frontend 构建 | 镜像 |
|----------|--------------|------------------|---------------|------|
| `feature/*` push（后端） | 执行 | 不执行 | 不执行 | 不构建 |
| `feature/*` push（前端） | 不执行 | 不执行 | 执行 | 不构建 |
| PR → `main` | 执行 | 执行 | 执行（若前端变更） | 不构建 |
| push → `main` | 执行 | 执行（双跑） | 执行（若前端变更） | 不构建 |
| tag `v*` | 不重复执行 | 不重复执行 | 不重复执行 | 构建并推送 |

> tag 触发的流水线默认信任 `main` 上已通过的校验，不重复跑测试；若需要「仅从已通过 CI 的 commit 打 tag」，通过 tag 保护或发布检查单约束。

---

## 4. 后端 CI

### 4.1 环境准备的两个特殊性

集成测试依赖真实中间件，不能纯 mock，因此需要 service container；但有两个坑必须处理：

1. **数据库名直接用 `erp_test_db`**。service container 的 `POSTGRES_USER` 为超级用户，`POSTGRES_DB` 设为 `erp_test_db` 后即可直接建表，**不要执行 `database/test/00_create_database.sql`**（该脚本是 `DROP DATABASE` + `CREATE DATABASE`，在 CI 中属多余动作，且会清掉同一 job 内已初始化的库）。
2. **Redis 需要密码 `root`**，与 `application-test.yml` 的 `${REDIS_PASSWORD:root}` 对齐。GitHub Actions 的 `services` 只支持 `options`（docker create 参数），**无法覆盖镜像启动命令**，因此 Redis 改用显式 `docker run` 启动，或改为无密码启动并用环境变量覆盖。本方案采用前者。

另有一条硬规则：**`-am` 不能省**。`mvn test -pl erp-bootstrap`（不带 `-am`）会从本地仓库解析已安装的旧 jar，表现为 `NoSuchMethodError` 或新改动静默不生效。CI 上无本地仓库缓存，必现。

### 4.2 workflow 骨架

```yaml
name: backend-ci
on:
  push:
    branches: [main, 'feature/**']
    paths:
      - 'erp-backend/**'
      - 'database/**'
      - '.github/workflows/backend-ci.yml'
  pull_request:
    branches: [main]
    paths:
      - 'erp-backend/**'
      - 'database/**'
      - '.github/workflows/backend-ci.yml'

permissions:
  contents: read

concurrency:
  group: backend-${{ github.ref }}
  cancel-in-progress: true

jobs:
  unit-test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: temurin
          cache: maven
      - name: 单元测试
        run: mvn -B test
        working-directory: erp-backend

  integration-test:
    runs-on: ubuntu-latest
    needs: unit-test
    if: github.event_name == 'pull_request' || github.ref == 'refs/heads/main'
    services:
      postgres:
        image: postgres:18-alpine
        env:
          POSTGRES_DB: erp_test_db
          POSTGRES_USER: erp_user
          POSTGRES_PASSWORD: erp_password
          TZ: Asia/Shanghai
          PGTZ: Asia/Shanghai
        ports: ['5432:5432']
        options: >-
          --health-cmd "pg_isready -U erp_user -d erp_test_db"
          --health-interval 10s
          --health-timeout 5s
          --health-retries 10
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: temurin
          cache: maven
      - name: 启动 Redis（带密码）
        run: docker run -d --name erp-redis -p 6379:6379 redis:8-alpine redis-server --requirepass root
      - name: 等待 Redis 就绪
        run: |
          for i in $(seq 1 30); do
            redis-cli -a root ping 2>/dev/null | grep -q PONG && exit 0
            sleep 2
          done
          echo "Redis 未就绪" && exit 1
      - name: 初始化测试库
        env:
          PGPASSWORD: erp_password
        run: |
          psql -h localhost -U erp_user -d erp_test_db -f database/init/00_schema.sql
          psql -h localhost -U erp_user -d erp_test_db -f database/init/01_seed.sql
      - name: API 集成测试（第一遍）
        run: mvn -B test -Pit -pl erp-bootstrap -am
        working-directory: erp-backend
      - name: API 集成测试（第二遍，验幂等）
        if: github.ref == 'refs/heads/main'
        run: mvn -B test -Pit -pl erp-bootstrap -am
        working-directory: erp-backend
```

### 4.3 说明

- **幂等双跑只在 `main` 执行**：PR 阶段跑一遍保证正确性，`main` 上跑第二遍落实「连续两遍全绿」的验收要求。
- **库初始化不挂 `/docker-entrypoint-initdb.d`**：`00_schema.sql` 是 DROP + CREATE 可重复执行脚本，显式在 step 中执行更可控，也能在失败时看到明确的 psql 输出。
- **菜单与 admin 账号由 `AdminInitializer` 启动时种入**，CI 不需要额外 SQL。
- **环境变量**：`application-test.yml` 已支持 `${DB_HOST:localhost}`、`${DB_PORT:5432}`、`${DB_NAME:erp_test_db}`、`${REDIS_*} `，CI 中保持默认值即可，无需注入。
- **不要 `mvn install -DskipTests` 预热**：会污染本地仓库语义，`-am` 已在 reactor 内解析依赖模块。

---

## 5. 前端 CI

```yaml
name: frontend-ci
on:
  push:
    branches: [main, 'feature/**']
    paths:
      - 'erp-frontend/**'
      - '.github/workflows/frontend-ci.yml'
  pull_request:
    branches: [main]
    paths:
      - 'erp-frontend/**'
      - '.github/workflows/frontend-ci.yml'

permissions:
  contents: read

concurrency:
  group: frontend-${{ github.ref }}
  cancel-in-progress: true

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: pnpm/action-setup@v4
        with:
          version: 12.15.0
      - uses: actions/setup-node@v4
        with:
          node-version: '22'
          cache: pnpm
          cache-dependency-path: erp-frontend/pnpm-lock.yaml
      - name: 安装依赖
        run: pnpm install --frozen-lockfile
        working-directory: erp-frontend
      - name: 类型检查与构建
        run: pnpm build
        working-directory: erp-frontend
```

要点：

- **`--frozen-lockfile` 必须加**：`pnpm` 默认会在 lock 与 `package.json` 不一致时静默更新 lock，CI 中必须让它直接失败，与项目「依赖必须显式声明、拒绝幽灵依赖」的约束一致。
- **`pnpm build` 已包含 `vue-tsc -b`**，类型错误会直接失败，无需额外 lint 步骤（仓库未配置 ESLint，不要在本方案中顺带引入）。
- **`version: 12.15.0` 与 `package.json` 的 `packageManager` 保持一致**，避免 CI 与本地 pnpm 版本漂移导致 lock 格式差异。

---

## 6. 制品构建（L3）

镜像构建依赖文档 11 的 P3（两个 Dockerfile）。仅在 tag 或手动触发时执行，产物推送 GHCR。

```yaml
name: release
on:
  push:
    tags: ['v*']
  workflow_dispatch:
    inputs:
      version:
        description: 镜像版本号（如 v1.0.0）
        required: true

permissions:
  contents: read
  packages: write

jobs:
  image:
    runs-on: ubuntu-latest
    strategy:
      matrix:
        include:
          - name: backend
            context: ./erp-backend
          - name: frontend
            context: ./erp-frontend
    steps:
      - uses: actions/checkout@v4
      - uses: docker/setup-buildx-action@v3
      - uses: docker/login-action@v3
        with:
          registry: ghcr.io
          username: ${{ github.actor }}
          password: ${{ secrets.GITHUB_TOKEN }}
      - uses: docker/build-push-action@v6
        with:
          context: ${{ matrix.context }}
          push: true
          tags: |
            ghcr.io/north30-dev/north30-erp-${{ matrix.name }}:${{ github.ref_name }}
            ghcr.io/north30-dev/north30-erp-${{ matrix.name }}:sha-${{ github.sha }}
          labels: |
            org.opencontainers.image.revision=${{ github.sha }}
            org.opencontainers.image.source=${{ github.server_url }}/${{ github.repository }}
          cache-from: type=gha
          cache-to: type=gha,mode=max
```

约束：

- **禁止 `latest`**：tag 固定为「版本号 + `sha-<commit>`」双标签，回滚时可直接按 sha 定位（对应文档 11 的 D2）。
- **`GITHUB_TOKEN` 足够推 GHCR**，不需要额外 PAT；`packages: write` 权限显式声明，其余默认收窄为只读。
- **镜像构建不跑测试**：测试已在 L1/L2 覆盖，重复执行只会拉长发布链路。

---

## 7. 交付发布（L4）

生产目标是客户内网单机 Compose（文档 11 形态 A），存在两种交付路径，二者不共用同一条流水线。

### 7.1 路径一：私有化离线交付（推荐，默认路径）

适用于客户内网、无法从 GitHub 拉镜像的场景。

流水线职责：产出交付包，不接触客户环境。

```bash
# 交付包内容示意
north30-erp-v1.0.0/
├── images/erp-backend-v1.0.0.tar      # docker save 产物
├── images/erp-frontend-v1.0.0.tar
├── docker-compose.app.yml
├── nginx.conf
├── database/init/*.sql                # 首次安装用
└── .env.example
```

现场步骤：`docker load` → 复制 `.env.example` 为 `.env` 并填值 → `docker compose up -d` → 执行上线检查单（文档 11 第 9 节）。

**建议**：`deliver` 用 `workflow_dispatch` 手动触发，产物以 Actions Artifact 形式挂出，不自动推送到任何客户环境。

### 7.2 路径二：自有服务器自动部署

仅用于自己的测试/演示环境，且必须满足：

- 使用 `workflow_dispatch` 手动触发，不做 push 自动部署；
- 生产机密钥存为 Environment Secret（绑定 Environment 并设人工审批），不放在仓库级 Secret；
- 部署动作只有 `docker compose pull` + `up -d` + 健康校验，**禁止在流水线里执行数据库脚本**（迁移由文档 11 的 D5 机制在应用启动时完成）；
- 部署失败自动回滚到上一个 sha 镜像。

```yaml
# 片段：仅示意结构，落地前需绑定 Environment 审批
- name: 部署
  uses: appleboy/ssh-action@v1
  with:
    host: ${{ secrets.DEPLOY_HOST }}
    username: ${{ secrets.DEPLOY_USER }}
    key: ${{ secrets.DEPLOY_SSH_KEY }}
    script: |
      cd /opt/north30-erp
      docker compose -f docker-compose.app.yml pull
      docker compose -f docker-compose.app.yml up -d
      docker compose -f docker-compose.app.yml ps
```

---

## 8. 仓库侧配置清单

CI 配置文件之外，仓库还需以下设置（均为 GitHub Settings 操作，不入库）：

| # | 配置项 | 位置 | 内容 |
|---|--------|------|------|
| 1 | 分支保护 | Settings → Branches → `main` | 禁止直接 push；要求 PR；Required checks 勾选 `backend-ci` / `frontend-ci`；要求分支为最新 |
| 2 | Actions 权限 | Settings → Actions → General | Workflow permissions 设为只读，发布 workflow 内单独声明 `packages: write` |
| 3 | Secret | Settings → Secrets and variables → Actions | 路径二才需要：`DEPLOY_HOST` / `DEPLOY_USER` / `DEPLOY_SSH_KEY` |
| 4 | Environment | Settings → Environments | 新建 `production`，配置人工审批 + 仅保护分支可部署 |
| 5 | 依赖更新 | Settings → Code security | 开启 Dependabot alerts；可对 Maven / pnpm 开启版本 PR（可选） |
| 6 | Actions 用量 | Settings → Billing | 私有仓库有月度额度，集成测试是最贵的一步，务必保留 path 过滤与 concurrency 取消 |

---

## 9. 与文档 11 的阶段对应

| 文档 11 阶段 | 本方案依赖关系 |
|--------------|----------------|
| P1 开发基础设施 | 无依赖，可并行 |
| P2 生产编排 | 无依赖，可并行 |
| P3 镜像构建（两个 Dockerfile） | **L3/L4 的前置条件**，Dockerfile 未落地前 `release` 不可用 |
| P4 备份脚本 | 无依赖 |
| P5 增量迁移（Flyway） | 无依赖；但 L4 路径二明确要求「流水线不执行 DDL」，依赖 D5 机制 |
| P6 CI/CD | 本方案主体 |

**建议实施顺序**：L1（单测 + 前端构建）→ L2（集成测试）→ P3 镜像 → L3 制品 → L4 交付。前两步收益最大且零依赖，可立即落地。

---

## 10. 待决事项

| # | 事项 | 选项 | 影响 |
|---|------|------|------|
| 1 | 集成测试是否在 `feature/*` push 也执行 | A：仅 PR/main（本方案默认）；B：所有分支 | B 会显著增加 Actions 用量与排队 |
| 2 | 是否开启 Dependabot 版本 PR | A：仅安全告警；B：同时开版本 PR | B 会持续产生依赖升级 PR，需要维护成本 |
| 3 | 前端是否需要独立部署流水线 | A：前端产物随交付包一并发布；B：单独 CDN/静态托管 | 取决于是否有多环境前端需求 |
| 4 | 是否引入代码质量扫描 | A：暂不引入；B：CodeQL | B 会增加流水线耗时，当前规模收益有限 |

---

## 11. 风险登记

| # | 风险 | 影响 | 应对 |
|---|------|------|------|
| 1 | 省略 `-am` | 依赖旧 jar，`NoSuchMethodError` 或改动不生效 | 集成测试命令固定为 `mvn -B test -Pit -pl erp-bootstrap -am` |
| 2 | Redis 无密码导致测试连不上 | 集成测试整体失败 | 显式 `docker run ... redis-server --requirepass root` |
| 3 | 执行 `database/test/00_create_database.sql` | 同一 job 内库被重建，初始化丢失 | CI 中禁止执行该脚本，库名直接用 `erp_test_db` |
| 4 | 测试数据累积污染 | 负向用例随机失败 | 沿用现有随机后缀 + `@AfterEach` 自清规范；必要时每次 job 重建库 |
| 5 | 镜像使用 `latest` | 无法回滚定位 | 双标签：版本号 + `sha-<commit>` |
| 6 | 在流水线中执行数据库 DDL | 生产数据被清空 | 交付路径明确禁止运维脚本进流水线 |
| 7 | Actions 额度耗尽 | PR 无法校验 | path 过滤 + concurrency 取消 + 集成测试仅 PR/main |
| 8 | `pnpm` 版本漂移 | lock 格式不一致、构建失败 | `pnpm/action-setup` 版本与 `packageManager` 字段锁定一致 |

---

## 12. 落地检查单

- [ ] `.github/workflows/backend-ci.yml`、`frontend-ci.yml`、`release.yml` 已提交
- [ ] `main` 分支保护已开启，Required checks 指定为两个 CI workflow
- [ ] PR 上能看到 backend 单测、集成测试、前端构建三个结果
- [ ] `main` push 后集成测试双跑均通过
- [ ] 打 `v*` tag 后 GHCR 上出现「版本号」与「sha」两个 tag
- [ ] Actions 权限为只读，仅 release workflow 声明 `packages: write`
- [ ] 交付包（私有化路径）可从 Artifact 下载并包含 compose、nginx.conf、镜像 tar、初始化 SQL、`.env.example`
- [ ] 仓库中不存在任何明文生产口令或部署密钥
