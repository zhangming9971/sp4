<template>
  <div class="language-switcher">
    <van-popover
      v-model:show="showPopover"
      :actions="languageOptions"
      @select="handleSelect"
      placement="bottom-end"
    >
      <template #reference>
        <van-button size="small" type="default" icon="globe-o">
          {{ currentLanguage }}
        </van-button>
      </template>
    </van-popover>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { localStorage } from '@/utils/storage'
import { I18N_CONFIG } from '@/config'

const { locale } = useI18n()

const props = defineProps({
  // 支持的语言列表（如果未提供，使用配置中的列表）
  languages: {
    type: Array,
    default: () => I18N_CONFIG.supportedLocales.map(loc => {
      const labels = {
        'zh-CN': '中文',
        'en-US': 'English'
      }
      return {
        label: labels[loc] || loc,
        value: loc
      }
    })
  }
})

const showPopover = ref(false)

const currentLanguage = computed(() => {
  const lang = props.languages.find(l => l.value === locale.value)
  return lang ? lang.label : props.languages[0]?.label || '中文'
})

const languageOptions = computed(() => {
  return props.languages.map(lang => ({
    text: lang.label,
    value: lang.value
  }))
})

const handleSelect = (action) => {
  locale.value = action.value
  showPopover.value = false
  
  // 保存语言选择
  localStorage.set('h5_language', action.value)
}

// 初始化：从localStorage读取语言设置
onMounted(() => {
  const savedLang = localStorage.get('h5_language')
  if (savedLang && props.languages.some(l => l.value === savedLang)) {
    locale.value = savedLang
  }
})
</script>

<style scoped>
.language-switcher {
  display: inline-block;
}
</style>

