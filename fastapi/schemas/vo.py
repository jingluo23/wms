"""
视图对象（登录用户身份与用户信息快照）

字段名直接使用 camelCase, 与前端交互的 JSON 键保持一致。
createTime 为 'yyyy-MM-dd HH:mm:ss' 字符串。
可空写法: X | None 只表示值可为 null, 必须再配 = None 才能让字段整体省略。
"""
# 第三方: 模型基类与配置
from pydantic import BaseModel, ConfigDict, Field


class UserSnapshot(BaseModel):
    """用户信息快照: 存放在 token 的 user_key 声明中。"""
    # 忽略多余字段(保证旧 token 兼容)
    model_config = ConfigDict(extra="ignore")

    # 用户ID
    userId: int | None = None

    # 用户名
    userName: str | None = None

    # 性别
    sex: int | None = None

    # 头像 URL
    avatar: str | None = None

    # 创建时间('yyyy-MM-dd HH:mm:ss' 字符串)
    createTime: str | None = None

    # 角色 ID
    roleId: int | None = None

    # 角色名称
    roleName: str | None = None


class LoginUser(BaseModel):
    """登录用户信息: 包含时间戳与用户信息快照, 用于签发和校验 token。"""

    # 忽略多余字段(保证旧 token 兼容)
    model_config = ConfigDict(extra="ignore")

    # 用户ID
    userId: int | None = None

    # 登录时间(毫秒时间戳, 签发 token 时写入)
    loginTime: int | None = None

    # 过期时间(毫秒时间戳, 签发 token 时写入)
    expireTime: int | None = None

    # 用户信息快照
    user: UserSnapshot | None = None


class ChatRequest(BaseModel):
    """仓储多 Agent 聊天请求体。"""

    # 会话ID
    sessionId: str = Field(..., min_length=1, max_length=64)

    # 用户发送的消息
    message: str = Field(..., min_length=1)
