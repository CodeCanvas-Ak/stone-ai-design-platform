type CodeKind = 'admin' | 'sales' | 'branch'

function now(): number {
  return Math.floor(Date.now() / 1000)
}

function random(len = 8): string {
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789'
  let s = ''
  for (let i = 0; i < len; i++) s += chars[Math.floor(Math.random() * chars.length)]
  return s
}

function checksum(input: string): string {
  let h = 0
  for (let i = 0; i < input.length; i++) {
    h = (h * 31 + input.charCodeAt(i)) >>> 0
  }
  return h.toString(16)
}

export function generateCode(kind: CodeKind, minutes: number): string {
  const payload = { k: kind, exp: now() + Math.max(1, minutes) * 60, n: random(6) }
  const base = btoa(JSON.stringify(payload))
  const sig = checksum(base)
  return `${base}.${sig}`
}

export function decodeCode(code: string): { k: CodeKind; exp: number; n: string } | null {
  const parts = code.split('.')
  if (parts.length !== 2) return null
  const [base, sig] = parts
  if (checksum(base) !== sig) return null
  try {
    const obj = JSON.parse(atob(base))
    if (!obj || typeof obj.k !== 'string' || typeof obj.exp !== 'number' || typeof obj.n !== 'string') return null
    return obj
  } catch {
    return null
  }
}

export function validateCode(code: string, kind: CodeKind): boolean {
  const data = decodeCode(code)
  if (!data) return false
  if (data.k !== kind) return false
  if (data.exp < now()) return false
  return true
}

