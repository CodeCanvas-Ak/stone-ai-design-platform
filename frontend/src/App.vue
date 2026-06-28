/**
 * 应用根组件
 * @description 整个单页应用的入口组件，负责全局布局和路由渲染
 * @features
 * - 全局头部导航
 * - 路由视图容器
 * - 页面切换过渡动画
 * - 全局样式配置
 */

<template>
  <div id="app" :class="{ 'no-header': !showHeader }">
    <!-- 全局头部导航组件 -->
    <AppHeader v-if="showHeader && !fatalError" />
    <!-- 全局侧边栏导航 -->
    <AppDrawer />
    <div v-if="fatalError" class="fatal-error">
      <div class="fatal-card">
        <h1 class="fatal-title">{{ t('common.fatalTitle') }}</h1>
        <p class="fatal-subtitle">{{ fatalErrorMessage }}</p>
        <div class="fatal-actions">
          <button type="button" class="fatal-btn" @click="reload">{{ t('common.refreshPage') }}</button>
          <router-link class="fatal-link" to="/login">{{ t('common.backToLogin') }}</router-link>
        </div>
      </div>
    </div>
    <router-view v-else />
  </div>
</template>

<script setup lang="ts">
import AppHeader from '@/components/AppHeader.vue'
import AppDrawer from '@/components/AppDrawer.vue'
import { computed, ref, onErrorCaptured } from 'vue'
import { useRoute } from 'vue-router'
import { toast } from 'vue3-toastify'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
const route = useRoute()
const showHeader = computed(() => !route.meta.hideHeader)

const fatalError = ref<unknown>(null)

const fatalErrorMessage = computed(() => {
  if (!fatalError.value) return ''
  if (import.meta.env.DEV) {
    return fatalError.value instanceof Error ? fatalError.value.message : String(fatalError.value)
  }
  return t('common.fatalSubtitle')
})

function reload() {
  window.location.reload()
}

onErrorCaptured((err) => {
  fatalError.value = err
  if (import.meta.env.DEV) {
    console.error(err)
  }
  toast.error(t('common.fatalErrorToast'))
  return false
})
</script>

<style>
/**
 * 页面切换过渡动画样式
 * @description 为路由切换提供淡入淡出效果，提升用户体验
 * @animation fade - 透明度渐变动画，持续0.2秒
 */
.fade-enter-active, .fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}

/**
 * 全局基础样式配置
 * @description 设置应用的基础布局和视觉样式
 * @properties
 * - 重置内外边距
 * - 设置全屏尺寸
 * - 应用字体系统
 * - 设置背景色
 * - 预留头部空间（72px）
 */
html, body, #app {
  margin: 0;
  padding: 0;
  height: 100%;
  width: 100%;
  font-family: var(--font-sans);
  background-color: var(--bg-primary);
}

#app {
  /* Padding is handled by inline style */
}

/* Removed #app.no-header rule as it is now handled by inline style */

.fatal-error {
  min-height: calc(100vh - var(--header-height));
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

#app.no-header .fatal-error {
  min-height: 100vh;
}

.fatal-card {
  width: 100%;
  max-width: 520px;
  background: #fff;
  border: 1px solid rgba(0, 0, 0, 0.08);
  border-radius: 12px;
  padding: 20px;
}

.fatal-title {
  margin: 0 0 8px;
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
}

.fatal-subtitle {
  margin: 0 0 16px;
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.6;
}

.fatal-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.fatal-btn {
  appearance: none;
  border: none;
  border-radius: 10px;
  padding: 10px 14px;
  background: #5d5642;
  color: #fff;
  cursor: pointer;
  font-size: 14px;
}

.fatal-link {
  color: #5d5642;
  text-decoration: none;
  font-size: 14px;
}

.fatal-link:hover {
  text-decoration: underline;
}

@media print {
  #app {
    padding-top: 0 !important;
  }
}
</style>
