import request from "./index";
import type { ApiResponse } from "./index";

export interface Role {
  id: number;
  name: string;
  description: string;
}

/**
 * 获取所有角色列表
 */
export async function getRoleListApi(): Promise<Role[]> {
  const response = await request.get<ApiResponse<Role[]>>('/role/list');
  return response.data.data;
}

/**
 * 根据ID获取角色
 */
export async function getRoleByIdApi(id: number): Promise<Role> {
  const response = await request.get<ApiResponse<Role>>(`/role/${id}`);
  return response.data.data;
}
