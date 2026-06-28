<template>
  <div class="order-list-page container">
    <div class="header-actions">
      <h2 class="page-title">{{ t('order.title') }}</h2>
      <button class="btn btn-primary" @click="handleCreateOrder">
        + {{ t('order.new') }}
      </button>
    </div>

    <div class="card filter-card">
      <div class="search-box">
        <input
          v-model="searchKeyword"
          type="text"
          class="form-control"
          :placeholder="t('order.searchPlaceholder')"
        />
        <select v-model="filterStatus" class="form-control" style="width: 150px;">
          <option value="">{{ t('order.status.all') }}</option>
          <option value="pending">{{ t('order.status.pending') }}</option>
          <option value="production">{{ t('order.status.production') }}</option>
          <option value="completed">{{ t('order.status.completed') }}</option>
        </select>
      </div>
    </div>

    <div class="card table-card">
      <div v-if="loading" class="loading-state">{{ t('common.loading') }}</div>

      <table v-else class="data-table">
        <thead>
          <tr>
            <th>{{ t('order.fields.contractNo') }}</th>
            <th>{{ t('order.fields.createdAt') }}</th>
            <th>{{ t('order.fields.client') }}</th>
            <th>{{ t('order.fields.salesperson') }}</th>
            <th>{{ t('order.fields.cemetery') }}</th>
            <th>{{ t('order.fields.amount') }}</th>
            <th>{{ t('order.fields.status') }}</th>
            <th>{{ t('order.fields.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="order in filteredOrders" :key="order.id">
            <td class="font-mono">{{ order.contractNo }}</td>
            <td>{{ order.orderDate }}</td>
            <td style="font-weight: 600;">
              <div>{{ order.familyName }}</div>
              <div class="text-xs text-muted" v-if="order.customerAccount">({{ order.customerAccount }})</div>
            </td>
            <td>
              <div v-if="order.salespersonAccount">{{ order.salespersonAccount }}</div>
              <div v-else class="text-xs text-muted">-</div>
            </td>
            <td>
              <div class="text-sm">{{ order.cemetery }}</div>
              <div class="text-xs text-muted">{{ order.garden }}-{{ order.lot }}</div>
            </td>
            <td>
              <div>¥{{ order.totalAmount.toLocaleString() }}</div>
              <div class="text-xs" :class="order.paidAmount >= order.totalAmount ? 'text-success' : 'text-warning'">
                {{ order.paidAmount >= order.totalAmount ? t('order.payment.paid') : `${t('order.payment.due')} ¥${order.totalAmount - order.paidAmount}` }}
              </div>
            </td>
            <td>
              <span class="status-badge" :class="order.status">
                {{ t(`order.status.${order.status}`) }}
              </span>
            </td>
            <td>
              <div class="action-buttons">
                <button v-if="canManage(order)" class="btn-text" @click="editOrder(order.id!)">{{ t('order.actions.edit') }}</button>
                <button v-else class="btn-text" @click="editOrder(order.id!)">{{ t('order.actions.view') }}</button>

                <button v-if="canManage(order)" class="btn-text danger" @click="removeOrder(order.id!)">{{ t('order.actions.delete') }}</button>
              </div>
            </td>
          </tr>
          <tr v-if="filteredOrders.length === 0">
            <td colspan="7" class="empty-text">{{ t('order.messages.empty') }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { getOrderList, deleteOrder } from '@/api/order';
import type { OrderForm } from '@/types/order';
import { toast } from 'vue3-toastify';
import { useAuthStore } from '@/stores/auth';

const router = useRouter();
const { t } = useI18n();
const authStore = useAuthStore();
const loading = ref(false);
const orders = ref<OrderForm[]>([]);
const searchKeyword = ref('');
const filterStatus = ref('');

const filteredOrders = computed(() => {
  return orders.value.filter(order => {
    const search = searchKeyword.value.toLowerCase();
    const matchSearch =
      (order.contractNo || '').toLowerCase().includes(search) ||
      (order.familyName || '').toLowerCase().includes(search) ||
      (order.cemetery || '').toLowerCase().includes(search);
    const matchStatus = !filterStatus.value || order.status === filterStatus.value;
    return matchSearch && matchStatus;
  });
});

const loadData = async () => {
  loading.value = true;
  try {
    const params: any = {};
    if (authStore.isCustomer) {
      if (!authStore.user?.userId) {
        // 如果是客户但没有 userId，可能登录状态异常，暂不加载数据
        console.warn('User ID missing for customer');
        orders.value = [];
        return;
      }
      params.customerId = authStore.user?.userId;
    } else if (authStore.isSalesperson) {
      // 销售员可以看到所有订单，不再限制只能看自己的
      // if (authStore.user?.userId) {
      //    params.salespersonId = authStore.user?.userId;
      // }
    }
    orders.value = await getOrderList(params);
  } catch (e) {
    console.error('Failed to load orders:', e);
    toast.error(t('order.messages.loadError'));
  } finally {
    loading.value = false;
  }
};

const handleCreateOrder = () => {
  if (authStore.isCustomer) {
    // 客户只能通过选择设计来创建订单，不能直接创建空白订单
    toast.info(t('order.messages.createHint'));
    router.push('/design');
  } else {
    // 销售员或管理员可以直接创建（如果允许的话）
    router.push('/orders/create');
  }
};

const editOrder = (id: string) => {
  router.push(`/orders/${id}`);
};

const removeOrder = async (id: string) => {
  if(!confirm(t('order.deleteConfirm'))) return;
  try {
    await deleteOrder(id);
    toast.success(t('order.messages.deleteSuccess'));
    loadData(); // Reload
  } catch (e) {
    toast.error(t('order.messages.deleteError'));
  }
};


const canManage = (order: OrderForm) => {
  if (authStore.isAdmin) return true;
  if (authStore.isSalesperson) return true;
  if (authStore.isCustomer) {
    return order.status === 'draft';
  }
  return false;
};

onMounted(() => {
  loadData();
});
</script>

<style scoped>
.order-list-page {
  padding-top: 100px; /* Increased padding for header */
  padding-bottom: var(--space-8);
}

.header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-4);
}

.page-title {
  font-size: var(--font-size-2xl);
  color: var(--text-primary);
  margin: 0;
}

.filter-card {
  padding: var(--space-4);
  margin-bottom: var(--space-4);
}

.search-box {
  display: flex;
  gap: var(--space-4);
}

.table-card {
  padding: 0;
  overflow: hidden;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th, .data-table td {
  padding: var(--space-4);
  text-align: left;
  border-bottom: 1px solid var(--border-light);
}

.data-table th {
  background: var(--bg-secondary);
  font-weight: 600;
  color: var(--text-secondary);
  font-size: var(--font-size-sm);
}

.font-mono {
  font-family: monospace;
  color: var(--text-secondary);
}

.text-sm { font-size: 13px; }
.text-xs { font-size: 12px; }
.text-muted { color: var(--text-muted); }
.text-success { color: #28a745; }
.text-warning { color: #ffc107; }

.status-badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}
.status-badge.pending { background: #fff3cd; color: #856404; }
.status-badge.production { background: #cce5ff; color: #004085; }
.status-badge.completed { background: #d4edda; color: #155724; }
.status-badge.cancelled { background: #f8d7da; color: #721c24; }

.action-buttons {
  display: flex;
  gap: 8px;
}

.btn-text {
  background: none;
  border: none;
  color: var(--accent-ochre);
  cursor: pointer;
  padding: 0;
  font-size: 13px;
}

.btn-text:hover { text-decoration: underline; }
.btn-text.danger { color: #dc3545; }

.loading-state, .empty-text {
  padding: var(--space-8);
  text-align: center;
  color: var(--text-secondary);
}
</style>
