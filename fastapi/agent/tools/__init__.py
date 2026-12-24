"""
数据工具包

按专家分组导出 LangChain 工具列表, 供 agent/agents.py 组装各专家子 Agent:
- INVENTORY_TOOLS: 库存查询专家工具组(4 个只读工具)
- ORDER_TOOLS: 单据管理专家工具组(4 个查询 + 2 个代建草稿)
- WARNING_TOOLS: 预警分析专家工具组(2 个只读工具)
- STATS_TOOLS: 统计分析专家工具组(4 个只读工具)
"""
# 项目内: 库存查询工具
from agent.tools.inventory import (
    query_inventory,
    query_inventory_log,
    query_warehouse_structure,
    search_goods,
)
# 项目内: 单据管理与代建草稿工具
from agent.tools.order import (
    create_stock_in_draft,
    create_stock_out_draft,
    get_order_detail,
    query_other_orders,
    query_stock_in,
    query_stock_out,
)
# 项目内: 统计分析工具
from agent.tools.status import (
    stats_in_out_trend,
    stats_inventory_structure,
    stats_order_status,
    stats_warehouse_stock,
)
# 项目内: 预警分析工具
from agent.tools.warning import generate_replenishment_advice, query_low_stock

# 库存查询专家工具组(顺序与 registry.TOOL_LABELS 前 4 项一致)
INVENTORY_TOOLS = [
    search_goods,
    query_inventory,
    query_inventory_log,
    query_warehouse_structure,
]

# 单据管理专家工具组(4 个只读查询 + 2 个草稿写工具)
ORDER_TOOLS = [
    query_stock_in,
    query_stock_out,
    query_other_orders,
    get_order_detail,
    create_stock_in_draft,
    create_stock_out_draft,
]

# 预警分析专家工具组
WARNING_TOOLS = [
    query_low_stock,
    generate_replenishment_advice,
]

# 统计分析专家工具组
STATS_TOOLS = [
    stats_in_out_trend,
    stats_warehouse_stock,
    stats_order_status,
    stats_inventory_structure,
]
