/*
 Navicat Premium Dump SQL

 Source Server         : 本机
 Source Server Type    : MySQL
 Source Server Version : 80046 (8.0.46)
 Source Host           : localhost:3306
 Source Schema         : wms

 Target Server Type    : MySQL
 Target Server Version : 80046 (8.0.46)
 File Encoding         : 65001

 Date: 11/11/2026 16:39:58
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for area
-- ----------------------------
DROP TABLE IF EXISTS `area`;
CREATE TABLE `area`  (
  `area_id` bigint NOT NULL AUTO_INCREMENT COMMENT '库区ID',
  `warehouse_id` bigint NOT NULL COMMENT '所属仓库ID',
  `area_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '库区编码(仓库内唯一)',
  `area_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '库区名称',
  `area_type` tinyint NOT NULL COMMENT '库区类型(1存储区 2拣货区 3暂存区 4不合格品区 5退货区)',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`area_id`) USING BTREE,
  UNIQUE INDEX `uk_area_code`(`warehouse_id` ASC, `area_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '库区' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of area
-- ----------------------------
INSERT INTO `area` VALUES (1, 1, 'A01', '存储一区', 1, '2026-10-30 09:05:00', '大宗商品主存储区');
INSERT INTO `area` VALUES (2, 1, 'A02', '存储二区', 1, '2026-10-30 09:06:00', NULL);
INSERT INTO `area` VALUES (3, 1, 'P01', '拣货区', 2, '2026-10-30 09:07:00', '出库拣货作业区');
INSERT INTO `area` VALUES (4, 1, 'S01', '收货暂存区', 3, '2026-10-30 09:08:00', '到货暂存待验收');
INSERT INTO `area` VALUES (5, 1, 'N01', '不合格品隔离区', 4, '2026-10-30 09:09:00', '质检不合格品隔离');
INSERT INTO `area` VALUES (6, 2, 'B01', '存储区', 1, '2026-10-30 09:10:00', NULL);
INSERT INTO `area` VALUES (7, 2, 'R01', '退货处置区', 5, '2026-10-30 09:11:00', '销售退货待处理');

-- ----------------------------
-- Table structure for chat_message
-- ----------------------------
DROP TABLE IF EXISTS `chat_message`;
CREATE TABLE `chat_message`  (
  `message_id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `session_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '会话ID',
  `role` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '角色(user/assistant)',
  `content` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '消息文本',
  `agent` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '回答专家标识(assistant消息)',
  `steps` json NULL COMMENT '执行步骤时间线JSON(assistant消息)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`message_id`) USING BTREE,
  INDEX `idx_chat_message_session`(`session_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = 'AI消息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_message
-- ----------------------------
INSERT INTO `chat_message` VALUES (1, '50c0775e-935f-4091-8b7d-1b8f226240b9', 'user', '查询库存低于安全线的商品', NULL, NULL, '2026-11-11 16:21:39');
INSERT INTO `chat_message` VALUES (2, '50c0775e-935f-4091-8b7d-1b8f226240b9', 'assistant', '我先让预警分析专家查询低库存商品情况。# 低库存预警汇总\n\n共 **19 个商品**低于安全库存线，且**当前库存全部为 0**（冻结量均为 0），属于紧急补货状态。\n\n## 一、预警明细\n\n| # | 商品编码 | 商品名称 | 当前库存 | 安全线 | 缺口 | 建议补货量 |\n|---|---|---|---|---|---|---|\n| 1 | GOODS017 | 三层快递纸箱 250*180*100 | 0 个 | 800 | 800 | 8,000 |\n| 2 | GOODS016 | 五层瓦楞纸箱 400*300*200 | 0 个 | 500 | 500 | 5,000 |\n| 3 | GOODS006 | 电解电容 470μF/25V | 0 个 | 200 | 200 | 2,000 |\n| 4 | GOODS009 | 纯棉梭织面料 32S | 0 米 | 200 | 200 | 400 |\n| 5 | GOODS019 | 封箱胶带 48mm*150m | 0 卷 | 200 | 200 | 2,000 |\n| 6 | GOODS010 | 涤塔夫四面弹面料 | 0 米 | 150 | 150 | 1,500 |\n| 7 | GOODS011 | 涤纶针织罗纹布 | 0 千克 | 100 | 100 | 800 |\n| 8 | GOODS003 | 磨砂保护壳 iPhone 15 | 0 个 | 80 | 80 | 600 |\n| 9 | GOODS012 | 三线卫衣布 380g | 0 千克 | 80 | 80 | 600 |\n| 10 | GOODS015 | 矿泉水 550ml*24瓶 | 0 箱 | 50 | 50 | 500 |\n| 11 | GOODS018 | PE缠绕膜 50cm*300m | 0 卷 | 50 | 50 | 100 |\n| 12 | GOODS014 | 苏打饼干 380g | 0 盒 | 40 | 40 | 400 |\n| 13 | GOODS020 | 深沟球轴承 6204-2RS | 0 个 | 40 | 40 | 400 |\n| 14 | GOODS005 | 贴片电阻 10KΩ 0805 | 0 卷 | 30 | 30 | 300 |\n| 15 | GOODS007 | 无线蓝牙耳机 Pro | 0 副 | 30 | 30 | 300 |\n| 16 | GOODS013 | 每日坚果混合装 750g | 0 盒 | 30 | 30 | 300 |\n| 17 | GOODS004 | 贴片电容 100nF 0603 | 0 盒 | 20 | 20 | 200 |\n| 18 | GOODS008 | 智能手环 6 | 0 个 | 20 | 20 | 200 |\n| 19 | GOODS021 | 电动角磨机 850W | 0 台 | 5 | 5 | 50 |\n\n> 补货量计算方式：已设库存上限的商品按“补到上限”计算；未设上限的 GOODS009、GOODS018 按 2 倍安全下限计算。若资金或仓位受限，也可先按“缺口量”小批量补货，以恢复安全线。\n\n## 二、供应商信息\n- **苏打饼干 380g（GOODS014）、每日坚果混合装 750g（GOODS013）**：甬城日用百货批发部，电话 13789012345\n- **其余 17 个商品**：系统无历史采购入库记录，需人工指定供应商。建议纸箱、胶带、缠绕膜等包材走既有包材合作渠道，面料类联系纺织面料供应商，电子元件联系元件代理商。\n\n## 三、重点提示\n1. **包装耗材缺口最大**：三层快递纸箱、五层瓦楞纸箱、封箱胶带库存均为 0，将直接影响出库打包作业，建议列为最高优先级。\n2. **生产物料断料风险**：纯棉梭织面料、涤塔夫四面弹面料、涤纶针织罗纹布、电解电容、贴片电阻/电容均为生产性物料，库存为零即意味着产线停线风险。\n\n需要我进一步帮你**代建补货入库单草稿**（可指定商品和数量），或查询这些商品的近期出入库流水吗？', 'main_agent', '[{\"seq\": 1, \"text\": \"主管正在分析问题\", \"type\": \"plan\", \"agent\": \"main_agent\", \"label\": \"调度主管\", \"status\": \"done\", \"duration\": 0.99}, {\"to\": \"analysis_agent\", \"seq\": 2, \"from\": \"main_agent\", \"text\": \"预警分析专家已回交结果\", \"type\": \"dispatch\", \"agent\": \"main_agent\", \"label\": \"调度主管\", \"result\": \"# 低库存预警汇总（给调度主管）  共 **19 个商品**低于安全库存线，且**当前库存全部为 0…\", \"status\": \"done\", \"duration\": 6.39}, {\"seq\": 3, \"text\": \"预警分析专家完成并回交结果\", \"type\": \"agent_done\", \"agent\": \"analysis_agent\", \"label\": \"预警分析专家\", \"status\": \"done\", \"duration\": 6.13}, {\"seq\": 4, \"text\": \"预警分析专家完成低库存预警\", \"tool\": \"query_low_stock\", \"type\": \"tool\", \"agent\": \"analysis_agent\", \"label\": \"预警分析专家\", \"result\": \"{\\\"低库存商品数\\\": 19, \\\"低库存列表\\\": [{\\\"商品\\\": \\\"三层快递纸箱 250*180*10…\", \"status\": \"done\", \"duration\": 0.13}, {\"seq\": 5, \"text\": \"预警分析专家完成补货建议\", \"tool\": \"generate_replenishment_advice\", \"type\": \"tool\", \"agent\": \"analysis_agent\", \"label\": \"预警分析专家\", \"result\": \"{\\\"低库存商品数\\\": 19, \\\"补货建议\\\": [{\\\"商品\\\": \\\"三层快递纸箱 250*180*100…\", \"status\": \"done\", \"duration\": 0.12}, {\"seq\": 6, \"text\": \"主管整合最终答复\", \"type\": \"summary\", \"agent\": \"main_agent\", \"label\": \"调度主管\", \"status\": \"done\", \"duration\": 0.0}]', '2026-11-11 16:21:50');
INSERT INTO `chat_message` VALUES (3, '16756881-1451-48b6-963f-4096205b3e59', 'user', '分析临期库存', NULL, NULL, '2026-11-11 16:22:01');
INSERT INTO `chat_message` VALUES (4, '16756881-1451-48b6-963f-4096205b3e59', 'assistant', '我先查询临期库存明细，再进行预警分析。## 临期库存分析结论：当前无法出具\n\n经库存专家与预警分析专家双侧核查，**系统内不存在任何效期类数据，因此无法筛选或判定临期批次**。为避免编造数据，本次不输出临期清单。\n\n### 一、无法分析的原因（字段缺失）\n\n| 缺失项 | 说明 |\n|---|---|\n| 生产日期、到期日期、剩余保质期天数 | 库存数据中无此字段 |\n| 保质期时长、是否效期管控标识 | 商品主数据中无此属性 |\n| 临期预警阈值（如剩余 ≤30/60/90 天、或 ≤1/3 保质期） | 系统未配置该规则 |\n| 货主 / 客户归属 | 无归属信息，无法按客户维度拆分 |\n\n系统现有能力边界：\n- **库存数据**：仓库、库位、批次号、在库量、冻结量、可用量\n- **商品数据**：编码、名称、分类、规格、单位、安全库存下限、库存上限\n- **预警规则**：仅“库存数量上下限”一个维度\n\n> 注：批次号 `PC20261020A` 为编码规则自动生成，不能作为效期依据，不作临期推断。\n\n### 二、当前在库批次全量明细（可替代参考，共 3 条 / 269 可用）\n\n| 商品编码 | 商品名称 | 仓库 | 库位 | 批次号 | 在库量 | 冻结 | 可用量 |\n|---|---|---|---|---|---|---|---|\n| GOODS001 | 快充充电器 20W 黑色 | 中央仓(WH001) | A-01-01 | PC20261020A | 80 | 0 | 80 |\n| GOODS002 | USB-C 编织数据线 1米 | 中央仓(WH001) | A-01-02 | PC20261020A | 9 | 0 | 9 |\n| GOODS002 | USB-C 编织数据线 1米 | 中央仓(WH001) | A-01-01 | PC20261020A | 180 | 0 | 180 |\n\n- 库存全部集中在中央仓 A-01 两个库位，高新分仓(WH002) 当前无库存。\n- 两项商品可用量均高于安全下限（GOODS001 下限 50，GOODS002 下限 100），无缺货风险。\n\n### 三、当前可用的替代分析维度\n\n| 维度 | 可用性 | 说明 |\n|---|---|---|\n| 库存下限预警（缺货/断货） | ✅ 可用 | 已配置，可实时查询 |\n| 库存上限 / 超储预警 | ⚠️ 部分可用 | 部分商品设了上限，GOODS001/GOODS002 未设，无法判断积压 |\n| 周转率 / 呆滞库存（库龄） | ❌ 暂不可用 | 缺乏库龄与周转查询工具 |\n| 效期 / 临期 | ❌ 不可用 | 有效期字段与阈值均未配置 |\n\n本次下限预警结果：**19 个 SKU 可用量已归零（全面断货）**，缺口最大的是三层快递纸箱（缺 800）、五层瓦楞纸箱（缺 500）、电解电容（缺 200）。其中 17 项无历史采购入库记录，系统无法推荐供应商，需人工指定后补货。\n\n### 四、建议动作\n\n1. **要启用临期管理**，需先在系统中补齐三处数据：\n - 商品主数据：增加“是否效期管控、保质期天数、临期预警天数”\n - 入库环节：采集**生产日期**并绑定批次（现仅采集批次号）\n - 预警配置：设定阈值（如剩余保质期 ≤30 天或 ≤1/3 总保质期）\n - 数据上线后即可输出临期批次清单、剩余天数和临期金额。\n2. **过渡期人工管控**：对食品、日化等敏感品类（如 GOODS013 每日坚果、GOODS014 苏打饼干、GOODS015 矿泉水），建议由仓管按入库单日期人工建立台账，按先进先出（FIFO）执行出库。\n3. **短期优先处理**：临期分析暂缓，当前更紧迫的是上述 19 项断货 SKU 的补货安排；如需，我可以协助代建补货入库单草稿（草稿需到入库单管理页面人工审核后生效）。\n\n需要我针对某个具体品类或某个 SKU 的批次做进一步追溯吗？', 'main_agent', '[{\"seq\": 1, \"text\": \"主管正在分析问题\", \"type\": \"plan\", \"agent\": \"main_agent\", \"label\": \"调度主管\", \"status\": \"done\", \"duration\": 1.84}, {\"to\": \"inventory_agent\", \"seq\": 2, \"from\": \"main_agent\", \"text\": \"库存查询专家已回交结果\", \"type\": \"dispatch\", \"agent\": \"main_agent\", \"label\": \"调度主管\", \"result\": \"**结论：无法生成临期库存明细。系统现有数据不含效期类字段，无法筛选或判定临期批次。**  **一、…\", \"status\": \"done\", \"duration\": 8.7}, {\"seq\": 3, \"text\": \"库存查询专家完成并回交结果\", \"type\": \"agent_done\", \"agent\": \"inventory_agent\", \"label\": \"库存查询专家\", \"status\": \"done\", \"duration\": 8.09}, {\"seq\": 4, \"text\": \"库存查询专家完成查询实时库存\", \"tool\": \"query_inventory\", \"type\": \"tool\", \"agent\": \"inventory_agent\", \"label\": \"库存查询专家\", \"result\": \"{\\\"汇总\\\": {\\\"库存记录数\\\": 3, \\\"总在库量\\\": 269, \\\"总冻结量\\\": 0, \\\"总可用量\\\"…\", \"status\": \"done\", \"duration\": 0.11}, {\"seq\": 5, \"text\": \"库存查询专家完成查询仓库结构\", \"tool\": \"query_warehouse_structure\", \"type\": \"tool\", \"agent\": \"inventory_agent\", \"label\": \"库存查询专家\", \"result\": \"{\\\"仓库数\\\": 2, \\\"仓库结构\\\": [{\\\"仓库\\\": \\\"中央仓(WH001)\\\", \\\"地址\\\": \\\"四川…\", \"status\": \"done\", \"duration\": 0.05}, {\"seq\": 6, \"text\": \"库存查询专家完成搜索商品\", \"tool\": \"search_goods\", \"type\": \"tool\", \"agent\": \"inventory_agent\", \"label\": \"库存查询专家\", \"result\": \"{\\\"共匹配\\\": 1, \\\"商品列表\\\": [{\\\"goods_id\\\": 1, \\\"编码\\\": \\\"GOODS00…\", \"status\": \"done\", \"duration\": 0.17}, {\"seq\": 7, \"text\": \"库存查询专家完成搜索商品\", \"tool\": \"search_goods\", \"type\": \"tool\", \"agent\": \"inventory_agent\", \"label\": \"库存查询专家\", \"result\": \"{\\\"共匹配\\\": 1, \\\"商品列表\\\": [{\\\"goods_id\\\": 2, \\\"编码\\\": \\\"GOODS00…\", \"status\": \"done\", \"duration\": 0.09}, {\"to\": \"analysis_agent\", \"seq\": 8, \"from\": \"main_agent\", \"text\": \"预警分析专家已回交结果\", \"type\": \"dispatch\", \"agent\": \"main_agent\", \"label\": \"调度主管\", \"result\": \"## 一、效期/临期预警核查结论  **系统中目前不存在可供查询的效期类预警能力，因此无法进行临期库…\", \"status\": \"done\", \"duration\": 15.46}, {\"seq\": 9, \"text\": \"预警分析专家完成并回交结果\", \"type\": \"agent_done\", \"agent\": \"analysis_agent\", \"label\": \"预警分析专家\", \"status\": \"done\", \"duration\": 14.71}, {\"seq\": 10, \"text\": \"预警分析专家完成低库存预警\", \"tool\": \"query_low_stock\", \"type\": \"tool\", \"agent\": \"analysis_agent\", \"label\": \"预警分析专家\", \"result\": \"{\\\"低库存商品数\\\": 19, \\\"低库存列表\\\": [{\\\"商品\\\": \\\"三层快递纸箱 250*180*10…\", \"status\": \"done\", \"duration\": 0.09}, {\"seq\": 11, \"text\": \"预警分析专家完成补货建议\", \"tool\": \"generate_replenishment_advice\", \"type\": \"tool\", \"agent\": \"analysis_agent\", \"label\": \"预警分析专家\", \"result\": \"{\\\"低库存商品数\\\": 19, \\\"补货建议\\\": [{\\\"商品\\\": \\\"三层快递纸箱 250*180*100…\", \"status\": \"done\", \"duration\": 0.05}, {\"seq\": 12, \"text\": \"主管整合最终答复\", \"type\": \"summary\", \"agent\": \"main_agent\", \"label\": \"调度主管\", \"status\": \"done\", \"duration\": 0.0}]', '2026-11-11 16:22:34');
INSERT INTO `chat_message` VALUES (5, '9a6b9176-4637-4f33-a1b1-b2c191f872e8', 'user', '帮我创建一笔出库单草稿', NULL, NULL, '2026-11-11 16:23:27');
INSERT INTO `chat_message` VALUES (6, '9a6b9176-4637-4f33-a1b1-b2c191f872e8', 'assistant', '好的，创建出库单草稿需要先确认几项关键信息。请补充以下内容：\n\n| 需确认项 | 说明 |\n|---|---|\n| 出库类型 | 销售出库 / 调拨出库 / 其他出库（如报损、领用） |\n| 商品信息 | 商品编码或名称（可多个） |\n| 数量 | 每个商品的出库数量 |\n| 仓库/库位 | 从哪个仓库（库位）出库 |\n| 关联单据 | 是否关联销售订单、调拨单等（有则提供单号） |\n| 收件/收货方 | 客户或收货仓库信息（销售出库/调拨出库需要） |\n| 备注 | 其他说明（可选） |\n\n你可以直接按类似下面的方式发给我，我就能立即生成草稿：\n\n> 销售出库，商品 A001 数量 50、A002 数量 20，从「华东仓」出库，客户：XX 公司，关联销售订单 SO202401001\n\n另外提醒：草稿创建后需到 **出库单管理** 页面人工审核确认，才会正式生效并扣减库存。\n\n如果你不确定商品编码或可用库存，也可以告诉我商品名称，我先帮你查一下库存情况再建单。', 'main_agent', '[{\"seq\": 1, \"text\": \"主管正在分析问题\", \"type\": \"plan\", \"agent\": \"main_agent\", \"label\": \"调度主管\", \"status\": \"done\", \"duration\": 3.79}, {\"seq\": 2, \"text\": \"主管整合最终答复\", \"type\": \"summary\", \"agent\": \"main_agent\", \"label\": \"调度主管\", \"status\": \"done\", \"duration\": 0.0}]', '2026-11-11 16:23:33');
INSERT INTO `chat_message` VALUES (7, '9a6b9176-4637-4f33-a1b1-b2c191f872e8', 'user', '销售出库, GOODS002, 出2个, 哪个仓库有就出哪个, 不需要关联, 客户的话随便', NULL, NULL, '2026-11-11 16:24:25');
INSERT INTO `chat_message` VALUES (8, '9a6b9176-4637-4f33-a1b1-b2c191f872e8', 'assistant', '我先查一下 GOODS002 的库存分布，确认哪个仓库有货。库存确认：仅「中央仓」有货，共 189 条可用。我按中央仓 A-01-02 库位（可用 9 条）出库 2 条，现在创建草稿。客户字段必须用系统已有客户，你说了“随便”，我就选用系统中已存在的「杭州云脉信息技术有限公司」，继续建单。出库单草稿已创建成功 ✅\n\n## 出库单草稿信息\n\n| 项目 | 内容 |\n|---|---|\n| **单号** | **CK202611110001** |\n| 单据类型 | 销售出库 |\n| 客户 | 杭州云脉信息技术有限公司（系统已有客户） |\n| 仓库 | 中央仓 |\n| 总数量 | 2（条） |\n| 状态 | 草稿（未审核，库存未扣减） |\n| 创建时间 | 2026-11-11 16:24:50 |\n\n### 明细行\n\n| 商品 | 数量 | 批次 | 拣货库位 |\n|---|---|---|---|\n| USB-C 编织数据线 1米（GOODS002） | 2 | PC20261020A | A-01-02 |\n\n### 处理说明\n\n1. **仓库选择**：查询确认 GOODS002 仅「中央仓」有可用库存（A-01-01 可用 180、A-01-02 可用 9，合计 189 条）。按你的要求“哪个仓库有就出哪个”，选了中央仓，并就近从 **A-01-02** 拣货 2 条（拣后该库位剩 7 条），不打散 A-01-01 的整批库存。\n2. **客户字段**：原填的「零售散客」在系统中不存在，无法通过校验。按你“客户随便”的指示，改用系统内已有客户「杭州云脉信息技术有限公司」。\n3. **未关联单据**：已按你的要求建为独立出库单，无上游销售订单。\n4. **备注**：出库单草稿接口无备注字段，该项已忽略。\n5. **库存影响**：出库后 GOODS002 总可用将由 189 降至 187，仍高于安全库存下限 100，暂无补货压力。\n\n⚠️ **请注意**：该单目前仅为草稿，**尚未扣减库存**。请前往 **出库管理页面** 进行人工审核，审核通过后才会正式生效并执行库存扣减。', 'main_agent', '[{\"seq\": 1, \"text\": \"主管正在分析问题\", \"type\": \"plan\", \"agent\": \"main_agent\", \"label\": \"调度主管\", \"status\": \"done\", \"duration\": 1.11}, {\"to\": \"inventory_agent\", \"seq\": 2, \"from\": \"main_agent\", \"text\": \"库存查询专家已回交结果\", \"type\": \"dispatch\", \"agent\": \"main_agent\", \"label\": \"调度主管\", \"result\": \"**商品：GOODS002 — USB-C 编织数据线 1米（1米/60W/尼龙编织，单位：条）**…\", \"status\": \"done\", \"duration\": 3.78}, {\"seq\": 3, \"text\": \"库存查询专家完成并回交结果\", \"type\": \"agent_done\", \"agent\": \"inventory_agent\", \"label\": \"库存查询专家\", \"status\": \"done\", \"duration\": 3.51}, {\"seq\": 4, \"text\": \"库存查询专家完成搜索商品\", \"tool\": \"search_goods\", \"type\": \"tool\", \"agent\": \"inventory_agent\", \"label\": \"库存查询专家\", \"result\": \"{\\\"共匹配\\\": 1, \\\"商品列表\\\": [{\\\"goods_id\\\": 2, \\\"编码\\\": \\\"GOODS00…\", \"status\": \"done\", \"duration\": 0.09}, {\"seq\": 5, \"text\": \"库存查询专家完成查询实时库存\", \"tool\": \"query_inventory\", \"type\": \"tool\", \"agent\": \"inventory_agent\", \"label\": \"库存查询专家\", \"result\": \"{\\\"汇总\\\": {\\\"库存记录数\\\": 2, \\\"总在库量\\\": 189, \\\"总冻结量\\\": 0, \\\"总可用量\\\"…\", \"status\": \"done\", \"duration\": 0.1}, {\"to\": \"order_agent\", \"seq\": 6, \"from\": \"main_agent\", \"text\": \"单据管理专家已回交结果\", \"type\": \"dispatch\", \"agent\": \"main_agent\", \"label\": \"调度主管\", \"result\": \"## 处理结果：草稿未创建（客户信息校验不通过）  **卡点：系统中不存在客户「零售散客」**，创建…\", \"status\": \"done\", \"duration\": 13.65}, {\"seq\": 7, \"text\": \"单据管理专家完成并回交结果\", \"type\": \"agent_done\", \"agent\": \"order_agent\", \"label\": \"单据管理专家\", \"status\": \"done\", \"duration\": 12.82}, {\"seq\": 8, \"text\": \"单据管理专家完成查询出库单\", \"tool\": \"query_stock_out\", \"type\": \"tool\", \"agent\": \"order_agent\", \"label\": \"单据管理专家\", \"result\": \"{\\\"出库单数\\\": 2, \\\"出库单列表\\\": [{\\\"单号\\\": \\\"CK202610300002\\\", \\\"类型…\", \"status\": \"done\", \"duration\": 0.35}, {\"seq\": 9, \"text\": \"单据管理专家完成查询出库单\", \"tool\": \"query_stock_out\", \"type\": \"tool\", \"agent\": \"order_agent\", \"label\": \"单据管理专家\", \"result\": \"未查询到符合条件的出库单。\", \"status\": \"done\", \"duration\": 0.16}, {\"seq\": 10, \"text\": \"单据管理专家完成创建出库单草稿\", \"tool\": \"create_stock_out_draft\", \"type\": \"tool\", \"agent\": \"order_agent\", \"label\": \"单据管理专家\", \"result\": \"未找到客户「零售散客」。\", \"status\": \"done\", \"duration\": 0.34}, {\"seq\": 11, \"text\": \"单据管理专家完成查询出库单\", \"tool\": \"query_stock_out\", \"type\": \"tool\", \"agent\": \"order_agent\", \"label\": \"单据管理专家\", \"result\": \"未查询到符合条件的出库单。\", \"status\": \"done\", \"duration\": 0.63}, {\"seq\": 12, \"text\": \"单据管理专家完成查询出库单\", \"tool\": \"query_stock_out\", \"type\": \"tool\", \"agent\": \"order_agent\", \"label\": \"单据管理专家\", \"result\": \"未查询到符合条件的出库单。\", \"status\": \"done\", \"duration\": 0.51}, {\"seq\": 13, \"text\": \"单据管理专家完成查询入库单\", \"tool\": \"query_stock_in\", \"type\": \"tool\", \"agent\": \"order_agent\", \"label\": \"单据管理专家\", \"result\": \"未查询到符合条件的入库单\", \"status\": \"done\", \"duration\": 0.34}, {\"seq\": 14, \"text\": \"单据管理专家完成查询单据明细\", \"tool\": \"get_order_detail\", \"type\": \"tool\", \"agent\": \"order_agent\", \"label\": \"单据管理专家\", \"result\": \"{\\\"单号\\\": \\\"CK202610300002\\\", \\\"类型\\\": \\\"销售出库\\\", \\\"客户\\\": \\\"杭州云脉…\", \"status\": \"done\", \"duration\": 0.17}, {\"seq\": 15, \"text\": \"单据管理专家完成查询入库单\", \"tool\": \"query_stock_in\", \"type\": \"tool\", \"agent\": \"order_agent\", \"label\": \"单据管理专家\", \"result\": \"{\\\"入库单数\\\": 2, \\\"入库单列表\\\": [{\\\"单号\\\": \\\"RK202610290001\\\", \\\"类型…\", \"status\": \"done\", \"duration\": 0.18}, {\"to\": \"order_agent\", \"seq\": 16, \"from\": \"main_agent\", \"text\": \"单据管理专家已回交结果\", \"type\": \"dispatch\", \"agent\": \"main_agent\", \"label\": \"调度主管\", \"result\": \"销售出库单草稿已创建成功。  **单据摘要（提交调度主管）**  | 项目 | 内容 | |---|…\", \"status\": \"done\", \"duration\": 6.5}, {\"seq\": 17, \"text\": \"单据管理专家完成并回交结果\", \"type\": \"agent_done\", \"agent\": \"order_agent\", \"label\": \"单据管理专家\", \"status\": \"done\", \"duration\": 5.98}, {\"seq\": 18, \"text\": \"单据管理专家完成创建出库单草稿\", \"tool\": \"create_stock_out_draft\", \"type\": \"tool\", \"agent\": \"order_agent\", \"label\": \"单据管理专家\", \"result\": \"{\\\"创建成功\\\": true, \\\"单号\\\": \\\"CK202611110001\\\", \\\"类型\\\": \\\"销售出库…\", \"status\": \"done\", \"duration\": 0.34}, {\"seq\": 19, \"text\": \"单据管理专家完成查询单据明细\", \"tool\": \"get_order_detail\", \"type\": \"tool\", \"agent\": \"order_agent\", \"label\": \"单据管理专家\", \"result\": \"{\\\"单号\\\": \\\"CK202611110001\\\", \\\"类型\\\": \\\"销售出库\\\", \\\"客户\\\": \\\"杭州云脉…\", \"status\": \"done\", \"duration\": 0.09}, {\"seq\": 20, \"text\": \"主管整合最终答复\", \"type\": \"summary\", \"agent\": \"main_agent\", \"label\": \"调度主管\", \"status\": \"done\", \"duration\": 0.0}]', '2026-11-11 16:24:56');

-- ----------------------------
-- Table structure for chat_session
-- ----------------------------
DROP TABLE IF EXISTS `chat_session`;
CREATE TABLE `chat_session`  (
  `session_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '会话ID(前端UUID)',
  `user_id` int NOT NULL COMMENT '所属用户ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '新会话' COMMENT '会话标题(首条消息截断生成)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后活跃时间',
  PRIMARY KEY (`session_id`) USING BTREE,
  INDEX `idx_chat_session_user`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = 'AI会话' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_session
-- ----------------------------
INSERT INTO `chat_session` VALUES ('16756881-1451-48b6-963f-4096205b3e59', 1, '分析临期库存', '2026-11-11 16:22:01', '2026-11-11 16:22:34');
INSERT INTO `chat_session` VALUES ('50c0775e-935f-4091-8b7d-1b8f226240b9', 1, '查询库存低于安全线的商品', '2026-11-11 16:21:39', '2026-11-11 16:21:50');
INSERT INTO `chat_session` VALUES ('9a6b9176-4637-4f33-a1b1-b2c191f872e8', 1, '帮我创建一笔出库单草稿', '2026-11-11 16:23:27', '2026-11-11 16:24:56');

-- ----------------------------
-- Table structure for customer
-- ----------------------------
DROP TABLE IF EXISTS `customer`;
CREATE TABLE `customer`  (
  `customer_id` bigint NOT NULL AUTO_INCREMENT COMMENT '客户ID',
  `customer_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '客户名称',
  `contact` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '联系人',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '联系电话',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '地址',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建者',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`customer_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '客户' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of customer
-- ----------------------------
INSERT INTO `customer` VALUES (1, '深圳中科智联电子有限公司', '刘志明', '13811112222', '广东省深圳市南山区科技园科苑路15号', 'admin', '2026-10-02 09:20:00', '智能硬件方案商，月结15天');
INSERT INTO `customer` VALUES (2, '杭州云脉信息技术有限公司', '王芳', '13922223333', '浙江省杭州市西湖区文三路90号', 'admin', '2026-10-04 10:15:00', '软件服务商，办公设备采购大户');
INSERT INTO `customer` VALUES (3, '成都锦程商贸有限公司', '李建国', '13633334444', '四川省成都市高新区天府大道北段1700号', 'admin', '2026-10-07 14:30:00', '日用百货批发，现款现结');
INSERT INTO `customer` VALUES (4, '北京华宇建设工程有限公司', '张德福', '010-66667777', '北京市大兴区亦庄经济技术开发区荣华中路10号', 'admin', '2026-10-10 11:00:00', '项目制采购，需分批送货到工地');
INSERT INTO `customer` VALUES (5, '武汉三江机电设备有限公司', '陈红梅', '13755556666', '湖北省武汉市东湖新技术开发区光谷大道77号', 'admin', '2026-10-13 15:45:00', '机电设备集成商');
INSERT INTO `customer` VALUES (6, '苏州隆盛精密制造有限公司', '赵永刚', '13566667777', '江苏省苏州市工业园区星塘街200号', 'admin', '2026-10-16 09:50:00', '精密零部件定制，月订单稳定');
INSERT INTO `customer` VALUES (7, '广州市绿源家电连锁有限公司', '孙晓丽', '13877778888', '广东省广州市天河区体育西路维多利广场', 'admin', '2026-10-19 16:10:00', '连锁卖场，周六统一收货');
INSERT INTO `customer` VALUES (8, '青岛海诺进出口贸易有限公司', '周文杰', '0532-88889999', '山东省青岛市市南区香港中路20号', 'admin', '2026-10-22 10:05:00', '出口订单，包装要求严格');
INSERT INTO `customer` VALUES (9, '西安大唐百货批发中心', '吴建军', '13999990000', '陕西省西安市未央区凤城五路26号', 'admin', '2026-10-25 13:30:00', '货款逾期暂停合作');
INSERT INTO `customer` VALUES (10, '长沙湘江数控设备有限公司', '郑晓燕', '13600001111', '湖南省长沙市岳麓区麓谷高新区麓天路', 'admin', '2026-10-28 17:25:00', '数控设备厂商');

-- ----------------------------
-- Table structure for goods
-- ----------------------------
DROP TABLE IF EXISTS `goods`;
CREATE TABLE `goods`  (
  `goods_id` bigint NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `goods_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '商品编码',
  `goods_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '商品名称',
  `category_id` bigint NOT NULL COMMENT '商品分类ID',
  `spec` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '规格型号',
  `unit` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '基本单位(个/条/盒/米...)',
  `min_stock` int NOT NULL DEFAULT 0 COMMENT '安全库存下限(低库存预警依据)',
  `max_stock` int NULL DEFAULT NULL COMMENT '库存上限(超储预警依据, NULL=不设上限)',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`goods_id`) USING BTREE,
  UNIQUE INDEX `uk_goods_code`(`goods_code` ASC) USING BTREE,
  INDEX `idx_goods_category`(`category_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 25 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '商品' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of goods
-- ----------------------------
INSERT INTO `goods` VALUES (1, 'GOODS001', '快充充电器 20W 黑色', 2, '20W/USB-C/黑色', '个', 50, 500, '2026-10-30 10:00:00', '支持QC/PD协议');
INSERT INTO `goods` VALUES (2, 'GOODS002', 'USB-C 编织数据线 1米', 2, '1米/60W/尼龙编织', '条', 100, 1000, '2026-10-30 10:01:00', NULL);
INSERT INTO `goods` VALUES (3, 'GOODS003', '磨砂保护壳 iPhone 15', 2, '磨砂/黑色/全包', '个', 80, 600, '2026-10-30 10:02:00', NULL);
INSERT INTO `goods` VALUES (4, 'GOODS004', '贴片电容 100nF 0603', 3, '0603/50V/±10%', '盒', 20, 200, '2026-10-30 10:03:00', '每盒4000粒');
INSERT INTO `goods` VALUES (5, 'GOODS005', '贴片电阻 10KΩ 0805', 3, '0805/1%精度', '卷', 30, 300, '2026-10-30 10:04:00', '每卷5000粒');
INSERT INTO `goods` VALUES (6, 'GOODS006', '电解电容 470μF/25V', 3, '6.3x11mm/25V', '个', 200, 2000, '2026-10-30 10:05:00', '主板电源常用');
INSERT INTO `goods` VALUES (7, 'GOODS007', '无线蓝牙耳机 Pro', 1, '白色/蓝牙5.3', '副', 30, 300, '2026-10-30 10:06:00', '直接挂一级分类');
INSERT INTO `goods` VALUES (8, 'GOODS008', '智能手环 6', 1, '黑色/1.47英寸', '个', 20, 200, '2026-10-30 10:07:00', '直接挂一级分类');
INSERT INTO `goods` VALUES (9, 'GOODS009', '纯棉梭织面料 32S', 5, '32S/幅宽130cm/180g', '米', 200, NULL, '2026-10-30 10:08:00', '不设库存上限');
INSERT INTO `goods` VALUES (10, 'GOODS010', '涤塔夫四面弹面料', 5, '190T/幅宽150cm', '米', 150, 1500, '2026-10-30 10:09:00', NULL);
INSERT INTO `goods` VALUES (11, 'GOODS011', '涤纶针织罗纹布', 6, 'CJ40D/180g', '千克', 100, 800, '2026-10-30 10:10:00', NULL);
INSERT INTO `goods` VALUES (12, 'GOODS012', '三线卫衣布 380g', 6, '380g/㎡/全棉', '千克', 80, 600, '2026-10-30 10:11:00', NULL);
INSERT INTO `goods` VALUES (13, 'GOODS013', '每日坚果混合装 750g', 8, '750g/30袋装', '盒', 30, 300, '2026-10-30 10:12:00', '需关注保质期');
INSERT INTO `goods` VALUES (14, 'GOODS014', '苏打饼干 380g', 8, '380g/整箱', '盒', 40, 400, '2026-10-30 10:13:00', '易碎品轻拿轻放');
INSERT INTO `goods` VALUES (15, 'GOODS015', '矿泉水 550ml*24瓶', 7, '550ml/24瓶装', '箱', 50, 500, '2026-10-30 10:14:00', '直接挂一级分类');
INSERT INTO `goods` VALUES (16, 'GOODS016', '五层瓦楞纸箱 400*300*200', 10, '400*300*200mm/五层AA', '个', 500, 5000, '2026-10-30 10:15:00', NULL);
INSERT INTO `goods` VALUES (17, 'GOODS017', '三层快递纸箱 250*180*100', 10, '250*180*100mm/三层', '个', 800, 8000, '2026-10-30 10:16:00', '电商发货常用');
INSERT INTO `goods` VALUES (18, 'GOODS018', 'PE缠绕膜 50cm*300m', 11, '50cm*300m/2.5kg', '卷', 50, NULL, '2026-10-30 10:17:00', NULL);
INSERT INTO `goods` VALUES (19, 'GOODS019', '封箱胶带 48mm*150m', 11, '48mm*150m/透明', '卷', 200, 2000, '2026-10-30 10:18:00', NULL);
INSERT INTO `goods` VALUES (20, 'GOODS020', '深沟球轴承 6204-2RS', 12, '6204-2RS/铬钢/双面密封', '个', 40, 400, '2026-10-30 10:19:00', NULL);
INSERT INTO `goods` VALUES (21, 'GOODS021', '电动角磨机 850W', 12, '850W/100mm', '台', 5, 50, '2026-10-30 10:20:00', '含辅助手柄');

-- ----------------------------
-- Table structure for goods_category
-- ----------------------------
DROP TABLE IF EXISTS `goods_category`;
CREATE TABLE `goods_category`  (
  `category_id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `parent_id` bigint NOT NULL DEFAULT 0 COMMENT '父分类ID(0=顶级分类)',
  `category_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '分类名称',
  `sort` int NOT NULL DEFAULT 0 COMMENT '显示排序',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`category_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '商品分类' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of goods_category
-- ----------------------------
INSERT INTO `goods_category` VALUES (1, 0, '电子产品', 1, '2026-10-30 09:00:00', '数码电子类商品');
INSERT INTO `goods_category` VALUES (2, 1, '手机配件', 1, '2026-10-30 09:01:00', '充电器、数据线、保护壳');
INSERT INTO `goods_category` VALUES (3, 1, '电子元器件', 2, '2026-10-30 09:02:00', '芯片、电容、电阻');
INSERT INTO `goods_category` VALUES (4, 0, '服装面料', 2, '2026-10-30 09:03:00', '纺织类原材料');
INSERT INTO `goods_category` VALUES (5, 4, '梭织面料', 1, '2026-10-30 09:04:00', '纯棉、涤纶');
INSERT INTO `goods_category` VALUES (6, 4, '针织面料', 2, '2026-10-30 09:05:00', '卫衣布、罗纹');
INSERT INTO `goods_category` VALUES (7, 0, '食品饮料', 3, '2026-10-30 09:06:00', '需关注保质期管理');
INSERT INTO `goods_category` VALUES (8, 7, '休闲食品', 1, '2026-10-30 09:07:00', '饼干、坚果');
INSERT INTO `goods_category` VALUES (9, 0, '包装耗材', 4, '2026-10-30 09:08:00', NULL);
INSERT INTO `goods_category` VALUES (10, 9, '纸箱纸盒', 1, '2026-10-30 09:09:00', '各规格瓦楞纸箱');
INSERT INTO `goods_category` VALUES (11, 9, '缠绕膜胶带', 2, '2026-10-30 09:10:00', NULL);
INSERT INTO `goods_category` VALUES (12, 0, '五金机电', 5, '2026-10-30 09:11:00', '轴承、电动工具');

-- ----------------------------
-- Table structure for inventory
-- ----------------------------
DROP TABLE IF EXISTS `inventory`;
CREATE TABLE `inventory`  (
  `inventory_id` bigint NOT NULL AUTO_INCREMENT COMMENT '库存ID',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID',
  `location_id` bigint NOT NULL COMMENT '库位ID',
  `goods_id` bigint NOT NULL COMMENT '商品ID',
  `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '批次号(无批次商品存空串)',
  `qty` int NOT NULL DEFAULT 0 COMMENT '在库数量',
  `frozen_qty` int NOT NULL DEFAULT 0 COMMENT '冻结数量(P1预留), 可用数量=qty-frozen_qty',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后变动时间(数据库自动维护)',
  PRIMARY KEY (`inventory_id`) USING BTREE,
  UNIQUE INDEX `uk_inv`(`warehouse_id` ASC, `location_id` ASC, `goods_id` ASC, `batch_no` ASC) USING BTREE,
  INDEX `idx_inv_goods`(`goods_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '实时库存' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of inventory
-- ----------------------------
INSERT INTO `inventory` VALUES (1, 1, 1, 1, 'PC20261020A', 80, 0, '2026-10-29 10:00:00', '2026-11-06 14:25:45');
INSERT INTO `inventory` VALUES (2, 1, 1, 2, 'PC20261020A', 180, 0, '2026-10-29 10:00:00', '2026-11-08 14:19:36');
INSERT INTO `inventory` VALUES (3, 1, 2, 2, 'PC20261020A', 9, 0, '2026-11-08 14:19:36', '2026-11-09 18:07:04');

-- ----------------------------
-- Table structure for inventory_log
-- ----------------------------
DROP TABLE IF EXISTS `inventory_log`;
CREATE TABLE `inventory_log`  (
  `log_id` bigint NOT NULL AUTO_INCREMENT COMMENT '流水ID',
  `biz_type` tinyint NOT NULL COMMENT '业务类型(1入库 2出库 3调整 4移库 5盘点)',
  `biz_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '业务单号',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID',
  `location_id` bigint NOT NULL COMMENT '库位ID',
  `goods_id` bigint NOT NULL COMMENT '商品ID',
  `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '批次号',
  `before_qty` int NOT NULL COMMENT '变动前数量',
  `change_qty` int NOT NULL COMMENT '变动数量(入库+ 出库-)',
  `after_qty` int NOT NULL COMMENT '变动后数量',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`log_id`) USING BTREE,
  INDEX `idx_log_goods_time`(`goods_id` ASC, `create_time` ASC) USING BTREE,
  INDEX `idx_log_biz_no`(`biz_no` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '库存流水' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of inventory_log
-- ----------------------------
INSERT INTO `inventory_log` VALUES (1, 1, 'RK202610290001', 1, 1, 1, 'PC20261020A', 0, 100, 100, '2026-10-29 10:00:00');
INSERT INTO `inventory_log` VALUES (2, 1, 'RK202610290001', 1, 1, 2, 'PC20261020A', 0, 200, 200, '2026-10-29 10:00:00');
INSERT INTO `inventory_log` VALUES (3, 2, 'CK202610300001', 1, 1, 1, 'PC20261020A', 100, -20, 80, '2026-10-30 18:30:00');
INSERT INTO `inventory_log` VALUES (4, 3, 'TZ202611080001', 1, 1, 2, 'PC20261020A', 200, -10, 190, '2026-11-08 11:16:13');
INSERT INTO `inventory_log` VALUES (5, 4, 'YK202611080001', 1, 1, 2, 'PC20261020A', 190, -10, 180, '2026-11-08 14:19:36');
INSERT INTO `inventory_log` VALUES (6, 4, 'YK202611080001', 1, 2, 2, 'PC20261020A', 0, 10, 10, '2026-11-08 14:19:36');
INSERT INTO `inventory_log` VALUES (7, 5, 'PD202611080001', 1, 2, 2, 'PC20261020A', 10, -1, 9, '2026-11-08 16:09:24');

-- ----------------------------
-- Table structure for location
-- ----------------------------
DROP TABLE IF EXISTS `location`;
CREATE TABLE `location`  (
  `location_id` bigint NOT NULL AUTO_INCREMENT COMMENT '库位ID',
  `area_id` bigint NOT NULL COMMENT '所属库区ID',
  `location_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '库位编码(库区内唯一)',
  `location_type` tinyint NOT NULL COMMENT '库位类型(1存储 2拣货 3暂存 4不合格)',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`location_id`) USING BTREE,
  UNIQUE INDEX `uk_location_code`(`area_id` ASC, `location_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '库位' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of location
-- ----------------------------
INSERT INTO `location` VALUES (1, 1, 'A-01-01', 1, '2026-10-30 09:15:00', NULL);
INSERT INTO `location` VALUES (2, 1, 'A-01-02', 1, '2026-10-30 09:16:00', NULL);
INSERT INTO `location` VALUES (3, 1, 'A-01-03', 1, '2026-10-30 09:17:00', NULL);
INSERT INTO `location` VALUES (4, 2, 'A-02-01', 1, '2026-10-30 09:18:00', NULL);
INSERT INTO `location` VALUES (5, 3, 'P-01-01', 2, '2026-10-30 09:19:00', NULL);
INSERT INTO `location` VALUES (6, 3, 'P-01-02', 2, '2026-10-30 09:20:00', NULL);
INSERT INTO `location` VALUES (7, 4, 'S-01-01', 3, '2026-10-30 09:21:00', '收货口暂存位');
INSERT INTO `location` VALUES (8, 5, 'N-01-01', 4, '2026-10-30 09:22:00', '隔离货架');
INSERT INTO `location` VALUES (9, 6, 'B-01-01', 1, '2026-10-30 09:23:00', NULL);
INSERT INTO `location` VALUES (10, 6, 'B-01-02', 1, '2026-10-30 09:24:00', NULL);
INSERT INTO `location` VALUES (11, 7, 'R-01-01', 1, '2026-10-30 09:25:00', '退货暂存位');

-- ----------------------------
-- Table structure for menu
-- ----------------------------
DROP TABLE IF EXISTS `menu`;
CREATE TABLE `menu`  (
  `menu_id` int NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '菜单名称',
  `parent_id` int NULL DEFAULT 0 COMMENT '父菜单ID',
  `menu_sort` int NOT NULL COMMENT '菜单排序',
  `path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '路由地址',
  `component` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '组件路径',
  `menu_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '菜单类型(M目录 C菜单)',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '菜单图标',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`menu_id`) USING BTREE,
  UNIQUE INDEX `menu_id`(`menu_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 26 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '菜单' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of menu
-- ----------------------------
INSERT INTO `menu` VALUES (1, '系统管理', 0, 99, 'system', NULL, 'M', '系统管理', '2026-01-25 17:48:15');
INSERT INTO `menu` VALUES (2, '用户管理', 1, 1, 'users', 'system/user/index', 'C', '用户管理', '2026-01-25 17:48:16');
INSERT INTO `menu` VALUES (3, '角色管理', 1, 2, 'role', 'system/role/index', 'C', '角色管理', '2026-01-26 17:23:54');
INSERT INTO `menu` VALUES (4, '菜单管理', 1, 3, 'menu', 'system/menu/index', 'C', '菜单管理', '2026-01-26 17:25:07');
INSERT INTO `menu` VALUES (5, '首页', 0, 1, 'index', 'system/index', 'C', '首页', '2026-01-28 20:01:23');
INSERT INTO `menu` VALUES (6, '基础数据', 0, 2, 'wms', '', 'M', '基础数据', '2026-11-03 21:31:03');
INSERT INTO `menu` VALUES (7, '供应商管理', 6, 1, 'supplier', 'wms/supplier/index', 'C', '供应商管理', '2026-11-04 14:41:13');
INSERT INTO `menu` VALUES (8, '客户管理', 6, 2, 'customer', 'wms/customer/index', 'C', '客户管理', '2026-11-04 18:18:58');
INSERT INTO `menu` VALUES (9, '商品分类', 6, 3, 'category', 'wms/category/index', 'C', '商品分类', '2026-11-04 20:51:03');
INSERT INTO `menu` VALUES (10, '商品管理', 6, 4, 'goods', 'wms/goods/index', 'C', '商品管理', '2026-11-05 10:37:11');
INSERT INTO `menu` VALUES (11, '仓库管理', 6, 5, 'warehouse', 'wms/warehouse/index', 'C', '仓库管理', '2026-11-05 17:47:15');
INSERT INTO `menu` VALUES (12, '入库管理', 0, 3, 'stock', '', 'M', '入库管理', '2026-11-06 13:53:47');
INSERT INTO `menu` VALUES (13, '入库单', 12, 1, 'stockIn', 'wms/stockIn/index', 'C', '入库管理', '2026-11-06 13:54:28');
INSERT INTO `menu` VALUES (14, '出库管理', 0, 4, 'out', '', 'M', '出库管理', '2026-11-06 14:29:55');
INSERT INTO `menu` VALUES (15, '出库单', 14, 1, 'stockOut', 'wms/stockOut/index', 'C', '出库管理', '2026-11-06 14:30:30');
INSERT INTO `menu` VALUES (16, '库存管理', 0, 5, 'inv', '', 'M', '库存管理', '2026-11-06 16:11:36');
INSERT INTO `menu` VALUES (17, '实时库存', 16, 1, 'inventory', 'wms/inventory/index', 'C', '库存管理', '2026-11-06 16:12:17');
INSERT INTO `menu` VALUES (18, '库存流水', 16, 2, 'inventoryLog', 'wms/inventory/log', 'C', '库存管理', '2026-11-06 16:12:49');
INSERT INTO `menu` VALUES (19, '库存调整', 16, 3, 'stockAdjust', 'wms/stockAdjust/index', 'C', '库存管理', '2026-11-08 11:13:58');
INSERT INTO `menu` VALUES (20, '移库管理', 16, 4, 'stockMove', 'wms/stockMove/index', 'C', '库存管理', '2026-11-08 14:16:31');
INSERT INTO `menu` VALUES (21, '盘点管理', 0, 6, 'check', '', 'M', '盘点管理', '2026-11-08 15:59:50');
INSERT INTO `menu` VALUES (22, '盘点单', 21, 1, 'stockCheck', 'wms/stockCheck/index', 'C', '盘点单', '2026-11-08 16:00:50');
INSERT INTO `menu` VALUES (23, '库存预警', 16, 5, 'warning', 'wms/warning/index', 'C', '库存预警', '2026-11-09 16:27:30');
INSERT INTO `menu` VALUES (24, '库存冻结', 16, 6, 'stockFreeze', 'wms/stockFreeze/index', 'C', '库存冻结', '2026-11-09 17:52:24');
INSERT INTO `menu` VALUES (25, '仓储多Agent', 0, 7, 'aiAgent', 'agent/index', 'C', '仓储多Agent', '2026-11-11 16:21:13');

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role`  (
  `role_id` int NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '角色名称',
  `role_sort` int NOT NULL COMMENT '显示排序',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT '' COMMENT '备注',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`role_id`) USING BTREE,
  UNIQUE INDEX `role_id`(`role_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '角色' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of role
-- ----------------------------
INSERT INTO `role` VALUES (1, 'admin', 1, '超级管理员', '2026-01-22 17:41:30');
INSERT INTO `role` VALUES (3, 'warehouse_admin', 3, '仓管员', '2026-11-09 21:15:47');
INSERT INTO `role` VALUES (4, 'auditor', 4, '审核员', '2026-11-09 21:16:48');

-- ----------------------------
-- Table structure for role_menu
-- ----------------------------
DROP TABLE IF EXISTS `role_menu`;
CREATE TABLE `role_menu`  (
  `role_id` int NOT NULL COMMENT '角色ID',
  `menu_id` int NOT NULL COMMENT '菜单ID',
  INDEX `fk_role_menu_role`(`role_id` ASC) USING BTREE,
  INDEX `fk_role_menu_menu`(`menu_id` ASC) USING BTREE,
  CONSTRAINT `fk_role_menu_menu` FOREIGN KEY (`menu_id`) REFERENCES `menu` (`menu_id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_role_menu_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`role_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '角色菜单关联' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of role_menu
-- ----------------------------
INSERT INTO `role_menu` VALUES (3, 21);
INSERT INTO `role_menu` VALUES (3, 22);
INSERT INTO `role_menu` VALUES (3, 16);
INSERT INTO `role_menu` VALUES (3, 17);
INSERT INTO `role_menu` VALUES (3, 18);
INSERT INTO `role_menu` VALUES (3, 19);
INSERT INTO `role_menu` VALUES (3, 20);
INSERT INTO `role_menu` VALUES (3, 23);
INSERT INTO `role_menu` VALUES (3, 24);
INSERT INTO `role_menu` VALUES (3, 14);
INSERT INTO `role_menu` VALUES (3, 15);
INSERT INTO `role_menu` VALUES (3, 12);
INSERT INTO `role_menu` VALUES (3, 13);
INSERT INTO `role_menu` VALUES (3, 6);
INSERT INTO `role_menu` VALUES (3, 7);
INSERT INTO `role_menu` VALUES (3, 8);
INSERT INTO `role_menu` VALUES (3, 9);
INSERT INTO `role_menu` VALUES (3, 10);
INSERT INTO `role_menu` VALUES (3, 11);
INSERT INTO `role_menu` VALUES (3, 5);
INSERT INTO `role_menu` VALUES (4, 5);
INSERT INTO `role_menu` VALUES (4, 12);
INSERT INTO `role_menu` VALUES (4, 13);
INSERT INTO `role_menu` VALUES (4, 14);
INSERT INTO `role_menu` VALUES (4, 15);
INSERT INTO `role_menu` VALUES (4, 23);
INSERT INTO `role_menu` VALUES (4, 16);
INSERT INTO `role_menu` VALUES (4, 17);
INSERT INTO `role_menu` VALUES (4, 18);
INSERT INTO `role_menu` VALUES (4, 21);
INSERT INTO `role_menu` VALUES (4, 22);

-- ----------------------------
-- Table structure for stock_adjust
-- ----------------------------
DROP TABLE IF EXISTS `stock_adjust`;
CREATE TABLE `stock_adjust`  (
  `adjust_id` bigint NOT NULL AUTO_INCREMENT COMMENT '调整单ID',
  `adjust_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '调整单号(TZ+yyyyMMdd+4位流水)',
  `adjust_type` tinyint NOT NULL COMMENT '调整类型(1报损 2报溢 3赠品 4盘盈 5盘亏 6其他)',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID(关联warehouse.warehouse_id)',
  `location_id` bigint NOT NULL COMMENT '库位ID(关联location.location_id)',
  `goods_id` bigint NOT NULL COMMENT '商品ID(关联goods.goods_id)',
  `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '批次号(无批次商品存空串, 与inventory表约定一致)',
  `qty` int NOT NULL COMMENT '调整数量(带符号: 报损/盘亏为负, 报溢/赠品/盘盈为正)',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '调整原因',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态(0草稿 1待审核 2已审核 3已执行 4已取消)',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '制单人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`adjust_id`) USING BTREE,
  UNIQUE INDEX `uk_adjust_no`(`adjust_no` ASC) USING BTREE,
  INDEX `idx_adjust_goods`(`goods_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '库存调整单' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of stock_adjust
-- ----------------------------
INSERT INTO `stock_adjust` VALUES (1, 'TZ202611080001', 1, 1, 1, 2, 'PC20261020A', -10, '损坏报损', 3, 'admin', '2026-11-08 11:15:13', '');

-- ----------------------------
-- Table structure for stock_check
-- ----------------------------
DROP TABLE IF EXISTS `stock_check`;
CREATE TABLE `stock_check`  (
  `check_id` bigint NOT NULL AUTO_INCREMENT COMMENT '盘点单ID',
  `check_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '盘点单号(PD+yyyyMMdd+4位流水)',
  `scope` tinyint NOT NULL COMMENT '盘点范围(1全仓 2按库区 3按商品分类 4按指定商品)',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID(关联warehouse.warehouse_id)',
  `area_id` bigint NULL DEFAULT NULL COMMENT '库区ID(scope=2时必填, 关联area.area_id, 其余范围存NULL)',
  `category_id` bigint NULL DEFAULT NULL COMMENT '商品分类ID(scope=3时必填, 含子分类, 关联goods_category.category_id, 其余范围存NULL)',
  `goods_ids` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '指定商品ID集合(scope=4时必填, 逗号分隔, 仅创建时生成快照用, 其余范围存NULL)',
  `total_items` int NOT NULL DEFAULT 0 COMMENT '盘点明细条数(快照时固化)',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态(0待盘点 1盘点中 2待审核 3已完成 4已取消)',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '制单人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`check_id`) USING BTREE,
  UNIQUE INDEX `uk_check_no`(`check_no` ASC) USING BTREE,
  INDEX `idx_check_warehouse`(`warehouse_id` ASC) USING BTREE,
  INDEX `idx_check_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '盘点单' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of stock_check
-- ----------------------------
INSERT INTO `stock_check` VALUES (2, 'PD202611080001', 1, 1, NULL, NULL, NULL, 3, 3, 'admin', '2026-11-08 16:02:09', '');

-- ----------------------------
-- Table structure for stock_check_item
-- ----------------------------
DROP TABLE IF EXISTS `stock_check_item`;
CREATE TABLE `stock_check_item`  (
  `item_id` bigint NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `check_id` bigint NOT NULL COMMENT '盘点单ID(关联stock_check.check_id)',
  `goods_id` bigint NOT NULL COMMENT '商品ID(关联goods.goods_id)',
  `location_id` bigint NOT NULL COMMENT '库位ID(关联location.location_id)',
  `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '批次号(无批次商品存空串, 与inventory表约定一致)',
  `book_qty` int NOT NULL COMMENT '账面数量(创建时快照固化)',
  `actual_qty` int NULL DEFAULT NULL COMMENT '实盘数量(未录入为NULL)',
  `diff_qty` int NULL DEFAULT NULL COMMENT '差异数量(实盘-账面, 提交时计算)',
  PRIMARY KEY (`item_id`) USING BTREE,
  INDEX `idx_item_check`(`check_id` ASC) USING BTREE,
  INDEX `idx_item_goods`(`goods_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '盘点单明细' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of stock_check_item
-- ----------------------------
INSERT INTO `stock_check_item` VALUES (4, 2, 1, 1, 'PC20261020A', 80, 80, 0);
INSERT INTO `stock_check_item` VALUES (5, 2, 2, 1, 'PC20261020A', 180, 180, 0);
INSERT INTO `stock_check_item` VALUES (6, 2, 2, 2, 'PC20261020A', 10, 9, -1);

-- ----------------------------
-- Table structure for stock_freeze
-- ----------------------------
DROP TABLE IF EXISTS `stock_freeze`;
CREATE TABLE `stock_freeze`  (
  `freeze_id` bigint NOT NULL AUTO_INCREMENT COMMENT '冻结单ID',
  `freeze_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '冻结单号(DJ+yyyyMMdd+4位流水)',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID(关联warehouse.warehouse_id)',
  `location_id` bigint NOT NULL COMMENT '库位ID(关联location.location_id)',
  `goods_id` bigint NOT NULL COMMENT '商品ID(关联goods.goods_id)',
  `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '批次号(无批次商品存空串, 与inventory表约定一致)',
  `qty` int NOT NULL COMMENT '冻结数量(正数)',
  `unfreeze_qty` int NOT NULL DEFAULT 0 COMMENT '累计已解冻数量(0 ≤ unfreeze_qty ≤ qty, 累计等于qty时状态翻为已解冻)',
  `freeze_type` tinyint NOT NULL COMMENT '冻结类型(1质量存疑 2客诉 3待报废 4其他)',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '冻结原因说明',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态(0冻结中 1已解冻)',
  `unfreeze_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '解冻人(最后一次解冻)',
  `unfreeze_time` datetime NULL DEFAULT NULL COMMENT '解冻时间(最后一次解冻)',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '冻结人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '冻结时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`freeze_id`) USING BTREE,
  UNIQUE INDEX `uk_freeze_no`(`freeze_no` ASC) USING BTREE,
  INDEX `idx_freeze_goods`(`goods_id` ASC) USING BTREE,
  INDEX `idx_freeze_warehouse`(`warehouse_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '库存冻结记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of stock_freeze
-- ----------------------------
INSERT INTO `stock_freeze` VALUES (3, 'DJ202611090001', 1, 2, 2, 'PC20261020A', 5, 5, 3, '进水', 1, 'admin', '2026-11-09 18:07:05', 'admin', '2026-11-09 18:05:49', '');

-- ----------------------------
-- Table structure for stock_in
-- ----------------------------
DROP TABLE IF EXISTS `stock_in`;
CREATE TABLE `stock_in`  (
  `stock_in_id` bigint NOT NULL AUTO_INCREMENT COMMENT '入库单ID',
  `stock_in_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '入库单号(RK+日期+4位流水)',
  `in_type` int NOT NULL COMMENT '入库类型(1采购入库 2销售退货入库 3调拨入库 4其他入库)',
  `biz_id` bigint NULL DEFAULT NULL COMMENT '往来对象ID(采购=供应商ID, 退货=客户ID, 调拨/其他=NULL)',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID',
  `total_qty` int NOT NULL DEFAULT 0 COMMENT '总数量(明细汇总)',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态(0草稿 1待审核 2已审核 3已入库 4已取消)',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '制单人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`stock_in_id`) USING BTREE,
  UNIQUE INDEX `uk_stock_in_no`(`stock_in_no` ASC) USING BTREE,
  INDEX `idx_stock_in_warehouse`(`warehouse_id` ASC) USING BTREE,
  INDEX `idx_stock_in_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '入库单' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of stock_in
-- ----------------------------
INSERT INTO `stock_in` VALUES (1, 'RK202610290001', 1, 3, 1, 300, 3, 'admin', '2026-11-09 09:30:00', '电子元器件首批采购入库');
INSERT INTO `stock_in` VALUES (2, 'RK202610300001', 1, 10, 1, 50, 1, 'admin', '2026-10-30 09:00:00', '食品日化补货, 待审核');

-- ----------------------------
-- Table structure for stock_in_item
-- ----------------------------
DROP TABLE IF EXISTS `stock_in_item`;
CREATE TABLE `stock_in_item`  (
  `item_id` bigint NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `stock_in_id` bigint NOT NULL COMMENT '入库单ID',
  `goods_id` bigint NOT NULL COMMENT '商品ID',
  `qty` int NOT NULL COMMENT '入库数量',
  `price` decimal(12, 2) NULL DEFAULT NULL COMMENT '单价(选填)',
  `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '批次号(选填, 未填存空串)',
  `production_date` date NULL DEFAULT NULL COMMENT '生产日期(选填)',
  `expire_date` date NULL DEFAULT NULL COMMENT '失效日期(选填)',
  `location_id` bigint NOT NULL COMMENT '上架库位ID',
  PRIMARY KEY (`item_id`) USING BTREE,
  INDEX `idx_item_stock_in`(`stock_in_id` ASC) USING BTREE,
  INDEX `idx_item_goods`(`goods_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '入库单明细' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of stock_in_item
-- ----------------------------
INSERT INTO `stock_in_item` VALUES (1, 1, 1, 100, 25.50, 'PC20261020A', '2026-10-20', '2027-10-20', 1);
INSERT INTO `stock_in_item` VALUES (2, 1, 2, 200, 8.00, 'PC20261020A', '2026-10-20', '2027-10-20', 1);
INSERT INTO `stock_in_item` VALUES (3, 2, 13, 30, 45.00, 'SC20261018', '2026-10-18', '2027-04-18', 4);
INSERT INTO `stock_in_item` VALUES (4, 2, 14, 20, 12.00, 'SC20261018', '2026-10-18', '2027-03-18', 4);

-- ----------------------------
-- Table structure for stock_move
-- ----------------------------
DROP TABLE IF EXISTS `stock_move`;
CREATE TABLE `stock_move`  (
  `move_id` bigint NOT NULL AUTO_INCREMENT COMMENT '移库单ID',
  `move_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '移库单号(YK+yyyyMMdd+4位流水)',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID(关联warehouse.warehouse_id)',
  `goods_id` bigint NOT NULL COMMENT '商品ID(关联goods.goods_id)',
  `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '批次号(无批次商品存空串, 与inventory表约定一致)',
  `from_location_id` bigint NOT NULL COMMENT '源库位ID(关联location.location_id)',
  `to_location_id` bigint NOT NULL COMMENT '目标库位ID(关联location.location_id)',
  `qty` int NOT NULL COMMENT '移库数量(正数)',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态(0待移库 1已完成 2已取消)',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '制单人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`move_id`) USING BTREE,
  UNIQUE INDEX `uk_move_no`(`move_no` ASC) USING BTREE,
  INDEX `idx_move_goods`(`goods_id` ASC) USING BTREE,
  INDEX `idx_move_warehouse`(`warehouse_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '移库单' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of stock_move
-- ----------------------------
INSERT INTO `stock_move` VALUES (1, 'YK202611080001', 1, 2, 'PC20261020A', 1, 2, 10, 1, 'admin', '2026-11-08 14:19:17', '');

-- ----------------------------
-- Table structure for stock_out
-- ----------------------------
DROP TABLE IF EXISTS `stock_out`;
CREATE TABLE `stock_out`  (
  `stock_out_id` bigint NOT NULL AUTO_INCREMENT COMMENT '出库单ID',
  `stock_out_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '出库单号(CK+日期+4位流水)',
  `out_type` int NOT NULL COMMENT '出库类型(1销售出库 2调拨出库 3报废出库 4其他出库)',
  `customer_id` bigint NULL DEFAULT NULL COMMENT '客户ID(销售出库=customer.customer_id, 调拨/报废/其他=NULL)',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID(关联warehouse.warehouse_id)',
  `total_qty` int NOT NULL DEFAULT 0 COMMENT '总数量(明细汇总)',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态(0草稿 1待审核 2已审核 3已出库 4已取消)',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '制单人',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`stock_out_id`) USING BTREE,
  UNIQUE INDEX `uk_stock_out_no`(`stock_out_no` ASC) USING BTREE,
  INDEX `idx_stock_out_warehouse`(`warehouse_id` ASC) USING BTREE,
  INDEX `idx_stock_out_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '出库单' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of stock_out
-- ----------------------------
INSERT INTO `stock_out` VALUES (1, 'CK202610300001', 1, 1, 1, 20, 3, 'admin', '2026-10-30 18:30:00', '首批销售出库');
INSERT INTO `stock_out` VALUES (2, 'CK202610300002', 1, 2, 1, 50, 0, 'admin', '2026-10-30 18:40:00', '待提交审核');
INSERT INTO `stock_out` VALUES (3, 'CK202611110001', 1, 2, 1, 2, 0, 'AI助手', '2026-11-11 16:24:50', NULL);

-- ----------------------------
-- Table structure for stock_out_item
-- ----------------------------
DROP TABLE IF EXISTS `stock_out_item`;
CREATE TABLE `stock_out_item`  (
  `item_id` bigint NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `stock_out_id` bigint NOT NULL COMMENT '出库单ID(关联stock_out.stock_out_id)',
  `goods_id` bigint NOT NULL COMMENT '商品ID(关联goods.goods_id)',
  `qty` int NOT NULL COMMENT '出库数量',
  `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL DEFAULT '' COMMENT '批次号(选填, 未填存空串)',
  `location_id` bigint NOT NULL COMMENT '拣货库位ID(关联location.location_id)',
  PRIMARY KEY (`item_id`) USING BTREE,
  INDEX `idx_item_stock_out`(`stock_out_id` ASC) USING BTREE,
  INDEX `idx_item_goods`(`goods_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '出库单明细' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of stock_out_item
-- ----------------------------
INSERT INTO `stock_out_item` VALUES (1, 1, 1, 20, 'PC20261020A', 1);
INSERT INTO `stock_out_item` VALUES (2, 2, 2, 50, 'PC20261020A', 1);
INSERT INTO `stock_out_item` VALUES (3, 3, 2, 2, 'PC20261020A', 2);

-- ----------------------------
-- Table structure for supplier
-- ----------------------------
DROP TABLE IF EXISTS `supplier`;
CREATE TABLE `supplier`  (
  `supplier_id` bigint NOT NULL AUTO_INCREMENT COMMENT '供应商ID',
  `supplier_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '供应商编码',
  `supplier_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '供应商名称',
  `contact` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '联系人',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '联系电话',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '地址',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态(0停用 1启用)',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建者',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '更新者',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`supplier_id`) USING BTREE,
  UNIQUE INDEX `uk_supplier_code`(`supplier_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '供应商' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of supplier
-- ----------------------------
INSERT INTO `supplier` VALUES (1, 'SUP001', '华东钢铁贸易有限公司', '张伟', '13812345678', '上海市宝山区铁山路188号', 1, 'admin', '2026-10-01 09:15:00', NULL, '2026-11-03 21:03:30', '主打螺纹钢、角钢，月结30天');
INSERT INTO `supplier` VALUES (2, 'SUP002', '广州塑胶原料有限公司', '李娜', '13923456789', '广东省广州市黄埔区科学大道52号', 1, 'admin', '2026-10-03 10:30:00', NULL, '2026-11-03 21:03:30', 'ABS、PP原料稳定供货');
INSERT INTO `supplier` VALUES (3, 'SUP003', '深圳市华芯电子元器件有限公司', '王强', '13634567890', '广东省深圳市南山区科技园南区12栋', 1, 'admin', '2026-10-06 14:20:00', NULL, '2026-11-03 21:03:30', '芯片、电容需提前两周下单');
INSERT INTO `supplier` VALUES (4, 'SUP004', '京诚五金机电批发部', '陈静', '010-56781234', '北京市丰台区成寿寺路甲12号', 1, 'admin', '2026-10-09 11:00:00', NULL, '2026-11-03 21:03:30', NULL);
INSERT INTO `supplier` VALUES (5, 'SUP005', '苏州锦华纺织面料厂', '刘洋', '13745678901', '江苏省苏州市吴中区东吴南路299号', 1, 'admin', '2026-10-12 15:45:00', NULL, '2026-11-03 21:03:30', '纯棉、涤纶面料，支持小批量');
INSERT INTO `supplier` VALUES (6, 'SUP006', '杭州安稳包装材料有限公司', '赵敏', '13556789012', '浙江省杭州市余杭区良渚街道7号桥', 1, 'admin', '2026-10-15 09:50:00', NULL, '2026-11-03 21:03:30', '纸箱、缠绕膜，当日达');
INSERT INTO `supplier` VALUES (7, 'SUP007', '东莞市精工机械配件厂', '孙磊', '13867890123', '广东省东莞市长安镇霄边社区工业区', 1, 'admin', '2026-10-18 16:10:00', NULL, '2026-11-03 21:03:30', '轴承、联轴器可定制');
INSERT INTO `supplier` VALUES (8, 'SUP008', '蜀汉化工原料贸易有限公司', '周涛', '13978901234', '四川省成都市青白江区工业集中发展区', 1, 'admin', '2026-10-21 10:05:00', NULL, '2026-11-03 21:03:30', '危化品，需专车运输');
INSERT INTO `supplier` VALUES (9, 'SUP009', '江城汽车零部件供应商', '吴桂芳', '027-87654321', '湖北省武汉市武汉经济技术开发区车城大道', 0, 'admin', '2026-10-24 13:30:00', NULL, '2026-11-03 21:03:30', '合同到期暂停合作，暂停新采购入库');
INSERT INTO `supplier` VALUES (10, 'SUP010', '甬城日用百货批发部', '郑浩', '13789012345', '浙江省宁波市鄞州区中兴路518号', 1, 'admin', '2026-10-27 17:25:00', NULL, '2026-11-03 21:03:30', NULL);

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `user_id` int NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '用户名',
  `sex` int NULL DEFAULT NULL COMMENT '用户性别(0男 1女)',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '头像',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '密码',
  `role_id` int NOT NULL DEFAULT 2 COMMENT '角色ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `fk_user_role`(`role_id` ASC) USING BTREE,
  CONSTRAINT `fk_user_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`role_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', 0, NULL, 'admin', 1, '2026-01-14 11:29:43');
INSERT INTO `user` VALUES (2, '仓管1', 0, NULL, '123456', 3, '2026-11-09 21:19:28');
INSERT INTO `user` VALUES (3, '审核1', 0, NULL, '123456', 4, '2026-11-09 21:19:42');

-- ----------------------------
-- Table structure for warehouse
-- ----------------------------
DROP TABLE IF EXISTS `warehouse`;
CREATE TABLE `warehouse`  (
  `warehouse_id` bigint NOT NULL AUTO_INCREMENT COMMENT '仓库ID',
  `warehouse_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '仓库编码',
  `warehouse_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '仓库名称',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '仓库地址',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`warehouse_id`) USING BTREE,
  UNIQUE INDEX `uk_warehouse_code`(`warehouse_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '仓库' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of warehouse
-- ----------------------------
INSERT INTO `warehouse` VALUES (1, 'WH001', '中央仓', '四川省成都市新都区工业大道东段520号', '2026-10-30 09:00:00', '总仓，主力发货仓');
INSERT INTO `warehouse` VALUES (2, 'WH002', '高新分仓', '四川省成都市郫都区高新西区西芯大道588号', '2026-10-30 09:01:00', '区域配送仓');

SET FOREIGN_KEY_CHECKS = 1;
