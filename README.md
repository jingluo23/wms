# 智能仓储 WMS 系统 + 仓储多 AI Agent

一套前后端分离、完整落地的智能仓储管理系统：Spring Boot 实现仓库「人、货、场、单」全流程业务，FastAPI + LangChain 构建「1 位调度主管 + 4 位领域专家」的仓储多 Agent 团队，用户用一句中文即可查库存、看单据、做预警分析、代建出入库单草稿。三端共享同一个 MySQL 数据库与同一套 JWT 登录态。

---

## 一、功能概览

### 1. WMS 业务（Spring Boot）

- **基础资料**：仓库 → 库区 → 库位三级结构、商品分类树、商品档案（含安全库存上下限、批次、保质期）、供应商、客户，共 16 个业务模块、135+ 个 REST 接口。
- **出入库核心**：入库单 / 出库单均为「主子表」结构，走完整状态机流转：

  ```
  0 草稿 → 提交 → 1 待审核 → 审核 → 2 已审核 → 执行 → 3 已入库/已出库（终态）
                    ↑______驳回______|        ↘ 取消 → 4 已取消（终态）
  ```

  执行动作为单事务：库存增减、流水留痕、单据终态三组写入原子完成，避免「单过了、账没动」。
- **四类库存作业**：移库（库位间调拨）、库存调整（盘盈盘亏）、库存盘点（快照对比）、库存冻结/解冻。
- **库存模型**：`可用量 = 在库量 - 冻结量`，冻结货不可出库。
- **预警与看板**：低库存对照商品安全线自动预警；首页看板聚合库存概况、近 7/30 天出入库趋势、待办单据。
- **权限体系**：用户 / 角色 / 菜单三级 RBAC，JWT 登录 + Token 黑名单退出，前端菜单由后端动态下发。
- **Excel**：供应商、商品等支持批量导入与导出（EasyExcel）。

### 2. 仓储多 Agent（FastAPI）

| 角色 | 职责 | 专属工具 |
|------|------|----------|
| 调度主管（main_agent） | 理解意图、拆解任务、分派专家、整合答案 | 4 个专家包装工具 |
| 库存查询专家 | 实时库存、库存流水、仓库库位结构、商品搜索 | 4 |
| 单据管理专家 | 入库/出库/移库/调整/盘点/冻结单据查询 + 代建入库、出库单草稿 | 6 |
| 预警分析专家 | 低库存预警、补货建议 | 2 |
| 统计分析专家 | 出入库趋势、仓库库存分布、单据状态分布、库存结构 | 4 |

共封装 **16 个数据库工具**，全部基于真实表查询并返回中文结构化结果。AI 唯一允许的写操作是生成 `status=0` 的草稿单，创建出库草稿前会逐行校验目标库位可用库存，不足整单拒绝；**AI 永不直接改动库存表**，草稿仍走人工审核流生效。

---

## 二、技术栈

| 组成部分 | 技术栈 | 作用 |
|----------|--------|------|
| 主后端 `springboot/` | Java 21、Spring Boot 3.5、MyBatis-Plus、Spring Security、JJWT、Druid、EasyExcel、SpringDoc | 系统管理与 WMS 业务（8080） |
| AI 后端 `fastapi/` | Python、FastAPI、SQLAlchemy、LangChain 1.x、LangGraph、langchain-openai、Pydantic Settings | 多 Agent 调度与 SSE 流式输出（8000） |
| 前端 `vue/` | Vue 3.5、Vite 7、Pinia、Vue Router、Element Plus、Tailwind CSS 4、ECharts、markdown-it | 管理端 + 用户前台 + Agent 聊天页（90） |
| 数据库 | MySQL 8 | 24 张表，含业务表与聊天会话/消息表 |

---

## 三、技术亮点

1. **LangChain 官方 Subagents 模式组装多 Agent**：调度主管把 4 个专家子 Agent 包装为 async 工具调用，专家各自携带专属工具组、彼此上下文隔离，主管只能看到专家返回的结果摘要。
2. **执行过程 100% 可视化**：专家内部的数据工具调用通过 `asyncio.Queue` 事件冒泡上浮，与主管外层流在 SSE 生成器中统一汇聚、统一编号，前端时间线实时展示「主管分派 → 专家接手 → 工具调用开始/完成/摘要/耗时 → 最终汇总」；历史会话落库后支持完整回放。复合问题平均协同 2 位专家、5 次以上工具调用。
3. **历史重放实现多轮记忆**：不依赖 checkpointer，每轮将该会话全部 user/assistant 消息拼入主管输入，子 Agent 保持无状态；会话、消息、步骤全量落库 MySQL，服务重启上下文不丢。
4. **SSE 逐字流式 + 可中断**：`/chat` 返回 `text/event-stream`，响应头带 `X-Accel-Buffering: no` 与 `Cache-Control: no-cache`，防止 Nginx/Vite 代理缓冲；前端支持打字机效果与中断请求。
5. **AI 写操作的边界设计**：AI 只生成草稿单，不触碰库存表；单号沿用系统规则（RK/CK + 日期 + 流水）；出库草稿创建前逐行校验可用库存。大模型接入通过 `langchain-openai` 走 OpenAI 兼容协议，切换供应商只改 `.env` 配置。
6. **事务保证单据与库存一致**：出入库/移库/调整/盘点执行在单事务内同步更新库存、写流水、改单据状态，异常整体回滚。
7. **两套后端共享一套登录态**：FastAPI 侧同样校验 JWT 签名、黑名单与有效期，与 Spring Boot 签发规则一致；校验失败返回 `HTTP 401 + {code:401}`，前端统一弹出重新登录框。
8. **三层数据访问 + 动态路由**：MyBatis-Plus `LambdaQueryWrapper` 动态条件 + 分页插件，主子表联查走自定义 `resultMap`；登录后按角色下发菜单与路由，前端页面完全由后端数据驱动。

---

## 四、项目结构

```plain
wms/
├── springboot/                 # Java 主后端（137 个 Java 源文件）
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/jingluo/wms/
│       │   ├── config/         # 安全、MyBatis-Plus、Swagger、静态资源等配置
│       │   ├── configure/      # JWT 过滤器、认证入口、TokenService
│       │   ├── controller/     # system（认证/用户/角色/菜单）+ wms（16 个业务 Controller）
│       │   └── ...
│       └── resources/
│           ├── application.yml # 数据库、端口、JWT、Swagger 配置
│           └── mapper/         # MyBatis XML 映射
├── fastapi/                    # Python AI 后端
│   ├── main.py                 # 应用入口（启动校验 DB、异常处理、路由注册）
│   ├── requirements.txt
│   ├── .env.example            # 配置模板（复制为 .env 后填写）
│   ├── agent/                  # agents.py 多 Agent 组装、llm.py 客户端、registry.py 元信息、tools/ 16 个工具
│   ├── routers/                # index（探活）+ agent（5 个接口）
│   ├── models/                 # SQLAlchemy ORM（聊天 + WMS 只读查询）
│   ├── core/                   # 配置、数据库、鉴权、异常、统一响应
│   └── schemas/
├── vue/                        # 前端（Vue 3 + Vite）
│   ├── .env.development / .env.production
│   ├── vite.config.js          # 端口 90；/base → 8080，/agent → 8000
│   └── src/
│       ├── api/ components/ router/ stores/ utils/
│       └── views/              # login、register、layout、system/、wms/、agent/、userPage/
├── sql/wms.sql                 # 建库脚本（24 张表 + 演示数据）
├── API文档/API文档.md           # 全量接口文档
└── 项目简历模板 / 项目面试问题合集
```

---

## 五、快速开始

### 环境要求

- JDK 21、Maven 3.9+
- MySQL 8.x
- Python 3.10+（建议使用虚拟环境）
- Node.js 20+ / npm
- 一个 DeepSeek（或任意 OpenAI 兼容）API Key

### 1. 初始化数据库

```bash
mysql -uroot -p < sql/wms.sql
```

脚本会创建 `wms` 库、24 张表及演示数据。默认账号：

| 账号 | 密码 | 角色 |
|------|------|------|
| admin | admin | 超级管理员 |
| 仓管1 | 123456 | 仓管员 |
| 审核1 | 123456 | 审核员 |

> 注意：演示数据中的密码为明文/按项目加密规则存储，仅供本地开发使用；生产部署请按项目密码编码逻辑重新生成。

### 2. 启动 Spring Boot 主后端（8080）

修改 `springboot/src/main/resources/application.yml` 中的 `spring.datasource`（地址、用户名、密码）与 `token.secret`。

```bash
cd springboot
# 开发运行
mvn spring-boot:run
# 或打包后运行
mvn clean package -DskipTests
java -jar target/wms-0.0.1-SNAPSHOT.jar
```

验证：`http://localhost:8080/`（探活），Swagger：`http://localhost:8080/docs`。

### 3. 启动 FastAPI AI 后端（8000）

```bash
cd fastapi
python -m venv .venv
# Windows
.venv\Scripts\activate
# macOS / Linux
# source .venv/bin/activate

pip install -r requirements.txt
copy .env.example .env      # macOS/Linux: cp .env.example .env
```

编辑 `fastapi/.env`，至少填写：

```ini
DB_HOST=localhost
DB_PORT=3306
DB_USER=root
DB_PASSWORD=你的密码
DB_NAME=wms
TOKEN_SECRET=与 application.yml 的 token.secret 保持一致
TOKEN_HEADER=Authorization
TOKEN_EXPIRE_MINUTES=3000
DOCS_ENABLED=true
PROFILE=./file
LLM_API_KEY=sk-xxxxxxxx
LLM_BASE_URL=https://api.deepseek.com
LLM_MODEL=deepseek-flash
```

启动（必须在 `fastapi/` 目录下执行，避免目录名与第三方库冲突）：

```bash
python main.py
# 或
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```

验证：`http://localhost:8000/`，Swagger：`http://localhost:8000/docs`。

### 4. 启动前端（90）

```bash
cd vue
npm install
# 如网络较慢可先设置镜像：npm config set registry https://registry.npmmirror.com
npm run dev
```

浏览器访问 `http://localhost:90`。开发环境下 Vite 已配置代理：

- `/base/**` → `http://localhost:8080`（去 `/base` 前缀）
- `/agent/**` → `http://localhost:8000`（去 `/agent` 前缀）

---

## 六、生产部署建议

### 1. 构建与托管

```bash
# 前端静态构建
cd vue && npm run build          # 产物在 vue/dist

# Java 后端打包
cd springboot && mvn clean package -DskipTests   # target/wms-0.0.1-SNAPSHOT.jar

# Python 后端建议用生产 ASGI
cd fastapi && uvicorn main:app --host 0.0.0.0 --port 8000 --workers 1
```

> Python 侧 Agent 内部依赖单进程内的事件队列与流式会话，建议以 **单 worker** 运行，后续如需水平扩展应将会话状态外置（如 Redis）。

### 2. Nginx 反向代理参考

```nginx
server {
    listen 80;
    server_name your.domain.com;

    root /var/www/wms/dist;
    index index.html;

    # 前端 SPA 路由
    location / {
        try_files $uri $uri/ /index.html;
    }

    # Spring Boot 业务后端
    location /base/ {
        proxy_pass http://127.0.0.1:8080/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }

    # FastAPI Agent 服务（SSE 必须关闭缓冲）
    location /agent/ {
        proxy_pass http://127.0.0.1:8000/;
        proxy_http_version 1.1;
        proxy_set_header Host $host;
        proxy_set_header Connection "";
        proxy_buffering off;
        proxy_cache off;
        proxy_read_timeout 300s;
    }
}
```

并把 `vue/.env.production` 中的 `VITE_APP_BASE_API` 调整为生产接口前缀，重新 `npm run build`。

### 3. 上线前清单

- [ ] 修改 `token.secret`（两套后端保持一致）与 MySQL 强密码
- [ ] `fastapi/.env` 中 `DOCS_ENABLED=false`（关闭生产 API 文档）
- [ ] 修改默认账号密码，清理演示数据
- [ ] 上传目录 `PROFILE`（默认 `./file`）做持久化与备份
- [ ] 为 `LLM_API_KEY` 配置额度与密钥管理，避免写入版本库
- [ ] 日志落盘与轮转（Spring Boot 日志级别调为 `info`）
- [ ] 数据库定时备份

---

## 七、接口文档

- Spring Boot：`http://localhost:8080/docs`（SpringDoc Swagger UI，支持填写 Token 调试）
- FastAPI：`http://localhost:8000/docs`
- 全量清单：`API文档/API文档.md`（认证与系统管理、WMS 业务、仓储多 Agent 三部分）

统一响应约定：

- 普通响应：`{ code, msg, data }`，`200` 成功 / `500` 失败 / `401` 未登录（FastAPI 侧同时返回 HTTP 401）
- 分页响应：`{ code, msg, total, rows }`
- 分页参数：`pageNum`（默认 1）、`pageSize`（默认 10）
- 认证头：`Authorization: Bearer {token}`

FastAPI Agent 接口：

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/agents` | Agent 团队清单（中文名与职责） |
| POST | `/chat` | SSE 流式聊天（`sessionId` + `message`） |
| GET | `/sessions` | 当前用户会话列表 |
| GET | `/messages?sessionId=` | 会话历史消息与执行步骤 |
| DELETE | `/session/{session_id}` | 删除会话及其消息 |

---

## 八、文档与延伸资料

- `API文档/API文档.md`：全量接口说明与状态机约定。
- `项目简历模板/`：4 个版本的项目经历写法（全栈 / Java / AI / 精简）。
- `项目面试问题合集/`：围绕项目设计取舍的面试问答。

---

## 九、已知说明

- 演示数据中的密码仅用于本地开发；生产环境请替换。
- 多 Agent 服务为单进程内事件驱动，部署时请保持单 worker。
- Agent 的数据工具目前均为只读查询，写操作仅限草稿单创建，且必须经人工审核后才生效。
