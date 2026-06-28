/**
 * 操作历史管理器
 * @description 管理3D设计操作的撤销和重做功能
 * @features
 * - 操作历史记录
 * - 撤销/重做功能
 * - 状态快照管理
 * - 内存优化
 * - 操作分组
 */

import * as THREE from 'three'
import type { HistoryState, HistoryOperation } from '@/types/history'

export class HistoryManager {
  private history: HistoryState[] = []
  private currentIndex: number = -1
  private maxHistorySize: number = 100 // 增加到100步操作历史
  private isExecuting: boolean = false
  private stateThumbnails: Map<string, string> = new Map()

  // 事件监听
  private eventListeners: Map<string, Array<(data?: unknown) => void>> = new Map()

  constructor(maxHistorySize: number = 100) {
    this.maxHistorySize = maxHistorySize
  }

  /**
   * 添加历史记录
   * @description 记录新的操作状态
   */
  public addState(state: Omit<HistoryState, 'id' | 'timestamp'>): HistoryState {
    if (this.isExecuting) return null as any

    const newState: HistoryState = {
      ...state,
      id: this.generateId(),
      timestamp: Date.now()
    }

    // 删除当前索引之后的历史记录
    this.history = this.history.slice(0, this.currentIndex + 1)

    // 添加新状态
    this.history.push(newState)
    this.currentIndex = this.history.length - 1

    // 限制历史记录数量
    if (this.history.length > this.maxHistorySize) {
      const removedStates = this.history.splice(0, this.history.length - this.maxHistorySize)
      this.currentIndex = this.maxHistorySize - 1
      
      // 清理删除状态的缩略图
      removedStates.forEach(state => {
        if (state.thumbnail) {
          this.stateThumbnails.delete(state.id)
        }
      })
    }

    this.emit('stateAdded', newState)
    this.emit('historyChanged', this.getHistoryInfo())

    return newState
  }

  /**
   * 撤销操作
   * @description 回退到上一个状态
   */
  public undo(): HistoryState | null {
    if (this.isExecuting || !this.canUndo()) return null

    this.isExecuting = true
    
    try {
      this.currentIndex--
      const state = this.history[this.currentIndex]
      
      if (state) {
        this.emit('stateRestored', state)
        this.emit('historyChanged', this.getHistoryInfo())
      }

      return state
    } finally {
      this.isExecuting = false
    }
  }

  /**
   * 重做操作
   * @description 前进到下一个状态
   */
  public redo(): HistoryState | null {
    if (this.isExecuting || !this.canRedo()) return null

    this.isExecuting = true
    
    try {
      this.currentIndex++
      const state = this.history[this.currentIndex]
      
      if (state) {
        this.emit('stateRestored', state)
        this.emit('historyChanged', this.getHistoryInfo())
      }

      return state
    } finally {
      this.isExecuting = false
    }
  }

  /**
   * 跳转到指定状态
   * @description 直接跳转到历史记录中的某个状态
   */
  public jumpToState(stateId: string): HistoryState | null {
    const index = this.history.findIndex(state => state.id === stateId)
    if (index === -1 || index === this.currentIndex) return null

    this.currentIndex = index
    const state = this.history[this.currentIndex]
    
    if (state) {
      this.emit('stateRestored', state)
      this.emit('historyChanged', this.getHistoryInfo())
    }

    return state
  }

  /**
   * 清空历史记录
   * @description 清除所有历史状态
   */
  public clear(): void {
    this.history = []
    this.currentIndex = -1
    this.stateThumbnails.clear()
    
    this.emit('historyCleared')
    this.emit('historyChanged', this.getHistoryInfo())
  }

  /**
   * 获取当前状态
   */
  public getCurrentState(): HistoryState | null {
    return this.history[this.currentIndex] || null
  }

  /**
   * 获取历史记录列表
   */
  public getHistory(): HistoryState[] {
    return [...this.history]
  }

  /**
   * 获取历史信息
   */
  public getHistoryInfo(): {
    canUndo: boolean
    canRedo: boolean
    currentIndex: number
    totalStates: number
    currentState: HistoryState | null
  } {
    return {
      canUndo: this.canUndo(),
      canRedo: this.canRedo(),
      currentIndex: this.currentIndex,
      totalStates: this.history.length,
      currentState: this.getCurrentState()
    }
  }

  /**
   * 检查是否可以撤销
   */
  public canUndo(): boolean {
    return this.currentIndex > 0
  }

  /**
   * 检查是否可以重做
   */
  public canRedo(): boolean {
    return this.currentIndex < this.history.length - 1
  }

  /**
   * 保存状态缩略图
   * @description 为状态保存预览缩略图
   */
  public saveStateThumbnail(stateId: string, thumbnail: string): void {
    this.stateThumbnails.set(stateId, thumbnail)
    
    const state = this.history.find(s => s.id === stateId)
    if (state) {
      state.thumbnail = thumbnail
    }
  }

  /**
   * 获取状态缩略图
   */
  public getStateThumbnail(stateId: string): string | undefined {
    return this.stateThumbnails.get(stateId)
  }

  /**
   * 创建场景状态快照
   * @description 创建当前3D场景的完整状态快照
   */
  public createSceneSnapshot(objects: any[]): HistoryState {
    const snapshotData = {
      objects: objects.map(obj => ({
        id: obj.id,
        name: obj.name,
        type: obj.type,
        position: obj.position,
        rotation: obj.rotation,
        scale: obj.scale,
        material: obj.material,
        visible: obj.visible !== false
      })),
      timestamp: Date.now()
    }

    return {
      id: this.generateId(),
      timestamp: Date.now(),
      type: 'scene_snapshot',
      data: snapshotData,
      description: `场景快照 (${objects.length} 个对象)`
    }
  }

  /**
   * 创建对象操作状态
   * @description 记录单个对象的操作状态
   */
  public createObjectOperationState(
    operationType: string,
    objectId: string,
    objectName: string,
    oldState: any,
    newState: any,
    description?: string
  ): HistoryState {
    return {
      id: this.generateId(),
      timestamp: Date.now(),
      type: `object_${operationType}`,
      data: {
        objectId,
        objectName,
        oldState,
        newState,
        operationType
      },
      description: description || `${operationType}操作: ${objectName}`
    }
  }

  /**
   * 批量操作状态
   * @description 记录多个对象的批量操作
   */
  public createBatchOperationState(
    operationType: string,
    operations: Array<{
      objectId: string
      objectName: string
      oldState: any
      newState: any
    }>,
    description?: string
  ): HistoryState {
    return {
      id: this.generateId(),
      timestamp: Date.now(),
      type: `batch_${operationType}`,
      data: {
        operationType,
        operations,
        count: operations.length
      },
      description: description || `批量${operationType}操作 (${operations.length} 个对象)`
    }
  }

  /**
   * 创建清除画布操作状态
   * @description 记录清除画布操作的历史状态
   */
  public createClearCanvasState(
    clearedObjects: Array<{
      id: string
      name: string
      type: string
      data: any
    }>,
    preservedObjects: string[],
    options: any
  ): HistoryState {
    return {
      id: this.generateId(),
      timestamp: Date.now(),
      type: 'clear_canvas',
      data: {
        clearedObjects,
        preservedObjects,
        options,
        objectCount: clearedObjects.length
      },
      description: `清除画布 (${clearedObjects.length} 个对象)`
    }
  }

  /**
   * 获取操作历史统计
   * @description 获取详细的操作历史统计信息
   */
  public getHistoryStats(): {
    totalOperations: number
    undoableOperations: number
    redoableOperations: number
    operationTypes: Record<string, number>
    memoryUsage: string
    oldestOperation: HistoryState | null
    newestOperation: HistoryState | null
  } {
    const operationTypes: Record<string, number> = {}
    
    this.history.forEach(state => {
      operationTypes[state.type] = (operationTypes[state.type] || 0) + 1
    })

    const memoryStats = this.getMemoryStats()
    
    return {
      totalOperations: this.history.length,
      undoableOperations: this.currentIndex + 1,
      redoableOperations: this.history.length - this.currentIndex - 1,
      operationTypes,
      memoryUsage: memoryStats.estimatedMemoryUsage,
      oldestOperation: this.history[0] || null,
      newestOperation: this.history[this.history.length - 1] || null
    }
  }

  /**
   * 生成唯一ID
   */
  private generateId(): string {
    return `history_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`
  }

  /**
   * 事件系统
   */
  public on(event: string, callback: (data?: unknown) => void): void {
    if (!this.eventListeners.has(event)) {
      this.eventListeners.set(event, [])
    }
    this.eventListeners.get(event)!.push(callback)
  }

  public off(event: string, callback: (data?: unknown) => void): void {
    const callbacks = this.eventListeners.get(event)
    if (callbacks) {
      const index = callbacks.indexOf(callback)
      if (index > -1) {
        callbacks.splice(index, 1)
      }
    }
  }

  public emit(event: string, data?: unknown): void {
    const callbacks = this.eventListeners.get(event)
    if (callbacks) {
      callbacks.forEach(callback => callback(data))
    }
  }

  /**
   * 获取内存使用统计
   */
  public getMemoryStats(): {
    historyCount: number
    thumbnailCount: number
    estimatedMemoryUsage: string
  } {
    const thumbnailSize = Array.from(this.stateThumbnails.values())
      .reduce((total, thumbnail) => total + thumbnail.length, 0)

    const estimatedMemoryMB = (thumbnailSize / 1024 / 1024).toFixed(2)

    return {
      historyCount: this.history.length,
      thumbnailCount: this.stateThumbnails.size,
      estimatedMemoryUsage: `${estimatedMemoryMB} MB`
    }
  }

  /**
   * 优化内存使用
   * @description 清理旧的缩略图和状态数据
   */
  public optimizeMemory(): void {
    const maxThumbnailAge = 1000 * 60 * 60 * 24 // 24小时
    const now = Date.now()

    // 清理旧的缩略图
    for (const [stateId, thumbnail] of this.stateThumbnails.entries()) {
      const state = this.history.find(s => s.id === stateId)
      if (state && (now - state.timestamp) > maxThumbnailAge) {
        this.stateThumbnails.delete(stateId)
        if (state.thumbnail) {
          delete state.thumbnail
        }
      }
    }

    // 如果历史记录仍然过多，清理更旧的状态
    if (this.history.length > this.maxHistorySize) {
      const statesToRemove = this.history.slice(0, this.history.length - this.maxHistorySize)
      statesToRemove.forEach(state => {
        if (state.thumbnail) {
          this.stateThumbnails.delete(state.id)
        }
      })
      
      this.history = this.history.slice(-this.maxHistorySize)
      this.currentIndex = Math.min(this.currentIndex, this.history.length - 1)
    }
  }
}
