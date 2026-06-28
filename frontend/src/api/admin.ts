import { UserRole } from "@/types/role";
import request, { type ApiResponse } from "./index";

// ------------------- 类型定义 -------------------

export interface UserEntity {
  id: string; // 后端 Long 类型通常序列化为 string 以避免精度丢失
  account: string;
  password?: string; // 仅在创建/更新时可能用到
  email?: string;
  phone?: string;
  role: UserRole;
  createTime: string;
  updateTime?: string;
  avatarUrl?: string;
}

export interface UserManageDTO {
  id?: string;
  account: string;
  password?: string;
  role?: number;
  email?: string;
  phone?: string;
}

export interface OrderEntity {
  id: string;
  contractNo: string;
  status: string;
  customerId: string;
  salespersonId?: string;
  familyName?: string;
  cemetery?: string;
  createTime: string;
  // 其他订单字段...
}

export interface OrderQueryDTO {
  customerId?: string;
  salespersonId?: string;
  status?: string;
  contractNo?: string;
  familyName?: string;
  cemetery?: string;
}

export interface PatternEntity {
  id: string;
  name: string;
  category: string;
  imageUrl?: string;
  createdBy?: string;
  createTime: string;
}

export type TemplateEntity = PatternEntity; // Alias for compatibility

export interface SystemLogEntity {
  id: string;
  level: 'info' | 'warning' | 'error';
  module: string;
  action: string;
  message: string;
  operator: string;
  timestamp: string;
  createTime?: string; // Backend field
}

// ------------------- API 函数 -------------------

// --- 用户管理 ---

export async function getUsers(): Promise<UserEntity[]> {
  const res = await request.get<ApiResponse<UserEntity[]>>('/admin/user/list');
  return res.data.data;
}

export async function getUserById(id: string): Promise<UserEntity> {
  const res = await request.get<ApiResponse<UserEntity>>(`/admin/user/${id}`);
  return res.data.data;
}

export async function createUser(data: UserManageDTO): Promise<number> {
  const res = await request.post<ApiResponse<number>>('/admin/user/create', data);
  return res.data.data;
}

export async function updateUser(data: UserManageDTO): Promise<void> {
  await request.put<ApiResponse<void>>('/admin/user/update', data);
}

export async function deleteUser(id: string): Promise<void> {
  await request.delete<ApiResponse<string>>(`/admin/user/${id}`);
}

// --- 订单管理 ---

export async function getOrders(query: OrderQueryDTO): Promise<OrderEntity[]> {
  const res = await request.get<ApiResponse<OrderEntity[]>>('/admin/order/list', { params: query });
  return res.data.data;
}

export async function updateOrderStatus(id: string, status: string): Promise<void> {
  await request.put<ApiResponse<void>>(`/admin/order/${id}/status`, null, { params: { status } });
}

// --- 模板 (图案) 管理 ---

export async function getTemplates(): Promise<PatternEntity[]> {
  const res = await request.get<ApiResponse<PatternEntity[]>>('/admin/template/list');
  return res.data.data;
}

export async function createTemplate(data: Partial<PatternEntity>): Promise<number> {
  const res = await request.post<ApiResponse<number>>('/admin/template/create', data);
  return res.data.data;
}

export async function updateTemplate(data: Partial<PatternEntity>): Promise<void> {
  const res = await request.put<ApiResponse<void>>('/admin/template/update', data);
}

export async function deleteTemplate(id: string): Promise<void> {
  await request.delete<ApiResponse<string>>(`/admin/template/${id}`);
}

// --- 系统日志 (Real) ---

export async function getSystemLogs(): Promise<SystemLogEntity[]> {
  const res = await request.get<ApiResponse<SystemLogEntity[]>>('/admin/system-logs');
  // 转换 createTime 为 timestamp 格式，如果前端需要
  return res.data.data.map(log => ({
    ...log,
    timestamp: log.createTime || log.timestamp || '' // 兼容前端组件可能使用的字段名
  }));
}

export async function clearSystemLogs(): Promise<void> {
  await request.delete<ApiResponse<void>>('/admin/system-logs');
}
