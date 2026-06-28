import request from "./index";
import type { ApiResponse } from "./index";

export interface PatternBranch {
  id: string;
  patternId: string;
  branchId: string;
}

export async function assignPatternBranchApi(patternId: string, branchId: string): Promise<void> {
  await request.post<ApiResponse<void>>(`/pattern-branch/assign`, null, {
    params: { patternId, branchId }
  });
}

export async function removePatternBranchApi(patternId: string, branchId: string): Promise<void> {
  await request.delete<ApiResponse<void>>(`/pattern-branch/remove`, {
    params: { patternId, branchId }
  });
}

/**
 * 批量设置图案的分支权限
 */
export async function setPatternBranchesApi(patternId: string, branchIds: string[]): Promise<void> {
  await request.post<ApiResponse<void>>(`/pattern-branch/set`, branchIds, {
    params: { patternId }
  });
}

export async function getBranchPatternsApi(branchId: string): Promise<PatternBranch[]> {
  const response = await request.get<ApiResponse<PatternBranch[]>>(`/pattern-branch/branch/${branchId}`);
  return response.data.data;
}

export async function getPatternBranchesApi(patternId: string): Promise<PatternBranch[]> {
  const response = await request.get<ApiResponse<PatternBranch[]>>(`/pattern-branch/pattern/${patternId}`);
  return response.data.data;
}

/**
 * 检查图案是否在指定分支可用
 */
export async function checkPatternAvailabilityApi(patternId: string, branchId: string): Promise<boolean> {
  const response = await request.get<ApiResponse<boolean>>(`/pattern-branch/check`, {
    params: { patternId, branchId }
  });
  return response.data.data;
}
