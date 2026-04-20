<template>
<svg :class="iconClass" v-bind="$attrs" :style="{color:color}">
  <use :xlink:href="iconName"></use>
</svg>
</template>

<script setup>
import {computed} from 'vue'
const props=defineProps({
  name:{
    type:'String',
    required:true
  },
  color:{
    type:String,
    default:''
  }
})
const iconName=computed(()=>{
  return `#icon-${props.name}`
})
const iconClass=computed(()=>{
  if(props.name)
{
  return `svg-icon icon-${props.name}`
}
  return `svg-icon`
})
</script>

<style scoped>
.svg-icon{

}
</style>