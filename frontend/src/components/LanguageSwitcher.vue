<template>
  <div class="language-switcher">
    <select v-model="currentLocale" @change="changeLanguage" class="lang-select">
      <option value="zh-CN">🇨🇳 中文</option>
      <option value="en-US">🇺🇸 English</option>
      <option value="fr-FR">🇫🇷 Français</option>
    </select>
  </div>
</template>

<script setup lang="ts">
import { useI18n } from 'vue-i18n'
import { ref, watch } from 'vue'

const { locale } = useI18n()
const currentLocale = ref(locale.value)

// Watch for external locale changes
watch(locale, (newVal) => {
  currentLocale.value = newVal as string
})

function changeLanguage(event: Event) {
  const target = event.target as HTMLSelectElement
  const newLocale = target.value
  locale.value = newLocale
  localStorage.setItem('user-locale', newLocale)
}
</script>

<style scoped>
.language-switcher {
  display: inline-flex;
  align-items: center;
}

.lang-select {
  padding: 6px 12px;
  border-radius: 20px;
  border: 1px solid #e0e0e0;
  background-color: #fff;
  cursor: pointer;
  font-size: 14px;
  color: #333;
  outline: none;
  transition: all 0.3s ease;
}

.lang-select:hover {
  border-color: #333;
}

.lang-select:focus {
  border-color: #000;
  box-shadow: 0 0 0 2px rgba(0,0,0,0.1);
}
</style>
