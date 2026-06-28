<template>
  <!-- 头部导航栏：固定定位，始终显示在页面顶部 -->
  <header class="app-header">
    <div class="container header-inner">
      <!-- 菜单切换按钮 -->
      <button class="menu-toggle" @click="uiStore.toggleDrawer" aria-label="切换菜单">
        <svg
          width="24"
          height="24"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          stroke-width="2"
          stroke-linecap="round"
          stroke-linejoin="round"
        >
          <line x1="3" y1="12" x2="21" y2="12"></line>
          <line x1="3" y1="6" x2="21" y2="6"></line>
          <line x1="3" y1="18" x2="21" y2="18"></line>
        </svg>
      </button>

      <!-- 品牌标识区域：包含 Logo 图标和系统名称 -->
      <div class="logo">
        <!-- Logo 图标：墓碑主题的图标设计 -->
        <svg
          class="logo-icon"
          width="32"
          height="32"
          viewBox="0 0 32 32"
          fill="none"
          xmlns="http://www.w3.org/2000/svg"
          aria-hidden="true"
        >
          <!-- 墓碑外框：圆角矩形 -->
          <rect x="4" y="6" width="24" height="20" rx="2" stroke="currentColor" stroke-width="2" />
          <!-- 装饰线条：模拟墓碑上的文字区域 -->
          <path
            d="M8 12h16M8 16h12M8 20h10"
            stroke="currentColor"
            stroke-width="1.5"
            stroke-linecap="round"
          />
        </svg>
        <!-- 系统名称：品牌文字标识 -->
        <span class="logo-text">{{ $t('common.brand') }}</span>
      </div>

      <!-- 主导航菜单：已移动到侧边栏 -->
      <nav class="nav" aria-label="主导航" style="display: none;">
        <!-- 导航项已移至 AppLayout 侧边栏 -->
      </nav>

      <!-- 用户操作区域：根据认证状态显示不同内容 -->
      <div class="user-actions desktop-only">
        <LanguageSwitcher style="margin-right: 16px;" />
        <!-- 已认证用户：显示欢迎信息和退出按钮 -->
        <template v-if="authStore.user">
          <!-- 用户欢迎信息：个性化问候 -->
          <span class="user-greeting">欢迎，{{ authStore.user.account }}</span>
          <!-- 头像和角色区域 -->
          <div
            class="user-profile-wrapper"
            @mouseenter="handleMouseEnter"
            @mouseleave="handleMouseLeave"
          >
            <div class="user-avatar-container" @click="triggerAvatarUpload">
              <img
                v-if="userAvatar"
                :src="userAvatar"
                class="user-avatar"
                alt="User Avatar"
                :title="$t('user.profile.changeAvatar')"
              />
              <div v-else class="user-avatar-placeholder" :title="$t('user.profile.changeAvatar')">
                {{ authStore.user.account.charAt(0).toUpperCase() }}
              </div>
              <!-- 隐藏的文件上传输入框 -->
              <input
                type="file"
                ref="avatarInput"
                class="hidden-input"
                accept="image/*"
                @change="handleAvatarUpload"
              />
            </div>
            <span class="user-role-label">{{ getUserRoleLabel(authStore.user.role) }}</span>

            <!-- 下拉菜单 -->
            <Transition name="dropdown">
              <div v-if="isDropdownOpen" class="user-dropdown">
                <div class="dropdown-header">
                  <span class="dropdown-username">{{ authStore.user.account }}</span>
                  <span class="dropdown-role">{{ getUserRoleLabel(authStore.user.role) }}</span>
                </div>
                <div class="dropdown-divider"></div>
                <button class="dropdown-item" @click="openProfileModal">
                  <svg class="item-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2" />
                    <circle cx="12" cy="7" r="4" />
                  </svg>
                  {{ $t('user.profile.title') }}
                </button>
                <button class="dropdown-item" @click="openPasswordModal">
                  <svg class="item-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
                    <path d="M7 11V7a5 5 0 0110 0v4" />
                  </svg>
                  {{ $t('user.password.change') }}
                </button>
                <div class="dropdown-divider"></div>
                <button class="dropdown-item danger" @click="onLogout">
                  <svg class="item-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M9 21H5a2 2 0 01-2-2V5a2 2 0 012-2h4" />
                    <polyline points="16 17 21 12 16 7" />
                    <line x1="21" y1="12" x2="9" y2="12" />
                  </svg>
                  {{ $t('common.logout') }}
                </button>
              </div>
            </Transition>
          </div>
        </template>

        <!-- 未认证用户：显示登录和注册按钮 -->
        <template v-else>
          <router-link to="/login" class="btn btn-secondary">{{ $t('common.login') }}</router-link>
          <router-link to="/register" class="btn btn-primary">{{ $t('common.register') }}</router-link>
        </template>
      </div>

    </div>

    <!-- Modals -->
    <Transition name="fade">
      <div v-if="showProfileModal" class="modal-overlay" @click.self="closeModals">
        <div class="modal-content">
          <div class="modal-header">
            <h3 class="modal-title">修改个人信息</h3>
            <button class="modal-close" @click="closeModals">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="18" y1="6" x2="6" y2="18"></line>
                <line x1="6" y1="6" x2="18" y2="18"></line>
              </svg>
            </button>
          </div>
          <UserProfileEdit @cancel="closeModals" @success="closeModals" />
        </div>
      </div>
    </Transition>

    <Transition name="fade">
      <div v-if="showPasswordModal" class="modal-overlay" @click.self="closeModals">
        <div class="modal-content">
          <div class="modal-header">
            <h3 class="modal-title">{{ $t('user.password.change') }}</h3>
            <button class="modal-close" @click="closeModals">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="18" y1="6" x2="6" y2="18"></line>
                <line x1="6" y1="6" x2="18" y2="18"></line>
              </svg>
            </button>
          </div>
          <UserPasswordChange @cancel="closeModals" @success="closeModals" />
        </div>
      </div>
    </Transition>
  </header>
</template>

<script setup lang="ts">
// AppHeader Component
import { ref, onMounted, watch, computed } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useUIStore } from '@/stores/ui'
import { useRouter } from 'vue-router'
import { toast } from 'vue3-toastify'
import { useI18n } from 'vue-i18n'
import { uploadPattern } from '@/api/pattern'
import { updateProfileApi } from '@/api/user'
import { UserRole, ROLE_LABELS } from '@/types/role'
import LanguageSwitcher from '@/components/LanguageSwitcher.vue'
import UserProfileEdit from './UserProfileEdit.vue'
import UserPasswordChange from './UserPasswordChange.vue'
import { getUserBranchRolesApi } from '@/api/user-branch'

const { t } = useI18n()
const authStore = useAuthStore()
const uiStore = useUIStore()
const router = useRouter()
const loading = ref(false)
const isDropdownOpen = ref(false)
const showProfileModal = ref(false)
const showPasswordModal = ref(false)
let hoverTimeout: any = null
const hasBranchAdmin = ref(false)
const isMenuOpen = ref(false)

// 角色判断逻辑
const isSuperUser = computed(() => authStore.user?.role === UserRole.SUPERADMIN)

// 是否显示设计和订单菜单
// 超级用户：不显示（只能发邀请码）
// 普通用户、销售、管理员：显示
// 陵园管理员：不显示
const shouldShowDesignOrder = computed(() => {
  if (!authStore.user) return false
  const role = authStore.user.role

  // 超级用户不看设计订单
  if (role === UserRole.SUPERADMIN) return false

  // 陵园管理员不看设计订单
  if (role === UserRole.BRANCH_ADMIN) return false

  return true
})

// 是否显示消息中心
// 超级用户：不显示
// 陵园管理员：不显示
const shouldShowMessage = computed(() => {
  if (!authStore.user) return false
  const role = authStore.user.role
  if (role === UserRole.SUPERADMIN) return false
  if (role === UserRole.BRANCH_ADMIN) return false
  return true
})


// 头像相关
const avatarInput = ref<HTMLInputElement | null>(null)
const userAvatar = ref<string>('')

function handleMouseEnter() {
  if (hoverTimeout) {
    clearTimeout(hoverTimeout)
    hoverTimeout = null
  }
  isDropdownOpen.value = true
}

function handleMouseLeave() {
  hoverTimeout = setTimeout(() => {
    isDropdownOpen.value = false
  }, 300)
}

function openProfileModal() {
  showProfileModal.value = true
  isDropdownOpen.value = false
}

function openPasswordModal() {
  showPasswordModal.value = true
  isDropdownOpen.value = false
}

function closeModals() {
  showProfileModal.value = false
  showPasswordModal.value = false
}

function getUserRoleLabel(role: number | undefined) {
  if (role === undefined) return ''
  return ROLE_LABELS[role as UserRole] || '未知用户'
}

// 监听用户变化，重新加载头像
watch(() => authStore.user?.userId, (newId) => {
  if (newId) {
    loadUserAvatar()
    initBranchRole()
  } else {
    userAvatar.value = ''
    hasBranchAdmin.value = false
  }
})

// 监听头像 URL 变化
watch(() => authStore.user?.avatarUrl, (newUrl) => {
  if (newUrl) {
    userAvatar.value = newUrl
  }
})

onMounted(() => {
  if (authStore.user) {
    loadUserAvatar()
    initBranchRole()
  }
})

function loadUserAvatar() {
  if (!authStore.user) return
  if (authStore.user.avatarUrl) {
    userAvatar.value = authStore.user.avatarUrl
  } else {
    // 尝试从旧的 localStorage key 获取，作为兼容
    // Try to get from legacy localStorage key for compatibility
    const cachedAvatar = localStorage.getItem(`user_avatar_${authStore.user.userId}`)
    if (cachedAvatar) {
      userAvatar.value = cachedAvatar
    }
  }
}

async function initBranchRole() {
  if (authStore.user?.role === UserRole.BRANCH_ADMIN) {
    hasBranchAdmin.value = true
    return
  }
  try {
    const roles = await getUserBranchRolesApi(authStore.user!.userId)
    hasBranchAdmin.value = roles.some(r => r.roleId === UserRole.BRANCH_ADMIN)
  } catch {
    hasBranchAdmin.value = false
  }
}

function triggerAvatarUpload() {
  avatarInput.value?.click()
}

async function handleAvatarUpload(event: Event) {
  const file = (event.target as HTMLInputElement).files?.[0]
  if (!file) return

  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    toast.error(t('common.uploadImageOnly'))
    return
  }

  // 验证文件大小 (例如限制 2MB)
  if (file.size > 2 * 1024 * 1024) {
    toast.error(t('common.imageSizeLimit'))
    return
  }

  try {
    toast.info(t('user.profile.uploading'), { autoClose: 1000 })

    // 为了能在前端立刻显示，我们先读取本地预览
    const reader = new FileReader()
    reader.onload = (e) => {
      userAvatar.value = e.target?.result as string
    }
    reader.readAsDataURL(file)

    // 执行上传
    // 确保 createdBy 不为 undefined，如果为空则使用默认值或空字符串
    // 后端报错 ERROR: null value in column "created_by" of relation "pattern" violates not-null constraint
    // 说明 createdBy 是必填的
    const creatorId = authStore.user?.userId || '0';

    const patternId = await uploadPattern(file, {
      name: `avatar_${authStore.user?.account || 'user'}_${Date.now()}`,
      category: 'picture',
      createdBy: creatorId
    })

    // 等待一小会儿确保后端处理完成
    setTimeout(async () => {
        try {
            const { getPatternById } = await import('@/api/pattern')
            const pattern = await getPatternById(patternId)
            if (pattern) {
                 // Use proxy endpoint to avoid CORS/access issues with direct OBS URLs
                 const apiBase = import.meta.env.VITE_API_BASE || '/tombstone/api'
                 const proxyUrl = `${apiBase}/pattern/image/${patternId}`

                 userAvatar.value = proxyUrl
                 
                 // 调用更新个人信息接口保存头像 URL
                 await updateProfileApi({
                   avatarUrl: proxyUrl
                 })
                 
                 // 更新 store 中的用户信息
                 authStore.updateUser({ avatarUrl: proxyUrl })
                 
                 toast.success(t('user.profile.uploadSuccess'))
            } else {
                 toast.warning(t('user.profile.uploadSuccessLocal'))
            }
        } catch (err) {
            console.error('Failed to update avatar', err)
            toast.error(t('user.profile.uploadFail'))
        }
    }, 500)

  } catch (e) {
    console.error(e)
    toast.error('上传失败，请重试')
  } finally {
    // 清空 input，允许重复上传同一张图
    if (avatarInput.value) {
      avatarInput.value.value = ''
    }
  }
}

const toggleMenu = () => {
  isMenuOpen.value = !isMenuOpen.value
  if (isMenuOpen.value) {
    document.body.style.overflow = 'hidden' // 禁止背景滚动
  } else {
    document.body.style.overflow = ''
  }
}

const closeMenu = () => {
  isMenuOpen.value = false
  document.body.style.overflow = ''
}

const handleLogout = async () => {
  await onLogout()
  closeMenu()
}

const onLogout = async () => {
  loading.value = true
  try {
    await authStore.logout()
    toast.success(t('common.logoutSuccess'))
    router.push('/login')
  } catch (e) {
    toast.error(t('common.logoutFailed'))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.app-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background-color: var(--bg-card);
  border-bottom: 1px solid var(--border-light); /* 增加底部边框增强层次感 */
  box-shadow: var(--shadow-sm);
  height: var(--header-height);
}

.header-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  padding: 0 var(--space-4);
  position: relative;
  z-index: 101;
  background-color: var(--bg-card);
}

.logo {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  color: var(--text-primary);
  font-weight: 600;
  font-size: var(--font-size-lg);
  text-decoration: none;
}

.logo-icon {
  color: var(--accent-ochre);
}

.logo-text {
  letter-spacing: 0.02em;
}

.nav-list {
  display: flex;
  gap: var(--space-6);
  list-style: none;
  margin: 0;
  padding: 0;
}

.nav-list a {
  color: var(--text-secondary);
  font-weight: 500;
  text-decoration: none;
  transition: color var(--transition-fast);
}

.nav-list a:hover,
.nav-list a.router-link-active {
  color: var(--accent-ochre);
}

.user-actions {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}

.user-greeting {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.btn-icon {
  margin-right: var(--space-2);
}

.menu-toggle {
  display: flex;
  align-items: center;
  justify-content: center;
  background: none;
  border: none;
  color: var(--text-primary);
  cursor: pointer;
  padding: 8px;
  margin-right: var(--space-2);
  border-radius: 50%;
  transition: background-color 0.2s;
}

.menu-toggle:hover {
  background-color: var(--bg-secondary);
}

.nav-drawer-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 98;
  backdrop-filter: blur(2px);
}

.nav-drawer {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  width: 280px;
  background-color: var(--bg-card);
  z-index: 102; /* Higher than header */
  transform: translateX(-100%);
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--shadow-xl);
  display: flex;
  flex-direction: column;
}

.nav-drawer.is-open {
  transform: translateX(0);
}

.nav-drawer-content {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: var(--space-4);
  overflow-y: auto;
}

.drawer-user-info {
  padding: var(--space-4) 0;
}

.drawer-nav-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-1);
}

.drawer-nav-link {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-3) var(--space-4);
  color: var(--text-primary);
  text-decoration: none;
  border-radius: var(--radius-md);
  font-weight: 500;
  transition: background-color 0.2s;
  border: none;
  background: none;
  width: 100%;
  text-align: left;
  font-size: var(--font-size-md);
}

.drawer-nav-link:hover {
  background-color: var(--bg-secondary);
}

.drawer-nav-link.router-link-active {
  background-color: var(--bg-secondary);
  color: var(--accent-ochre);
  font-weight: 600;
}

.drawer-nav-link .icon {
  font-size: 1.2em;
  width: 24px;
  text-align: center;
}

.nav-divider {
  height: 1px;
  background-color: var(--border-light);
  margin: var(--space-2) 0;
}

.drawer-footer {
  margin-top: auto;
}

.mt-2 {
  margin-top: var(--space-2);
}

.w-full {
  width: 100%;
}

/* Avatar Styles */
.user-avatar-container {
  position: relative;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  overflow: hidden;
  cursor: pointer;
  background-color: var(--bg-secondary);
  border: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.user-avatar-container:hover {
  border-color: var(--color-primary);
  transform: scale(1.05);
}

.user-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-avatar-placeholder {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
}

.hidden-input {
  display: none;
}

.user-profile-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
  padding: 8px 0;
}

/* Dropdown Menu */
.user-dropdown {
  position: absolute;
  top: 100%;
  right: 0;
  width: 240px;
  background-color: var(--bg-card);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-lg);
  padding: var(--space-2) 0;
  margin-top: 0;
  z-index: 1000;
  transform-origin: top right;
}

.dropdown-header {
  padding: var(--space-3) var(--space-4);
  display: flex;
  flex-direction: column;
}

.dropdown-username {
  font-weight: 600;
  color: var(--text-primary);
}

.dropdown-role {
  font-size: var(--font-size-xs);
  color: var(--text-secondary);
  margin-top: 4px;
}

.dropdown-divider {
  height: 1px;
  background-color: var(--border-light);
  margin: var(--space-1) 0;
}

.dropdown-item {
  width: 100%;
  text-align: left;
  padding: var(--space-2) var(--space-4);
  background: none;
  border: none;
  color: var(--text-secondary);
  font-size: var(--font-size-sm);
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: var(--space-2);
  transition: background-color var(--transition-fast), color var(--transition-fast);
}

.dropdown-item:hover {
  background-color: var(--bg-secondary);
  color: var(--text-primary);
}

.dropdown-item.danger {
  color: #ef4444;
}

.dropdown-item.danger:hover {
  background-color: #fef2f2;
}

.item-icon {
  opacity: 0.7;
}

/* Modal Styles */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 2000;
  backdrop-filter: blur(4px);
}

.modal-content {
  background-color: var(--bg-card);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-xl);
  width: 100%;
  max-width: 480px;
  overflow: hidden;
  animation: modal-slide-in 0.3s ease-out;
}

.modal-header {
  padding: var(--space-4);
  border-bottom: 1px solid var(--border-light);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-title {
  font-size: var(--font-size-lg);
  font-weight: 600;
  color: var(--text-primary);
}

.modal-close {
  background: none;
  border: none;
  color: var(--text-muted);
  cursor: pointer;
  padding: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal-close:hover {
  color: var(--text-primary);
}

@keyframes modal-slide-in {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* Transitions */
.dropdown-enter-active,
.dropdown-leave-active {
  transition: opacity 0.2s, transform 0.2s;
}

.dropdown-enter-from,
.dropdown-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.user-role-label {
  font-size: 10px;
  color: var(--text-secondary);
  margin-top: 4px;
  line-height: 1;
}

/* Responsive */
@media (max-width: 768px) {
  .desktop-only,
  .nav {
    display: none !important;
  }

  .menu-toggle {
    display: block;
  }
}

@media (max-width: 480px) {
  .app-header {
    height: 32px; /* Extreme shrinking */
  }

  .header-inner {
    padding: 0 var(--space-2);
  }

  .logo-text {
    display: none;
  }

  .logo-icon {
    width: 20px;
    height: 20px;
  }

  .menu-toggle {
    padding: 2px;
  }

  .menu-toggle svg {
    width: 20px;
    height: 20px;
  }

  .mobile-nav {
    top: 32px;
  }
}
</style>
