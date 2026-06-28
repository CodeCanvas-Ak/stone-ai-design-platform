export interface HistoryState {
  id: string
  timestamp: number
  type: string
  data: any
  description: string
  thumbnail?: string
}

export interface HistoryOperation {
  id: string
  type: string
  description: string
  execute: () => void
  undo: () => void
  redo: () => void
  data: any
}

