
const DB_NAME = 'tombstone-previews'
const STORE_NAME = 'previews'
const VERSION = 1

interface PreviewRecord {
  path: string
  dataUrl: string
  timestamp: number
}

export const previewStorage = {
  db: null as IDBDatabase | null,

  async init() {
    if (this.db) return

    return new Promise<void>((resolve, reject) => {
      const request = indexedDB.open(DB_NAME, VERSION)

      request.onerror = () => reject(request.error)
      request.onsuccess = () => {
        this.db = request.result
        resolve()
      }

      request.onupgradeneeded = (e) => {
        const db = (e.target as IDBOpenDBRequest).result
        if (!db.objectStoreNames.contains(STORE_NAME)) {
          db.createObjectStore(STORE_NAME, { keyPath: 'path' })
        }
      }
    })
  },

  async get(path: string): Promise<string | null> {
    await this.init()
    return new Promise((resolve, reject) => {
      const tx = this.db!.transaction(STORE_NAME, 'readonly')
      const store = tx.objectStore(STORE_NAME)
      const req = store.get(path)

      req.onsuccess = () => {
        const record = req.result as PreviewRecord | undefined
        resolve(record ? record.dataUrl : null)
      }
      req.onerror = () => reject(req.error)
    })
  },

  async set(path: string, dataUrl: string): Promise<void> {
    await this.init()
    return new Promise((resolve, reject) => {
      const tx = this.db!.transaction(STORE_NAME, 'readwrite')
      const store = tx.objectStore(STORE_NAME)
      const record: PreviewRecord = {
        path,
        dataUrl,
        timestamp: Date.now()
      }
      const req = store.put(record)

      req.onsuccess = () => resolve()
      req.onerror = () => reject(req.error)
    })
  },

  async clear() {
    await this.init()
    return new Promise<void>((resolve, reject) => {
      const tx = this.db!.transaction(STORE_NAME, 'readwrite')
      const store = tx.objectStore(STORE_NAME)
      const req = store.clear()
      req.onsuccess = () => resolve()
      req.onerror = () => reject(req.error)
    })
  }
}
