import { defineStore } from 'pinia'
import { ref } from 'vue'

 const useWeatherStore = defineStore('weather', () => {
  const historyCities = ref([])

  function addCity(city) {
    // 如果城市已经存在，则先移除再添加（为了将最近搜索的放在前面）
    const index = historyCities.value.indexOf(city)
    if (index > -1) {
      historyCities.value.splice(index, 1)
    }
    historyCities.value.unshift(city)
    // 只保留最近5个
    if (historyCities.value.length > 5) {
      historyCities.value.splice(5)
    }
  }

  return { historyCities, addCity }
}, {
  persist: true // 持久化
})

export default useWeatherStore