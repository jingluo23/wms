"""
首页
"""
# FastAPI: 路由器
from fastapi import APIRouter

# 项目内: 统一成功响应
from core.response import ajax_success


# 模块路由器(无前缀)
router = APIRouter(tags=["index"])


# 根路径(公开接口, 用于探活)
@router.get("/")
def home():
    """
    服务探活: 验证后端已启动
    """
    # {code:200, msg}
    return ajax_success("恭喜你, 成功启动了FastAPI后端~")
