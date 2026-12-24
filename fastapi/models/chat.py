"""
仓储多Agent聊天记录 ORM 模型（对应 chat_session / chat_message 两张表, 建表 SQL 见开发步骤文档步骤4）
"""
# 标准库: 日期时间类型注解
from datetime import datetime

# 第三方: SQLAlchemy 列类型与 ORM 映射注解
from sqlalchemy import JSON, BigInteger, DateTime, Integer, String, func
# MySQL 方言: mediumtext 大文本(消息正文)
from sqlalchemy.dialects.mysql import MEDIUMTEXT
from sqlalchemy.orm import Mapped, mapped_column

# 项目内: ORM 声明基类
from core.database import Base


class ChatSession(Base):
    """
    仓储多Agent会话（一个用户可开多个会话, 主键为前端生成的 UUID）
    """
    __tablename__ = "chat_session"

    # 会话ID(前端UUID)
    session_id: Mapped[str] = mapped_column(String(64), primary_key=True)

    # 所属用户ID
    user_id: Mapped[int] = mapped_column(Integer)

    # 会话标题(首条消息截断生成)
    title: Mapped[str] = mapped_column(String(100), default="新会话")

    # 创建时间(库端默认)
    create_time: Mapped[datetime] = mapped_column(DateTime, server_default=func.now())

    # 最后活跃时间(库端 ON UPDATE 自动维护)
    update_time: Mapped[datetime] = mapped_column(DateTime, server_default=func.now())


class ChatMessage(Base):
    """
    仓储多Agent消息（会话内每轮 user / assistant 消息各一行, 按创建时间排序即为对话顺序）
    """
    __tablename__ = "chat_message"

    # 消息ID(自增)
    message_id: Mapped[int] = mapped_column(BigInteger, primary_key=True, autoincrement=True)

    # 会话ID(idx_chat_message_session 索引加速按会话查)
    session_id: Mapped[str] = mapped_column(String(64), index=True)

    # 角色(user/assistant)
    role: Mapped[str] = mapped_column(String(10))

    # 消息文本(Markdown 全文)
    content: Mapped[str] = mapped_column(MEDIUMTEXT)

    # 回答专家标识(仅 assistant 消息有值)
    agent: Mapped[str | None] = mapped_column(String(50), default=None)

    # 执行步骤时间线 JSON 数组(仅 assistant 消息有值)
    steps: Mapped[list | None] = mapped_column(JSON, default=None)

    # 创建时间(库端默认)
    create_time: Mapped[datetime] = mapped_column(DateTime, server_default=func.now())
