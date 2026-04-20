<template>
  <el-dialog
    v-model="visible"
    :modal="true"
    :title="props.title"
    :width="props.width"

  >
    <span>
      <slot name="content"></slot>
    </span>
    <template #footer>
      <div class="dialog-footer">
        <slot name="footer"></slot>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import {computed} from 'vue'
const props = defineProps({
  dialogVisible: {
    type: Boolean,
    default: false
  },
  title: {
    type: String,
    default: ''
  },
  width: {
    type: String,
    default: '500'
  }
})

const emit = defineEmits(['update:dialogVisible'])

// 使用计算属性确保双向绑定
const visible = computed({
  get() {
    return props.dialogVisible
  },
  set(val) {


    emit('update:dialogVisible', val)
  }
})

</script>