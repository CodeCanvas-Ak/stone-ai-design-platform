<template>
  <div class="log-viewer">
    <div class="page-header">
      <h1 class="page-title">{{ t('admin.log.title') }}</h1>
      <button class="btn btn-danger" @click="handleClearLogs" :disabled="logs.length === 0">
        🗑️ {{ t('admin.log.clear') }}
      </button>
    </div>

    <div class="card">
      <div class="filters-bar">
        <div class="filter-group">
          <label>{{ t('admin.log.level') }}:</label>
          <select v-model="filters.level" class="form-control">
            <option value="">{{ t('admin.log.levels.all') }}</option>
            <option value="info">{{ t('admin.log.levels.info') }}</option>
            <option value="warning">{{ t('admin.log.levels.warning') }}</option>
            <option value="error">{{ t('admin.log.levels.error') }}</option>
          </select>
        </div>

        <div class="filter-group">
          <label>{{ t('admin.log.module') }}:</label>
          <select v-model="filters.module" class="form-control">
            <option value="">{{ t('admin.log.levels.all') }}</option>
            <option v-for="mod in uniqueModules" :key="mod" :value="mod">{{ mod }}</option>
          </select>
        </div>

        <div class="filter-group search-group">
          <div class="search-input-wrapper">
            <input
              v-model="filters.keyword"
              class="form-control with-icon"
              :placeholder="t('admin.log.searchPlaceholder')"
            />
            <svg
              class="search-icon"
              width="16"
              height="16"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
            >
              <circle cx="11" cy="11" r="8"></circle>
              <line x1="21" y1="21" x2="16.65" y2="16.65"></line>
            </svg>
          </div>
        </div>
      </div>

      <div v-if="loading" class="loading-state">{{ t('admin.log.loading') }}</div>

      <div v-else-if="filteredLogs.length === 0" class="empty-state">
        {{ t('admin.log.empty') }}
      </div>

      <div v-else class="table-container">
        <table class="data-table">
          <thead>
            <tr>
              <th>{{ t('admin.log.columns.time') }}</th>
              <th>{{ t('admin.log.columns.level') }}</th>
              <th>{{ t('admin.log.columns.module') }}</th>
              <th>{{ t('admin.log.columns.action') }}</th>
              <th>{{ t('admin.log.columns.operator') }}</th>
              <th>{{ t('admin.log.columns.details') }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="log in paginatedLogs" :key="log.id">
              <td class="timestamp">{{ log.timestamp }}</td>
              <td>
                <span class="log-level" :class="log.level">
                  {{ log.level.toUpperCase() }}
                </span>
              </td>
              <td>{{ log.module }}</td>
              <td>{{ log.action }}</td>
              <td>{{ log.operator }}</td>
              <td class="message" :title="log.message">{{ log.message }}</td>
            </tr>
          </tbody>
        </table>

        <div class="pagination">
          <button
            class="btn-page"
            :disabled="currentPage === 1"
            @click="currentPage--"
          >
            {{ t('admin.log.pagination.prevPage') }}
          </button>
          <span class="page-info">{{ t('admin.log.pagination.pageInfo', { current: currentPage, total: totalPages }) }}</span>
          <button
            class="btn-page"
            :disabled="currentPage === totalPages"
            @click="currentPage++"
          >
            {{ t('admin.log.pagination.nextPage') }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, reactive } from 'vue';
import { getSystemLogs, clearSystemLogs, type SystemLogEntity } from '@/api/admin';
import { toast } from 'vue3-toastify';
import { useI18n } from 'vue-i18n';

const { t } = useI18n();
const logs = ref<SystemLogEntity[]>([]);
const loading = ref(false);
const currentPage = ref(1);
const pageSize = 10;

const filters = reactive({
  level: '',
  module: '',
  keyword: ''
});

const uniqueModules = computed(() => {
  return Array.from(new Set(logs.value.map(log => log.module))).sort();
});

const filteredLogs = computed(() => {
  return logs.value.filter(log => {
    const matchLevel = !filters.level || log.level === filters.level;
    const matchModule = !filters.module || log.module === filters.module;
    const matchKeyword = !filters.keyword ||
      log.message.includes(filters.keyword) ||
      log.operator.includes(filters.keyword);
    return matchLevel && matchModule && matchKeyword;
  });
});

const totalPages = computed(() => Math.ceil(filteredLogs.value.length / pageSize) || 1);

const paginatedLogs = computed(() => {
  const start = (currentPage.value - 1) * pageSize;
  return filteredLogs.value.slice(start, start + pageSize);
});

onMounted(loadData);

async function loadData() {
  loading.value = true;
  try {
    logs.value = await getSystemLogs();
  } catch (e) {
    toast.error(t('admin.log.messages.loadFailed'));
  } finally {
    loading.value = false;
  }
}

async function handleClearLogs() {
  if (!confirm(t('admin.log.clearConfirm'))) return;

  try {
    await clearSystemLogs();
    toast.success(t('admin.log.messages.clearSuccess'));
    await loadData();
  } catch (e) {
    toast.error(t('admin.log.messages.clearFailed'));
  }
}
</script>

<style scoped>
.page-header {
  margin-bottom: var(--space-6);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  font-size: var(--font-size-xl);
  font-weight: 600;
  margin: 0;
}

.filters-bar {
  display: flex;
  gap: var(--space-4);
  margin-bottom: var(--space-4);
  padding-bottom: var(--space-4);
  border-bottom: 1px solid var(--border-color);
  flex-wrap: wrap;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: var(--space-2);
}

.search-group {
  margin-left: auto;
}

.form-control {
  padding: var(--space-2);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  font-size: var(--font-size-sm);
}

.btn-danger {
  background-color: #ef4444;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: var(--radius-md);
  cursor: pointer;
}

.btn-danger:hover {
  background-color: #dc2626;
}

.btn-danger:disabled {
  background-color: #fca5a5;
  cursor: not-allowed;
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
  white-space: nowrap;
}

.data-table th {
  background-color: var(--bg-secondary);
  font-weight: 600;
  color: var(--text-secondary);
}

.timestamp {
  font-family: monospace;
  color: var(--text-secondary);
}

.log-level {
  font-size: 11px;
  font-weight: 700;
  padding: 2px 6px;
  border-radius: 4px;
}

.log-level.info {
  background-color: #e0f2fe;
  color: #0369a1;
}

.log-level.warning {
  background-color: #fef3c7;
  color: #92400e;
}

.log-level.error {
  background-color: #fee2e2;
  color: #991b1b;
}

.message {
  max-width: 300px;
  overflow: hidden;
  text-overflow: ellipsis;
  color: var(--text-secondary);
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: var(--space-4);
  margin-top: var(--space-4);
}

.btn-page {
  padding: 6px 12px;
  border: 1px solid var(--border-color);
  background: white;
  border-radius: var(--radius-md);
  cursor: pointer;
}

.btn-page:disabled {
  background-color: var(--bg-secondary);
  color: var(--text-disabled);
  cursor: not-allowed;
}

.empty-state {
  text-align: center;
  padding: var(--space-8);
  color: var(--text-secondary);
}

.search-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.form-control.with-icon {
  padding-right: 30px;
}

.search-icon {
  position: absolute;
  right: 8px;
  pointer-events: none;
  color: #9ca3af;
}
</style>
