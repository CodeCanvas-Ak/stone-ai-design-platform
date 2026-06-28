<template>
  <div class="user-manager">
    <div class="page-header">
      <h1 class="page-title">{{ t('sales.user.title') }}</h1>
      <button class="btn btn-primary" @click="openAddModal">
        <span class="icon">+</span> {{ t('sales.user.add') }}
      </button>
    </div>

    <div v-if="error" class="error-banner">{{ error }}</div>

    <div class="card">
      <div v-if="loading" class="loading-state">{{ t('common.loading') }}</div>

      <div v-else class="table-container">
        <table class="data-table">
          <thead>
            <tr>
              <th>{{ t('sales.user.columns.id') }}</th>
              <th>{{ t('sales.user.columns.account') }}</th>
              <th>{{ t('sales.user.columns.contact') }}</th>
              <th>{{ t('sales.user.columns.registerTime') }}</th>
              <th>{{ t('sales.user.columns.action') }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in users" :key="user.id">
              <td>{{ user.id }}</td>
              <td>
                <div class="user-info">
                  <span class="username">{{ user.account }}</span>
                </div>
              </td>
              <td>
                <div class="contact-info">
                  <div v-if="user.phone">📱 {{ user.phone }}</div>
                  <div v-if="user.email">📧 {{ user.email }}</div>
                  <div v-if="!user.phone && !user.email" class="text-muted">{{ t('sales.user.noContact') }}</div>
                </div>
              </td>
              <td>{{ user.createTime }}</td>
              <td>
                <div class="action-buttons">
                  <button class="btn-link" @click="handleChat(user)">💬 {{ t('sales.user.actions.chat') }}</button>
                  <button class="btn-link text-danger" @click="handleRemove(user)">{{ t('sales.user.actions.remove') }}</button>
                </div>
              </td>
            </tr>
            <tr v-if="users.length === 0">
              <td colspan="5" class="text-center">{{ t('sales.user.empty') }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Add Existing User Modal -->
    <div v-if="showModal" class="modal-backdrop" @click.self="closeModal">
      <div class="modal-dialog">
        <div class="modal-header">
          <h3>{{ t('sales.user.modal.title') }}</h3>
          <button class="close-btn" @click="closeModal">&times;</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
             <label>{{ t('sales.user.modal.selectUser') }}</label>
             <div class="search-box">
               <input
                  v-model="searchQuery"
                  type="text"
                  class="form-input"
                  :placeholder="t('sales.user.modal.searchPlaceholder')"
                  @input="handleSearch"
               />
             </div>
             <div class="user-list-select" v-if="filteredCandidates.length > 0">
               <div
                 v-for="u in filteredCandidates"
                 :key="u.id"
                 class="user-select-item"
                 :class="{ active: selectedUserId === u.id }"
                 @click="selectedUserId = u.id"
               >
                 <div class="user-item-main">{{ u.account }}</div>
                 <div class="user-item-sub">
                    {{ u.phone || u.email || t('sales.user.noContact') }}
                 </div>
               </div>
             </div>
             <div v-else-if="searchQuery && !searching" class="empty-text">
               {{ t('sales.user.modal.noMatch') }}
             </div>
          </div>

          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="closeModal">{{ t('sales.user.modal.cancel') }}</button>
            <button type="button" class="btn btn-primary" :disabled="!selectedUserId || submitting" @click="submitAdd">
              {{ submitting ? t('sales.user.modal.submitting') : t('sales.user.modal.confirm') }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { toast } from 'vue3-toastify'
import { useI18n } from 'vue-i18n'
import { useAuthStore } from '@/stores/auth'
import { UserRole } from '@/types/role'
import { getUsers, type UserEntity } from '@/api/admin'
import { getUserBranchRoles, getBranchUserRoles, assignUserBranchRole, removeUserBranchRole } from '@/api/userBranchRole'
import { useRouter } from 'vue-router'

const { t } = useI18n()
const authStore = useAuthStore()
const router = useRouter()
const loading = ref(false)
const submitting = ref(false)
const searching = ref(false)
const error = ref('')
const users = ref<UserEntity[]>([])
const currentBranchIds = ref<string[]>([])

// Modal State
const showModal = ref(false)
const searchQuery = ref('')
const selectedUserId = ref<string>('')
const candidateUsers = ref<UserEntity[]>([])

// Filtered candidates for selection
const filteredCandidates = computed(() => {
  if (!searchQuery.value) return []
  const query = searchQuery.value.toLowerCase()
  return candidateUsers.value.filter(u =>
    u.account.toLowerCase().includes(query) ||
    u.phone?.includes(query) ||
    u.email?.toLowerCase().includes(query)
  )
})

onMounted(async () => {
  await loadBranchInfo()
  if (currentBranchIds.value.length > 0) {
    await loadUsers()
  }
})

async function loadBranchInfo() {
  if (!authStore.user?.userId) return

  try {
    const roles = await getUserBranchRoles(authStore.user.userId)
    // 查找销售员角色对应的所有分支
    const salesRoles = roles.filter(r => r.roleId === UserRole.SALESPERSON)
    if (salesRoles.length > 0) {
      currentBranchIds.value = salesRoles.map(r => r.branchId)
    } else {
      error.value = t('sales.user.messages.noBranch')
    }
  } catch (err) {
    console.error(err)
    error.value = t('sales.user.messages.branchInfoFailed')
  }
}

async function loadUsers() {
  if (currentBranchIds.value.length === 0) return
  loading.value = true
  try {
    // 1. 获取所有分支下的所有角色关联
    const promises = currentBranchIds.value.map(bid => getBranchUserRoles(bid))
    const results = await Promise.all(promises)
    const allBranchRoles = results.flat()

    // 2. 筛选出普通用户角色的关联
    const customerRoles = allBranchRoles.filter(r => r.roleId === UserRole.CUSTOMER)
    const customerIds = new Set(customerRoles.map(r => r.userId))

    // 3. 获取所有用户
    const allUsers = await getUsers()

    // 4. 分离出“已在当前陵园的用户”和“候选用户”
    users.value = allUsers.filter(u => customerIds.has(u.id))
      .sort((a, b) => new Date(b.createTime).getTime() - new Date(a.createTime).getTime())

    // 候选用户：必须是普通用户(CUSTOMER)，且不在当前陵园中
    // 注意：这里假设 backend getUsers() 返回了所有用户。如果用户量大，这会有性能问题，需要后端支持搜索。
    candidateUsers.value = allUsers.filter(u =>
      u.role === UserRole.CUSTOMER && !customerIds.has(u.id)
    )

  } catch (err) {
    console.error(err)
    toast.error(t('sales.user.messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

function openAddModal() {
  searchQuery.value = ''
  selectedUserId.value = ''
  showModal.value = true
}

function closeModal() {
  showModal.value = false
}

function handleSearch() {
  // Client-side filtering is handled by computed property
}

async function submitAdd() {
  if (currentBranchIds.value.length === 0 || !selectedUserId.value) return

  submitting.value = true
  try {
    // Add user to ALL branches managed by this salesperson
    const promises = currentBranchIds.value.map(bid => 
      assignUserBranchRole({
        userId: selectedUserId.value,
        branchId: bid,
        roleId: UserRole.CUSTOMER
      }).catch(err => {
        // Ignore "already exists" error (9001)
        if (err.code !== 9001 && err.response?.data?.code !== 9001) {
          console.warn(`Failed to add to branch ${bid}`, err)
          throw err
        }
      })
    )
    
    await Promise.all(promises)

    toast.success(t('sales.user.messages.addSuccess'))
    closeModal()
    loadUsers() // Reload to update lists
  } catch (err: any) {
    console.error(err)
    toast.error(err.message || t('sales.user.messages.addFailed'))
  } finally {
    submitting.value = false
  }
}

async function handleRemove(user: UserEntity) {
  if (currentBranchIds.value.length === 0) return
  if (!confirm(t('sales.user.messages.removeConfirm', { account: user.account }))) return;

  try {
    // Remove from ALL branches managed by this salesperson
    const promises = currentBranchIds.value.map(bid => 
      removeUserBranchRole(user.id, bid, UserRole.CUSTOMER).catch(err => {
         // Ignore "not found" error
         console.warn(`Failed to remove from branch ${bid}`, err)
      })
    )
    await Promise.all(promises)
    
    toast.success(t('sales.user.messages.removeSuccess'))
    loadUsers()
  } catch(err) {
    toast.error(t('sales.user.messages.removeFailed'))
  }
}

function handleChat(user: UserEntity) {
  router.push({
    path: '/message',
    query: { targetUserId: user.id }
  })
}
</script>

<style scoped>
.user-manager {
  padding: var(--space-6);
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-6);
}

.page-title {
  font-size: var(--font-size-2xl);
  font-weight: 600;
  color: var(--text-primary);
}

.card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
  overflow: hidden;
}

.table-container {
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: var(--space-4);
  text-align: left;
  border-bottom: 1px solid var(--border-light);
}

.data-table th {
  background-color: var(--bg-secondary);
  font-weight: 600;
  color: var(--text-secondary);
  font-size: var(--font-size-sm);
}

.data-table td {
  color: var(--text-primary);
}

.action-buttons {
  display: flex;
  gap: var(--space-4);
}

.user-info {
  display: flex;
  flex-direction: column;
}

.username {
  font-weight: 500;
}

.contact-info {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.text-muted {
  color: var(--text-tertiary);
}

.text-center {
  text-align: center;
}

.btn-link {
  background: none;
  border: none;
  color: var(--color-primary);
  cursor: pointer;
  padding: 0;
  font-size: var(--font-size-sm);
  margin-right: var(--space-3);
}

.btn-link:hover {
  text-decoration: underline;
}

.text-danger {
  color: #ef4444;
}

.error-banner {
  background-color: #fef2f2;
  border: 1px solid #fee2e2;
  color: #ef4444;
  padding: var(--space-4);
  border-radius: var(--radius-md);
  margin-bottom: var(--space-4);
}

/* Modal Styles */
.modal-backdrop {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-dialog {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  width: 100%;
  max-width: 500px;
  box-shadow: var(--shadow-lg);
  display: flex;
  flex-direction: column;
  max-height: 90vh;
}

.modal-header {
  padding: var(--space-4) var(--space-6);
  border-bottom: 1px solid var(--border-light);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  font-size: var(--font-size-lg);
  font-weight: 600;
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  color: var(--text-secondary);
  cursor: pointer;
}

.modal-body {
  padding: var(--space-6);
  overflow-y: auto;
}

.modal-footer {
  padding: var(--space-4) var(--space-6);
  border-top: 1px solid var(--border-light);
  display: flex;
  justify-content: flex-end;
  gap: var(--space-3);
}

.form-group {
  margin-bottom: var(--space-4);
}

.form-group label {
  display: block;
  margin-bottom: var(--space-2);
  font-weight: 500;
  color: var(--text-primary);
}

.form-input {
  width: 100%;
  padding: var(--space-2) var(--space-3);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  background-color: var(--bg-input);
  color: var(--text-primary);
  transition: border-color 0.2s;
}

.form-input:focus {
  outline: none;
  border-color: var(--color-primary);
  box-shadow: 0 0 0 2px var(--color-primary-light);
}

/* User Selection List */
.user-list-select {
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  max-height: 200px;
  overflow-y: auto;
  margin-top: var(--space-2);
}

.user-select-item {
  padding: var(--space-3);
  border-bottom: 1px solid var(--border-light);
  cursor: pointer;
  transition: background-color 0.2s;
}

.user-select-item:last-child {
  border-bottom: none;
}

.user-select-item:hover {
  background-color: var(--bg-secondary);
}

.user-select-item.active {
  background-color: var(--color-primary-light);
  border-left: 3px solid var(--color-primary);
}

.user-item-main {
  font-weight: 500;
}

.user-item-sub {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.empty-text {
  color: var(--text-secondary);
  text-align: center;
  padding: var(--space-4);
  font-size: var(--font-size-sm);
}
</style>