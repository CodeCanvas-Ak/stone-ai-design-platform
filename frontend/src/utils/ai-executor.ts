import { useTombstoneStore } from '@/stores/tombstone'
import { toast } from 'vue3-toastify'

// Definition of the AI Instruction structure based on user provided JSON
export interface AIInstructionOperation {
  operation: string
  overlayId?: string
  scaleFactor?: number
  [key: string]: any
}

export interface AIInstructionContent {
  instruction?: AIInstructionOperation
  [key: string]: any
}

export interface AIResponse {
  code: number
  message: string
  data?: {
    result?: {
      isError?: boolean
      errorMessage?: string
      content?: AIInstructionContent
      message?: string
      modelResponse?: any
      [key: string]: any
    }
  }
}

/**
 * Executor service for handling AI instructions
 */
export class AIExecutor {
  private store = useTombstoneStore()

  /**
   * Try to match input with hardcoded local commands (English)
   */
  public matchLocalCommand(input: string): AIResponse | null {
    const lower = input.toLowerCase().trim()
    
    // Zoom / Scale
    if (lower.match(/(let|make)\s+(the\s+)?picture\s+bigger/) || lower.match(/enlarge\s+(the\s+)?picture/) || lower.match(/zoom\s+in/)) {
      return this.createLocalResponse({ operation: 'zoomOverlay', scaleFactor: 1.2, message: 'I have enlarged the picture for you.' })
    }
    if (lower.match(/(let|make)\s+(the\s+)?picture\s+smaller/) || lower.match(/shrink\s+(the\s+)?picture/) || lower.match(/zoom\s+out/)) {
      return this.createLocalResponse({ operation: 'zoomOverlay', scaleFactor: 0.8, message: 'I have shrunk the picture for you.' })
    }

    // Move
    if (lower.match(/move\s+(the\s+)?picture\s+left/)) {
      return this.createLocalResponse({ operation: 'moveOverlay', deltaX: -50, message: 'Moved picture to the left.' })
    }
    if (lower.match(/move\s+(the\s+)?picture\s+right/)) {
      return this.createLocalResponse({ operation: 'moveOverlay', deltaX: 50, message: 'Moved picture to the right.' })
    }
    if (lower.match(/move\s+(the\s+)?picture\s+up/)) {
      return this.createLocalResponse({ operation: 'moveOverlay', deltaY: -50, message: 'Moved picture up.' })
    }
    if (lower.match(/move\s+(the\s+)?picture\s+down/)) {
      return this.createLocalResponse({ operation: 'moveOverlay', deltaY: 50, message: 'Moved picture down.' })
    }

    // Rotate
    if (lower.match(/rotate\s+(the\s+)?picture/)) {
       // Check for degrees? Default to 90
       return this.createLocalResponse({ operation: 'rotateOverlay', angle: 90, message: 'Rotated picture 90 degrees.' })
    }

    // Opacity
    if (lower.match(/make\s+(the\s+)?picture\s+transparent/)) {
        return this.createLocalResponse({ operation: 'setOverlayOpacity', opacity: 0.5, message: 'Set picture opacity to 50%.' })
    }
    if (lower.match(/make\s+(the\s+)?picture\s+opaque/)) {
        return this.createLocalResponse({ operation: 'setOverlayOpacity', opacity: 1.0, message: 'Set picture opacity to 100%.' })
    }

    // Delete
    if (lower.match(/delete\s+(the\s+)?picture/) || lower.match(/remove\s+(the\s+)?picture/)) {
        return this.createLocalResponse({ operation: 'deleteOverlay', message: 'Picture deleted.' })
    }

    return null
  }

  private createLocalResponse(instruction: any): AIResponse {
    return {
      code: 0,
      message: 'Success',
      data: {
        result: {
          content: {
            instruction
          },
          message: instruction.message
        }
      }
    }
  }

  /**
   * Execute a raw backend response
   */
  public async executeResponse(response: AIResponse) {
    if (response.code !== 0) {
      throw new Error(`AI Error: ${response.message}`)
    }

    const result: any = response.data?.result
    if (!result || typeof result !== 'object') {
      throw new Error('AI 返回为空或格式不正确')
    }

    // 当模型未返回可执行指令时，直接展示模型回复
    if (!('isError' in result)) {
      const fallback = this.formatModelMessage(result)
      toast.info(fallback || 'AI 未返回可执行指令')
      return fallback
    }

    if (result.isError) {
      throw new Error(`AI Processing Error: ${result.errorMessage || 'Unknown error'}`)
    }

    const instruction = result.content?.instruction
    if (!instruction) {
      console.warn('No instruction found in AI response')
      const fallback = this.formatModelMessage(result)
      if (fallback) {
        toast.info(fallback)
        return fallback
      }
      return
    }

    await this.executeInstruction(instruction)
    return instruction.message
  }

  /**
   * Format model-only responses for display
   */
  private formatModelMessage(result: any): string | undefined {
    if (typeof result === 'string') return result
    if (result?.message) return result.message
    if (result?.modelResponse) return JSON.stringify(result.modelResponse)
    if (result?.content) {
      if (typeof result.content === 'string') return result.content
      try {
        return JSON.stringify(result.content)
      } catch {
        /* ignore */
      }
    }
    try {
      return JSON.stringify(result)
    } catch {
      return undefined
    }
  }

  /**
   * Execute a parsed instruction
   */
  public async executeInstruction(instruction: NonNullable<AIInstructionContent['instruction']>) {
    console.log('[AI Executor] Executing:', instruction)

    // Backend工具返回的instruction里常常再包了一层operation对象，
    // 这里做一次解包，既兼容 { operation: 'zoomOverlay', ... }
    // 也兼容 { operation: { operation: 'zoomOverlay', ... }, message: '...' }
    const op =
      instruction &&
      typeof (instruction as any).operation === 'object' &&
      (instruction as any).operation &&
      'operation' in (instruction as any).operation
        ? (instruction as any).operation
        : instruction

    switch (op.operation) {
      // Overlay Operations
      case 'zoomOverlay':
      case 'zoom_image': // Backend compatibility
        this.handleZoomOverlay(op)
        break
      case 'moveOverlay':
      case 'move_image': // Backend compatibility
        this.handleMoveOverlay(op)
        break
      case 'rotateOverlay':
      case 'rotate_overlay':
        this.handleRotateOverlay(op)
        break
      case 'scaleOverlay':
      case 'scale_overlay':
        this.handleScaleOverlay(op)
        break
      case 'setOverlayColor':
        this.handleSetOverlayColor(op)
        break
      case 'setOverlayOpacity':
        this.handleSetOverlayOpacity(op)
        break
      case 'applyOverlayEffect':
        this.handleApplyOverlayEffect(op)
        break
      case 'deleteOverlay':
      case 'delete_overlay':
        this.handleDeleteOverlay(op)
        break
      case 'eraseOverlay':
      case 'erase_overlay':
        this.handleEraseOverlay(op)
        break

      // Text Operations
      case 'moveText':
      case 'move_text':
        this.handleMoveText(op)
        break
      case 'updateTextFontSize':
      case 'increase_font_size': // Backend compatibility
      case 'decrease_font_size': // Backend compatibility
        this.handleUpdateTextFontSize(op)
        break
      case 'setTextColor':
      case 'set_text_color':
        this.handleSetTextColor(op)
        break
      case 'setTextFont':
      case 'set_text_font':
        this.handleSetTextFont(op)
        break
      case 'setTextAlign':
      case 'set_text_align':
        this.handleSetTextAlign(op)
        break
      case 'setTextStyle':
      case 'set_text_style':
        this.handleSetTextStyle(op)
        break
      case 'setTextSpacing':
      case 'set_text_spacing':
        this.handleSetTextSpacing(op)
        break
      case 'setTextLineSpacing':
      case 'set_text_line_spacing':
        this.handleSetTextLineSpacing(op)
        break
      case 'setTextCurve':
      case 'set_text_curve':
        this.handleSetTextCurve(op)
        break
      case 'applyTextEffect':
      case 'apply_text_effect':
        this.handleApplyTextEffect(op)
        break

      default:
        const opName =
          typeof op.operation === 'string'
            ? op.operation
            : (() => {
                try {
                  return JSON.stringify(op.operation)
                } catch {
                  return String(op.operation)
                }
              })()

        console.warn('Unsupported operation:', op.operation, 'full op:', op)
        toast.warn(`AI尝试执行不支持的操作: ${opName}`)
    }
  }

  // =================================================================================================
  // Overlay Handlers
  // =================================================================================================

  /**
   * Handle zoomOverlay operation
   */
  private handleZoomOverlay(op: AIInstructionOperation) {
    const { overlayId, scaleFactor } = op

    // 1. Determine target overlay
    const targetId = this.resolveOverlayId(overlayId)

    if (!targetId) {
      toast.error('无法执行放大：未找到图片')
      return
    }

    const overlay = this.store.config.overlays.find((o) => o.id === targetId)
    if (!overlay) {
      toast.error(`找不到指定图片 (ID: ${targetId})`)
      return
    }

    this.executeZoom(targetId, overlay, scaleFactor)
  }

  /**
   * Handle moveOverlay operation
   */
  private handleMoveOverlay(op: AIInstructionOperation) {
    const { overlayId, deltaX, deltaY } = op

    const targetId = this.resolveOverlayId(overlayId)

    if (!targetId) {
      toast.error('无法执行移动：未找到图片')
      return
    }

    const overlay = this.store.config.overlays.find((o) => o.id === targetId)
    if (!overlay) {
      toast.error(`找不到指定图片 (ID: ${targetId})`)
      return
    }

    const newX = (overlay.x || 0) + (deltaX || 0)
    const newY = (overlay.y || 0) + (deltaY || 0)

    this.store.updateOverlay(targetId, {
      x: newX,
      y: newY,
    })

    toast.success(`已移动图片`)
  }

  private handleRotateOverlay(op: AIInstructionOperation) {
    const { overlayId, angle } = op
    const targetId = this.resolveOverlayId(overlayId)
    if (!targetId) return

    const overlay = this.store.config.overlays.find((o) => o.id === targetId)
    if (!overlay) return

    // Assume angle is relative (delta) based on typical AI behavior for "rotate"
    // But check if angle is large (like 90), might be absolute?
    // Backend tool says "angle", default 0.
    // Let's implement as additive for now.
    const newRotation = (overlay.rotation || 0) + (angle || 0)
    this.store.updateOverlay(targetId, { rotation: newRotation })
    toast.success(`已旋转图片 ${angle}°`)
  }

  private handleScaleOverlay(op: AIInstructionOperation) {
    const { overlayId, scaleX, scaleY } = op
    const targetId = this.resolveOverlayId(overlayId)
    if (!targetId) return

    const overlay = this.store.config.overlays.find((o) => o.id === targetId)
    if (!overlay) return

    // Multiplicative scaling
    const newScaleX = (overlay.scaleX || 1) * (scaleX !== undefined ? scaleX : 1)
    const newScaleY = (overlay.scaleY || 1) * (scaleY !== undefined ? scaleY : 1)

    this.store.updateOverlay(targetId, { scaleX: newScaleX, scaleY: newScaleY })
    toast.success(`已缩放图片`)
  }

  private handleSetOverlayColor(op: AIInstructionOperation) {
    const { overlayId, color } = op
    const targetId = this.resolveOverlayId(overlayId)
    if (!targetId) return

    this.store.updateOverlay(targetId, { color })
    toast.success(`已设置图片颜色`)
  }

  private handleSetOverlayOpacity(op: AIInstructionOperation) {
    const { overlayId, opacity } = op
    const targetId = this.resolveOverlayId(overlayId)
    if (!targetId) return

    this.store.updateOverlay(targetId, { opacity })
    toast.success(`已设置图片透明度`)
  }

  private handleApplyOverlayEffect(op: AIInstructionOperation) {
    const { overlayId, effectType, effect } = op
    const targetId = this.resolveOverlayId(overlayId)
    if (!targetId) return

    // 优先使用 effectType（后端格式），如果没有则使用 effect（旧格式兼容）
    const effectValue: string | undefined = effectType || effect

    if (!effectValue) {
      toast.error('未提供效果类型')
      return
    }

    // 映射后端效果类型到前端效果值
    const effectMap: Record<string, string> = {
      shadow: 'shadow',
      stroke: 'outline',
      sunk: 'sunk',
      raised: 'raised',
      outline: 'outline',
      none: 'none'
    }

    const mappedEffect = effectMap[effectValue.toLowerCase()] || effectValue

    const validEffects = ['none', 'sunk', 'raised', 'outline', 'shadow']
    if (!validEffects.includes(mappedEffect)) {
      toast.warn(`效果类型 ${mappedEffect} 可能不支持，将尝试应用`)
    }

    this.store.updateOverlay(targetId, { effect: mappedEffect as any })
    
    const effectNames: Record<string, string> = {
      none: '无效果',
      sunk: '凹陷',
      raised: '凸起',
      outline: '描边',
      shadow: '阴影'
    }
    toast.success(`已应用图片效果: ${effectNames[mappedEffect] || mappedEffect}`)
  }

  private handleDeleteOverlay(op: AIInstructionOperation) {
    const { overlayId } = op
    const targetId = this.resolveOverlayId(overlayId)
    if (!targetId) return

    this.store.removeOverlay(targetId)
    toast.success(`已删除图片`)
  }

  private handleEraseOverlay(op: AIInstructionOperation) {
    const { overlayId } = op
    const targetId = this.resolveOverlayId(overlayId)
    if (targetId) {
      this.store.selectOverlay(targetId)
    }
    // Activate eraser tool
    this.store.isEraserActive = true
    this.store.eraserMode = 'erase'
    toast.info('已激活橡皮擦工具，请手动擦除区域')
  }

  // =================================================================================================
  // Text Handlers
  // =================================================================================================

  private handleMoveText(op: AIInstructionOperation) {
    const { textId, posX, posY, deltaX, deltaY } = op
    const targetId = this.resolveTextId(textId)
    
    if (!targetId) {
      toast.error('无法执行移动：未找到文字')
      return
    }

    const text = this.store.config.texts.find(t => t.id === targetId)
    if (!text) {
      toast.error(`找不到指定文字 (ID: ${targetId})`)
      return
    }

    let newX = text.x
    let newY = text.y

    if (posX !== undefined && posX !== null) {
      newX = posX
    } else if (deltaX !== undefined && deltaX !== null) {
      newX += deltaX
    }

    if (posY !== undefined && posY !== null) {
      newY = posY
    } else if (deltaY !== undefined && deltaY !== null) {
      newY += deltaY
    }

    this.store.updateText(targetId, { x: newX, y: newY })
    toast.success('已移动文字')
  }

  /**
   * Handle updateTextFontSize operation
   */
  private handleUpdateTextFontSize(op: AIInstructionOperation) {
    const { textId, increment } = op

    const targetId = this.resolveTextId(textId)

    if (!targetId) {
      toast.error('无法执行字体调整：未找到文字')
      return
    }

    const text = this.store.config.texts.find((t) => t.id === targetId)
    if (!text) {
      toast.error(`找不到指定文字 (ID: ${targetId})`)
      return
    }

    // Default size is 6 if undefined (based on store default logic, though store uses explicit defaults usually)
    const currentSize = text.fontSize || 6
    const newSize = currentSize + (increment || 0)

    this.store.updateText(targetId, {
      fontSize: Math.max(1, newSize), // Prevent too small
    })

    toast.success(`已调整字体大小`)
  }

  private handleSetTextColor(op: AIInstructionOperation) {
    const { textId, color, opacity } = op
    const targetId = this.resolveTextId(textId)
    
    if (!targetId) {
      toast.error('无法执行颜色设置：未找到文字')
      return
    }

    const text = this.store.config.texts.find(t => t.id === targetId)
    if (!text) {
      toast.error(`找不到指定文字 (ID: ${targetId})`)
      return
    }

    if (!color) {
      toast.error('未提供颜色值')
      return
    }

    const update: any = { color }
    if (opacity !== undefined && opacity !== null) {
      update.opacity = Math.max(0, Math.min(1, opacity)) // 限制在0-1之间
    }

    this.store.updateText(targetId, update)
    toast.success(`已设置文字颜色: ${color}${opacity !== undefined ? `，透明度: ${(opacity * 100).toFixed(0)}%` : ''}`)
  }

  private handleSetTextFont(op: AIInstructionOperation) {
    const { textId, fontFamily, fontSize, fontWeight, fontStyle } = op
    const targetId = this.resolveTextId(textId)
    
    if (!targetId) {
      toast.error('无法执行字体设置：未找到文字')
      return
    }

    const text = this.store.config.texts.find(t => t.id === targetId)
    if (!text) {
      toast.error(`找不到指定文字 (ID: ${targetId})`)
      return
    }

    const update: any = {}
    if (fontFamily) update.fontFamily = fontFamily
    if (fontSize !== undefined && fontSize !== null) {
      update.fontSize = Math.max(1, fontSize) // 确保字体大小至少为1
    }
    if (fontWeight) update.fontWeight = fontWeight
    if (fontStyle) update.fontStyle = fontStyle

    if (Object.keys(update).length === 0) {
      toast.warn('未提供任何字体参数')
      return
    }

    this.store.updateText(targetId, update)
    const changes: string[] = []
    if (fontFamily) changes.push(`字体: ${fontFamily}`)
    if (fontSize !== undefined) changes.push(`大小: ${fontSize}`)
    toast.success(`已设置文字字体${changes.length > 0 ? `: ${changes.join('，')}` : ''}`)
  }

  private handleSetTextAlign(op: AIInstructionOperation) {
    const { textId, align } = op
    const targetId = this.resolveTextId(textId)
    
    if (!targetId) {
      toast.error('无法执行对齐设置：未找到文字')
      return
    }

    const text = this.store.config.texts.find(t => t.id === targetId)
    if (!text) {
      toast.error(`找不到指定文字 (ID: ${targetId})`)
      return
    }

    if (!align) {
      toast.error('未提供对齐方式')
      return
    }

    const validAligns = ['left', 'center', 'right', 'justify']
    if (!validAligns.includes(align)) {
      toast.error(`无效的对齐方式: ${align}，支持: ${validAligns.join(', ')}`)
      return
    }

    this.store.updateText(targetId, { align })
    const alignMap: Record<string, string> = {
      left: '左对齐',
      center: '居中',
      right: '右对齐',
      justify: '两端对齐'
    }
    toast.success(`已设置文字对齐方式: ${alignMap[align] || align}`)
  }

  private handleSetTextStyle(op: AIInstructionOperation) {
    const { textId, styles, fontWeight, fontStyle, underline, bold, vertical, italic } = op
    const targetId = this.resolveTextId(textId)
    if (!targetId) {
      toast.error('无法执行样式设置：未找到文字')
      return
    }

    const text = this.store.config.texts.find(t => t.id === targetId)
    if (!text) {
      toast.error(`找不到指定文字 (ID: ${targetId})`)
      return
    }

    const update: any = {}

    // 如果后端返回了 styles 对象（新格式）
    if (styles && typeof styles === 'object') {
      if (styles.bold !== undefined) {
        update.fontWeight = styles.bold ? 'bold' : 'normal'
      }
      if (styles.italic !== undefined) {
        update.fontStyle = styles.italic ? 'italic' : 'normal'
      }
      if (styles.underline !== undefined) {
        update.underline = Boolean(styles.underline)
      }
      if (styles.vertical !== undefined) {
        update.isVertical = Boolean(styles.vertical)
      }
    } else {
      // 兼容旧格式（直接参数）
      if (bold !== undefined) {
        update.fontWeight = bold ? 'bold' : 'normal'
      } else if (fontWeight) {
        update.fontWeight = fontWeight
      }
      
      if (italic !== undefined) {
        update.fontStyle = italic ? 'italic' : 'normal'
      } else if (fontStyle) {
        update.fontStyle = fontStyle
      }
      
      if (underline !== undefined) {
        update.underline = Boolean(underline)
      }
      
      if (vertical !== undefined) {
        update.isVertical = Boolean(vertical)
      }
    }

    this.store.updateText(targetId, update)
    
    const styleNames: string[] = []
    if (update.fontWeight === 'bold') styleNames.push('粗体')
    if (update.fontStyle === 'italic') styleNames.push('斜体')
    if (update.underline) styleNames.push('下划线')
    if (update.isVertical) styleNames.push('竖排')
    
    toast.success(`已设置文字样式${styleNames.length > 0 ? `: ${styleNames.join('、')}` : ''}`)
  }

  private handleSetTextSpacing(op: AIInstructionOperation) {
    // 后端返回的是 spacing，前端字段是 letterSpacing
    const { textId, spacing, letterSpacing } = op
    const targetId = this.resolveTextId(textId)
    
    if (!targetId) {
      toast.error('无法执行字间距设置：未找到文字')
      return
    }

    const text = this.store.config.texts.find(t => t.id === targetId)
    if (!text) {
      toast.error(`找不到指定文字 (ID: ${targetId})`)
      return
    }

    // 优先使用 spacing（后端格式），如果没有则使用 letterSpacing（旧格式兼容）
    const spacingValue = spacing !== undefined ? spacing : letterSpacing

    if (spacingValue === undefined || spacingValue === null) {
      toast.warn('未提供字间距值，使用默认值0')
      this.store.updateText(targetId, { letterSpacing: 0 })
      return
    }

    this.store.updateText(targetId, { letterSpacing: spacingValue })
    toast.success(`已设置字间距: ${spacingValue}`)
  }

  private handleSetTextLineSpacing(op: AIInstructionOperation) {
    // 后端返回的是 lineSpacing，前端字段是 lineHeight
    const { textId, lineSpacing, lineHeight } = op
    const targetId = this.resolveTextId(textId)
    
    if (!targetId) {
      toast.error('无法执行行间距设置：未找到文字')
      return
    }

    const text = this.store.config.texts.find(t => t.id === targetId)
    if (!text) {
      toast.error(`找不到指定文字 (ID: ${targetId})`)
      return
    }

    // 优先使用 lineSpacing（后端格式），如果没有则使用 lineHeight（旧格式兼容）
    const spacingValue = lineSpacing !== undefined ? lineSpacing : lineHeight

    if (spacingValue === undefined || spacingValue === null) {
      toast.warn('未提供行间距值，使用默认值1.2')
      this.store.updateText(targetId, { lineHeight: 1.2 })
      return
    }

    this.store.updateText(targetId, { lineHeight: Math.max(0.5, spacingValue) }) // 确保至少0.5
    toast.success(`已设置行间距: ${spacingValue}`)
  }

  private handleSetTextCurve(op: AIInstructionOperation) {
    // 后端现在可以直接返回 curveStrength，也支持 curveType 和 curveParams
    const { textId, curveType, curveParams, curveStrength } = op
    const targetId = this.resolveTextId(textId)
    
    if (!targetId) {
      toast.error('无法执行曲线设置：未找到文字')
      return
    }

    const text = this.store.config.texts.find(t => t.id === targetId)
    if (!text) {
      toast.error(`找不到指定文字 (ID: ${targetId})`)
      return
    }

    const update: any = {}
    let strength: number | undefined

    // 优先级：1. 直接参数 curveStrength  2. curveParams.strength  3. 根据 curveType 设置默认值
    if (curveStrength !== undefined && curveStrength !== null) {
      strength = Number(curveStrength)
    } else if (curveParams && typeof curveParams === 'object' && 'strength' in curveParams) {
      strength = Number(curveParams.strength)
    } else if (curveType) {
      // 如果只提供了 curveType 但没有 strength，根据类型设置默认强度
      // arc 类型默认使用中等强度
      const defaultStrengths: Record<string, number> = {
        arc: 20,      // 默认向下弯曲
        bezier: 15,
        path: 10
      }
      strength = defaultStrengths[curveType.toLowerCase()] || 20
    }

    if (strength !== undefined) {
      // 限制曲线强度在前端支持的范围内（-100 到 100）
      update.curveStrength = Math.max(-100, Math.min(100, strength))
      this.store.updateText(targetId, update)
      
      const direction = update.curveStrength > 0 ? '向下' : update.curveStrength < 0 ? '向上' : ''
      toast.success(`已设置文字曲线${curveType ? `类型: ${curveType}` : ''}${update.curveStrength !== 0 ? `，强度: ${update.curveStrength}${direction ? ` (${direction})` : ''}` : ' (已取消弯曲)'}`)
    } else {
      toast.warn('未提供曲线强度参数，无法设置弯曲效果')
    }
  }

  private handleApplyTextEffect(op: AIInstructionOperation) {
    // 后端返回的是 effectType 和 effectParams，前端字段是 effect
    const { textId, effectType, effectParams, effect } = op
    const targetId = this.resolveTextId(textId)
    
    if (!targetId) {
      toast.error('无法应用文字效果：未找到文字')
      return
    }

    const text = this.store.config.texts.find(t => t.id === targetId)
    if (!text) {
      toast.error(`找不到指定文字 (ID: ${targetId})`)
      return
    }

    // 优先使用 effectType（后端格式），如果没有则使用 effect（旧格式兼容）
    const effectValue: string | undefined = effectType || effect

    if (!effectValue) {
      toast.error('未提供效果类型')
      return
    }

    // 映射后端效果类型到前端效果值
    const effectMap: Record<string, string> = {
      shadow: 'shadow',
      stroke: 'outline',
      sunk: 'sunk',
      raised: 'raised',
      outline: 'outline',
      none: 'none'
    }

    const mappedEffect = effectMap[effectValue.toLowerCase()] || effectValue

    const validEffects = ['none', 'sunk', 'raised', 'outline', 'shadow']
    if (!validEffects.includes(mappedEffect)) {
      toast.warn(`效果类型 ${mappedEffect} 可能不支持，将尝试应用`)
    }

    this.store.updateText(targetId, { effect: mappedEffect as any })
    const effectNames: Record<string, string> = {
      none: '无效果',
      sunk: '凹陷',
      raised: '凸起',
      outline: '描边',
      shadow: '阴影'
    }
    toast.success(`已应用文字效果: ${effectNames[mappedEffect] || mappedEffect}`)
  }

  /**
   * Helper to resolve overlay ID with fallbacks
   */
  private resolveOverlayId(providedId?: string): string | undefined {
    if (providedId && providedId !== 'overlay1') {
      // If it's a specific ID that exists, use it
      if (this.store.config.overlays.some((o) => o.id === providedId)) {
        return providedId
      }
    }

    // If 'overlay1' (placeholder) or undefined, or ID not found
    if (this.store.selectedOverlayId) {
      return this.store.selectedOverlayId
    }

    if (this.store.config.overlays.length > 0) {
      // Default to the last added overlay
      return this.store.config.overlays[this.store.config.overlays.length - 1].id
    }

    return undefined
  }

  /**
   * Helper to resolve text ID with fallbacks
   */
  private resolveTextId(providedId?: string): string | undefined {
    if (providedId && providedId !== 'text1') {
      if (this.store.config.texts.some((t) => t.id === providedId)) {
        return providedId
      }
    }

    if (this.store.selectedTextId) {
      return this.store.selectedTextId
    }

    if (this.store.config.texts.length > 0) {
      return this.store.config.texts[this.store.config.texts.length - 1].id
    }

    return undefined
  }

  private executeZoom(id: string, current: any, factor?: number) {
    if (!factor) return

    // Logic: Multiply current scale by factor
    // If factor is 1.1, we increase size by 10%
    const newScaleX = current.scaleX * factor
    const newScaleY = current.scaleY * factor

    this.store.updateOverlay(id, {
      scaleX: newScaleX,
      scaleY: newScaleY,
    })

    toast.success(`已将图片放大 ${(factor * 100 - 100).toFixed(0)}%`)
  }
}

// Singleton instance
export const aiExecutor = new AIExecutor()
