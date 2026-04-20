<template>
        <el-switch
        v-model="prop.isDark"
        size="large"
        inline-prompt
        :active-icon="darkInco"
        :inactive-icon="dayIcon"
        @change="changeTheme"
      >

      </el-switch>
</template>

<script setup>
import darkInco from '@/assets/svg/dark.svg?component'
import dayIcon from '@/assets/svg/day.svg?component'

import {defineProps,defineEmits} from 'vue'
const prop=defineProps({
  isDark:{
    type:Boolean,
    default:false
  }
})
const emit=defineEmits(['changeThemeEvent'])
const changeTheme=()=>{

emit('changeThemeEvent')

}
</script>
<style scoped>

</style>