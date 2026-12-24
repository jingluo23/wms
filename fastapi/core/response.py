"""
统一响应构建

- 普通响应: {code, msg, ...}  code=200 成功 / code=500 失败, HTTP 状态码恒为 200
- 分页响应: {total, rows, code, msg}
- 需要附加字段时用关键字参数附加
"""
from typing import Any  # 标准库: 任意类型标注


def ajax_success(msg: str = "操作成功", **extra: Any) -> dict:
    """构建成功响应。

    Args:
        msg: 成功提示文案。
        **extra: 需要附加到响应顶层的字段(如 token)。

    Returns:
        统一成功响应字典。
    """
    # 成功响应基础结构
    r = {"code": 200, "msg": msg}

    # 合并关键字附加字段(如 token)
    r.update(extra)

    return r


def ajax_success_data(data: Any, msg: str = "操作成功", **extra: Any) -> dict:
    """构建携带 data 字段的成功响应。

    Args:
        data: 返回给前端的数据; 为 None 时不携带 data 字段。
        msg: 成功提示文案。
        **extra: 需要附加到响应顶层的字段。

    Returns:
        统一成功响应字典。
    """
    # 成功响应基础结构
    r = {"code": 200, "msg": msg}

    # 数据非空才携带 data 字段
    if data is not None:
        r["data"] = data

    # 合并关键字附加字段
    r.update(extra)

    return r


def ajax_error(msg: str = "操作失败", **extra: Any) -> dict:
    """构建业务失败响应。

    Args:
        msg: 失败提示文案。
        **extra: 需要附加到响应顶层的字段。

    Returns:
        统一失败响应字典。
    """
    # 业务失败: HTTP 仍为 200, 前端按 code 提示
    r = {"code": 500, "msg": msg}

    # 合并关键字附加字段
    r.update(extra)

    return r


def to_ajax(rows: int, msg: str = "操作成功") -> dict:
    """根据数据库受影响行数构建操作结果响应。

    Args:
        rows: 数据库受影响行数, 大于 0 视为成功。
        msg: 成功提示文案。

    Returns:
        统一成功响应字典; 受影响行数不大于 0 时返回失败响应。
    """
    # 受影响行数>0 视为成功, 否则失败
    return ajax_success(msg) if rows > 0 else ajax_error()


def page_data(rows: list, total: int, msg: str = "查询列表成功") -> dict:
    """构建分页列表响应。

    Args:
        rows: 当前页数据列表。
        total: 符合条件的总条数。
        msg: 成功提示文案。

    Returns:
        前端表格约定的分页响应字典。
    """
    # 前端表格约定结构: 总数+当前页数据
    return {"total": total, "rows": rows, "code": 200, "msg": msg}
