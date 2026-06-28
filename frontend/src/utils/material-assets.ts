/**
 * 集中管理素材库资源的 Glob 导入
 * 这样可以确保 DesignPage, PreloadService 等地方使用统一的资源列表
 * 并且能够正确处理 Vite 的资源路径解析
 */
export const materialAssets = import.meta.glob(
  '/design_material_library/**/*.{png,jpg,jpeg,webp,glb,babylon,max}',
  { eager: true, query: '?url', import: 'default' },
) as Record<string, string>

/**
 * 获取指定路径的素材的真实 URL (经过 Vite 处理后的)
 * @param path 原始路径，例如 /design_material_library/Base/flat_square_base.glb
 */
export function getMaterialUrl(path: string): string | undefined {
  return materialAssets[path]
}
