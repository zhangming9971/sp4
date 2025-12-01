# H5组件使用文档

本文档介绍项目中封装的组件及其使用方法。所有组件都支持从后端配置获取样式和主题。

## 目录

- [Toast 工具类](#toast-工具类)
- [Dialog 工具类](#dialog-工具类)
- [Dialog 组件](#dialog-组件)
- [Search 组件](#search-组件)
- [Button 组件](#button-组件)
- [Cell 组件](#cell-组件)
- [CellGroup 组件](#cellgroup-组件)
- [Badge 组件](#badge-组件)
- [Tag 组件](#tag-组件)
- [NoticeBar 组件](#noticebar-组件)
- [PullRefresh 组件](#pullrefresh-组件)
- [Header 组件](#header-组件)

## Toast 工具类

### 基本用法

```javascript
import toast from '@/utils/toast'

// 成功提示
toast.success('操作成功')

// 失败提示
toast.fail('操作失败')

// 加载提示
toast.loading('加载中...')

// 文本提示
toast.text('这是一条提示')

// 关闭Toast
toast.close()
```

### 高级用法

```javascript
// 使用配置对象
toast.success({
  message: '操作成功',
  duration: 3000,
  position: 'top'
})

// 使用国际化
toast.success('$t:common.success')

// 自定义样式
toast.fail({
  message: '操作失败',
  style: {
    backgroundColor: '#ff0000',
    color: '#fff'
  }
})
```

### API

- `toast.success(message, options)` - 显示成功提示
- `toast.fail(message, options)` - 显示失败提示
- `toast.loading(message, options)` - 显示加载提示
- `toast.text(message, options)` - 显示文本提示
- `toast.show(message, type, options)` - 通用方法
- `toast.close()` - 关闭当前Toast
- `toast.closeAll()` - 关闭所有Toast

## Dialog 工具类

### 基本用法

```javascript
import dialog from '@/utils/dialog'

// 提示对话框
dialog.alert('这是一条提示')

// 确认对话框
dialog.confirm('确定要删除吗？').then(() => {
  // 用户点击确认
}).catch(() => {
  // 用户点击取消
})

// 通用对话框
dialog.show({
  title: '提示',
  message: '这是一条消息',
  showCancelButton: true
})
```

### API

- `dialog.alert(message, title, options)` - 显示提示对话框
- `dialog.confirm(message, title, options)` - 显示确认对话框
- `dialog.show(options)` - 通用方法

## Dialog 组件

### 基本用法

```vue
<template>
  <Dialog
    v-model:show="showDialog"
    title="提示"
    message="这是一条消息"
    @confirm="handleConfirm"
    @cancel="handleCancel"
  />
</template>

<script setup>
import { ref } from 'vue'
import Dialog from '@/components/Dialog.vue'

const showDialog = ref(false)

const handleConfirm = () => {
  console.log('确认')
}

const handleCancel = () => {
  console.log('取消')
}
</script>
```

### Props

- `show` - 是否显示
- `title` - 标题
- `message` - 消息内容
- `theme` - 主题：round-button, default
- `showConfirmButton` - 是否显示确认按钮
- `showCancelButton` - 是否显示取消按钮
- `confirmButtonText` - 确认按钮文字
- `cancelButtonText` - 取消按钮文字
- `useConfig` - 是否使用配置（默认true）

## Search 组件

### 基本用法

```vue
<template>
  <Search
    v-model="keyword"
    placeholder="请输入搜索关键词"
    show-action
    @search="handleSearch"
    @cancel="handleCancel"
  />
</template>

<script setup>
import { ref } from 'vue'
import Search from '@/components/Search.vue'

const keyword = ref('')

const handleSearch = (value) => {
  console.log('搜索:', value)
}

const handleCancel = () => {
  keyword.value = ''
}
</script>
```

## Button 组件

### 基本用法

```vue
<template>
  <Button type="primary" @click="handleClick">
    点击按钮
  </Button>
</template>

<script setup>
import Button from '@/components/Button.vue'

const handleClick = () => {
  console.log('点击')
}
</script>
```

### Props

支持所有 van-button 的 props，并自动应用主题色配置。

## Cell 组件

### 基本用法

```vue
<template>
  <Cell
    title="标题"
    value="内容"
    is-link
    @click="handleClick"
  />
</template>

<script setup>
import Cell from '@/components/Cell.vue'
</script>
```

## CellGroup 组件

### 基本用法

```vue
<template>
  <CellGroup inset>
    <Cell title="标题1" value="内容1" />
    <Cell title="标题2" value="内容2" />
  </CellGroup>
</template>

<script setup>
import CellGroup from '@/components/CellGroup.vue'
import Cell from '@/components/Cell.vue'
</script>
```

## Badge 组件

### 基本用法

```vue
<template>
  <Badge :content="count" :max="99">
    <van-icon name="bell" />
  </Badge>
</template>

<script setup>
import Badge from '@/components/Badge.vue'
</script>
```

## Tag 组件

### 基本用法

```vue
<template>
  <Tag type="primary">标签</Tag>
  <Tag type="success" closeable @close="handleClose">可关闭标签</Tag>
</template>

<script setup>
import Tag from '@/components/Tag.vue'
</script>
```

## NoticeBar 组件

### 基本用法

```vue
<template>
  <NoticeBar
    text="这是一条通知"
    left-icon="volume-o"
    scrollable
  />
</template>

<script setup>
import NoticeBar from '@/components/NoticeBar.vue'
</script>
```

## PullRefresh 组件

### 基本用法

```vue
<template>
  <PullRefresh v-model="refreshing" @refresh="onRefresh">
    <div>内容</div>
  </PullRefresh>
</template>

<script setup>
import { ref } from 'vue'
import PullRefresh from '@/components/PullRefresh.vue'

const refreshing = ref(false)

const onRefresh = async () => {
  // 刷新数据
  await fetchData()
  refreshing.value = false
}
</script>
```

## Header 组件

### 基本用法

```vue
<template>
  <Header
    title="页面标题"
    show-back
    @back="handleBack"
  />
</template>

<script setup>
import Header from '@/components/Header.vue'
</script>
```

## 配置说明

所有组件都支持从后端配置获取样式。配置通过以下方式获取：

1. 组件会自动从 `useConfigStore` 获取配置
2. 配置可以通过 `useConfig` prop 控制是否使用（默认true）
3. 如果配置不存在，组件会使用默认样式

### 配置示例

后端配置示例（通过 `/api/h5/config/toast` 等接口返回）：

```json
{
  "toastConfig": {
    "position": "middle",
    "duration": 2000,
    "style": {
      "backgroundColor": "rgba(0, 0, 0, 0.8)",
      "color": "#fff"
    }
  },
  "buttonConfig": {
    "color": "#1989fa",
    "style": {
      "borderRadius": "4px"
    }
  }
}
```

## 国际化支持

所有组件都支持国际化，使用 `$t:` 前缀：

```javascript
toast.success('$t:common.success')
```

组件会自动翻译国际化key。

## 主题色支持

组件会自动应用主题色配置（从 `themeConfig` 获取）：

- Button 的 primary 类型会自动使用主题色
- Badge 默认使用主题色
- Tag 的 primary 类型会自动使用主题色

## 注意事项

1. 所有组件都保持与 Vant 组件 API 的兼容性
2. 可以通过 props 覆盖配置中的样式
3. 配置优先级：props > 组件配置 > 默认配置
4. 建议在应用启动时初始化配置：`configStore.initConfig()`

