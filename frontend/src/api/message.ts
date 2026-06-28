import request from './index'
import type { ApiResponse } from './index'
import type { Message, CreateMessageDto } from '@/types/message'

export const messageApi = {
  // 获取消息列表
  async getMessages(): Promise<Message[]> {
    const response = await request.get<ApiResponse<Message[]>>('/message/list');
    if (response.data.code !== 0) {
      throw new Error(response.data.message || '获取消息列表失败');
    }
    return response.data.data;
  },

  // 发送消息
  async sendMessage(data: CreateMessageDto): Promise<Message> {
    const response = await request.post<ApiResponse<Message>>('/message/send', data);
    if (response.data.code !== 0) {
      throw new Error(response.data.message || '发送消息失败');
    }
    return response.data.data;
  },

  // 标记已读
  async markAsRead(messageId: string): Promise<boolean> {
    const response = await request.put<ApiResponse<boolean>>(`/message/read/${messageId}`);
    return response.data.data;
  },

  // 获取未读数
  async getUnreadCount(): Promise<number> {
    const response = await request.get<ApiResponse<number>>('/message/unread/count');
    return response.data.data;
  },

  // 批量获取在线状态
  async getOnlineStatus(userIds: string[]): Promise<Record<string, boolean>> {
    const response = await request.get<ApiResponse<Record<string, boolean>>>('/message/online/status', {
        params: { userIds: userIds.join(',') }
    });
    return response.data.data;
  },

  // 删除消息
  async deleteMessage(messageId: string): Promise<boolean> {
    const response = await request.delete<ApiResponse<boolean>>(`/message/${messageId}`);
    return response.data.data;
  }
};
