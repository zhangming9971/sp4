<template>
  <div class="feedback-container">
    <van-nav-bar :title="t('feedback.title')" fixed placeholder />
    
    <van-form @submit="onSubmit" class="feedback-form">
      <van-cell-group inset>
        <van-field
          v-model="feedbackForm.type"
          name="type"
          :label="t('feedback.type')"
          :placeholder="t('feedback.typePlaceholder')"
          readonly
          is-link
          @click="showTypePicker = true"
        />
        <van-field
          v-model="feedbackForm.content"
          name="content"
          :label="t('feedback.content')"
          type="textarea"
          :placeholder="t('feedback.contentPlaceholder')"
          rows="5"
          :rules="[{ required: true, message: t('feedback.contentRequired') }]"
          maxlength="500"
          show-word-limit
        />
        <van-field :label="t('feedback.images')">
          <template #input>
            <van-uploader
              v-model="fileList"
              :max-count="3"
              :after-read="afterRead"
              @delete="handleDelete"
            />
          </template>
        </van-field>
      </van-cell-group>

      <div class="feedback-button-wrapper">
        <van-button
          round
          block
          type="primary"
          native-type="submit"
          :loading="loading"
          :loading-text="t('common.submitting')"
        >
          {{ t('feedback.submit') }}
        </van-button>
      </div>
    </van-form>

    <!-- 反馈历史 -->
    <div class="feedback-history">
      <van-cell-group inset>
        <van-cell :title="t('feedback.history')" is-link @click="showHistory = true" />
      </van-cell-group>
    </div>

    <!-- 反馈类型选择器 -->
    <van-popup v-model:show="showTypePicker" position="bottom">
      <van-picker
        :columns="typeColumns"
        @confirm="onTypeConfirm"
        @cancel="showTypePicker = false"
      />
    </van-popup>

    <!-- 反馈历史弹窗 -->
    <van-popup v-model:show="showHistory" position="bottom" :style="{ height: '70%' }">
      <van-nav-bar :title="t('feedback.history')" @click-left="showHistory = false">
        <template #left>
          <van-icon name="cross" />
        </template>
      </van-nav-bar>
      <van-list
        v-model:loading="historyLoading"
        :finished="historyFinished"
        :finished-text="t('common.noMore')"
        @load="loadHistory"
      >
        <van-cell
          v-for="item in feedbackHistory"
          :key="item.id"
          :title="item.type"
          :label="item.content"
          :value="item.createTime"
        />
      </van-list>
    </van-popup>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import toast from '@/utils/toast'
import { submitFeedback, getFeedbackList } from '@/api/feedback'
import { uploadFile } from '@/api/upload'
import logger from '@/utils/logger'

const { t } = useI18n()

const feedbackForm = ref({
  type: '',
  content: ''
})

const fileList = ref([])
const loading = ref(false)
const showTypePicker = ref(false)
const showHistory = ref(false)
const feedbackHistory = ref([])
const historyLoading = ref(false)
const historyFinished = ref(false)
const historyPage = ref(1)

// 反馈类型选项
const typeColumns = computed(() => [
  { text: t('feedback.typeSuggestion'), value: 'suggestion' },
  { text: t('feedback.typeBug'), value: 'bug' },
  { text: t('feedback.typeOther'), value: 'other' }
])

// 选择反馈类型
const onTypeConfirm = ({ selectedOptions }) => {
  feedbackForm.value.type = selectedOptions[0].text
  showTypePicker.value = false
}

// 图片上传后处理
const afterRead = async (file) => {
  // 上传图片
  try {
    const res = await uploadFile(file.file)
    if (res && res.code === 200 && res.data) {
      file.url = res.data.url || res.data
    }
  } catch (error) {
    logger.error('图片上传失败:', error)
    toast.fail(t('feedback.imageUploadFailed'))
  }
}

// 删除图片
const handleDelete = (file) => {
  logger.debug('删除图片:', file)
}

// 提交反馈
const onSubmit = async () => {
  if (!feedbackForm.value.type) {
    toast.text(t('feedback.typeRequired'))
    return
  }

  if (!feedbackForm.value.content.trim()) {
    toast.text(t('feedback.contentRequired'))
    return
  }

  loading.value = true

  try {
    const images = fileList.value.map(file => file.url).filter(Boolean)
    const res = await submitFeedback({
      type: feedbackForm.value.type,
      content: feedbackForm.value.content,
      images
    })

    if (res && res.code === 200) {
      toast.success(t('feedback.submitted'))
      // 清空表单
      feedbackForm.value = {
        type: '',
        content: ''
      }
      fileList.value = []
    } else {
      toast.fail(res?.message || t('feedback.submitFailed'))
    }
  } catch (error) {
    logger.error('提交反馈失败:', error)
    toast.fail(t('feedback.submitFailed'))
  } finally {
    loading.value = false
  }
}

// 加载反馈历史
const loadHistory = async () => {
  historyLoading.value = true

  try {
    const res = await getFeedbackList({
      page: historyPage.value,
      size: 20
    })

    if (res && res.code === 200 && res.data) {
      const list = res.data.list || res.data || []
      if (historyPage.value === 1) {
        feedbackHistory.value = list
      } else {
        feedbackHistory.value.push(...list)
      }

      if (list.length < 20) {
        historyFinished.value = true
      }
    }
  } catch (error) {
    logger.error('加载反馈历史失败:', error)
  } finally {
    historyLoading.value = false
  }
}

onMounted(() => {
  // 可以预加载反馈历史
})
</script>

<style scoped>
.feedback-container {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 20px;
}

.feedback-form {
  margin-top: 10px;
}

.feedback-button-wrapper {
  padding: 20px 16px;
}

.feedback-history {
  margin-top: 20px;
}
</style>

