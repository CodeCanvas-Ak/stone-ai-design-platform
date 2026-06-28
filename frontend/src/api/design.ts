import request from "./index";
import type { ApiResponse } from "./index";

type CacheEntry<T> = {
  value: T;
  expiresAt: number;
};

const memoryCache = new Map<string, CacheEntry<any>>();

function nowMs() {
  return Date.now();
}

function safeGetItem(storage: Storage, key: string): string | null {
  try {
    return storage.getItem(key);
  } catch {
    return null;
  }
}

function getAuthScope(): string {
  const token = safeGetItem(localStorage, "token") || safeGetItem(sessionStorage, "token") || "";
  const userStr = safeGetItem(localStorage, "user") || safeGetItem(sessionStorage, "user") || "";
  let userId = "";
  let role = "";
  try {
    const u = JSON.parse(userStr || "null");
    userId = u && u.userId ? String(u.userId) : "";
    role = u && u.role !== undefined ? String(u.role) : "";
  } catch {
    userId = "";
    role = "";
  }
  return `${token}|${userId}|${role}`;
}

function readSessionCache<T>(key: string): T | null {
  try {
    const raw = sessionStorage.getItem(key);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (!parsed || typeof parsed.expiresAt !== "number") return null;
    if (parsed.expiresAt <= nowMs()) return null;
    return parsed.value as T;
  } catch {
    return null;
  }
}

function writeSessionCache<T>(key: string, value: T, ttlMs: number) {
  try {
    sessionStorage.setItem(
      key,
      JSON.stringify({ value, expiresAt: nowMs() + ttlMs }),
    );
  } catch {}
}

function invalidateDesignCaches() {
  memoryCache.clear();
  try {
    const prefix = `stone_design_api_cache_v1:${getAuthScope()}:`;
    for (let i = sessionStorage.length - 1; i >= 0; i--) {
      const k = sessionStorage.key(i);
      if (k && k.startsWith(prefix)) sessionStorage.removeItem(k);
    }
  } catch {}
}

export interface Vector3 {
  x: number;
  y: number;
  z: number;
}

export interface DesignObject {
  id: string;
  name: string;
  type: string;
  position: Vector3;
  rotation: Vector3;
  scale: number;
  material: { color: string };
  userData?: Record<string, any>;
}

export interface CameraState {
  position: Vector3;
  rotation: Vector3;
  fov: number;
  near: number;
  far: number;
}

export interface DesignConfig {
  name: string;
  description?: string;
  thumbnail?: string;
  objects: DesignObject[];
  camera: CameraState;
  metadata?: Record<string, any>;
}

export interface SaveDesignDTO {
  name: string;
  creatorId: string;
  status?: string;
  config: string;
  isTemplate?: boolean;
}

export interface DesignUpdateDTO {
  id: string;
  name?: string;
  status?: string;
  config?: string;
  isTemplate?: boolean;
}

export interface DesignEntity {
  id: string;
  name: string;
  creatorId: string;
  status: string;
  config: string;
  thumbnail?: string;
  createTime: string;
  updateTime: string;
  isTemplate: boolean;
}

// 模拟延迟
const delay = (ms: number) => new Promise(resolve => setTimeout(resolve, ms));

// LocalStorage Key (Deprecated)
// const STORAGE_KEY = 'mock_designs_db_v2';

// Helper to get designs from storage (Deprecated)
// const getDesignsFromStorage = (): DesignEntity[] => { ... };

// Helper to save designs to storage (Deprecated)
// const saveDesignsToStorage = (designs: DesignEntity[]) => { ... };

/**
 * 保存设计到后端
 * 路径：POST /tombstone/api/design/save
 */
export async function saveDesign(data: SaveDesignDTO): Promise<number> {
  const res = await request.post<ApiResponse<number>>("/design/save", data);
  // Note: Backend returns Long. If precision is lost, this might be an issue.
  // However, for now we rely on the response.
  // Ideally backend should return string for Long ids.
  const resp = res.data;
  if (resp.code !== 0 || resp.data === undefined || resp.data === null) {
    throw new Error(resp.message || "保存设计失败");
  }
  invalidateDesignCaches();
  return resp.data;
}

/**
 * 更新设计
 * 路径：PUT /tombstone/api/design/update
 */
export async function updateDesign(data: DesignUpdateDTO): Promise<void> {
  const res = await request.put<ApiResponse<void>>("/design/update", data);
  const resp = res.data;
  if (resp.code !== 0) {
    throw new Error(resp.message || "更新设计失败");
  }
  invalidateDesignCaches();
}

/**
 * 删除设计
 * 路径：DELETE /tombstone/api/design/{id}
 */
export async function deleteDesign(id: string): Promise<void> {
  const res = await request.delete<ApiResponse<string>>(`/design/${id}`);
  const resp = res.data;
  if (resp.code !== 0) {
    throw new Error(resp.message || "删除设计失败");
  }
  invalidateDesignCaches();
}

/**
 * 获取设计列表
 * 路径：GET /tombstone/api/design/list
 */
export async function listDesigns(creatorId?: string, isTemplate?: boolean): Promise<DesignEntity[]> {
  const scope = getAuthScope();
  const key = `stone_design_api_cache_v1:${scope}:list:${creatorId || ""}:${
    isTemplate === undefined ? "" : String(isTemplate)
  }`;
  const mem = memoryCache.get(key);
  if (mem && mem.expiresAt > nowMs()) return mem.value;

  const fromSession = readSessionCache<DesignEntity[]>(key);
  if (fromSession && Array.isArray(fromSession)) {
    const normalized = fromSession.map((d) => ({ ...d, config: d.config || "" }));
    memoryCache.set(key, { value: normalized, expiresAt: nowMs() + 30_000 });
    return normalized;
  }

  const params: any = {};
  if (creatorId) params.creatorId = creatorId;
  if (isTemplate !== undefined) params.isTemplate = isTemplate;
  
  const res = await request.get<ApiResponse<DesignEntity[]>>("/design/list", { params });
  const resp = res.data;
  if (resp.code !== 0 || !resp.data) {
    throw new Error(resp.message || "获取设计列表失败");
  }

  const value = resp.data;
  memoryCache.set(key, { value, expiresAt: nowMs() + 30_000 });
  const slim = value.map((d) => {
    let thumb = d.thumbnail;
    if (!thumb && d.config) {
      try {
        const cfg = JSON.parse(d.config);
        thumb = cfg?.thumbnail || cfg?.metadata?.thumbnail || "";
      } catch {
        thumb = "";
      }
    }
    return {
      id: d.id,
      name: d.name,
      creatorId: d.creatorId,
      status: d.status,
      config: thumb ? JSON.stringify({ thumbnail: thumb }) : "",
      thumbnail: thumb || "",
      createTime: d.createTime,
      updateTime: d.updateTime,
      isTemplate: d.isTemplate,
    };
  });
  writeSessionCache(key, slim, 5 * 60_000);
  return value;
}

/**
 * 获取设计详情
 * 路径：GET /tombstone/api/design/{id}
 */
export async function getDesignById(id: string): Promise<DesignEntity> {
  const scope = getAuthScope();
  const key = `stone_design_api_cache_v1:${scope}:detail:${id}`;
  const mem = memoryCache.get(key);
  if (mem && mem.expiresAt > nowMs()) return mem.value;

  const res = await request.get<ApiResponse<DesignEntity>>(`/design/${id}`);
  const resp = res.data;
  if (resp.code !== 0 || !resp.data) {
    throw new Error(resp.message || "获取设计详情失败");
  }
  memoryCache.set(key, { value: resp.data, expiresAt: nowMs() + 5 * 60_000 });
  return resp.data;
}
