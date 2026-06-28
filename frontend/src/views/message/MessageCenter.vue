<template>
  <div class="message-center-page">
    <div class="wechat-layout">
      <!-- Left Sidebar: Contact List -->
      <div class="sidebar">
        <div class="sidebar-header">
          <div class="search-box">
            <span class="icon">🔍</span>
            <input type="text" :placeholder="t('common.search')" v-model="contactSearchQuery" />
          </div>
        </div>

        <div class="contact-list">
          <div
            v-for="contact in filteredContacts"
            :key="contact.id"
            class="contact-item"
            :class="{ active: currentContactId === contact.id }"
            @click="selectContact(contact)"
          >
            <div class="avatar">{{ getAvatarChar(contact.name) }}</div>
            <div class="info">
              <div class="name-row">
                <span class="name">{{ contact.name }}</span>
                <span class="time" v-if="contact.lastMessageTime">{{
                  formatTimeShort(contact.lastMessageTime)
                }}</span>
              </div>
              <div class="preview-row">
                <span class="message-preview">{{ contact.lastMessage || t('message.empty') }}</span>
                <span class="unread-badge" v-if="contact.unreadCount > 0">{{
                  contact.unreadCount
                }}</span>
              </div>
            </div>
          </div>

          <div v-if="filteredContacts.length === 0" class="empty-contacts">
            {{ t('common.noData') }}
          </div>
        </div>
      </div>

      <!-- Right Main Area: Chat Window -->
      <div class="chat-window">
        <template v-if="currentContactId">
          <div class="chat-header">
            <h3>{{ currentContactName }}</h3>
            <div class="chat-search">
              <span class="icon">🔍</span>
              <input type="text" :placeholder="t('common.search')" v-model="chatSearchQuery" />
              <button v-if="chatSearchQuery" class="clear-btn" @click="chatSearchQuery = ''">
                ×
              </button>
            </div>
          </div>

          <div class="message-list" ref="messageListRef">
            <div v-if="initialLoading" class="loading-state">{{ t('message.loading') }}</div>
            <div v-else-if="filteredDisplayMessages.length === 0" class="empty-state">
              <p>{{ t('message.empty') }}</p>
            </div>
            <template v-else>
              <div
                v-for="msg in filteredDisplayMessages"
                :key="msg.id"
                class="message-item"
                :class="{
                  'message-own': isOwnMessage(msg),
                  'message-other': !isOwnMessage(msg),
                  'message-system': msg?.type === MessageType.SYSTEM_NOTICE,
                }"
              >
                <div class="message-avatar" v-if="msg && msg.type !== MessageType.SYSTEM_NOTICE">
                  <img
                    v-if="getAvatarUrl(msg.senderId)"
                    :src="getAvatarUrl(msg.senderId) || undefined"
                    class="avatar-img"
                    alt="avatar"
                  />
                  <span v-else>{{ getAvatarChar(msg.senderName) }}</span>
                </div>
                <div class="message-content-wrapper" v-if="msg">
                  <div class="message-info">
                    <span class="sender-name">{{ msg.senderName }}</span>
                    <span class="time">{{ formatTime(msg.createdAt) }}</span>
                  </div>
                  <div class="message-bubble">
                    {{ msg.content }}
                  </div>
                </div>
              </div>
            </template>
          </div>

          <div class="message-input-area">
            <textarea
              v-model="inputContent"
              :placeholder="t('message.inputPlaceholder')"
              @keydown.enter.prevent="handleSend"
              :disabled="sending"
            ></textarea>
            <div class="input-actions">
              <span class="hint">{{ t('message.enterHint') }}</span>
              <button
                class="btn-send"
                @click="handleSend"
                :disabled="!inputContent.trim() || sending"
              >
                {{ sending ? t('message.sending') : t('message.send') }}
              </button>
            </div>
          </div>
        </template>

        <div v-else class="no-chat-selected">
          <div class="placeholder-icon">💬</div>
          <p>{{ t('message.selectContact') || 'Select a contact to start chatting' }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick, computed, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute } from 'vue-router'
import { messageApi } from '@/api/message'
import { MessageType } from '@/types/message'
import type { Message } from '@/types/message'
import { toast } from 'vue3-toastify'
import { useAuthStore } from '@/stores/auth'
import { getSalespersonsApi } from '@/api/user'
import { getUserBranchRoles, getBranchUserRoles } from '@/api/userBranchRole'
import { UserRole } from '@/types/role'
import { getUsers } from '@/api/admin'

interface Contact {
  id: string
  name: string
  role: number
  lastMessage?: string
  lastMessageTime?: string
  unreadCount: number
  avatarUrl?: string
}

const { t, locale } = useI18n()
const route = useRoute()
const authStore = useAuthStore()
const messages = ref<Message[]>([])
const inputContent = ref('')
const initialLoading = ref(true)
const sending = ref(false)
const messageListRef = ref<HTMLElement | null>(null)
const defaultSalespersonId = ref<string | null>(null)
const currentContactId = ref<string | null>(null)
const contacts = ref<Contact[]>([])
const contactSearchQuery = ref('')
const chatSearchQuery = ref('')
let pollTimer: number | null = null

const isOnline = computed(() => authStore.isLoggedIn)

const filteredContacts = computed(() => {
  if (!contactSearchQuery.value) return contacts.value
  const query = contactSearchQuery.value.toLowerCase()
  return contacts.value.filter((c) => c.name.toLowerCase().includes(query))
})

const currentContactName = computed(() => {
  return contacts.value.find((c) => c.id === currentContactId.value)?.name || ''
})

// Filter messages based on currentContactId
const displayMessages = computed(() => {
  if (!currentContactId.value) return []
  return messages.value.filter(
    (m) => m.senderId === currentContactId.value || m.receiverId === currentContactId.value,
  )
})

const filteredDisplayMessages = computed(() => {
  const list = displayMessages.value
  const q = chatSearchQuery.value.trim().toLowerCase()
  if (!q) return list

  return list.filter((m) => {
    const content = (m.content || '').toLowerCase()
    const senderName = (m.senderName || '').toLowerCase()
    return content.includes(q) || senderName.includes(q)
  })
})

// Helper: Format short time for contact list
const formatTimeShort = (isoString?: string) => {
  if (!isoString) return ''
  const date = new Date(isoString)
  if (Number.isNaN(date.getTime())) return ''
  const now = new Date()
  const isToday =
    date.getDate() === now.getDate() &&
    date.getMonth() === now.getMonth() &&
    date.getFullYear() === now.getFullYear()

  if (isToday) {
    return date.toLocaleTimeString(locale.value, { hour: '2-digit', minute: '2-digit' })
  } else {
    return date.toLocaleDateString(locale.value, { month: '2-digit', day: '2-digit' })
  }
}

// Select a contact
const selectContact = (contact: Contact) => {
  currentContactId.value = contact.id
  chatSearchQuery.value = ''
  // Mark messages as read locally
  // In a real app, you might want to call markAsRead for all unread messages from this user here
  nextTick(scrollToBottom)
}

// Fetch Contacts (Salespersons for Customers, Customers for Salespersons)
const fetchContacts = async () => {
  if (!authStore.user?.userId) return

  try {
    let rawContacts: { id: string; name: string; role: number }[] = []

    if (authStore.isSalesperson) {
      // Logic for Salesperson: Get all customers in their branch
      // 1. Get current salesperson's branch
      const myRoles = await getUserBranchRoles(authStore.user.userId)
      const salesRole = myRoles.find((r) => r.roleId === UserRole.SALESPERSON)

      if (salesRole) {
        const branchId = salesRole.branchId
        // 2. Get all users in that branch
        const branchUsers = await getBranchUserRoles(branchId)
        // 3. Filter for customers
        const customerIds = branchUsers
          .filter((r) => r.roleId === UserRole.CUSTOMER)
          .map((r) => r.userId)

        // 4. Get user details (Assuming we have an API or just use what we have)
        // Since we don't have a bulk get users by IDs endpoint, we might need to fetch all or rely on message history
        // Optimization: Use message history to build contact list first, then augment with branch users

        // Approach: Build contacts from message history + fetch all users (for names)
        const allUsers = await getUsers()
        const customerMap = new Map(
          allUsers.filter((u) => customerIds.includes(u.id)).map((u) => [u.id, u]),
        )

        // Add customers from branch
        customerIds.forEach((id) => {
          const u = customerMap.get(id)
          if (u) {
            rawContacts.push({
              id: u.id,
              name: u.account,
              role: UserRole.CUSTOMER,
              avatarUrl: u.avatarUrl,
            } as any)
          }
        })
      }
    } else {
      // Logic for Customer: Get Salespersons
      const sales = await getSalespersonsApi()
      rawContacts = sales.map((s) => ({
        id: s.id,
        name: s.account,
        role: s.role,
        avatarUrl: s.avatarUrl,
      }))
      if (sales.length > 0) {
        defaultSalespersonId.value = sales[0].id
      }
    }

    // Merge with Message History to set last message and time
    // Also ensures users we have chatted with are in the list even if not in "directory" (edge case)
    const contactMap = new Map(rawContacts.map((c) => [c.id, c]))

    // Add any contacts from messages that are missing
    messages.value.forEach((msg) => {
      const otherId = isOwnMessage(msg) ? msg.receiverId : msg.senderId
      if (!contactMap.has(otherId) && otherId !== '0') {
        // 0 usually system
        // We might not know the name if not in directory, fallback to ID or "Unknown"
        // Ideally backend provides senderName/receiverName in message
        const name = isOwnMessage(msg) ? 'User ' + otherId : msg.senderName || 'User ' + otherId
        // Use avatar from message if available
        const avatarUrl = !isOwnMessage(msg) ? msg.senderAvatar : undefined
        contactMap.set(otherId, { id: otherId, name: name, role: 0, avatarUrl } as any)
      }
    })

    // Update contacts list with message info
    contacts.value = Array.from(contactMap.values())
      .map((c) => {
        // Find active messages with this contact
        const chatMsgs = messages.value.filter((m) => m.senderId === c.id || m.receiverId === c.id)
        const lastMsg = chatMsgs.length > 0 ? chatMsgs[chatMsgs.length - 1] : null
        const unread = chatMsgs.filter((m) => m.senderId === c.id && m.status === 'unread').length

        return {
          ...c,
          lastMessage: lastMsg?.content || '',
          lastMessageTime: lastMsg?.createdAt,
          unreadCount: unread,
        }
      })
      .sort((a, b) => {
        // Sort by last message time desc
        const timeA = a.lastMessageTime ? new Date(a.lastMessageTime).getTime() : 0
        const timeB = b.lastMessageTime ? new Date(b.lastMessageTime).getTime() : 0
        return timeB - timeA
      })

    // Refresh online status for all contacts
    const userIds = contacts.value.map((c) => c.id)
    if (userIds.length > 0) {
      // const statusMap = await messageApi.getOnlineStatus(userIds);
      // if (statusMap) {
      //   onlineStatusMap.value = statusMap;
      // }
    }
  } catch (error) {
    console.error('Failed to fetch contacts:', error)
  }
}

// Watch route query for targetUserId
watch(
  () => route.query.targetUserId,
  (newVal) => {
    if (newVal && typeof newVal === 'string') {
      currentContactId.value = newVal
      // Ensure contact exists in list (handled in fetchContacts/refresh)
    }
  },
  { immediate: true },
)

// 格式化时间
const formatTime = (isoString?: string) => {
  if (!isoString) return ''
  const date = new Date(isoString)
  if (Number.isNaN(date.getTime())) return ''
  return date.toLocaleString(locale.value, {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  })
}

const getAvatarChar = (name?: string) => {
  const safeName = (name || '').trim()
  return safeName ? safeName.charAt(0) : '?'
}

const getAvatarUrl = (userId?: string) => {
  if (!userId) return null
  // Use authStore for current user
  if (authStore.user && String(userId) === String(authStore.user.userId)) {
    return authStore.user.avatarUrl
  }
  return null
}

// 判断是否是自己的消息
const isOwnMessage = (msg?: Message | null) => {
  if (!msg || !msg.senderId) return false
  // Ensure strict comparison with string ID
  return String(msg.senderId) === String(authStore.user?.userId)
}

// 滚动到底部
const scrollToBottom = async () => {
  await nextTick()
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

const isNearBottom = () => {
  const el = messageListRef.value
  if (!el) return true
  const threshold = 120
  return el.scrollHeight - el.scrollTop - el.clientHeight <= threshold
}

// 获取消息列表
const fetchMessages = async () => {
  if (!authStore.isLoggedIn) {
    initialLoading.value = false
    return
  }

  try {
    initialLoading.value = true
    const data = await messageApi.getMessages()
    // 确保消息按时间正序排列
    messages.value = data.sort(
      (a, b) => new Date(a.createdAt).getTime() - new Date(b.createdAt).getTime(),
    )

    // Update contacts based on new messages
    await fetchContacts()

    // 只有在数据真正变化时才可能需要滚动，这里先保留，但通常轮询不应强制滚动除非是新消息
    // await scrollToBottom(); // 暂时保留或根据需要优化

    // 自动标记最新收到的未读消息为已读 (only for active chat)
    if (currentContactId.value) {
      const unreadFromActive = messages.value.filter(
        (m) => m.senderId === currentContactId.value && m.status === 'unread',
      )
      if (unreadFromActive.length > 0) {
        const lastMsg = unreadFromActive[unreadFromActive.length - 1]
        await messageApi.markAsRead(lastMsg.id)
        // Update local unread count
        const contact = contacts.value.find((c) => c.id === currentContactId.value)
        if (contact) contact.unreadCount = 0
      }
    }
  } catch (error) {
    console.error('Failed to fetch messages:', error)
    toast.error(t('message.error.fetch'))
  } finally {
    initialLoading.value = false
  }
}

// 发送消息
const handleSend = async () => {
  if (!inputContent.value.trim() || sending.value) return

  if (!authStore.isLoggedIn) {
    toast.error('Please login first')
    return
  }

  const content = inputContent.value

  try {
    sending.value = true

    // 确定接收者：
    let receiverId = currentContactId.value

    // 如果没有选定联系人（新对话），尝试自动分配
    if (!receiverId) {
      if (!authStore.isSalesperson) {
        // 如果是客户，且没有默认销售，尝试获取
        if (!defaultSalespersonId.value) {
          // Re-fetch contacts to ensure default is set
          await fetchContacts()
        }
        receiverId = defaultSalespersonId.value
      }
    }

    if (!receiverId) {
      toast.error(t('message.error.noReceiver'))
      return
    }

    // Set current contact if not set
    if (!currentContactId.value) {
      currentContactId.value = receiverId
    }

    console.log('Sending message to:', receiverId) // Debug log

    const newMessage = await messageApi.sendMessage({
      receiverId: String(receiverId), // Ensure it's a string
      content: content,
      type: authStore.isSalesperson ? MessageType.SALES_RESPONSE : MessageType.USER_REQUEST,
    })

    if (newMessage) {
      messages.value.push(newMessage)
      inputContent.value = '' // 仅在成功后清空
      await scrollToBottom()
      // Update contact list (last message)
      await fetchContacts()
    }

    // 立即检查一次是否有自动回复
    setTimeout(checkNewMessages, 1000)
  } catch (error) {
    console.error('Failed to send message:', error)
    toast.error(t('message.error.send'))
  } finally {
    sending.value = false
  }
}

// 删除消息
const handleDelete = async (id: string) => {
  if (!confirm('Are you sure you want to delete this message?')) return

  try {
    await messageApi.deleteMessage(id)
    messages.value = messages.value.filter((m) => m.id !== id)
    toast.success('Message deleted')
  } catch (error) {
    console.error('Failed to delete message:', error)
    toast.error(t('message.error.delete') || 'Failed to delete')
  }
}

// 轮询检查新消息
const checkNewMessages = async () => {
  if (!authStore.isLoggedIn) return
  try {
    const data = await messageApi.getMessages()
    if (!Array.isArray(data)) return

    const currentIds = new Set(messages.value.map((m) => m.id))
    const newMsgs = data.filter((m) => !currentIds.has(m.id))
    if (newMsgs.length === 0) return

    newMsgs.sort((a, b) => new Date(a.createdAt).getTime() - new Date(b.createdAt).getTime())

    const shouldScroll =
      !!currentContactId.value &&
      isNearBottom() &&
      newMsgs.some(
        (m) => m.senderId === currentContactId.value || m.receiverId === currentContactId.value,
      )

    messages.value.push(...newMsgs)

    if (shouldScroll) {
      await scrollToBottom()
    }

    if (currentContactId.value) {
      const unreadFromActive = newMsgs.filter(
        (m) => m.senderId === currentContactId.value && m.status === 'unread',
      )
      if (unreadFromActive.length > 0) {
        const lastMsg = unreadFromActive[unreadFromActive.length - 1]
        await messageApi.markAsRead(lastMsg.id)
        const contact = contacts.value.find((c) => c.id === currentContactId.value)
        if (contact) contact.unreadCount = 0
      }
    }

    await fetchContacts()
  } catch (error) {
    console.error('Failed to check new messages:', error)
  }
}

onMounted(async () => {
  // fetchSalespersons(); // Moved to fetchContacts
  await fetchContacts()
  await fetchMessages()
  // 每10秒轮询一次
  pollTimer = window.setInterval(() => {
    void checkNewMessages()
  }, 10000)
})

onUnmounted(() => {
  if (pollTimer != null) {
    clearInterval(pollTimer)
    pollTimer = null
  }
})
</script>

<style scoped>
.message-center-page {
  height: 100%;
  padding-top: 80px; /* Add padding for header */
  box-sizing: border-box;
}

/* WeChat Layout */
.wechat-layout {
  display: flex;
  width: 1000px;
  height: 100%;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

/* Sidebar */
.sidebar {
  width: 280px;
  background-color: #f7f7f7;
  border-right: 1px solid #e5e5e5;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 15px;
  background-color: #f7f7f7;
}

.search-box {
  display: flex;
  align-items: center;
  background-color: #e5e5e5;
  border-radius: 4px;
  padding: 5px 10px;
}

.search-box .icon {
  margin-right: 5px;
  color: #999;
}

.search-box input {
  border: none;
  background: transparent;
  outline: none;
  width: 100%;
  font-size: 14px;
}

.contact-list {
  flex: 1;
  overflow-y: auto;
}

.contact-item {
  display: flex;
  padding: 12px 15px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.contact-item:hover {
  background-color: #eaeaea;
}

.contact-item.active {
  background-color: #cce7fc; /* Light blue active state */
}

.contact-item .avatar {
  width: 40px;
  height: 40px;
  background-color: #3b82f6;
  color: #fff;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  margin-right: 10px;
  flex-shrink: 0;
  position: relative;
}

.contact-item .avatar.online::after {
  content: '';
  position: absolute;
  bottom: -2px;
  right: -2px;
  width: 12px;
  height: 12px;
  background-color: #52c41a;
  border: 2px solid #fff;
  border-radius: 50%;
}

.contact-item .info {
  flex: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.name-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
}

.contact-item .name {
  font-weight: 500;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.contact-item .time {
  font-size: 12px;
  color: #999;
}

.preview-row {
  display: flex;
  justify-content: space-between;
}

.message-preview {
  font-size: 13px;
  color: #999;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex: 1;
}

.unread-badge {
  background-color: #ff4d4f;
  color: #fff;
  font-size: 12px;
  padding: 0 6px;
  border-radius: 10px;
  margin-left: 5px;
}

.empty-contacts {
  text-align: center;
  color: #999;
  padding: 20px;
}

/* Chat Window */
.chat-window {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

.chat-header {
  height: 60px;
  border-bottom: 1px solid #e5e5e5;
  display: flex;
  align-items: center;
  padding: 0 20px;
  background-color: #f5f5f5;
}

.chat-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
  flex: 1;
}

.chat-search {
  display: flex;
  align-items: center;
  gap: 6px;
  background-color: #e5e5e5;
  border-radius: 4px;
  padding: 5px 10px;
  min-width: 220px;
}

.chat-search .icon {
  color: #999;
}

.chat-search input {
  border: none;
  background: transparent;
  outline: none;
  width: 100%;
  font-size: 14px;
}

.clear-btn {
  border: none;
  background: transparent;
  color: #666;
  cursor: pointer;
  padding: 0 4px;
  font-size: 16px;
  line-height: 1;
}

/* Reusing existing message list styles with tweaks */
.message-list {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.loading-state,
.empty-state {
  text-align: center;
  color: #999;
  margin-top: 20px;
}

.message-item {
  display: flex;
  margin-bottom: 15px;
}

.message-own {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  background-color: #ccc;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: bold;
  flex-shrink: 0;
  overflow: hidden; /* Added to clip image */
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.message-own .message-avatar {
  background-color: #3b82f6;
  margin-left: 10px;
}

.message-other .message-avatar {
  background-color: #faad14; /* Sales color */
  margin-right: 10px;
}

.message-content-wrapper {
  max-width: 70%;
}

.message-info {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
  font-size: 12px;
  color: #999;
}

.message-own .message-info {
  justify-content: flex-end;
}

.message-bubble {
  padding: 10px 14px;
  border-radius: 4px;
  position: relative;
  word-wrap: break-word;
  line-height: 1.5;
}

.message-own .message-bubble {
  background-color: #95ec69; /* WeChat green */
  color: #000;
}

.message-other .message-bubble {
  background-color: #fff;
  border: 1px solid #e5e5e5;
  color: #333;
}

/* System Message Style */
.message-system {
  justify-content: center;
}

.message-system .message-bubble {
  background-color: #f5f5f5;
  color: #999;
  font-size: 12px;
  padding: 2px 10px;
  border: none;
}

/* Input Area */
.message-input-area {
  height: 160px;
  border-top: 1px solid #e5e5e5;
  background-color: #fff;
  display: flex;
  flex-direction: column;
}

.message-input-area textarea {
  flex: 1;
  border: none;
  padding: 10px 20px;
  resize: none;
  outline: none;
  font-family: inherit;
  font-size: 14px;
}

.input-actions {
  height: 50px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  padding: 0 20px;
}

.hint {
  font-size: 12px;
  color: #999;
  margin-right: 15px;
}

.btn-send {
  padding: 6px 20px;
  background-color: #e9e9e9;
  color: #07c160; /* WeChat green text */
  border: 1px solid #e5e5e5;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-send:hover:not(:disabled) {
  background-color: #d2d2d2;
}

.btn-send:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.no-chat-selected {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #ccc;
}

.placeholder-icon {
  font-size: 48px;
  margin-bottom: 10px;
}
</style>
