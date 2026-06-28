# coze_service.py
import os
import json
from typing import Optional, List, Dict, Any

from fastapi import FastAPI, HTTPException
from fastapi.responses import StreamingResponse, JSONResponse
from pydantic import BaseModel

from cozepy import Coze, TokenAuth, Message, ChatEventType  # type: ignore

# ====== Config ======
COZE_API_TOKEN = os.getenv("COZE_API_TOKEN")
COZE_CN_BASE_URL = os.getenv("COZE_CN_BASE_URL")  # 例如 https://api.coze.cn （按你实际）
DEFAULT_BOT_ID = os.getenv("COZE_BOT_ID")          # 可选：默认 bot
DEFAULT_USER_ID = os.getenv("COZE_USER_ID", "springboot-user")  # 可选：默认 user

if not COZE_API_TOKEN or not COZE_CN_BASE_URL:
    raise RuntimeError("Missing env: COZE_API_TOKEN and/or COZE_CN_BASE_URL")

coze = Coze(auth=TokenAuth(token=COZE_API_TOKEN), base_url=COZE_CN_BASE_URL)

app = FastAPI(title="coze-gateway", version="1.0.0")


class ChatReq(BaseModel):
    bot_id: Optional[str] = None
    user_id: Optional[str] = None
    text: str
    # 你也可以扩展：history、metadata、tools 等
    additional_messages: Optional[List[Dict[str, Any]]] = None


def build_messages(text: str, additional_messages: Optional[List[Dict[str, Any]]]) -> List[Message]:
    msgs: List[Message] = []
    # 用户提问
    msgs.append(Message.build_user_question_text(text))
    # 额外消息（可选）
    if additional_messages:
        for m in additional_messages:
            role = m.get("role")
            content = m.get("content")
            if not role or content is None:
                continue
            # cozepy 的 Message 构建方式可能随版本不同，这里用通用策略：
            if role == "user":
                msgs.append(Message.build_user_question_text(str(content)))
            else:
                # 对非 user 角色，按文本消息兜底（若你的 cozepy 支持更细类型，可在此扩展）
                msgs.append(Message.build_user_question_text(str(content)))
    return msgs


@app.post("/v1/chat")
def chat(req: ChatReq):
    bot_id = req.bot_id or DEFAULT_BOT_ID
    user_id = req.user_id or DEFAULT_USER_ID
    if not bot_id:
        raise HTTPException(status_code=400, detail="bot_id is required (or set COZE_BOT_ID)")

    messages = build_messages(req.text, req.additional_messages)

    full_text_parts: List[str] = []

    try:
        for event in coze.chat.stream(bot_id=bot_id, user_id=user_id, additional_messages=messages):
            if event.event == ChatEventType.CONVERSATION_MESSAGE_DELTA:
                msg = event.message
                if msg and msg.content:
                    full_text_parts.append(msg.content)
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Coze stream failed: {e}")

    return JSONResponse({"text": "".join(full_text_parts)})


@app.post("/v1/chat/stream")
def chat_stream(req: ChatReq):
    bot_id = req.bot_id or DEFAULT_BOT_ID
    user_id = req.user_id or DEFAULT_USER_ID
    if not bot_id:
        raise HTTPException(status_code=400, detail="bot_id is required (or set COZE_BOT_ID)")

    messages = build_messages(req.text, req.additional_messages)

    def sse_gen():
        try:
            for event in coze.chat.stream(bot_id=bot_id, user_id=user_id, additional_messages=messages):
                if event.event == ChatEventType.CONVERSATION_MESSAGE_DELTA:
                    msg = event.message
                    if msg and msg.content:
                        # SSE data 必须是一行行文本；我们用 JSON 包一层
                        payload = {"delta": msg.content, "role": msg.role}
                        yield f"data: {json.dumps(payload, ensure_ascii=False)}\n\n"
            yield "data: [DONE]\n\n"
        except Exception as e:
            err = {"error": str(e)}
            yield f"data: {json.dumps(err, ensure_ascii=False)}\n\n"

    return StreamingResponse(sse_gen(), media_type="text/event-stream")
