import request from "./index";
import type { ApiResponse } from "./index";

export interface UserBranchRole {
  id: string;
  userId: string;
  branchId: string;
  roleId: number; // Role ID is usually small int, keeping number is fine, but userId/branchId must be string
}

export interface UserBranchRoleDTO {
  userId: string;
  branchId: string;
  roleId: number;
}

export async function assignUserBranchRoleApi(data: UserBranchRoleDTO): Promise<string> {
  const response = await request.post<ApiResponse<string>>('/user-branch-role/assign', data);
  return response.data.data;
}

export async function removeUserBranchRoleApi(userId: string, branchId: string, roleId: number): Promise<void> {
  await request.delete<ApiResponse<void>>('/user-branch-role/remove', {
    params: { userId, branchId, roleId }
  });
}

export async function getBranchUserRolesApi(branchId: string): Promise<UserBranchRole[]> {
  const response = await request.get<ApiResponse<UserBranchRole[]>>(`/user-branch-role/branch/${branchId}`);
  return response.data.data;
}

export async function getUserBranchRolesApi(userId: string): Promise<UserBranchRole[]> {
  const response = await request.get<ApiResponse<UserBranchRole[]>>(`/user-branch-role/user/${userId}`);
  return response.data.data;
}

export async function getUserBranchRoleInBranchApi(userId: string, branchId: string): Promise<UserBranchRole[]> {
  const response = await request.get<ApiResponse<UserBranchRole[]>>('/user-branch-role/user-branch', {
    params: { userId, branchId }
  });
  return response.data.data;
}

/**
 * 获取我的销售顾问列表
 */
export async function getMySalesAdvisorsApi(): Promise<any[]> {
  const response = await request.get<ApiResponse<any[]>>('/user-branch-role/my-sales-advisors');
  return response.data.data;
}

/**
 * 获取我的客户列表 (For Salesperson)
 */
export async function getMyCustomersApi(): Promise<any[]> {
  const response = await request.get<ApiResponse<any[]>>('/user-branch-role/my-customers');
  return response.data.data;
}
