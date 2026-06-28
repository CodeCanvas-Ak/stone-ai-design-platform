import request, { type ApiResponse } from "./index";

export interface UserBranchRoleDTO {
  userId: string;
  branchId: string;
  roleId: number;
}

export interface UserBranchRoleEntity {
  id: string;
  userId: string;
  branchId: string;
  roleId: number;
}

/**
 * 为用户分配分支角色
 */
export async function assignUserBranchRole(dto: UserBranchRoleDTO): Promise<string> {
  const res = await request.post<ApiResponse<string>>('/user-branch-role/assign', dto);
  return res.data.data;
}

/**
 * 移除用户的分支角色
 */
export async function removeUserBranchRole(userId: string, branchId: string, roleId: number): Promise<void> {
  await request.delete<ApiResponse<void>>('/user-branch-role/remove', {
    params: { userId, branchId, roleId }
  });
}

/**
 * 获取用户的所有分支角色
 */
export async function getUserBranchRoles(userId: string): Promise<UserBranchRoleEntity[]> {
  const res = await request.get<ApiResponse<UserBranchRoleEntity[]>>(`/user-branch-role/user/${userId}`);
  return res.data.data;
}

/**
 * 获取分支的所有用户角色
 */
export async function getBranchUserRoles(branchId: string): Promise<UserBranchRoleEntity[]> {
  const res = await request.get<ApiResponse<UserBranchRoleEntity[]>>(`/user-branch-role/branch/${branchId}`);
  return res.data.data;
}
