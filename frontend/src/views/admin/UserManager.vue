<template>
  <div class="user-manager">
    <div class="page-header">
      <h1 class="page-title">{{ t('admin.user.title') }}</h1>
      <!-- Remove create user button as per requirement -->
    </div>

    <div class="card">
      <div v-if="loading" class="loading-state">{{ t('admin.user.messages.loading') }}</div>

      <div v-else class="table-container">
        <div class="table-scroll">
          <table class="data-table">
            <thead>
              <tr>
                <th>{{ t('admin.user.columns.id') }}</th>
                <th>{{ t('admin.user.columns.account') }}</th>
                <th>{{ t('admin.user.columns.contact') }}</th>
                <th>{{ t('admin.user.columns.role') }}</th>
                <th>{{ t('admin.user.columns.registerTime') }}</th>
                <th>{{ t('admin.user.columns.lastUpdate') }}</th>
                <th>{{ t('admin.user.columns.action') }}</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="user in paginatedUsers" :key="user.id">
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
                    <div v-if="!user.phone && !user.email" class="text-muted">-</div>
                  </div>
                </td>
                <td>
                  <span class="role-badge" :class="getRoleClass(user.role)">
                    {{ getRoleLabel(user.role) }}
                  </span>
                </td>
                <td>{{ user.createTime }}</td>
                <td>{{ user.updateTime || '-' }}</td>
                <td>
                  <button class="btn-link" @click="openBranchRoleModal(user)">{{ t('admin.user.actions.branchRoles') }}</button>
                  <button class="btn-link" @click="openEditModal(user)">{{ t('admin.user.actions.edit') }}</button>
                  <button class="btn-link text-danger" @click="handleDelete(user)">{{ t('admin.user.actions.delete') }}</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Pagination -->
        <div class="pagination-controls" v-if="totalPages > 1">
          <button class="btn btn-sm btn-secondary" :disabled="currentPage === 1" @click="currentPage--">
            &lt;
          </button>
          <span class="page-info">{{ currentPage }} / {{ totalPages }}</span>
          <button class="btn btn-sm btn-secondary" :disabled="currentPage === totalPages" @click="currentPage++">
            &gt;
          </button>
        </div>
      </div>
    </div>

    <!-- User Branch Roles Modal -->
    <div v-if="showBranchRoleModal" class="modal-backdrop" @click.self="closeBranchRoleModal">
      <div class="modal-dialog">
        <div class="modal-header">
          <h3>{{ t('admin.user.modal.branchRolesTitle', { account: editingUser?.account }) }}</h3>
          <button class="close-btn" @click="closeBranchRoleModal">&times;</button>
        </div>
        <div class="modal-body">
          <!-- Add Branch Role Form -->
          <div class="add-role-section" style="margin-bottom: 20px; padding-bottom: 20px; border-bottom: 1px solid var(--border-color);">
            <h4 style="margin-top: 0; margin-bottom: 12px; font-size: 14px;">{{ t('admin.user.modal.addBranchRole') }}</h4>
            <div style="display: flex; gap: 8px;">
              <select v-model="newBranchRole.branchId" class="form-control" style="flex: 1;">
                <option value="">{{ t('admin.user.modal.selectBranch') }}</option>
                <option v-for="branch in branches" :key="branch.id" :value="branch.id">
                  {{ branch.name }}
                </option>
              </select>
              <select v-model="newBranchRole.roleId" class="form-control" style="width: 120px;">
                <option v-for="opt in roleOptions" :key="opt.value" :value="opt.value">
                  {{ opt.label }}
                </option>
              </select>
              <button class="btn btn-primary" @click="handleAddBranchRole" :disabled="!newBranchRole.branchId || addingRole">
                {{ addingRole ? '...' : t('common.add') }}
              </button>
            </div>
          </div>

          <div v-if="loadingBranchRoles" class="loading-state">{{ t('admin.user.messages.loading') }}</div>
          <div v-else>
            <table class="data-table" v-if="currentUserBranchRoles.length > 0">
              <thead>
                <tr>
                  <th>{{ t('admin.user.modal.branch') }}</th>
                  <th>{{ t('admin.user.modal.role') }}</th>
                  <th style="width: 80px;">{{ t('admin.user.columns.action') }}</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="role in currentUserBranchRoles" :key="role.id">
                  <td>{{ getBranchName(role.branchId) }}</td>
                  <td>{{ getRoleLabel(role.roleId) }}</td>
                  <td>
                    <button class="btn-link text-danger" @click="handleRemoveBranchRole(role)">
                      {{ t('common.remove') }}
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
            <div v-else class="empty-text">{{ t('admin.user.modal.branchRolesEmpty') }}</div>
          </div>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-secondary" @click="closeBranchRoleModal">{{ t('common.confirm') }}</button>
        </div>
      </div>
    </div>

    <!-- Edit/Create User Modal -->
    <div v-if="showModal" class="modal-backdrop" @click.self="closeModal">
      <div class="modal-dialog">
        <div class="modal-header">
          <h3>{{ modalTitle }}</h3>
          <button class="close-btn" @click="closeModal">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="submitForm">
            <div class="form-group">
              <label class="form-label">{{ t('admin.user.modal.account') }}</label>
              <input
                v-model="form.account"
                class="form-control"
                :disabled="modalMode === 'edit'"
                :placeholder="modalMode === 'create' ? t('admin.user.modal.accountPlaceholder') : ''"
              />
              <p v-if="modalMode === 'edit'" class="form-hint">{{ t('admin.user.modal.accountHint') }}</p>
            </div>

            <div v-if="modalMode === 'create'" class="form-group">
              <label class="form-label">{{ t('admin.user.modal.password') }}</label>
              <input
                v-model="form.password"
                class="form-control"
                type="password"
                :placeholder="t('admin.user.modal.passwordPlaceholder')"
              />
            </div>

            <div class="form-group">
              <label class="form-label">{{ t('admin.user.modal.phone') }}</label>
              <input v-model="form.phone" class="form-control" :placeholder="t('admin.user.modal.phonePlaceholder')" />
            </div>

            <div class="form-group">
              <label class="form-label">{{ t('admin.user.modal.email') }}</label>
              <input v-model="form.email" class="form-control" type="email" :placeholder="t('admin.user.modal.emailPlaceholder')" />
            </div>

            <div class="form-group">
              <label class="form-label">{{ t('admin.user.modal.role') }}</label>
              <select v-model="form.role" class="form-control">
                <option v-for="opt in modalRoleOptions" :key="opt.value" :value="opt.value">
                  {{ opt.label }}
                </option>
              </select>
            </div>

            <div class="modal-footer">
              <button type="button" class="btn btn-secondary" @click="closeModal">{{ t('common.cancel') }}</button>
              <button type="submit" class="btn btn-primary" :disabled="submitting">
                {{ submitting ? t('admin.user.messages.saving') : t('common.confirm') }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive, computed } from 'vue';
import { getUsers, updateUser, createUser, deleteUser, type UserEntity } from '@/api/admin';
import { UserRole } from '@/types/role';
import { toast } from 'vue3-toastify';
import { getUserBranchRolesApi, assignUserBranchRoleApi, removeUserBranchRoleApi, type UserBranchRole } from '@/api/user-branch';
import { getBranchListApi, type Branch } from '@/api/branch';
import { useI18n } from 'vue-i18n';

const { t } = useI18n();

const users = ref<UserEntity[]>([]);
const loading = ref(false);
const submitting = ref(false);
const showModal = ref(false);
const modalMode = ref<'create' | 'edit'>('create');
const editingUser = ref<UserEntity | null>(null);

// Branch Roles
const showBranchRoleModal = ref(false);
const loadingBranchRoles = ref(false);
const currentUserBranchRoles = ref<UserBranchRole[]>([]);
const branches = ref<Branch[]>([]);
const addingRole = ref(false);

const newBranchRole = reactive({
  branchId: '',
  roleId: UserRole.CUSTOMER
});

const form = reactive({
  account: '',
  phone: '',
  email: '',
  password: '',
  role: UserRole.CUSTOMER
});

const modalTitle = computed(() => modalMode.value === 'create' ? t('admin.user.modal.createTitle') : t('admin.user.modal.editTitle'));

const roleOptions = computed(() => [
  { value: UserRole.CUSTOMER, label: t('register.roles.user') },
  { value: UserRole.ADMIN, label: t('register.roles.admin') },
  { value: UserRole.SALESPERSON, label: t('register.roles.sales') },
  { value: UserRole.BRANCH_ADMIN, label: t('register.roles.branchAdmin') },
  { value: UserRole.SUPERADMIN, label: t('register.roles.superadmin') },
]);

const modalRoleOptions = computed(() => {
  if (modalMode.value === 'edit') {
    return roleOptions.value.filter(opt =>
      opt.value !== UserRole.ADMIN &&
      opt.value !== UserRole.SUPERADMIN
    );
  }
  return roleOptions.value;
});

// Pagination
const currentPage = ref(1);
const pageSize = ref(20);

const paginatedUsers = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return users.value.slice(start, end);
});

const totalPages = computed(() => Math.ceil(users.value.length / pageSize.value));

onMounted(loadData);

async function loadData() {
  loading.value = true;
  try {
    const data = await getUsers();
    // 按注册时间排序：从先到后 (升序)
    users.value = data.sort((a, b) => {
      const timeA = new Date(a.createTime).getTime();
      const timeB = new Date(b.createTime).getTime();
      return timeA - timeB;
    });
  } catch (e) {
    toast.error(t('admin.user.messages.loadFailed'));
  } finally {
    loading.value = false;
  }
}

function openCreateModal() {
  modalMode.value = 'create';
  editingUser.value = null;
  form.account = '';
  form.phone = '';
  form.email = '';
  form.password = '';
  form.role = UserRole.CUSTOMER;
  showModal.value = true;
}

function openEditModal(user: UserEntity) {
  modalMode.value = 'edit';
  editingUser.value = user;
  form.account = user.account;
  form.phone = user.phone || '';
  form.email = user.email || '';
  form.password = ''; // Edit mode doesn't show password by default
  form.role = user.role;
  showModal.value = true;
}

function closeModal() {
  showModal.value = false;
  editingUser.value = null;
}

async function handleDelete(user: UserEntity) {
  if (!confirm(t('admin.user.messages.deleteConfirm', { account: user.account }))) {
    return;
  }

  try {
    await deleteUser(user.id);
    toast.success(t('admin.user.messages.deleteSuccess', { account: user.account }));
    await loadData();
  } catch (e: any) {
    toast.error(e.message || t('admin.user.messages.deleteFailed'));
  }
}

async function submitForm() {
  submitting.value = true;
  try {
    if (modalMode.value === 'create') {
      if (!form.account) {
        toast.warning(t('admin.user.messages.accountRequired'));
        return;
      }
      if (!form.password || form.password.length < 6) {
        toast.warning(t('admin.user.messages.passwordRequired'));
        return;
      }
      await createUser({
        account: form.account,
        phone: form.phone,
        email: form.email,
        role: form.role,
        password: form.password
      });
      toast.success(t('admin.user.messages.createSuccess', { account: form.account }));
    } else {
      if (!editingUser.value) return;
      await updateUser({
        id: editingUser.value.id,
        account: form.account,
        phone: form.phone,
        email: form.email,
        role: form.role
      });
      toast.success(t('admin.user.messages.updateSuccess', { account: form.account }));
    }

    await loadData();
    closeModal();
  } catch (e: any) {
    toast.error(e.message || t('admin.user.messages.operationFailed'));
  } finally {
    submitting.value = false;
  }
}

function getRoleClass(role: UserRole) {
  switch (role) {
    case UserRole.ADMIN: return 'role-admin';
    case UserRole.SALESPERSON: return 'role-sales';
    default: return 'role-customer';
  }
}

/* ---------------- Branch Roles Logic ---------------- */
async function openBranchRoleModal(user: UserEntity) {
  editingUser.value = user;
  showBranchRoleModal.value = true;
  loadingBranchRoles.value = true;
  currentUserBranchRoles.value = [];
  // Reset form
  newBranchRole.branchId = '';
  newBranchRole.roleId = UserRole.CUSTOMER;

  try {
    // Lazy load branches if not loaded
    if (branches.value.length === 0) {
      branches.value = await getBranchListApi();
    }

    // Fetch roles
    currentUserBranchRoles.value = await getUserBranchRolesApi(user.id);
  } catch (e) {
    toast.error(t('admin.user.messages.loadBranchRolesFailed'));
  } finally {
    loadingBranchRoles.value = false;
  }
}

async function handleAddBranchRole() {
  if (!editingUser.value || !newBranchRole.branchId) return;

  addingRole.value = true;
  try {
    await assignUserBranchRoleApi({
      userId: editingUser.value.id,
      branchId: newBranchRole.branchId,
      roleId: newBranchRole.roleId
    });
    toast.success(t('admin.user.messages.updateSuccess'));
    // Reload roles
    currentUserBranchRoles.value = await getUserBranchRolesApi(editingUser.value.id);
    // Reset form
    newBranchRole.branchId = '';
  } catch (e: any) {
    toast.error(e.message || t('admin.user.messages.operationFailed'));
  } finally {
    addingRole.value = false;
  }
}

async function handleRemoveBranchRole(role: UserBranchRole) {
  if (!confirm(t('admin.user.messages.deleteConfirm', { account: 'this role' }))) return;

  try {
    await removeUserBranchRoleApi(role.userId, role.branchId, role.roleId);
    toast.success(t('admin.user.messages.deleteSuccess', { account: 'Role' }));
    // Reload roles
    if (editingUser.value) {
      currentUserBranchRoles.value = await getUserBranchRolesApi(editingUser.value.id);
    }
  } catch (e: any) {
    toast.error(e.message || t('admin.user.messages.operationFailed'));
  }
}

function closeBranchRoleModal() {
  showBranchRoleModal.value = false;
  editingUser.value = null;
}

function getBranchName(branchId: string) {
  const b = branches.value.find(b => b.id === branchId);
  return b ? b.name : `ID: ${branchId}`;
}

function getRoleLabel(roleId: number) {
  const option = roleOptions.value.find(opt => opt.value === roleId);
  return option ? option.label : t('admin.user.modal.unknownRole', { roleId });
}
</script>

<style scoped>
.user-manager {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.page-header {
  margin-bottom: var(--space-6);
  flex-shrink: 0;
}

.page-title {
  font-size: var(--font-size-xl);
  font-weight: 600;
  margin: 0;
}

.card {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  padding-bottom: 0;
}

.table-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  height: 100%;
}

.table-scroll {
  flex: 1;
  overflow-y: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: var(--space-3) var(--space-4);
  text-align: left;
  border-bottom: 1px solid var(--border-color);
}

.data-table th {
  background-color: var(--bg-secondary);
  font-weight: 600;
  color: var(--text-secondary);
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
  line-height: 1.4;
}

.text-muted {
  color: var(--text-disabled);
}

.role-badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.role-admin {
  background-color: #fee2e2;
  color: #991b1b;
}

.role-sales {
  background-color: #e0e7ff;
  color: #3730a3;
}

.role-customer {
  background-color: #f3f4f6;
  color: #374151;
}

.btn-link {
  background: none;
  border: none;
  color: var(--primary-color);
  cursor: pointer;
  padding: 0;
  font-size: var(--font-size-sm);
  margin-right: var(--space-3);
}

.btn-link:last-child {
  margin-right: 0;
}

.btn-link.text-danger {
  color: #ef4444;
}

.btn-link:hover {
  text-decoration: underline;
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
  border-radius: var(--radius-lg);
  width: 100%;
  max-width: 500px;
  box-shadow: var(--shadow-xl);
}

.modal-header {
  padding: var(--space-4);
  border-bottom: 1px solid var(--border-color);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  margin: 0;
  font-size: var(--font-size-lg);
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: var(--text-secondary);
}

.modal-body {
  padding: var(--space-4);
}

.form-hint {
  font-size: var(--font-size-xs);
  color: var(--text-secondary);
  margin-top: 4px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-3);
  margin-top: var(--space-6);
}

.pagination-controls {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: var(--space-4);
  padding: var(--space-4);
  border-top: 1px solid var(--border-color);
  background-color: white;
  flex-shrink: 0;
}

.page-info {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}
</style>
