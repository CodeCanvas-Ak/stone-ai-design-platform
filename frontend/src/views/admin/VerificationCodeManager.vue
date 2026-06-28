<template>
  <div class="card">
    <div class="card-header">
      <h2>{{ t('admin.verify.title') }}</h2>
    </div>
    <div class="card-body">
      <div class="form-row">
        <label class="form-label">{{ t('admin.verify.type') }}</label>
        <select v-model="kind" class="form-control">
          <option value="admin">{{ t('admin.verify.types.admin') }}</option>
          <option value="sales">{{ t('admin.verify.types.sales') }}</option>
          <option value="branch">{{ t('admin.verify.types.branch') }}</option>
        </select>
      </div>
      <div class="form-row">
        <label class="form-label">{{ t('admin.verify.duration') }}</label>
        <input class="form-control" type="number" v-model.number="minutes" min="1" />
      </div>
      <div class="actions">
        <button class="btn btn-primary" @click="create">{{ t('admin.verify.generate') }}</button>
      </div>
      <div v-if="code" class="code-box">
        <div class="code-value">{{ code }}</div>
        <button class="btn btn-secondary" @click="copy">{{ t('admin.verify.copy') }}</button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { generateCode } from '@/utils/verifyCode'
import { toast } from 'vue3-toastify'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
const kind = ref<'admin' | 'sales' | 'branch'>('admin')
const minutes = ref(30)
const code = ref('')

function create() {
  code.value = generateCode(kind.value, minutes.value)
  toast.success(t('admin.verify.messages.generated'))
}

async function copy() {
  if (!code.value) return
  
  try {
    // 优先尝试现代 API
    if (navigator.clipboard && window.isSecureContext) {
      await navigator.clipboard.writeText(code.value)
      toast.info(t('admin.verify.messages.copied'))
      return
    }
    throw new Error('Clipboard API unavailable')
  } catch (err) {
    // 降级方案：使用 textarea + execCommand
    try {
      const textArea = document.createElement('textarea')
      textArea.value = code.value
      
      // 确保元素不可见但可选中
      textArea.style.position = 'fixed'
      textArea.style.left = '-9999px'
      textArea.style.top = '0'
      document.body.appendChild(textArea)
      
      textArea.focus()
      textArea.select()
      
      const successful = document.execCommand('copy')
      document.body.removeChild(textArea)
      
      if (successful) {
        toast.info(t('admin.verify.messages.copied'))
      } else {
        throw new Error('execCommand failed')
      }
    } catch (fallbackErr) {
      console.error('Copy failed:', fallbackErr)
      toast.error(t('admin.verify.messages.copyFailed') || 'Copy failed')
    }
  }
}
</script>

<style scoped>
.card { background: #fff; border: 1px solid var(--border-color); border-radius: var(--radius-lg); }
.card-header { padding: var(--space-4); border-bottom: 1px solid var(--border-color); }
.card-body { padding: var(--space-4); display: grid; gap: var(--space-4); }
.form-row { display: grid; gap: 8px; }
.form-label { font-weight: 500; }
.actions { display: flex; gap: var(--space-3); }
.code-box { display: flex; align-items: center; gap: var(--space-3); padding: var(--space-3); background: var(--bg-secondary); border-radius: var(--radius-md); }
.code-value { font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace; word-break: break-all; }
</style>

