<template>
  <div class="forgot-password-page" :class="{ 'is-modal': isModal }">
    <div class="forgot-password-card">
      <div class="card-header">
        <h1 class="title">{{ $t('forgotPassword.title') }}</h1>
        <p class="subtitle">{{ $t('forgotPassword.subtitle') }}</p>
      </div>

      <div class="card-body">
        <!-- Success State -->
        <div v-if="step === 3" class="success-state">
          <div class="success-icon">
            <svg
              width="48"
              height="48"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
            >
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
              <polyline points="22 4 12 14.01 9 11.01"></polyline>
            </svg>
          </div>
          <h3>{{ $t('forgotPassword.successTitle') }}</h3>
          <p>{{ $t('forgotPassword.successDesc') }}</p>
          <button class="btn btn-primary w-full" @click="handleSwitchToLogin">{{ $t('forgotPassword.loginNow') }}</button>
        </div>

        <form v-else @submit.prevent="handleSubmit" novalidate>
          <!-- Step 1: Account & Verification -->
          <div v-if="step === 1" class="step-content">
            <div class="form-group">
              <label class="form-label" for="reset-account">{{ $t('forgotPassword.account') }}</label>
              <input
                id="reset-account"
                v-model="form.account"
                type="text"
                class="form-control"
                :placeholder="$t('forgotPassword.accountPlaceholder')"
                required
                :disabled="loading"
                @blur="validateAccount"
                :aria-invalid="!!errors.account"
              />
              <p v-if="errors.account" class="form-error">{{ errors.account }}</p>
            </div>

            <div class="form-group">
              <label class="form-label" for="verify-code">{{ $t('forgotPassword.verifyCode') }}</label>
              <div class="verify-input-group">
                <input
                  id="verify-code"
                  v-model="form.code"
                  type="text"
                  class="form-control"
                  :placeholder="$t('forgotPassword.verifyCodePlaceholder')"
                  maxlength="6"
                  required
                  :disabled="loading"
                />
                <button
                  type="button"
                  class="btn btn-outline"
                  :disabled="codeTimer > 0 || loading || !form.account"
                  @click="sendCode"
                >
                  {{ codeTimer > 0 ? `${codeTimer}${$t('forgotPassword.retry')}` : $t('forgotPassword.getCode') }}
                </button>
              </div>
              <p v-if="errors.code" class="form-error">{{ errors.code }}</p>
              <p v-if="codeSentMsg" class="form-success">{{ codeSentMsg }}</p>
            </div>
          </div>

          <!-- Step 2: New Password -->
          <div v-if="step === 2" class="step-content">
            <div class="form-group">
              <label class="form-label" for="new-password">{{ $t('forgotPassword.newPassword') }}</label>
              <div class="password-input">
                <input
                  id="new-password"
                  v-model="form.password"
                  :type="showPassword ? 'text' : 'password'"
                  class="form-control"
                  :placeholder="$t('forgotPassword.newPasswordPlaceholder')"
                  required
                  :disabled="loading"
                />
                <button type="button" class="password-toggle" @click="showPassword = !showPassword">
                  <svg
                    v-if="showPassword"
                    width="20"
                    height="20"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    stroke-width="2"
                  >
                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
                    <circle cx="12" cy="12" r="3" />
                  </svg>
                  <svg
                    v-else
                    width="20"
                    height="20"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    stroke-width="2"
                  >
                    <path
                      d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.45 18.45 0 01-5.06 5.94M15.54 8.46A5.5 5.5 0 0012 10c-1.5 0-2.8-.6-3.7-1.5"
                    />
                    <line x1="1" y1="1" x2="23" y2="23" />
                  </svg>
                </button>
              </div>

              <div class="password-strength" v-if="form.password">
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
                  {{ $t(passwordStrength.label) }}
                </span>
              </div>
            </div>

            <div class="form-group">
              <label class="form-label" for="confirm-password">{{ $t('forgotPassword.confirmPassword') }}</label>
              <input
                id="confirm-password"
                v-model="form.confirmPassword"
                type="password"
                class="form-control"
                :placeholder="$t('forgotPassword.confirmPasswordPlaceholder')"
                required
                :disabled="loading"
              />
              <p v-if="errors.password" class="form-error">{{ errors.password }}</p>
            </div>
          </div>

          <div class="form-actions">
            <button type="submit" class="btn btn-primary w-full" :disabled="loading">
              {{ loading ? $t('forgotPassword.processing') : step === 1 ? $t('forgotPassword.next') : $t('forgotPassword.reset') }}
            </button>

            <button
              v-if="step === 1"
              type="button"
              class="btn btn-link w-full mt-2"
              @click="handleSwitchToLogin"
            >
              {{ $t('forgotPassword.backToLogin') }}
            </button>
            <button
              v-if="step === 2"
              type="button"
              class="btn btn-link w-full mt-2"
              @click="step = 1"
            >
              {{ $t('forgotPassword.back') }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import {
  validatePassword as validatePwdRules,
  calculatePasswordStrength,
  type PasswordStrength,
} from '../../utils/password'
import { encryptPassword } from '../../utils/security'
import { toast } from 'vue3-toastify'
import { sendForgotPasswordCodeApi, resetPasswordApi } from '../../api/user'

const { t } = useI18n()

const props = defineProps({
  isModal: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits(['switch-to-login'])
const router = useRouter()

function handleSwitchToLogin() {
  if (props.isModal) {
    emit('switch-to-login')
  } else {
    router.push('/login')
  }
}

const step = ref(1)
const loading = ref(false)
const codeTimer = ref(0)
const codeSentMsg = ref('')
const showPassword = ref(false)
const passwordStrength = ref<PasswordStrength>({ score: 0, label: '', color: '' })

const form = reactive({
  account: '',
  code: '',
  password: '',
  confirmPassword: '',
})

const errors = reactive({
  account: '',
  code: '',
  password: '',
})

watch(
  () => form.password,
  (newVal) => {
    passwordStrength.value = calculatePasswordStrength(newVal)
  },
)

function validateAccount() {
  errors.account = ''
  if (!form.account) {
    errors.account = t('forgotPassword.accountRequired')
    return false
  }
  return true
}

async function sendCode() {
  if (!validateAccount()) return

  loading.value = true
  try {
    await sendForgotPasswordCodeApi(form.account)
    codeSentMsg.value = t('forgotPassword.codeSent')
    codeTimer.value = 60

    const timer = setInterval(() => {
      codeTimer.value--
      if (codeTimer.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)

    toast.success(t('forgotPassword.codeSent'))
  } catch (error: any) {
    toast.error(error.message || t('forgotPassword.codeSendFailed'))
  } finally {
    loading.value = false
  }
}

async function handleSubmit() {
  if (step.value === 1) {
    // Step 1 Verification
    if (!validateAccount()) return

    if (!form.code) {
      errors.code = t('forgotPassword.codeRequired')
      return
    }

    errors.code = ''
    step.value = 2
  } else if (step.value === 2) {
    // Step 2 Reset Password
    errors.password = ''
    if (!form.password) {
      errors.password = t('forgotPassword.passwordRequired')
      return
    }

    const result = validatePwdRules(form.password, form.account)
    if (!result.isValid) {
      errors.password = result.errors[0]
      return
    }

    if (form.password !== form.confirmPassword) {
      errors.password = t('forgotPassword.passwordMismatch')
      return
    }

    loading.value = true
    try {
      await resetPasswordApi({
        email: form.account,
        code: form.code,
        newPassword: form.password,
        confirmPassword: form.confirmPassword,
      })
      step.value = 3
      toast.success(t('forgotPassword.successTitle'))
    } catch (error: any) {
      toast.error(error.message || 'Reset failed')
    } finally {
      loading.value = false
    }
  }
}
</script>

<style scoped>
.forgot-password-container {
  padding: 0;
}

.card-header {
  margin-bottom: var(--space-6);
  text-align: center;
}

.title {
  font-size: var(--font-size-2xl);
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px;
}

.subtitle {
  font-size: var(--font-size-base);
  color: var(--text-secondary);
  margin: 0;
}

.form-group {
  margin-bottom: var(--space-4);
}

.form-label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: var(--text-primary);
}

.form-control {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  outline: none;
  transition: border-color 0.2s;
}

.form-control:focus {
  border-color: var(--color-primary);
}

.verify-input-group {
  display: flex;
  gap: 8px;
}

.verify-input-group input {
  flex: 1;
}

.password-input {
  position: relative;
}

.password-toggle {
  position: absolute;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: var(--text-muted);
  cursor: pointer;
  padding: 4px;
}

.form-error {
  color: #ef4444;
  font-size: 12px;
  margin-top: 4px;
}

.form-success {
  color: #10b981;
  font-size: 12px;
  margin-top: 4px;
}
</style>
