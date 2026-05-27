<template>
  <div class="base-skeleton">
    <el-skeleton :loading="loading" :animated="animated" :throttle="throttle">
      <template #template>
        <slot name="template">
          <!-- 默认模板：显示简单的骨架屏 -->
          <el-skeleton-item variant="rect" class="skeleton-rect" />
          <el-skeleton-item variant="text" class="skeleton-text" />
          <el-skeleton-item variant="text" class="skeleton-text" />
        </slot>
      </template>
      <template #default>
        <slot></slot>
      </template>
    </el-skeleton>
  </div>
</template>

<script setup>

defineProps({
  loading: {
    type: Boolean,
    default: false
  },
  animated: {
    type: Boolean,
    default: true
  },
  throttle: {
    type: Number,
    default: 0
  }
})
</script>

<style scoped>
.base-skeleton {
  width: 100%;
}

.skeleton-rect {
  width: 100%;
  height: 200px;
  margin-bottom: 16px;
}

.skeleton-text {
  margin-bottom: 8px;
}
</style>
