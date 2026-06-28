<template>
  <div class="admin-layout">
    <aside class="admin-sidebar">
      <div class="sidebar-header">
        <h2>{{ authStore.isSalesperson ? $t('admin.layout.salesTitle') : $t('admin.layout.adminTitle') }}</h2>
      </div>
      <nav class="sidebar-nav">
        <!-- 超级管理员菜单：只显示验证码管理 -->
        <template v-if="authStore.isSuperAdmin">
          <router-link to="/admin/verify" class="nav-item" active-class="active">
            <span class="icon">🔑</span>
            {{ $t('admin.layout.verify') }}
          </router-link>
        </template>

        <!-- 普通管理员菜单：显示除验证码外的其他管理功能 -->
        <template v-if="authStore.isAdmin && !authStore.isSuperAdmin">
          <router-link to="/admin/templates" class="nav-item" active-class="active">
            <span class="icon">🎨</span>
            {{ $t('admin.layout.templates') }}
          </router-link>
          <router-link to="/admin/users" class="nav-item" active-class="active">
            <span class="icon">👥</span>
            {{ $t('admin.layout.users') }}
          </router-link>
          <router-link to="/admin/branches" class="nav-item" active-class="active">
            <span class="icon">🏢</span>
            {{ $t('admin.layout.branches') }}
          </router-link>
          <router-link to="/admin/logs" class="nav-item" active-class="active">
            <span class="icon">📜</span>
            {{ $t('admin.layout.logs') }}
          </router-link>
        </template>

        <!-- 销售员菜单 -->
        <template v-if="authStore.isSalesperson">
          <router-link to="/sales/users" class="nav-item" active-class="active">
            <span class="icon">👥</span>
            {{ $t('admin.layout.customers') }}
          </router-link>
        </template>
      </nav>
    </aside>
    <main class="admin-content">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
  </div>
</template>

<script setup lang="ts">
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: calc(100vh - var(--header-height)); /* Subtract header height */
  margin-top: var(--header-height);
  background-color: var(--bg-secondary);
}

.admin-sidebar {
  width: 240px;
  background-color: var(--bg-card);
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: var(--space-4);
  border-bottom: 1px solid var(--border-color);
}

.sidebar-header h2 {
  font-size: var(--font-size-lg);
  font-weight: 600;
  margin: 0;
  color: var(--text-primary);
}

.sidebar-nav {
  padding: var(--space-2);
  display: flex;
  flex-direction: column;
  gap: var(--space-1);
}

.nav-item {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-3) var(--space-4);
  color: var(--text-secondary);
  text-decoration: none;
  border-radius: var(--radius-md);
  transition: all 0.2s;
}

.nav-item:hover {
  background-color: var(--bg-secondary);
  color: var(--text-primary);
}

.nav-item.active {
  background-color: var(--primary-color-light);
  color: var(--primary-color);
  font-weight: 500;
}

.admin-content {
  flex: 1;
  padding: var(--space-6);
  overflow-y: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
