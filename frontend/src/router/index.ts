import { createRouter, createWebHistory } from "vue-router";
import type { RouteRecordRaw } from "vue-router";
import { useAuthStore } from "@/stores/auth";
import { toast } from "vue3-toastify";
import { UserRole } from "@/types/role";
import { LoggerService } from "@/utils/logger";
import i18n from "@/i18n";

const routes: RouteRecordRaw[] = [
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/auth/AppLogin.vue"),
    meta: { public: true, hideHeader: true }, // 不需要登录且隐藏顶部导航
  },

  {
    path: "/register",
    name: "Register",
    component: () => import("@/views/auth/AppRegister.vue"),
    meta: { public: true, hideHeader: true },
  },

  {
    path: "/forgot-password",
    name: "ForgotPassword",
    component: () => import("@/views/auth/AppForgotPassword.vue"),
    meta: { public: true, hideHeader: true },
  },

  {
    path: "/",
    redirect: "/dashboard",
  },

  // 主页面路由
  {
    path: "/dashboard",
    name: "Dashboard",
    component: () => import("@/views/MainDashboard.vue"),
    meta: { title: "router.titles.dashboard" }
  },

  // 订单管理路由
  {
    path: "/orders",
    name: "OrderList",
    component: () => import("@/views/order/OrderListPage.vue"),
    meta: { title: "router.titles.orderList" }
  },
  {
    path: "/orders/:id",
    name: "OrderDetail",
    component: () => import("@/views/order/OrderDetailPage.vue"),
    meta: { title: "router.titles.orderDetail" }
  },

  // 消息中心路由
  {
    path: "/message",
    name: "MessageCenter",
    component: () => import("@/views/message/MessageCenter.vue"),
    meta: { title: "router.titles.messageCenter" },
  },

  // 设计页面路由
  {
    path: "/design",
    name: "Design",
    component: () => import("@/views/design/DesignPage.vue"),
    meta: { hideHeader: true }, // 隐藏顶部导航，提供全屏体验
  },

  // 管理后台路由
  {
    path: "/admin",
    component: () => import("@/views/admin/AdminLayout.vue"),
    meta: { roles: [UserRole.ADMIN, UserRole.SUPERADMIN] },
    children: [
      {
        path: "",
        name: "AdminRedirect",
        // 动态重定向：如果是超级管理员，跳转到验证码管理；否则跳转到模板管理
        redirect: to => {
          const authStore = useAuthStore()
          if (authStore.isSuperAdmin) {
            return "/admin/verify"
          }
          return "/admin/templates"
        }
      },
      {
        path: "templates",
        name: "AdminTemplates",
        component: () => import("@/views/admin/TemplateManager.vue"),
        meta: { title: "router.titles.templates", roles: [UserRole.ADMIN, UserRole.SUPERADMIN] }
      },
      {
        path: "users",
        name: "AdminUsers",
        component: () => import("@/views/admin/UserManager.vue"),
        meta: { title: "router.titles.users", roles: [UserRole.ADMIN, UserRole.SUPERADMIN] }
      },
      {
        path: "branches",
        name: "AdminBranches",
        component: () => import("@/views/admin/BranchManager.vue"),
        meta: { title: "router.titles.adminBranches", roles: [UserRole.ADMIN, UserRole.SUPERADMIN] }
      },
      {
        path: "verify",
        name: "AdminVerify",
        component: () => import("@/views/admin/VerificationCodeManager.vue"),
        meta: { title: "router.titles.verify", roles: [UserRole.SUPERADMIN] }
      },
      {
        path: "logs",
        name: "AdminLogs",
        component: () => import("@/views/admin/LogViewer.vue"),
        meta: { title: "router.titles.logs", roles: [UserRole.ADMIN, UserRole.SUPERADMIN] }
      }
    ]
  },

  // 销售员路由
  {
    path: "/sales",
    component: () => import("@/views/admin/AdminLayout.vue"), // 复用 AdminLayout
    meta: { roles: [UserRole.SALESPERSON] },
    children: [
      {
        path: "",
        redirect: "/sales/users"
      },
      {
        path: "users",
        name: "SalesUsers",
        component: () => import("@/views/sales/SalesUserManage.vue"),
        meta: { title: "router.titles.salesUsers" }
      }
    ]
  },
  {
    path: "/branch-admin",
    component: () => import("@/views/branch/BranchLayout.vue"),
    meta: { title: "router.titles.adminBranches", branchAdmin: true },
    children: [
      {
        path: "",
        redirect: "/branch-admin/info"
      },
      {
        path: "info",
        name: "BranchInfo",
        component: () => import("@/views/branch/BranchInfo.vue"),
        meta: { title: "router.titles.branchInfo" }
      },
      {
        path: "staff",
        name: "BranchStaff",
        component: () => import("@/views/branch/BranchStaff.vue"),
        meta: { title: "router.titles.branchStaff" }
      },
      {
        path: "patterns",
        name: "BranchPatterns",
        component: () => import("@/views/branch/BranchPatterns.vue"),
        meta: { title: "router.titles.branchPatterns" }
      }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

// 路由守卫：未登录禁止访问受保护页面
router.beforeEach(async (to, from, next) => {
  // 获取认证状态存储实例
  const authStore = useAuthStore();

  /**
   * 公共页面白名单检查
   * @description 如果目标路由标记为公共页面，直接放行
   */
  if (to.meta.public) {
    return next();
  }

  // 限制客户直接访问创建订单页面
  if (to.name === 'OrderDetail' && to.params.id === 'create' && authStore.isCustomer && !to.query.designId) {
    console.warn('[RouterGuard] Blocking access to OrderDetail create without designId');
    toast.warn(i18n.global.t('order.messages.createWithoutDesign'));
    return next('/design');
  }

  console.log('[Router] Navigating to:', to.fullPath);

  /**
   * 登录状态检查
   * @description 如果用户未登录，重定向到登录页面并保存原始路径
   */
  if (!authStore.isLoggedIn) {
    return next({ path: "/login", query: { redirect: to.fullPath } });
  }

  /**
   * 角色权限控制
   * @description 检查用户角色是否有权限访问目标路由
   * @todo 实现403错误页面
   */
  // 简单的角色权限控制
  if (to.meta.roles && authStore.user) {
    const roles = to.meta.roles as number[];
    console.log('[Router] Checking permissions:', {
      requiredRoles: roles,
      userRole: authStore.user.role,
      hasPermission: roles.includes(authStore.user.role)
    });

    if (!roles.includes(authStore.user.role)) {
      console.warn('[Router] Permission denied. Redirecting to home.');
      // 可以跳到 403 页面
      return next("/"); // 临时跳首页
    }
  }

  if (to.meta.branchAdmin) {
    if (authStore.user?.role === UserRole.BRANCH_ADMIN) {
      return next()
    }
    try {
      const { getUserBranchRolesApi } = await import("@/api/user-branch")
      const roles = await getUserBranchRolesApi(authStore.user!.userId)
      const ok = roles.some(r => r.roleId === UserRole.BRANCH_ADMIN)
      if (!ok) return next("/")
    } catch {
      return next("/")
    }
  }

  // 所有检查通过，继续路由导航
  next();
});

// 路由切换后滚动到顶部，避免页面被固定头部遮挡的观感问题
router.afterEach((to, from) => {
  try { window.scrollTo({ top: 0, behavior: 'instant' as any }); } catch { window.scrollTo(0, 0); }

  if (to.meta.title) {
    const titleKey = to.meta.title as string
    const title = i18n.global.t(titleKey)
    document.title = `${title} - ${i18n.global.t('common.brand')}`
  }

  // 记录路由访问日志
  if (to.name) {
    LoggerService.info('Router', 'Navigation', `Visited page: ${String(to.meta.title || to.name)} (${to.path})`);
  }
});

router.onError((error) => {
  const message = error instanceof Error ? error.message : String(error)
  LoggerService.error('Router', 'Error', message)
  toast.error(i18n.global.t('common.fatalErrorToast'))

  if (
    /Loading chunk \d+ failed|ChunkLoadError|Failed to fetch dynamically imported module|Importing a module script failed/i.test(
      message,
    )
  ) {
    setTimeout(() => window.location.reload(), 500)
  }
})

export default router;
