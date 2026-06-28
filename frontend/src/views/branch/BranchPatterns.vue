<template>
  <div class="branch-patterns">
    <div class="page-header">
      <h1 class="page-title">{{ t('branch.patterns.title') }}</h1>
      <div class="header-actions">
        <button class="btn btn-secondary" @click="loadData" :disabled="loading">
          <span class="icon">🔄</span> {{ t('common.refresh') }}
        </button>
        <button class="btn btn-primary" @click="openUploadModal">
          <span class="icon">⬆️</span> {{ t('branch.patterns.upload') }}
        </button>
      </div>
    </div>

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

    <!-- Content Area -->
    <div class="card content-area">
      <div v-if="loading" class="loading-state">{{ t('common.loading') }}</div>

      <div v-else-if="filteredItems.length === 0" class="empty-state">
        {{ t('common.noData') }}
      </div>

      <div v-else class="grid-container">
        <div
          v-for="item in filteredItems"
          :key="item.id"
          class="grid-item"
          :class="{ 'is-selected': item.isBranchPattern }"
        >
          <!-- Preview -->
          <div class="item-preview">
            <img
              v-if="item.imageUrl"
              :src="item.imageUrl"
              loading="lazy"
              :alt="item.name"
              @error="handleImageError"
            />
            <div v-else class="preview-placeholder">
              {{ t('common.noImage') }}
            </div>
            
            <!-- Selection Badge -->
            <div class="selection-badge" v-if="item.isBranchPattern">
              <span class="icon">✓</span> {{ t('branch.patterns.added') }}
            </div>
          </div>

          <!-- Info -->
          <div class="item-info">
            <div class="item-name" :title="item.name">{{ item.name }}</div>
            <div class="item-meta">
              <span class="item-category">{{ getCategoryName(item.category) }}</span>
            </div>
          </div>

          <!-- Actions -->
          <div class="item-actions">
            <button
              v-if="!item.isBranchPattern"
              class="btn-sm btn-primary full-width"
              @click="handleAddToBranch(item)"
              :disabled="toggling"
            >
              {{ t('branch.patterns.add') }}
            </button>
            <button
              v-else
              class="btn-sm btn-outline-danger full-width"
              @click="handleRemoveFromBranch(item)"
              :disabled="toggling"
            >
              {{ t('branch.patterns.remove') }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Upload Modal -->
    <div v-if="showUploadModal" class="modal-backdrop" @click.self="closeUploadModal">
      <div class="modal-dialog">
        <div class="modal-header">
          <h3>{{ t('branch.patterns.uploadTitle') }}</h3>
          <button class="close-btn" @click="closeUploadModal">&times;</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>{{ t('branch.patterns.category') }}</label>
            <select v-model="uploadForm.category" class="form-control">
              <option v-for="cat in categories" :key="cat.id" :value="cat.id">
                {{ cat.name }}
              </option>
            </select>
          </div>
          <div class="form-group">
            <label>{{ t('branch.patterns.name') }}</label>
            <input type="text" v-model="uploadForm.name" class="form-control" :placeholder="t('branch.patterns.namePlaceholder')" />
          </div>
          <div class="form-group">
            <label>{{ t('branch.patterns.file') }}</label>
            <input type="file" ref="fileInput" accept="image/*" class="form-control" />
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="closeUploadModal">{{ t('common.cancel') }}</button>
          <button class="btn btn-primary" @click="handleUpload" :disabled="uploading">
            {{ uploading ? t('branch.patterns.uploading') : t('branch.patterns.confirmUpload') }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, reactive } from 'vue'
import { toast } from 'vue3-toastify'
import { useI18n } from 'vue-i18n'
import { getBranchPatterns, uploadBranchPattern, addPatternToBranch, removePatternFromBranch, type BranchPatternVO } from '@/api/branch-admin'
import { getPatterns, type PatternVO } from '@/api/pattern'

const { t } = useI18n()

// Extended Interface for UI
interface DisplayPattern extends PatternVO {
  isBranchPattern: boolean
}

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

// Data State
const loading = ref(false)
const allPatterns = ref<DisplayPattern[]>([])
const toggling = ref(false)

// Upload State
const showUploadModal = ref(false)
const uploading = ref(false)
const fileInput = ref<HTMLInputElement | null>(null)
const uploadForm = reactive({
  name: '',
  category: 'base'
})

// Lifecycle
onMounted(() => {
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    // 1. Get ALL system patterns
    const systemPatterns = await getPatterns()
    
    // 2. Get patterns already associated with this branch
    const branchPatterns = await getBranchPatterns()
    const branchPatternIds = new Set(branchPatterns.map(p => p.id))

    // 3. Merge data
    allPatterns.value = systemPatterns.map(p => ({
      ...p,
      isBranchPattern: branchPatternIds.has(p.id)
    }))
  } catch (e) {
    console.error(e)
    toast.error(t('branch.patterns.messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

const filteredItems = computed(() => {
  return allPatterns.value.filter(p => p.category === activeCategory.value)
})

function getCategoryName(id: string) {
  return categories.value.find(c => c.id === id)?.name || id
}

function handleImageError(e: Event) {
  const target = e.target as HTMLImageElement
  target.src = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIyNCIgaGVpZ2h0PSIyNCIgdmlld0JveD0iMCAwIDI0IDI0IiBmaWxsPSJub25lIiBzdHJva2U9IiNjY2MiIHN0cm9rZS13aWR0aD0iMiIgc3Ryb2tlLWxpbmVjYXA9InJvdW5kIiBzdHJva2UtbGluZWpvaW49InJvdW5kIj48cmVjdCB4PSIzIiB5PSIzIiB3aWR0aD0iMTgiIGhlaWdodD0iMTgiIHJ4PSIyIiByeT0iMiIvPjxjaXJjbGUgY3g9IjguNSIgY3k9IjguNSIgcj0iMS41Ii8+PHBvbHlsaW5lIHBvaW50cz0iMjEgMTUgMTYgMTAgNSAyMSIvPjwvc3ZnPg=='
  target.style.opacity = '0.5'
}

// Toggle Logic
async function handleAddToBranch(item: DisplayPattern) {
  toggling.value = true
  try {
    await addPatternToBranch(item.id)
    item.isBranchPattern = true
    toast.success(t('branch.patterns.messages.addSuccess'))
  } catch (e) {
    console.error(e)
    toast.error(t('branch.patterns.messages.addFail'))
  } finally {
    toggling.value = false
  }
}

async function handleRemoveFromBranch(item: DisplayPattern) {
  toggling.value = true
  try {
    await removePatternFromBranch(item.id)
    item.isBranchPattern = false
    toast.success(t('branch.patterns.messages.removeSuccess'))
  } catch (e) {
    console.error(e)
    toast.error(t('branch.patterns.messages.removeFail'))
  } finally {
    toggling.value = false
  }
}

// Upload Logic
function openUploadModal() {
  showUploadModal.value = true
  uploadForm.name = ''
  uploadForm.category = activeCategory.value
  if (fileInput.value) fileInput.value.value = ''
}

function closeUploadModal() {
  showUploadModal.value = false
}

async function handleUpload() {
  const file = fileInput.value?.files?.[0]
  if (!file) {
    toast.warning(t('branch.info.messages.selectFile'))
    return
  }
  if (!uploadForm.name) {
    toast.warning(t('branch.info.messages.enterName'))
    return
  }

  uploading.value = true
  try {
    await uploadBranchPattern(file, {
      name: uploadForm.name,
      category: uploadForm.category
    })
    
    // Switch to the category of the uploaded item so the user sees it immediately
    activeCategory.value = uploadForm.category

    toast.success(t('branch.info.messages.uploadSuccess'))
    closeUploadModal()
    loadData() // Reload to show new item
  } catch (e) {
    console.error(e)
    toast.error(t('branch.info.messages.uploadFail'))
  } finally {
    uploading.value = false
  }
}
</script>

<style scoped>
.branch-patterns {
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
  height: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  font-size: var(--font-size-2xl);
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.header-actions {
  display: flex;
  gap: var(--space-2);
}

.tabs {
  display: flex;
  gap: var(--space-2);
  border-bottom: 1px solid var(--border-color);
  padding-bottom: var(--space-2);
  overflow-x: auto;
}

.tab-item {
  padding: var(--space-2) var(--space-4);
  border: none;
  background: none;
  color: var(--text-secondary);
  cursor: pointer;
  border-radius: var(--radius-md);
  font-weight: 500;
  white-space: nowrap;
  transition: all 0.2s;
}

.tab-item:hover {
  background-color: var(--bg-secondary);
  color: var(--text-primary);
}

.tab-item.active {
  background-color: var(--primary-color-light);
  color: var(--primary-color);
}

.content-area {
  flex: 1;
  overflow-y: auto;
  min-height: 400px;
  display: flex;
  flex-direction: column;
}

.loading-state, .empty-state {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-secondary);
  font-size: var(--font-size-lg);
}

.grid-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: var(--space-4);
  padding: var(--space-4);
}

.grid-item {
  background-color: var(--bg-primary);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-lg);
  overflow: hidden;
  transition: all 0.2s;
  display: flex;
  flex-direction: column;
  position: relative;
}

.grid-item.is-selected {
  border-color: var(--primary-color);
  background-color: var(--bg-secondary);
}

.grid-item:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.item-preview {
  aspect-ratio: 1;
  background-color: var(--bg-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  position: relative;
}

.item-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-placeholder {
  color: var(--text-tertiary);
  font-size: var(--font-size-sm);
}

.selection-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  background-color: var(--success-color);
  color: white;
  padding: 4px 8px;
  border-radius: var(--radius-sm);
  font-size: 0.75rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 4px;
  box-shadow: var(--shadow-sm);
}

.item-info {
  padding: var(--space-3);
  border-top: 1px solid var(--border-color);
  flex: 1;
}

.item-name {
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: var(--space-1);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.item-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: var(--font-size-sm);
  color: var(--text-tertiary);
}

.item-actions {
  padding: var(--space-2);
  border-top: 1px solid var(--border-color);
  display: flex;
  gap: var(--space-2);
}

.full-width {
  width: 100%;
}

.btn-outline-danger {
  background: transparent;
  border: 1px solid var(--danger-color);
  color: var(--danger-color);
}
.btn-outline-danger:hover {
  background: var(--danger-color);
  color: white;
}

/* Modal Styles */
.modal-backdrop {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-dialog {
  background-color: var(--bg-primary);
  border-radius: var(--radius-lg);
  width: 100%;
  max-width: 500px;
  box-shadow: var(--shadow-xl);
  display: flex;
  flex-direction: column;
  max-height: 90vh;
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
  font-weight: 600;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: var(--text-secondary);
}

.modal-body {
  padding: var(--space-4);
  overflow-y: auto;
}

.modal-footer {
  padding: var(--space-4);
  border-top: 1px solid var(--border-color);
  display: flex;
  justify-content: flex-end;
  gap: var(--space-2);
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

.form-control {
  width: 100%;
  padding: var(--space-2) var(--space-3);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  font-size: var(--font-size-base);
}
</style>