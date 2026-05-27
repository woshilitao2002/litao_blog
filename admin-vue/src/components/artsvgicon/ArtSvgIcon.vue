<template>
  <Icon v-if="icon" :height="height"  :icon="icon"  />
</template>
<script setup>
import {Icon} from '@iconify/vue'

defineProps({
  icon:String,
  height:{
    type:String,
    default:'15'
  }
})
</script>