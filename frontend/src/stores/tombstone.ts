import { defineStore } from 'pinia'

export interface OverlayConfig {
  id: string
  textureUrl: string
  x: number
  y: number
  scaleX: number
  scaleY: number
  rotation: number
  opacity: number
  // New Features
  color?: string // For tinting (white, black, gold, etc.)
  effect?: 'none' | 'sunk' | 'raised' | 'outline' | 'shadow'
  erasures?: { x: number, y: number, r: number }[] // Erased points in local space
}

export interface CeramicPhotoConfig {
  id: string
  url: string
  x: number
  y: number
  width: number
  height: number
  rotation: number
  opacity: number
  blendMode?: 'normal' | 'multiply' | 'screen' | 'overlay'
  shape: 'oval' | 'rect'
  borderColor?: string
  borderWidth?: number
}

export interface TextConfig {
  id: string
  content: string
  fontFamily: string
  fontSize: number
  color: string
  opacity: number
  align: 'left' | 'center' | 'right'
  lineHeight: number
  fontWeight: 'normal' | 'bold'
  fontStyle: 'normal' | 'italic'
  underline: boolean
  x: number
  y: number
  rotation: number
  // New features
  isVertical?: boolean
  letterSpacing?: number
  curveStrength?: number
  effect?: 'none' | 'sunk' | 'raised' | 'outline' | 'shadow'
}

export type TombstoneConfig = {
  name?: string // Design name
  height: number
  width: number
  thickness: number
  color: string | number
  // Deprecated single text fields (migrated to texts[0])
  epitaph?: string
  fontFamily?: string
  fontSize?: number
  textColor?: string
  textOpacity?: number
  textAlign?: 'left' | 'center' | 'right'
  lineHeight?: number
  fontWeight?: 'normal' | 'bold'
  fontStyle?: 'normal' | 'italic'
  underline?: boolean
  textOffsetX?: number
  textOffsetY?: number

  texture: 'none' | 'granite' | 'marble' | 'onyx'
  textureUrl?: string
  textureScaleX?: number
  textureScaleY?: number
  textureRotation?: number
  // New model support for 2D preview
  baseModelUrl?: string
  baseImageUrl?: string // Rendered image of the base
  tabletModelUrl?: string
  tabletImageUrl?: string // Rendered image of the tablet
  vaseModelUrl?: string
  vaseImageUrl?: string // Rendered image of the vase (used for both sides)
  vaseLeftVisible?: boolean
  vaseRightVisible?: boolean
  vaseMatchesTexture?: boolean // Whether vase uses the main material texture
  // Deprecated single overlay fields
  overlayTextureUrl?: string
  overlayScaleX?: number
  overlayScaleY?: number
  overlayRotation?: number
  overlayOpacity?: number
  overlayOffsetX?: number
  overlayOffsetY?: number
  // New multiple overlays support
  overlays: OverlayConfig[]
  // Ceramic photos
  ceramicPhotos: CeramicPhotoConfig[]
  // New multiple texts support
  texts: TextConfig[]
}

const defaultConfig: TombstoneConfig = {
  height: 1.2,
  width: 0.6,
  thickness: 0.12,
  color: '#A0956B',
  texture: 'none',
  textureUrl: undefined,
  textureScaleX: 1,
  textureScaleY: 1,
  textureRotation: 0,
  vaseLeftVisible: true,
  vaseRightVisible: true,
  vaseMatchesTexture: false,
  overlays: [],
  ceramicPhotos: [],
  texts: []
}

export const useTombstoneStore = defineStore('tombstone', {
  state: () => ({
    config: (() => {
      try {
        const raw = localStorage.getItem('tombstoneConfig')
        if (raw) {
          const parsed = JSON.parse(raw)
          // Ensure deep copy of arrays from defaultConfig if not present in parsed
          const config: TombstoneConfig = {
            ...defaultConfig,
            ...parsed,
            overlays: parsed.overlays ? [...parsed.overlays] : [],
            ceramicPhotos: parsed.ceramicPhotos ? [...parsed.ceramicPhotos] : [],
            texts: parsed.texts ? [...parsed.texts] : []
          }

          // Migration: if texts is empty/missing but legacy epitaph exists, create text
          if ((!config.texts || config.texts.length === 0) && parsed.epitaph) {
             config.texts = [{
                id: 'text-legacy',
                content: parsed.epitaph || '逝者安息',
                fontFamily: parsed.fontFamily || 'serif',
                fontSize: parsed.fontSize || 6,
                color: parsed.textColor || '#2c2c2c',
                opacity: parsed.textOpacity ?? 1,
                align: parsed.textAlign || 'center',
                lineHeight: parsed.lineHeight || 1.2,
                fontWeight: parsed.fontWeight || 'bold',
                fontStyle: parsed.fontStyle || 'normal',
                underline: parsed.underline || false,
                x: parsed.textOffsetX || 0,
                y: parsed.textOffsetY || 0,
                rotation: 0
             }]
          }

          // Drop旧版占位碑文，保持默认空画布
          if (
            config.texts &&
            config.texts.length === 1 &&
            config.overlays.length === 0 &&
            !config.baseModelUrl &&
            !config.tabletModelUrl &&
            !config.vaseModelUrl &&
            !config.textureUrl
          ) {
            const only = config.texts[0]
            if (only.id === 'text-main' && (only.content || '').trim() === '逝者安息') {
              config.texts = []
            }
          }
          return config
        }
      } catch {}
      // Deep copy for default initialization
      return {
        ...defaultConfig,
        overlays: [],
        ceramicPhotos: [],
        texts: []
      } as TombstoneConfig
    })(),
    selectedOverlayId: null as string | null,
    selectedTextId: null as string | null,
    selectedCeramicId: null as string | null,
    isEraserActive: false,
    eraserMode: 'erase' as 'erase' | 'restore'
  }),
  actions: {
    update(partial: Partial<TombstoneConfig>) {
      this.config = { ...this.config, ...partial }
      this.save()
    },
    addOverlay(overlay: OverlayConfig) {
      this.config.overlays.push(overlay)
      this.selectedOverlayId = overlay.id
      this.selectedTextId = null
      this.selectedCeramicId = null
      this.save()
    },
    updateOverlay(id: string, partial: Partial<OverlayConfig>) {
      const index = this.config.overlays.findIndex(o => o.id === id)
      if (index !== -1) {
        this.config.overlays[index] = { ...this.config.overlays[index], ...partial }
        this.save()
      }
    },
    removeOverlay(id: string) {
      const index = this.config.overlays.findIndex(o => o.id === id)
      if (index !== -1) {
        this.config.overlays.splice(index, 1)
        if (this.selectedOverlayId === id) {
          this.selectedOverlayId = null
        }
        this.save()
      }
    },
    selectOverlay(id: string | null) {
      this.selectedOverlayId = id
      this.isEraserActive = false
      if (id) {
        this.selectedTextId = null
        this.selectedCeramicId = null
      }
    },
    toggleEraser() {
       this.isEraserActive = !this.isEraserActive
       if (this.isEraserActive) this.eraserMode = 'erase'
    },
    setEraserMode(mode: 'erase' | 'restore') {
      this.eraserMode = mode
    },
    addErasure(overlayId: string, point: { x: number, y: number, r: number }) {
      const overlay = this.config.overlays.find(o => o.id === overlayId)
      if (overlay) {
        if (!overlay.erasures) overlay.erasures = []
        overlay.erasures.push(point)
        // Don't save on every point for performance? Or debounce?
        // For now, let's save to be safe, but high frequency calls might lag.
        // Handled by debouncedSaveToHistory in DesignPage, but local storage save is sync.
        // It's fine for now.
        this.save()
      }
    },
    clearErasures(overlayId: string) {
      const overlay = this.config.overlays.find(o => o.id === overlayId)
      if (overlay) {
        overlay.erasures = []
        this.save()
      }
    },
    removeErasuresInRadius(overlayId: string, x: number, y: number, r: number) {
      const overlay = this.config.overlays.find(o => o.id === overlayId)
      if (overlay && overlay.erasures) {
        // Remove points that are within radius r of (x, y)
        // Note: 'r' passed here is the brush radius. Erasure points also have their own radius 'p.r'.
        // Simple distance check: dist < r + p.r (approx) or just dist < r
        // Since we want to "paint back", removing any erasure circle that overlaps with brush is good.
        overlay.erasures = overlay.erasures.filter(p => {
           const dx = p.x - x
           const dy = p.y - y
           const dist = Math.sqrt(dx*dx + dy*dy)
           return dist > (r + p.r) * 0.5 // overlap check
        })
        this.save()
      }
    },
    // Ceramic Photo actions
    addCeramicPhoto(photo: CeramicPhotoConfig) {
      this.config.ceramicPhotos.push(photo)
      this.selectedCeramicId = photo.id
      this.selectedOverlayId = null
      this.selectedTextId = null
      this.save()
    },
    updateCeramicPhoto(id: string, partial: Partial<CeramicPhotoConfig>) {
      const index = this.config.ceramicPhotos.findIndex(c => c.id === id)
      if (index !== -1) {
        this.config.ceramicPhotos[index] = { ...this.config.ceramicPhotos[index], ...partial }
        this.save()
      }
    },
    removeCeramicPhoto(id: string) {
      const index = this.config.ceramicPhotos.findIndex(c => c.id === id)
      if (index !== -1) {
        this.config.ceramicPhotos.splice(index, 1)
        if (this.selectedCeramicId === id) {
          this.selectedCeramicId = null
        }
        this.save()
      }
    },
    selectCeramicPhoto(id: string | null) {
      this.selectedCeramicId = id
      if (id) {
        this.selectedOverlayId = null
        this.selectedTextId = null
      }
    },
    // Text actions
    addText(text: TextConfig) {
      this.config.texts.push(text)
      this.selectedTextId = text.id
      this.selectedOverlayId = null
      this.selectedCeramicId = null
      this.save()
    },
    updateText(id: string, partial: Partial<TextConfig>) {
      const index = this.config.texts.findIndex(t => t.id === id)
      if (index !== -1) {
        this.config.texts[index] = { ...this.config.texts[index], ...partial }
        this.save()
      }
    },
    removeText(id: string) {
       const index = this.config.texts.findIndex(t => t.id === id)
       if (index !== -1) {
         this.config.texts.splice(index, 1)
         if (this.selectedTextId === id) {
           this.selectedTextId = null
         }
         this.save()
       }
    },
    selectText(id: string | null) {
      this.selectedTextId = id
      if (id) {
        this.selectedOverlayId = null
        this.selectedCeramicId = null
      }
    },
    reset() {
      this.config = {
        ...defaultConfig,
        overlays: [],
        ceramicPhotos: [],
        texts: []
      }
      this.selectedOverlayId = null
      this.selectedTextId = null
      this.selectedCeramicId = null
      this.save()
    },
    save() {
      try {
        localStorage.setItem('tombstoneConfig', JSON.stringify(this.config))
      } catch {}
    }
  }
})
