<template>
  <div class="main-dashboard">
    <div class="split-layout">
      <!-- Left Side: Landscape Image -->
      <div class="image-section">
        <img src="@/assets/arbor/landscape.jpg" alt="Memorial Landscape" class="feature-image" />
      </div>

      <!-- Right Side: Welcome Text -->
      <div class="text-section">
        <div class="content-wrapper">
          <h2 class="welcome-label">
            {{ $t('common.welcome').toUpperCase() }}
            <br />
            {{ $t('common.brand').toUpperCase() }}
          </h2>

          <div class="description">
            <p>{{ $t('dashboard.welcome.p1') }}</p>
            <p>{{ $t('dashboard.welcome.p2') }}</p>
            <p>{{ $t('dashboard.welcome.p3') }}</p>
          </div>

          <div class="actions">
            <router-link v-if="shouldShowDesign" to="/design" class="btn-text"
              >{{ $t('menu.design') }} &rarr;</router-link
            >
            <router-link v-if="shouldShowOrders" to="/orders" class="btn-text"
              >{{ $t('menu.orders') }} &rarr;</router-link
            >

            <!-- Admin Dashboard -->
            <router-link
              v-if="authStore.isAdmin || authStore.isSuperAdmin"
              to="/admin"
              class="btn-text"
              >{{ $t('menu.admin') }} &rarr;</router-link
            >

            <!-- Sales Dashboard -->
            <router-link v-if="authStore.isSalesperson" to="/sales" class="btn-text"
              >{{ $t('menu.sales') }} &rarr;</router-link
            >

            <!-- Branch Admin Dashboard -->
            <router-link v-if="isBranchAdmin" to="/branch-admin" class="btn-text"
              >{{ $t('menu.branchAdmin') }} &rarr;</router-link
            >

            <!-- Message Center (For everyone) -->
            <router-link to="/message" class="btn-text"
              >{{ $t('menu.message') }} &rarr;</router-link
            >
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
// MainDashboard - Welcome Page
import { computed } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { UserRole } from '@/types/role'

const authStore = useAuthStore()

const shouldShowDesign = computed(() => {
  if (!authStore.user) return false
  const role = authStore.user.role
  return role !== UserRole.SUPERADMIN && role !== UserRole.BRANCH_ADMIN
})

const shouldShowOrders = computed(() => {
  if (!authStore.user) return false
  const role = authStore.user.role
  return role !== UserRole.SUPERADMIN && role !== UserRole.BRANCH_ADMIN
})

const isBranchAdmin = computed(() => {
  return authStore.user?.role === UserRole.BRANCH_ADMIN
})
</script>

<style scoped>
.main-dashboard {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  min-height: 100vh;
  background-color: var(--arbor-sage-300); /* Arbor Sage Green */
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  padding-top: calc(var(--header-height) + 40px); /* Account for fixed header + spacing */
  z-index: 0;
}

.split-layout {
  display: flex;
  width: 100%;
  max-width: 1400px;
  background: transparent;
  gap: 60px;
  align-items: center;
}

.image-section {
  flex: 1;
  overflow: hidden;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-xl);
}

.feature-image {
  width: 100%;
  height: auto;
  display: block;
  object-fit: cover;
  min-height: 400px;
}

.text-section {
  flex: 1;
  color: var(--text-primary);
  padding: 20px;
}

.content-wrapper {
  max-width: 500px;
}

.welcome-label {
  font-family: var(--font-serif);
  font-size: 2rem;
  letter-spacing: 0.1em;
  color: var(--text-primary);
  margin-bottom: 32px;
  font-weight: normal;
  border-bottom: 1px solid rgba(0, 0, 0, 0.1);
  padding-bottom: 20px;
  display: inline-block;
}

.description p {
  font-family: var(--font-sans);
  font-size: 1.125rem;
  line-height: 1.8;
  color: var(--text-primary);
  margin-bottom: 24px;
  text-align: justify;
}

.actions {
  margin-top: 32px;
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.btn-text {
  display: inline-block;
  font-weight: 600;
  color: var(--text-primary);
  text-decoration: none;
  border-bottom: 2px solid var(--text-primary);
  padding-bottom: 4px;
  transition: all 0.3s ease;
  font-size: 1.1rem;
  background: transparent;
}

.btn-text:hover {
  color: var(--arbor-forest-700);
  border-color: var(--arbor-forest-700);
  transform: translateX(5px);
}

@media (max-width: 968px) {
  .split-layout {
    flex-direction: column;
    gap: 32px;
  }

  .text-section {
    text-align: center;
  }

  .content-wrapper {
    margin: 0 auto;
  }

  .welcome-label {
    margin-bottom: 24px;
  }
}
</style>
