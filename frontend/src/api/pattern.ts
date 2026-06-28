import request from "./index";
import type { ApiResponse } from "./index";

export interface PatternVO {
  id: string;
  name: string;
  category: string;
  imageUrl: string;
  createdBy: string;
  createTime: string;
}

export interface PatternCreateDTO {
  name: string;
  category?: string;
  createdBy?: string;
}

export interface PatternDownloadDTO {
  id?: string;
  resourceUrl?: string;
}

export interface PatternUpdateDTO {
  id: string;
  name?: string;
  category?: string;
}

export async function uploadPattern(file: File, dto: PatternCreateDTO) {
  const formData = new FormData();
  formData.append("file", file);
  formData.append("name", dto.name);
  if (dto.category) formData.append("category", dto.category);
  if (dto.createdBy !== undefined) formData.append("createdBy", dto.createdBy);

  const res = await request.post("/pattern/save", formData);
  const resp = res.data as ApiResponse<string>; // Changed from number to string (Long ID)
  if (resp.code !== 0) {
    throw new Error(resp.message || "上传图案失败");
  }
  return resp.data; // Return ID
}

export async function updatePattern(dto: PatternUpdateDTO) {
  const res = await request.put("/pattern/update", dto);
  const resp = res.data as ApiResponse<null>;
  if (resp.code !== 0) {
    throw new Error(resp.message || "更新图案失败");
  }
  return resp;
}

export async function getPatterns() {
  const res = await request.get("/pattern/list");
  const resp = res.data as ApiResponse<PatternVO[]>;
  if (resp.code !== 0) {
    throw new Error(resp.message || "获取图案列表失败");
  }
  return resp.data || [];
}

export async function getPatternById(id: string) {
  const res = await request.get(`/pattern/${id}`);
  const resp = res.data as ApiResponse<PatternVO>;
  if (resp.code !== 0 || !resp.data) {
    throw new Error(resp.message || "图案不存在");
  }
  return resp.data;
}

export async function getPatternsByCategory(category: string) {
  const res = await request.get("/pattern/category", { params: { category } });
  const resp = res.data as ApiResponse<PatternVO[]>;
  if (resp.code !== 0) {
    throw new Error(resp.message || "获取图案失败");
  }
  return resp.data || [];
}

export async function downloadPattern(dto: PatternDownloadDTO) {
  const res = await request.post("/pattern/download", dto);
  const resp = res.data as ApiResponse<string>;
  if (resp.code !== 0 || !resp.data) {
    throw new Error(resp.message || "下载图案失败");
  }
  return resp.data;
}

export async function deletePattern(id: string) {
  const res = await request.delete(`/pattern/${id}`);
  const resp = res.data as ApiResponse<string>;
  if (resp.code !== 0) {
    throw new Error(resp.message || "删除图案失败");
  }
  return resp;
}
