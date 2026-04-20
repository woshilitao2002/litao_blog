<template>
  <div class="weather">
    <div v-if="loading" class="loading">
      <div class="weather-loader">
        <div class="sun"></div>
        <div class="cloud"></div>
      </div>
      <p>正在获取天气信息...</p>
    </div>
    <div v-else-if="error" class="error-container">
      <el-result
        icon="warning"
        title="城市信息获取失败"
        :sub-title="error"
      >
        <template #extra>
          <el-button type="primary" @click="retryLastCity">重试</el-button>
          <el-button @click="showSearchDialog">切换城市</el-button>
        </template>
      </el-result>
    </div>
    <div v-else class="weather2">
      <!-- 动态背景 -->
      <div class="weather-bg" :class="weatherBgClass"></div>

      <el-card class="weather-card">
        <div class="weather-app">
          <div class="weather-header">
            <div class="location">
              <h1>{{ citys?.city || '未知城市' }}</h1>
              <el-button
                type="primary"
                size="small"
                @click="showSearchDialog"
                class="search-btn"
              >
                <el-icon><Search /></el-icon>
                切换城市
              </el-button>
            </div>
            <div class="date-info">
              <div class="date">{{ formattedDate }}</div>
              <div class="time">{{ formattedTime }}</div>
              <div class="day">{{ weekday }}</div>
            </div>
          </div>

          <div class="weather-main">
            <div class="current-weather">
              <div class="weather-icon">
                <el-icon v-if="citys?.weather && citys.weather.includes('晴')" size="70" color="#fbc531">
                  <Sunny />
                </el-icon>
                <el-icon v-else-if="citys?.weather && (citys.weather.includes('云') || citys.weather.includes('阴'))" size="70" color="#636e72">
                  <MostlyCloudy />
                </el-icon>
                <el-icon v-else-if="citys?.weather && citys.weather.includes('雨')" size="70" color="#0984e3">
                  <Pouring />
                </el-icon>
                <el-icon v-else-if="citys?.weather && citys.weather.includes('雪')" size="70" color="#74b9ff">
                  <Cloudy />
                </el-icon>
                <el-icon v-else size="70" color="#fbc531">
                  <Sunny />
                </el-icon>
              </div>
              <div class="temperature">{{citys?.temperature || '--'}}°C</div>
              <div class="weather-description">{{citys?.weather || '未知天气'}}</div>
              <div class="weather-details">
                <div class="detail-item">
                  <el-icon><WindPower /></el-icon>
                  <span>{{ citys?.winddirection || '--' }}风 {{citys?.windpower || '--'}}级</span>
                </div>
                <div class="detail-item">
                  <el-icon><Watermelon /></el-icon>
                  <span>空气湿度 {{ citys?.humidity || '--' }}%</span>
                </div>
              </div>
            </div>

            <div class="forecast" v-if="citysList[0]?.casts?.length">
              <h2 class="forecast-title">未来天气</h2>
              <div class="forecast-container">
                <div v-for="(item,index) in citysList[0].casts" :key="item.date" class="forecast-item" :class="{ 'today': isToday(item.date) }">
                  <div class="forecast-day">
                    <span>{{ fors(item,index) }}</span>
                  </div>
                  <div class="forecast-date">{{ item.date.split('-').slice(1).join('/') }}</div>
                  <div class="forecast-icon">
                    <el-icon v-if="item.dayweather.includes('晴')" size="24" color="#fbc531">
                      <Sunny />
                    </el-icon>
                    <el-icon v-else-if="item.dayweather.includes('云') || item.dayweather.includes('阴')" size="24" color="#fff">
                      <MostlyCloudy />
                    </el-icon>
                    <el-icon v-else-if="item.dayweather.includes('雨')" size="24" color="#0984e3">
                      <Pouring />
                    </el-icon>
                    <el-icon v-else-if="item.dayweather.includes('雪')" size="24" color="#74b9ff">
                      <Cloudy />
                    </el-icon>
                    <el-icon v-else size="24" color="#fbc531">
                      <Sunny />
                    </el-icon>
                    <span>{{ item.dayweather }}</span>
                  </div>
                  <div class="forecast-temp">{{item.nighttemp}}-{{item.daytemp}}°C</div>
                  <div class="forecast-aqi">{{ item.daywind }}风 {{ item.daypower }}级</div>
                </div>
              </div>
            </div>
          </div>

          <div class="weather-footer" v-if="citysList[0]?.casts?.length">
            <div class="footer-section">
              <h3 class="footer-title">空气湿度指数</h3>
              <div class="aqi-container">
                <div v-for="(item,index) in citysList[0].casts" :key="item.date" class="aqi-item" :class="getHumidityClass(item.daytemp_float)">
                  <div class="humidity-bar" :style="{ height: `${Math.min(100, item.daytemp_float || 0)}%` }"></div>
                  <span class="humidity-value">{{ item.daytemp_float }}%</span>
                  <div class="humidity-day">{{ getDayLabel(item, index) }}</div>
                </div>
              </div>
            </div>

            <div class="footer-section">
              <h3 class="footer-title">风向风速</h3>
              <div class="wind-container">
                <div v-for="(item,index) in citysList[0].casts" :key="item.date" class="wind-item">
                  <div class="wind-icon">
                    <div class="wind-direction-arrow" :style="{ transform: `rotate(${getWindRotation(item.daywind)}deg)` }">
                      ↑
                    </div>
                  </div>
                  <div class="wind-info">
                    <div class="wind-direction">{{ item.daywind }}风</div>
                    <div class="wind-speed">{{ item.daypower }}级</div>
                  </div>
                  <div class="wind-day">{{ getDayLabel(item, index) }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 城市搜索对话框 -->
    <el-dialog
      v-model="searchDialogVisible"
      title="搜索城市"
      width="500px"
      :before-close="handleClose"
      class="city-search-dialog"
    >
      <div class="search-container">
        <el-input
          v-model="searchCity"
          placeholder="请输入城市名称"
          size="large"
          @input="handleSearch"
          @keyup.enter="confirmSearch"
          class="city-input"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>

        <div v-if="searchResults.length > 0" class="search-results">
          <div class="results-title">搜索结果</div>
          <div
            v-for="city in searchResults"
            :key="city.id"
            class="result-item"
            @click="selectCity(city)"
          >
            {{ city.name }}
          </div>
        </div>

        <div v-if="historyCities.length > 0" class="history-section">
          <div class="history-title">历史搜索</div>
          <div class="history-cities">
            <el-text
              v-for="city in historyCities"
              :key="city"
              class="history-tag"
              @click="selectHistoryCity(city)"
            >
              {{ city }}
            </el-text >
          </div>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="searchDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmSearch" :disabled="!searchCity" :loading="searchLoading">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import AMapLoader from '@amap/amap-jsapi-loader'
import { ref, onMounted, onBeforeUnmount, getCurrentInstance, computed } from 'vue'
import useWeatherStore from '@/store/weather'
import {
  Sunny,
  MostlyCloudy,
  Pouring,
  Cloudy,
  Search,
  WindPower,
  Watermelon
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const { proxy } = getCurrentInstance()
const weatherStore = useWeatherStore()

const citys = ref({})
const citysList = ref([{ casts: [] }])
const currentTime = ref(new Date())
const loading = ref(true)
const error = ref('')
const lastSearchedCity = ref('') // 记录上次搜索的城市

// 搜索相关状态
const searchDialogVisible = ref(false)
const searchCity = ref('')
const searchResults = ref([])
const searchLoading = ref(false)

// 缓存天气数据
const weatherCache = ref(new Map())

// 获取历史搜索城市
const historyCities = computed(() => weatherStore.historyCities)

// 计算属性
const formattedDate = computed(() => {
  return currentTime.value.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
})

const formattedTime = computed(() => {
  return currentTime.value.toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit'
  })
})

const weatherBgClass = computed(() => {
  const weather = citys.value?.weather || ''
  if (weather.includes('晴')) return 'weather-sunny'
  if (weather.includes('云') || weather.includes('阴')) return 'weather-cloudy'
  if (weather.includes('雨')) return 'weather-rainy'
  if (weather.includes('雪')) return 'weather-snowy'
  return 'weather-default'
})

const handleKeyDown = (e) => {
  if (e.ctrlKey && e.key === 'j') {
    e.preventDefault()
    showSearchDialog()
  }
}

const showSearchDialog = () => {
  searchDialogVisible.value = true
  searchCity.value = ''
  searchResults.value = []
}

// 搜索防抖计时器
const searchDebounceTimer = ref(null)

// 处理搜索
const handleSearch = () => {
  if (searchCity.value.trim() === '') {
    searchResults.value = []
    return
  }

  // 使用防抖优化搜索
  clearTimeout(searchDebounceTimer.value)
  searchDebounceTimer.value = setTimeout(() => {
    searchResults.value = [
      { id: 1, name: `${searchCity.value}` }
    ]
  }, 300)
}

// 确认搜索
const confirmSearch = async () => {
  if (searchCity.value.trim()) {
    searchLoading.value = true
    try {
      await getWeather(searchCity.value.trim())
      weatherStore.addCity(searchCity.value.trim())
      searchDialogVisible.value = false
      ElMessage.success(`成功获取${searchCity.value}的天气信息`)
    } catch (err) {
      ElMessage.error(`获取${searchCity.value}天气信息失败: ${err.message}`)
    } finally {
      searchLoading.value = false
    }
  }
}

// 重试上次搜索的城市
const retryLastCity = async () => {
  if (lastSearchedCity.value) {
    loading.value = true
    error.value = ''
    try {
      await getWeather(lastSearchedCity.value, true) // 强制刷新
    } catch (err) {
      error.value = err.message
    } finally {
      loading.value = false
    }
  }
}

// 选择搜索结果中的城市
const selectCity = (city) => {
  searchCity.value = city.name
  confirmSearch()
}

// 选择历史城市
const selectHistoryCity = (city) => {
  searchCity.value = city
  confirmSearch()
}

// 根据湿度值获取样式类
const getHumidityClass = (humidity) => {
  if (humidity < 30) return 'humidity-low'
  if (humidity < 60) return 'humidity-normal'
  return 'humidity-high'
}

// 获取风向旋转角度
const getWindRotation = (direction) => {
  const directions = {
    '北': 0,
    '东北': 45,
    '东': 90,
    '东南': 135,
    '南': 180,
    '西南': 225,
    '西': 270,
    '西北': 315
  }
  return directions[direction] || 0
}

const fors = computed(() => {
  return (item, index) => {
    const days = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'];
    if (proxy.dateFormatYmd(new Date(), "YYYY-MM-DD") == item.date) {
      return '今天'
    }
    return days[Number(item.week)]
  }
})

const getDayLabel = (item, index) => {
  const days = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  if (isToday(item.date)) return '今天'
  return days[Number(item.week)]
}

const isToday = (dateStr) => {
  const today = new Date().toISOString().split('T')[0]
  return dateStr === today
}

const weekday = computed(() => {
  const days = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'];
  return days[currentTime.value.getDay()];
});

const initMap = () => {
  // 检查是否已经加载
  if (window.AMap) {
    getLocationWeather()
    return
  }

  window._AMapSecurityConfig = {
    securityJsCode: "8c98a1bf504de76d1eca7b307644475b",
  };
  AMapLoader.load({
    key: "59f71871b189d5550449da680b1c9400",
    version: "2.0",
    plugins: ["AMap.CitySearch"],
  })
    .then((AMap) => {
      getLocationWeather(AMap)
    })
    .catch((e) => {
      console.log(e);
      error.value = '地图服务初始化失败'
      loading.value = false
    });
}

const getLocationWeather = (AMap) => {
  AMap.plugin('AMap.CitySearch', function () {
    var citySearch = new AMap.CitySearch()
    citySearch.getLocalCity(function (status, result) {
      if (status === 'complete' && result.info === 'OK') {
        console.log("定位的城市", result);
        getWeather(result.city)
        weatherStore.addCity(result.city)
      } else {
        error.value = '自动定位失败，请手动搜索城市'
        loading.value = false
      }
    })
  })
}

// 获取天气数据（带缓存）
const getWeather = (city, forceRefresh = false) => {
  // 检查缓存
  const cacheKey = city
  const cached = weatherCache.value.get(cacheKey)
  const now = Date.now()

  if (!forceRefresh && cached && (now - cached.timestamp < 10 * 60 * 1000)) { // 10分钟缓存
    citys.value = cached.data.current
    citysList.value = cached.data.forecast
    error.value = ''
    loading.value = false
    return Promise.resolve()
  }

  return new Promise((resolve, reject) => {
    lastSearchedCity.value = city
    loading.value = true

    Promise.all([
      fetch(`https://restapi.amap.com/v3/weather/weatherInfo?city=${encodeURIComponent(city)}&extensions=base&output=JSON&key=b499afc61bd3e5c2f1c406dd734bbca3`),
      fetch(`https://restapi.amap.com/v3/weather/weatherInfo?city=${encodeURIComponent(city)}&extensions=all&output=JSON&key=b499afc61bd3e5c2f1c406dd734bbca3`)
    ])
    .then(async ([res1, res2]) => {
      const data1 = await res1.json()
      const data2 = await res2.json()

      console.log("今日天气", data1)
      console.log("未来", data2)

      // 检查API返回状态
      if (data1.status === '1' && data1.lives && data1.lives.length > 0) {
        citys.value = data1.lives[0]
      } else {
        throw new Error(data1.info || '获取当前天气信息失败')
      }

      if (data2.status === '1' && data2.forecasts && data2.forecasts.length > 0) {
        citysList.value = data2.forecasts
      } else {
        throw new Error(data2.info || '获取天气预报信息失败')
      }

      // 更新缓存
      weatherCache.value.set(cacheKey, {
        data: {
          current: citys.value,
          forecast: citysList.value
        },
        timestamp: now
      })

      error.value = ''
      loading.value = false
      resolve()
    })
    .catch(err => {
      console.error("获取天气信息失败:", err)
      error.value = err.message || '获取天气信息失败，请检查城市名称是否正确'
      loading.value = false
      reject(err)
    })
  })
}

initMap()
let timer = null
onMounted(() => {
  timer = setInterval(() => {
    currentTime.value = new Date()
  }, 1000)

  // 添加键盘事件监听
  document.addEventListener('keydown', handleKeyDown)
})

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
  // 移除键盘事件监听
  document.removeEventListener('keydown', handleKeyDown)
  // 清除搜索防抖计时器
  if (searchDebounceTimer.value) {
    clearTimeout(searchDebounceTimer.value)
  }
})
</script>

<style lang="scss" scoped>
.loading {
  width: 100%;
  height: 100vh;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.weather-loader {
  position: relative;
  width: 80px;
  height: 80px;
  margin-bottom: 20px;

  .sun {
    width: 60px;
    height: 60px;
    background: #FFD700;
    border-radius: 50%;
    position: absolute;
    top: 10px;
    left: 10px;
    animation: pulse 2s infinite;
  }

  .cloud {
    width: 70px;
    height: 30px;
    background: white;
    border-radius: 15px;
    position: absolute;
    bottom: 0;
    left: 5px;
    animation: float 3s infinite ease-in-out;

    &::before, &::after {
      content: '';
      position: absolute;
      background: white;
      border-radius: 50%;
    }

    &::before {
      width: 25px;
      height: 25px;
      top: -12px;
      left: 10px;
    }

    &::after {
      width: 35px;
      height: 35px;
      top: -18px;
      right: 10px;
    }
  }
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.error-container {
  width: 100%;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #ff9a9e 0%, #fad0c4 100%);
}

.weather {
  width: 100%;
  height: 100vh;
  overflow: hidden;
  position: relative;
}

.weather2 {
  width: 100%;
  height: 100vh;
  position: relative;
}

/* 动态背景 */
.weather-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  transition: all 1s ease;
  z-index: 1;

  &.weather-sunny {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);

    &::after {
      content: '';
      position: absolute;
      top: 10%;
      right: 10%;
      width: 150px;
      height: 150px;
      background: radial-gradient(circle, rgba(255,215,0,0.8) 0%, rgba(255,215,0,0) 70%);
      border-radius: 50%;
    }
  }

  &.weather-cloudy {
    background: linear-gradient(135deg, #bdc3c7 0%, #2c3e50 100%);

    &::before, &::after {
      content: '';
      position: absolute;
      background: rgba(255, 255, 255, 0.7);
      border-radius: 50%;
    }

    &::before {
      width: 120px;
      height: 120px;
      top: 15%;
      right: 15%;
    }

    &::after {
      width: 80px;
      height: 80px;
      top: 10%;
      right: 25%;
    }
  }

  &.weather-rainy {
    background: linear-gradient(135deg, #4ca1af 0%, #2c3e50 100%);

    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Cpath fill='none' stroke='%23ffffff' stroke-width='0.5' stroke-dasharray='2,4' d='M0,20 L100,20 M0,40 L100,40 M0,60 L100,60 M0,80 L100,80'/%3E%3C/svg%3E");
      opacity: 0.3;
      animation: rain 1s linear infinite;
    }
  }

  &.weather-snowy {
    background: linear-gradient(135deg, #89f7fe 0%, #66a6ff 100%);

    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Ccircle fill='white' cx='20' cy='10' r='1'/%3E%3Ccircle fill='white' cx='50' cy='20' r='1.5'/%3E%3Ccircle fill='white' cx='80' cy='15' r='1'/%3E%3Ccircle fill='white' cx='40' cy='40' r='1'/%3E%3Ccircle fill='white' cx='70' cy='35' r='1.5'/%3E%3Ccircle fill='white' cx='10' cy='50' r='1'/%3E%3Ccircle fill='white' cx='60' cy='60' r='1'/%3E%3Ccircle fill='white' cx='90' cy='55' r='1.5'/%3E%3C/svg%3E");
      opacity: 0.6;
      animation: snow 10s linear infinite;
    }
  }

  &.weather-default {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }
}

@keyframes rain {
  to {
    transform: translateY(100px);
  }
}

@keyframes snow {
  to {
    transform: translateY(100px);
  }
}

.weather-card {
  position: fixed;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
  width: 90%;
  height: 90%;
  overflow-y: auto !important;
  overflow-x: hidden;
  background-color: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  z-index: 2;
}

.weather-app {
  flex: 1;
  min-height: 100%;
  height: auto;
  display: flex;
  flex-direction: column;
}

.weather-header {
  padding: 15px 25px;
  background: linear-gradient(to right, #0984e3, #74b9ff);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-shrink: 0;
}

.location {
  display: flex;
  align-items: center;
  gap: 10px;
}

.location h1 {
  font-size: 24px;
  font-weight: 600;
  margin: 0;
}

.search-btn {
  background-color: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
}

.date-info {
  text-align: right;
}

.date-info .date {
  font-size: 16px;
  margin-bottom: 3px;
}

.date-info .time {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 3px;
}

.date-info .day {
  font-size: 14px;
  opacity: 0.9;
}

.weather-main {
  display: flex;
  flex-wrap: wrap;
  flex: 1;
  padding: 10px 0;
}

.current-weather {
  flex: 1;
  min-width: 280px;
  padding: 20px;
  background-color: white;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.weather-icon {
  margin-bottom: 10px;
  text-align: center;
}

.temperature {
  font-size: 42px;
  font-weight: 700;
  margin-bottom: 5px;
  text-align: center;
}

.weather-description {
  font-size: 18px;
  color: #636e72;
  margin-bottom: 15px;
  text-align: center;
}

.weather-details {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 15px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.detail-item .el-icon {
  font-size: 18px;
  color: #0984e3;
  width: 20px;
}

.forecast {
  flex: 2;
  min-width: 300px;
  padding: 20px;
  background-color: #f8f9fa;
  overflow: auto;
}

.forecast-title {
  font-size: 20px;
  margin-bottom: 15px;
  color: #2d3436;
}

.forecast-container {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.forecast-item {
  flex: 1;
  min-width: 130px;
  background-color: white;
  border-radius: 12px;
  padding: 12px;
  text-align: center;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  display: flex;
  flex-direction: column;
  justify-content: space-between;

  &.today {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;

    .forecast-day,
    .forecast-date,
    .forecast-temp,
    .forecast-aqi {
      color: white;
    }
  }
}

.forecast-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.forecast-day {
  font-weight: 600;
  margin-bottom: 5px;
  font-size: 14px;
}

.forecast-date {
  font-size: 12px;
  color: #636e72;
  margin-bottom: 8px;
}

.forecast-icon {
  margin-bottom: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
}

.forecast-temp {
  font-weight: 600;
  font-size: 16px;
  margin-bottom: 5px;
}

.forecast-aqi {
  font-size: 12px;
  color: #636e72;
}

.weather-footer {
  padding: 15px 25px;
  background-color: #2d3436;
  color: white;
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 15px;
  flex-shrink: 0;
}

.footer-section {
  flex: 1;
  min-width: 200px;
}

.footer-title {
  font-size: 16px;
  margin-bottom: 8px;
  color: #74b9ff;
}

.aqi-container {
  display: flex;
  gap: 8px;
  margin-top: 8px;
  height: 120px;
  align-items: flex-end;
}

.aqi-item {
  flex: 1;
  text-align: center;
  padding: 10px;
  border-radius: 8px;
  background-color: #00b894;
  font-weight: 600;
  font-size: 14px;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  height: 100%;
  position: relative;
  overflow: hidden;
}

.aqi-item.humidity-low {
  background-color: rgba(225, 112, 85, 0.3);
}

.aqi-item.humidity-normal {
  background-color: rgba(0, 184, 148, 0.3);
}

.aqi-item.humidity-high {
  background-color: rgba(108, 92, 231, 0.3);
}

.humidity-bar {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  border-radius: 0 0 8px 8px;
  transition: height 0.5s ease;
}

.aqi-item.humidity-low .humidity-bar {
  background: linear-gradient(to top, #ff9a9e 0%, #fecfef 100%);
}

.aqi-item.humidity-normal .humidity-bar {
  background: linear-gradient(to top, #4facfe 0%, #00f2fe 100%);
}

.aqi-item.humidity-high .humidity-bar {
  background: linear-gradient(to top, #43e97b 0%, #38f9d7 100%);
}

.humidity-value {
  z-index: 1;
  font-weight: bold;
}

.humidity-day {
  font-size: 12px;
  margin-top: 5px;
  z-index: 1;
}

.wind-container {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.wind-item {
  flex: 1;
  min-width: 90px;
  text-align: center;
  padding: 8px;
  background-color: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
}

.wind-icon {
  margin-bottom: 5px;
}

.wind-direction-arrow {
  font-size: 18px;
  transition: transform 0.3s ease;
}

.wind-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.wind-direction {
  font-size: 12px;
}

.wind-speed {
  font-weight: 600;
  font-size: 14px;
}

.wind-day {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.8);
}

/* 搜索对话框样式 */
.city-search-dialog {
  .el-dialog {
    border-radius: 16px;
    overflow: hidden;
  }
}

.search-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.city-input {
  .el-input__inner {
    border-radius: 10px;
  }
}

.search-results, .history-section {
  margin-top: 10px;
}

.results-title, .history-title {
  font-weight: 600;
  margin-bottom: 10px;
  color: #409eff;
}

.result-item {
  padding: 10px;
  border-radius: 8px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.result-item:hover {
  background-color: #f5f7fa;
}

.history-cities {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.history-tag {
  cursor: pointer;
  transition: all 0.3s;
}

.history-tag:hover {
  background-color: #409eff;
  color: white;
}

@media (max-width: 768px) {
  .weather-header {
    flex-direction: column;
    text-align: center;
    gap: 8px;
    padding: 12px 20px;
  }

  .location {
    flex-direction: column;
    gap: 5px;
  }

  .date-info {
    text-align: center;
  }

  .weather-main {
    flex-direction: column;
  }

  .forecast-item {
    min-width: calc(50% - 12px);
  }

  .weather-footer {
    flex-direction: column;
    padding: 12px 20px;
  }

  .footer-section {
    min-width: 100%;
  }
}

@media (max-width: 480px) {
  .weather-card {
    width: 95%;
    height: 95%;
  }

  .forecast-item {
    min-width: 100%;
  }

  .current-weather, .forecast {
    padding: 15px;
  }

  .temperature {
    font-size: 36px;
  }

  .weather-icon {
    font-size: 60px;
  }
}
</style>