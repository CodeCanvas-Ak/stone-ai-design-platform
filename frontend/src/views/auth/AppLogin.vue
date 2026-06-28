<template>
  <div class="landing-page">
    <header class="landing-header">
      <div class="header-container">
        <h1 class="logo">{{ $t('login.logo') }}</h1>
        <div class="nav-actions">
          <LanguageSwitcher />
          <button class="btn-login-nav" @click="showLoginModal = true">{{ $t('login.login') }}</button>
        </div>
      </div>
    </header>

    <main>
      <!-- Hero Section -->
      <section class="hero-section" :style="{ backgroundImage: `url(${heroImg})` }">
        <div class="hero-overlay">
          <div class="hero-content">
            <span class="hero-subtitle">{{ $t('login.hero.subtitle') }}</span>
            <h2 class="hero-title">{{ $t('login.hero.title') }}</h2>
            <p style="margin-top: 16px; font-size: 14px; line-height: 1.6; color: #666">
              {{ $t('login.hero.description') }}
            </p>
          </div>
        </div>
      </section>

      <!-- Content Section -->
      <section class="content-section">
        <div class="content-container">
          <div class="text-col">
            <h2 class="section-title">{{ $t('login.content.title') }}</h2>
            <p class="section-desc">
              {{ $t('login.content.description') }}
            </p>
          </div>
          <div class="image-col">
            <img :src="familyImg" alt="Family Moment" class="feature-img" />
          </div>
        </div>
      </section>
    </main>
  </div>

  <!-- 登录模态框 -->
  <Transition name="modal">
    <!-- Explicitly stop propagation on overlay click to prevent closing -->
    <div v-if="showLoginModal" class="modal-overlay" @click.self.stop>
      <div class="modal-wrapper">
        <button class="modal-close" @click="closeModal" aria-label="关闭">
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
            <line x1="18" y1="6" x2="6" y2="18"></line>
            <line x1="6" y1="6" x2="18" y2="18"></line>
          </svg>
        </button>

        <!-- 登录卡片：包含所有登录相关元素 -->
        <div class="card login-card">
          <!-- 页面头部：标题和副标题 -->
          <div class="card-header">
            <h1 class="title">{{ $t('login.welcomeBack') }}</h1>
            <p class="subtitle">{{ $t('login.loginSubtitle') }}</p>
          </div>

          <!-- 表单主体：包含登录表单和功能按钮 -->
          <div class="card-body">
            <!-- 登录表单：使用 novalidate 禁用浏览器默认验证，使用自定义验证 -->
            <form @submit.prevent="onSubmit" novalidate>
              <!-- 用户名字段组 -->
              <div class="form-group">
                <!-- 字段标签：包含屏幕阅读器专用文本 -->
                <label class="form-label" for="account">
                  {{ $t('login.username') }}
                  <span class="sr-only">{{ $t('login.required') }}</span>
                </label>
                <!-- 用户名输入框：支持实时验证和无障碍访问 -->
                <input
                  id="account"
                  v-model="form.account"
                  type="text"
                  class="form-control"
                  :placeholder="$t('login.usernamePlaceholder')"
                  required
                  :disabled="loading"
                  @blur="validateAccount"
                  :aria-invalid="!!errors.account"
                  aria-describedby="account-error"
                />
                <!-- 错误提示：使用 role="alert" 确保屏幕阅读器及时播报 -->
                <p v-if="errors.account" id="account-error" class="form-error" role="alert">
                  {{ errors.account }}
                </p>
              </div>

              <!-- 密码字段组：包含密码可见性切换 -->
              <div class="form-group">
                <!-- 密码标签行：包含忘记密码链接 -->
                <div class="password-label">
                  <label class="form-label" for="password">
                    {{ $t('login.password') }}
                    <span class="sr-only">{{ $t('login.required') }}</span>
                  </label>
                  <a href="#" class="link-muted" @click.prevent="switchToForgotPassword"
                    >{{ $t('login.forgotPassword') }}</a
                  >
                </div>
                <!-- 密码输入容器：支持密码可见性切换 -->
                <div class="password-input">
                  <!-- 密码输入框：类型根据 showPassword 状态动态切换 -->
                  <input
                    id="password"
                    v-model="form.password"
                    :type="showPassword ? 'text' : 'password'"
                    class="form-control"
                    :placeholder="$t('login.passwordPlaceholder')"
                    required
                    :disabled="loading"
                    @blur="validatePassword"
                    :aria-invalid="!!errors.password"
                    aria-describedby="password-error"
                  />
                  <!-- 密码可见性切换按钮：使用 SVG 图标 -->
                  <button
                    type="button"
                    class="password-toggle"
                    @click="showPassword = !showPassword"
                    :aria-label="showPassword ? $t('login.hidePassword') : $t('login.showPassword')"
                  >
                    <!-- 密码可见状态图标：眼睛图标 -->
                    <svg
                      v-if="showPassword"
                      width="20"
                      height="20"
                      viewBox="0 0 24 24"
                      fill="none"
                      stroke="currentColor"
                      stroke-width="2"
                      stroke-linecap="round"
                      stroke-linejoin="round"
                    >
                      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
                      <circle cx="12" cy="12" r="3" />
                    </svg>
                    <!-- 密码隐藏状态图标：带斜线的眼睛图标 -->
                    <svg
                      v-else
                      width="20"
                      height="20"
                      viewBox="0 0 24 24"
                      fill="none"
                      stroke="currentColor"
                      stroke-width="2"
                      stroke-linecap="round"
                      stroke-linejoin="round"
                    >
                      <path
                        d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.45 18.45 0 01-5.06 5.94M15.54 8.46A5.5 5.5 0 0012 10c-1.5 0-2.8-.6-3.7-1.5"
                      />
                      <line x1="1" y1="1" x2="23" y2="23" />
                    </svg>
                  </button>
                </div>
                <!-- 密码错误提示：使用 role="alert" 确保屏幕阅读器及时播报 -->
                <p v-if="errors.password" id="password-error" class="form-error" role="alert">
                  {{ errors.password }}
                </p>
              </div>

              <!-- 记住我选项：自定义复选框样式 -->
              <div class="form-group checkbox-group">
                <label class="checkbox-wrapper">
                  <!-- 隐藏的复选框输入：保持语义化，但使用自定义样式 -->
                  <input v-model="remember" type="checkbox" class="visually-hidden" />
                  <!-- 自定义复选框图标 -->
                  <span class="checkbox-icon" aria-hidden="true" />
                  <!-- 复选框标签文本 -->
                  <span class="checkbox-label">{{ $t('login.rememberMe') }}</span>
                </label>
              </div>

              <!-- 提交按钮：显示加载状态，防止重复提交 -->
              <button type="submit" class="btn btn-primary w-full" :disabled="loading">
                {{ loading ? $t('login.loggingIn') : $t('login.login') }}
              </button>
            </form>

            <!-- 分隔线：视觉分隔登录按钮和其他操作 -->
            <div class="divider">
              <span>{{ $t('login.or') }}</span>
            </div>

            <!-- 替代操作：提供其他登录选项 -->
            <div class="alt-actions">
              <button type="button" class="btn btn-secondary w-full" @click="goToRegister">
                {{ $t('login.createAccount') }}
              </button>
            </div>
          </div>

          <!-- 页脚：提供注册链接 (已移除) -->
          <!-- <div class="card-footer">
            <p class="footer-text">
              首次使用？
              <router-link to="/register" class="link">立即注册</router-link>
            </p>
          </div> -->
        </div>
      </div>
    </div>
  </Transition>

  <!-- 注册模态框 -->
  <div v-if="showRegisterModal" class="modal-overlay" @click.self.stop>
    <div class="modal-wrapper register-modal-wrapper">
      <button class="modal-close" @click="closeModal" aria-label="关闭">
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
          <line x1="18" y1="6" x2="6" y2="18"></line>
          <line x1="6" y1="6" x2="18" y2="18"></line>
        </svg>
      </button>

      <!-- 注册组件 -->
      <div class="card register-modal-card">
        <AppRegister
          :isModal="true"
          @success="handleRegisterSuccess"
          @switch-to-login="switchToLogin"
        />
      </div>
    </div>
  </div>

  <!-- 忘记密码模态框 -->
  <div v-if="showForgotPasswordModal" class="modal-overlay" @click.self.stop>
    <div class="modal-wrapper">
      <button class="modal-close" @click="closeModal" aria-label="关闭">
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
          <line x1="18" y1="6" x2="6" y2="18"></line>
          <line x1="6" y1="6" x2="18" y2="18"></line>
        </svg>
      </button>

      <!-- 忘记密码组件 -->
      <div class="card login-card">
        <AppForgotPassword :isModal="true" @switch-to-login="switchToLogin" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
/**
 * 登录组件脚本部分
 * @description 处理用户登录逻辑，包含表单验证、状态管理和 API 调用
 * @features
 * - 响应式表单数据管理
 * - 实时字段验证
 * - 密码可见性切换
 * - 记住我功能
 * - 加载状态管理
 * - 错误处理和用户反馈
 */

import { reactive, ref, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { useAuthStore } from '@/stores/auth'
import { useRoute, useRouter } from 'vue-router'
import heroImg from '@/assets/arbor/hero.webp'
import familyImg from '@/assets/arbor/family.webp'
import AppRegister from './AppRegister.vue'
import AppForgotPassword from './AppForgotPassword.vue'
import LanguageSwitcher from '@/components/LanguageSwitcher.vue'
import { toast } from 'vue3-toastify'

/**
 * 认证状态管理
 * @description 使用 Pinia store 管理用户认证状态
 */
const authStore = useAuthStore()
const router = useRouter()
const route = useRoute()
const { t, locale } = useI18n()

/** Landing page state */
// const isLanding = ref(true); // Removed
const showLoginModal = ref(false)
const showRegisterModal = ref(false)
const showForgotPasswordModal = ref(false)
const navLoading = ref(false)

function closeModal() {
  showLoginModal.value = false
  showRegisterModal.value = false
  showForgotPasswordModal.value = false
}

function goToRegister() {
  showLoginModal.value = false
  showRegisterModal.value = true
}

function switchToLogin() {
  showRegisterModal.value = false
  showForgotPasswordModal.value = false
  showLoginModal.value = true
}

function switchToForgotPassword() {
  showLoginModal.value = false
  showForgotPasswordModal.value = true
}

function handleRegisterSuccess() {
  showRegisterModal.value = false
  // 可以在这里提示用户注册成功，或者直接打开登录模态框并预填账号（如果支持）
  showLoginModal.value = true
}

/**
 * 登录表单数据模型
 * @description 使用 reactive 创建响应式数据，包含用户名和密码
 */
const form = reactive({
  /** 用户名：用户输入的登录账号 */
  account: '',
  /** 密码：用户输入的登录密码 */
  password: '',
})

/**
 * 表单状态管理
 * @description 使用 ref 创建响应式状态变量
 */
/** 记住我选项：是否保持登录状态（30天） */
const remember = ref(false)
/** 密码可见性：控制密码是否明文显示 */
const showPassword = ref(false)
/** 加载状态：防止重复提交，提供用户反馈 */
const loading = ref(false)

/**
 * 表单错误信息
 * @description 存储各个字段的验证错误信息
 */
const errors = reactive({
  /** 用户名字段错误信息 */
  account: '',
  /** 密码字段错误信息 */
  password: '',
})

/**
 * 清除指定字段的错误信息
 * @param {keyof typeof errors} field - 要清除错误的字段名
 * @description 在用户开始输入时清除之前的错误提示
 */
function clearError(field: keyof typeof errors) {
  errors[field] = ''
}

/**
 * 验证用户名字段
 * @description 验证用户名的有效性和格式要求
 * @returns {boolean} 验证通过返回 true，否则返回 false
 * @validation
 * - 必填验证：不能为空
 * - 长度验证：至少3个字符
 */
function validateAccount() {
  clearError('account')

  // 必填验证
  if (!form.account.trim()) {
    errors.account = '请输入用户名'
    return false
  }

  // 长度验证
  if (form.account.trim().length < 3) {
    errors.account = '用户名至少3个字符'
    return false
  }

  return true
}

/**
 * 验证密码字段
 * @description 验证密码的有效性和安全性要求
 * @returns {boolean} 验证通过返回 true，否则返回 false
 * @validation
 * - 必填验证：不能为空
 * - 长度验证：至少6位字符
 */
function validatePassword() {
  clearError('password')

  // 必填验证
  if (!form.password) {
    errors.password = t('login.passwordError')
    return false
  }

  // 长度验证
  if (form.password.length < 6) {
    errors.password = t('login.passwordLengthError')
    return false
  }

  return true
}

/**
 * 处理表单提交
 * @description 验证表单数据并调用登录 API
 * @async
 * @throws {Error} 登录失败时抛出错误
 * @process
 * 1. 验证所有必填字段
 * 2. 设置加载状态
 * 3. 调用认证 store 的登录方法
 * 4. 登录成功后跳转到目标页面
 * 5. 处理登录错误并显示用户友好的错误消息
 */
async function onSubmit() {
  // 验证所有字段，任一字段验证失败则停止提交
  if (!validateAccount() || !validatePassword()) return

  try {
    // 设置加载状态，显示加载指示器
    loading.value = true

    // 调用认证 store 执行登录操作
    await authStore.login(form)

    // 登录成功，获取重定向地址（如果有）或跳转到主页面
    const redirect = (route.query.redirect as string) || '/dashboard'
    router.push(redirect)
  } catch (e) {
    // 处理登录错误，显示用户友好的错误消息
    errors.password = e instanceof Error ? e.message : t('login.loginFailed')
  } finally {
    // 无论成功失败，都重置加载状态
    loading.value = false
  }
}
</script>

<style scoped>
/**
 * 登录页面样式模块
 * @description 定义登录页面的视觉样式和响应式布局
 * @features
 * - 墓碑主题配色方案（灰色系）
 * - 响应式设计，适配移动端和桌面端
 * - 自定义表单控件样式
 * - 平滑的过渡动画效果
 */

/**
 * 页面布局样式
 * @description 设置登录页面的整体布局和背景
 */
/* .login-page removed as it is now a modal */

/**
 * 登录卡片样式
 * @description 主要的登录表单容器，包含阴影和圆角
 */
.login-card {
  width: 100%; /* 响应式宽度 */
  max-width: 440px; /* 最大宽度限制，保证可读性 */
  position: relative; /* 相对定位，确保层级 */
  z-index: 1; /* 确保卡片在装饰元素之上 */
}

/**
 * 标题和副标题样式
 * @description 页面标题的字体大小、颜色和间距
 */
.title {
  margin: 0 0 var(--space-2); /* 底部间距，与副标题分离 */
  font-size: var(--font-size-2xl); /* 大字体标题 */
  font-weight: 600; /* 中等粗细 */
  color: var(--text-primary); /* 主要文字颜色 */
}

.subtitle {
  margin: 0; /* 重置默认边距 */
  font-size: var(--font-size-base); /* 标准字体大小 */
  color: var(--text-secondary); /* 次要文字颜色，降低视觉权重 */
}

/**
 * 密码字段标签样式
 * @description 包含忘记密码链接的布局和对齐
 */
.password-label {
  display: flex; /* 使用 Flexbox 布局 */
  justify-content: space-between; /* 两端对齐：标签在左，链接在右 */
  align-items: center; /* 垂直居中对齐 */
}

/**
 * 链接样式
 * @description 忘记密码链接的样式和交互效果
 */
.link-muted {
  font-size: var(--font-size-sm); /* 小字体 */
  color: var(--text-muted); /* 弱化的文字颜色 */
  text-decoration: none; /* 移除下划线 */
  transition: color var(--transition-fast); /* 平滑的颜色过渡 */
}

.link-muted.is-disabled {
  pointer-events: none;
  opacity: 0.6;
}

.link-muted:hover {
  color: var(--accent-ochre); /* 悬停时使用主题色 */
  text-decoration: underline; /* 悬停时显示下划线 */
}

/**
 * 密码输入框容器
 * @description 为密码可见性切换按钮提供定位上下文
 */
.password-input {
  position: relative; /* 相对定位，用于内部按钮定位 */
}

/**
 * 密码可见性切换按钮
 * @description 切换密码显示/隐藏的交互按钮
 */
.password-toggle {
  position: absolute; /* 绝对定位，相对于密码输入框 */
  right: var(--space-3); /* 右侧对齐 */
  top: 50%; /* 垂直居中 */
  transform: translateY(-50%); /* 精确的垂直居中调整 */
  background: none; /* 透明背景 */
  border: none; /* 无边框 */
  color: var(--text-muted); /* 弱化的文字颜色 */
  cursor: pointer; /* 鼠标悬停显示手型 */
  padding: var(--space-1); /* 内边距，增大点击区域 */
  border-radius: var(--radius-sm); /* 小圆角 */
  transition: color var(--transition-fast); /* 平滑的颜色过渡 */
}

.password-toggle:hover {
  color: var(--text-secondary); /* 悬停时稍微加深颜色 */
}

/**
 * 复选框组样式
 * @description 记住我选项的容器间距
 */
.checkbox-group {
  margin-bottom: var(--space-5); /* 底部间距，与提交按钮分离 */
}

/**
 * 自定义复选框样式
 * @description 完全自定义的复选框控件，提供更好的视觉体验
 */
.checkbox-wrapper {
  display: flex; /* 使用 Flexbox 布局 */
  align-items: center; /* 垂直居中对齐 */
  gap: var(--space-2); /* 图标和文字之间的间距 */
  cursor: pointer; /* 鼠标悬停显示手型 */
  user-select: none; /* 防止文本被选中 */
}

.checkbox-icon {
  width: 18px; /* 图标宽度 */
  height: 18px; /* 图标高度 */
  border: 2px solid var(--border-medium); /* 边框颜色和粗细 */
  border-radius: var(--radius-sm); /* 小圆角 */
  background: var(--bg-card); /* 背景颜色 */
  transition:
    border-color var(--transition-fast),
    background-color var(--transition-fast); /* 平滑的过渡效果 */
}

/* 复选框选中状态 */
.checkbox-wrapper input:checked + .checkbox-icon {
  border-color: var(--accent-ochre); /* 选中时的边框颜色 */
  background-color: var(--bg-card); /* 选中时保持背景色 */
  /* 使用 URL 编码的 SVG，加粗线条，确保可见性 */
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%23b08d57' stroke-width='4' stroke-linecap='round' stroke-linejoin='round'%3E%3Cpolyline points='20 6 9 17 4 12'/%3E%3C/svg%3E");
  background-repeat: no-repeat; /* 不重复背景图片 */
  background-position: center; /* 背景图片居中 */
  background-size: 14px; /* 显式设置图标大小 */
}

.checkbox-label {
  font-size: var(--font-size-sm); /* 小字体 */
  color: var(--text-secondary); /* 次要文字颜色 */
}

/**
 * 工具类样式
 * @description 通用的工具类，用于快速设置样式
 */
.w-full {
  width: 100%; /* 占满容器宽度 */
}

/**
 * 分隔线样式
 * @description 视觉分隔线，用于分隔不同功能区域
 */
.divider {
  display: flex; /* 使用 Flexbox 布局 */
  align-items: center; /* 垂直居中对齐 */
  text-align: center; /* 文字居中 */
  margin: var(--space-6) 0; /* 上下间距 */
  font-size: var(--font-size-sm); /* 小字体 */
  color: var(--text-muted); /* 弱化的文字颜色 */
}

/* 分隔线的左右线条 */
.divider::before,
.divider::after {
  content: ''; /* 伪元素内容为空 */
  flex: 1; /* 平均分配剩余空间 */
  height: 1px; /* 线条高度 */
  background: var(--border-light); /* 线条颜色 */
}

.divider span {
  padding: 0 var(--space-3); /* 文字与线条的间距 */
}

/**
 * 替代操作区域
 * @description 提供其他功能入口的按钮组
 */
.alt-actions {
  display: flex; /* 使用 Flexbox 布局 */
  flex-direction: column; /* 垂直排列 */
  gap: var(--space-3); /* 按钮之间的间距 */
}

/**
 * 页脚文本样式
 * @description 页面底部的提示文字和链接
 */
.footer-text {
  margin: 0; /* 重置默认边距 */
  text-align: center; /* 文字居中 */
  font-size: var(--font-size-sm); /* 小字体 */
  color: var(--text-secondary); /* 次要文字颜色 */
}

/**
 * 主要链接样式
 * @description 重要的操作链接，如注册链接
 */
.link {
  color: var(--accent-ochre); /* 主题色 */
  text-decoration: none; /* 移除下划线 */
  font-weight: 500; /* 中等粗细 */
}

.link:hover {
  text-decoration: underline; /* 悬停时显示下划线 */
}

/**
 * 装饰元素
 * @description 背景装饰效果，增强视觉体验
 */
.decoration {
  position: absolute; /* 绝对定位，覆盖整个页面 */
  inset: 0; /* 占满所有边距 */
  background: radial-gradient(
    circle at 50% 30%,
    rgba(176, 141, 87, 0.08) 0%,
    transparent 40%
  ); /* 径向渐变背景 */
  pointer-events: none; /* 不响应鼠标事件 */
}

/**
 * 响应式设计
 * @description 移动设备上的样式调整
 */
@media (max-width: 640px) {
  .login-card {
    border-radius: 0; /* 移除圆角 */
    border-left: 0; /* 移除左边框 */
    border-right: 0; /* 移除右边框 */
  }
}

/**
 * Landing Page Styles
 */
.landing-page {
  width: 100%;
  min-height: 100vh;
  background-color: #fff;
  color: #333;
  font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
}

.landing-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  background: rgba(255, 255, 255, 0.95);
  z-index: 100;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.header-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 16px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo {
  font-size: 24px;
  font-weight: bold;
  color: #5d5642; /* Arbor branding colorish */
  margin: 0;
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.btn-lang {
  padding: 8px 16px;
  background-color: transparent;
  color: #5d5642;
  border: 1px solid #5d5642;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.btn-lang:hover {
  background-color: #5d5642;
  color: #fff;
}

.btn-login-nav {
  padding: 8px 24px;
  background-color: #5d5642;
  color: #fff;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s;
}

.btn-login-nav:hover {
  background-color: #4a4535;
}

/* Hero Section */
.hero-section {
  height: 80vh;
  min-height: 600px;
  background-size: cover;
  background-position: center;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center; /* Center horizontally if needed, but overlay is positioned */
}

.hero-overlay {
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  justify-content: flex-start; /* Align card to left */
}

.hero-content {
  background: #fff;
  padding: 48px;
  border-radius: 8px;
  max-width: 500px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.hero-subtitle {
  display: block;
  font-size: 12px;
  letter-spacing: 2px;
  text-transform: uppercase;
  color: #8b7355;
  margin-bottom: 16px;
  font-weight: 600;
}

.hero-title {
  font-size: 32px;
  line-height: 1.3;
  color: #2c3e50;
  margin: 0;
  font-family: serif; /* Use serif for that elegant look */
}

/* Content Section */
.content-section {
  padding: 80px 24px;
  background-color: #fff;
}

.content-container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 60px;
}

.text-col {
  flex: 1;
}

.section-title {
  font-size: 36px;
  font-family: serif;
  color: #2c3e50;
  margin-bottom: 24px;
}

.section-desc {
  font-size: 16px;
  line-height: 1.6;
  color: #666;
  margin-bottom: 32px;
}

.btn-more {
  padding: 12px 32px;
  background-color: #4a4a4a;
  color: #fff;
  border: none;
  border-radius: 30px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
}

.image-col {
  flex: 1;
}

.feature-img {
  width: 100%;
  border-radius: 8px;
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

@media (max-width: 768px) {
  .hero-content {
    padding: 24px;
    margin: 0 16px;
  }

  .hero-title {
    font-size: 24px;
  }

  .content-container {
    flex-direction: column;
    gap: 40px;
  }
}

/**
 * Modal Styles
 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.6);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px;
  backdrop-filter: blur(4px);
}

.modal-wrapper {
  position: relative;
  width: 100%;
  max-width: 440px;
}

.register-modal-wrapper {
  max-width: 600px;
}

.register-modal-card {
  background-color: #fff;
  box-shadow:
    0 20px 25px -5px rgba(0, 0, 0, 0.1),
    0 10px 10px -5px rgba(0, 0, 0, 0.04);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.modal-close {
  position: absolute;
  top: 16px;
  right: 16px;
  background: none;
  border: none;
  color: var(--text-muted);
  cursor: pointer;
  z-index: 10;
  padding: 4px;
  border-radius: 50%;
  transition:
    background-color 0.2s,
    color 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal-close:hover {
  background-color: rgba(0, 0, 0, 0.05);
  color: var(--text-primary);
}

/* Ensure login card has white background since it's now in an overlay */
.login-card {
  background-color: #fff;
  box-shadow:
    0 20px 25px -5px rgba(0, 0, 0, 0.1),
    0 10px 10px -5px rgba(0, 0, 0, 0.04);
  border-radius: var(--radius-lg);
  overflow: hidden; /* For decoration clipping if needed */
}

/* Modal Transitions */
.modal-enter-active,
.modal-leave-active {
  transition: opacity 0.3s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

.modal-enter-active .modal-wrapper,
.modal-leave-active .modal-wrapper {
  transition: transform 0.3s ease-out;
}

.modal-enter-from .modal-wrapper,
.modal-leave-to .modal-wrapper {
  transform: translateY(20px) scale(0.95);
}
</style>
