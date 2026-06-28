import request from "./index";
import type { ApiResponse } from "./index";

export interface Branch {
  id: string;
  name: string;
  region?: string;
  regulation?: string;
  managerId?: string;
  createTime?: string;
  updateTime?: string;
}

export interface BranchDTO {
  id?: string;
  name: string;
  region?: string;
  regulation?: string;
  managerId?: string;
}

export async function getBranchListApi(): Promise<Branch[]> {
  const response = await request.get<ApiResponse<Branch[]>>('/branch/list');
  return response.data.data;
}

export async function getBranchByIdApi(id: string): Promise<Branch> {
  const response = await request.get<ApiResponse<Branch>>(`/branch/${id}`);
  return response.data.data;
}

export async function createBranchApi(data: BranchDTO): Promise<string> {
  const response = await request.post<ApiResponse<string>>('/branch/create', data);
  return response.data.data;
}

export async function updateBranchApi(data: BranchDTO): Promise<void> {
  await request.put<ApiResponse<void>>('/branch/update', data);
}

export async function deleteBranchApi(id: string): Promise<void> {
  await request.delete<ApiResponse<string>>(`/branch/${id}`);
}

/**
 * 根据管理员ID获取分支列表
 */
export async function getBranchesByManagerApi(managerId: string): Promise<Branch[]> {
  const res = await request.get<ApiResponse<Branch[]>>('/branch/list-by-manager', {
    params: { managerId }
  });
  return res.data.data;
}

/**
 * 根据销售员ID获取分支列表
 */
export async function getBranchesBySalespersonApi(salespersonId: string): Promise<Branch[]> {
  const res = await request.get<ApiResponse<Branch[]>>('/branch/list-by-salesperson', {
    params: { salespersonId }
  });
  return res.data.data;
}
