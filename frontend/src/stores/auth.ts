import { defineStore } from 'pinia'
import { loginApi, type LoginDTO, type LoginVO } from '@/api/user'
import { UserRole } from '@/types/role'
import { LoggerService } from '@/utils/logger'
import { encryptPassword } from '@/utils/security'

const TOKEN_KEY = 'token'
const USER_KEY = 'user'
const AUTH_STORAGE_KEY = 'auth_storage'
type AuthStorageType = 'local' | 'session'

function safeGetItem(storage: Storage, key: string): string | null {
  try {
    return storage.getItem(key)
  } catch {
    return null
  }
}

function safeRemoveItem(storage: Storage, key: string) {
  try {
    storage.removeItem(key)
  } catch {}
}

function isQuotaExceededError(e: unknown): boolean {
  if (!(e instanceof DOMException)) return false
  return e.name === 'QuotaExceededError'
}

function readAuthFromStorage(): { token: string; user: LoginVO | null } {
  const localToken = safeGetItem(localStorage, TOKEN_KEY)
  const sessionToken = safeGetItem(sessionStorage, TOKEN_KEY)

  const token = localToken || sessionToken || ''

  let userStr: string | null = null
  if (localToken) {
    userStr = safeGetItem(localStorage, USER_KEY)
  } else if (sessionToken) {
    userStr = safeGetItem(sessionStorage, USER_KEY) || safeGetItem(localStorage, USER_KEY)
  } else {
    userStr = safeGetItem(localStorage, USER_KEY) || safeGetItem(sessionStorage, USER_KEY)
  }

  let user: LoginVO | null = null
  try {
    user = normalizeUser(JSON.parse(userStr || 'null'))
  } catch {
    user = null
  }

  return { token, user }
}

function persistAuth(token: string, user: LoginVO | null, remember: boolean) {
  const primaryStorage: Storage = remember ? localStorage : sessionStorage
  const fallbackStorage: Storage = remember ? sessionStorage : localStorage
  const storageType: AuthStorageType = remember ? 'local' : 'session'

  safeRemoveItem(localStorage, TOKEN_KEY)
  safeRemoveItem(localStorage, USER_KEY)
  safeRemoveItem(localStorage, AUTH_STORAGE_KEY)
  safeRemoveItem(sessionStorage, TOKEN_KEY)
  safeRemoveItem(sessionStorage, USER_KEY)
  safeRemoveItem(sessionStorage, AUTH_STORAGE_KEY)

  const userJson = JSON.stringify(user)

  try {
    primaryStorage.setItem(TOKEN_KEY, token)
    primaryStorage.setItem(USER_KEY, userJson)
    primaryStorage.setItem(AUTH_STORAGE_KEY, storageType)
    return
  } catch (e) {
    if (!isQuotaExceededError(e)) {
      throw e
    }
  }

  try {
    fallbackStorage.setItem(TOKEN_KEY, token)
    fallbackStorage.setItem(USER_KEY, userJson)
    fallbackStorage.setItem(AUTH_STORAGE_KEY, storageType)
  } catch {}
}

const initialAuth = readAuthFromStorage()

/**
 * 认证存储定义
 * @description 创建名为 'auth' 的 Pinia store，管理用户认证相关状态
 * @returns {Store} 认证状态存储实例
 */
export const useAuthStore = defineStore('auth', {
  /**
   * 状态定义
   * @description 定义存储的初始状态，从 localStorage 恢复之前的登录状态
   * @property {string} token - 用户访问令牌
   * @property {LoginVO | null} user - 用户信息对象
   */
  state: () => ({
    // 从本地存储获取 token，如果没有则返回空字符串
    token: initialAuth.token,
    // 从本地存储获取用户信息，如果没有则返回 null
    user: initialAuth.user,
  }),

  /**
   * 动作定义
   * @description 定义修改状态的方法，包含异步操作
   */
  actions: {
    /**
     * 用户登录
     * @description 调用登录 API，成功后保存 token 和用户信息到本地存储
     * @param {LoginDTO} dto - 用户登录凭证（用户名和密码）
     * @returns {Promise<void>}
     */
    async login(dto: LoginDTO, options?: { remember?: boolean }) {
      // Encrypt password before sending
      const encryptedDto = { ...dto, password: encryptPassword(dto.password) }
      // 调用登录 API 获取用户信息和 token
      const data = await loginApi(encryptedDto) // data 就是 LoginVO
      const normalized = normalizeUser(data)
      // 保存 token 到状态
      this.token = data.token
      // 保存用户信息到状态
      this.user = normalized

      const remember = options?.remember ?? false
      try {
        persistAuth(this.token, this.user, remember)
      } catch {}
    },

    /**
     * Update user profile and persist changes
     */
    updateUser(partialUser: Partial<LoginVO>) {
      if (!this.user) return
      this.user = { ...this.user, ...partialUser }
      
      const storageType = safeGetItem(localStorage, AUTH_STORAGE_KEY) || safeGetItem(sessionStorage, AUTH_STORAGE_KEY)
      const remember = storageType === 'local'
      persistAuth(this.token, this.user, remember)

      // 同步更新旧的 localStorage key，以防有组件还在使用它
      // Sync update legacy localStorage key in case some components still use it
      if (partialUser.avatarUrl) {
        localStorage.setItem(`user_avatar_${this.user.userId}`, partialUser.avatarUrl)
      }
    },

    /**
     * 用户登出
     * @description 清除用户的登录状态和本地存储的信息
     * @returns {void}
     */
    logout() {
      if (this.user) {
        LoggerService.info('Auth', 'Logout', `User ${this.user.account} logged out`)
      }
      // 清空 token
      this.token = ''
      // 清空用户信息
      this.user = null
      safeRemoveItem(localStorage, TOKEN_KEY)
      safeRemoveItem(localStorage, USER_KEY)
      safeRemoveItem(localStorage, AUTH_STORAGE_KEY)
      safeRemoveItem(sessionStorage, TOKEN_KEY)
      safeRemoveItem(sessionStorage, USER_KEY)
      safeRemoveItem(sessionStorage, AUTH_STORAGE_KEY)
    },
  },

  /**
   * 计算属性定义
   * @description 基于状态派生出新的状态，具有缓存特性
   */
  getters: {
    /**
     * 登录状态检查
     * @description 判断用户是否已登录（检查 token 是否存在）
     * @returns {boolean} true 表示已登录，false 表示未登录
     */
    isLoggedIn: (state) => !!state.token,

    isAdmin: (state) => state.user?.role === UserRole.ADMIN,
    isSuperAdmin: (state) => state.user?.role === UserRole.SUPERADMIN,
    isCustomer: (state) => state.user?.role === UserRole.CUSTOMER,
    isSalesperson: (state) => state.user?.role === UserRole.SALESPERSON,
  },
})

/**
 * 将 userId 强制转为字符串，避免大整数在 JS 中丢失精度。
 */
function normalizeUser(raw: LoginVO | null): LoginVO | null {
  if (!raw) return null
  const userId = typeof raw.userId === 'number' ? String(raw.userId) : raw.userId
  return { ...raw, userId }
}
