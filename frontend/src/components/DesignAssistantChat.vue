<template>
  <div 
    class="design-assistant-chat" 
    :style="containerStyle"
    ref="containerRef"
    @mousedown="startDrag"
    @touchstart="startDrag"
  >
    <!-- Chat Toggle Button -->
    <button 
      class="chat-toggle-btn" 
      @click="toggleChat"
      :class="{ 'active': isOpen }"
      :title="t('chat.toggleTitle')"
    >
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
        <path d="M21 11.5C21.0034 12.8199 20.6951 14.1219 20.1 15.3C19.3944 16.7118 18.3098 17.8992 16.9674 18.7293C15.6251 19.5594 14.0782 19.9994 12.5 20C11.1801 20.0035 9.87812 19.6951 8.7 19.1L3 21L4.9 15.3C4.30493 14.1219 3.99656 12.8199 4 11.5C4.00061 9.92179 4.44061 8.37488 5.27072 7.03258C6.10083 5.69028 7.28825 4.6056 8.7 3.90003C9.87812 3.30496 11.1801 2.99659 12.5 3H13C15.0843 3.11502 17.053 3.99479 18.5291 5.47089C20.0052 6.94699 20.885 8.91568 21 11V11.5Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
      </svg>
    </button>

    <!-- Chat Window -->
    <div v-if="isOpen" class="chat-window" @mousedown.stop @touchstart.stop>
      <div class="chat-header" @mousedown="startDrag" @touchstart="startDrag">
        <div class="header-title">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M12 2a10 10 0 1 0 10 10H12V2z"></path>
            <path d="M12 12 2.1 12.1"></path>
            <path d="M2.1 12.1a10 10 0 0 1 17.8-5.9"></path>
          </svg>
          <span>{{ t('chat.title') }}</span>
        </div>
        <button class="close-btn" @click="isOpen = false" @mousedown.stop @touchstart.stop>
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="18" y1="6" x2="6" y2="18"></line>
            <line x1="6" y1="6" x2="18" y2="18"></line>
          </svg>
        </button>
      </div>

      <div class="chat-messages" ref="messagesContainer">
        <div v-if="messages.length === 0" class="empty-state">
          <p>{{ t('chat.welcome') }}</p>
        </div>
        
        <div 
          v-for="(msg, index) in messages" 
          :key="index" 
          class="message-item"
          :class="msg.role"
        >
          <div class="message-content">
            {{ msg.content }}
          </div>
          <div class="message-time">
            {{ formatTime(msg.timestamp) }}
          </div>
        </div>

        <div v-if="isLoading" class="message-item assistant loading">
          <div class="typing-indicator">
            <span></span>
            <span></span>
            <span></span>
          </div>
        </div>
      </div>

      <div class="chat-input-area">
        <textarea 
          v-model="inputMessage" 
          @keydown.enter.prevent="handleSend"
          :placeholder="t('chat.placeholder')"
          :disabled="isLoading"
          rows="1"
          ref="textareaRef"
        ></textarea>
        <button 
          class="send-btn" 
          @click="handleSend"
          :disabled="!inputMessage.trim() || isLoading"
        >
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="22" y1="2" x2="11" y2="13"></line>
            <polygon points="22 2 15 22 11 13 2 9 22 2"></polygon>
          </svg>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, watch, onMounted, onUnmounted, computed } from 'vue';
import { useI18n } from 'vue-i18n';
import { sendChatMessage } from '@/api/chat';

const { t } = useI18n();

interface Message {
  role: 'user' | 'assistant';
  content: string;
  timestamp: number;
}

const isOpen = ref(false);
const inputMessage = ref('');
const isLoading = ref(false);
const messages = ref<Message[]>([]);
const messagesContainer = ref<HTMLElement | null>(null);
const textareaRef = ref<HTMLTextAreaElement | null>(null);
const containerRef = ref<HTMLElement | null>(null);

// Drag state
const position = ref({ right: 24, bottom: 100 }); // Default initial position
const isDragging = ref(false);
const dragStart = ref({ x: 0, y: 0, right: 0, bottom: 0 });

const containerStyle = computed(() => ({
  right: `${position.value.right}px`,
  bottom: `${position.value.bottom}px`
}));

const startDrag = (event: MouseEvent | TouchEvent) => {
  // Only left mouse button or touch
  if (event instanceof MouseEvent && event.button !== 0) return;

  isDragging.value = false; // Will be set to true if moved
  const clientX = event instanceof MouseEvent ? event.clientX : event.touches[0].clientX;
  const clientY = event instanceof MouseEvent ? event.clientY : event.touches[0].clientY;

  dragStart.value = {
    x: clientX,
    y: clientY,
    right: position.value.right,
    bottom: position.value.bottom
  };

  document.addEventListener('mousemove', onDrag);
  document.addEventListener('touchmove', onDrag);
  document.addEventListener('mouseup', stopDrag);
  document.addEventListener('touchend', stopDrag);
};

const onDrag = (event: MouseEvent | TouchEvent) => {
  const clientX = event instanceof MouseEvent ? event.clientX : event.touches[0].clientX;
  const clientY = event instanceof MouseEvent ? event.clientY : event.touches[0].clientY;

  const deltaX = dragStart.value.x - clientX; // Dragging left increases right value
  const deltaY = dragStart.value.y - clientY; // Dragging up increases bottom value

  // Threshold to consider it a drag vs click
  if (Math.abs(deltaX) > 3 || Math.abs(deltaY) > 3) {
    isDragging.value = true;
  }

  if (isDragging.value) {
    position.value.right = dragStart.value.right + deltaX;
    position.value.bottom = dragStart.value.bottom + deltaY;
  }
};

const stopDrag = () => {
  document.removeEventListener('mousemove', onDrag);
  document.removeEventListener('touchmove', onDrag);
  document.removeEventListener('mouseup', stopDrag);
  document.removeEventListener('touchend', stopDrag);
  
  // Reset isDragging after a short delay to prevent click event triggering
  setTimeout(() => {
    isDragging.value = false;
  }, 100);
};

const toggleChat = () => {
  if (isDragging.value) return;
  
  isOpen.value = !isOpen.value;
  if (isOpen.value) {
    nextTick(() => {
      scrollToBottom();
      textareaRef.value?.focus();
    });
  }
};

const scrollToBottom = () => {
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight;
  }
};

const formatTime = (timestamp: number) => {
  return new Date(timestamp).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
};

const handleSend = async () => {
  const text = inputMessage.value.trim();
  if (!text || isLoading.value) return;

  // Add user message
  messages.value.push({
    role: 'user',
    content: text,
    timestamp: Date.now()
  });
  
  inputMessage.value = '';
  isLoading.value = true;
  
  nextTick(() => scrollToBottom());

  try {
    const response = await sendChatMessage({ text });
    
    // Add assistant response
    messages.value.push({
      role: 'assistant',
      content: response.text,
      timestamp: Date.now()
    });
  } catch (error) {
    console.error('Chat error:', error);
    messages.value.push({
      role: 'assistant',
      content: t('chat.error') || 'Sorry, something went wrong. Please try again.',
      timestamp: Date.now()
    });
  } finally {
    isLoading.value = false;
    nextTick(() => scrollToBottom());
  }
};

// Auto-resize textarea
watch(inputMessage, () => {
  if (textareaRef.value) {
    textareaRef.value.style.height = 'auto';
    textareaRef.value.style.height = Math.min(textareaRef.value.scrollHeight, 100) + 'px';
  }
});
</script>

<style scoped>
.design-assistant-chat {
  position: fixed;
  z-index: 1000;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  /* Disable default browser drag image */
  user-select: none;
}

.chat-toggle-btn {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background-color: var(--primary-color, #4f46e5);
  color: white;
  border: none;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  cursor: grab; /* Change cursor to indicate draggable */
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1), background-color 0.2s;
}

.chat-toggle-btn:active {
  cursor: grabbing;
}

.chat-toggle-btn:hover {
  transform: scale(1.05);
  background-color: var(--primary-color-dark, #4338ca);
}

.chat-toggle-btn.active {
  transform: rotate(90deg) scale(0);
  opacity: 0;
}

.chat-window {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 380px;
  height: 500px;
  background-color: white;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  animation: slideIn 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid rgba(0, 0, 0, 0.05);
  cursor: default; /* Reset cursor for window content */
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(20px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.chat-header {
  padding: 16px;
  background-color: var(--primary-color, #4f46e5);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: grab; /* Allow dragging from header */
}

.chat-header:active {
  cursor: grabbing;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 16px;
  pointer-events: none; /* Let clicks pass to header for drag */
}

.close-btn {
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.8);
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  transition: all 0.2s;
}

.close-btn:hover {
  background-color: rgba(255, 255, 255, 0.1);
  color: white;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background-color: #f9fafb;
  display: flex;
  flex-direction: column;
  gap: 16px;
  cursor: text; /* Allow text selection in messages */
  user-select: text;
}

.empty-state {
  text-align: center;
  color: #6b7280;
  margin-top: 40px;
  font-size: 14px;
}

.message-item {
  max-width: 85%;
  display: flex;
  flex-direction: column;
}

.message-item.user {
  align-self: flex-end;
  align-items: flex-end;
}

.message-item.assistant {
  align-self: flex-start;
  align-items: flex-start;
}

.message-content {
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.5;
  word-wrap: break-word;
  white-space: pre-wrap;
}

.message-item.user .message-content {
  background-color: var(--primary-color, #4f46e5);
  color: white;
  border-bottom-right-radius: 4px;
}

.message-item.assistant .message-content {
  background-color: white;
  color: #1f2937;
  border: 1px solid #e5e7eb;
  border-bottom-left-radius: 4px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.message-time {
  font-size: 10px;
  color: #9ca3af;
  margin-top: 4px;
  margin-left: 2px;
  margin-right: 2px;
}

.chat-input-area {
  padding: 12px;
  background-color: white;
  border-top: 1px solid #e5e7eb;
  display: flex;
  gap: 8px;
  align-items: flex-end;
}

textarea {
  flex: 1;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 8px 12px;
  font-family: inherit;
  font-size: 14px;
  resize: none;
  max-height: 100px;
  outline: none;
  transition: border-color 0.2s;
}

textarea:focus {
  border-color: var(--primary-color, #4f46e5);
}

.send-btn {
  background-color: var(--primary-color, #4f46e5);
  color: white;
  border: none;
  border-radius: 8px;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background-color 0.2s;
  flex-shrink: 0;
}

.send-btn:hover {
  background-color: var(--primary-color-dark, #4338ca);
}

.send-btn:disabled {
  background-color: #d1d5db;
  cursor: not-allowed;
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
  background-color: white;
  border-radius: 12px;
  border-bottom-left-radius: 4px;
  border: 1px solid #e5e7eb;
}

.typing-indicator span {
  width: 6px;
  height: 6px;
  background-color: #9ca3af;
  border-radius: 50%;
  animation: bounce 1.4s infinite ease-in-out both;
}

.typing-indicator span:nth-child(1) { animation-delay: -0.32s; }
.typing-indicator span:nth-child(2) { animation-delay: -0.16s; }

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}

@media (max-width: 480px) {
  .chat-window {
    width: calc(100vw - 32px);
    height: calc(100vh - 120px);
    right: 16px;
  }
}
</style>
