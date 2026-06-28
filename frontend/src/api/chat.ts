import request from "./index";
import type { ApiResponse } from "./index";

export interface ChatRequestDTO {
  text: string;
}

export interface ChatResponseVO {
  text: string;
}

/**
 * Send a chat message to the design assistant
 * @param data Chat request data
 * @returns Chat response
 */
export async function sendChatMessage(data: ChatRequestDTO): Promise<ChatResponseVO> {
  const response = await request.post<ApiResponse<ChatResponseVO>>('/chat/send', data);
  if (response.data.code !== 0) {
    throw new Error(response.data.message || '发送消息失败');
  }
  return response.data.data;
}
