<template>
  <div class="branch-staff">
    <div class="page-header">
      <h1>{{ $t('branch.staff.title') }}</h1>
      <button class="btn btn-primary" @click="openAddModal">
        {{ $t('branch.staff.add') }}
      </button>
    </div>

    <!-- Staff List -->
    <div v-if="loading" class="loading-state">{{ $t('branch.info.loading') }}</div>
    <div v-else-if="staffList.length === 0" class="empty-state">
      {{ $t('branch.staff.noStaff') }}
    </div>
    <div v-else class="staff-table-container">
      <table class="staff-table">
        <thead>
          <tr>
            <th>{{ $t('branch.staff.name') }}</th>
            <th>{{ $t('branch.staff.account') }}</th>
            <th>{{ $t('branch.staff.actionsHeader') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="staff in staffList" :key="staff.id">
            <td>{{ staff.account }}</td>
            <td>{{ staff.account }}</td>
            <td>
              <button class="btn btn-danger btn-sm" @click="handleRemove(staff)">
                {{ $t('branch.staff.remove') }}
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Add Staff Modal -->
    <div v-if="showAddModal" class="modal-backdrop" @click.self="closeAddModal">
      <div class="modal-dialog">
        <div class="modal-header">
          <h3>{{ $t('branch.staff.addTitle') }}</h3>
          <button class="close-btn" @click="closeAddModal">&times;</button>
        </div>
        <div class="modal-body">
          <div class="form-row">
            <input
              v-model="searchQuery"
              class="form-control search-input"
              :placeholder="$t('common.search')"
            />
          </div>
          <div v-if="loadingUsers" class="loading-state">{{ $t('branch.info.loading') }}</div>
          <div v-else class="user-list">
             <div
               v-for="user in filteredUsers"
               :key="user.id"
               class="user-item"
               :class="{ selected: selectedUserId === user.id }"
               @click="selectedUserId = user.id"
             >
               <div class="user-info">
                 <span class="user-name">{{ user.account }}</span>
                 <span class="user-role-badge">{{ $t('branch.staff.roles.sales') }}</span>
               </div>
               <div class="selection-mark" v-if="selectedUserId === user.id">✓</div>
             </div>
             <div v-if="filteredUsers.length === 0" class="empty-text">
               {{ $t('branch.staff.noUsersFound') }}
             </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="closeAddModal">{{ $t('branch.info.close') }}</button>
          <button class="btn btn-primary" @click="handleAdd" :disabled="!selectedUserId || adding">
            {{ adding ? $t('branch.info.saving') : $t('branch.staff.confirmAdd') }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { toast } from 'vue3-toastify'
import { useI18n } from 'vue-i18n'
import { getBranchSalespersons, addBranchSalesperson, removeBranchSalesperson, type SalespersonVO } from '@/api/branch-admin'
import { getSalespersonsApi, type UserVO } from '@/api/user'

const { t } = useI18n()
const loading = ref(false)
const staffList = ref<SalespersonVO[]>([])

// Add Modal State
const showAddModal = ref(false)
const users = ref<UserVO[]>([])
const loadingUsers = ref(false)
const selectedUserId = ref<string>('')
const adding = ref(false)
const searchQuery = ref('')

onMounted(() => {
  loadStaff()
})

async function loadStaff() {
  loading.value = true
  try {
    staffList.value = await getBranchSalespersons()
  } catch (error) {
    console.error(error)
    toast.error(t('branch.staff.messages.loadFail'))
  } finally {
    loading.value = false
  }
}

async function handleRemove(staff: SalespersonVO) {
  if (!confirm(t('branch.staff.messages.removeConfirm', { name: staff.account }))) return
  try {
    await removeBranchSalesperson(staff.id)
    toast.success(t('branch.staff.messages.removeSuccess'))
    loadStaff()
  } catch (error) {
    console.error(error)
    toast.error(t('branch.staff.messages.removeFail'))
  }
}

async function openAddModal() {
  showAddModal.value = true
  selectedUserId.value = ''
  searchQuery.value = ''
  loadingUsers.value = true
  try {
    // Get all salespersons in the system
    const allSalespersons = await getSalespersonsApi()

    // Filter out those already in the branch
    const existingIds = new Set(staffList.value.map(s => s.id))
    users.value = allSalespersons.filter(u => !existingIds.has(u.id))
  } catch (error) {
    console.error(error)
    toast.error(t('branch.staff.messages.loadUsersFail'))
  } finally {
    loadingUsers.value = false
  }
}

const filteredUsers = computed(() => {
  if (!searchQuery.value) return users.value
  const q = searchQuery.value.toLowerCase()
  return users.value.filter(u => u.account.toLowerCase().includes(q))
})

function closeAddModal() {
  showAddModal.value = false
}

async function handleAdd() {
  if (!selectedUserId.value) return
  adding.value = true
  try {
    await addBranchSalesperson(selectedUserId.value)
    toast.success(t('branch.staff.messages.addSuccess'))
    closeAddModal()
    loadStaff()
  } catch (error) {
    console.error(error)
    toast.error(t('branch.staff.messages.addFail'))
  } finally {
    adding.value = false
  }
}
</script>

<style scoped>
.branch-staff {
  max-width: 1000px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-6);
}

.page-header h1 {
  font-size: var(--font-size-2xl);
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.staff-table-container {
  background: white;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
  overflow: hidden;
}

.staff-table {
  width: 100%;
  border-collapse: collapse;
}

.staff-table th,
.staff-table td {
  padding: var(--space-4);
  text-align: left;
  border-bottom: 1px solid var(--border-color);
}

.staff-table th {
  background-color: var(--bg-secondary);
  font-weight: 600;
  color: var(--text-secondary);
}

.staff-table tr:last-child td {
  border-bottom: none;
}

.loading-state,
.empty-state {
  text-align: center;
  padding: var(--space-8);
  color: var(--text-secondary);
  background: white;
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-color);
}

/* Modal Styles */
.modal-backdrop {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-dialog {
  background: white;
  border-radius: 8px;
  width: 90%;
  max-width: 500px;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
}

.modal-header {
  padding: 16px;
  border-bottom: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-body {
  padding: 16px;
  overflow-y: auto;
  flex: 1;
}

.modal-footer {
  padding: 16px;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
}

.form-row {
  margin-bottom: 12px;
}

.search-input {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  outline: none;
}

.user-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.user-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px;
  border: 1px solid #eee;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
}

.user-item:hover {
  background-color: #f9f9f9;
}

.user-item.selected {
  border-color: var(--primary-color);
  background-color: var(--primary-color-light);
}

.user-role-badge {
  font-size: 12px;
  background: #eee;
  padding: 2px 6px;
  border-radius: 4px;
  margin-left: 8px;
  color: #666;
}

.empty-text {
  text-align: center;
  color: #999;
  padding: 16px;
}
</style>
