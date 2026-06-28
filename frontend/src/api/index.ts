import axios from "axios";
import { useAuthStore } from "@/stores/auth";
import router from "@/router";
import i18n from "@/i18n";

/**
 * 通用 API 响应数据结构接口
 * @description 统一定义后端 API 响应的数据格式，包含状态码、消息和数据
 * @template T - 响应数据的类型
 */
export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
}

/**
 * Axios 实例配置
 * @description 创建经过自定义配置的 axios 实例，用于所有 API 请求
 */
const instance = axios.create({
  /** 基础 URL：根据实际部署环境进行配置 */
  baseURL: import.meta.env.VITE_API_BASE || "/tombstone/api",
  /** 请求超时时间：10 秒，防止请求长时间挂起 */
  timeout: 10000,
  /**
   * 自定义响应转换
   * @description 处理后端 Long 类型 ID 精度丢失问题
   */
  transformResponse: (data: any) => {
    if (typeof data === 'string') {
      try {
        // 1. 匹配 "id": 123... 形式
        let newData = data.replace(/"id":\s*(\d{16,})/g, '"id":"$1"');
        // 2. 匹配 "data": 123... 形式 (用于直接返回 ID 的接口)
        newData = newData.replace(/"data":\s*(\d{16,})/g, '"data":"$1"');
        
        return JSON.parse(newData);
      } catch (e) {
        // 解析失败或非 JSON 数据，尝试直接解析原始数据或返回原数据
        try {
          return JSON.parse(data);
        } catch (ignore) {
          return data;
        }
      }
    }
    return data;
  },
});

/**
 * 请求拦截器：自动添加认证令牌
 * @description 在发送请求前自动从 auth store 获取 token 并添加到请求头
 * @note 需要用户已登录且 token 存在才会添加 Authorization 头
 */
instance.interceptors.request.use(
  (config) => {
    // 从认证 store 获取当前用户的 token
    const authStore = useAuthStore();

    // 如果存在 token，则添加到请求头的 Authorization 字段
    if (authStore.token) {
      config.headers = config.headers || {};
      config.headers.Authorization = `Bearer ${authStore.token}`;
    }

    // 添加 X-User-Id 头，供部分后端接口使用
    if (authStore.user?.userId) {
      config.headers = config.headers || {};
      config.headers['X-User-Id'] = authStore.user.userId;
    }

    // 添加 Accept-Language 头，实现后端提示信息的国际化
    const locale = i18n.global.locale.value;
    if (locale) {
      config.headers = config.headers || {};
      config.headers['Accept-Language'] = locale;
    }

    return config;
  },
  (error) => Promise.reject(error)
);

/**
 * 响应拦截器：统一错误处理
 * @description 对后端返回的错误信息进行统一处理和格式化
 * @note 优先使用后端返回的错误消息，如果没有则使用默认错误信息
 */
instance.interceptors.response.use(
  // 成功响应直接返回，不做额外处理
  (response) => response,

  // 错误响应处理
  (error) => {
    // 提取后端返回的错误消息
    const backendMsg: string | undefined = error?.response?.data?.message;

    // 如果后端提供了错误消息，则替换默认的错误信息
    if (backendMsg) {
      error.message = backendMsg;
    }

    // 处理 401 未授权错误
    if (error.response?.status === 401) {
      const authStore = useAuthStore();
      authStore.logout();
      
      // 只有当不在登录页时才跳转，避免登录失败时刷新页面导致提示消失
      if (router.currentRoute.value.path !== '/login') {
        router.push('/login');
      }
    }

    return Promise.reject(error);
  }
);

export default instance;
