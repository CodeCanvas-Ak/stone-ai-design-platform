/**
 * 应用布局组件
 * @description 提供后台管理系统的整体布局结构，包含头部导航和侧边栏菜单
 * @features
 * - 品牌标识显示
 * - 用户信息展示
 * - 退出登录功能
 * - 侧边栏导航菜单
 * - 主内容区域
 * @todo 扩展更多菜单项和功能模块
 */

<template>
  <div class="layout">
    <!-- 主体内容区域 -->
    <div class="body">
      <!-- 侧边栏导航 -->
      <aside class="sidebar">
        <div class="sidebar-header">
          <!-- Optional: Small Logo or Title here if not in top header -->
        </div>
        
        <div class="sidebar-menu">
          <router-link to="/" class="menu-item" active-class="active">
            <span class="icon">🏠</span>
            <span class="label">{{ t('menu.home') }}</span>
          </router-link>
          
          <template v-if="shouldShowDesignOrder">
            <div class="menu-group">
              <div class="menu-group-title">{{ t('menu.design') }}</div>
              <router-link to="/design" class="menu-item" active-class="active">
                <span class="icon">🎨</span>
                <span class="label">{{ t('menu.design') }}</span>
              </router-link>
              <router-link to="/orders" class="menu-item" active-class="active">
                <span class="icon">📋</span>
                <span class="label">{{ t('menu.orders') }}</span>
              </router-link>
            </div>
          </template>

          <template v-if="shouldShowMessage">
             <div class="menu-group">
              <div class="menu-group-title">{{ t('menu.message') }}</div>
              <router-link to="/message" class="menu-item" active-class="active">
                <span class="icon">💬</span>
                <span class="label">{{ t('menu.message') }}</span>
              </router-link>
            </div>
          </template>

          <template v-if="authStore.isAdmin || isSuperUser">
            <div class="menu-group">
              <div class="menu-group-title">{{ t('menu.admin') }}</div>
              <router-link to="/admin" class="menu-item" active-class="active">
                <span class="icon">⚙️</span>
                <span class="label">{{ t('menu.admin') }}</span>
              </router-link>
            </div>
          </template>

          <template v-if="hasBranchAdmin">
            <div class="menu-group">
              <div class="menu-group-title">{{ t('menu.branchAdmin') }}</div>
              <router-link to="/branch-admin" class="menu-item" active-class="active">
                <span class="icon">🏢</span>
                <span class="label">{{ t('menu.branchAdmin') }}</span>
              </router-link>
            </div>
          </template>

          <template v-if="authStore.isSalesperson">
            <div class="menu-group">
              <div class="menu-group-title">{{ t('menu.sales') }}</div>
              <router-link to="/sales" class="menu-item" active-class="active">
                <span class="icon">👥</span>
                <span class="label">{{ t('menu.sales') }}</span>
              </router-link>
            </div>
          </template>
        </div>
      </aside>
      
      <!-- 主内容区域 -->
      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useAuthStore } from "@/stores/auth";
import { useRouter } from "vue-router";
import { useI18n } from 'vue-i18n';
import { computed, ref, onMounted } from 'vue';
import { UserRole } from '@/types/role';
import { getUserBranchRolesApi } from '@/api/user-branch';

// 获取认证状态管理实例
const authStore = useAuthStore();
// 获取路由实例
const router = useRouter();
const { t } = useI18n();

const hasBranchAdmin = ref(false);

const isSuperUser = computed(() => authStore.user?.role === UserRole.SUPERADMIN);

const shouldShowDesignOrder = computed(() => {
  if (!authStore.user) return false;
  const role = authStore.user.role;
  if (role === UserRole.SUPERADMIN) return false;
  if (role === UserRole.BRANCH_ADMIN) return false;
  return true;
});

const shouldShowMessage = computed(() => {
  if (!authStore.user) return false;
  const role = authStore.user.role;
  if (role === UserRole.SUPERADMIN) return false;
  if (role === UserRole.BRANCH_ADMIN) return false;
  return true;
});

onMounted(async () => {
  if (authStore.user) {
    // Check branch admin
    if (authStore.user.role === UserRole.BRANCH_ADMIN) {
      hasBranchAdmin.value = true;
    } else {
      try {
        const roles = await getUserBranchRolesApi(authStore.user.userId);
        hasBranchAdmin.value = roles.some(r => r.roleId === UserRole.BRANCH_ADMIN);
      } catch (e) {
        // ignore
      }
    }
  }
});

/**
 * 处理用户退出登录
 * @description 清除用户认证状态并跳转到登录页面
 * @returns {void}
 */
const onLogout = () => {
  // 调用认证存储的登出方法，清除本地存储的token和用户信息
  authStore.logout();
  // 跳转到登录页面
  router.push("/login");
};
</script>

<style scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  padding-top: 0;
  background-color: #f0f2f5;
}

.body {
  display: flex;
  min-height: calc(100vh - var(--header-height));
}

.sidebar {
  width: 260px;
  flex-shrink: 0;
  background: #fff;
  border-right: 1px solid rgba(0,0,0,0.08);
  display: flex;
  flex-direction: column;
  padding: 24px 16px;
  height: calc(100vh - var(--header-height));
  position: sticky;
  top: var(--header-height);
  overflow-y: auto;
}

.sidebar-menu {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.menu-group {
  margin-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 12px;
}

.menu-group:last-child {
  border-bottom: none;
}

.menu-group-title {
  font-size: 0.75rem;
  text-transform: uppercase;
  color: #999;
  letter-spacing: 0.05em;
  margin-bottom: 8px;
  padding-left: 12px;
  font-weight: 600;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  color: #555;
  text-decoration: none;
  border-radius: 6px;
  transition: all 0.2s ease;
  font-weight: 500;
  font-size: 0.95rem;
  margin-bottom: 4px;
}

.menu-item:hover {
  background-color: #f5f7fa;
  color: #333;
}

.menu-item.active {
  background-color: #e6f7ff;
  color: #1890ff;
}

.menu-item .icon {
  font-size: 1.1em;
  width: 24px;
  text-align: center;
}

.content {
  flex: 1;
  padding: 0;
  min-width: 0; /* Prevent overflow issues */
}

@media (max-width: 768px) {
  .body {
    flex-direction: column;
  }
  
  .sidebar {
    display: none; /* Rely on mobile menu */
  }
}
</style>
