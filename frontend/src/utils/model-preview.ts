import * as THREE from 'three'
import { GLTFLoader } from 'three/examples/jsm/loaders/GLTFLoader.js'

export class ModelPreviewGenerator {
  private renderer: THREE.WebGLRenderer
  private scene: THREE.Scene
  private camera: THREE.OrthographicCamera
  private gltfLoader: GLTFLoader
  private textureLoader: THREE.TextureLoader
  private currentView: 'front' | 'left' | 'right' | 'top' = 'front'
  private previewCache = new Map<string, string>()
  private inflight = new Map<string, Promise<string>>()
  private maxCacheEntries = 40
  private taskChain: Promise<void> = Promise.resolve()

  constructor(width = 512, height = 512) {
    this.renderer = new THREE.WebGLRenderer({
      alpha: true,
      antialias: true,
      preserveDrawingBuffer: true,
    })
    this.renderer.setSize(width, height)
    this.renderer.setPixelRatio(window.devicePixelRatio || 1)
    this.renderer.outputColorSpace = THREE.SRGBColorSpace

    this.scene = new THREE.Scene()

    // Initial camera setup (will be updated per model)
    this.camera = new THREE.OrthographicCamera(-1, 1, 1, -1, 0.1, 100)
    this.updateCameraPosition()

    // Lighting
    // Increased intensity to ensure textures look bright and close to original image
    const ambientLight = new THREE.AmbientLight(0xffffff, 1.5)
    this.scene.add(ambientLight)

    const dirLight = new THREE.DirectionalLight(0xffffff, 1.2)
    dirLight.position.set(5, 5, 10)
    this.scene.add(dirLight)

    // Add fill light from opposite side
    const fillLight = new THREE.DirectionalLight(0xffffff, 0.8)
    fillLight.position.set(-5, 0, 5)
    this.scene.add(fillLight)

    this.gltfLoader = new GLTFLoader()
    this.textureLoader = new THREE.TextureLoader()
  }

  public setView(view: 'front' | 'left' | 'right' | 'top') {
    this.currentView = view
    this.updateCameraPosition()
  }

  private makeCacheKey(modelUrl: string, textureUrl?: string) {
    return `${this.currentView}::${modelUrl}::${textureUrl || ''}`
  }

  private touchCacheEntry(key: string, value: string) {
    if (this.previewCache.has(key)) this.previewCache.delete(key)
    this.previewCache.set(key, value)
    while (this.previewCache.size > this.maxCacheEntries) {
      const oldestKey = this.previewCache.keys().next().value
      if (!oldestKey) break
      this.previewCache.delete(oldestKey)
    }
  }

  private enqueue<T>(task: () => Promise<T>): Promise<T> {
    const run = this.taskChain.then(task, task)
    this.taskChain = run.then(
      () => undefined,
      () => undefined,
    )
    return run
  }

  private updateCameraPosition() {
    // Reset position and up vector
    this.camera.up.set(0, 1, 0)

    switch (this.currentView) {
      case 'front':
        this.camera.position.set(0, 0, 10)
        break
      case 'left':
        this.camera.position.set(-10, 0, 0)
        break
      case 'right':
        this.camera.position.set(10, 0, 0)
        break
      case 'top':
        this.camera.position.set(0, 10, 0)
        this.camera.up.set(0, 0, -1) // Adjust up vector for top view so "up" is "back"
        break
    }
    this.camera.lookAt(0, 0, 0)
  }

  async generatePreview(modelUrl: string, textureUrl?: string): Promise<string> {
    const key = this.makeCacheKey(modelUrl, textureUrl)
    const cached = this.previewCache.get(key)
    if (cached) {
      this.touchCacheEntry(key, cached)
      return cached
    }

    const existing = this.inflight.get(key)
    if (existing) return existing

    const promise = this.enqueue(() => this.generatePreviewUncached(modelUrl, textureUrl))
      .then((dataUrl) => {
        this.touchCacheEntry(key, dataUrl)
        return dataUrl
      })
      .finally(() => {
        this.inflight.delete(key)
      })

    this.inflight.set(key, promise)
    return promise
  }

  private async generatePreviewUncached(modelUrl: string, textureUrl?: string): Promise<string> {
    // Load Texture if provided
    let texture: THREE.Texture | null = null
    if (textureUrl) {
      texture = await new Promise<THREE.Texture | null>((res) => {
        this.textureLoader.load(
          textureUrl,
          (tex) => {
            tex.colorSpace = THREE.SRGBColorSpace
            tex.wrapS = tex.wrapT = THREE.RepeatWrapping
            tex.flipY = false
            res(tex)
          },
          undefined,
          () => res(null),
        )
      })
    }

    try {
      const dataUrl = await new Promise<string>((resolve, reject) => {
        this.gltfLoader.load(
          modelUrl,
          (gltf) => {
            const model = gltf.scene

            model.traverse((child) => {
              if ((child as THREE.Mesh).isMesh) {
                const mesh = child as THREE.Mesh
                const oldMat = mesh.material as THREE.MeshStandardMaterial

                if (texture) {
                  const newMat = new THREE.MeshStandardMaterial({
                    color: 0xffffff,
                    map: texture,
                    roughness: 0.8,
                    metalness: 0.1,
                    normalMap: oldMat.normalMap,
                    aoMap: oldMat.aoMap,
                  })
                  mesh.material = newMat
                } else {
                  const newMat = oldMat.clone()
                  if (newMat.metalness > 0.1) newMat.metalness = 0.1
                  if (newMat.roughness < 0.6) newMat.roughness = 0.6
                  mesh.material = newMat
                }
              }
            })

            const box = new THREE.Box3().setFromObject(model)
            const size = box.getSize(new THREE.Vector3())
            const center = box.getCenter(new THREE.Vector3())

            model.position.x = -center.x
            model.position.y = -center.y
            model.position.z = -center.z

            this.scene.add(model)

            let viewWidth = size.x
            let viewHeight = size.y

            switch (this.currentView) {
              case 'left':
              case 'right':
                viewWidth = size.z
                viewHeight = size.y
                break
              case 'top':
                viewWidth = size.x
                viewHeight = size.z
                break
            }

            const aspect = viewWidth / viewHeight
            const maxRes = 1024
            let width: number
            let height: number
            if (aspect > 1) {
              width = maxRes
              height = Math.round(maxRes / aspect)
            } else {
              height = maxRes
              width = Math.round(maxRes * aspect)
            }
            this.renderer.setSize(width, height)

            const padding = 0
            this.camera.left = -viewWidth / 2 - padding
            this.camera.right = viewWidth / 2 + padding
            this.camera.top = viewHeight / 2 + padding
            this.camera.bottom = -viewHeight / 2 - padding
            this.camera.updateProjectionMatrix()

            this.renderer.render(this.scene, this.camera)
            this.renderer.render(this.scene, this.camera)

            const out = this.renderer.domElement.toDataURL('image/png', 0.8)

            this.scene.remove(model)
            model.traverse((child) => {
              if ((child as THREE.Mesh).isMesh) {
                const mesh = child as THREE.Mesh
                mesh.geometry.dispose()
                if (Array.isArray(mesh.material)) {
                  mesh.material.forEach((m) => m.dispose())
                } else {
                  mesh.material.dispose()
                }
              }
            })

            resolve(out)
          },
          undefined,
          (error) => {
            console.error('GLTF load error:', error)
            reject(new Error(`Failed to load model: ${modelUrl}`))
          },
        )
      })

      return dataUrl
    } finally {
      if (texture) texture.dispose()
    }
  }

  dispose() {
    this.renderer.dispose()
  }
}
