import axios from 'axios'
import type { AIResponse } from '@/utils/ai-executor'

const api = axios.create({
  baseURL: '/tombstone/api',
  timeout: 30000
})

export interface McpRequest {
  version?: string
  method: string
  params?: any
  id?: string
  type?: string
}

export const sendMcpRequest = async (request: McpRequest): Promise<AIResponse> => {
  const response = await api.post<AIResponse>('/mcp/request', {
    version: '2024-11-05',
    id: Date.now().toString(),
    type: 'chat', // Default type
    ...request
  })
  return response.data
}

export const sendChat = async (message: string, designId?: number): Promise<AIResponse> => {
  return sendMcpRequest({
    method: 'model/chat',
    params: {
      message,
      designId
    }
  })
}
