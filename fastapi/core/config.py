"""
配置加载器：所有配置值只来自 fastapi/.env 文件（唯一配置入口，改配置只需改 .env）

本文件不写任何具体值，只声明配置项的名称和类型：
- 改数据库密码/密钥等 -> 只改 .env
- 新增配置项 -> 在这里加一行声明 + 在 .env 里加一行值
"""
# 标准库: 路径处理(用于定位 .env 文件)
from pathlib import Path
# 标准库: URL 编码(密码含特殊字符时保证连接串合法; 必须用 quote, SQLAlchemy 解析时按 unquote 还原, quote_plus 会把空格编成 '+' 导致错配)
from urllib.parse import quote

# 第三方: 从 .env 文件读取配置的基类与配置项
from pydantic_settings import BaseSettings, SettingsConfigDict

# .env 固定位于 fastapi/ 目录（本文件的上一级），与启动时的工作目录无关
_ENV_FILE = Path(__file__).resolve().parent.parent / ".env"


class Settings(BaseSettings):
    """应用配置项, 统一从 fastapi/.env 加载。"""

    # 指定 .env 路径与编码, 忽略未声明的多余变量
    model_config = SettingsConfigDict(env_file=_ENV_FILE, env_file_encoding="utf-8", extra="ignore")

    # 数据库
    # 数据库主机地址
    db_host: str
    # 数据库端口
    db_port: int
    # 连接的数据库名
    db_name: str
    # 数据库用户名
    db_user: str
    # 数据库密码
    db_password: str

    # JWT 令牌
    # 携带 token 的请求头名称(Authorization)
    token_header: str
    # JWT 签名密钥(变更后已签发 token 全部失效)
    token_secret: str
    # token 有效期(分钟)
    token_expire_minutes: int

    # API 文档
    # 是否开启接口文档页(/docs, /redoc, /openapi.json)
    docs_enabled: bool

    # 上传文件基础路径
    # 上传文件根目录(头像/通用上传都存放于此)
    profile: str

    # 大模型相关配置项
    # 大模型密钥
    llm_api_key: str
    # 接口地址
    llm_base_url: str
    # 大模型名称
    llm_model: str

    @property
    def database_url(self) -> str:
        """拼接 SQLAlchemy 数据库连接串"""
        # 账号密码做 URL 编码, 避免密码含 @ : / # 等字符时连接串解析错误
        user = quote(self.db_user, safe="")  # safe="" 确保 '/' 等全部保留字符都被编码, 否则解析用户名时错位
        password = quote(self.db_password, safe="")
        # 结构: 协议 账号:密码@主机:端口/库名?字符集
        return (
            f"mysql+pymysql://{user}:{password}"
            f"@{self.db_host}:{self.db_port}/{self.db_name}?charset=utf8mb4"
        )


# 模块级单例: 导入即完成加载, 各模块统一 from core.config import settings
settings = Settings()
