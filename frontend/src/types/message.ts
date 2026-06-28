export enum MessageType {
  USER_REQUEST = 'user_request',
  SALES_RESPONSE = 'sales_response',
  SYSTEM_NOTICE = 'system_notice'
}

export enum MessageStatus {
  UNREAD = 'unread',
  READ = 'read'
}

export interface Message {
  id: string;
  senderId: string;
  senderName: string;
  receiverId: string; // 'sales' for sales team
  content: string;
  senderAvatar?: string;
  type: MessageType;
  status: MessageStatus;
  createdAt: string;
  updatedAt?: string;
  relatedOrderId?: string; // Optional: link message to a specific order
}

export interface CreateMessageDto {
  receiverId: string;
  content: string;
  type: MessageType;
  relatedOrderId?: string;
}
