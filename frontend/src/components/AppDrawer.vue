<template>
  <div class="drawer-container">
    <div class="nav-drawer-overlay" v-if="uiStore.isDrawerOpen" @click="uiStore.closeDrawer"></div>
    <aside class="nav-drawer" :class="{ 'is-open': uiStore.isDrawerOpen }">
      <div class="nav-drawer-content">
        <template v-if="authStore.user">
          <div class="drawer-user-info">
            <span class="user-greeting">{{ t('common.welcomeUser', { name: authStore.user.account }) }}</span>
          </div>
          <div class="nav-divider"></div>
        </template>

        <nav class="drawer-nav-list">
          <router-link to="/dashboard" class="drawer-nav-link" @click="uiStore.closeDrawer">
            <span class="icon">🏠</span>
            {{ t('menu.home') || '首页' }}
          </router-link>

          <template v-if="shouldShowDesignOrder">
            <router-link to="/design" class="drawer-nav-link" @click="uiStore.closeDrawer">
              <span class="icon">🎨</span>
              {{ t('menu.design') }}
            </router-link>
            <router-link to="/orders" class="drawer-nav-link" @click="uiStore.closeDrawer">
              <span class="icon">📋</span>
              {{ t('menu.orders') }}
            </router-link>
          </template>

          <router-link v-if="shouldShowMessage" to="/message" class="drawer-nav-link" @click="uiStore.closeDrawer">
            <span class="icon">💬</span>
            {{ t('menu.message') }}
          </router-link>

          <router-link v-if="authStore.isAdmin || isSuperUser" to="/admin" class="drawer-nav-link" @click="uiStore.closeDrawer">
            <span class="icon">⚙️</span>
            {{ t('menu.admin') }}
          </router-link>

          <router-link v-if="hasBranchAdmin" to="/branch-admin" class="drawer-nav-link" @click="uiStore.closeDrawer">
            <span class="icon">🏢</span>
            {{ t('menu.branchAdmin') }}
          </router-link>

          <router-link v-if="authStore.isSalesperson" to="/sales" class="drawer-nav-link" @click="uiStore.closeDrawer">
            <span class="icon">👥</span>
            {{ t('menu.sales') }}
          </router-link>
        </nav>

        <div class="nav-divider"></div>

        <div class="drawer-footer">
          <template v-if="authStore.user">
            <button class="drawer-nav-link text-left" @click="openProfileModal(); uiStore.closeDrawer()">
              <span class="icon">👤</span>
              {{ t('user.profile.title') }}
            </button>
            <button class="drawer-nav-link text-left" @click="openPasswordModal(); uiStore.closeDrawer()">
              <span class="icon">🔒</span>
              {{ t('user.password.change') }}
            </button>
            <button
              class="btn btn-secondary w-full mt-4"
              type="button"
              @click="handleLogout"
              :disabled="loading"
            >
              {{ t('common.logout') }}
            </button>
          </template>
          <template v-else>
            <router-link to="/login" class="btn btn-secondary w-full" @click="uiStore.closeDrawer"
              >{{ t('common.login') }}</router-link
            >
            <router-link to="/register" class="btn btn-primary w-full mt-2" @click="uiStore.closeDrawer"
              >{{ t('common.register') }}</router-link
            >
          </template>
        </div>
      </div>
    </aside>

    <!-- Modals -->
    <Transition name="fade">
      <div v-if="showProfileModal" class="modal-overlay" @click.self="closeModals">
        <div class="modal-content">
          <div class="modal-header">
            <h3 class="modal-title">{{ t('user.profile.title') }}</h3>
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
            <h3 class="modal-title">{{ t('user.password.change') }}</h3>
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
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useUIStore } from '@/stores/ui'
import { useRouter } from 'vue-router'
import { toast } from 'vue3-toastify'
import { useI18n } from 'vue-i18n'
import { UserRole } from '@/types/role'
import UserProfileEdit from '@/components/UserProfileEdit.vue'
import UserPasswordChange from '@/components/UserPasswordChange.vue'
import { getUserBranchRolesApi } from '@/api/user-branch'

const { t } = useI18n()
const authStore = useAuthStore()
const uiStore = useUIStore()
const router = useRouter()
const loading = ref(false)
const showProfileModal = ref(false)
const showPasswordModal = ref(false)
const hasBranchAdmin = ref(false)

const isSuperUser = computed(() => authStore.user?.role === UserRole.SUPERADMIN)

const shouldShowDesignOrder = computed(() => {
  if (!authStore.user) return false
  const role = authStore.user.role
  if (role === UserRole.SUPERADMIN) return false
  if (role === UserRole.BRANCH_ADMIN) return false
  return true
})

const shouldShowMessage = computed(() => {
  if (!authStore.user) return false
  const role = authStore.user.role
  if (role === UserRole.SUPERADMIN) return false
  if (role === UserRole.BRANCH_ADMIN) return false
  return true
})

function openProfileModal() {
  showProfileModal.value = true
}

function openPasswordModal() {
  showPasswordModal.value = true
}

function closeModals() {
  showProfileModal.value = false
  showPasswordModal.value = false
}

async function handleLogout() {
  loading.value = true
  try {
    await authStore.logout()
    toast.success(t('common.logoutSuccess')) // Script usage of t is fine
    router.push('/login')
  } catch (e) {
    toast.error(t('common.logoutFailed')) // Script usage of t is fine
  } finally {
    loading.value = false
    uiStore.closeDrawer()
  }
}

onMounted(async () => {
  if (authStore.user) {
    if (authStore.user.role === UserRole.BRANCH_ADMIN) {
      hasBranchAdmin.value = true
    } else {
      try {
        const roles = await getUserBranchRolesApi(authStore.user.userId)
        hasBranchAdmin.value = roles.some(r => r.roleId === UserRole.BRANCH_ADMIN)
      } catch {
        hasBranchAdmin.value = false
      }
    }
  }
})
</script>

<style scoped>
.nav-drawer-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 2000;
  backdrop-filter: blur(2px);
}

.nav-drawer {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  width: 280px;
  background-color: var(--bg-card);
  z-index: 2001; /* Higher than overlay */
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

.mt-4 {
  margin-top: var(--space-4);
}
.mt-2 {
  margin-top: var(--space-2);
}
.w-full {
  width: 100%;
}

/* Modal Styles - Copied from AppHeader */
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
  z-index: 3000; /* Higher than drawer */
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

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
