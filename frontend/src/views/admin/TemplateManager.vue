<template>
  <div class="template-manager">
    <div class="page-header">
      <h1 class="page-title">{{ t('admin.template.title') }}</h1>
      <div class="header-actions">
        <button class="btn btn-secondary" @click="loadData" :disabled="loading">
          <span class="icon">🔄</span> {{ t('admin.template.refresh') }}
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
      <div v-if="loading" class="loading-state">{{ t('admin.template.messages.loading') }}</div>

      <div v-else-if="filteredItems.length === 0" class="empty-state">
        {{ t('admin.template.empty') }}
      </div>

      <div v-else>
        <div class="grid-container">
          <div
            v-for="item in paginatedItems"
            :key="item.uniqueKey"
            class="grid-item"
            :class="{ 'is-synced': item.isSynced, 'is-local': !item.isSynced }"
          >
            <!-- Preview -->
            <div class="item-preview">
              <img
                v-if="item.previewUrl"
                :src="item.previewUrl"
                loading="lazy"
                :alt="item.name"
              />
              <div v-else class="preview-placeholder">
                {{ item.name.charAt(0) }}
              </div>

              <!-- Badges -->
              <div class="status-badge" :class="item.isSynced ? 'synced' : 'local'">
                {{ item.isSynced ? t('admin.template.status.synced') : t('admin.template.status.local') }}
              </div>
            </div>

            <!-- Info -->
            <div class="item-info">
              <div class="item-name" :title="item.name">{{ item.name }}</div>
              <div class="item-meta">
                <span v-if="item.isSynced" class="item-id">ID: {{ item.remoteId }}</span>
              </div>
            </div>

            <!-- Actions -->
            <div class="item-actions">
              <button
                v-if="!item.isSynced"
                class="btn-sm btn-primary full-width"
                @click="syncSingle(item)"
                :disabled="syncing"
              >
                {{ t('admin.template.actions.sync') }}
              </button>
              <button
                v-if="item.isSynced && item.remoteId"
                class="btn-sm btn-danger full-width"
                @click="handleDelete(item.remoteId)"
              >
                {{ t('admin.template.actions.delete') }}
              </button>
            </div>
          </div>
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
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { toast } from 'vue3-toastify'
import { useAuthStore } from '@/stores/auth'
import { useLocalPatterns, type LocalLibraryItem } from '@/composables/useLocalPatterns'
import { getPatterns, uploadPattern, deletePattern, type PatternVO } from '@/api/pattern'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

// Auth
const authStore = useAuthStore()

// Categories
const categories = computed(() => [
  { id: 'base', name: t('admin.template.tabs.base') },
  { id: 'tablet', name: t('admin.template.tabs.tablet') },
  { id: 'vase', name: t('admin.template.tabs.vase') },
  { id: 'ceramic', name: t('admin.template.tabs.ceramic') },
  { id: 'texture', name: t('admin.template.tabs.texture') },
  { id: 'art', name: t('admin.template.tabs.art') },
])
const activeCategory = ref('base')

// Data State
const loading = ref(false)
const syncing = ref(false)
const remotePatterns = ref<PatternVO[]>([])
const { localPatterns } = useLocalPatterns()

// Combined Item Type
interface CombinedItem {
  uniqueKey: string
  name: string
  category: string
  previewUrl: string
  isSynced: boolean
  remoteId?: string
  localPath?: string
}

// Lifecycle
onMounted(() => {
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    remotePatterns.value = await getPatterns()
  } catch (e) {
    console.error(e)
    toast.error(t('admin.template.messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

// Computed: Merge Local and Remote
const mergedItems = computed<CombinedItem[]>(() => {
  const map = new Map<string, CombinedItem>()

  // 1. Process Local Items
  localPatterns.value.forEach(local => {
    const key = `local-${local.path}`
    // Try to find matching remote item by Name + Category
    const remoteMatch = remotePatterns.value.find(
      r => r.name === local.name && r.category === local.category
    )

    map.set(key, {
      uniqueKey: key,
      name: local.name,
      category: local.category,
      previewUrl: local.url,
      isSynced: !!remoteMatch,
      remoteId: remoteMatch?.id,
      localPath: local.path
    })
  })

  // 2. Process Remote Items (that were not matched to local)
  remotePatterns.value.forEach(remote => {
    // Check if we already "used" this remote item in a match
    // Reverse check: is there a local item with this name/cat?
    const localMatch = localPatterns.value.find(
      l => l.name === remote.name && l.category === remote.category
    )

    if (!localMatch) {
      // Remote only item
      map.set(`remote-${remote.id}`, {
        uniqueKey: `remote-${remote.id}`,
        name: remote.name,
        category: remote.category,
        previewUrl: remote.imageUrl, // Assuming imageUrl is accessible
        isSynced: true,
        remoteId: remote.id
      })
    }
  })

  return Array.from(map.values())
})

const filteredItems = computed(() => {
  return mergedItems.value.filter(i => i.category === activeCategory.value)
})

// Pagination
const currentPage = ref(1)
const pageSize = ref(20)

const paginatedItems = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredItems.value.slice(start, end)
})

const totalPages = computed(() => Math.ceil(filteredItems.value.length / pageSize.value))

watch(activeCategory, () => {
  currentPage.value = 1
})

// Actions
async function syncSingle(item: CombinedItem) {
  if (!item.localPath || !item.previewUrl) return

  syncing.value = true
  try {
    // Fetch blob
    const res = await fetch(item.previewUrl)
    const blob = await res.blob()
    const file = new File([blob], item.name, { type: blob.type })

    await uploadPattern(file, {
      name: item.name,
      category: item.category,
      createdBy: authStore.user?.userId
    })

    toast.success(t('admin.template.messages.syncSuccess', { name: item.name }))
    await loadData() // Refresh
  } catch (e) {
    console.error(e)
    toast.error(t('admin.template.messages.syncFailed', { name: item.name }))
  } finally {
    syncing.value = false
  }
}

async function handleDelete(id: string) {
  if (!confirm(t('admin.template.messages.deleteConfirm'))) return
  try {
    await deletePattern(id)
    toast.success(t('admin.template.messages.deleteSuccess'))
    loadData()
  } catch (e) {
    toast.error(t('admin.template.messages.deleteFailed'))
  }
}
</script>

<style scoped>
.template-manager {
  padding: 24px;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  border-bottom: 1px solid var(--border-color);
  padding-bottom: 8px;
}

.tab-item {
  padding: 8px 16px;
  border: none;
  background: none;
  cursor: pointer;
  font-size: 14px;
  color: var(--text-secondary);
  border-radius: 4px;
}

.tab-item.active {
  background-color: var(--primary-color);
  color: white;
}

.content-area {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
}

.grid-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 24px;
}

.grid-item {
  border: 1px solid var(--border-color);
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.2s;
  background: white;
}

.grid-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.item-preview {
  height: 160px;
  background: #f3f4f6;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.item-preview img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

.preview-placeholder {
  font-size: 48px;
  color: #d1d5db;
  text-transform: uppercase;
}

.status-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 10px;
  color: white;
}

.status-badge.synced {
  background-color: #10b981; /* Green */
}

.status-badge.local {
  background-color: #f59e0b; /* Orange */
}

.item-info {
  padding: 12px;
  border-top: 1px solid var(--border-color);
}

.item-name {
  font-weight: 500;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.item-meta {
  font-size: 12px;
  color: var(--text-secondary);
  display: flex;
  justify-content: space-between;
}

.item-actions {
  padding: 8px 12px 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.full-width {
  width: 100%;
}

.empty-state {
  text-align: center;
  padding: 48px;
  color: var(--text-secondary);
}

.pagination-controls {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: var(--space-3);
  margin-top: var(--space-4);
  padding-top: var(--space-4);
  border-top: 1px solid var(--border-color);
}

.page-info {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}
</style>
