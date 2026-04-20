<template>
  <span class="number-roll" :style="{ '--duration': `${duration}ms` }">
    <template v-for="(digit, index) in digits" :key="index">
      <span class="digit-wrapper">
        <span
          class="digit-inner"
          :style="{ transform: `translateY(-${digit * digitHeight}px)` }"
        >
          <span
            v-for="n in 10"
            :key="n - 1"
            class="digit-item"
          >{{ n - 1 }}</span>
        </span>
      </span>
    </template>
  </span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  number: {
    type: Number,
    default: 0
  },
  duration: {
    type: Number,
    default: 800 // 动画持续时间(ms)
  }
})

const digitHeight = 22 // 每个数字的高度

const digits = computed(() => {
  const num = props.number || 0
  return String(num).split('').map(Number)
})
</script>

<style lang="scss" scoped>
.number-roll {
  display: inline-flex;
  align-items: center;
  gap: 1px;
}

.digit-wrapper {
  display: inline-block;
  height: 22px;
  overflow: hidden;
  position: relative;
}

.digit-inner {
  display: flex;
  flex-direction: column;
  transition: transform cubic-bezier(0.25, 1, 0.5, 1) var(--duration);
}

.digit-item {
  display: block;
  height: 22px;
  line-height: 22px;
  font-size: inherit;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}
</style>
