import { getPatterns } from '@/api/pattern'
import { useLocalPatterns } from '@/composables/useLocalPatterns'
import { getMaterialUrl } from '@/utils/material-assets'

/**
 * 资源预加载服务
 * 负责在用户登录后静默预加载核心素材资源
 */
class PreloadService {
  private static instance: PreloadService
  private queue: string[] = []
  private loaded = new Set<string>()
  private isProcessing = false
  private concurrency = 3 // 降低并发数，避免阻塞主线程

  // 核心资源列表（可以硬编码一些高频使用的资源）
  private coreResources = [
    // 3D 基础模型
    '/design_material_library/Base/flat_square_base.glb',
    '/design_material_library/Base/narrow_square_base.glb',
    '/design_material_library/Tablet/Flat_Top_Standard.glb',
    '/design_material_library/Tablet/Oval_Top_Standard.glb',
    '/design_material_library/Tablet/Serp_Top_Standard.glb',
    // 纹理贴图
    '/design_material_library/material_texture_map/Blue_Pearl_Natural.jpg',
    '/design_material_library/material_texture_map/Blue_Pearl_Polished.jpg',
    '/design_material_library/material_texture_map/Rustic_Mahogany_Natural.jpg',
  ]

  private constructor() {}

  static getInstance(): PreloadService {
    if (!PreloadService.instance) {
      PreloadService.instance = new PreloadService()
    }
    return PreloadService.instance
  }

  /**
   * 启动预加载流程
   */
  public async start() {
    console.log('[Preload] Starting resource preload...')
    
    // 1. 添加核心静态资源
    const coreUrls = this.coreResources
      .map(path => getMaterialUrl(path))
      .filter((url): url is string => !!url)
    this.addToQueue(coreUrls)

    // 2. 添加本地素材库资源
    const { localPatterns } = useLocalPatterns()
    const localUrls = localPatterns.value.map(p => p.url)
    this.addToQueue(localUrls)

    // 3. 获取并添加远程资源
    this.fetchRemotePatterns()

    // 4. 开始处理队列
    this.processQueue()
  }

  private addToQueue(urls: string[]) {
    urls.forEach(url => {
      if (!this.loaded.has(url) && !this.queue.includes(url)) {
        this.queue.push(url)
      }
    })
  }

  private async fetchRemotePatterns() {
    try {
      const patterns = await getPatterns()
      const remoteUrls = patterns
        .filter(p => p.imageUrl)
        .map(p => `/tombstone/api/pattern/image/${p.id}`) // 使用代理地址
      
      this.addToQueue(remoteUrls)
      // 如果队列正在运行，新添加的会被自动处理，不需要重新调用 processQueue
      if (!this.isProcessing) {
        this.processQueue()
      }
    } catch (e) {
      console.warn('[Preload] Failed to fetch remote patterns:', e)
    }
  }

  private async processQueue() {
    if (this.isProcessing || this.queue.length === 0) return
    
    this.isProcessing = true
    
    // 使用 requestIdleCallback 在浏览器空闲时加载
    const processNextBatch = () => {
      if (this.queue.length === 0) {
        this.isProcessing = false
        console.log('[Preload] Queue empty, finished.')
        return
      }

      // 取出一批任务
      const batch = this.queue.splice(0, this.concurrency)
      
      Promise.all(batch.map(url => this.preloadResource(url)))
        .then(() => {
          // 继续下一批
          if ('requestIdleCallback' in window) {
            (window as any).requestIdleCallback(() => processNextBatch(), { timeout: 2000 })
          } else {
            setTimeout(processNextBatch, 200)
          }
        })
    }

    processNextBatch()
  }

  private preloadResource(url: string): Promise<void> {
    return new Promise((resolve) => {
      // 检查是否已经加载过
      if (this.loaded.has(url)) {
        resolve()
        return
      }

      // 根据文件类型选择加载方式
      if (url.endsWith('.glb') || url.endsWith('.gltf')) {
        // 使用 fetch 预加载模型数据
        fetch(url)
          .then(res => res.blob())
          .then(() => {
            this.loaded.add(url)
            // console.debug(`[Preload] Model cached: ${url}`)
            resolve()
          })
          .catch(() => resolve()) // 失败也 resolve，不阻塞
      } else {
        // 图片使用 Image 对象预加载
        const img = new Image()
        img.onload = () => {
          this.loaded.add(url)
          // console.debug(`[Preload] Image cached: ${url}`)
          resolve()
        }
        img.onerror = () => resolve()
        img.src = url
      }
    })
  }
}

export const preloadService = PreloadService.getInstance()
