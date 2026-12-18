# 智能仓储 WMS 系统 · API 文档

本文档覆盖项目全部 HTTP 接口，按服务划分为三部分：**认证与系统管理**、**WMS 业务**（Spring Boot 主后端，约 135 个接口）、**仓储多 Agent**（FastAPI AI 后端，6 个接口）。

---

## 1. 服务地址

| 服务 | 技术栈 | 地址 | 说明 |
|------|--------|------|------|
| 主后端 | Spring Boot | `http://localhost:8080` | 系统管理 + WMS 业务，Swagger：`/docs` |
| AI 后端 | FastAPI | `http://localhost:8000` | 仓储多 Agent，Swagger：`/docs` |

前端开发环境经 Vite 代理访问：`/base/**` → Spring Boot（去 `/base` 前缀），`/agent/**` → FastAPI（去 `/agent` 前缀）。因此下文 FastAPI 接口在前端代码中的 baseURL 均为 `/agent`。

## 2. 通用约定

### 2.1 认证方式

1. 调用 `POST /login` 获取 `token`（JWT）；
2. 后续请求在请求头携带：`Authorization: Bearer {token}`（前端附加 `Bearer ` 前缀，后端自动剥离）；
3. **两个后端共用同一套 Token**：FastAPI 侧同样校验 JWT 签名、黑名单与有效期，校验失败返回 `HTTP 401 + {code: 401, msg}`，前端据此弹出重新登录框；
4. 退出登录调用 `POST /logout`，Token 进入黑名单立即失效。

免登录的公开接口：`/login`、`/register`、`POST /logout`、`GET /`（探活）、Swagger 相关路径（`/docs`、`/swagger-ui/**`、`/v3/api-docs/**`）以及静态资源 `/profile/**`。

### 2.2 统一响应结构

**普通响应 AjaxResult**（单条数据 / 增删改操作）：

```json
{ "code": 200, "msg": "操作成功", "data": { } }
```

| 字段 | 类型 | 说明 |
|------|------|------|
| code | int | 200 成功；500 失败；401 未登录/Token 失效（仅 AI 后端，同时 HTTP 状态码为 401） |
| msg | string | 提示消息 |
| data | any | 业务数据（可选，可能为附加字段形式，如登录接口的 `token`） |

> 注意：Spring Boot 侧业务失败时 HTTP 状态码仍为 200，以 `code` 区分；FastAPI 侧异常返回真实 HTTP 401/500。

**分页响应 TableDataInfo**（列表查询）：

```json
{ "code": 200, "msg": "查询列表成功", "total": 100, "rows": [ ] }
```

### 2.3 分页参数

分页列表接口统一通过 Query 参数传分页（Spring Boot 侧不传时默认 `pageNum=1`、`pageSize=10`）：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | int | 否 | 页码，默认 1 |
| pageSize | int | 否 | 每页条数，默认 10 |

### 2.4 通用参数约定

- **GET 列表接口**：除分页参数外，实体字段均可作为查询条件（如 `goodsName`、`status`）；单据类列表额外支持 `beginTime` / `endTime`（格式 `yyyy-MM-dd`）时间范围过滤。
- **路径参数**：批量删除接口的 `{ids}` 为逗号分隔的 ID 串，如 `/deleteGoodsByGoodsIds/1,2,3`。
- **请求体**：新增/修改接口传 JSON 实体；主子表单据（入库/出库等）在主单对象内携带 `itemList` 明细数组。
- **文件上传/导入**：`multipart/form-data`，文件参数名 `file`。
- **导出/模板下载**：直接返回文件流（`void` + HttpServletResponse），浏览器下载。

### 2.5 单据状态机（通用枚举）

入库单、出库单、库存调整单共用同一状态机：

```
0 草稿 →(提交)→ 1 待审核 →(审核)→ 2 已审核 →(执行)→ 3 已入库/已出库【终态】
                        →(驳回)→ 0 草稿
0/1 状态 →(取消)→ 4 已取消【终态】
```

**入库类型** `inType`：1 采购入库 / 2 销售退货入库 / 3 调拨入库 / 4 其他入库。出库类型 `outType` 枚举类似。

---

## 3. 认证与系统管理（Spring Boot）

### 3.1 认证

| 方法 | 路径 | 说明 | 参数 / 响应 |
|------|------|------|-------------|
| POST | `/login` | 登录 | Body：`{ "userName": "admin", "password": "123456" }`；成功：`{code:200, token}`；失败：`{code:500, msg}` |
| POST | `/register` | 用户注册 | Body：`{ "userName", "password" }` |
| POST | `/logout` | 退出登录（Token 入黑名单） | 需携带 Token，成功返回 HTTP 200 |
| GET | `/getInfo` | 当前登录用户信息 | 无参数；返回 User 对象 |
| GET | `/` | 系统探活 | 公开接口 |

### 3.2 用户管理 `/system/user`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/system/user/selectUserList` | 分页查询用户（条件：userName 等实体字段） |
| GET | `/system/user/selectUserByUserId/{userId}` | 按 ID 查用户详情 |
| POST | `/system/user/insertUser` | 新增用户（Body：User） |
| PUT | `/system/user/updateUser` | 修改用户（Body：User，含 userId） |
| DELETE | `/system/user/deleteUserByUserIds/{userIds}` | 批量删除用户 |

### 3.3 角色管理 `/system/role`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/system/role/selectAllRole` | 全量角色列表（不分页，下拉用） |
| GET | `/system/role/selectRoleList` | 分页查询角色 |
| GET | `/system/role/selectRoleByRoleId/{roleId}` | 按 ID 查角色 |
| POST | `/system/role/insertRole` | 新增角色（同时写 role 与 role_menu，事务） |
| PUT | `/system/role/updateRole` | 修改角色 |
| DELETE | `/system/role/deleteRoleByRoleIds/{roleIds}` | 批量删除角色（内置角色 1/3/4 受保护不可删） |

### 3.4 菜单管理 `/system/menu`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/system/menu/selectMenuList` | 条件查询菜单列表（按当前用户权限过滤） |
| GET | `/system/menu/selectMenuByMenuId/{menuId}` | 按 ID 查菜单 |
| POST | `/system/menu/insertMenu` | 新增菜单（Body：Menu） |
| PUT | `/system/menu/updateMenu` | 修改菜单（上级不能选自己） |
| DELETE | `/system/menu/deleteMenuByMenuId/{menuId}` | 删除菜单（单个） |
| GET | `/system/menu/selectRoleMenuTree/{roleId}` | 角色分配用：菜单树 + 该角色已勾选 ID |
| GET | `/system/menu/selectRoleMenusTree` | 菜单下拉树（全量） |
| GET | `/system/menu/getRouters` | **当前用户动态路由**（登录后前端生成菜单的依据） |

### 3.5 个人中心 `/system/user/profile`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/system/user/profile/avatar` | 上传头像（multipart，参数名 `file`），返回头像 URL |
| PUT | `/system/user/profile` | 修改个人基本信息（Body：User） |
| PUT | `/system/user/profile/updatePwd` | 修改密码；Body：`{ "oldPassword", "newPassword", "confirmPassword" }` |

### 3.6 文件上传 `/file`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/file/upload` | 通用文件上传（multipart，参数名 `file`），返回 `/profile/{目录}/{文件名}` 访问路径 |

---

## 4. WMS 业务接口（Spring Boot）

所有接口均需登录。命名规律：`select{Entity}List` 分页查询 → `select{Entity}By{Id}Field/{id}` 详情 → `insert{Entity}` 新增 → `update{Entity}` 修改 → `delete{Entity}By{Id}Fields/{ids}` 批量删除。

### 4.1 仓库管理 `/wms/warehouse`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/wms/warehouse/selectWarehouseList` | 分页查询仓库 |
| GET | `/wms/warehouse/selectWarehouseAll` | 全量仓库（下拉框用） |
| GET | `/wms/warehouse/selectWarehouseTree` | 仓库-库区-库位三级树 |
| GET | `/wms/warehouse/selectWarehouseByWarehouseId/{warehouseId}` | 仓库详情 |
| POST | `/wms/warehouse/insertWarehouse` | 新增仓库 |
| PUT | `/wms/warehouse/updateWarehouse` | 修改仓库 |
| DELETE | `/wms/warehouse/deleteWarehouseByWarehouseIds/{warehouseIds}` | 批量删除（有库区/库位占用时拒绝） |

### 4.2 库区管理 `/wms/area`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/wms/area/selectAreaList` | 分页查询库区（条件：warehouseId 等） |
| GET | `/wms/area/selectAreaByWarehouseId/{warehouseId}` | 按仓库查库区（级联下拉用） |
| GET | `/wms/area/selectAreaByAreaId/{areaId}` | 库区详情 |
| POST | `/wms/area/insertArea` | 新增库区 |
| PUT | `/wms/area/updateArea` | 修改库区 |
| DELETE | `/wms/area/deleteAreaByAreaIds/{areaIds}` | 批量删除 |

### 4.3 库位管理 `/wms/location`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/wms/location/selectLocationList` | 分页查询库位 |
| GET | `/wms/location/selectLocationByLocationId/{locationId}` | 库位详情 |
| POST | `/wms/location/insertLocation` | 新增库位 |
| PUT | `/wms/location/updateLocation` | 修改库位 |
| DELETE | `/wms/location/deleteLocationByLocationIds/{locationIds}` | 批量删除 |

### 4.4 商品分类 `/wms/category`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/wms/category/selectCategoryList` | 分类列表（不分页，树/下拉用） |
| GET | `/wms/category/selectCategoryByCategoryId/{categoryId}` | 分类详情 |
| POST | `/wms/category/insertCategory` | 新增分类 |
| PUT | `/wms/category/updateCategory` | 修改分类 |
| DELETE | `/wms/category/deleteCategoryByCategoryId/{categoryId}` | 删除分类（单个，有子级/商品引用时拒绝） |

### 4.5 商品管理 `/wms/goods`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/wms/goods/selectGoodsList` | 分页查询商品（条件：goodsName、categoryId 等） |
| GET | `/wms/goods/export` | 按当前查询条件导出 Excel |
| GET | `/wms/goods/importTemplate` | 下载导入模板 |
| POST | `/wms/goods/importData` | Excel 批量导入（multipart，`file`） |
| GET | `/wms/goods/selectGoodsByGoodsId/{goodsId}` | 商品详情 |
| POST | `/wms/goods/insertGoods` | 新增商品 |
| PUT | `/wms/goods/updateGoods` | 修改商品 |
| DELETE | `/wms/goods/deleteGoodsByGoodsIds/{goodsIds}` | 批量删除（有库存引用时拒绝） |

商品字段包含：编码、名称、规格、单位、分类、安全库存上下限（minStock/maxStock，预警依据）、保质期天数等。

### 4.6 供应商管理 `/wms/supplier`

与商品管理同构：`selectSupplierList`（分页）、`export`、`importTemplate`、`importData`、`selectSupplierBySupplierId/{supplierId}`、`insertSupplier`、`updateSupplier`、`deleteSupplierBySupplierIds/{supplierIds}`，共 8 个接口。

### 4.7 客户管理 `/wms/customer`

与供应商管理完全同构（`selectCustomerList`、`export`、`importTemplate`、`importData`、`selectCustomerByCustomerId/{customerId}`、`insertCustomer`、`updateCustomer`、`deleteCustomerByCustomerIds/{customerIds}`），共 8 个接口。

### 4.8 库存查询 `/wms/inventory`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/wms/inventory/selectInventoryList` | 分页查实时库存（按商品/仓库/库位维度，含在库量 qty、冻结量 frozenQty、可用量） |
| GET | `/wms/inventory/selectLogList` | 分页查库存流水（条件：goodsId、业务类型、单号、时间范围等） |
| GET | `/wms/inventory/selectInventoryByGoodsId/{goodsId}` | 按商品汇总查各库位库存分布 |
| GET | `/wms/inventory/selectLogByGoodsId?goodsId=` | 按商品查变动流水（分页） |

### 4.9 入库管理 `/wms/stockIn`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/wms/stockIn/selectStockInList` | 分页查入库单（条件：stockInNo、inType、status、beginTime/endTime 等） |
| GET | `/wms/stockIn/export` | 导出 Excel（主单 Sheet + 明细 Sheet） |
| GET | `/wms/stockIn/selectStockInByStockInId/{stockInId}` | 入库单详情（主单 + itemList 明细） |
| POST | `/wms/stockIn/insertStockIn` | 新增入库单（Body：StockIn 含 itemList；后端生成单号 `RK+yyyyMMdd+4位流水`，status=0） |
| PUT | `/wms/stockIn/updateStockIn` | 修改入库单（仅草稿态可改） |
| DELETE | `/wms/stockIn/deleteStockInByStockInIds/{stockInIds}` | 批量删除（仅草稿态可删） |
| PUT | `/wms/stockIn/submitStockIn/{stockInId}` | 提交审核（0→1） |
| PUT | `/wms/stockIn/auditStockIn/{stockInId}` | 审核通过（1→2） |
| PUT | `/wms/stockIn/rejectStockIn/{stockInId}` | 驳回（1→0） |
| PUT | `/wms/stockIn/cancelStockIn/{stockInId}` | 取消（→4） |
| PUT | `/wms/stockIn/executeStockIn/{stockInId}` | **执行入库**（2→3，事务内：累加库存 + 写库存流水） |

**新增入库单请求体示例：**

```json
{
  "inType": 1,
  "bizId": 3,
  "warehouseId": 1,
  "remark": "采购一批",
  "itemList": [
    { "goodsId": 5, "qty": 100, "price": 12.5, "batchNo": "P20260101", "locationId": 12, "expireDate": "2027-01-01" }
  ]
}
```

（单号、总数量、制单人、状态均由后端生成，无需传入。）

### 4.10 出库管理 `/wms/stockOut`

与入库管理完全同构（11 个接口）：`selectStockOutList`、`export`、`selectStockOutByStockOutId/{stockOutId}`、`insertStockOut`（单号 `CK+日期+流水`，创建时校验各明细行目标库位可用库存，不足整单拒绝）、`updateStockOut`、`deleteStockOutByStockOutIds/{stockOutIds}`、`submitStockOut`、`auditStockOut`、`rejectStockOut`、`cancelStockOut`、`executeStockOut`（执行时扣减库存并写流水，冻结量优先校验）。

### 4.11 移库管理 `/wms/stockMove`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/wms/stockMove/selectStockMoveList` | 分页查移库单 |
| GET | `/wms/stockMove/selectStockMoveByMoveId/{moveId}` | 移库单详情（含明细） |
| POST | `/wms/stockMove/insertStockMove` | 新增移库单（Body 含明细：商品、移出库位、移入库位、数量） |
| PUT | `/wms/stockMove/updateStockMove` | 修改（未执行前） |
| DELETE | `/wms/stockMove/deleteStockMoveByMoveIds/{moveIds}` | 批量删除 |
| PUT | `/wms/stockMove/executeMove/{moveId}` | 执行移库（同事务完成两库位一增一减 + 流水） |
| PUT | `/wms/stockMove/cancelMove/{moveId}` | 取消移库 |

### 4.12 库存调整 `/wms/stockAdjust`

状态机同入库单（0→1→2→3 已调整 / 4 已取消）：

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/wms/stockAdjust/selectStockAdjustList` | 分页查调整单 |
| GET | `/wms/stockAdjust/selectStockAdjustByAdjustId/{adjustId}` | 调整单详情 |
| POST | `/wms/stockAdjust/insertStockAdjust` | 新增调整单（明细含调整方向与数量） |
| PUT | `/wms/stockAdjust/updateStockAdjust` | 修改（草稿态） |
| DELETE | `/wms/stockAdjust/deleteStockAdjustByAdjustIds/{adjustIds}` | 批量删除 |
| PUT | `/wms/stockAdjust/submitAdjust/{adjustId}` | 提交审核 |
| PUT | `/wms/stockAdjust/auditAdjust/{adjustId}` | 审核通过 |
| PUT | `/wms/stockAdjust/rejectAdjust/{adjustId}` | 驳回 |
| PUT | `/wms/stockAdjust/cancelAdjust/{adjustId}` | 取消 |
| PUT | `/wms/stockAdjust/executeAdjust/{adjustId}` | 执行调整（更新库存 + 流水） |

### 4.13 库存盘点 `/wms/stockCheck`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/wms/stockCheck/selectStockCheckList` | 分页查盘点单 |
| GET | `/wms/stockCheck/selectStockCheckByCheckId/{checkId}` | 盘点单详情（含明细快照与实盘数） |
| POST | `/wms/stockCheck/insertStockCheck` | 新增盘点单（选择盘点范围：仓库/库区） |
| PUT | `/wms/stockCheck/startCheck/{checkId}` | **开始盘点**：对范围内库位库存生成快照明细 |
| PUT | `/wms/stockCheck/saveCheckItems` | 保存实盘数量（Body：StockCheck 含明细实盘数） |
| PUT | `/wms/stockCheck/submitCheck/{checkId}` | 提交审核 |
| PUT | `/wms/stockCheck/auditCheck/{checkId}` | 审核通过 |
| PUT | `/wms/stockCheck/rejectCheck/{checkId}` | 驳回（回到可继续录入状态） |
| PUT | `/wms/stockCheck/cancelCheck/{checkId}` | 取消 |
| DELETE | `/wms/stockCheck/deleteStockCheckByCheckIds/{checkIds}` | 批量删除 |

### 4.14 库存冻结 `/wms/stockFreeze`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/wms/stockFreeze/selectStockFreezeList` | 分页查冻结记录 |
| GET | `/wms/stockFreeze/selectStockFreezeByFreezeId/{freezeId}` | 冻结详情 |
| POST | `/wms/stockFreeze/insertStockFreeze` | 冻结库存（Body：商品/库位/数量/原因；冻结量从可用量划出，不可出库） |
| PUT | `/wms/stockFreeze/unfreezeStockFreeze` | 解冻（Body 含 freezeId 与解冻数量，释放回可用量） |

### 4.15 库存预警 `/wms/warning`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/wms/warning/selectWarningList` | 分页查低库存预警（按商品汇总库存量与 goods.min_stock 比较） |

### 4.16 数据看板 `/wms/dashboard`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/wms/dashboard/selectDashboardStats` | 看板统计（库存概况 / 出入库概况 / 待办单据数量） |
| GET | `/wms/dashboard/selectTrendList?days=7` | 近 N 天出入库趋势（按日聚合数量与单量，days 传 7 或 30） |

---

## 5. 仓储多 Agent 接口（FastAPI）

baseURL：`http://localhost:8000`（前端代理路径 `/agent`）。全部接口需登录（除探活），Token 规则同第 2.1 节。

| 方法 | 路径 | 说明 | 参数 |
|------|------|------|------|
| GET | `/` | 服务探活 | 公开；返回 `{code:200, msg}` |
| GET | `/agents` | Agent 团队清单（5 个：主管 + 4 专家，name/label/desc） | 无 |
| POST | `/chat` | **SSE 流式聊天**（核心接口） | Body 见下 |
| GET | `/sessions` | 当前用户会话列表（按活跃时间倒序，含消息数） | 无 |
| GET | `/messages?sessionId=` | 会话全部消息（含 steps 时间线 JSON，历史回放用） | Query：sessionId |
| DELETE | `/session/{sessionId}` | 删除会话及其消息（同事务） | Path：sessionId |

### 5.1 Agent 团队清单

`GET /agents` 返回：

```json
{
  "code": 200, "msg": "操作成功",
  "data": [
    { "name": "main_agent",      "label": "调度主管",     "desc": "理解用户意图，分派专家任务，整合最终答案" },
    { "name": "inventory_agent", "label": "库存查询专家", "desc": "查实时库存、库存流水、仓库库位结构" },
    { "name": "order_agent",     "label": "单据管理专家", "desc": "查各类单据，代建入库/出库单草稿" },
    { "name": "analysis_agent",  "label": "预警分析专家", "desc": "低库存/超储/临期预警与补货建议" },
    { "name": "stats_agent",     "label": "统计分析专家", "desc": "出入库趋势、库存结构、单据状态统计" }
  ]
}
```

### 5.2 会话列表与会话消息

`GET /sessions` 返回 data 数组，元素结构：

| 字段 | 类型 | 说明 |
|------|------|------|
| sessionId | string | 会话 ID（前端 UUID 生成） |
| title | string | 会话标题（首条消息截断 20 字） |
| createTime / updateTime | string | 创建 / 最后活跃时间（yyyy-MM-dd HH:mm:ss） |
| msgCount | int | 消息数（user + assistant） |

`GET /messages?sessionId=xxx` 返回 data 数组，元素结构：

| 字段 | 类型 | 说明 |
|------|------|------|
| messageId | long | 消息 ID |
| role | string | `user` / `assistant` |
| content | string | 消息全文（assistant 为 Markdown） |
| agent | string | 回答者标识（当前恒为 main_agent） |
| steps | array | 执行步骤时间线（结构同 SSE step 事件的 data，见 5.3） |
| createTime | string | 创建时间 |

### 5.3 SSE 流式聊天 `POST /chat`

**请求体：**

```json
{ "sessionId": "3f2a...-uuid", "message": "中央仓现在有多少充电器？" }
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| sessionId | string | 是 | 会话 ID（不存在则自动创建会话） |
| message | string | 是 | 用户消息 |

**响应**：`Content-Type: text/event-stream`（SSE），响应头带 `Cache-Control: no-cache`、`X-Accel-Buffering: no`（禁代理缓冲）。每帧格式 `event: {类型}\ndata: {JSON}\n\n`。

服务端处理流程：落库用户消息 → 取会话全部历史拼入主管输入（多轮记忆）→ 调度主管按需分派专家 → 专家调用数据工具查库 → 主管汇总流式输出 → 回复与时间线落库。

**四类事件：**

| event | data 字段 | 触发时机 |
|-------|-----------|----------|
| step | 见下表 | 执行过程时间线（实时追加/更新） |
| token | `agent`、`content`（增量文本） | 主管最终答复逐字输出（打字机效果） |
| done | `duration`（总耗时秒）、`agents`（参与专家数组）、`toolCalls`（工具调用次数） | 本轮结束 |
| error | `msg`（中文错误信息） | Token 无效 / 模型调用失败 / 落库失败等，本轮终止 |

**step 事件 data 字段：**

| 字段 | 类型 | 说明 |
|------|------|------|
| seq | int | 步骤序号（同 seq 的 running→done 帧表示同一步的状态更新） |
| type | string | `plan` 主管分析 / `dispatch` 分派专家 / `agent_start` 专家接手 / `tool` 工具调用 / `agent_done` 专家回交 / `summary` 主管汇总 |
| agent | string | 专家标识（main_agent / inventory_agent / ...） |
| label | string | 专家中文名 |
| text | string | 动作描述（如"库存查询专家正在查询实时库存"） |
| status | string | running / done / error |
| tool | string | 工具名（type=tool 时） |
| result | string | 结果摘要（截断约 50 字） |
| duration | float | 单步耗时（秒） |
| from / to | string | 分派方向（type=dispatch 时） |

**前端消费示例**（原生 fetch + ReadableStream，按 `\n\n` 分帧解析 event/data）：

```
event: step
data: {"seq": 1, "type": "plan", "agent": "main_agent", "label": "调度主管", "text": "主管正在分析问题", "status": "running"}

event: step
data: {"seq": 2, "type": "dispatch", "agent": "main_agent", "label": "调度主管", "text": "分派任务给库存查询专家", "status": "running", "from": "main_agent", "to": "inventory_agent"}

event: token
data: {"agent": "main_agent", "content": "根据"}

event: done
data: {"duration": 12.3, "agents": ["inventory_agent"], "toolCalls": 2}
```

### 5.4 错误响应

| 场景 | HTTP 状态码 | 响应体 |
|------|-------------|--------|
| 未登录 / Token 失效 | 401 | `{code: 401, msg}` |
| 业务失败（越权会话、会话不存在等） | 500 | `{code: 500, msg}` |
| 参数校验失败 | 500 | `{code: 500, msg: "参数错误: {字段} {中文原因}"}` |

---

## 6. 附录 · 枚举速查

| 枚举 | 取值 |
|------|------|
| 单据状态 status | 0 草稿 / 1 待审核 / 2 已审核 / 3 已入库·已出库·已调整（终态）/ 4 已取消（终态） |
| 入库类型 inType | 1 采购入库 / 2 销售退货入库 / 3 调拨入库 / 4 其他入库 |
| Agent 标识 | main_agent 调度主管 / inventory_agent 库存查询 / order_agent 单据管理 / analysis_agent 预警分析 / stats_agent 统计分析 |
| step.type | plan / dispatch / agent_start / tool / agent_done / summary |
| step.status | running / done / error |
| 消息角色 role | user / assistant |
