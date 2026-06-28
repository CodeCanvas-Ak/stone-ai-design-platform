<template>
  <div class="user-password-change">
    <div class="form-group">
      <label class="form-label" for="old-password">{{ t('user.password.old') }}</label>
      <input
        id="old-password"
        v-model="form.oldPassword"
        type="password"
        class="form-control"
        :placeholder="t('user.password.oldPlaceholder')"
      />
    </div>

    <div class="form-group">
      <label class="form-label" for="new-password">{{ t('user.password.new') }}</label>
      <input
        id="new-password"
        v-model="form.newPassword"
        type="password"
        class="form-control"
        :placeholder="t('user.password.newPlaceholder')"
      />
      <div v-if="form.newPassword" class="password-strength">
        <div class="strength-bar">
          <div
            class="strength-fill"
            :style="{
              width: `${(passwordStrength.score / 5) * 100}%`,
              backgroundColor: passwordStrength.color,
            }"
          ></div>
        </div>
        <span class="strength-text" :style="{ color: passwordStrength.color }">
          {{ t(passwordStrength.label) }}
        </span>
      </div>
    </div>

    <div class="form-group">
      <label class="form-label" for="confirm-password">{{ t('user.password.confirm') }}</label>
      <input
        id="confirm-password"
        v-model="form.confirmPassword"
        type="password"
        class="form-control"
        :placeholder="t('user.password.confirmPlaceholder')"
      />
      <p v-if="errorMsg" class="form-error">{{ t(errorMsg) }}</p>
    </div>

    <div class="form-actions">
      <button class="btn btn-secondary" @click="resetForm">{{ t('user.password.reset') }}</button>
      <button class="btn btn-primary" @click="handleSubmit" :disabled="loading">
        {{ loading ? t('user.password.changing') : t('user.password.change') }}
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import { changePasswordApi } from '@/api/user'
import { toast } from 'vue3-toastify'
import { useI18n } from 'vue-i18n'
import {
  validatePassword as validatePwdRules,
  calculatePasswordStrength,
  type PasswordStrength,
} from '@/utils/password'
import { encryptPassword } from '@/utils/security'
import { useAuthStore } from '@/stores/auth'

const { t } = useI18n()
const emit = defineEmits(['success', 'cancel'])
const authStore = useAuthStore()
const loading = ref(false)
const errorMsg = ref('')
const passwordStrength = ref<PasswordStrength>({ score: 0, label: '', color: '' })

const form = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

watch(
  () => form.newPassword,
  (newVal) => {
    passwordStrength.value = calculatePasswordStrength(newVal)
    if (errorMsg.value) {
      const result = validatePwdRules(newVal, authStore.user?.account)
      if (result.isValid) {
        errorMsg.value = ''
      }
    }
  },
)

function resetForm() {
  form.oldPassword = ''
  form.newPassword = ''
  form.confirmPassword = ''
  errorMsg.value = ''
  passwordStrength.value = { score: 0, label: '', color: '' }
}

async function handleSubmit() {
  errorMsg.value = ''

  if (!form.oldPassword || !form.newPassword || !form.confirmPassword) {
    errorMsg.value = 'user.password.fillAll'
    return
  }

  const result = validatePwdRules(form.newPassword, authStore.user?.account)
  if (!result.isValid) {
    errorMsg.value = result.errors[0]
    return
  }

  if (form.newPassword !== form.confirmPassword) {
    errorMsg.value = 'user.password.mismatch'
    return
  }

  loading.value = true
  try {
    await changePasswordApi({
      oldPassword: encryptPassword(form.oldPassword),
      newPassword: encryptPassword(form.newPassword),
    })
    toast.success(t('user.password.success'))
    emit('success')
  } catch (e: any) {
    toast.error(e.message || t('user.password.failed'))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.user-password-change {
  padding: var(--space-4);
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
  border: 1px solid var(--border-medium);
  border-radius: var(--radius-md);
  transition: border-color var(--transition-fast);
}

.form-control:focus {
  border-color: var(--accent-ochre);
  outline: none;
}

.form-error {
  color: #ef4444;
  font-size: var(--font-size-xs);
  margin-top: var(--space-1);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-3);
  margin-top: var(--space-6);
}

.password-strength {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.strength-bar {
  flex: 1;
  height: 4px;
  background-color: #e5e7eb;
  border-radius: 2px;
  overflow: hidden;
}

.strength-fill {
  height: 100%;
  transition:
    width 0.3s ease,
    background-color 0.3s ease;
}

.strength-text {
  font-size: 12px;
  font-weight: 500;
  min-width: 3em;
  text-align: right;
}
</style>
