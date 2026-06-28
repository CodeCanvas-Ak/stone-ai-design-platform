<template>
  <div class="user-profile-edit">
    <div class="form-group avatar-group">
      <label class="form-label">{{ t('user.profile.avatar') }}</label>
      <div class="avatar-edit-container">
        <div class="avatar-preview" @click="triggerAvatarUpload">
          <img
            v-if="userAvatar"
            :src="userAvatar"
            class="user-avatar"
            alt="User Avatar"
          />
          <div v-else class="user-avatar-placeholder">
            {{ authStore.user?.account.charAt(0).toUpperCase() }}
          </div>
          <div class="avatar-overlay">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M23 19a2 2 0 01-2 2H3a2 2 0 01-2-2V8a2 2 0 012-2h4l2-3h6l2 3h4a2 2 0 012 2z" />
              <circle cx="12" cy="13" r="4" />
            </svg>
          </div>
        </div>
        <div class="avatar-actions">
          <button type="button" class="btn btn-outline-secondary btn-sm" @click="triggerAvatarUpload">
            {{ t('user.profile.changeAvatar') }}
          </button>
          <p class="form-hint">{{ t('user.profile.avatarHint') }}</p>
        </div>
        <input
          type="file"
          ref="avatarInput"
          class="hidden-input"
          accept="image/*"
          @change="handleAvatarUpload"
        />
      </div>
    </div>

    <div class="form-group">
      <label class="form-label">{{ t('user.profile.username') }}</label>
      <input
        type="text"
        class="form-control"
        :value="authStore.user?.account"
        disabled
      />
      <p class="form-hint">{{ t('user.profile.usernameHint') }}</p>
    </div>

    <div class="form-group">
      <label class="form-label" for="profile-phone">{{ t('user.profile.phone') }}</label>
      <input
        id="profile-phone"
        v-model="form.phone"
        type="tel"
        class="form-control"
        :placeholder="t('user.profile.phonePlaceholder')"
      />
    </div>

    <div class="form-actions">
      <button class="btn btn-secondary" @click="$emit('cancel')">{{ t('common.cancel') }}</button>
      <button class="btn btn-primary" @click="handleSave" :disabled="loading">
        {{ loading ? t('common.loading') : t('user.profile.save') }}
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { updateProfileApi, getProfileApi } from '@/api/user'
import { uploadPattern } from '@/api/pattern'
import { toast } from 'vue3-toastify'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
const emit = defineEmits(['cancel', 'success'])
const authStore = useAuthStore()
const loading = ref(false)
const avatarInput = ref<HTMLInputElement | null>(null)
const userAvatar = ref<string>('')

const form = reactive({
  phone: ''
})

onMounted(async () => {
  // Initialize form with current user data
  if (authStore.user) {
    // Try to load from store first (fastest)
    if (authStore.user.phone) {
      form.phone = authStore.user.phone
    }

    try {
      const profile = await getProfileApi()
      form.phone = profile.phone || form.phone || ''
      
      // Update store with latest profile data to ensure persistence
      const updates: any = {}
      if (profile.phone !== authStore.user.phone) updates.phone = profile.phone
      if (profile.email !== authStore.user.email) updates.email = profile.email
      if (profile.avatarUrl && profile.avatarUrl !== authStore.user.avatarUrl) {
        updates.avatarUrl = profile.avatarUrl
        userAvatar.value = profile.avatarUrl
      } else if (!userAvatar.value) {
        loadUserAvatar()
      }
      
      if (Object.keys(updates).length > 0) {
        authStore.updateUser(updates)
      }
    } catch (e) {
      console.error('Failed to load profile', e)
      loadUserAvatar()
    }
  }
})

function loadUserAvatar() {
  if (!authStore.user) return
  if (authStore.user.avatarUrl) {
    userAvatar.value = authStore.user.avatarUrl
  } else {
    // 尝试从旧的 localStorage key 获取，作为兼容
    // Try to get from legacy localStorage key for compatibility
    const cachedAvatar = localStorage.getItem(`user_avatar_${authStore.user.userId}`)
    if (cachedAvatar) {
      userAvatar.value = cachedAvatar
    }
  }
}

function triggerAvatarUpload() {
  avatarInput.value?.click()
}

async function handleAvatarUpload(event: Event) {
  const file = (event.target as HTMLInputElement).files?.[0]
  if (!file) return

  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    toast.error(t('user.profile.uploadTypeErr'))
    return
  }

  // 验证文件大小 (例如限制 2MB)
  if (file.size > 2 * 1024 * 1024) {
    toast.error(t('user.profile.uploadSizeErr'))
    return
  }

  try {
    toast.info(t('user.profile.uploading'), { autoClose: 1000 })

    // 本地预览
    const reader = new FileReader()
    reader.onload = (e) => {
      userAvatar.value = e.target?.result as string
    }
    reader.readAsDataURL(file)

    const creatorId = authStore.user?.userId || '0';

    const patternId = await uploadPattern(file, {
      name: `avatar_${authStore.user?.account || 'user'}_${Date.now()}`,
      category: 'picture',
      createdBy: creatorId
    })

    // 等待一小会儿确保后端处理完成
    setTimeout(async () => {
        try {
            const { getPatternById } = await import('@/api/pattern')
            const pattern = await getPatternById(patternId)
            if (pattern) {
                 // Use proxy endpoint to avoid CORS/access issues with direct OBS URLs
                 const apiBase = import.meta.env.VITE_API_BASE || '/tombstone/api'
                 const proxyUrl = `${apiBase}/pattern/image/${patternId}`
                 
                 userAvatar.value = proxyUrl
                 
                 // 调用更新个人信息接口保存头像 URL
                 await updateProfileApi({
                   avatarUrl: proxyUrl
                 })
                 
                 // 更新 store 中的用户信息
                 authStore.updateUser({ avatarUrl: proxyUrl })
                 
                 toast.success(t('user.profile.uploadSuccess'))
            } else {
                 toast.warning(t('user.profile.uploadSuccessLocal'))
            }
        } catch (err) {
            console.error('Failed to update avatar', err)
            toast.error(t('user.profile.uploadFail'))
        }
    }, 500)

  } catch (e) {
    console.error(e)
    toast.error(t('user.profile.uploadFailed'))
  } finally {
    if (avatarInput.value) {
      avatarInput.value.value = ''
    }
  }
}

async function handleSave() {
  loading.value = true
  try {
    await updateProfileApi({
      phone: form.phone || undefined
    })
    
    // Update local store immediately
    authStore.updateUser({ phone: form.phone })

    // Refresh profile to ensure we have latest data
    try {
        const profile = await getProfileApi()
        if (profile.phone) {
           form.phone = profile.phone
           authStore.updateUser({ phone: profile.phone })
        }
    } catch {}

    toast.success(t('user.profile.success'))
    emit('success')
  } catch (e: any) {
    toast.error(e.message || t('user.profile.failed'))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.user-profile-edit {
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

.form-control:disabled {
  background-color: var(--stone-100);
  cursor: not-allowed;
}

.form-hint {
  margin-top: var(--space-1);
  font-size: var(--font-size-xs);
  color: var(--text-secondary);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-3);
  margin-top: var(--space-6);
}

.avatar-group {
  margin-bottom: var(--space-6);
}

.avatar-edit-container {
  display: flex;
  align-items: center;
  gap: var(--space-4);
}

.avatar-preview {
  position: relative;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid var(--border-medium);
  transition: border-color var(--transition-fast);
}

.avatar-preview:hover {
  border-color: var(--accent-ochre);
}

.avatar-preview:hover .avatar-overlay {
  opacity: 1;
}

.user-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-avatar-placeholder {
  width: 100%;
  height: 100%;
  background-color: var(--stone-200);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--font-size-2xl);
  font-weight: bold;
  color: var(--stone-600);
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  opacity: 0;
  transition: opacity var(--transition-fast);
}

.avatar-actions {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.hidden-input {
  display: none;
}
</style>
