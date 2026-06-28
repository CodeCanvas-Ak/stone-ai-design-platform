<template>
  <div class="register-page" :class="{ 'is-modal': isModal }">
    <div class="container">
      <div class="card register-card">
        <!-- Header -->
        <div class="card-header">
          <h1 class="title">{{ $t('register.title') }}</h1>
          <p class="subtitle">{{ $t('register.subtitle') }}</p>
        </div>

        <!-- Progress indicator -->
        <div
          class="progress-bar"
          role="progressbar"
          :aria-valuenow="step"
          aria-valuemin="1"
          aria-valuemax="3"
        >
          <div class="progress-steps">
            <div class="step" :class="{ active: step >= 1, completed: step > 1 }">
              <span class="step-number">1</span>
              <span class="step-label">{{ $t('register.steps.basic') }}</span>
            </div>
            <div class="step" :class="{ active: step >= 2, completed: step > 2 }">
              <span class="step-number">2</span>
              <span class="step-label">{{ $t('register.steps.role') }}</span>
            </div>
            <div class="step" :class="{ active: step >= 3 }">
              <span class="step-number">3</span>
              <span class="step-label">{{ $t('register.steps.confirm') }}</span>
            </div>
          </div>
          <div class="progress-line">
            <div class="progress-fill" :style="{ width: progressWidth }" />
          </div>
        </div>

        <!-- Body -->
        <div class="card-body">
          <form @submit.prevent="handleNext" novalidate>
            <!-- Step 1: Basic info -->
            <section v-if="step === 1" aria-labelledby="step1-title">
              <h2 id="step1-title" class="visually-hidden">{{ $t('register.steps.basic') }}</h2>

              <div class="form-grid">
                <div class="form-group">
                  <label class="form-label" for="account">
                    {{ $t('register.fields.username') }}
                    <span class="sr-only">{{ $t('login.required') }}</span>
                  </label>
                  <input
                    id="account"
                    v-model="form.account"
                    type="text"
                    class="form-control"
                    :placeholder="$t('register.fields.usernamePlaceholder')"
                    required
                    :disabled="loading"
                    @blur="validateAccount"
                    :aria-invalid="!!errors.account"
                    aria-describedby="account-error"
                  />
                  <p v-if="errors.account" id="account-error" class="form-error" role="alert">
                    {{ errors.account }}
                  </p>
                </div>

                <div class="form-group">
                  <label class="form-label" for="email">
                    {{ $t('register.fields.email') }}
                    <span class="sr-only">{{ $t('login.required') }}</span>
                  </label>
                  <input
                    id="email"
                    v-model="form.email"
                    type="email"
                    class="form-control"
                    :placeholder="$t('register.fields.emailPlaceholder')"
                    required
                    :disabled="loading"
                    @blur="validateEmail"
                  />
                  <p v-if="errors.email" class="form-error">{{ errors.email }}</p>
                  <div class="actions">
                    <button type="button" class="btn btn-secondary" :disabled="sendingEmailCode" @click="sendEmailCode">
                      {{ sendingEmailCode ? $t('register.buttons.sending') : $t('register.buttons.sendCode') }}
                    </button>
                    <input
                      id="emailCode"
                      v-model="emailCode"
                      type="text"
                      class="form-control"
                      :placeholder="$t('register.fields.emailCodePlaceholder')"
                      @blur="validateEmailCode"
                    />
                  </div>
                  <p v-if="errors.emailCode" class="form-error">{{ errors.emailCode }}</p>
                </div>

                <div class="form-group">
                  <label class="form-label" for="phone">{{ $t('register.fields.phone') }}</label>
                  <input
                    id="phone"
                    v-model="form.phone"
                    type="tel"
                    class="form-control"
                    :placeholder="$t('register.fields.phonePlaceholder')"
                    :disabled="loading"
                    @blur="validatePhone"
                  />
                  <p v-if="errors.phone" class="form-error">{{ errors.phone }}</p>
                </div>

                <div class="form-group">
                  <!-- Empty placeholder for grid alignment if needed, or let it flow -->
                </div>

                <div class="form-group full-width">
                  <label class="form-label" for="password">{{ $t('register.fields.password') }}</label>
                  <div class="password-input">
                    <input
                      id="password"
                      v-model="form.password"
                      :type="showPassword ? 'text' : 'password'"
                      class="form-control"
                      :placeholder="$t('register.fields.passwordPlaceholder')"
                      required
                      :disabled="loading"
                      @blur="validatePassword"
                    />
                    <button
                      type="button"
                      class="password-toggle"
                      @click="showPassword = !showPassword"
                      :aria-label="showPassword ? $t('login.hidePassword') : $t('login.showPassword')"
                    >
                      <svg
                        v-if="showPassword"
                        width="20"
                        height="20"
                        viewBox="0 0 24 24"
                        fill="none"
                        stroke="currentColor"
                        stroke-width="2"
                        stroke-linecap="round"
                        stroke-linejoin="round"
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
                        stroke-linecap="round"
                        stroke-linejoin="round"
                      >
                        <path
                          d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.45 18.45 0 01-5.06 5.94M15.54 8.46A5.5 5.5 0 0012 10c-1.5 0-2.8-.6-3.7-1.5"
                        />
                        <line x1="1" y1="1" x2="23" y2="23" />
                      </svg>
                    </button>
                  </div>
                  <div v-if="form.password" class="password-strength">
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
                  <p v-if="errors.password" class="form-error">{{ errors.password }}</p>
                </div>

                <div class="form-group full-width">
                  <label class="form-label" for="confirmPassword">{{ $t('register.fields.confirmPassword') }}</label>
                  <div class="password-input">
                    <input
                      id="confirmPassword"
                      v-model="confirmPassword"
                      :type="showConfirmPassword ? 'text' : 'password'"
                      class="form-control"
                      :placeholder="$t('register.fields.confirmPasswordPlaceholder')"
                      required
                      :disabled="loading"
                      @blur="validateConfirmPassword"
                    />
                    <button
                      type="button"
                      class="password-toggle"
                      @click="showConfirmPassword = !showConfirmPassword"
                      :aria-label="showConfirmPassword ? $t('login.hidePassword') : $t('login.showPassword')"
                    >
                      <svg
                        v-if="showConfirmPassword"
                        width="20"
                        height="20"
                        viewBox="0 0 24 24"
                        fill="none"
                        stroke="currentColor"
                        stroke-width="2"
                        stroke-linecap="round"
                        stroke-linejoin="round"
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
                        stroke-linecap="round"
                        stroke-linejoin="round"
                      >
                        <path
                          d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.45 18.45 0 01-5.06 5.94M15.54 8.46A5.5 5.5 0 0012 10c-1.5 0-2.8-.6-3.7-1.5"
                        />
                        <line x1="1" y1="1" x2="23" y2="23" />
                      </svg>
                    </button>
                  </div>
                  <p v-if="errors.confirmPassword" class="form-error">
                    {{ errors.confirmPassword }}
                  </p>
                </div>
              </div>
            </section>

            <!-- Step 2: Role selection -->
            <section v-if="step === 2" aria-labelledby="step2-title">
              <h2 id="step2-title" class="visually-hidden">{{ $t('register.steps.role') }}</h2>
              <p class="section-desc">{{ $t('register.roles.selectTitle') }}</p>

              <div class="role-cards">
                <label
                  v-for="role in roles"
                  :key="role.value"
                  class="role-card"
                  :class="{ selected: form.role === role.value }"
                >
                  <input
                    v-model="form.role"
                    type="radio"
                    name="role"
                    :value="role.value"
                    class="visually-hidden"
                    @change="validateRole"
                  />
                  <div class="role-icon" aria-hidden="true">
                    <svg
                      width="32"
                      height="32"
                      viewBox="0 0 24 24"
                      fill="none"
                      stroke="currentColor"
                      stroke-width="2"
                    >
                      <path :d="role.icon" />
                    </svg>
                  </div>
                  <div class="role-content">
                    <div class="role-title">{{ role.label }}</div>
                    <div class="role-desc">{{ role.desc }}</div>
                  </div>
                  <div class="role-check">
                    <svg
                      width="20"
                      height="20"
                      viewBox="0 0 24 24"
                      fill="none"
                      stroke="currentColor"
                      stroke-width="2"
                    >
                      <polyline points="20 6 9 17 4 12" />
                    </svg>
                  </div>
                </label>
              </div>
              <p v-if="errors.role" class="form-error">{{ errors.role }}</p>

              <div v-if="needCode()" class="form-group">
                <label class="form-label" for="verifyCode">{{ $t('register.fields.verifyCode') }}</label>
                <input id="verifyCode" v-model="verifyCode" type="text" class="form-control" :placeholder="$t('register.fields.verifyCodePlaceholder')" @blur="validateCodeInput" />
                <p v-if="errors.code" class="form-error">{{ errors.code }}</p>
              </div>

              <div v-if="form.role === 999 || form.role === UserRole.BRANCH_ADMIN" class="form-grid">
                <div class="form-group">
                  <label class="form-label" for="branchName">{{ $t('register.fields.branchName') }}</label>
                  <input id="branchName" v-model="branchForm.name" type="text" class="form-control" :placeholder="$t('register.fields.branchNamePlaceholder')" @blur="validateBranch" />
                  <p v-if="errors.branchName" class="form-error">{{ errors.branchName }}</p>
                </div>
                <div class="form-group">
                  <label class="form-label" for="branchRegion">{{ $t('register.fields.region') }}</label>
                  <input id="branchRegion" v-model="branchForm.region" type="text" class="form-control" :placeholder="$t('register.fields.regionPlaceholder')" />
                </div>
                <div class="form-group full-width">
                  <label class="form-label" for="branchRegulation">{{ $t('register.fields.regulation') }}</label>
                  <textarea id="branchRegulation" v-model="branchForm.regulation" class="form-control" rows="4" :placeholder="$t('register.fields.regulationPlaceholder')"></textarea>
                </div>
              </div>
            </section>

            <!-- Step 3: Confirmation -->
            <section v-if="step === 3" aria-labelledby="step3-title">
              <h2 id="step3-title" class="visually-hidden">{{ $t('register.steps.confirm') }}</h2>
              <p class="section-desc">{{ $t('register.confirm.desc') }}</p>

              <div class="confirm-list">
                <div class="confirm-item">
                  <span class="label">{{ $t('register.fields.username') }}</span>
                  <span class="value">{{ form.account }}</span>
                </div>
                <div class="confirm-item">
                  <span class="label">{{ $t('register.fields.email') }}</span>
                  <span class="value">{{ form.email || $t('register.confirm.notProvided') }}</span>
                </div>
                <div class="confirm-item">
                  <span class="label">{{ $t('register.fields.phone') }}</span>
                  <span class="value">{{ form.phone || $t('register.confirm.notProvided') }}</span>
                </div>
                <div class="confirm-item">
                  <span class="label">{{ $t('register.confirm.identity') }}</span>
                  <span class="value">{{ roleLabel }}</span>
                </div>
              </div>
            </section>
          </form>
        </div>

        <!-- Footer -->
        <div class="card-footer">
          <div class="actions">
            <button
              v-if="step > 1"
              type="button"
              class="btn btn-secondary"
              @click="goBack"
              :disabled="loading"
            >
              {{ $t('register.buttons.prev') }}
            </button>

            <button type="submit" class="btn btn-primary" @click="handleNext" :disabled="loading">
              {{ step === 3 ? (loading ? $t('register.buttons.registering') : $t('register.buttons.complete')) : $t('register.buttons.next') }}
            </button>
          </div>

          <p class="switch-link">
            {{ $t('register.hasAccount') }}
            <a v-if="isModal" href="#" @click.prevent="emit('switch-to-login')">{{ $t('register.loginNow') }}</a>
            <router-link v-else to="/login">{{ $t('register.loginNow') }}</router-link>
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed, nextTick, onMounted, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import {
  validatePassword as validatePwdRules,
  calculatePasswordStrength,
  type PasswordStrength,
} from '../../utils/password'
import { encryptPassword } from '../../utils/security'
import { useRouter } from 'vue-router'
import { registerApi, sendRegisterCodeApi, verifyRegisterCodeApi, type RegisterDTO } from '@/api/user'
import { getRoleListApi, type Role } from '@/api/role'
import { toast } from 'vue3-toastify'
import { validateCode } from '@/utils/verifyCode'
import { UserRole } from '@/types/role'
import { useAuthStore } from '@/stores/auth'
import { createBranchApi, type BranchDTO } from '@/api/branch'
import { assignUserBranchRoleApi } from '@/api/user-branch'

const props = defineProps({
  isModal: {
    type: Boolean,
    default: false,
  },
})

const emit = defineEmits<{
  (e: 'success'): void
  (e: 'switch-to-login'): void
}>()

const { t } = useI18n()

/* ---------------------------------- types --------------------------------- */
interface RoleOption {
  value: number
  label: string
  desc: string
  icon: string
}

/* --------------------------------- static --------------------------------- */
// Default icons for known roles, others will use a generic icon
const roleIcons: Record<string, string> = {
  管理员:
    'M12 14l9-5-9-5-9 5 9 5z M12 14l6.16-3.42a13.44 13.44 0 01.84 2.24M12 14V8.5M4.5 9.84A13.44 13.44 0 0112 8.5v5.5',
  普通用户:
    'M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z',
  销售员:
    'M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2M9 3a4 4 0 100 8 4 4 0 000-8zM23 21v-2a4 4 0 00-3-3.87M16 3.13a4 4 0 010 7.75',
}

const defaultIcon =
  'M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 3c1.66 0 3 1.34 3 3s-1.34 3-3 3-3-1.34-3-3 1.34-3 3-3zm0 14.2c-2.5 0-4.71-1.28-6-3.22.03-1.99 4-3.08 6-3.08 1.99 0 5.97 1.09 6 3.08-1.29 1.94-3.5 3.22-6 3.22z'

/* --------------------------------- state ---------------------------------- */
const router = useRouter()
const step = ref(1)
const loading = ref(false)
const showPassword = ref(false)
const showConfirmPassword = ref(false)
const passwordStrength = ref<PasswordStrength>({ score: 0, label: '', color: '' })

const roles = ref<RoleOption[]>([])

const form = reactive({
  account: '',
  email: '',
  phone: '',
  password: '',
  role: undefined as number | undefined,
  locale: navigator.language || '',
})

const confirmPassword = ref('')
const emailCode = ref('')
const sendingEmailCode = ref(false)

const errors = reactive({
  account: '',
  email: '',
  phone: '',
  password: '',
  confirmPassword: '',
  role: '',
  code: '',
  emailCode: '',
  branchName: '',
})

watch(
  () => form.password,
  (newVal) => {
    passwordStrength.value = calculatePasswordStrength(newVal)
    // Real-time validation clear if valid (optional, but good UX)
    if (errors.password) {
      const result = validatePwdRules(newVal, form.account)
      if (result.isValid) {
        errors.password = ''
      }
    }
  },
)

/* -------------------------------- lifecycle ------------------------------- */
onMounted(async () => {
  try {
    const roleList = await getRoleListApi()

    // Map backend roles to UI options
    roles.value = roleList
      .filter((r) => r.id !== UserRole.SUPERADMIN)
      .map((r) => {
      let label = r.name
      let desc = r.description || r.name
      let icon = defaultIcon

      // Map known roles to i18n keys and icons
      // Backend usually returns IDs 1-5 as per UserRole enum
      switch (r.id) {
        case UserRole.CUSTOMER:
          label = t('register.roles.user')
          desc = t('register.roles.userDesc')
          icon = roleIcons['普通用户'] || defaultIcon
          break
        case UserRole.SALESPERSON:
          label = t('register.roles.sales')
          desc = t('register.roles.salesDesc')
          icon = roleIcons['销售员'] || defaultIcon
          break
        case UserRole.BRANCH_ADMIN:
          label = t('register.roles.branchAdmin')
          desc = t('register.roles.branchAdminDesc')
          icon = roleIcons['管理员'] || defaultIcon
          break
        case UserRole.ADMIN:
          label = t('register.roles.admin')
          desc = t('register.roles.adminDesc')
          icon = roleIcons['管理员'] || defaultIcon
          break
      }

      return {
        value: r.id,
        label,
        desc,
        icon
      }
    })

    // Set default role if available
    if (roles.value.length > 0) {
      // Prefer Customer role as default
      const defaultRole = roles.value.find((r) => r.value === UserRole.CUSTOMER) || roles.value[0]
      form.role = defaultRole.value
    }
  } catch (e) {
    console.error('Failed to fetch roles', e)
    toast.error('获取角色列表失败')
  }
})

/* -------------------------------- computed -------------------------------- */
const progressWidth = computed(() => {
  const total = 3
  const percent = ((step.value - 1) / (total - 1)) * 100
  return `${percent}%`
})

const roleLabel = computed(() => {
  const r = roles.value.find((r) => r.value === form.role)
  return r ? r.label : ''
})

/* -------------------------------- methods --------------------------------- */
function clearError(field: keyof typeof errors) {
  errors[field] = ''
}

async function validateAccount() {
  clearError('account')
  if (!form.account.trim()) {
    errors.account = '请输入用户名'
    return false
  }
  if (form.account.trim().length < 3) {
    errors.account = '用户名至少3个字符'
    return false
  }
  return true
}

function validateEmail() {
  clearError('email')
  if (!form.email) {
    errors.email = '请输入邮箱地址'
    return false
  }
  const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!re.test(form.email)) {
    errors.email = '请输入有效的邮箱地址'
    return false
  }
  return true
}

async function validateEmailCode() {
  errors.emailCode = ''
  if (!emailCode.value.trim()) {
    errors.emailCode = '请输入邮箱验证码'
    return false
  }
  
  if (!validateEmail()) {
    return false
  }

  try {
    const res = await verifyRegisterCodeApi(form.email.trim(), emailCode.value.trim())
    if (res.code !== 0) {
      errors.emailCode = res.message || '验证码错误'
      return false
    }
  } catch (e: any) {
    errors.emailCode = e.message || '验证码校验失败'
    return false
  }
  return true
}

async function sendEmailCode() {
  if (!validateEmail()) return
  try {
    sendingEmailCode.value = true
    const res = await sendRegisterCodeApi(form.email.trim())
    if (res.code === 0) {
      toast.success(t('register.messages.sendCodeSuccess'))
    } else {
      toast.error(res.message || t('register.messages.sendCodeFailed'))
    }
  } catch (e: any) {
    const status = e?.response?.status
    if (status === 500) {
      toast.error(t('common.fatalErrorToast'))
    } else {
      toast.error(e.message || t('register.messages.sendCodeFailed'))
    }
  } finally {
    sendingEmailCode.value = false
  }
}

function validatePhone() {
  clearError('phone')
  if (!form.phone) return true
  const re = /^1[3-9]\d{9}$/
  if (!re.test(form.phone)) {
    errors.phone = '请输入有效的手机号码'
    return false
  }
  return true
}

function validatePassword() {
  clearError('password')
  if (!form.password) {
    errors.password = '请输入密码'
    return false
  }

  const result = validatePwdRules(form.password, form.account)
  if (!result.isValid) {
    errors.password = result.errors[0]
    return false
  }

  return true
}

function validateConfirmPassword() {
  clearError('confirmPassword')
  if (confirmPassword.value !== form.password) {
    errors.confirmPassword = '两次输入的密码不一致'
    return false
  }
  return true
}

function validateRole() {
  clearError('role')
  if (form.role === undefined || form.role === null) {
    errors.role = '请选择身份'
    return false
  }
  return true
}

const verifyCode = ref('')
const branchForm = reactive<BranchDTO>({ name: '', region: '', regulation: '' })

function needCode(): boolean {
  return form.role === 2 || form.role === 3 || form.role === 999 || form.role === UserRole.BRANCH_ADMIN
}

function codeKind(): 'admin' | 'sales' | 'branch' {
  if (form.role === 2) return 'admin'
  if (form.role === 3) return 'sales'
  return 'branch'
}

function validateCodeInput() {
  clearError('code')
  if (!needCode()) return true
  if (!verifyCode.value) {
    errors.code = t('register.errors.enterCode')
    return false
  }
  if (!validateCode(verifyCode.value, codeKind())) {
    errors.code = t('forgotPassword.codeError')
    return false
  }
  return true
}

function validateBranch() {
  clearError('branchName')
  if (form.role !== 999 && form.role !== UserRole.BRANCH_ADMIN) return true
  if (!branchForm.name.trim()) {
    errors.branchName = t('register.errors.enterBranchName')
    return false
  }
  return true
}

async function validateStep1() {
  const okAccount = await validateAccount()
  const okEmailCode = await validateEmailCode()
  const ok =
    okAccount &&
    okEmailCode &&
    validatePassword() &&
    validateConfirmPassword() &&
    validateEmail() &&
    validatePhone()
  return ok
}

function validateStep2() {
  const baseOk = validateRole() && validateCodeInput() && validateBranch()
  return baseOk
}

async function handleNext() {
  if (step.value === 1) {
    const ok = await validateStep1()
    if (!ok) return
  }
  if (step.value === 2 && !validateStep2()) return

  if (step.value < 3) {
    step.value++
    await nextTick()
    return
  }

  // Submit
  await submit()
}

function goBack() {
  if (step.value > 1) step.value--
}

async function submit() {
  loading.value = true
  try {
    const payload: RegisterDTO = {
      account: form.account.trim(),
      password: encryptPassword(form.password),
      email: form.email.trim() || undefined,
      phone: form.phone.trim() || undefined,
      locale: form.locale.trim() || undefined,
      role: (form.role === 999 || form.role === UserRole.BRANCH_ADMIN) ? UserRole.BRANCH_ADMIN : form.role,
      inviteCode: needCode() ? verifyCode.value : undefined,
      emailCode: emailCode.value.trim(),
      branchName: (form.role === 999 || form.role === UserRole.BRANCH_ADMIN) ? branchForm.name.trim() : undefined,
      branchRegion: (form.role === 999 || form.role === UserRole.BRANCH_ADMIN) ? branchForm.region?.trim() : undefined,
      branchRegulation: (form.role === 999 || form.role === UserRole.BRANCH_ADMIN) ? branchForm.regulation?.trim() : undefined,
    }
    const res = await registerApi(payload)
    if (res.code === 0) {
      if (form.role === 999 || form.role === UserRole.BRANCH_ADMIN) {
        // Auto login for branch admin
        const auth = useAuthStore()
        await auth.login({ account: form.account.trim(), password: form.password })
        toast.success('注册并创建陵园成功')
        router.push('/branch-admin')
      } else {
        toast.success(res.message || '注册成功')
        if (props.isModal) {
          emit('success')
        } else {
          router.push('/login')
        }
      }
      return
    }
    if (res.code === 4003) {
      errors.account = '账号已存在'
      toast.warning(res.message || '账号已存在')
      step.value = 1
      return
    }
    if (res.code === 5001) {
      toast.error(res.message || '注册失败，请稍后重试')
      return
    }
    toast.error(res.message || '注册失败')
  } catch (e: any) {
    toast.error(e.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  padding: var(--space-8) var(--space-4);
}

.register-page.is-modal {
  min-height: auto;
  padding: 0;
  display: block;
}

.register-page.is-modal .container {
  width: 100%;
  max-width: none;
  padding: 0;
}

.register-page.is-modal .register-card {
  max-width: none;
  box-shadow: none;
  border: none;
  display: flex;
  flex-direction: column;
  max-height: 85vh;
}

.register-page.is-modal .card-body {
  overflow-y: auto;
  padding-right: var(--space-2);
}

/* Modal specific compact styles */
.register-page.is-modal .title {
  font-size: var(--font-size-xl);
  margin-bottom: 0;
}

.register-page.is-modal .subtitle {
  font-size: var(--font-size-sm);
  margin-bottom: var(--space-2);
}

.register-page.is-modal .progress-bar {
  margin: var(--space-3) 0;
}

.register-page.is-modal .form-group {
  margin-bottom: var(--space-3);
}

.register-page.is-modal .form-label {
  margin-bottom: 4px;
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
.form-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: var(--space-3);
}

@media (min-width: 640px) {
  .form-grid {
    grid-template-columns: 1fr 1fr;
    gap: var(--space-3) var(--space-4);
  }

  .form-group.full-width {
    grid-column: 1 / -1;
  }
}

.register-card {
  width: 100%;
  max-width: 560px;
}

.title {
  margin: 0 0 var(--space-2);
  font-size: var(--font-size-2xl);
  font-weight: 600;
  color: var(--text-primary);
}

.subtitle {
  margin: 0;
  font-size: var(--font-size-base);
  color: var(--text-secondary);
}

/* Progress bar */
.progress-bar {
  position: relative;
  margin: var(--space-6) 0;
}

.progress-steps {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-3);
}

.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2);
  flex: 1;
  position: relative;
}

.step-number {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: var(--stone-200);
  color: var(--stone-600);
  font-size: var(--font-size-sm);
  font-weight: 600;
  transition:
    background-color var(--transition-fast),
    color var(--transition-fast);
}

.step.active .step-number {
  background: var(--accent-ochre);
  color: #fff;
}

.step.completed .step-number {
  background: var(--stone-800);
  color: #fff;
}

.step-label {
  font-size: var(--font-size-xs);
  color: var(--text-secondary);
  text-align: center;
}

.step.active .step-label {
  color: var(--accent-ochre-dark);
  font-weight: 500;
}

.progress-line {
  height: 4px;
  background: var(--stone-200);
  border-radius: 2px;
  overflow: hidden;
  position: relative;
}

.progress-fill {
  height: 100%;
  background: var(--accent-ochre);
  transition: width var(--transition-normal);
}

/* Sections */
.section-desc {
  margin: 0 0 var(--space-6);
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  text-align: center;
}

/* Password input */
.password-input {
  position: relative;
}

.password-toggle {
  position: absolute;
  right: var(--space-3);
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: var(--text-muted);
  cursor: pointer;
  padding: var(--space-1);
  border-radius: var(--radius-sm);
  transition: color var(--transition-fast);
}

.password-toggle:hover {
  color: var(--text-secondary);
}

/* Role cards */
.role-cards {
  display: grid;
  gap: var(--space-4);
}

.role-card {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  padding: var(--space-5);
  border: 2px solid var(--border-medium);
  border-radius: var(--radius-xl);
  background: var(--bg-card);
  cursor: pointer;
  transition:
    border-color var(--transition-fast),
    box-shadow var(--transition-fast);
}

.role-card:hover {
  border-color: var(--accent-ochre-light);
  box-shadow: var(--shadow-md);
}

.role-card.selected {
  border-color: var(--accent-ochre);
  box-shadow: var(--focus-ring);
}

.role-icon {
  color: var(--accent-ochre);
  flex-shrink: 0;
}

.role-content {
  flex: 1;
}

.role-title {
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: var(--space-1);
}

.role-desc {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.role-check {
  color: var(--accent-ochre);
  opacity: 0;
  transition: opacity var(--transition-fast);
}

.role-card.selected .role-check {
  opacity: 1;
}

/* Confirmation list */
.confirm-list {
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.confirm-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--space-4) var(--space-5);
  border-bottom: 1px solid var(--border-light);
}

.confirm-item:last-child {
  border-bottom: none;
}

.confirm-item .label {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.confirm-item .value {
  font-weight: 500;
  color: var(--text-primary);
}

/* Actions */
.actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--space-3);
}

.switch-link {
  margin: var(--space-4) 0 0;
  text-align: center;
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.switch-link a {
  color: var(--accent-ochre);
  text-decoration: none;
  font-weight: 500;
}

.switch-link a:hover {
  text-decoration: underline;
}

/* Responsive */
@media (max-width: 640px) {
  .register-card {
    border-radius: 0;
    border-left: 0;
    border-right: 0;
  }
  .actions {
    flex-direction: column;
  }
}

.password-strength {
  margin-top: 0.5rem;
  display: flex;
  align-items: center;
  gap: 10px;
}
.strength-bar {
  flex: 1;
  display: flex;
  gap: 4px;
  height: 4px;
}
.strength-segment {
  flex: 1;
  border-radius: 2px;
  transition: background-color 0.3s ease;
}
.strength-text {
  font-size: 12px;
  min-width: 3em;
  text-align: right;
  font-weight: 500;
}
</style>
