<template>
  <div class="branch-info">
    <div class="page-header">
      <h1>{{ $t('branch.info.title') }}</h1>
    </div>

    <div v-if="loading" class="loading-state">{{ $t('branch.info.loading') }}</div>
    <div v-else-if="!branch" class="empty-state">{{ $t('branch.info.notFound') }}</div>
    <div v-else class="card">
      <div class="card-header">
        <h3>{{ $t('branch.info.basicInfo') }}</h3>
      </div>
      <div class="card-body">
        <form @submit.prevent="saveBranch">
          <div class="form-row">
            <label class="form-label">{{ $t('branch.info.name') }}</label>
            <input class="form-control" v-model="branchForm.name" />
          </div>
          <div class="form-row">
            <label class="form-label">{{ $t('branch.info.region') }}</label>
            <input class="form-control" v-model="branchForm.region" />
          </div>
          <div class="form-row">
            <label class="form-label">{{ $t('branch.info.regulation') }}</label>
            <textarea class="form-control" v-model="branchForm.regulation" rows="4"></textarea>
          </div>
          <div class="actions">
            <button type="button" class="btn btn-secondary btn-margin-right" @click="openPatternModal">
              {{ $t('branch.info.authManage') }}
            </button>
            <button class="btn btn-primary" :disabled="submitting">
              {{ submitting ? $t('branch.info.saving') : $t('branch.info.save') }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Manage Patterns Modal -->
    <div v-if="showPatternModal" class="modal-backdrop" @click.self="closePatternModal">
      <div class="modal-dialog modal-lg">
        <div class="modal-header">
          <h3>{{ $t('branch.info.patternAuth') }} - {{ branch?.name }}</h3>
          <button class="close-btn" @click="closePatternModal">&times;</button>
        </div>
        <div class="modal-body">
          <!-- Category Tabs -->
          <div class="tabs">
            <button
              v-for="cat in categories"
              :key="cat.id"
              class="tab-item"
              :class="{ active: activeCategory === cat.id }"
              @click="activeCategory = cat.id"
            >
              {{ cat.name }}
            </button>
          </div>

          <!-- Upload Section -->
          <div class="upload-section">
             <input type="file" ref="fileInput" accept="image/*" class="file-input" />
             <input type="text" v-model="uploadName" :placeholder="$t('branch.info.name')" class="form-control name-input" />
             <button class="btn btn-primary btn-sm" @click="handleUpload" :disabled="uploading">
               {{ uploading ? $t('branch.info.uploading') : $t('branch.info.upload') }}
             </button>
          </div>

          <div class="pattern-list-container">
            <div v-if="loadingPatterns" class="loading-state">{{ $t('branch.info.loading') }}</div>
            <div v-else-if="filteredPatterns.length === 0" class="empty-state-small">
              {{ $t('branch.info.noPatterns') }}
            </div>
            <div v-else class="pattern-grid">
              <div v-for="item in filteredPatterns" :key="item.id" class="pattern-item">

                <!-- Preview -->
                <div class="pattern-preview">
                  <img
                    v-if="item.imageUrl"
                    :src="item.imageUrl"
                    class="pattern-img"
                    loading="lazy"
                    @error="handleImageError"
                  />
                  <div v-else class="no-image">{{ $t('common.noImage') }}</div>
                </div>

                <!-- Info -->
                <div class="pattern-info">
                  <div class="pattern-name" :title="item.name">{{ item.name }}</div>
                  <div class="pattern-category">
                     {{ item.category }}
                  </div>
                </div>

                <!-- Actions -->
                 <button class="delete-btn" @click.stop="handleDelete(item)" :title="$t('common.delete')">
                   &times;
                 </button>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn btn-secondary" @click="closePatternModal">{{ $t('branch.info.close') }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { toast } from 'vue3-toastify'
import { getUserBranchRolesApi } from '@/api/user-branch'
import { getBranchByIdApi, updateBranchApi, type Branch, type BranchDTO } from '@/api/branch'
import { UserRole } from '@/types/role'
import { useI18n } from 'vue-i18n'
import { getBranchPatterns, uploadBranchPattern, deleteBranchPattern, type BranchPatternVO } from '@/api/branch-admin'

const { t } = useI18n()
const auth = useAuthStore()
const loading = ref(false)
const submitting = ref(false)
const branch = ref<Branch | null>(null)
const branchForm = reactive<BranchDTO>({ id: '', name: '', region: '', regulation: '' })

// Pattern Modal State
const showPatternModal = ref(false)
const patterns = ref<BranchPatternVO[]>([])
const loadingPatterns = ref(false)
const uploading = ref(false)
const fileInput = ref<HTMLInputElement | null>(null)
const uploadName = ref('')

// Categories
const categories = computed(() => [
  { id: 'base', name: t('branch.info.categories.base') },
  { id: 'tablet', name: t('branch.info.categories.tablet') },
  { id: 'vase', name: t('branch.info.categories.vase') },
  { id: 'ceramic', name: t('branch.info.categories.ceramic') },
  { id: 'texture', name: t('branch.info.categories.texture') },
  { id: 'art', name: t('branch.info.categories.art') },
])
const activeCategory = ref('base')

const filteredPatterns = computed(() => {
  return patterns.value.filter(p => p.category === activeCategory.value)
})

onMounted(async () => {
  loading.value = true
  try {
    const roles = await getUserBranchRolesApi(auth.user!.userId)
    const adminRole = roles.find(r => r.roleId === UserRole.BRANCH_ADMIN)

    if (adminRole) {
      const b = await getBranchByIdApi(adminRole.branchId)
      branch.value = b
      branchForm.id = b.id
      branchForm.name = b.name
      branchForm.region = b.region || ''
      branchForm.regulation = b.regulation || ''
    }
  } catch (error) {
    console.error(error)
    toast.error(t('branch.info.messages.loadFail'))
  } finally {
    loading.value = false
  }
})

async function saveBranch() {
  if (!branch.value) return
  submitting.value = true
  try {
    await updateBranchApi(branchForm)
    toast.success(t('branch.info.messages.saveSuccess'))
  } catch (error) {
    console.error(error)
    toast.error(t('branch.info.messages.saveFail'))
  } finally {
    submitting.value = false
  }
}

// --- Pattern Management ---

async function openPatternModal() {
  if (!branch.value) return
  showPatternModal.value = true
  loadingPatterns.value = true
  try {
    patterns.value = await getBranchPatterns()
  } catch (e) {
    console.error(e)
    toast.error(t('branch.info.messages.loadFail'))
  } finally {
    loadingPatterns.value = false
  }
}

function closePatternModal() {
  showPatternModal.value = false
}

async function handleUpload() {
  const file = fileInput.value?.files?.[0]
  if (!file) {
    toast.warning(t('branch.info.messages.selectFile'))
    return
  }
  if (!uploadName.value) {
    toast.warning(t('branch.info.messages.enterName'))
    return
  }

  uploading.value = true
  try {
    await uploadBranchPattern(file, { name: uploadName.value, category: activeCategory.value })
    toast.success(t('branch.info.messages.uploadSuccess'))
    // Refresh
    patterns.value = await getBranchPatterns()
    // Reset
    if (fileInput.value) fileInput.value.value = ''
    uploadName.value = ''
  } catch (e) {
    console.error(e)
    toast.error(t('branch.info.messages.uploadFail'))
  } finally {
    uploading.value = false
  }
}

async function handleDelete(item: BranchPatternVO) {
  if (!confirm(t('branch.info.messages.deleteConfirm', { name: item.name }))) return
  try {
    await deleteBranchPattern(item.id)
    toast.success(t('branch.info.messages.deleteSuccess'))
    // Refresh
    patterns.value = await getBranchPatterns()
  } catch (e) {
    console.error(e)
    toast.error(t('branch.info.messages.deleteFail'))
  }
}

function handleImageError(e: Event) {
  const target = e.target as HTMLImageElement
  target.src = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIyNCIgaGVpZ2h0PSIyNCIgdmlld0JveD0iMCAwIDI0IDI0IiBmaWxsPSJub25lIiBzdHJva2U9IiNjY2MiIHN0cm9rZS13aWR0aD0iMiIgc3Ryb2tlLWxpbmVjYXA9InJvdW5kIiBzdHJva2UtbGluZWpvaW49InJvdW5kIj48cmVjdCB4PSIzIiB5PSIzIiB3aWR0aD0iMTgiIGhlaWdodD0iMTgiIHJ4PSIyIiByeT0iMiIvPjxjaXJjbGUgY3g9IjguNSIgY3k9IjguNSIgcj0iMS41Ii8+PHBvbHlsaW5lIHBvaW50cz0iMjEgMTUgMTYgMTAgNSAyMSIvPjwvc3ZnPg=='
  target.style.opacity = '0.5'
}
</script>

<style scoped>
.branch-info {
  max-width: 800px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: var(--space-6);
}

.page-header h1 {
  font-size: var(--font-size-2xl);
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.card {
  background: white;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
  border: 1px solid var(--border-color);
  overflow: hidden;
}

.card-header {
  padding: var(--space-4);
  border-bottom: 1px solid var(--border-color);
  background-color: var(--bg-secondary);
}

.card-header h3 {
  margin: 0;
  font-size: var(--font-size-lg);
  font-weight: 600;
}

.card-body {
  padding: var(--space-6);
}

.form-row {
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
  padding: 8px 12px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  outline: none;
  transition: border-color 0.2s;
}

.form-control:focus {
  border-color: var(--primary-color);
}

textarea.form-control {
  resize: vertical;
}

.actions {
  display: flex;
  justify-content: flex-end;
  margin-top: var(--space-6);
}

.btn-margin-right {
  margin-right: 12px;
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
  max-width: 800px;
  max-height: 90vh;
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

/* Tabs */
.tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  border-bottom: 1px solid #eee;
  padding-bottom: 8px;
  overflow-x: auto;
}

.tab-item {
  padding: 6px 12px;
  border: none;
  background: none;
  color: #666;
  border-radius: 4px;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s;
}

.tab-item:hover {
  background-color: #f0f0f0;
}

.tab-item.active {
  background-color: var(--primary-color, #000);
  color: #fff;
}

/* Upload Section */
.upload-section {
  margin-bottom: 16px;
  padding: 12px;
  background: #f9f9f9;
  border-radius: 4px;
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}

.file-input {
  max-width: 200px;
}

.name-input {
  width: 150px;
}

/* Pattern Grid */
.pattern-list-container {
  min-height: 200px;
}

.pattern-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 16px;
}

.pattern-item {
  border: 1px solid #eee;
  border-radius: 6px;
  padding: 8px;
  display: flex;
  flex-direction: column;
  position: relative;
  transition: all 0.2s;
  background: white;
}

.pattern-item:hover {
  border-color: #ccc;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
}

.pattern-preview {
  width: 100%;
  aspect-ratio: 1;
  background: #f3f4f6;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 8px;
}

.pattern-img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.no-image {
  color: #999;
  font-size: 12px;
}

.pattern-info {
  margin-bottom: 4px;
}

.pattern-name {
  font-weight: 500;
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.pattern-category {
  font-size: 10px;
  color: #999;
}

.delete-btn {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid #eee;
  color: red;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  opacity: 0;
  transition: opacity 0.2s;
}

.pattern-item:hover .delete-btn {
  opacity: 1;
}

.empty-state-small {
  text-align: center;
  padding: 24px;
  color: #999;
}
</style>
