<template>
  <div class="preview-2d-container" ref="container">
    <canvas
      ref="canvas"
      @mousedown="handleMouseDown"
      @mousemove="handleMouseMove"
      @mouseup="handleMouseUp"
      @mouseleave="handleMouseUp"
      @wheel.prevent="handleWheel"
    ></canvas>
    <div v-if="isLoading" class="loading-overlay">
      <div class="spinner"></div>
    </div>
    <div v-if="isDragging" class="interaction-hint">
      {{ interactionHint }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, onUnmounted, computed } from 'vue'
import { useTombstoneStore } from '@/stores/tombstone'
import type { OverlayConfig, TextConfig, TombstoneConfig } from '@/stores/tombstone'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
const store = useTombstoneStore()
const canvas = ref<HTMLCanvasElement | null>(null)
const container = ref<HTMLDivElement | null>(null)
const isLoading = ref(false)
const isDragging = ref(false)
const isResizing = ref(false)
const isRotating = ref(false)
const activeHandle = ref<string | null>(null)

const interactionHint = computed(() => {
  if (isRotating.value) return t('design.preview.rotating')
  if (isResizing.value) return t('design.preview.resizing')
  if (isDragging.value) return t('design.preview.moving')
  return ''
})

let drawRafId: number | null = null
let drawToken = 0
let drawing = false
let pendingDraw = false
let destroyed = false

// Drag state
let startX = 0
let startY = 0
let startLocalMx = 0
let startLocalMy = 0
let initialOffsetX = 0
let initialOffsetY = 0
let initialScaleX = 1
let initialScaleY = 1
let initialWidth = 0
let initialHeight = 0
let initialRotation = 0
let initialFontSize = 0 // For text resizing
let initialAngle = 0 // For rotation calculation

// Hit testing state
interface HitRegion {
  type: 'overlay' | 'text' | 'ceramic'
  id: string
  cx: number
  cy: number
  width: number
  height: number
  rotation: number
  corners?: { x: number, y: number, name: string }[]
  rotateHandle?: { x: number, y: number }
  deleteHandle?: { x: number, y: number }
}

let hitRegions: HitRegion[] = []
let currentDragTarget: {
  type: 'overlay' | 'text' | 'ceramic',
  id: string,
  action: 'move' | 'resize' | 'rotate',
  handle?: string
} | null = null

// Cache loaded images
const imageCache = new Map<string, HTMLImageElement>()

// Resize observer
let resizeObserver: ResizeObserver | null = null

// Constants for layout (virtual units)
const BASE_HEIGHT = 0.25
const BASE_WIDTH_RATIO = 1.8
const VASE_HEIGHT = 0.35
const VASE_WIDTH = 0.15

function tryErase(mx: number, my: number) {
  if (!store.isEraserActive || !store.selectedOverlayId) return false

  const region = hitRegions.find(r => r.type === 'overlay' && r.id === store.selectedOverlayId)
  if (region) {
    const dx = mx - region.cx
    const dy = my - region.cy
    const angle = -region.rotation
    const rx = dx * Math.cos(angle) - dy * Math.sin(angle)
    const ry = dx * Math.sin(angle) + dy * Math.cos(angle)

    if (Math.abs(rx) <= region.width / 2 && Math.abs(ry) <= region.height / 2) {
       if (!container.value) return false
       const rect = container.value.getBoundingClientRect()
       const padding = 40
       const topPadding = 120
       const availableW = rect.width - padding * 2
       const availableH = rect.height - padding - topPadding
       const tabletW = store.config.width
       const tabletH = store.config.height
       const baseW = tabletW * BASE_WIDTH_RATIO
       const totalW = baseW
       const totalH = tabletH + BASE_HEIGHT
       const scaleFactor = Math.min(availableW / totalW, availableH / totalH)

       const lx = rx / scaleFactor
       const ly = ry / scaleFactor

       if (store.eraserMode === 'restore') {
          store.removeErasuresInRadius(store.selectedOverlayId, lx, ly, 0.02)
       } else {
          store.addErasure(store.selectedOverlayId, { x: lx, y: ly, r: 0.02 })
       }
       return true
    }
  }
  return false
}

function handleMouseDown(e: MouseEvent) {
  if (!container.value) return

  e.stopImmediatePropagation()

  const mx = e.offsetX
  const my = e.offsetY

  if (store.isEraserActive) {
    tryErase(mx, my)
    return
  }

  // Check handles first (if any item is selected)
  const selectedId = store.selectedOverlayId || store.selectedTextId || store.selectedCeramicId
  const selectedType = store.selectedOverlayId ? 'overlay' : (store.selectedTextId ? 'text' : (store.selectedCeramicId ? 'ceramic' : null))

  if (selectedId && selectedType) {
    const region = hitRegions.find(r => r.type === selectedType && r.id === selectedId)
    if (region) {
      // 0. Check Delete Handle
      if (region.deleteHandle) {
         const HANDLE_SIZE = 15
         if (Math.abs(mx - region.deleteHandle.x) <= HANDLE_SIZE && Math.abs(my - region.deleteHandle.y) <= HANDLE_SIZE) {
           if (selectedType === 'overlay') {
             store.removeOverlay(selectedId)
           } else if (selectedType === 'ceramic') {
             store.removeCeramicPhoto(selectedId)
           } else {
             store.removeText(selectedId)
           }
           return
         }
      }

      // 1. Check Rotation Handle
      if (region.rotateHandle) {
        const HANDLE_SIZE = 15
        if (Math.abs(mx - region.rotateHandle.x) <= HANDLE_SIZE && Math.abs(my - region.rotateHandle.y) <= HANDLE_SIZE) {
          isRotating.value = true
          currentDragTarget = { type: selectedType, id: selectedId, action: 'rotate' }

          // Calculate initial angle relative to center
          initialAngle = Math.atan2(my - region.cy, mx - region.cx)

          if (selectedType === 'overlay') {
             const overlay = store.config.overlays.find(o => o.id === selectedId)
             initialRotation = overlay ? overlay.rotation : 0
          } else if (selectedType === 'ceramic') {
             const photo = store.config.ceramicPhotos.find(p => p.id === selectedId)
             initialRotation = photo ? photo.rotation : 0
          } else {
             const text = store.config.texts.find(t => t.id === selectedId)
             initialRotation = text ? text.rotation : 0
          }
          return
        }
      }

      // 2. Check Resize Handles (Overlay and Text)
      if (region.corners) {
        const HANDLE_SIZE = 15
        for (const corner of region.corners) {
          if (Math.abs(mx - corner.x) <= HANDLE_SIZE && Math.abs(my - corner.y) <= HANDLE_SIZE) {
            isResizing.value = true
            activeHandle.value = corner.name
            currentDragTarget = { type: selectedType, id: selectedId, action: 'resize', handle: corner.name }

            startX = e.clientX
            startY = e.clientY

            // Calculate startLocalMx/My for offset-preserving resize
            const dx = mx - region.cx
            const dy = my - region.cy
            const angle = -region.rotation
            startLocalMx = dx * Math.cos(angle) - dy * Math.sin(angle)
            startLocalMy = dx * Math.sin(angle) + dy * Math.cos(angle)

            // Prevent division by zero
            if (Math.abs(startLocalMx) < 0.1) startLocalMx = startLocalMx >= 0 ? 0.1 : -0.1
            if (Math.abs(startLocalMy) < 0.1) startLocalMy = startLocalMy >= 0 ? 0.1 : -0.1

            initialWidth = region.width
            initialHeight = region.height

            if (selectedType === 'overlay') {
              const overlay = store.config.overlays.find(o => o.id === selectedId)
              if (overlay) {
                initialScaleX = overlay.scaleX
                initialScaleY = overlay.scaleY
              }
            } else if (selectedType === 'ceramic') {
               const photo = store.config.ceramicPhotos.find(p => p.id === selectedId)
               if (photo) {
                 // For ceramic, we resize width/height directly
                 initialWidth = photo.width
                 initialHeight = photo.height
               }
            } else if (selectedType === 'text') {
              const text = store.config.texts.find(t => t.id === selectedId)
              if (text) {
                initialFontSize = text.fontSize
              }
            }
            return
          }
        }
      }
    }
  }

  // 3. Check Body Hits (Reverse order)
  for (let i = hitRegions.length - 1; i >= 0; i--) {
    const region = hitRegions[i]

    // Hit test logic
    const dx = mx - region.cx
    const dy = my - region.cy
    const angle = -region.rotation
    const rx = dx * Math.cos(angle) - dy * Math.sin(angle)
    const ry = dx * Math.sin(angle) + dy * Math.cos(angle)

    if (Math.abs(rx) <= region.width / 2 && Math.abs(ry) <= region.height / 2) {
      isDragging.value = true
      startX = e.clientX
      startY = e.clientY

      if (region.type === 'overlay') {
        store.selectOverlay(region.id)
        currentDragTarget = { type: 'overlay', id: region.id, action: 'move' }
        const overlay = store.config.overlays.find(o => o.id === region.id)
        if (overlay) {
          initialOffsetX = overlay.x
          initialOffsetY = overlay.y
        }
      } else if (region.type === 'ceramic') {
        store.selectCeramicPhoto(region.id)
        currentDragTarget = { type: 'ceramic', id: region.id, action: 'move' }
        const photo = store.config.ceramicPhotos.find(p => p.id === region.id)
        if (photo) {
          initialOffsetX = photo.x
          initialOffsetY = photo.y
        }
      } else if (region.type === 'text') {
        store.selectText(region.id)
        currentDragTarget = { type: 'text', id: region.id, action: 'move' }
        const text = store.config.texts.find(t => t.id === region.id)
        if (text) {
          initialOffsetX = text.x
          initialOffsetY = text.y
        }
      }
      return
    }
  }

  // If clicked on nothing, deselect
  store.selectOverlay(null)
  store.selectText(null)
  store.selectCeramicPhoto(null)
}

function handleMouseMove(e: MouseEvent) {
  if (!container.value) return
  const mx = e.offsetX
  const my = e.offsetY

  if (store.isEraserActive) {
     if (e.buttons === 1) {
       tryErase(mx, my)
     }
     return
  }

  // 1. Drag/Resize/Rotate Logic
  if (currentDragTarget) {
    // Rotate Logic
    if (currentDragTarget.action === 'rotate') {
       const region = hitRegions.find(r => r.type === currentDragTarget?.type && r.id === currentDragTarget?.id)
       if (!region) return

       // Calculate new angle
       const currentAngle = Math.atan2(my - region.cy, mx - region.cx)
       // Delta angle
       const deltaAngle = currentAngle - initialAngle
       // Convert to degrees
       const deltaDeg = deltaAngle * 180 / Math.PI

       const newRotation = initialRotation + deltaDeg

       if (currentDragTarget.type === 'overlay') {
         store.updateOverlay(currentDragTarget.id, { rotation: newRotation })
       } else {
         store.updateText(currentDragTarget.id, { rotation: newRotation })
       }
       return
    }

    // Resize Logic
    if (currentDragTarget.action === 'resize') {
      const region = hitRegions.find(r => r.type === currentDragTarget?.type && r.id === currentDragTarget?.id)
      if (!region) return

      const currentHalfW = initialWidth / 2
      const currentHalfH = initialHeight / 2

      if (currentHalfW > 0 && currentHalfH > 0) {
        const dx = mx - region.cx
        const dy = my - region.cy
        const angle = -region.rotation
        const localMx = dx * Math.cos(angle) - dy * Math.sin(angle)
        const localMy = dx * Math.sin(angle) + dy * Math.cos(angle)

        if (currentDragTarget.type === 'overlay') {
          // Use ratio relative to start position to prevent jumping
          const scaleRatioX = Math.abs(localMx) / Math.abs(startLocalMx)
          const scaleRatioY = Math.abs(localMy) / Math.abs(startLocalMy)

          const newSX = initialScaleX * scaleRatioX
          const newSY = initialScaleY * scaleRatioY

          store.updateOverlay(currentDragTarget.id, {
            scaleX: Math.max(0.1, newSX),
            scaleY: Math.max(0.1, newSY)
          })
        } else if (currentDragTarget.type === 'ceramic') {
           // For ceramic, we resize width/height directly while maintaining aspect ratio
           const scaleRatioX = Math.abs(localMx) / Math.abs(startLocalMx)
           const scaleRatioY = Math.abs(localMy) / Math.abs(startLocalMy)
           const scale = Math.max(scaleRatioX, scaleRatioY)

           const newWidth = initialWidth * scale
           const newHeight = initialHeight * scale

           store.updateCeramicPhoto(currentDragTarget.id, {
             width: Math.max(0.01, newWidth),
             height: Math.max(0.01, newHeight)
           })
        } else if (currentDragTarget.type === 'text') {
           // For text, we scale font size based on max dimension change to maintain aspect ratio
           const scaleRatioX = Math.abs(localMx) / Math.abs(startLocalMx)
           const scaleRatioY = Math.abs(localMy) / Math.abs(startLocalMy)
           const scale = Math.max(scaleRatioX, scaleRatioY)

           const newFontSize = initialFontSize * scale
           store.updateText(currentDragTarget.id, {
             fontSize: Math.max(4, newFontSize)
           })
        }
      }
      return
    }

    // Move Logic
    if (currentDragTarget.action === 'move') {
      const dx = e.clientX - startX
      const dy = e.clientY - startY

      const rect = container.value.getBoundingClientRect()
      const padding = 40
      const availableW = rect.width - padding * 2
      const availableH = rect.height - padding * 2

      const tabletW = store.config.width
      const tabletH = store.config.height
      const baseW = tabletW * BASE_WIDTH_RATIO
      const totalW = baseW
      const totalH = tabletH + BASE_HEIGHT

      const scale = Math.min(availableW / totalW, availableH / totalH)

      const virtualDx = dx / scale
      const virtualDy = dy / scale

      if (currentDragTarget.type === 'overlay') {
        store.updateOverlay(currentDragTarget.id, {
          x: initialOffsetX + virtualDx,
          y: initialOffsetY + virtualDy
        })
      } else if (currentDragTarget.type === 'ceramic') {
        store.updateCeramicPhoto(currentDragTarget.id, {
          x: initialOffsetX + virtualDx,
          y: initialOffsetY + virtualDy
        })
      } else if (currentDragTarget.type === 'text') {
        store.updateText(currentDragTarget.id, {
          x: initialOffsetX + virtualDx,
          y: initialOffsetY + virtualDy
        })
      }
      return
    }
  }

  // 2. Cursor Feedback
  let cursor = 'default'
  let found = false

  // Check handles first
  const selectedId = store.selectedOverlayId || store.selectedTextId || store.selectedCeramicId
  const selectedType = store.selectedOverlayId ? 'overlay' : (store.selectedTextId ? 'text' : (store.selectedCeramicId ? 'ceramic' : null))

  if (selectedId && selectedType) {
    const region = hitRegions.find(r => r.type === selectedType && r.id === selectedId)
    if (region) {
      // Delete Handle
      if (region.deleteHandle) {
        const HANDLE_SIZE = 15
        if (Math.abs(mx - region.deleteHandle.x) <= HANDLE_SIZE && Math.abs(my - region.deleteHandle.y) <= HANDLE_SIZE) {
          cursor = 'pointer'
          found = true
        }
      }

      // Rotate handle
      if (!found && region.rotateHandle) {
        const HANDLE_SIZE = 15
        if (Math.abs(mx - region.rotateHandle.x) <= HANDLE_SIZE && Math.abs(my - region.rotateHandle.y) <= HANDLE_SIZE) {
          cursor = 'grab' // or a rotate cursor url
          found = true
        }
      }

      // Resize handles (Overlay and Text)
      if (!found && region.corners) {
        const HANDLE_SIZE = 15
        for (const corner of region.corners) {
          if (Math.abs(mx - corner.x) <= HANDLE_SIZE && Math.abs(my - corner.y) <= HANDLE_SIZE) {
             const cursorMap: Record<string, string> = {
              'tl': 'nwse-resize', 'br': 'nwse-resize',
              'tr': 'nesw-resize', 'bl': 'nesw-resize'
            }
            cursor = cursorMap[corner.name] || 'pointer'
            found = true
            break
          }
        }
      }
    }
  }

  if (!found) {
    // Check bodies
    for (let i = hitRegions.length - 1; i >= 0; i--) {
      const region = hitRegions[i]
      const dx = mx - region.cx
      const dy = my - region.cy
      const angle = -region.rotation
      const rx = dx * Math.cos(angle) - dy * Math.sin(angle)
      const ry = dx * Math.sin(angle) + dy * Math.cos(angle)

      if (Math.abs(rx) <= region.width / 2 && Math.abs(ry) <= region.height / 2) {
        cursor = 'move'
        found = true
        break
      }
    }
  }

  if (canvas.value) canvas.value.style.cursor = cursor
}

function handleMouseUp() {
  isDragging.value = false
  isResizing.value = false
  isRotating.value = false
  activeHandle.value = null
  currentDragTarget = null
  if (canvas.value) canvas.value.style.cursor = 'default'
}

function handleWheel(e: WheelEvent) {
  if (!store.selectedOverlayId) return

  // Zoom (Scale) the selected overlay
  const zoomSpeed = 0.001
  const delta = -e.deltaY * zoomSpeed

  const overlay = store.config.overlays.find(o => o.id === store.selectedOverlayId)
  if (overlay) {
    let newScaleX = overlay.scaleX + delta
    let newScaleY = overlay.scaleY + delta

    newScaleX = Math.max(0.1, Math.min(5, newScaleX))
    newScaleY = Math.max(0.1, Math.min(5, newScaleY))

    store.updateOverlay(overlay.id, {
      scaleX: newScaleX,
      scaleY: newScaleY
    })
  }
}

function handleKeyDown(e: KeyboardEvent) {
  if (e.target instanceof HTMLInputElement || e.target instanceof HTMLTextAreaElement) {
    return
  }

  if (e.key === 'Backspace' || e.key === 'Delete') {
    if (store.selectedOverlayId) {
      store.removeOverlay(store.selectedOverlayId)
    } else if (store.selectedCeramicId) {
      store.removeCeramicPhoto(store.selectedCeramicId)
    } else if (store.selectedTextId) {
      store.removeText(store.selectedTextId)
    }
  }
}

onMounted(() => {
  if (container.value) {
    resizeObserver = new ResizeObserver(() => {
      scheduleDraw()
    })
    resizeObserver.observe(container.value)
  }
  window.addEventListener('keydown', handleKeyDown)
  scheduleDraw()
})

onUnmounted(() => {
  destroyed = true
  if (drawRafId !== null) {
    cancelAnimationFrame(drawRafId)
    drawRafId = null
  }
  if (resizeObserver) {
    resizeObserver.disconnect()
  }
  window.removeEventListener('keydown', handleKeyDown)
})

// Watch for config changes
watch(
  () => store.config,
  () => {
    scheduleDraw()
  },
  { deep: true }
)

// Watch selection changes
watch(
  [() => store.selectedOverlayId, () => store.selectedTextId],
  () => {
    scheduleDraw()
  }
)

async function loadImage(url: string): Promise<HTMLImageElement> {
  if (imageCache.has(url)) return imageCache.get(url)!

  return new Promise((resolve, reject) => {
    const img = new Image()
    img.crossOrigin = 'Anonymous'
    img.onload = () => {
      imageCache.set(url, img)
      resolve(img)
    }
    img.onerror = reject
    img.src = url
  })
}

function snapshotConfig(): TombstoneConfig {
  const { overlays, ceramicPhotos, texts, ...rest } = store.config
  return {
    ...rest,
    overlays: overlays.map(o => ({ ...o })),
    ceramicPhotos: ceramicPhotos ? ceramicPhotos.map(c => ({ ...c })) : [],
    texts: texts.map(t => ({ ...t }))
  }
}

function scheduleDraw() {
  if (destroyed) return
  if (drawing) {
    pendingDraw = true
    return
  }
  if (drawRafId !== null) return
  drawRafId = requestAnimationFrame(() => {
    drawRafId = null
    runDraw()
  })
}

function hasRenderableContent(config: TombstoneConfig) {
  const hasModels = Boolean(config.baseModelUrl || config.tabletModelUrl || config.vaseModelUrl || config.textureUrl)
  const hasModelImages = Boolean(config.baseImageUrl || config.tabletImageUrl || config.vaseImageUrl)
  const hasOverlays = Array.isArray(config.overlays) && config.overlays.some(o => !!o.textureUrl)
  const hasCeramics = Array.isArray(config.ceramicPhotos) && config.ceramicPhotos.length > 0
  const hasTexts = Array.isArray(config.texts) && config.texts.some(t => (t.content || '').trim().length > 0)
  return hasModels || hasModelImages || hasOverlays || hasCeramics || hasTexts
}

function renderEmptyCanvas() {
  if (!canvas.value || !container.value) return
  const ctx = canvas.value.getContext('2d')
  if (!ctx) return

  const rect = container.value.getBoundingClientRect()
  const dpr = window.devicePixelRatio || 1
  canvas.value.width = rect.width * dpr
  canvas.value.height = rect.height * dpr

  ctx.save()
  ctx.scale(dpr, dpr)
  ctx.clearRect(0, 0, rect.width, rect.height)
  ctx.restore()

  hitRegions = []
}

async function runDraw() {
  if (!canvas.value || !container.value || destroyed) return

  drawing = true
  pendingDraw = false
  const token = ++drawToken
  const config = snapshotConfig()

  if (!hasRenderableContent(config)) {
    renderEmptyCanvas()
    isLoading.value = false
    drawing = false
    if (pendingDraw) scheduleDraw()
    return
  }

  const promises = [
    config.textureUrl ? loadImage(config.textureUrl).catch(e => { console.error('Load texture failed', e); return null }) : Promise.resolve(null),
    config.baseImageUrl ? loadImage(config.baseImageUrl).catch(e => { console.error('Load base failed', e); return null }) : Promise.resolve(null),
    config.tabletImageUrl ? loadImage(config.tabletImageUrl).catch(e => { console.error('Load tablet failed', e); return null }) : Promise.resolve(null),
    config.vaseImageUrl ? loadImage(config.vaseImageUrl).catch(e => { console.error('Load vase failed', e); return null }) : Promise.resolve(null),
    ...config.overlays.map(o => loadImage(o.textureUrl).catch(e => { console.error('Load overlay failed', o.textureUrl, e); return null })),
    ...(config.ceramicPhotos || []).map(c => loadImage(c.url).catch(e => { console.error('Load ceramic failed', c.url, e); return null }))
  ]

  isLoading.value = true
  const results = await Promise.all(promises)
  if (destroyed || token !== drawToken) {
    isLoading.value = false
    drawing = false
    return
  }

  const tabletTextureImg = results[0] as HTMLImageElement | null
  const baseModelImg = results[1] as HTMLImageElement | null
  const tabletModelImg = results[2] as HTMLImageElement | null
  const vaseModelImg = results[3] as HTMLImageElement | null

  const overlayCount = config.overlays.length
  const overlayImgs = results.slice(4, 4 + overlayCount) as (HTMLImageElement | null)[]
  const ceramicImgs = results.slice(4 + overlayCount) as (HTMLImageElement | null)[]

  try {
    render(config, tabletTextureImg, baseModelImg, tabletModelImg, vaseModelImg, overlayImgs, ceramicImgs)
  } catch (e) {
    console.error('Render error:', e)
  } finally {
    isLoading.value = false
    drawing = false
    if (pendingDraw) scheduleDraw()
  }
}

function render(
  config: TombstoneConfig,
  tabletTextureImg: HTMLImageElement | null,
  baseModelImg: HTMLImageElement | null,
  tabletModelImg: HTMLImageElement | null,
  vaseModelImg: HTMLImageElement | null,
  overlayImgs: (HTMLImageElement | null)[],
  ceramicImgs: (HTMLImageElement | null)[]
) {
  if (!canvas.value || !container.value) return
  const ctx = canvas.value.getContext('2d')
  if (!ctx) return

  // Update canvas size
  const rect = container.value.getBoundingClientRect()
  const dpr = window.devicePixelRatio || 1
  canvas.value.width = rect.width * dpr
  canvas.value.height = rect.height * dpr
  ctx.scale(dpr, dpr)

  const width = rect.width
  const height = rect.height

  // Reset hit regions (ATOMIC UPDATE)
  hitRegions = []

  ctx.clearRect(0, 0, width, height)

  // Layout calc
  const tabletW = config.width
  const tabletH = config.height
  const baseW = tabletW * BASE_WIDTH_RATIO
  const totalW = baseW
  const totalH = tabletH + BASE_HEIGHT

  // Dynamic padding for small viewports (e.g. 500% zoom)
  let padding = 40
  let topPadding = 120

  if (width < 300 || height < 300) {
    padding = 5
    topPadding = 10
  } else if (width < 600 || height < 600) {
    padding = 20
    topPadding = 40
  }

  let availableW = width - padding * 2
  let availableH = height - padding - topPadding

  // Prevent negative dimensions (inverted rendering)
  if (availableW < 1) availableW = 1
  if (availableH < 1) availableH = 1

  const scale = Math.min(availableW / totalW, availableH / totalH)

  const centerX = width / 2
  const bottomY = height - padding

  // --- Draw Base ---
  const basePixelW = baseW * scale
  // Use actual image aspect ratio if available
  let basePixelH = BASE_HEIGHT * scale

  const baseX = centerX - basePixelW / 2
  // We align the base to the bottomY
  let baseY = bottomY - basePixelH

  ctx.save()
  if (baseModelImg) {
    // Draw base model image
    // Calculate height based on image aspect to avoid distortion/padding issues
    const imgAspect = baseModelImg.width / baseModelImg.height
    const renderH = basePixelW / imgAspect
    // Re-align Y to bottom
    const renderY = bottomY - renderH

    // Update actual top of base
    baseY = renderY

    // Update basePixelH for tablet positioning?
    // The gap issue is because the legacy logic assumes BASE_HEIGHT.
    // If the rendered base is shorter/taller, we need to know where the "top" of the base is.
    // But the image is just a box.
    // Assuming the image is TIGHTLY cropped now (thanks to ModelPreviewGenerator update),
    // The top of the image IS the top of the base.

    // So we should draw it bottom-aligned.
    ctx.drawImage(baseModelImg, baseX, renderY, basePixelW, renderH)

    // Update the "visual" base height for the tablet to sit on
    basePixelH = renderH
  } else {
    const baseGradient = ctx.createLinearGradient(baseX, baseY, baseX, baseY + basePixelH)
    baseGradient.addColorStop(0, '#e0e0e0')
    baseGradient.addColorStop(0.5, '#f5f5f5')
    baseGradient.addColorStop(1, '#d0d0d0')
    ctx.fillStyle = baseGradient
    roundRect(ctx, baseX, baseY, basePixelW, basePixelH, 5)
    ctx.fill()
    drawNoise(ctx, baseX, baseY, basePixelW, basePixelH, 0.05)
  }
  ctx.restore()

  // --- Draw Tablet ---
  const tabletPixelW = tabletW * scale
  const tabletPixelH = tabletH * scale
  const tabletX = centerX - tabletPixelW / 2
  // Sit on top of the base (which might have dynamic height now)
  const tabletY = bottomY - basePixelH - tabletPixelH

  ctx.save()

  if (tabletModelImg) {
    // If tablet model image exists, draw it instead of path
    // NOTE: Overlays need to be clipped to this image's alpha if possible,
    // but Canvas API doesn't easily allow "clip to image alpha" for subsequent draws without temp canvas.
    // For now, we just draw the tablet image.
    // Ideally, we should use a mask or composite operation if we want overlays to be clipped strictly to the stone shape.
    // But standard behavior:
    ctx.drawImage(tabletModelImg, tabletX, tabletY, tabletPixelW, tabletPixelH)

    // For overlays to be visible ON TOP of this tablet but clipped to it:
    // We can use 'source-atop' composite mode if we draw overlays immediately after?
    // Let's try a simple rectangular clip for now or just let them float on top (user can resize).
    // Or, assume the tablet fills the rect roughly.

    // Re-apply texture (color/material) if needed?
    // No, the snapshot IS the material.
    // But wait, "click tablet -> changes theme". If theme is a texture, we might need to apply it.
    // But user said "I replaced materials with .glb". So the GLB IS the look.
    // If they apply a texture ON TOP of the GLB, that's advanced.
    // Let's assume the GLB snapshot is final.

    // But we need a clipping path for overlays if they drag them off-edge.
    // Without a path, we just use the rect.
    ctx.beginPath()
    ctx.rect(tabletX, tabletY, tabletPixelW, tabletPixelH)
    ctx.clip()

  } else {
    // Legacy Path Drawing
    ctx.beginPath()
    ctx.moveTo(tabletX, tabletY + tabletPixelH)
    ctx.lineTo(tabletX + tabletPixelW, tabletY + tabletPixelH)
    ctx.lineTo(tabletX + tabletPixelW, tabletY + tabletPixelH * 0.15)

    const topY = tabletY
    const shoulderY = tabletY + tabletPixelH * 0.15
    ctx.bezierCurveTo(
      tabletX + tabletPixelW * 0.75, topY - tabletPixelH * 0.1,
      tabletX + tabletPixelW * 0.25, topY + tabletPixelH * 0.1,
      tabletX, shoulderY
    )
    ctx.lineTo(tabletX, tabletY + tabletPixelH)
    ctx.closePath()

    // Clip
    ctx.clip()

    // Texture/Color
    if (tabletTextureImg) {
      ctx.drawImage(tabletTextureImg, tabletX, tabletY, tabletPixelW, tabletPixelH)
    } else {
      ctx.fillStyle = String(config.color)
      ctx.fill()
    }

    // Shading
    const shading = ctx.createLinearGradient(tabletX, tabletY, tabletX + tabletPixelW, tabletY + tabletPixelH)
    shading.addColorStop(0, 'rgba(255,255,255,0.1)')
    shading.addColorStop(0.5, 'rgba(0,0,0,0)')
    shading.addColorStop(1, 'rgba(0,0,0,0.2)')
    ctx.fillStyle = shading
    ctx.fill()
  }

  // --- Draw Overlays ---
    config.overlays.forEach((overlay, index) => {
      const img = overlayImgs[index]
      if (!img) return

      ctx.save()
      ctx.globalAlpha = overlay.opacity

      const finalW = tabletPixelW * overlay.scaleX
      const finalH = finalW * (img.height / img.width) * (overlay.scaleY / overlay.scaleX)

      const artX = tabletX + tabletPixelW / 2 + overlay.x * scale
      const artY = tabletY + tabletPixelH * 0.25 + overlay.y * scale

      ctx.translate(artX, artY)
      ctx.rotate(overlay.rotation * Math.PI / 180)

    // Draw Overlay Image with Tint and Effects
    // Use a temp canvas for tinting/erasing
    const tempCanvas = document.createElement('canvas')
    tempCanvas.width = finalW
    tempCanvas.height = finalH
    const tctx = tempCanvas.getContext('2d')
    if (tctx) {
       // 1. Draw Original
       tctx.drawImage(img, 0, 0, finalW, finalH)

       // 2. Apply Tint (Color)
       if (overlay.color) {
         tctx.globalCompositeOperation = 'source-in'
         tctx.fillStyle = overlay.color
         tctx.fillRect(0, 0, finalW, finalH)
         tctx.globalCompositeOperation = 'source-over'
       }

       // 3. Apply Erasures
       if (overlay.erasures && overlay.erasures.length > 0) {
         tctx.globalCompositeOperation = 'destination-out'
         tctx.fillStyle = '#000'
         overlay.erasures.forEach(e => {
           // e.x, e.y are in meters relative to center
           // Convert to pixel coordinates in temp canvas (center is finalW/2, finalH/2)
           const px = e.x * scale + finalW / 2
           const py = e.y * scale + finalH / 2
           const pr = e.r * scale

           tctx.beginPath()
           tctx.arc(px, py, pr, 0, Math.PI * 2)
           tctx.fill()
         })
         tctx.globalCompositeOperation = 'source-over'
       }
    }

    // 4. Draw to Main Canvas with Effects
    const eff = overlay.effect || 'none'
    if (eff === 'sunk') {
      // Draw Shadow (TopLeft Dark)
      ctx.save()
      ctx.globalCompositeOperation = 'source-over'
      // Draw silhouette in black
      // Actually we need the alpha of the tempCanvas
      ctx.globalAlpha = overlay.opacity * 0.7
      ctx.shadowColor = 'black'
      ctx.shadowBlur = 2
      ctx.shadowOffsetX = -1
      ctx.shadowOffsetY = -1
      ctx.drawImage(tempCanvas, -finalW / 2, -finalH / 2)

      // Draw Highlight (BottomRight White)
      ctx.shadowColor = 'white'
      ctx.shadowBlur = 2
      ctx.shadowOffsetX = 1
      ctx.shadowOffsetY = 1
      ctx.globalAlpha = overlay.opacity * 0.5
      ctx.drawImage(tempCanvas, -finalW / 2, -finalH / 2)
      ctx.restore()

      // Draw Main
      ctx.drawImage(tempCanvas, -finalW / 2, -finalH / 2)
    } else if (eff === 'raised') {
      // Opposite of sunk
      ctx.save()
      ctx.globalAlpha = overlay.opacity * 0.7
      ctx.shadowColor = 'black'
      ctx.shadowBlur = 2
      ctx.shadowOffsetX = 2
      ctx.shadowOffsetY = 2
      ctx.drawImage(tempCanvas, -finalW / 2, -finalH / 2)
      ctx.restore()

      ctx.drawImage(tempCanvas, -finalW / 2, -finalH / 2)
    } else if (eff === 'outline') {
       // Cheap outline: draw 4 times shifted
       ctx.save()
       // We need a solid color version of the tempCanvas for outline?
       // Or just draw the tempCanvas itself shifted
       // If it's an outline image already, this makes it thicker.
       // If it's a filled image, this outlines the shape.
       const offset = 1.5
       ctx.globalAlpha = overlay.opacity
       // Draw Outline Color (use tint or default black/white contrast)
       // Let's assume outline is black if light, white if dark? Or just black.
       // For simplicity, just use the image itself shifted.
       // Better: Draw shadow in all directions
       ctx.shadowColor = overlay.color ? (overlay.color === '#ffffff' ? '#000' : '#fff') : '#fff'
       ctx.shadowBlur = 0
       ctx.shadowOffsetX = offset
       ctx.shadowOffsetY = 0
       ctx.drawImage(tempCanvas, -finalW / 2, -finalH / 2)
       ctx.shadowOffsetX = -offset
       ctx.drawImage(tempCanvas, -finalW / 2, -finalH / 2)
       ctx.shadowOffsetX = 0
       ctx.shadowOffsetY = offset
       ctx.drawImage(tempCanvas, -finalW / 2, -finalH / 2)
       ctx.shadowOffsetY = -offset
       ctx.drawImage(tempCanvas, -finalW / 2, -finalH / 2)
       ctx.restore()

       ctx.drawImage(tempCanvas, -finalW / 2, -finalH / 2)
    } else if (eff === 'shadow') {
       ctx.save()
       ctx.shadowColor = 'rgba(0,0,0,0.6)'
       ctx.shadowBlur = 5
       ctx.shadowOffsetX = 3
       ctx.shadowOffsetY = 3
       ctx.drawImage(tempCanvas, -finalW / 2, -finalH / 2)
       ctx.restore()
    } else {
       ctx.drawImage(tempCanvas, -finalW / 2, -finalH / 2)
    }

    // ctx.drawImage(img, -finalW / 2, -finalH / 2, finalW, finalH)

    // Save hit region
    const rot = overlay.rotation * Math.PI / 180
    const hw = finalW / 2
    const hh = finalH / 2

    // Calculate corners for this overlay
    const corners = [
      { x: -hw, y: -hh, name: 'tl' },
      { x: hw, y: -hh, name: 'tr' },
      { x: hw, y: hh, name: 'br' },
      { x: -hw, y: hh, name: 'bl' }
    ].map(c => {
      const rx = c.x * Math.cos(rot) - c.y * Math.sin(rot)
      const ry = c.x * Math.sin(rot) + c.y * Math.cos(rot)
      return { x: rx + artX, y: ry + artY, name: c.name }
    })

    // Rotation Handle (Upwards)
    const handleDist = hh + 20
    const rhx = 0 * Math.cos(rot) - (-handleDist) * Math.sin(rot) + artX
    const rhy = 0 * Math.sin(rot) + (-handleDist) * Math.cos(rot) + artY

    // Delete Handle (Top Right, slightly offset)
    // tr is corners[1]
    const tr = corners[1]
    const dx = tr.x - artX
    const dy = tr.y - artY
    const len = Math.sqrt(dx*dx + dy*dy)
    const dhx = tr.x + (dx/len) * 25
    const dhy = tr.y + (dy/len) * 25

    hitRegions.push({
      type: 'overlay',
      id: overlay.id,
      cx: artX, cy: artY,
      width: finalW, height: finalH,
      rotation: rot,
      corners: corners,
      rotateHandle: { x: rhx, y: rhy },
      deleteHandle: { x: dhx, y: dhy }
    })

    ctx.restore()
  })

  // --- Draw Ceramic Photos ---
  if (config.ceramicPhotos) {
    config.ceramicPhotos.forEach((photo, index) => {
      const img = ceramicImgs[index]

      const photoW = photo.width * scale
      const photoH = photo.height * scale
      const photoX = tabletX + tabletPixelW / 2 + photo.x * scale
      const photoY = tabletY + tabletPixelH / 2 + photo.y * scale

      ctx.save()
      ctx.translate(photoX, photoY)
      ctx.rotate(photo.rotation * Math.PI / 180)

      // 1. Draw Body (Background/Border)
      ctx.beginPath()
      if (photo.shape === 'oval') {
        ctx.ellipse(0, 0, Math.abs(photoW / 2), Math.abs(photoH / 2), 0, 0, Math.PI * 2)
      } else {
        ctx.rect(-photoW / 2, -photoH / 2, photoW, photoH)
      }
      ctx.closePath()
      ctx.fillStyle = photo.borderColor || '#fff'
      ctx.fill()

      // 2. Draw Image (Inset if border exists)
      const borderW = (photo.borderWidth || 0) * scale
      const imgW = Math.max(0, photoW - 2 * borderW)
      const imgH = Math.max(0, photoH - 2 * borderW)

      if (imgW > 0 && imgH > 0) {
        ctx.save()
        ctx.beginPath()
        if (photo.shape === 'oval') {
          ctx.ellipse(0, 0, imgW / 2, imgH / 2, 0, 0, Math.PI * 2)
        } else {
          ctx.rect(-imgW / 2, -imgH / 2, imgW, imgH)
        }
        ctx.clip()

        // Draw Image
        if (img) {
          ctx.save()
          if (photo.blendMode && photo.blendMode !== 'normal') {
            ctx.globalCompositeOperation = photo.blendMode
          }
          ctx.globalAlpha = photo.opacity
          ctx.drawImage(img, -imgW / 2, -imgH / 2, imgW, imgH)
          ctx.restore()
        } else {
          ctx.fillStyle = '#eee'
          ctx.fill()
          ctx.fillStyle = '#999'
          ctx.textAlign = 'center'
          ctx.textBaseline = 'middle'
          ctx.font = '12px sans-serif'
          ctx.fillText(t('design.categories.ceramic'), 0, 0)
        }
        ctx.restore() // End clip
      }

      ctx.restore()

      // Register Hit Region
      const rot = photo.rotation * Math.PI / 180
      const hw = photoW / 2
      const hh = photoH / 2
      const corners = [
        { x: -hw, y: -hh, name: 'tl' },
        { x: hw, y: -hh, name: 'tr' },
        { x: hw, y: hh, name: 'br' },
        { x: -hw, y: hh, name: 'bl' }
      ].map(c => {
        const rx = c.x * Math.cos(rot) - c.y * Math.sin(rot)
        const ry = c.x * Math.sin(rot) + c.y * Math.cos(rot)
        return { x: rx + photoX, y: ry + photoY, name: c.name }
      })

      const handleDist = hh + 20
      const rhx = 0 * Math.cos(rot) - (-handleDist) * Math.sin(rot) + photoX
      const rhy = 0 * Math.sin(rot) + (-handleDist) * Math.cos(rot) + photoY

      const tr = corners[1]
      const dx = tr.x - photoX
      const dy = tr.y - photoY
      const len = Math.sqrt(dx*dx + dy*dy)
      const dhx = tr.x + (dx/len) * 25
      const dhy = tr.y + (dy/len) * 25

      hitRegions.push({
        type: 'ceramic',
        id: photo.id,
        cx: photoX, cy: photoY,
        width: photoW, height: photoH,
        rotation: rot,
        corners: corners,
        rotateHandle: { x: rhx, y: rhy },
        deleteHandle: { x: dhx, y: dhy }
      })
    })
  }

  ctx.restore() // End tablet clip

  // --- Draw Selection UI for Overlays ---
  if (store.selectedOverlayId) {
    const region = hitRegions.find(r => r.type === 'overlay' && r.id === store.selectedOverlayId)
    if (region && region.corners && region.rotateHandle && region.deleteHandle) {
      ctx.save()

      // Draw bounding box
      ctx.beginPath()
      const c = region.corners
      if (c.length === 4) {
        ctx.moveTo(c[0].x, c[0].y)
        ctx.lineTo(c[1].x, c[1].y)
        ctx.lineTo(c[2].x, c[2].y)
        ctx.lineTo(c[3].x, c[3].y)
        ctx.closePath()
        ctx.strokeStyle = 'rgba(0, 120, 215, 0.8)'
        ctx.lineWidth = 1.5
        ctx.stroke()

        // Draw Rotation Line
        // Find top midpoint
        const topMidX = (c[0].x + c[1].x) / 2
        const topMidY = (c[0].y + c[1].y) / 2
        ctx.beginPath()
        ctx.moveTo(topMidX, topMidY)
        ctx.lineTo(region.rotateHandle.x, region.rotateHandle.y)
        ctx.strokeStyle = 'rgba(0, 120, 215, 0.8)'
        ctx.stroke()

        // Draw Rotation Handle
        ctx.beginPath()
        ctx.arc(region.rotateHandle.x, region.rotateHandle.y, 6, 0, Math.PI * 2)
        ctx.fillStyle = '#fff'
        ctx.stroke()
        ctx.fill()

        // Draw Delete Handle
        ctx.beginPath()
        ctx.arc(region.deleteHandle.x, region.deleteHandle.y, 8, 0, Math.PI * 2)
        ctx.fillStyle = '#ff4444'
        ctx.fill()
        // X icon
        ctx.strokeStyle = '#fff'
        ctx.lineWidth = 2
        const dsize = 3
        ctx.beginPath()
        ctx.moveTo(region.deleteHandle.x - dsize, region.deleteHandle.y - dsize)
        ctx.lineTo(region.deleteHandle.x + dsize, region.deleteHandle.y + dsize)
        ctx.moveTo(region.deleteHandle.x + dsize, region.deleteHandle.y - dsize)
        ctx.lineTo(region.deleteHandle.x - dsize, region.deleteHandle.y + dsize)
        ctx.stroke()

        // Draw Resize Handles
        const VISUAL_HANDLE_SIZE = 12
        ctx.fillStyle = '#fff'
        ctx.strokeStyle = 'rgba(0, 120, 215, 1)'
        ctx.lineWidth = 2
        c.forEach(corner => {
          ctx.beginPath()
          ctx.arc(corner.x, corner.y, VISUAL_HANDLE_SIZE / 2, 0, Math.PI * 2)
          ctx.fill()
          ctx.stroke()
        })
      }
      ctx.restore()
    }
  }

  // --- Draw Selection UI for Ceramic ---
  if (store.selectedCeramicId) {
    const region = hitRegions.find(r => r.type === 'ceramic' && r.id === store.selectedCeramicId)
    if (region && region.corners && region.rotateHandle && region.deleteHandle) {
      ctx.save()

      // Draw bounding box
      ctx.beginPath()
      const c = region.corners
      if (c.length === 4) {
        ctx.moveTo(c[0].x, c[0].y)
        ctx.lineTo(c[1].x, c[1].y)
        ctx.lineTo(c[2].x, c[2].y)
        ctx.lineTo(c[3].x, c[3].y)
        ctx.closePath()
        ctx.strokeStyle = 'rgba(255, 140, 0, 0.8)' // Orange for ceramic
        ctx.lineWidth = 1.5
        ctx.stroke()

        // Draw Rotation Line
        const topMidX = (c[0].x + c[1].x) / 2
        const topMidY = (c[0].y + c[1].y) / 2
        ctx.beginPath()
        ctx.moveTo(topMidX, topMidY)
        ctx.lineTo(region.rotateHandle.x, region.rotateHandle.y)
        ctx.strokeStyle = 'rgba(255, 140, 0, 0.8)'
        ctx.stroke()

        // Draw Rotation Handle
        ctx.beginPath()
        ctx.arc(region.rotateHandle.x, region.rotateHandle.y, 6, 0, Math.PI * 2)
        ctx.fillStyle = '#fff'
        ctx.stroke()
        ctx.fill()

        // Draw Delete Handle
        ctx.beginPath()
        ctx.arc(region.deleteHandle.x, region.deleteHandle.y, 8, 0, Math.PI * 2)
        ctx.fillStyle = '#ff4444'
        ctx.fill()
        // X icon
        ctx.strokeStyle = '#fff'
        ctx.lineWidth = 2
        const dsize = 3
        ctx.beginPath()
        ctx.moveTo(region.deleteHandle.x - dsize, region.deleteHandle.y - dsize)
        ctx.lineTo(region.deleteHandle.x + dsize, region.deleteHandle.y + dsize)
        ctx.moveTo(region.deleteHandle.x + dsize, region.deleteHandle.y - dsize)
        ctx.lineTo(region.deleteHandle.x - dsize, region.deleteHandle.y + dsize)
        ctx.stroke()

        // Draw Resize Handles
        const VISUAL_HANDLE_SIZE = 12
        ctx.fillStyle = '#fff'
        ctx.strokeStyle = 'rgba(255, 140, 0, 1)'
        ctx.lineWidth = 2
        c.forEach(corner => {
          ctx.beginPath()
          ctx.arc(corner.x, corner.y, VISUAL_HANDLE_SIZE / 2, 0, Math.PI * 2)
          ctx.fill()
          ctx.stroke()
        })
      }
      ctx.restore()
    }
  }

  // --- Draw Vases ---
  if (config.vaseLeftVisible || config.vaseRightVisible) {
    const vasePixelH = VASE_HEIGHT * scale
    const vasePixelW = VASE_WIDTH * scale
    const vaseLeftX = baseX + (basePixelW - tabletPixelW) / 4 - vasePixelW / 2
    const vaseRightX = baseX + basePixelW - (basePixelW - tabletPixelW) / 4 - vasePixelW / 2
    const vaseY = baseY - vasePixelH

    const showLeft = config.vaseLeftVisible !== false
    const showRight = config.vaseRightVisible !== false

    // Determine texture/color to use for procedural vase
    // If user has loaded a custom vase model, use it (handled in if block).
    // If not, use procedural drawing.
    // If 'vaseMatchesTexture' is true:
    //   - If user has loaded a custom VASE model (glb), we can't easily retexture it here without 3D context.
    //     But the requirement says "vase model can choose whether material follows main texture".
    //     If 'vaseModelUrl' is present (meaning a custom GLB/Image was loaded for the vase), we are drawing 'vaseModelImg'.
    //     We can't easily tint an image in 2D canvas without complex composite operations or a separate tint buffer.
    //     However, if the user means the *procedural* vase, we already support it.
    //     If the user means the *imported* vase model image should be tinted/textured:
    //       - If it's an image of a vase, we can composite the texture ON TOP of it using 'source-in'?
    //       - Or if it's a GLB rendered to image, same thing.

    // Let's assume the user refers to the *uploaded custom model* needing to match the texture.
    // If config.vaseModelUrl is set, we draw vaseModelImg.
    // If vaseMatchesTexture is true, we should overlay the tabletTextureImg onto the vaseModelImg shape.

    const vaseTexture = config.vaseMatchesTexture ? tabletTextureImg : null
    const vaseColor = config.vaseMatchesTexture ? String(config.color) : undefined

    if (config.vaseModelUrl && vaseModelImg) {
      // Custom Model (Image)
      const drawCustomVase = (x: number, w: number) => {
        ctx.save()
        // 1. Draw the vase image
        ctx.drawImage(vaseModelImg, x, vaseY, w, vasePixelH)

        // 2. If matching texture, composite it on top
        if (config.vaseMatchesTexture) {
           // We need to clip to the vase image alpha.
           // Since we just drew it, we can use 'source-in' IF we were drawing on a clean layer.
           // But we are drawing on the main canvas with background. 'source-in' would erase background.
           // So we must use a temp canvas or 'source-atop' (which clips to existing content including background, so no).
           // We MUST use a temp canvas for the vase to apply texture masking.

           const vCanvas = document.createElement('canvas')
           vCanvas.width = w
           vCanvas.height = vasePixelH
           const vCtx = vCanvas.getContext('2d')
           if (vCtx) {
             // Draw vase shape
             vCtx.drawImage(vaseModelImg, 0, 0, w, vasePixelH)

             // Composite Texture
             vCtx.globalCompositeOperation = 'source-in'
             if (vaseTexture) {
               vCtx.drawImage(vaseTexture, 0, 0, w, vasePixelH)

               // Restore shading? The texture replaces the vase pixels.
               // We need to blend the original vase shading (shadows) with the texture.
               // Draw original vase again with 'multiply' or 'overlay'?
               vCtx.globalCompositeOperation = 'multiply'
               vCtx.drawImage(vaseModelImg, 0, 0, w, vasePixelH)
             } else if (vaseColor) {
               vCtx.fillStyle = vaseColor
               vCtx.fillRect(0, 0, w, vasePixelH)

               // Restore shading
               vCtx.globalCompositeOperation = 'multiply'
               vCtx.drawImage(vaseModelImg, 0, 0, w, vasePixelH)
             }

             // Draw result back to main canvas
             ctx.drawImage(vCanvas, x, vaseY)
           }
        }
        ctx.restore()
      }

      if (showLeft) drawCustomVase(vaseLeftX, vasePixelW)
      if (showRight) drawCustomVase(vaseRightX, vasePixelW)

    } else {
      // Procedural Vase (Already handled)
      if (showLeft) drawVase(ctx, vaseLeftX, vaseY, vasePixelW, vasePixelH, vaseTexture, vaseColor)
      if (showRight) drawVase(ctx, vaseRightX, vaseY, vasePixelW, vasePixelH, vaseTexture, vaseColor)
    }
  }

  // --- Draw Texts ---
  for (const text of config.texts) {
    ctx.save()
    const fontSize = text.fontSize * (scale / 100) * 3
    ctx.font = `${text.fontStyle} ${text.fontWeight} ${fontSize}px "${text.fontFamily}", serif`
    ctx.fillStyle = text.color
    ctx.globalAlpha = text.opacity
    ctx.textAlign = text.align
    ctx.textBaseline = 'middle'

    // Helper: Draw Text with Effects
    const drawEffectText = (str: string, x: number, y: number) => {
      const eff = text.effect || 'none'

      if (eff === 'shadow') {
        ctx.shadowColor = 'rgba(0,0,0,0.6)'
        ctx.shadowBlur = fontSize * 0.1
        ctx.shadowOffsetX = fontSize * 0.05
        ctx.shadowOffsetY = fontSize * 0.05
        ctx.fillText(str, x, y)
        ctx.shadowColor = 'transparent'
        ctx.shadowBlur = 0
        ctx.shadowOffsetX = 0
        ctx.shadowOffsetY = 0
      } else if (eff === 'outline') {
        ctx.lineWidth = fontSize * 0.05
        ctx.strokeStyle = text.color
        ctx.strokeText(str, x, y)
        ctx.fillText(str, x, y)
      } else if (eff === 'sunk') {
        // V-Sunk Simulation: Inner Shadow (TopLeft Dark) + BottomRight Light
        ctx.fillStyle = 'rgba(0,0,0,0.7)'
        ctx.fillText(str, x - fontSize*0.02, y - fontSize*0.02)
        ctx.fillStyle = 'rgba(255,255,255,0.4)'
        ctx.fillText(str, x + fontSize*0.02, y + fontSize*0.02)
        ctx.fillStyle = text.color
        ctx.fillText(str, x, y)
      } else if (eff === 'raised') {
        // Raised: Shadow BottomRight, Highlight TopLeft
        ctx.fillStyle = 'rgba(0,0,0,0.7)'
        ctx.fillText(str, x + fontSize*0.03, y + fontSize*0.03)
        ctx.fillStyle = 'rgba(255,255,255,0.5)'
        ctx.fillText(str, x - fontSize*0.02, y - fontSize*0.02)
        ctx.fillStyle = text.color
        ctx.fillText(str, x, y)
      } else {
        ctx.fillText(str, x, y)
      }
      ctx.fillStyle = text.color // Restore
    }

    const content = text.content || ''
    // Fix: Use lineHeight as multiplier relative to fontSize
    // If value is > 5 (e.g. legacy default 40), reset to 1.2 to avoid huge selection box
    const lhMultiplier = (text.lineHeight && text.lineHeight < 10) ? text.lineHeight : 1.2
    const lineHeight = fontSize * lhMultiplier
    const spacing = (text.letterSpacing || 0) * (scale / 100) * 3

    const textY = tabletY + tabletPixelH * 0.4 + text.y * scale
    const textX = tabletX + tabletPixelW / 2 + text.x * scale

    let boundsX = 0, boundsY = 0, boundsW = 0, boundsH = 0

    // 1. Vertical Text Mode
    if (text.isVertical) {
      // Treat entire content as one vertical column (ignore newlines for now or treat as columns?)
      // Standard: Vertical lines flow Right to Left.
      const lines = content.split('\n')
      // Calculate total width (sum of line widths + spacing)
      let maxCharW = 0
      lines.forEach(line => {
        for (const char of line) {
           const m = ctx.measureText(char)
           if (m.width > maxCharW) maxCharW = m.width
        }
      })

      const colSpacing = lineHeight
      const totalW = lines.length * colSpacing
      // Height is max line height
      let maxH = 0
      lines.forEach(line => {
        const h = line.length * (fontSize + spacing) // approx char height = fontSize
        if (h > maxH) maxH = h
      })

      boundsW = totalW
      boundsH = maxH
      boundsX = textX - totalW / 2
      boundsY = textY - maxH / 2

      // Apply Rotation
      const cx = textX
      const cy = textY
      ctx.translate(cx, cy)
      ctx.rotate(text.rotation * Math.PI / 180)
      ctx.translate(-cx, -cy)

      // Draw
      // Center the whole block at textX, textY
      const startX = textX + totalW / 2 - colSpacing / 2
      const startY = textY - maxH / 2 + fontSize / 2

      lines.forEach((line, colIdx) => {
        const lineX = startX - colIdx * colSpacing
        // Center this line vertically? Or top align?
        // Let's Top Align for vertical text usually
        let currentY = startY
        if (text.align === 'center') currentY = textY - (line.length * (fontSize + spacing)) / 2 + fontSize/2
        if (text.align === 'right') currentY = textY + maxH/2 - (line.length * (fontSize + spacing)) + fontSize/2 // Bottom align?

        for (const char of line) {
          const m = ctx.measureText(char)
          // Center char horizontally in column
          // const charX = lineX - m.width / 2 // if textAlign center
          // Actually ctx.textAlign applies to fillText x position
          // We force center for vertical chars
          ctx.textAlign = 'center'
          drawEffectText(char, lineX, currentY)
          currentY += fontSize + spacing
        }
      })

    }
    // 2. Curved Text Mode (Horizontal only)
    else if (text.curveStrength && text.curveStrength !== 0) {
       // Simplified Curve: Draw on Arc
       const lines = content.split('\n')

       const strength = text.curveStrength
       const radius = (1000 / Math.abs(strength)) * fontSize
       const isDown = strength > 0

       // Center of the circle
       const circleX = textX
       const circleY = isDown ? textY - radius + fontSize : textY + radius

       // Mid Angle (The angle corresponding to textX)
       const midAngle = isDown ? Math.PI / 2 : -Math.PI / 2

       lines.forEach((line, i) => {
         const lineRadius = isDown ? radius + i * lineHeight : radius - i * lineHeight
         // Arc length = width / radius
         const totalArc = (ctx.measureText(line).width + line.length * spacing) / lineRadius

         let startAngle = 0
         let stepDirection = 1

         if (!isDown) {
            // Arch (Top): Left (-100) -> Right (-80). Increasing.
            stepDirection = 1
            if (text.align === 'center') startAngle = midAngle - totalArc / 2
            else if (text.align === 'left') startAngle = midAngle
            else if (text.align === 'right') startAngle = midAngle - totalArc
         } else {
            // Smile (Bottom): Left (100) -> Right (80). Decreasing.
            stepDirection = -1
            if (text.align === 'center') startAngle = midAngle + totalArc / 2
            else if (text.align === 'left') startAngle = midAngle
            else if (text.align === 'right') startAngle = midAngle + totalArc
         }

         let currentAngle = startAngle
         for (const char of line) {
            const charW = ctx.measureText(char).width
            // Angular width of this char
            const charAngle = (charW + spacing) / lineRadius

            // Center of char is at currentAngle + (stepDirection * charAngle / 2)
            const renderAngle = currentAngle + (stepDirection * charAngle / 2)

            const x = circleX + lineRadius * Math.cos(renderAngle)
            const y = circleY + lineRadius * Math.sin(renderAngle)

            ctx.save()
            ctx.translate(x, y)

            // Rotate text to be perpendicular to radius
            const rotation = !isDown ? renderAngle + Math.PI/2 : renderAngle - Math.PI/2
            ctx.rotate(rotation)

            ctx.textAlign = 'center'
            drawEffectText(char, 0, 0)
            ctx.restore()

            currentAngle += stepDirection * charAngle
         }
       })

       // Approx bounds for hit testing (Box around the arc)
       // This is rough but sufficient for selection
       const m = ctx.measureText(lines[0])
       boundsW = m.width + lines[0].length * spacing
       boundsH = fontSize * lines.length * 1.5 + Math.abs(strength) // Expand box with strength
       boundsX = textX - boundsW/2
       boundsY = textY - boundsH/2
    }
    // 3. Standard Horizontal Text
    else {
      const lines = content.split('\n')
      const textBlockH = lines.length * lineHeight

      let maxW = 0
      lines.forEach(line => {
        const w = ctx.measureText(line).width + (line.length - 1) * spacing
        if (w > maxW) maxW = w
      })

      boundsX = text.align === 'left' ? textX : (text.align === 'right' ? textX - maxW : textX - maxW / 2)
      boundsY = textY - textBlockH / 2
      boundsW = maxW
      boundsH = textBlockH

      const cx = boundsX + boundsW / 2
      const cy = boundsY + boundsH / 2

      ctx.translate(cx, cy)
      ctx.rotate(text.rotation * Math.PI / 180)
      ctx.translate(-cx, -cy)

      lines.forEach((line, i) => {
        const lineY = textY + i * lineHeight - textBlockH / 2 + lineHeight/2

        // Handle Letter Spacing manually if > 0
        if (spacing > 0) {
           const lineW = ctx.measureText(line).width + (line.length - 1) * spacing
           let cursorX = textX
           if (text.align === 'center') cursorX = textX - lineW / 2
           if (text.align === 'right') cursorX = textX - lineW

           ctx.textAlign = 'left' // Force left for manual spacing
           for (const char of line) {
             drawEffectText(char, cursorX, lineY)
             cursorX += ctx.measureText(char).width + spacing
           }
        } else {
           drawEffectText(line, textX, lineY)
        }

        // Underline
        if (text.underline) {
           const lineBaseW = ctx.measureText(line).width + (spacing > 0 ? (line.length-1)*spacing : 0)
           let lineX = textX
           if (text.align === 'center') lineX -= lineBaseW / 2
           if (text.align === 'right') lineX -= lineBaseW

           ctx.beginPath()
           ctx.moveTo(lineX, lineY + fontSize * 0.6)
           ctx.lineTo(lineX + lineBaseW, lineY + fontSize * 0.6)
           ctx.strokeStyle = text.color
           ctx.lineWidth = fontSize * 0.05
           ctx.stroke()
        }
      })
    }

    // Save hit region
    const rot = text.rotation * Math.PI / 180
    const cx = boundsX + boundsW / 2
    const cy = boundsY + boundsH / 2
    const hw = boundsW / 2 + 10 // padding
    const hh = boundsH / 2 + 10

    // Rotation handle for text
    const handleDist = hh + 20
    // Transform handle point
    const rhx = 0 * Math.cos(rot) - (-handleDist) * Math.sin(rot) + cx
    const rhy = 0 * Math.sin(rot) + (-handleDist) * Math.cos(rot) + cy

    // Calculate corners for text
    const corners = [
      { x: -hw, y: -hh, name: 'tl' },
      { x: hw, y: -hh, name: 'tr' },
      { x: hw, y: hh, name: 'br' },
      { x: -hw, y: hh, name: 'bl' }
    ].map(c => {
      const rx = c.x * Math.cos(rot) - c.y * Math.sin(rot)
      const ry = c.x * Math.sin(rot) + c.y * Math.cos(rot)
      return { x: rx + cx, y: ry + cy, name: c.name }
    })

    // Delete Handle (Top Right)
    const tr = corners[1]
    const dx = tr.x - cx
    const dy = tr.y - cy
    const len = Math.sqrt(dx*dx + dy*dy)
    const dhx = tr.x + (dx/len) * 25
    const dhy = tr.y + (dy/len) * 25

    hitRegions.push({
      type: 'text',
      id: text.id,
      cx: cx,
      cy: cy,
      width: boundsW + 20,
      height: boundsH + 20,
      rotation: rot,
      rotateHandle: { x: rhx, y: rhy },
      corners: corners,
      deleteHandle: { x: dhx, y: dhy }
    })

    ctx.restore()
  }

  // --- Draw Selection UI for Text ---
  if (store.selectedTextId) {
    const region = hitRegions.find(r => r.type === 'text' && r.id === store.selectedTextId)
    if (region && region.corners && region.rotateHandle && region.deleteHandle) {
      ctx.save()

      // Draw bounding box (Dashed)
      ctx.beginPath()
      const c = region.corners
      if (c.length === 4) {
        ctx.moveTo(c[0].x, c[0].y)
        ctx.lineTo(c[1].x, c[1].y)
        ctx.lineTo(c[2].x, c[2].y)
        ctx.lineTo(c[3].x, c[3].y)
        ctx.closePath()
        ctx.strokeStyle = 'rgba(0, 120, 215, 0.8)'
        ctx.lineWidth = 1
        ctx.setLineDash([5, 5])
        ctx.stroke()
        ctx.setLineDash([])

        // Draw Rotation Line
        // Find top midpoint
        const topMidX = (c[0].x + c[1].x) / 2
        const topMidY = (c[0].y + c[1].y) / 2
        ctx.beginPath()
        ctx.moveTo(topMidX, topMidY)
        ctx.lineTo(region.rotateHandle.x, region.rotateHandle.y)
        ctx.strokeStyle = 'rgba(0, 120, 215, 0.8)'
        ctx.stroke()

        // Draw Rotation Handle
        ctx.beginPath()
        ctx.arc(region.rotateHandle.x, region.rotateHandle.y, 6, 0, Math.PI * 2)
        ctx.fillStyle = '#fff'
        ctx.fill()
        ctx.stroke()

        // Draw Delete Handle
        ctx.beginPath()
        ctx.arc(region.deleteHandle.x, region.deleteHandle.y, 8, 0, Math.PI * 2)
        ctx.fillStyle = '#ff4444'
        ctx.fill()
        // X icon
        ctx.strokeStyle = '#fff'
        ctx.lineWidth = 2
        const dsize = 3
        ctx.beginPath()
        ctx.moveTo(region.deleteHandle.x - dsize, region.deleteHandle.y - dsize)
        ctx.lineTo(region.deleteHandle.x + dsize, region.deleteHandle.y + dsize)
        ctx.moveTo(region.deleteHandle.x + dsize, region.deleteHandle.y - dsize)
        ctx.lineTo(region.deleteHandle.x - dsize, region.deleteHandle.y + dsize)
        ctx.stroke()

        // Draw Resize Handles
        const VISUAL_HANDLE_SIZE = 10
        ctx.fillStyle = '#fff'
        ctx.strokeStyle = 'rgba(0, 120, 215, 1)'
        ctx.lineWidth = 1.5
        c.forEach(corner => {
          ctx.beginPath()
          ctx.arc(corner.x, corner.y, VISUAL_HANDLE_SIZE / 2, 0, Math.PI * 2)
          ctx.fill()
          ctx.stroke()
        })
      }
      ctx.restore()
    }
  }
}

function roundRect(ctx: CanvasRenderingContext2D, x: number, y: number, w: number, h: number, r: number) {
  ctx.beginPath();
  ctx.moveTo(x + r, y);
  ctx.arcTo(x + w, y, x + w, y + h, r);
  ctx.arcTo(x + w, y + h, x, y + h, r);
  ctx.arcTo(x, y + h, x, y, r);
  ctx.arcTo(x, y, x + w, y, r);
  ctx.closePath();
}

function drawVase(ctx: CanvasRenderingContext2D, x: number, y: number, w: number, h: number, textureImg?: HTMLImageElement | null, color?: string) {
  ctx.save()

  ctx.beginPath()
  ctx.moveTo(x, y)
  ctx.lineTo(x + w, y)
  ctx.bezierCurveTo(x + w * 0.8, y + h * 0.2, x + w * 0.9, y + h * 0.4, x + w * 0.6, y + h * 0.9)
  ctx.lineTo(x + w * 0.4, y + h * 0.9)
  ctx.bezierCurveTo(x + w * 0.1, y + h * 0.4, x + w * 0.2, y + h * 0.2, x, y)
  ctx.closePath()

  if (textureImg) {
    ctx.clip()
    ctx.drawImage(textureImg, x, y, w, h)

    // Add shading
    const grad = ctx.createLinearGradient(x, y, x + w, y)
    grad.addColorStop(0, 'rgba(0,0,0,0.6)')
    grad.addColorStop(0.2, 'rgba(0,0,0,0.1)')
    grad.addColorStop(0.4, 'rgba(255,255,255,0.15)')
    grad.addColorStop(0.6, 'rgba(0,0,0,0.1)')
    grad.addColorStop(1, 'rgba(0,0,0,0.6)')
    ctx.fillStyle = grad
    ctx.fill()
  } else if (color) {
    // Fill with color
    ctx.fillStyle = color
    ctx.fill()

    // Add shading
    const grad = ctx.createLinearGradient(x, y, x + w, y)
    grad.addColorStop(0, 'rgba(0,0,0,0.4)')
    grad.addColorStop(0.2, 'rgba(0,0,0,0)')
    grad.addColorStop(0.4, 'rgba(255,255,255,0.2)')
    grad.addColorStop(0.6, 'rgba(0,0,0,0)')
    grad.addColorStop(1, 'rgba(0,0,0,0.4)')
    ctx.fillStyle = grad
    ctx.fill()
  } else {
    // Default Black Gradient
    const grad = ctx.createLinearGradient(x, y, x + w, y)
    grad.addColorStop(0, '#000')
    grad.addColorStop(0.3, '#333')
    grad.addColorStop(0.6, '#111')
    grad.addColorStop(1, '#000')
    ctx.fillStyle = grad
    ctx.fill()
  }

  // Base/Pedestal
  ctx.fillStyle = '#111'
  ctx.fillRect(x + w * 0.3, y + h * 0.9, w * 0.4, h * 0.1)
  ctx.restore()
}

function drawNoise(ctx: CanvasRenderingContext2D, x: number, y: number, w: number, h: number, alpha: number) {
  // Simple noise optimization
}

defineExpose({
  getDataURL: (type = 'image/jpeg', quality = 0.8) => {
    if (!canvas.value) return ''
    // If canvas is huge (e.g. high DPI), downscale it for thumbnail
    // Create a temp canvas
    const w = canvas.value.width
    const h = canvas.value.height
    // Limit thumbnail dimension to max 800px to avoid huge base64
    const MAX_SIZE = 800
    if (w > MAX_SIZE || h > MAX_SIZE) {
      const ratio = Math.min(MAX_SIZE / w, MAX_SIZE / h)
      const tw = w * ratio
      const th = h * ratio
      const temp = document.createElement('canvas')
      temp.width = tw
      temp.height = th
      const tctx = temp.getContext('2d')
      if (tctx) {
        tctx.drawImage(canvas.value, 0, 0, tw, th)
        return temp.toDataURL(type, quality)
      }
    }
    return canvas.value.toDataURL(type, quality)
  }
})
</script>

<style scoped>
.preview-2d-container {
  width: 100%;
  height: 100%;
  position: relative;
  background-color: #f0f2f5; /* Light bg to contrast */
  overflow: hidden;
}

canvas {
  width: 100%;
  height: 100%;
  display: block;
}

.loading-overlay {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  display: flex;
  justify-content: center;
  align-items: center;
  background: rgba(255,255,255,0.5);
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #ccc;
  border-top-color: #333;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.interaction-hint {
  position: absolute;
  top: 10px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 12px;
  pointer-events: none;
}
</style>
