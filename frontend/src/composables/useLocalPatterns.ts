import { computed } from 'vue'
import { materialAssets } from '@/utils/material-assets'

export type LocalLibraryItem = {
  path: string
  url: string
  category: string
  name: string
  ext: string
  source: 'builtin'
}

export function useLocalPatterns() {
  const localPatterns = computed<LocalLibraryItem[]>(() => {
    return Object.entries(materialAssets).map(([path, url]) => {
      const parts = path.split('/')
      // 路径形如 /design_material_library/<category>/<...>
      // 这里的 category 映射逻辑需与 DesignPage 保持一致
      let category = (parts[2] || 'texture').toLowerCase()
      if (category === 'material_texture_map') category = 'texture'
      if (category === 'art') category = 'art'
      
      const name = parts[parts.length - 1]
      const ext = name.split('.').pop()?.toLowerCase() || ''
      return { path, url, category, name, ext, source: 'builtin' as const }
    })
  })

  return {
    localPatterns
  }
}
