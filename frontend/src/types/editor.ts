export type TextureKind = 'none' | 'granite' | 'marble' | 'onyx'

export interface TombstoneConfig {
  height: number
  width: number
  thickness: number
  color: string | number
  epitaph?: string
  fontFamily?: string
  fontSize?: number
  texture?: TextureKind
}

