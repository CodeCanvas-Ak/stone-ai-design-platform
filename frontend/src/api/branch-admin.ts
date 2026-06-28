import request, { type ApiResponse } from './index'
import type { UserEntity } from './admin'
import type { PatternEntity } from './admin'

// ------------------- Types -------------------

// Re-use UserEntity for Salesperson for now, or define specific DTO if needed
export type SalespersonVO = UserEntity

// Re-use PatternEntity or define specific VO
export interface BranchPatternVO {
  id: string
  name: string
  category: string
  imageUrl: string
  thumbnailUrl?: string // Optional if backend distinguishes
  createTime: string
  // Add other fields if backend returns them
}

// ------------------- Pattern Management -------------------

/**
 * Get all patterns for the current branch admin's branch
 */
export async function getBranchPatterns(): Promise<BranchPatternVO[]> {
  const res = await request.get<ApiResponse<BranchPatternVO[]>>('/branch-admin/patterns')
  return res.data.data
}

/**
 * Upload a new pattern and automatically associate it with the branch
 */
export async function uploadBranchPattern(file: File, data: { name: string; category: string }): Promise<string> {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('name', data.name)
  formData.append('category', data.category)

  const res = await request.post<ApiResponse<string>>('/branch-admin/patterns', formData)
  return res.data.data
}

/**
 * Update an existing pattern (only if it belongs to the branch)
 */
export async function updateBranchPattern(id: string, data: { name?: string; category?: string }): Promise<void> {
  await request.put<ApiResponse<void>>(`/branch-admin/patterns/${id}`, data)
}

/**
 * Delete a pattern (only if it belongs to the branch)
 */
export async function deleteBranchPattern(id: string): Promise<void> {
  await request.delete<ApiResponse<void>>(`/branch-admin/patterns/${id}`)
}

/**
 * Add an existing pattern to the branch
 * @param patternId The ID of the pattern to add
 */
export async function addPatternToBranch(patternId: string): Promise<void> {
  await request.post<ApiResponse<void>>(`/branch-admin/patterns/${patternId}/add`)
}

/**
 * Remove a pattern from the branch (dissociate only)
 * @param patternId The ID of the pattern to remove
 */
export async function removePatternFromBranch(patternId: string): Promise<void> {
  await request.post<ApiResponse<void>>(`/branch-admin/patterns/${patternId}/remove`)
}

// ------------------- Salesperson Management -------------------

/**
 * Get all salespersons for the current branch
 */
export async function getBranchSalespersons(): Promise<SalespersonVO[]> {
  const res = await request.get<ApiResponse<SalespersonVO[]>>('/branch-admin/salespersons')
  return res.data.data
}

/**
 * Add a salesperson to the branch
 * @param salespersonId The ID of the existing user to add as salesperson
 */
export async function addBranchSalesperson(salespersonId: string): Promise<void> {
  await request.post<ApiResponse<void>>(`/branch-admin/salespersons/${salespersonId}`)
}

/**
 * Remove a salesperson from the branch
 * @param salespersonId The ID of the salesperson to remove
 */
export async function removeBranchSalesperson(salespersonId: string): Promise<void> {
  await request.delete<ApiResponse<void>>(`/branch-admin/salespersons/${salespersonId}`)
}
