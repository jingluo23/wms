"""
自定义异常

- AuthError: 认证失败(未登录/token过期/token无效), 返回 HTTP 401 + {code:401, msg}
- ApiError:  业务异常, 返回 HTTP 500 + {code:500, msg}
- 普通业务失败是 HTTP 200 + code 500, 见 core/response.py
"""


class AuthError(Exception):
    """
    认证失败(未登录/token过期/token无效/token已登出)
    """

    def __init__(self, msg: str = "登录已过期, 请重新登录"):
        """初始化认证异常。

        Args:
            msg: 返回给前端的认证失败提示文案。
        """
        # 保存文案, 供全局异常处理器读取
        self.msg = msg
        # 同步传给 Exception 基类
        super().__init__(self.msg)


class ApiError(Exception):
    """
    业务异常
    """

    def __init__(self, msg: str):
        """初始化业务异常。

        Args:
            msg: 返回给前端的业务错误信息。
        """
        # 保存文案, 供全局异常处理器读取
        self.msg = msg
        # 同步传给 Exception 基类
        super().__init__(self.msg)
