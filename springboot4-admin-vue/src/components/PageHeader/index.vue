<template>
  <div class="page-header">
    <div class="header-content">
      <div class="header-left">
        <h2 class="title">{{ title }}</h2>
        <p v-if="description" class="description">{{ description }}</p>
      </div>
      <div v-if="$slots.extra" class="header-right">
        <slot name="extra"></slot>
      </div>
    </div>
    <div v-if="$slots.default" class="header-footer">
      <slot></slot>
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: {
    type: String,
    required: true
  },
  description: {
    type: String,
    default: ''
  }
})
</script>

<style lang="scss" scoped>
.page-header {
  margin-bottom: 20px;
  padding: 20px;
  background: #fff;
  border-radius: 4px;

  .header-content {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;

    .header-left {
      .title {
        margin: 0 0 8px 0;
        font-size: 20px;
        font-weight: 500;
        color: #303133;
      }

      .description {
        margin: 0;
        font-size: 14px;
        color: #909399;
      }
    }

    .header-right {
      flex-shrink: 0;
    }
  }

  .header-footer {
    margin-top: 16px;
    padding-top: 16px;
    border-top: 1px solid #ebeef5;
  }
}
</style>


