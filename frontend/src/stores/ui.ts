import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUIStore = defineStore('ui', () => {
  const isDrawerOpen = ref(false)

  function toggleDrawer() {
    isDrawerOpen.value = !isDrawerOpen.value
    if (isDrawerOpen.value) {
      document.body.style.overflow = 'hidden'
    } else {
      document.body.style.overflow = ''
    }
  }

  function openDrawer() {
    isDrawerOpen.value = true
    document.body.style.overflow = 'hidden'
  }

  function closeDrawer() {
    isDrawerOpen.value = false
    document.body.style.overflow = ''
  }

  return {
    isDrawerOpen,
    toggleDrawer,
    openDrawer,
    closeDrawer
  }
})
