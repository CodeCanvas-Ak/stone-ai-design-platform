<template>
  <div class="order-detail-page container">
    <div class="header-actions">
      <button class="btn btn-secondary" @click="router.back()">← {{ t('order.actions.back') }}</button>
      <div class="right-actions">
        <button v-if="canSubmit" class="btn btn-success" :disabled="saving" @click="handleSubmit">
          {{ saving ? t('order.actions.submitting') : t('order.actions.submitToSales') }}
        </button>
        <button class="btn btn-secondary" @click="handlePrint">{{ t('order.actions.printContract') }}</button>
        <button class="btn btn-primary" :disabled="saving" @click="handleSave">
          {{ saving ? t('order.actions.saving') : t('order.actions.save') }}
        </button>
      </div>
    </div>

    <div class="card form-card" id="printable-area">
      <div class="form-title">{{ t('order.contractTitle') }}</div>

      <div class="form-section grid-3">
        <div class="form-group">
          <label class="form-label">{{ t('order.fields.contractNo') }}</label>
          <input v-model="form.contractNo" class="form-control no-print" readonly />
          <div class="print-only form-value">{{ form.contractNo }}</div>
        </div>
        <div class="form-group">
          <label class="form-label">{{ t('order.fields.orderDate') }}</label>
          <input v-model="form.orderDate" type="date" class="form-control no-print" :disabled="!canEdit" />
          <div class="print-only form-value">{{ form.orderDate }}</div>
        </div>
        <div class="form-group">
          <label class="form-label text-red">{{ t('order.fields.familyName') }}</label>
          <input v-model="form.familyName" class="form-control no-print" placeholder="例: Martincz" :disabled="!canEdit" />
          <div class="print-only form-value">{{ form.familyName }}</div>
        </div>
      </div>

      <!-- Salesperson Selection for Customer -->
      <div v-if="authStore.isCustomer && availableSalespersons.length > 1" class="form-section">
         <div class="form-group" style="max-width: 300px;">
           <label class="form-label text-red">{{ t('order.fields.salesperson') || 'Sales Advisor' }}</label>
           <select v-model="form.salespersonId" class="form-control">
             <option v-for="sp in availableSalespersons" :key="sp.id" :value="sp.id">
               {{ sp.account }} {{ sp.phone ? `(${sp.phone})` : '' }}
             </option>
           </select>
         </div>
      </div>

      <!-- Customer Selection for Salesperson -->
      <div v-if="authStore.isSalesperson && availableCustomers.length > 0 && isNew" class="form-section">
         <div class="form-group" style="max-width: 300px;">
           <label class="form-label text-red">{{ t('order.fields.client') || 'Customer' }}</label>
           <select v-model="form.customerId" class="form-control" @change="onCustomerSelect">
             <option value="" disabled>{{ t('order.modal.select') }}</option>
             <option v-for="c in availableCustomers" :key="c.id" :value="c.id">
               {{ c.account }} {{ c.phone ? `(${c.phone})` : '' }}
             </option>
           </select>
         </div>
      </div>

      <div class="form-section">
        <h3 class="section-title">{{ t('order.fields.locationTitle') }}</h3>
        <div class="grid-2">
          <div class="form-group full-width">
            <label class="form-label">{{ t('order.fields.cemetery') }}</label>
            <select v-model="form.cemetery" class="form-control no-print" :disabled="!canEdit">
              <option value="" disabled>{{ t('order.modal.select') }}</option>
              <option v-for="item in cemeteries" :key="item" :value="item">{{ item }}</option>
            </select>
            <div class="print-only form-value">{{ form.cemetery }}</div>
          </div>
          <div class="grid-4 full-width-grid">
            <div class="form-group">
              <label class="form-label text-red">{{ t('order.fields.garden') }}</label>
              <select v-model="form.garden" class="form-control no-print" :disabled="!canEdit">
                <option value="" disabled>{{ t('order.modal.select') }}</option>
                <option v-for="item in gardens" :key="item" :value="item">{{ item }}</option>
              </select>
              <div class="print-only form-value">{{ form.garden }}</div>
            </div>
            <div class="form-group">
              <label class="form-label">{{ t('order.fields.lot') }}</label>
              <select v-model="form.lot" class="form-control no-print" :disabled="!canEdit">
                <option value="" disabled>{{ t('order.modal.select') }}</option>
                <option v-for="item in lots" :key="item" :value="item">{{ item }}</option>
              </select>
              <div class="print-only form-value">{{ form.lot }}</div>
            </div>
            <div class="form-group">
              <label class="form-label">{{ t('order.fields.row') }}</label>
              <select v-model="form.row" class="form-control no-print" :disabled="!canEdit">
                <option value="" disabled>{{ t('order.modal.select') }}</option>
                <option v-for="item in rows" :key="item" :value="item">{{ item }}</option>
              </select>
              <div class="print-only form-value">{{ form.row }}</div>
            </div>
            <div class="form-group">
              <label class="form-label">{{ t('order.fields.space') }}</label>
              <select v-model="form.space" class="form-control no-print" :disabled="!canEdit">
                <option value="" disabled>{{ t('order.modal.select') }}</option>
                <option v-for="item in spaces" :key="item" :value="item">{{ item }}</option>
              </select>
              <div class="print-only form-value">{{ form.space }}</div>
            </div>
          </div>
        </div>
      </div>

      <hr class="divider" />

      <div class="form-section">
        <!-- Salesperson banner removed as requested -->
        <h3 class="section-title">{{ t('order.fields.monumentDetails') }}</h3>

        <div class="item-row">
          <span class="item-label">1. {{ t('order.fields.tablet') }}:</span>
          <input v-model="tabletItem.description" class="form-control flex-2 no-print" :placeholder="t('order.placeholders.shapeDesc')" :disabled="!canEdit || authStore.isCustomer" />
          <div class="print-only form-value flex-2">{{ tabletItem.description }}</div>
          <input v-model="tabletItem.color" class="form-control flex-1 no-print" :placeholder="t('order.placeholders.stoneColor')" :disabled="!canEdit || authStore.isCustomer" />
          <div class="print-only form-value flex-1">{{ tabletItem.color }}</div>
        </div>

        <div class="item-row">
          <span class="item-label">2. {{ t('order.fields.base') }}:</span>
          <input v-model="baseItem.description" class="form-control flex-2 no-print" :placeholder="t('order.placeholders.description')" :disabled="!canEdit || authStore.isCustomer" />
          <div class="print-only form-value flex-2">{{ baseItem.description }}</div>
          <input v-model="baseItem.color" class="form-control flex-1 no-print" :placeholder="t('order.placeholders.stoneColor')" :disabled="!canEdit || authStore.isCustomer" />
          <div class="print-only form-value flex-1">{{ baseItem.color }}</div>
        </div>

        <div class="item-row">
          <span class="item-label">3. {{ t('order.fields.vase') }}:</span>
          <input v-model="vaseItem.size" class="form-control flex-1 no-print" :placeholder="t('order.placeholders.size')" :disabled="authStore.isCustomer" />
          <div class="print-only form-value flex-1">{{ vaseItem.size }}</div>
          <input v-model="vaseItem.color" class="form-control flex-1 no-print" :placeholder="t('order.placeholders.color')" :disabled="authStore.isCustomer" />
          <div class="print-only form-value flex-1">{{ vaseItem.color }}</div>
        </div>

        <div class="form-group mt-2">
          <label class="form-label">{{ t('order.fields.otherParts') }}</label>
          <textarea v-model="otherItem.description" class="form-control no-print" rows="2" :disabled="authStore.isCustomer"></textarea>
          <div class="print-only form-text-content">{{ otherItem.description }}</div>
        </div>
      </div>

      <hr class="divider" />

      <div class="form-section">
        <h3 class="section-title">{{ t('order.fields.craftRequirements') }}</h3>

        <div class="check-row">
          <span class="check-label">{{ t('order.fields.lettering') }}:</span>
          <label class="checkbox-label"><input type="radio" v-model="form.letteringType" value="u-sunk"> {{ t('order.options.uSunk') }}</label>
          <label class="checkbox-label"><input type="radio" v-model="form.letteringType" value="v-sunk"> {{ t('order.options.vSunk') }}</label>
          <label class="checkbox-label"><input type="radio" v-model="form.letteringType" value="other"> {{ t('order.options.other') }}</label>
        </div>

        <div class="check-row">
          <span class="check-label">{{ t('order.fields.carving') }}:</span>
          <label class="checkbox-label"><input type="radio" v-model="form.carvingType" value="flat"> {{ t('order.options.flat') }}</label>
          <label class="checkbox-label"><input type="radio" v-model="form.carvingType" value="shaped"> {{ t('order.options.shaped') }}</label>
          <label class="checkbox-label"><input type="radio" v-model="form.carvingType" value="other"> {{ t('order.options.other') }}</label>
        </div>

        <div class="check-row">
          <span class="check-label">{{ t('order.fields.cameo') }}:</span>
          <label class="checkbox-label"><input type="checkbox" v-model="form.hasPhoto"> {{ t('order.fields.needCameo') }}</label>
          <select v-if="form.hasPhoto" v-model="form.cameoType" class="form-control inline-select no-print">
            <option value="ceramic">{{ t('order.options.ceramic') }}</option>
            <option value="stainless">{{ t('order.options.stainless') }}</option>
          </select>
          <span v-if="form.hasPhoto" class="print-only ml-2">
            {{ form.cameoType === 'ceramic' ? t('order.options.ceramic') : t('order.options.stainless') }}
          </span>
        </div>

         <div class="form-group mt-2">
          <label class="form-label">{{ t('order.fields.specialRequirements') }}</label>
          <textarea v-model="form.notes" class="form-control no-print" rows="3" :placeholder="t('order.placeholders.specialReq')"></textarea>
          <div class="print-only form-text-content">{{ form.notes }}</div>
        </div>
      </div>

      <div class="form-section avoid-break">
        <div class="section-header">
          <h3 class="section-title">{{ t('order.fields.designPreview') }}</h3>
          <button class="btn btn-sm btn-outline no-print" @click="openDesignSelector" :disabled="!canEdit">
            {{ form.designId ? t('order.actions.changeDesign') : t('order.actions.selectDesign') }}
          </button>
        </div>

        <div v-if="designImage" class="design-preview-container">
          <img :src="designImage" alt="Design Preview" class="design-image" />
        </div>
        <div v-else-if="form.designId" class="no-design-placeholder">
          <div v-if="designImage === ''" class="loading-hint">
             {{ t('order.messages.noPreview') }}
             <div class="text-xs text-gray-400 mt-1">ID: {{ form.designId }}</div>
          </div>
          <div class="preview-hint">{{ t('order.messages.regeneratePreview') }}</div>
        </div>
        <div v-else class="no-design-placeholder no-print">
          {{ t('order.messages.noDesignLinked') }}
        </div>
      </div>

      <div class="form-footer">
        <!-- Salesperson banner removed as requested -->
        <div class="amount-group">
          <div class="form-group">
            <label class="form-label">{{ t('order.fields.totalAmount') }}</label>
            <div class="input-prefix">¥</div>
            <input v-model.number="form.totalAmount" type="number" class="form-control no-print" :disabled="!canEdit || authStore.isCustomer" />
            <div class="print-only form-value">{{ form.totalAmount }}</div>
          </div>
          <div class="form-group">
            <label class="form-label">{{ t('order.fields.paidAmount') }}</label>
            <div class="input-prefix">¥</div>
            <input v-model.number="form.paidAmount" type="number" class="form-control no-print" :disabled="!canEdit || authStore.isCustomer" />
            <div class="print-only form-value">{{ form.paidAmount }}</div>
          </div>
        </div>
        <div class="status-group">
          <label class="form-label">{{ t('order.fields.status') }}</label>
          <select v-model="form.status" class="form-control status-select no-print" :disabled="authStore.isCustomer">
            <option value="pending">{{ t('order.status.pending') }}</option>
            <option value="production">{{ t('order.status.production') }}</option>
            <option value="completed">{{ t('order.status.completed') }}</option>
            <option value="cancelled">{{ t('order.status.cancelled') }}</option>
          </select>
          <div class="print-only">
            {{
              form.status === 'draft' ? t('order.status.draft') :
              form.status === 'pending' ? t('order.status.pending') :
              form.status === 'processing' ? t('order.status.processing') :
              form.status === 'production' ? t('order.status.production') :
              form.status === 'completed' ? t('order.status.completed') :
              form.status === 'cancelled' ? t('order.status.cancelled') : form.status
            }}
          </div>
        </div>
      </div>

    </div>

    <!-- Design Selector Modal -->
    <div v-if="showDesignSelector" class="modal-overlay" @click.self="showDesignSelector = false">
      <div class="modal-content">
        <div class="modal-header">
          <h3>{{ t('order.modal.selectDesign') }}</h3>
          <button class="close-btn" @click="showDesignSelector = false">×</button>
        </div>
        <div class="modal-body">
          <div v-if="loadingDesigns" class="loading">{{ t('order.modal.loading') }}</div>
          <div v-else-if="availableDesigns.length === 0" class="empty">{{ t('order.modal.noDesigns') }}</div>
          <div v-else class="design-grid">
            <div
              v-for="design in availableDesigns"
              :key="design.id"
              class="design-item"
              :class="{ active: design.id === form.designId }"
              @click="selectDesign(design)"
            >
              <div class="design-thumb">
                <img v-if="getThumbnail(design)" :src="getThumbnail(design)" />
                <div v-else class="no-thumb">{{ t('order.modal.noThumbnail') }}</div>
              </div>
              <div class="design-info">
                <div class="design-name">{{ design.name }}</div>
                <div class="design-date">{{ new Date(design.updateTime).toLocaleDateString() }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Salesperson Selector Modal -->
    <div v-if="showSalespersonModal" class="modal-overlay" @click.self="showSalespersonModal = false">
      <div class="modal-content" style="max-width: 400px;">
        <div class="modal-header">
          <h3>{{ t('order.modal.selectSales') }}</h3>
          <button class="close-btn" @click="showSalespersonModal = false">×</button>
        </div>
        <div class="modal-body">
          <div v-if="salespersonList.length === 0" class="loading">{{ t('order.modal.loading') }}</div>
          <div v-else class="form-group">
            <label class="form-label">{{ t('order.modal.selectSalesLabel') }}</label>
            <select v-model="selectedSalespersonId" class="form-control">
              <option value="" disabled>{{ t('order.modal.select') }}</option>
              <option v-for="sp in salespersonList" :key="sp.id" :value="sp.id">
                {{ sp.name }}
              </option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="showSalespersonModal = false">{{ t('order.modal.cancel') }}</button>
          <button class="btn btn-primary" :disabled="!selectedSalespersonId || sendingOrder" @click="confirmSendOrder">
            {{ sendingOrder ? t('order.modal.sending') : t('order.modal.confirmSend') }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import { getBranchListApi, getBranchesBySalespersonApi } from '@/api/branch';
import { getOrderById, saveOrder, submitOrder, getSalespersonList, sendOrderToSalesperson, type Salesperson } from '@/api/order';
import { getMySalesAdvisorsApi, getMyCustomersApi } from '@/api/user-branch';
import { getDesignById, listDesigns, type DesignEntity } from '@/api/design';
import type { OrderForm, OrderItem } from '@/types/order';
import { toast } from 'vue3-toastify';
import { useAuthStore } from '@/stores/auth';

const route = useRoute();
const router = useRouter();
const { t } = useI18n();
const authStore = useAuthStore();

console.log('OrderDetailPage setup started');

const saving = ref(false);
const designImage = ref<string>('');

// Design Selector State
const showDesignSelector = ref(false);
const availableDesigns = ref<DesignEntity[]>([]);
const loadingDesigns = ref(false);

// Salesperson Selector State
const showSalespersonModal = ref(false);
const salespersonList = ref<Salesperson[]>([]);
const selectedSalespersonId = ref('');
const sendingOrder = ref(false);
const availableSalespersons = ref<any[]>([]); // For customer to select their sales advisor
const availableCustomers = ref<any[]>([]); // For salesperson to select their customers

// Mock Data for Location Dropdowns
const cemeteries = ref<string[]>([]);
const gardens = ['Garden A', 'Garden B', 'Rose Garden', 'Eternal Peace', 'Angels Corner'];
const lots = Array.from({ length: 20 }, (_, i) => `${i + 1}`);
const rows = Array.from({ length: 10 }, (_, i) => String.fromCharCode(65 + i)); // A-J
const spaces = Array.from({ length: 50 }, (_, i) => `${i + 1}`);

const isNew = computed(() => route.params.id === 'create');

// 权限控制
const canEdit = computed(() => {
  if (isNew.value) return true; // 新建总是允许

  // 生产中、已完成、已取消的订单不可编辑内容
  if (['production', 'completed', 'cancelled'].includes(form.status)) {
    return false;
  }

  if (authStore.isAdmin) return true;
  if (authStore.isCustomer) {
    // 只能编辑自己的订单，且状态必须是草稿 (draft)
    // 如果是 pending, processing, production, completed, 则不可编辑
    if (['pending', 'processing', 'production', 'completed'].includes(form.status)) {
      return false;
    }
    return form.customerId === authStore.user?.userId;
  }
  // 销售员：允许编辑所有分配给自己的订单，或者如果是新建模式
  if (authStore.isSalesperson) {
    return true; // 允许销售员编辑订单详情
  }
  return false;
});

const canSubmit = computed(() => {
  // 客户且订单状态为草稿时可以提交
  return authStore.isCustomer && !isNew.value && form.id && form.customerId === authStore.user?.userId && form.status === 'draft';
});

const canProcess = computed(() => {
  // 销售员且订单已分配给自己
  return authStore.isSalesperson && form.salespersonId === authStore.user?.userId;
});

// 初始空表单
const form = reactive<OrderForm>({
  contractNo: '',
  orderDate: new Date().toISOString().split('T')[0],
  familyName: '',
  customerName: '',
  phone: '',
  cemetery: '',
  garden: '',
  lot: '',
  space: '',
  row: '',
  items: [],
  carvingType: 'flat',
  letteringType: 'v-sunk',
  highlighting: false,
  hasPhoto: false,
  totalAmount: 0,
  paidAmount: 0,
  status: 'draft', // 默认为草稿
  notes: ''
});

const generateContractNo = () => {
  const dateStr = new Date().toISOString().slice(0, 10).replace(/-/g, '');
  const randomSuffix = Math.floor(Math.random() * 10000).toString().padStart(4, '0');
  return `CNT-${dateStr}-${randomSuffix}`;
};

const confirmSendOrder = async () => {
  if (!selectedSalespersonId.value || !form.id) return;

  sendingOrder.value = true;
  try {
    await sendOrderToSalesperson(form.id, selectedSalespersonId.value);
    toast.success(t('order.messages.sendSuccess'));
    showSalespersonModal.value = false;
    // 刷新数据或返回列表
    router.replace('/orders');
  } catch (e) {
    toast.error(t('order.messages.sendError'));
  } finally {
    sendingOrder.value = false;
  }
};

const openSalespersonModal = async () => {
  showSalespersonModal.value = true;
  if (salespersonList.value.length === 0) {
    try {
      salespersonList.value = await getSalespersonList();
    } catch (e) {
      toast.error(t('order.messages.loadSalesError'));
    }
  }
};

// 辅助计算属性，方便绑定特定的 Item，实际保存时会同步回 form.items
const getItem = (type: string): OrderItem => {
  let item = form.items.find(i => i.type === type);
  if (!item) {
    item = { type: type as any, description: '', color: '' };
    form.items.push(item);
  }
  return item;
};

const tabletItem = computed(() => getItem('tablet'));
const baseItem = computed(() => getItem('base'));
const vaseItem = computed(() => getItem('vase'));
const otherItem = computed(() => getItem('other'));

// Ensure all item types exist in the form
const ensureItems = () => {
  const types = ['tablet', 'base', 'vase', 'other'];
  types.forEach(type => {
    if (!form.items.find(i => i.type === type)) {
      form.items.push({ type: type as any, description: '', color: '' });
    }
  });
};

onMounted(async () => {
  console.log('OrderDetailPage mounted', route.params, route.query);

  // Load cemeteries
  try {
    // Wait for salesperson to be set if available, otherwise load all
    // Logic moved to watcher/after salesperson resolution
  } catch (e) {
    console.error('Failed to load cemeteries', e);
  }

  // Ensure items exist on mount
  ensureItems();

  // 如果是新建且是客户，自动填充 customerId
  if (isNew.value) {
    // Auto-generate contract number for new orders
    if (!form.contractNo) {
      form.contractNo = generateContractNo();
    }

    // Initialize from query params regardless of role
    if (route.query.designId) {
      console.log('Found designId in query:', route.query.designId);
      form.designId = route.query.designId as string;
      try {
        const design = await getDesignById(form.designId);
        if (design) {
           const thumb = getThumbnail(design);
           if (thumb) {
             designImage.value = thumb;
           }
        }
      } catch (e) {
        console.error('Failed to load design info', e);
        toast.error('加载关联设计失败');
      }
    }

    // Check for salespersonId in query (passed from design page)
    if (route.query.salespersonId) {
       form.salespersonId = route.query.salespersonId as string;
    }

    if (authStore.isCustomer) {
      // 限制客户直接访问创建订单页面
      if (!route.query.designId) {
        toast.error(t('order.messages.noDesignLinked'));
        router.back();
        return;
      }
      form.customerId = authStore.user?.userId;
      form.customerName = authStore.user?.account || '';

      // Request 4: Status fixed to pending confirmation
      form.status = 'pending';

      // Request 3: Dynamic amount based on object count
      // Default base amount
      let baseAmount = 1000;
      let objectCount = 0;

      // Calculate object count from design config if available
      if (form.designId) {
        try {
          const design = await getDesignById(form.designId);
          if (design && design.config) {
             const config = JSON.parse(design.config);
             // Count overlays (art, photos) and texts
             const overlays = config.overlays || [];
             const texts = config.texts || [];
             objectCount = overlays.length + texts.length;

             // Add extra amount per object (e.g., 500 per object)
             // Plus some random variance
             const variance = Math.floor(Math.random() * 500);
             baseAmount += (objectCount * 500) + variance;
          }
        } catch (e) {
          console.error('Failed to calculate dynamic amount', e);
        }
      }

      // Fallback if calculation failed or no objects (keep some randomness)
      if (baseAmount === 1000) {
         baseAmount = Math.floor(Math.random() * 9000) + 1000;
      }

      form.totalAmount = baseAmount;

      // Request 2: Assign to customer's salesperson
      try {
        // Fetch sales advisors associated with this customer
        const sales = await getMySalesAdvisorsApi();
        availableSalespersons.value = sales;

        if (sales && sales.length > 0) {
          // If only one, auto-select
          if (sales.length === 1) {
            form.salespersonId = sales[0].id;
          } else {
             // If multiple, check if already selected (from query) or default to first
             if (!form.salespersonId) {
               form.salespersonId = sales[0].id;
             }
          }
        }
      } catch (e) {
        console.error('Failed to load sales advisors', e);
      }

    } else if (authStore.user?.userId) {
       // For Salesperson (or others), set self as creator if needed
       // But if it is Salesperson, we want to allow selecting customer
       if (authStore.isSalesperson) {
          form.salespersonId = authStore.user.userId;

          // Load customers for this salesperson
          try {
             const customers = await getMyCustomersApi();
             availableCustomers.value = customers;
          } catch(e) {
             console.error('Failed to load customers', e);
          }
       }
    }
  }

  // Initial load of cemeteries (will update if salesperson changes)
  updateCemeteries()

  if (!isNew.value && typeof route.params.id === 'string') {
    try {
      const data = await getOrderById(route.params.id);

      // 严格权限检查：客户只能看自己的订单
      if (authStore.isCustomer && data.customerId !== authStore.user?.userId) {
        toast.error(t('order.messages.noAccess'));
        router.replace('/orders');
        return;
      }

      Object.assign(form, data);

      // Ensure items exist after loading data
      ensureItems();

      // Fetch design image if designId exists
      if (form.designId) {
        try {
          const design = await getDesignById(form.designId);
          if (design && design.config) {
            const config = JSON.parse(design.config);
            if (config.thumbnail) {
              designImage.value = config.thumbnail;
            }
          }
        } catch (e) {
          console.error('Failed to load design image', e);
        }
      }
    } catch (e) {
      toast.error(t('order.messages.loadOrderError'));
    }
  }
});

const updateCemeteries = async () => {
  try {
    if (form.salespersonId) {
      // If salesperson selected, restrict cemeteries to their branches
      const branches = await getBranchesBySalespersonApi(form.salespersonId);
      cemeteries.value = branches.map(b => b.name);

      // If current cemetery not in list, clear it
      if (form.cemetery && !cemeteries.value.includes(form.cemetery)) {
        form.cemetery = '';
      }
    } else {
      // Otherwise show all (or limit by other logic)
      const branches = await getBranchListApi();
      cemeteries.value = branches.map(b => b.name);
    }
  } catch (e) {
    console.error('Failed to update cemeteries', e);
  }
}

// Watch salesperson change to update cemeteries
watch(() => form.salespersonId, () => {
  updateCemeteries();
});

const onCustomerSelect = () => {
  const customer = availableCustomers.value.find(c => c.id === form.customerId);
  if (customer) {
    form.customerName = customer.account;
    if (customer.phone) form.phone = customer.phone;
    // Potentially auto-fill family name if available?
  }
};

const handleSave = async () => {
  if (!form.familyName || !form.contractNo) {
    toast.warning(t('order.messages.missingFields'));
    return;
  }

  saving.value = true;
  try {
    const orderId = await saveOrder(form);
    form.id = orderId; // Update ID
    toast.success(t('order.messages.saveSuccess'));
    // Don't redirect immediately if we want to allow submit, or redirect to list
    // Based on user request "can't see order", redirecting to list is fine IF list works.
    // But maybe we should ask user if they want to submit?
    // For now, keep existing behavior but maybe update URL to edit mode?
    if (isNew.value) {
       router.replace(`/orders/${orderId}`);
    } else {
       router.push('/orders');
    }
  } catch (e) {
    toast.error(t('order.messages.saveError'));
  } finally {
    saving.value = false;
  }
};

const handleSubmit = async () => {
  if (!form.id) return;
  if (!confirm(t('order.messages.confirmSubmit'))) return;

  saving.value = true;
  try {
    await submitOrder(form.id, form.customerId || authStore.user?.userId || '');
    toast.success(t('order.messages.submitSuccess'));
    router.push('/orders');
  } catch (e) {
    console.error(e);
    toast.error(t('order.messages.submitError'));
  } finally {
    saving.value = false;
  }
};

const handlePrint = () => {
  window.print();
};

// Design Selector Logic
const openDesignSelector = async () => {
  showDesignSelector.value = true;
  loadingDesigns.value = true;
  try {
    availableDesigns.value = await listDesigns();
  } catch (e) {
    toast.error(t('order.messages.loadDesignListError'));
  } finally {
    loadingDesigns.value = false;
  }
};

const selectDesign = (design: DesignEntity) => {
  form.designId = design.id;

  // Update image preview immediately
  const thumb = getThumbnail(design);
  designImage.value = thumb;

  // If no thumbnail found, try to fetch full details just in case the list view was partial
  if (!thumb) {
    // Optional: fetch full design details if list view is lightweight
    getDesignById(design.id).then(fullDesign => {
      const fullThumb = getThumbnail(fullDesign);
      if (fullThumb) {
         designImage.value = fullThumb;
         // Update the item in availableDesigns to avoid refetching
         const idx = availableDesigns.value.findIndex(d => d.id === design.id);
         if (idx !== -1) availableDesigns.value[idx] = fullDesign;
      }
    });
  }

  showDesignSelector.value = false;
};

const getThumbnail = (design: DesignEntity): string => {
  // 1. Try top-level thumbnail first
  if (design.thumbnail) return design.thumbnail;

  // 2. Fallback to parsing config
  if (!design.config) return '';
  try {
    const config = JSON.parse(design.config);
    // 优先从 config.thumbnail 取，兼容之前的 metadata 结构
    return config.thumbnail || (config.metadata && config.metadata.thumbnail) || '';
  } catch (e) {
    return '';
  }
};
</script>

<style scoped>
.order-detail-page {
  padding-top: 100px; /* Increased padding for header */
  padding-bottom: var(--space-8);
  max-width: 900px; /* 限制宽度以模仿A4纸比例 */
}

.header-actions {
  display: flex;
  justify-content: space-between;
  margin-bottom: var(--space-4);
}
.right-actions { display: flex; gap: 8px; }

.form-card {
  padding: 40px; /* 宽内边距模仿打印纸 */
  background: white;
  border: 1px solid var(--border-medium);
}

.form-title {
  text-align: center;
  font-size: 24px;
  font-weight: bold;
  color: var(--text-primary);
  margin-bottom: 30px;
  text-decoration: underline;
  text-decoration-color: var(--accent-ochre);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--stone-700);
  border-bottom: 2px solid var(--stone-200);
  padding-bottom: 4px;
  margin-bottom: 16px;
  margin-top: 8px;
}

.form-section {
  margin-bottom: 24px;
}

/* Grid Layouts */
.grid-3 { display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 20px; }
.grid-2 { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; }
.grid-4 { display: grid; grid-template-columns: 1fr 1fr 1fr 1fr; gap: 10px; }
.full-width-grid { grid-column: 1 / -1; margin-top: 10px; }

.item-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}
.item-label { width: 120px; font-weight: 500; }
.flex-1 { flex: 1; }
.flex-2 { flex: 2; }

/* Checkboxes */
.check-row {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}
.check-label { font-weight: 500; min-width: 120px; }
.checkbox-label {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}
.inline-select {
  width: auto;
  padding: 2px 8px;
  height: 28px;
}

.text-red {
  color: #d32f2f; /* Highlight important fields like in the image */
}

.divider {
  border: 0;
  border-top: 1px dashed var(--border-medium);
  margin: 24px 0;
}

.form-footer {
  margin-top: 40px;
  padding-top: 20px;
  border-top: 2px solid var(--stone-800);
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
}
.amount-group { display: flex; gap: 24px; }
.status-group { width: 200px; }

.design-preview-container {
  width: 100%;
  display: flex;
  justify-content: center;
  margin-top: 16px;
  border: 1px solid #eee;
  padding: 10px;
}

.design-image {
  max-width: 100%;
  max-height: 500px;
  object-fit: contain;
}

/* Print Styles */
@media print {
  .header-actions { display: none; }
  .order-detail-page { padding: 0; max-width: none; }
  .form-card { border: none; box-shadow: none; padding: 0; }
  .form-control { border: none; border-bottom: 1px solid #000; border-radius: 0; padding-left: 0; }
  body { background: white; }
  #app { padding-top: 0; }
  .app-header { display: none; }
  .avoid-break {
    page-break-inside: avoid;
  }
  .no-print { display: none !important; }
  .print-only { display: block !important; }
  button { display: none !important; }

  /* Ensure text content wraps and shows fully */
  .form-text-content {
    border-bottom: 1px solid #000;
    min-height: 1.5em;
    white-space: pre-wrap;
  }

  .form-value {
    border-bottom: 1px solid #000;
    min-height: 24px;
    line-height: 24px;
    padding-bottom: 2px;
  }

  /* Hide loading/hint in print */
  .loading-hint, .preview-hint { display: none !important; }
}

/* Screen only styles */
.print-only { display: none; }

/* Modal Styles */
.modal-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}
.modal-content {
  background: white;
  width: 80%;
  max-width: 800px;
  max-height: 80vh;
  border-radius: 8px;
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
}
.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
}
.design-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 16px;
}
.design-item {
  border: 1px solid #eee;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
  overflow: hidden;
}
.design-item:hover {
  border-color: #666;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}
.design-item.active {
  border-color: var(--accent-ochre);
  background: #fff9e6;
  border-width: 2px;
}
.design-thumb {
  height: 120px;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}
.design-thumb img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}
.design-info {
  padding: 8px;
}
.design-name {
  font-weight: 500;
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.design-date {
  font-size: 12px;
  color: #999;
}
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  border-bottom: 2px solid var(--stone-200);
  padding-bottom: 4px;
  margin-top: 8px;
}
.section-header .section-title {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
  margin-top: 8px;
}

.salesperson-banner {
  background-color: #e3f2fd;
  color: #1565c0;
  padding: 8px 12px;
  border-radius: 4px;
  font-size: 14px;
  margin-bottom: 12px;
  border-left: 4px solid #1565c0;
}

.no-design-placeholder {
  padding: 30px;
  text-align: center;
  color: #999;
  background: #f9f9f9;
  border: 1px dashed #ddd;
  border-radius: 4px;
}
.btn-sm {
  padding: 4px 12px;
  font-size: 13px;
}
.btn-outline {
  background: white;
  border: 1px solid #ccc;
  color: #333;
}
.btn-outline:hover {
  background: #f5f5f5;
  border-color: #999;
}
.preview-hint {
  font-size: 13px;
  color: #666;
  margin-top: 8px;
}
</style>
