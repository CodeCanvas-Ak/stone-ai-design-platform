import * as THREE from 'three'

export interface MaterialCategory {
  id: string
  name: string
  description: string
  icon?: string
  order: number
}

export interface Material {
  id: string
  name: string
  type: string
  category: string
  description?: string
  tags: string[]
  preview?: string
  model?: string
  defaultColor?: string
  defaultSize?: { x: number; y: number; z: number }
  isPremium?: boolean
  metadata?: Record<string, any>
}

export interface MaterialTemplate {
  id: string
  name: string
  category: string
  geometry: () => THREE.BufferGeometry
  material: () => THREE.Material
  defaultTransform?: {
    position?: THREE.Vector3
    rotation?: THREE.Euler
    scale?: THREE.Vector3
  }
}

