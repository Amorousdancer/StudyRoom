import { ref, computed, watch } from 'vue'

const THEME_KEY = 'studyroom-theme'

const theme = ref(localStorage.getItem(THEME_KEY) || 'light')

const applyTheme = (newTheme) => {
  if (newTheme === 'dark') {
    document.documentElement.setAttribute('data-theme', 'dark')
    document.body.classList.add('dark-mode')
  } else {
    document.documentElement.removeAttribute('data-theme')
    document.body.classList.remove('dark-mode')
  }
}

// 立即应用初始主题
applyTheme(theme.value)

export function useTheme() {
  const isDark = computed(() => theme.value === 'dark')

  const toggleTheme = () => {
    theme.value = theme.value === 'light' ? 'dark' : 'light'
  }

  const setTheme = (newTheme) => {
    theme.value = newTheme
  }

  watch(theme, (newTheme) => {
    applyTheme(newTheme)
    localStorage.setItem(THEME_KEY, newTheme)
  })

  return {
    theme,
    toggleTheme,
    setTheme,
    isDark
  }
}
