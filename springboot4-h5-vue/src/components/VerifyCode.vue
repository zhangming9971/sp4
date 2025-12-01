<template>
  <div class="verify-code-container">
    <van-field
      v-model="code"
      :name="name"
      :label="label"
      :placeholder="placeholder"
      :rules="rules"
      :maxlength="maxLength"
      :clearable="clearable"
      @input="handleInput"
    >
      <template #button>
        <van-button
          size="small"
          type="primary"
          :disabled="!canSend || countdown > 0"
          :loading="sending"
          @click="handleSendCode"
        >
          {{ countdown > 0 ? `${countdown}秒后重试` : sendButtonText }}
        </van-button>
      </template>
    </van-field>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import toast from '@/utils/toast'
import logger from '@/utils/logger'

const props = defineProps({
  // 验证码值（v-model）
  modelValue: {
    type: String,
    default: ''
  },
  // 字段名称
  name: {
    type: String,
    default: 'code'
  },
  // 标签
  label: {
    type: String,
    default: '验证码'
  },
  // 占位符
  placeholder: {
    type: String,
    default: '请输入验证码'
  },
  // 验证规则
  rules: {
    type: Array,
    default: () => [
      { required: true, message: '请输入验证码' },
      { pattern: /^\d{4,6}$/, message: '验证码格式不正确' }
    ]
  },
  // 最大长度
  maxLength: {
    type: Number,
    default: 6
  },
  // 是否可清除
  clearable: {
    type: Boolean,
    default: true
  },
  // 发送按钮文字
  sendButtonText: {
    type: String,
    default: '发送验证码'
  },
  // 是否可以发送（需要验证账号格式等）
  canSend: {
    type: Boolean,
    default: true
  },
  // 发送验证码的函数
  sendCode: {
    type: Function,
    default: null
  },
  // 倒计时时间（秒）
  countdownTime: {
    type: Number,
    default: 60
  }
})

const emit = defineEmits(['update:modelValue', 'send', 'input'])

const code = ref(props.modelValue)
const sending = ref(false)
const countdown = ref(0)

// 处理输入
const handleInput = (value) => {
  code.value = value
  emit('update:modelValue', value)
  emit('input', value)
}

// 发送验证码
const handleSendCode = async () => {
  if (!props.canSend) {
    toast.text('请先输入正确的账号信息')
    return
  }

  if (props.sendCode && typeof props.sendCode === 'function') {
    sending.value = true
    try {
      await props.sendCode()
      toast.success('验证码已发送')
      
      // 开始倒计时
      countdown.value = props.countdownTime
      const timer = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) {
          clearInterval(timer)
        }
      }, 1000)
      
      emit('send')
    } catch (error) {
      logger.error('发送验证码失败:', error)
    } finally {
      sending.value = false
    }
  } else {
    emit('send')
  }
}
</script>

<style scoped>
.verify-code-container {
  width: 100%;
}
</style>

