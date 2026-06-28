/**
 * 应用入口文件
 * @description Vue 3 应用的启动文件，负责初始化核心插件和挂载应用
 * @features
 * - 创建 Vue 应用实例
 * - 注册 Pinia 状态管理
 * - 注册 Vue Router 路由
 * - 引入全局样式
 * - 挂载到 DOM
 */

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import Vue3Toastify, { toast } from 'vue3-toastify'
import router from './router'
import i18n from '@/i18n'
import App from './App.vue'
import 'vue3-toastify/dist/index.css'
import '@/styles/global.css'

/**
 * 创建 Vue 应用实例
 * @description 使用 createApp 函数创建新的 Vue 应用实例
 */
const app = createApp(App)

/**
 * 注册 Pinia 状态管理
 * @description Pinia 是 Vue 的官方状态管理库，提供响应式的状态管理
 */
app.use(createPinia())

/**
 * 注册 Vue Router 路由
 * @description 启用单页应用的路由功能，支持页面间的无刷新切换
 */
app.use(router)

/**
 * 注册 i18n 国际化插件
 */
app.use(i18n)

/**
 * 注册 Toast 通知插件
 * @description 提供全局的通知消息功能
 */
app.use(Vue3Toastify, {
  autoClose: 3000,
  position: 'top-right',
  theme: 'colored'
})

app.config.errorHandler = (err) => {
  console.error(err)
  if (!import.meta.env.DEV) {
    toast.error('页面发生错误，请刷新重试')
  }
}

window.addEventListener('unhandledrejection', (event) => {
  console.error(event.reason)
  if (!import.meta.env.DEV) {
    toast.error('请求或脚本发生异常，请稍后重试')
  }
})

/**
 * 挂载应用
 * @description 将 Vue 应用挂载到 index.html 中的 #app 元素上
 */
app.mount('#app')
