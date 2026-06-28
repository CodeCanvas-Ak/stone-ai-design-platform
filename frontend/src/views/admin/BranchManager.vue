<template>
  <div class="branch-manager">
    <div class="page-header" style="display: flex; justify-content: space-between; align-items: center; width: 100%;">
      <h1 class="page-title">{{ t('admin.branch.title') }}</h1>
      <!-- Remove add branch button -->
    </div>

    <div class="card">
      <div v-if="loading" class="loading-state">{{ t('common.loading') }}</div>

      <div v-else-if="branches.length === 0" class="empty-state">
        <div class="empty-text">{{ t('admin.branch.empty') }}</div>
        <button class="btn btn-primary" @click="openCreateBranchModal" style="display: inline-flex; align-items: center; background-color: #000; color: #fff; padding: 8px 16px; border-radius: 4px;">
          <span class="icon" style="margin-right: 4px;">+</span> {{ t('admin.branch.addFirst') }}
        </button>
      </div>

      <div v-else class="table-container">
        <div class="table-scroll">
          <table class="data-table">
            <thead>
              <tr>
                <th>{{ t('admin.branch.columns.id') }}</th>
                <th>{{ t('admin.branch.columns.name') }}</th>
                <th>{{ t('admin.branch.columns.region') }}</th>
                <th>{{ t('admin.branch.columns.regulation') }}</th>
                <th>{{ t('admin.branch.columns.createTime') }}</th>
                <th>{{ t('admin.branch.columns.action') }}</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="branch in paginatedBranches" :key="branch.id">
                <td>{{ branch.id }}</td>
                <td>{{ branch.name }}</td>
                <td>{{ branch.region || '-' }}</td>
                <td>
                  <span class="text-truncate" :title="branch.regulation">{{ branch.regulation || '-' }}</span>
                </td>
                <td>{{ branch.createTime }}</td>
                <td>
                  <div class="action-buttons">
                    <button class="btn-link" @click="openEditBranchModal(branch)">{{ t('admin.branch.actions.edit') }}</button>
                    <button class="btn-link" @click="openPatternModal(branch)">{{ t('admin.branch.actions.patterns') }}</button>
                    <button class="btn-link" @click="openStaffModal(branch)">{{ t('admin.branch.actions.staff') }}</button>
                    <button class="btn-link text-danger" @click="handleDeleteBranch(branch)">{{ t('admin.branch.actions.delete') }}</button>
                  </div>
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

    <!-- Create/Edit Branch Modal -->
    <div v-if="showBranchModal" class="modal-backdrop" @click.self="closeBranchModal">
      <div class="modal-dialog">
        <div class="modal-header">
          <h3>{{ branchModalMode === 'create' ? t('admin.branch.modal.createTitle') : t('admin.branch.modal.editTitle') }}</h3>
          <button class="close-btn" @click="closeBranchModal">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="submitBranchForm">
            <div class="form-group">
              <label class="form-label">{{ t('admin.branch.modal.name') }}</label>
              <input v-model="branchForm.name" class="form-control" :placeholder="t('admin.branch.modal.namePlaceholder')" required />
            </div>
            <div class="form-group">
              <label class="form-label">{{ t('admin.branch.modal.region') }}</label>
              <input v-model="branchForm.region" class="form-control" :placeholder="t('admin.branch.modal.regionPlaceholder')" />
            </div>
            <div class="form-group">
              <label class="form-label">{{ t('admin.branch.modal.regulation') }}</label>
              <textarea v-model="branchForm.regulation" class="form-control" rows="3" :placeholder="t('admin.branch.modal.regulationPlaceholder')"></textarea>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary" @click="closeBranchModal">{{ t('admin.branch.modal.cancel') }}</button>
              <button type="submit" class="btn btn-primary" :disabled="submitting">
                {{ submitting ? t('admin.branch.modal.saving') : t('admin.branch.modal.save') }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- Manage Patterns Modal -->
    <div v-if="showPatternModal" class="modal-backdrop" @click.self="closePatternModal">
      <div class="modal-dialog modal-lg">
        <div class="modal-header">
          <h3>{{ t('admin.branch.modal.patternTitle', { name: currentBranch?.name }) }}</h3>
          <button class="close-btn" @click="closePatternModal">&times;</button>
        </div>
        <div class="modal-body">
          <!-- Category Tabs -->
          <div class="category-tabs" style="display: flex; gap: 8px; margin-bottom: 16px; border-bottom: 1px solid #eee; padding-bottom: 8px;">
            <button v-for="cat in categories" :key="cat.id"
                    class="btn btn-sm"
                    :class="{ 'btn-primary': activeCategory === cat.id, 'btn-ghost': activeCategory !== cat.id }"
                    @click="activeCategory = cat.id">
              {{ t(cat.name) }}
            </button>
          </div>

          <div class="pattern-list-container">
            <div v-if="loadingPatterns" class="loading-state">{{ t('admin.branch.modal.loading') }}</div>
            <div v-else-if="filteredPatterns.length === 0" class="empty-state" style="padding: 24px; text-align: center; color: #999;">
              {{ t('admin.branch.modal.noPatterns') }}
            </div>
            <div v-else class="pattern-grid">
              <div v-for="item in filteredPatterns" :key="item.uniqueKey" class="pattern-item"
                   :class="{ selected: item.remoteId && isPatternSelected(item.remoteId) }"
                   @click="handlePatternToggle(item)">

                <!-- Checkbox -->
                <div class="pattern-checkbox">
                  <input type="checkbox" :checked="!!(item.remoteId && isPatternSelected(item.remoteId))" readonly />
                </div>

                <!-- Preview -->
                <div class="pattern-preview" style="width: 40px; height: 40px; margin-right: 12px; background: #f3f4f6; display: flex; align-items: center; justify-content: center;">
                  <img v-if="item.previewUrl" :src="item.previewUrl" style="max-width: 100%; max-height: 100%; object-fit: contain;" />
                </div>

                <!-- Info -->
                <div class="pattern-info">
                  <div class="pattern-name">{{ item.name }}</div>
                  <div class="pattern-category" style="font-size: 10px; color: #999;">
                    <span v-if="item.isSynced">{{ t('admin.branch.modal.synced') }}</span>
                    <span v-else style="color: #f59e0b;">{{ t('admin.branch.modal.localNotSynced') }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="closePatternModal">{{ t('admin.branch.modal.cancel') }}</button>
            <button type="button" class="btn btn-primary" @click="savePatternChanges" :disabled="submitting">
              {{ submitting ? t('admin.branch.modal.saving') : t('admin.branch.modal.save') }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Manage Staff Modal -->
    <div v-if="showStaffModal" class="modal-backdrop" @click.self="closeStaffModal">
      <div class="modal-dialog">
        <div class="modal-header">
          <h3>{{ t('admin.branch.modal.staffTitle', { name: currentBranch?.name }) }}</h3>
          <button class="close-btn" @click="closeStaffModal">&times;</button>
        </div>
        <div class="modal-body">
          <!-- Add Staff Section -->
          <div class="add-staff-section">
            <h4>{{ t('branch.staff.add') }}</h4>
            <div class="add-staff-form">
              <select v-model="selectedUserId" class="form-control">
                <option value="">{{ t('branch.staff.placeholders.selectUser') }}</option>
                <option v-for="user in availableUsers" :key="user.id" :value="user.id">
                  {{ user.account }} ({{ getRoleLabel(user.role) }})
                </option>
              </select>
              <select v-model="selectedRoleId" class="form-control" disabled>
                <option :value="UserRole.SALESPERSON">{{ t('branch.staff.roles.sales') }}</option>
              </select>
              <button class="btn btn-primary" @click="addStaff" :disabled="!selectedUserId">{{ t('branch.staff.actions.add') }}</button>
            </div>
          </div>

          <!-- Current Staff List -->
          <div class="staff-list-section">
            <h4>{{ t('branch.staff.current') }}</h4>
            <div v-if="loadingStaff" class="loading-state">{{ t('admin.branch.modal.loading') }}</div>
            <ul v-else class="staff-list">
              <li v-for="staff in currentStaffList" :key="staff.id" class="staff-item">
                <span class="staff-name">{{ getUserName(staff.userId) }}</span>
                <span class="staff-role badge">{{ getRoleName(staff.roleId) }}</span>
                <button class="btn btn-sm btn-danger" @click="removeStaff(staff)">{{ t('branch.staff.actions.remove') }}</button>
              </li>
              <li v-if="currentStaffList.length === 0" class="empty-text">{{ t('admin.branch.modal.loadPatternsFailed').replace('素材', '人员').replace('加载', '暂无') }}</li>
            </ul>
          </div>
        </div>
        <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="closeStaffModal">{{ t('admin.branch.modal.cancel') }}</button>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { useI18n } from 'vue-i18n';
import { toast } from 'vue3-toastify';
import {
  getBranchListApi, createBranchApi, updateBranchApi, deleteBranchApi,
  type Branch, type BranchDTO
} from '@/api/branch';
import {
  getPatterns, uploadPattern, type PatternVO
} from '@/api/pattern';
import { useAuthStore } from '@/stores/auth';
import { useLocalPatterns } from '@/composables/useLocalPatterns';
import {
  getBranchPatternsApi, assignPatternBranchApi, removePatternBranchApi
} from '@/api/pattern-branch';
import {
  getBranchUserRolesApi, assignUserBranchRoleApi, removeUserBranchRoleApi,
  type UserBranchRole
} from '@/api/user-branch';
import { getUsers, type UserEntity } from '@/api/admin';
import { ROLE_LABELS, UserRole } from '@/types/role';

const { t } = useI18n();

/* ---------------- State ---------------- */
const branches = ref<Branch[]>([]);
const loading = ref(false);
const submitting = ref(false);
const currentBranch = ref<Branch | null>(null);

// Pagination
const currentPage = ref(1);
const pageSize = ref(10);

const paginatedBranches = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return branches.value.slice(start, end);
});

const totalPages = computed(() => Math.ceil(branches.value.length / pageSize.value));

// Branch Modal
const showBranchModal = ref(false);
const branchModalMode = ref<'create' | 'edit'>('create');
const branchForm = reactive<BranchDTO>({
  name: '',
  region: '',
  regulation: '',
});

// Pattern Modal
const showPatternModal = ref(false);
const allPatterns = ref<PatternVO[]>([]);
const currentBranchPatterns = ref<Set<string>>(new Set());
const originalBranchPatterns = ref<Set<string>>(new Set()); // For diffing
const loadingPatterns = ref(false);

// Staff Modal
const showStaffModal = ref(false);
const allUsers = ref<UserEntity[]>([]);
const currentStaffList = ref<UserBranchRole[]>([]);
const loadingStaff = ref(false);
const selectedUserId = ref<string | ''>('');
const selectedRoleId = ref<number>(UserRole.SALESPERSON);

 const authStore = useAuthStore();
 const { localPatterns } = useLocalPatterns();

// Categories
const categories = [
  { id: 'base', name: 'design.categories.base' },
  { id: 'tablet', name: 'design.categories.tablet' },
  { id: 'vase', name: 'design.categories.vase' },
  { id: 'ceramic', name: 'design.categories.ceramic' },
  { id: 'texture', name: 'design.categories.texture' },
  { id: 'art', name: 'design.categories.art' },
];
const activeCategory = ref('base');

interface BranchPatternItem {
  uniqueKey: string;
  name: string;
  category: string;
  previewUrl: string;
  isSynced: boolean;
  remoteId?: string;
  localPath?: string;
}

const mergedPatterns = computed<BranchPatternItem[]>(() => {
  const map = new Map<string, BranchPatternItem>();

  // 1. Process Local Items
  localPatterns.value.forEach(local => {
    const key = `local-${local.path}`;
    const remoteMatch = allPatterns.value.find(
      r => r.name === local.name && r.category === local.category
    );

    map.set(key, {
      uniqueKey: key,
      name: local.name,
      category: local.category,
      previewUrl: local.url,
      isSynced: !!remoteMatch,
      remoteId: remoteMatch?.id,
      localPath: local.path
    });
  });

  // 2. Process Remote Items
  allPatterns.value.forEach(remote => {
    const localMatch = localPatterns.value.find(
      l => l.name === remote.name && l.category === remote.category
    );

    if (!localMatch) {
      map.set(`remote-${remote.id}`, {
        uniqueKey: `remote-${remote.id}`,
        name: remote.name,
        category: remote.category,
        previewUrl: remote.imageUrl,
        isSynced: true,
        remoteId: remote.id
      });
    }
  });

  return Array.from(map.values());
});

const filteredPatterns = computed(() => {
  return mergedPatterns.value.filter(p => p.category === activeCategory.value);
});

async function handlePatternToggle(item: BranchPatternItem) {
  if (submitting.value) return;

  if (!item.isSynced) {
    if (!confirm(t('admin.branch.modal.syncConfirm', { name: item.name }))) return;

    submitting.value = true;
    try {
      const res = await fetch(item.previewUrl);
      const blob = await res.blob();
      const file = new File([blob], item.name, { type: blob.type });

      await uploadPattern(file, {
        name: item.name,
        category: item.category,
        createdBy: authStore.user?.userId
      });
      toast.success(t('admin.branch.modal.syncSuccess'));

      // Refresh patterns list
      allPatterns.value = await getPatterns();

      // Find the new remote item
      const newItem = allPatterns.value.find(p => p.name === item.name && p.category === item.category);
      if (newItem) {
        togglePattern(newItem.id);
      }
    } catch(e) {
      console.error(e);
      toast.error('同步失败');
    } finally {
      submitting.value = false;
    }
  } else if (item.remoteId) {
    togglePattern(item.remoteId);
  }
}

/* ---------------- Lifecycle ---------------- */
onMounted(() => {
  console.log('[BranchManager] Mounted');
  loadBranches();
});

/* ---------------- Methods: Branch CRUD ---------------- */
async function loadBranches() {
  loading.value = true;
  try {
    branches.value = await getBranchListApi();
  } catch (e) {
    toast.error('加载陵园列表失败');
  } finally {
    loading.value = false;
  }
}

function openCreateBranchModal() {
  branchModalMode.value = 'create';
  currentBranch.value = null;
  branchForm.name = '';
  branchForm.region = '';
  branchForm.regulation = '';
  showBranchModal.value = true;
}

function openEditBranchModal(branch: Branch) {
  branchModalMode.value = 'edit';
  currentBranch.value = branch;
  branchForm.id = branch.id;
  branchForm.name = branch.name;
  branchForm.region = branch.region || '';
  branchForm.regulation = branch.regulation || '';
  showBranchModal.value = true;
}

function closeBranchModal() {
  showBranchModal.value = false;
}

async function submitBranchForm() {
  if (!branchForm.name) {
    toast.warning(t('admin.branch.messages.nameRequired'));
    return;
  }
  submitting.value = true;
  try {
    if (branchModalMode.value === 'create') {
      await createBranchApi(branchForm);
      toast.success(t('admin.branch.messages.createSuccess'));
    } else {
      await updateBranchApi(branchForm);
      toast.success(t('admin.branch.messages.updateSuccess'));
    }
    closeBranchModal();
    loadBranches();
  } catch (e) {
    toast.error(branchModalMode.value === 'create' ? t('admin.branch.messages.createFailed') : t('admin.branch.messages.updateFailed'));
  } finally {
    submitting.value = false;
  }
}

async function handleDeleteBranch(branch: Branch) {
  if (!confirm(t('admin.branch.messages.deleteConfirm', { name: branch.name }))) return;
  try {
    await deleteBranchApi(branch.id);
    toast.success(t('admin.branch.messages.deleteSuccess'));
    loadBranches();
  } catch (e) {
    toast.error(t('admin.branch.messages.deleteFailed'));
  }
}

/* ---------------- Methods: Pattern Management ---------------- */
async function openPatternModal(branch: Branch) {
  currentBranch.value = branch;
  showPatternModal.value = true;
  loadingPatterns.value = true;
  try {
    // Parallel fetch
    const [patterns, branchPatterns] = await Promise.all([
      getPatterns(),
      getBranchPatternsApi(branch.id)
    ]);
    allPatterns.value = patterns;

    // Extract pattern IDs
    const patternIds = branchPatterns.map(bp => bp.patternId);
    currentBranchPatterns.value = new Set(patternIds);
    originalBranchPatterns.value = new Set(patternIds);
  } catch (e) {
    toast.error(t('admin.branch.modal.loadPatternsFailed'));
  } finally {
    loadingPatterns.value = false;
  }
}

function closePatternModal() {
  showPatternModal.value = false;
}

function isPatternSelected(patternId: string) {
  return currentBranchPatterns.value.has(patternId);
}

function togglePattern(patternId: string) {
  if (currentBranchPatterns.value.has(patternId)) {
    currentBranchPatterns.value.delete(patternId);
  } else {
    currentBranchPatterns.value.add(patternId);
  }
  currentBranchPatterns.value = new Set(currentBranchPatterns.value);
}

async function savePatternChanges() {
  if (!currentBranch.value) return;
  submitting.value = true;
  const branchId = currentBranch.value.id;

  const toAdd: string[] = [];
  const toRemove: string[] = [];

  // Calculate Diff
  for (const pid of currentBranchPatterns.value) {
    if (!originalBranchPatterns.value.has(pid)) {
      toAdd.push(pid);
    }
  }
  for (const pid of originalBranchPatterns.value) {
    if (!currentBranchPatterns.value.has(pid)) {
      toRemove.push(pid);
    }
  }

  try {
    const promises = [
      ...toAdd.map(pid => assignPatternBranchApi(pid, branchId)),
      ...toRemove.map(pid => removePatternBranchApi(pid, branchId))
    ];
    await Promise.all(promises);

    toast.success(t('admin.branch.modal.patternAuthUpdated'));
    closePatternModal();
  } catch (e) {
    toast.error(t('admin.branch.modal.patternAuthUpdateFailed'));
  } finally {
    submitting.value = false;
  }
}

/* ---------------- Methods: Staff Management ---------------- */
async function openStaffModal(branch: Branch) {
  currentBranch.value = branch;
  showStaffModal.value = true;
  loadingStaff.value = true;
  try {
    // Fetch users and current assignments
    const [users, roles] = await Promise.all([
      getUsers(),
      getBranchUserRolesApi(branch.id)
    ]);
    allUsers.value = users;
    currentStaffList.value = roles;
  } catch (e) {
    toast.error(t('branch.staff.messages.loadFailed'));
  } finally {
    loadingStaff.value = false;
  }
}

function closeStaffModal() {
  showStaffModal.value = false;
  selectedUserId.value = '';
}

const availableUsers = computed(() => {
  const assignedUserIds = new Set(currentStaffList.value.map(r => r.userId));
  return allUsers.value.filter(u => !assignedUserIds.has(u.id) && u.role === UserRole.SALESPERSON);
});

function getUserName(userId: string) {
  const u = allUsers.value.find(user => user.id === userId);
  return u ? u.account : `Unknown(${userId})`;
}

function getRoleLabel(roleId: number) {
  return ROLE_LABELS[roleId as UserRole] || roleId;
}

function getRoleName(roleId: number) {
  return ROLE_LABELS[roleId as UserRole] || t('admin.branch.modal.unknown');
}

async function addStaff() {
  if (!currentBranch.value || !selectedUserId.value) return;
  try {
    await assignUserBranchRoleApi({
      userId: selectedUserId.value,
      branchId: currentBranch.value.id,
      roleId: selectedRoleId.value
    });
    toast.success(t('branch.staff.messages.addSuccess'));
    // Refresh
    const roles = await getBranchUserRolesApi(currentBranch.value.id);
    currentStaffList.value = roles;
    selectedUserId.value = '';
  } catch (e) {
    toast.error(t('branch.staff.messages.addFailed'));
  }
}

async function removeStaff(staff: UserBranchRole) {
  if (!currentBranch.value) return;
  if (!confirm(t('branch.staff.messages.removeConfirm'))) return;

  try {
    await removeUserBranchRoleApi(staff.userId, staff.branchId, staff.roleId);
    toast.success(t('branch.staff.messages.removeSuccess'));
    // Refresh
    const roles = await getBranchUserRolesApi(currentBranch.value.id);
    currentStaffList.value = roles;
  } catch (e) {
    toast.error(t('branch.staff.messages.removeFailed'));
  }
}
</script>

<style scoped>
.branch-manager {
  padding: 0;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-6);
  flex-shrink: 0;
}

.page-title {
  font-size: var(--font-size-xl);
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.card {
  background: white;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  overflow: hidden;
  flex: 1;
  display: flex;
  flex-direction: column;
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
  padding: var(--space-4);
  text-align: left;
  border-bottom: 1px solid var(--border-color);
}

.data-table th {
  background-color: var(--bg-secondary);
  font-weight: 600;
  color: var(--text-secondary);
}

.text-truncate {
  display: inline-block;
  max-width: 200px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  vertical-align: bottom;
}

.action-buttons {
  display: flex;
  gap: var(--space-3);
}

.btn-link {
  background: none;
  border: none;
  color: var(--color-primary);
  cursor: pointer;
  padding: 0;
  font-size: var(--font-size-sm);
}

.btn-link:hover {
  text-decoration: underline;
}

.text-danger {
  color: var(--color-danger);
}

.loading-state,
.empty-text {
  padding: var(--space-8);
  text-align: center;
  color: var(--text-secondary);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--space-12);
  gap: var(--space-4);
}

.modal-backdrop {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-dialog {
  background: white;
  border-radius: var(--radius-lg);
  width: 500px;
  max-width: 90%;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
}

.modal-dialog.modal-lg {
  width: 800px;
}

.modal-header {
  padding: var(--space-4) var(--space-6);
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
  padding: var(--space-6);
  overflow-y: auto;
}

.form-group {
  margin-bottom: var(--space-4);
}

.form-label {
  display: block;
  margin-bottom: var(--space-2);
  font-weight: 500;
  color: var(--text-primary);
}

.form-control {
  width: 100%;
  padding: var(--space-2) var(--space-3);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  outline: none;
  transition: border-color 0.2s;
}

.form-control:focus {
  border-color: var(--color-primary);
}

.modal-footer {
  margin-top: var(--space-6);
  display: flex;
  justify-content: flex-end;
  gap: var(--space-3);
}

.btn {
  padding: var(--space-2) var(--space-4);
  border-radius: var(--radius-md);
  border: none;
  cursor: pointer;
  font-weight: 500;
  transition: background-color 0.2s;
}

.btn-secondary:hover {
  background-color: var(--border-color);
}

.btn-sm {
  padding: 2px 8px;
  font-size: 12px;
  border-radius: 4px;
  cursor: pointer;
  border: none;
}

.btn-danger {
  background-color: #fee2e2;
  color: #dc2626;
}

.btn-danger:hover {
  background-color: #fecaca;
}

.btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

/* Pattern Grid */
.pattern-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: var(--space-4);
}

.pattern-item {
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  padding: var(--space-3);
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  gap: var(--space-3);
}

.pattern-item:hover {
  border-color: var(--color-primary);
  background-color: var(--bg-secondary);
}

.pattern-item.selected {
  border-color: var(--color-primary);
  background-color: #eff6ff;
}

.pattern-info {
  flex: 1;
  overflow: hidden;
}

.pattern-name {
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.pattern-category {
  font-size: 12px;
  color: var(--text-secondary);
}

/* Staff List */
.add-staff-section {
  margin-bottom: var(--space-6);
  padding-bottom: var(--space-6);
  border-bottom: 1px solid var(--border-color);
}

.add-staff-form {
  display: flex;
  gap: var(--space-3);
  margin-top: var(--space-3);
}

.staff-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.staff-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--space-3);
  border-bottom: 1px solid var(--border-color);
}

.staff-item:last-child {
  border-bottom: none;
}

.staff-role {
  font-size: 12px;
  padding: 2px 8px;
  background: var(--bg-secondary);
  border-radius: 10px;
  color: var(--text-secondary);
}

.pagination-controls {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: var(--space-3);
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
