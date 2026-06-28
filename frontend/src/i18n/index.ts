import { createI18n } from 'vue-i18n'
import zhCN from './locales/zh-CN'
import enUS from './locales/en-US'
import frFR from './locales/fr-FR'

const savedLocale = localStorage.getItem('user-locale') || 'zh-CN'

const i18n = createI18n({
  legacy: false, // Switch to Composition API mode
  allowComposition: true,
  globalInjection: true,
  locale: savedLocale, // Default locale
  fallbackLocale: 'en-US', // Fallback locale
  messages: {
    'zh-CN': zhCN,
    'en-US': enUS,
    'fr-FR': frFR,
  },
})

export default i18n
