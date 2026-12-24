"""
LLM 客户端 (仓储多Agent的共用的大模型入口)
"""
# OpenAI兼容的对话客户端
from langchain_openai import ChatOpenAI

# 相关配置
from core.config import settings

# 模块级单例缓存(懒加载: 首次调用 get_llm() 才创建, 避免没有密钥的时候启动报错)
_llm: ChatOpenAI | None = None


def get_llm() -> ChatOpenAI:
    """获取大模型客户端单例(首次调用才构建, 之后复用同一个实例)。

    Returns:
        配置完成的 ChatOpenAI 客户端。
    """
    global _llm # 声明一个修改模块级单例
    if _llm is None: # 未初始化的时候才构建(在进程内只构建一次)
        _llm = ChatOpenAI(
            model=settings.llm_model, # 模型名称
            api_key=settings.llm_api_key, # 模型密钥
            base_url=settings.llm_base_url, # 模型接口地址
            temperature=0, # 采样温度(0-2之间), 越低越准确, 越高思维越发散
        )
    return _llm
