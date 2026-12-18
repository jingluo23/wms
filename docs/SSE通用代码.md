```python
# ==================== SSE 帧 与 摘要辅助 ====================

def _sse_frame(event: str, data: dict) -> str:
    """把一个事件转为 SSE 帧: 'event: {类型}\\ndata: {JSON}\\n\\n'"""
    return f"event: {event}\ndata: {json.dumps(data, ensure_ascii=False)}\n\n"  # 双换行结尾标志帧结束


def _truncate_text(text: str, limit: int = 50) -> str:
    """把工具结果文本压成时间线摘要(换行替换空格, 超过 limit 字截断加省略号)"""
    flat = text.replace("\n", " ").strip()  # 压成单行: 避免摘要在前端时间线里折行撑高
    return flat[:limit] + "…" if len(flat) > limit else flat  # 超长截断并标注省略


def _normalize_steps(steps: list | None) -> list:
    """历史时间线归一化: 旧版本专家事件每帧各占一个新 seq, 落库后残留永远 running 的孤儿条目。

    把每个 running 条目与其后最近的同步骤终态条目合并为一条(保留 running 的原位置),
    丢弃重复的终态条目; 新版数据 running/done 已共享 seq, 归一化不改变结果。
    """
    src = list(steps or [])  # 复制一份, 不改动 ORM 实体里的 JSON 对象
    consumed: set[int] = set()  # 被合并掉的终态条目下标
    for i, cur in enumerate(src):  # 逐个扫描 running 条目
        if cur.get("status") != "running":
            continue  # 已是终态的条目跳过
        for j in range(i + 1, len(src)):  # 向后寻找同步骤的终态条目
            nxt = src[j]
            if j in consumed or nxt.get("status") == "running" or nxt.get("agent") != cur.get("agent"):
                continue  # 已合并/仍是进行中/不同专家的条目不参与配对
            if cur.get("type") == "tool":
                matched = nxt.get("type") == "tool" and nxt.get("tool") == cur.get("tool")  # 工具步骤: 按工具名配对(同工具可能多次调用, 取最近一条)
            elif cur.get("type") == "agent_start":
                matched = nxt.get("type") == "agent_done"  # 专家生命周期: 接手帧配对其完成帧
            else:
                matched = False  # plan/dispatch/summary 由路由层同 seq 覆盖, 不会产生孤儿
            if matched:
                src[i] = {**cur, **nxt, "seq": cur.get("seq")}  # 合并为最终态, seq 留在原位置保证时间线顺序
                consumed.add(j)  # 标记重复的终态条目
                break  # 每个 running 只合并一次
    return [s for k, s in enumerate(src) if k not in consumed]  # 过滤掉被合并的重复条目


# ==================== SSE 事件生成器(POST /chat 核心) ====================

async def _chat_stream(session_id: str, messages: list):
    """聊天 SSE 生成器: 双层事件汇聚 -> 逐帧下发 -> 结束落库。

    单队列架构: 后台任务消费主管流(stream_mode=["messages","updates"])把外层元素包装入队,
    专家工具内部冒泡的事件(agent_start/tool/agent_done)由 agents.py 直接入同一队列;
    本生成器单点 await 队列, 所有事件严格按发生时序写出(专家事件零延迟冒泡)。
    """
    events: asyncio.Queue = asyncio.Queue()  # 统一事件队列(主管外层 + 专家内部)
    main_agent = build_main_agent(events)    # 每轮动态构建主管(闭包捕获本轮队列)

    async def _consume_main() -> None:
        """后台任务: 消费主管流把外层元素包装入队, 正常结束/异常各放一个哨兵"""
        try:
            async for item in main_agent.astream(  # 输入=历史重放消息(含本轮提问)
                {"messages": messages}, stream_mode=["messages", "updates"]  # 多模式流产出 (模式, 数据) 元组
            ):
                events.put_nowait({"outer": True, "item": item})  # 外层原始元素入队(与专家事件同队排序)
        except Exception as e:
            events.put_nowait({"outer": True, "error": str(e)})  # 主管流异常(API Key 无效/超时等)
        else:
            events.put_nowait({"outer": True, "end": True})  # 主管流正常结束哨兵

    task = asyncio.create_task(_consume_main())  # 启动后台消费任务(与生成器并发跑)
    start = time.perf_counter()  # 整轮总耗时起点
    seq = 0  # 步骤序号计数器(逐帧递增, 前端时间线按 seq 追加/更新条目)
    steps_map: dict[int, dict] = {}  # seq -> 步骤最终态(同 seq 后帧覆盖前帧, 落库前按 seq 排序)
    key_seq: dict[str, int] = {}  # 专家事件步骤键 -> seq(同一次工具/专家调用的 running 与 done 共用同一 seq)
    answer_parts: list[str] = []  # 主管最终答复文本累积器(token 分片拼接)
    involved: list[str] = []  # 参与专家标识(去重保序, done 事件统计用)
    tool_calls = 0  # 数据工具调用次数(按 tool running 帧计数, 出错无 done 帧也不漏计)
    dispatch_map: dict[str, dict] = {}  # 主管分派的 tool_call_id -> {seq, start, to}
    plan_start = time.perf_counter()  # plan 步骤起点(算主管分析耗时)
    seq += 1  # 占用 seq=1 给 plan
    plan_seq = seq  # 记住 plan 的 seq(首个外层事件到达时补同 seq 的 done 帧)
    plan_step = {"seq": seq, "type": "plan", "agent": "main_agent", "label": "调度主管",
                 "text": "主管正在分析问题", "status": "running"}  # 首个步骤: 主管分析用户问题
    steps_map[seq] = plan_step  # 记入时间线

    def _finish_plan() -> str | None:
        """把 plan 步骤补成 done 帧返回(仅首个有效外层事件到达时返回帧, 之后返回 None)"""
        cur = steps_map[plan_seq]  # 当前 plan 步骤状态
        if cur["status"] == "done":
            return None  # 已补过直接跳过
        step = {**cur, "status": "done", "duration": round(time.perf_counter() - plan_start, 2)}  # 分析完成+耗时
        steps_map[plan_seq] = step  # 覆盖为最终态
        return _sse_frame("step", step)  # 返回帧由调用方 yield

    yield _sse_frame("step", plan_step)  # 立即下发 plan running 帧(前端先看到主管分析中)

    try:
        while True:
            evt = await events.get()  # 阻塞等下一个事件(主管外层或专家内部, 谁先到谁先出)
            # ---- 专家内部事件(agent_start/tool/agent_done): 补 seq 后原样转发 ----
            if not evt.get("outer"):
                if evt["type"] == "agent_start" and evt["agent"] not in involved:
                    involved.append(evt["agent"])  # 收集参与专家(去重保序)
                if evt["type"] == "tool" and evt["status"] == "running":
                    tool_calls += 1  # 每次工具调用恰好一帧 running
                step_key = evt.pop("key", None)  # 取出步骤键(同一调用的 running/done 共享, 不随 SSE 帧下发)
                if step_key and step_key in key_seq:
                    evt["seq"] = key_seq[step_key]  # 复用首帧 seq: 前端把 running 条目原地更新为 done(不再残留转圈)
                else:
                    seq += 1  # 首次出现: 分配新序号
                    evt["seq"] = seq  # SSE 路由层统一编号(agents.py 冒泡时只带步骤键)
                    if step_key:
                        key_seq[step_key] = seq  # 记录步骤键 -> seq 供同调用的 done 帧复用
                steps_map[evt["seq"]] = evt  # 记入时间线(同 seq 覆盖为最终态)
                yield _sse_frame("step", evt)  # 下发
                continue
            # ---- 主管流异常: 发 error 帧终止本轮(不落库 assistant 消息) ----
            if "error" in evt:
                yield _sse_frame("error", {"msg": f"主管执行出错: {evt['error']}"})
                return
            # ---- 主管流结束哨兵: 跳出循环进入收尾(summary -> 落库 -> done) ----
            if evt.get("end"):
                break
            # ---- 主管外层元素: 多模式流格式 (模式, 数据), 仅解析 messages 模式 ----
            mode, data = evt["item"]  # messages 模式 data=(chunk, metadata) / updates 模式 data=dict
            if mode != "messages":
                continue  # updates 模式仅作流完整性保留, 事件全部由 messages 模式解析
            chunk, _meta = data  # 解包消息分片与元信息
            if isinstance(chunk, AIMessageChunk) and chunk.tool_call_chunks:  # 分片携带工具调用增量
                for tc in chunk.tool_call_chunks:  # 同一分片可含多个工具调用增量
                    tc_id, tc_name = tc.get("id"), tc.get("name")  # 仅首个分片同时带 id 与 name
                    if not (tc_id and tc_name and tc_name in AGENT_MAP and tc_id not in dispatch_map):
                        continue  # 跳过: 参数分片(无 id/name)/非专家工具/重复分片
                    frame = _finish_plan()  # 首个有效外层事件: 先补 plan done 帧
                    if frame:
                        yield frame  # 下发
                    seq += 1  # 分派新步骤序号
                    dispatch_map[tc_id] = {"seq": seq, "start": time.perf_counter(), "to": tc_name}  # 记录开始时间供 done 帧算耗时
                    step = {"seq": seq, "type": "dispatch", "agent": "main_agent", "label": "调度主管",
                            "text": f"分派任务给{AGENT_MAP[tc_name]['label']}", "status": "running",
                            "from": "main_agent", "to": tc_name}  # 主管分派专家(running 帧)
                    steps_map[seq] = step  # 记入时间线
                    yield _sse_frame("step", step)  # 下发
            elif isinstance(chunk, ToolMessage):  # 专家工具回交(主管视角的工具完成)
                info = dispatch_map.pop(chunk.tool_call_id, None)  # 取出该次分派的信息(缺失则跳过)
                if info:
                    step = {"seq": info["seq"], "type": "dispatch", "agent": "main_agent", "label": "调度主管",
                            "text": f"{AGENT_MAP[info['to']]['label']}已回交结果", "status": "done",
                            "from": "main_agent", "to": info["to"],
                            "result": _truncate_text(str(chunk.content)),  # 专家结果摘要(截断约 50 字)
                            "duration": round(time.perf_counter() - info["start"], 2)}  # 该次分派总耗时(含专家内部工具链)
                    steps_map[info["seq"]] = step  # 覆盖同 seq 的 running 帧为最终态
                    yield _sse_frame("step", step)  # 下发
            elif isinstance(chunk, AIMessageChunk) and isinstance(chunk.content, str) and chunk.content:
                frame = _finish_plan()  # 首个有效外层事件: 补 plan done 帧
                if frame:
                    yield frame  # 下发
                answer_parts.append(chunk.content)  # 累积主管答复全文(落库用)
                yield _sse_frame("token", {"agent": "main_agent", "content": chunk.content})  # 打字机增量下发
        # ---- 正常收尾: 先补 plan done(防主管未产出任何有效事件的边角) ----
        frame = _finish_plan()  # plan 若还停在 running 则补 done
        if frame:
            yield frame  # 下发
        # ---- summary 两帧(running 后立即 done, 前端瞬间显示完成态) ----
        seq += 1  # summary 步骤序号
        yield _sse_frame("step", {"seq": seq, "type": "summary", "agent": "main_agent", "label": "调度主管",
                                  "text": "主管整合最终答复", "status": "running"})  # 先发 running 帧
        steps_map[seq] = {"seq": seq, "type": "summary", "agent": "main_agent", "label": "调度主管",
                          "text": "主管整合最终答复", "status": "done", "duration": 0.0}  # 落库只留最终态
        yield _sse_frame("step", steps_map[seq])  # 再发 done 帧
        # ---- AI 回复与时间线落库(自建短会话: 流式响应期间请求级 Session 生命周期不可靠) ----
        steps = [steps_map[k] for k in sorted(steps_map)]  # 同 seq 合并后的最终态时间线(按 seq 排序)
        try:
            with SessionLocal() as db:  # with 结束自动 close 归还连接
                db.add(ChatMessage(session_id=session_id, role="assistant", content="".join(answer_parts),
                                   agent="main_agent", steps=steps, create_time=datetime.now()))  # 回复全文+agent标识+时间线JSON
                db.execute(update(ChatSession).where(ChatSession.session_id == session_id)
                           .values(update_time=datetime.now()))  # 显式更新活跃时间(不依赖 MySQL ON UPDATE 的行变化触发条件)
                db.commit()  # 消息插入与活跃时间同一事务提交(异常整体回滚)
        except Exception as e:
            yield _sse_frame("error", {"msg": f"聊天记录保存失败: {e}"})  # 落库失败告知前端(本轮回答已展示)
            return
        # ---- done 帧: 总耗时/参与专家/工具调用次数 ----
        yield _sse_frame("done", {"duration": round(time.perf_counter() - start, 2),
                                  "agents": involved, "toolCalls": tool_calls})  # 前端折叠时间线并恢复输入态
    finally:
        task.cancel()  # 客户端断开或异常退出时终止后台主管流任务(正常结束时任务已完成, cancel 无副作用)
```