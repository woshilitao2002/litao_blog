<template>
  <div class="music">
    <div class="music-ra" @click.stop="showMusic"
      :style="musicStore.currentSong.cover ? { backgroundImage: `url(${musicStore.currentSong.cover})` } : {}">
    </div>
    <div class="music-info">
      <div class="music-title">{{ musicStore.currentSong.name || '未播放' }} <i  class="iconfont icon-bofang"></i></div>
      <div class="music-artist" v-if="musicStore.currentSong.artist">{{ musicStore.currentSong.artist }}</div>
    </div>
  </div>

  <!-- 音频元素（放在根层级，关闭弹窗时不会销毁） -->
  <audio ref="audioRef" :src="musicStore.currentPlayUrl" @timeupdate="onTimeUpdate"
    @loadedmetadata="onLoadedMetadata" @ended="onEnded"></audio>

  <!-- 遮罩层 -->
  <transition name="fade">
    <div v-if="showMusicPlayer" class="music-overlay" @click="closeMusic"></div>
  </transition>

  <!-- 音乐播放器弹窗 -->
  <transition name="slide-up">
    <div v-if="showMusicPlayer" class="music-modal">
      <div class="music-header">
        <div class="music-header-left">
          <p class="toplist-title">分类歌单</p>
          <div class="toplist">
            <div v-bg-lazy="value.coverImgUrl" v-for="value in toplist" :key="value.id"
              @click="switchToplist(value)" :class="{ 'active': param.id === value.id }"
              :title="value.name">
            </div>
          </div>
        </div>
        <div class="music-header-right">
          <div class="header-bar">
            <p class="songsList-title">{{ currentToplistName || '热歌榜' }}</p>
            <div class="header-actions">
              <i class="iconfont icon-sousuo1" title="搜索歌曲" @click="openSearchPopup"></i>
              <i class="iconfont icon-guanbi" title="关闭弹窗" @click="closeMusic"></i>
            </div>
          </div>
          <div class="songsList" ref="songsListRef" @scroll="handleScroll">
            <div v-for="(song, index) in songsList" :key="song.id" class="song-item">
              <div class="song-index">{{ index + 1 }}</div>
              <div class="song-main">
                <div class="song-name">{{ song.name }}</div>
                <div class="song-artist">{{song.ar?.map(a => a.name).join('/') || '未知'}}</div>
                <div class="song-time">{{ formatTime(song.dt / 1000) }}</div>
              </div>
              <div class="song-actions">
                <button class="action-btn play-btn-small" @click.stop="showSongPopup(song)" title="播放">
                  <i class="iconfont icon-bofang"></i>
                </button>
         
              </div>
            </div>
            <!-- 加载状态 / 底部提示 -->
            <div class="load-more-tip">
              <div v-if="loading" class="loading-state">
                <el-icon class="is-loading"><Loading /></el-icon>
                <span>正在加载...</span>
              </div>
              <div v-else-if="noMoreData && songsList.length > 0" class="no-more">
                <span>—— 已经到底了 ——</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="music-bottom">
        <!-- 第一部分：顶部进度条 -->
        <div class="progress-section">
          <span class="current-time">{{ formatTime(musicStore.currentTime) }}</span>
          <div class="progress-bar" @click="seekProgress" ref="progressBarRef">
            <div class="progress-bg"></div>
            <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
          </div>
          <span class="total-time">{{ formatTime(musicStore.duration || currentSongDuration) }}</span>
        </div>

        <!-- 第二到第四部分：主控制区 -->
        <div class="controls-main">
          <!-- 左侧：旋转封面 + 歌曲信息 -->
          <div class="song-info-section">
            <div class="song-cover-circle" :class="{ 'is-playing': musicStore.isPlaying }"
              :style="musicStore.currentSong.cover ? { backgroundImage: `url(${musicStore.currentSong.cover})` } : {}"
              @click="openLyricPopup">
              <i v-if="!musicStore.currentSong.cover" class="iconfont icon-yinle"></i>
            </div>
            <div class="now-playing-info">
              <p class="now-song-name">{{ musicStore.currentSong.name }}</p>
              <p class="now-artist">{{ musicStore.currentSong.artist }}</p>
            </div>
          </div>

          <!-- 中间：上一曲/播放暂停/下一曲 -->
          <div class="playback-controls">
            <button class="ctrl-btn" @click="musicStore.prevSong()" title="上一曲"><i
                class="iconfont icon-shangyishou"></i></button>
            <button class="ctrl-btn play-main" @click="togglePlay" :title="musicStore.isPlaying ? '暂停' : '播放'">
              <i :class="musicStore.isPlaying ? 'iconfont icon-zanting' : 'iconfont icon-bofang'"></i>
            </button>
            <button class="ctrl-btn" @click="musicStore.nextSong()" title="下一曲"><i
                class="iconfont icon-xiayishou"></i></button>
          </div>

          <!-- 右侧：循环模式 + 时间 + 音量 + 播放列表 -->
          <div class="extra-controls">
            <button class="ctrl-btn mode-btn" @click="switchPlayMode" :title="playModeText">
              <i :class="modeIconClass"></i>
            </button>
            <span class="time-display">{{ formatTime(musicStore.currentTime) }}/{{ formatTime(musicStore.duration ||
              currentSongDuration) }}</span>
            <div class="volume-wrap">
              <i class="iconfont volume-icon" :class="volumeIconClass" @click="toggleMute"></i>
              <input type="range" class="volume-slider" min="0" max="100" v-model.number="localVolume"
                @input="changeVolume">
            </div>
            <button class="ctrl-btn playlist-btn" @click="showPlaylist = !showPlaylist" title="播放列表"><i
                class="iconfont icon-liebiao"></i></button>
          </div>
        </div>

        <!-- 播放列表面板 -->
        <transition name="playlist-fade">
          <!-- 遮罩层 -->
          <div v-if="showPlaylist" class="playlist-overlay" @click="showPlaylist = false"></div>
        </transition>
        <transition name="playlist-slide">
          <!-- 播放列表弹窗 -->
          <div v-if="showPlaylist" class="playlist-popup">
            <div class="popup-head">
              <div class="head-left">
                <i class="iconfont icon-liebiao"></i>
                <span>播放列表</span>
                <em>({{ musicStore.playlist.length }})</em>
              </div>
              <button class="clear-btn" @click="musicStore.clearPlaylist(); showPlaylist = false">
                <i class="iconfont icon-shanchu"></i> 清空
              </button>
            </div>

            <div class="popup-body">
              <template v-if="musicStore.playlist.length > 0">
                <div v-for="(item, idx) in musicStore.playlist" :key="item.id" class="song-row"
                  :class="{ 'is-active': idx === musicStore.currentIndex, 'is-playing': idx === musicStore.currentIndex && musicStore.isPlaying }"
                  @click="playFromList(idx)">
                  <!-- 序号/播放状态 -->
                  <div class="row-index">
                    <i v-if="idx === musicStore.currentIndex && musicStore.isPlaying"
                      class="iconfont icon-yinle playing-anim"></i>
                    <span v-else>{{ String(idx + 1).padStart(2, '0') }}</span>
                  </div>
                  <!-- 歌曲信息 -->
                  <div class="row-info">
                    <p class="row-title">{{ item.name }}</p>
                    <p class="row-sub">{{ item.artist }} · {{ item.album || '未知' }}</p>
                  </div>
                  <!-- 时长 -->
                  <div class="row-duration">{{ formatTime((item.dt || 0) / 1000) }}</div>
                  <!-- 删除按钮 -->
                  <button class="row-del" @click.stop="removeFromList(idx, item.id)" title="移除">
                    <i class="iconfont icon-guanbi"></i>
                  </button>
                </div>
              </template>
              <div v-else class="empty-tip">
                <i class="iconfont icon-liebiao-empty"></i>
                <p>播放列表为空</p>
                <span>去热歌榜添加歌曲吧~</span>
              </div>
            </div>
          </div>
        </transition>
      </div>
    </div>
  </transition>

  <!-- 歌曲播放弹出框 -->
  <transition name="popup-fade">
    <div v-if="showSongDetail" class="song-popup-overlay" @click="closeSongPopup">
      <div class="song-popup" @click.stop>
        <button class="popup-close" @click="closeSongPopup">×</button>
        <div class="popup-cover" :style="{ backgroundImage: `url(${currentPopupSong?.al?.picUrl || ''})` }">
          <i v-if="!currentPopupSong?.al?.picUrl" class="iconfont icon-yinle"></i>
        </div>
        <h3 class="popup-song-name">{{ currentPopupSong?.name }}</h3>
        <p class="popup-artist">{{currentPopupSong?.ar?.map(a => a.name).join('/') || '未知'}}</p>
        <p class="popup-album">专辑: {{ currentPopupSong?.al?.name || '未知' }}</p>
        <div class="popup-actions">
          <button class="popup-btn primary" @click="playCurrentSong">
            <i class="iconfont icon-bofang"></i> 立即播放
          </button>
          <button class="popup-btn secondary" @click="addAndPlay">
            <i class="iconfont icon-tianjia"></i> 加入列表并播放
          </button>
        </div>
      </div>
    </div>
  </transition>

  <!-- 搜索弹出框 -->
  <transition name="search-fade">
    <div v-if="showSearchPopup" class="search-popup-overlay" @click.self="closeSearchPopup">
      <div class="search-popup">
        <!-- 搜索头部 -->
        <div class="search-header">
          <el-input
            ref="searchInputRef"
            v-model="searchKeyword"
            placeholder="搜索歌曲、歌手、专辑"
            clearable
            size="large"
            @keyup.enter="handleSearch"
            @clear="handleSearchClear">
            <template #prefix><i class="iconfont icon-sousuo1"></i></template>
          </el-input>
          <button class="search-close-btn" @click="closeSearchPopup"><i class="iconfont icon-guanbi"></i></button>
        </div>

        <!-- 历史搜索 -->
        <div v-if="!hasSearched && searchHistory.length > 0" class="search-history">
          <div class="history-head">
            <span>历史搜索</span>
            <i class="iconfont icon-shanchu" title="清空历史" @click="clearSearchHistory"></i>
          </div>
          <div class="history-tags">
            <span v-for="(item, idx) in searchHistory" :key="idx" class="history-tag"
              @click="searchByHistory(item)">{{ item }}</span>
          </div>
        </div>

        <!-- 搜索结果 -->
        <div v-if="hasSearched" class="search-result-list" @scroll="handleSearchScroll">
          <template v-if="searchResultList.length > 0">
            <div v-for="(song, index) in searchResultList" :key="song.id" class="search-song-item"
              @click="playSearchSong(song)">
              <div class="song-index">{{ index + 1 }}</div>
              <div class="song-main">
                <div class="song-name">{{ song.name }}</div>
                <div class="song-artist">{{ song.artists?.map(a => a.name).join('/') || '未知' }} - {{ song.album?.name || '' }}</div>
                <div class="song-time">{{ formatTime(song.duration / 1000) }}</div>
              </div>
              <div class="song-actions">
                <button class="action-btn add-btn-small" @click.stop="addSearchToPlaylist(song)" title="加入播放列表">
                  <i class="iconfont icon-tianjia"></i>
                </button>
              </div>
            </div>
            <!-- 加载状态 -->
            <div class="load-more-tip" v-if="searchLoading">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>正在加载...</span>
            </div>
            <div class="load-more-tip no-more" v-else-if="searchNoMore">
              <span>—— 已经到底了 ——</span>
            </div>
          </template>
          <!-- 无结果 -->
          <div v-else-if="!searchLoading" class="empty-search">
            <i class="iconfont icon-sousuo1"></i>
            <p>没有找到相关歌曲</p>
          </div>
        </div>

        <!-- 默认提示（未搜索且无历史） -->
        <div v-if="!hasSearched && searchHistory.length === 0" class="search-placeholder">
          <i class="iconfont icon-sousuo1"></i>
          <p>输入关键词开始搜索</p>
        </div>
      </div>
    </div>
  </transition>

  <!-- 歌词弹窗 -->
  <transition name="lyric-fade">
    <div v-if="showLyricPopup" class="lyric-popup-overlay" @click="closeLyricPopup">
      <div class="lyric-popup" @click.stop>
        <!-- 上半部分：封面 + 歌词 -->
        <div class="lyric-content">
          <!-- 左侧：海报 + 歌名 -->
          <div v-if="!hideLyric"  class="lyric-left">
            <div class="lyric-cover" :class="{ 'is-playing': musicStore.isPlaying }"
              :style="musicStore.currentSong.cover ? { backgroundImage: `url(${musicStore.currentSong.cover})` } : {}"
              @click="toggleLyricView">
              <i v-if="!musicStore.currentSong.cover" class="iconfont icon-yinle"></i>
            </div>
            <h3 class="lyric-song-name">{{ musicStore.currentSong.name || '未播放' }}</h3>
            <p class="lyric-artist">{{ musicStore.currentSong.artist }}</p>
          </div>
          <!-- 右侧：滚动歌词 -->
          <transition name="lyric-slide">
            <div v-if="!hideLyric" key="lyric" class="lyric-right">
              <div class="lyric-scroll" ref="lyricScrollRef">
                <template v-if="lyrics.length > 0">
                  <p v-for="(line, index) in lyrics" :key="index"
                    class="lyric-line" :class="{ 'active': currentLyricIndex === index }">
                    {{ line.text }}
                  </p>
                </template>
                <div v-else class="lyric-empty">
                  <i class="iconfont icon-yinle"></i>
                  <p>暂无歌词</p>
                </div>
              </div>
            </div>
            <!-- 隐藏歌词时：大封面展示模式 -->
            <div v-else key="cover" class="lyric-right cover-full-mode">
              <div class="cover-full-display" :class="{ 'is-playing': musicStore.isPlaying }"
                :style="musicStore.currentSong.cover ? { backgroundImage: `url(${musicStore.currentSong.cover})` } : {}">
                <i v-if="!musicStore.currentSong.cover" class="iconfont icon-yinle"></i>
                <h3 class="cover-full-name">{{ musicStore.currentSong.name || '未播放' }}</h3>

                <p class="cover-full-artist">{{ musicStore.currentSong.artist }}</p>

              </div>
            </div>
          </transition>
        </div>
        <!-- 下半部分：控制栏 -->
        <div class="lyric-bottom">
          <button class="lyric-btn back-btn" title="返回播放器" @click="closeLyricPopup">
            <i class="iconfont icon-xiajiantou"></i>
          </button>
          <div class="lyric-playback">
            <button class="lyric-btn" title="上一曲" @click="musicStore.prevSong()">
              <i class="iconfont icon-shangyishou"></i>
            </button>
            <button class="lyric-btn play-main-btn" :title="musicStore.isPlaying ? '暂停' : '播放'" @click="togglePlay">
              <i :class="musicStore.isPlaying ? 'iconfont icon-zanting' : 'iconfont icon-bofang'"></i>
            </button>
            <button class="lyric-btn" title="下一曲" @click="musicStore.nextSong()">
              <i class="iconfont icon-xiayishou"></i>
            </button>
          </div>
          <div class="lyric-extra">
            <button class="lyric-btn" :title="hideLyric ? '显示歌词' : '隐藏歌词'" @click="toggleLyricView">
              <i class="iconfont" :class="hideLyric ? 'icon-yincang' : 'icon-xiaoyanjing'"></i>
            </button>
            <button class="lyric-btn close-btn" title="关闭" @click="closeLyricPopupAndMusic">
              <i class="iconfont icon-guanbi"></i>
            </button>
          </div>
        </div>
      </div>
    </div>
  </transition>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick } from 'vue';
import { toplistDetail, PlaylistTrack, searchSongs, getLyric } from '@/api/music'
import { useMusicStore } from '@/stores/music'
import { storeToRefs } from 'pinia'
import { Loading } from '@element-plus/icons-vue'

const musicStore = useMusicStore()

// 使用 stores 持久化变量
const { playlist, currentIndex, isPlaying, currentPlayUrl, currentTime,
  duration, volume, isMuted: mutedFromStore, currentSong } = storeToRefs(musicStore)

const showMusicPlayer = ref(false);
// 歌单
const toplist = ref([])
// 热歌榜
const songsList = ref([])

// 搜索弹出框相关
const showSearchPopup = ref(false)
const searchKeyword = ref('')
const searchInputRef = ref(null)
const searchResultList = ref([])
const searchLoading = ref(false)
const searchNoMore = ref(false)
const hasSearched = ref(false) // 是否已执行过搜索
const searchParam = ref({
  keywords: '',
  offset: 0,
  limit: 30
})
const searchHistory = ref([])

// 历史搜索存储key
const HISTORY_KEY = 'music-search-history'
const MAX_HISTORY = 10

// 加载历史搜索
const loadSearchHistory = () => {
  try {
    const history = localStorage.getItem(HISTORY_KEY)
    searchHistory.value = history ? JSON.parse(history) : []
  } catch { searchHistory.value = [] }
}

// 保存历史搜索
const saveSearchHistory = (keyword) => {
  const list = searchHistory.value.filter(item => item !== keyword)
  list.unshift(keyword)
  if (list.length > MAX_HISTORY) list.length = MAX_HISTORY
  searchHistory.value = list
  try { localStorage.setItem(HISTORY_KEY, JSON.stringify(list)) } catch {}
}

// 清空历史搜索
const clearSearchHistory = () => {
  searchHistory.value = []
  try { localStorage.removeItem(HISTORY_KEY) } catch {}
}

// 打开搜索弹窗
const openSearchPopup = async () => {
  showSearchPopup.value = true
  loadSearchHistory()
  await nextTick()
  setTimeout(() => searchInputRef.value?.focus(), 100)
}

// 关闭搜索弹窗
const closeSearchPopup = () => {
  showSearchPopup.value = false
  searchKeyword.value = ''
  hasSearched.value = false
  searchResultList.value = []
  searchNoMore.value = false
}

// 执行搜索
const handleSearch = async () => {
  const keyword = searchKeyword.value.trim()
  if (!keyword) return

  hasSearched.value = true
  searchLoading.value = true
  searchNoMore.value = false
  searchParam.value.keywords = keyword
  searchParam.value.offset = 0

  // 保存历史
  saveSearchHistory(keyword)

  try {
    const res = await searchSongs(searchParam.value)
    const songs = res.result?.songs || []
    searchResultList.value = convertSearchSongs(songs)

    // 判断是否还有更多
    if (res.result && res.result.hasMore !== undefined) {
      searchNoMore.value = !res.result.hasMore
    } else if (songs.length < searchParam.value.limit) {
      searchNoMore.value = true
    }
  } catch (e) {
    console.error('搜索失败:', e)
  } finally {
    searchLoading.value = false
  }
}

// 清空搜索
const handleSearchClear = () => {
  searchKeyword.value = ''
  hasSearched.value = false
  searchResultList.value = []
}

// 点击历史记录搜索
const searchByHistory = (item) => {
  searchKeyword.value = item
  handleSearch()
}

// 转换搜索结果格式为统一格式（兼容歌单数据）
const convertSearchSongs = (songs) => {
  return songs.map(song => ({
    id: song.id,
    name: song.name,
    artist: song.artists?.map(a => a.name).join('/'),
    album: song.album?.name || '',
    duration: song.duration,
    dt: song.duration, // 兼容formatTime
    ar: song.artists,   // 兼容原格式
    al: song.album,     // 兼容原格式
    picUrl: song.album?.picId ? `https://music.163.com/api/song/cover/img?id=${song.album.picId}` : ''
  }))
}

// ========== 歌词弹窗相关 ==========
const showLyricPopup = ref(false)
const hideLyric = ref(false)
const lyrics = ref([]) // [{ time, text }]
const currentLyricIndex = ref(-1)
const lyricScrollRef = ref(null)
let lastLyricIndex = -1 // 用于检测变化，避免频繁操作DOM

// 解析歌词文本（支持 [00:00.00] 格式）
const parseLyricText = (text) => {
  if (!text) return []
  const lines = text.split('\n')
  const result = []
  const regex = /\[(\d{2}):(\d{2})\.(\d{2,3})\]/g

  for (const line of lines) {
    const matches = [...line.matchAll(regex)]
    if (matches.length === 0) continue

    // 获取歌词内容（去掉所有时间标签）
    let content = line.replace(/\[\d{2}:\d{2}\.\d{2,3}\]/g, '').trim()
    if (!content) continue

    for (const match of matches) {
      const minutes = parseInt(match[1])
      const seconds = parseInt(match[2])
      const ms = match[3].length === 3 ? parseInt(match[3]) : parseInt(match[3]) * 10
      const time = minutes * 60 + seconds + ms / 1000
      result.push({ time, text: content })
    }
  }

  // 按时间排序
  result.sort((a, b) => a.time - b.time)
  return result
}

// 加载歌词
const loadLyric = async () => {
  const songId = musicStore.currentSong.id
  if (!songId) {
    lyrics.value = []
    currentLyricIndex.value = -1
    return
  }

  try {
    const res = await getLyric(songId)
    // 网易云返回的歌词在 lrc.lyric 字段中
    const lrcText = res.lrc?.lyric || res.lyric || ''
    lyrics.value = parseLyricText(lrcText)
    currentLyricIndex.value = -1
    lastLyricIndex = -1
  } catch (e) {
    console.error('加载歌词失败:', e)
    lyrics.value = []
    currentLyricIndex.value = -1
  }
}

// 打开歌词弹窗
const openLyricPopup = async () => {
  showLyricPopup.value = true
  hideLyric.value = false
  currentLyricIndex.value = -1
  lastLyricIndex = -1
  await loadLyric()
}

// 关闭歌词弹窗
const closeLyricPopup = () => {
  showLyricPopup.value = false
  hideLyric.value = false
}

// 关闭歌词弹窗并关闭播放器
const closeLyricPopupAndMusic = () => {
  showLyricPopup.value = false
  hideLyric.value = false
  showMusicPlayer.value = false
}

// 切换歌词/封面视图
const toggleLyricView = () => {
  hideLyric.value = !hideLyric.value
}

// 歌词滚动跟随
const updateLyricScroll = () => {
  if (lyrics.value.length === 0) return

  const currentTimeVal = musicStore.currentTime
  let newIndex = -1

  for (let i = lyrics.value.length - 1; i >= 0; i--) {
    if (currentTimeVal >= lyrics.value[i].time) {
      newIndex = i
      break
    }
  }

  currentLyricIndex.value = newIndex

  // 只在有变化时才滚动，避免性能问题
  if (newIndex !== lastLyricIndex && newIndex >= 0 && lyricScrollRef.value) {
    lastLyricIndex = newIndex
    const activeEl = lyricScrollRef.value.querySelector('.lyric-line.active')
    if (activeEl) {
      const scrollEl = lyricScrollRef.value
      const elTop = activeEl.offsetTop
      const containerHeight = scrollEl.clientHeight
      const elHeight = activeEl.offsetHeight
      const scrollTo = elTop - containerHeight / 2 + elHeight / 2
      scrollEl.scrollTo({ top: scrollTo, behavior: 'smooth' })
    }
  }
}

// 监听当前播放时间更新歌词位置
watch(() => musicStore.currentTime, () => {
  if (showLyricPopup.value && !hideLyric.value) {
    updateLyricScroll()
  }
})

// 监听歌曲切换重新加载歌词
watch(() => musicStore.currentSong.id, async (newId) => {
  if (showLyricPopup.value && newId) {
    await loadLyric()
  }
})

// 播放搜索的歌曲
const playSearchSong = (song) => {
  musicStore.playSong(song)
}

// 将搜索歌曲加入播放列表
const addSearchToPlaylist = (song) => {
  musicStore.addToPlaylist(song)
}

// 搜索列表滚动加载
const handleSearchScroll = (e) => {
  const el = e.currentTarget
  if (!el || searchLoading.value || searchNoMore.value || searchResultList.value.length === 0) return

  const { scrollTop, scrollHeight, clientHeight } = el
  if (scrollTop + clientHeight >= scrollHeight - 50) {
    loadMoreSearchResults()
  }
}

// 加载更多搜索结果
const loadMoreSearchResults = async () => {
  searchLoading.value = true
  searchParam.value.offset += searchParam.value.limit

  try {
    const res = await searchSongs(searchParam.value)
    const newSongs = res.result?.songs || []

    if (newSongs.length > 0) {
      searchResultList.value = [...searchResultList.value, ...convertSearchSongs(newSongs)]
    }

    if (res.result && res.result.hasMore !== undefined) {
      searchNoMore.value = !res.result.hasMore
    } else if (newSongs.length < searchParam.value.limit) {
      searchNoMore.value = true
    }
  } catch (e) {
    console.error('加载更多搜索结果失败:', e)
  } finally {
    searchLoading.value = false
  }
}

// 音频相关
const audioRef = ref(null)
const progressBarRef = ref(null)
const showPlaylist = ref(false)
const currentSongDuration = ref(0)

// 本地音量（同步到store）
const localVolume = computed({
  get: () => musicStore.volume,
  set: (val) => musicStore.setVolume(val)
})

// 静音状态（同步到store）
const isMuted = computed({
  get: () => musicStore.isMuted,
  set: (val) => musicStore.setMuted(val)
})

// 播放模式（也存入localStorage）
const getStoredMode = () => {
  try { return parseInt(localStorage.getItem('music-play-mode') || '0') }
  catch { return 0 }
}
const playMode = ref(getStoredMode())
const savePlayMode = (mode) => {
  localStorage.setItem('music-play-mode', mode.toString())
}

// 监听播放URL变化自动播放
watch(currentPlayUrl, async (newUrl) => {
  if (!newUrl || !audioRef.value) return
  await nextTick()
  // 重置音频
  if (audioRef.value.src !== newUrl) {
    audioRef.value.load()
  }
  if (musicStore.isPlaying) {
    audioRef.value.play().catch(e => console.log('自动播放失败', e))
  }
})

// 监听歌曲切换
watch(currentIndex, async () => {
  await nextTick()
  // 自动加载并播放新歌曲
  if (audioRef.value && musicStore.currentSong.id && musicStore.playlist.length > 0) {
    const song = musicStore.playlist[musicStore.currentIndex]
    if (song) {
      await musicStore.loadAndPlay(song.id)
    }
  }
})

// 进度百分比
const progressPercent = computed(() => {
  if (!musicStore.duration) return 0
  return Math.min((musicStore.currentTime / musicStore.duration) * 100, 100)
})

// 播放模式文字
const playModeText = computed(() => {
  const texts = ['列表循环', '单曲循环', '随机播放']
  return texts[playMode.value]
})

// 模式图标类名
const modeIconClass = computed(() => {
  const icons = ['iconfont icon-liebiaoxunhuan', 'iconfont icon-danquxunhuan', 'iconfont icon-suijibofang']
  return icons[playMode.value]
})

// 音量图标
const volumeIconClass = computed(() => {
  if (isMuted.value || localVolume.value === 0) return 'iconfont icon-jingyin'
  if (localVolume.value > 50) return 'iconfont icon-yinliang'
  return 'iconfont icon-yinliang1'
})

// 格式化时间（秒 -> mm:ss）
const formatTime = (seconds) => {
  if (!seconds || isNaN(seconds)) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

// 播放歌曲
const playSong = (song) => {
  musicStore.playSong(song)
}

// 歌曲详情弹出框
const showSongDetail = ref(false)
const currentPopupSong = ref(null)

// 显示歌曲弹出框
const showSongPopup = (song) => {
  currentPopupSong.value = song
  showSongDetail.value = true
}

// 关闭歌曲弹出框
const closeSongPopup = () => {
  showSongDetail.value = false
  currentPopupSong.value = null
}

// 立即播放当前弹窗歌曲
const playCurrentSong = () => {
  if (currentPopupSong.value) {
    musicStore.playSong(currentPopupSong.value)
    closeSongPopup()
  }
}

// 加入列表并播放
const addAndPlay = () => {
  if (currentPopupSong.value) {
    musicStore.addToPlaylist(currentPopupSong.value)
    musicStore.playSong(currentPopupSong.value)
    closeSongPopup()
  }
}

// 加入播放列表
const addToPlaylist = (song) => {
  musicStore.addToPlaylist(song)
}

// 切换播放/暂停
const togglePlay = async () => {
  if (!audioRef.value || !musicStore.currentPlayUrl) {
    console.log('没有可播放的音频')
    return
  }
  try {
    if (musicStore.isPlaying) {
      audioRef.value.pause()
      musicStore.setPlaying(false)
    } else {
      await audioRef.value.play()
      musicStore.setPlaying(true)
    }
  } catch (e) {
    console.log('播放失败', e)
    musicStore.setPlaying(false)
  }
}

// 切换播放模式（持久化）
const switchPlayMode = () => {
  playMode.value = (playMode.value + 1) % 3
  savePlayMode(playMode.value)
}

// 切换静音
const toggleMute = () => {
  const newMuted = !isMuted.value
  musicStore.setMuted(newMuted)
  if (audioRef.value) {
    audioRef.value.muted = newMuted
  }
}

// 改变音量（同步到store）
const changeVolume = () => {
  const vol = localVolume.value
  if (audioRef.value) {
    audioRef.value.volume = vol / 100
    audioRef.value.muted = false
  }
  // 如果有音量就取消静音
  if (vol > 0 && isMuted.value) {
    musicStore.setMuted(false)
  }
}

// 点击进度条跳转
const seekProgress = (e) => {
  if (!progressBarRef.value || !audioRef.value || !musicStore.duration) return
  const rect = progressBarRef.value.getBoundingClientRect()
  const percent = Math.max(0, Math.min(1, (e.clientX - rect.left) / rect.width))
  const newTime = percent * musicStore.duration
  audioRef.value.currentTime = newTime
}

// 从播放列表播放（使用store方法）
const playFromList = async (index) => {
  if (index < 0 || index >= musicStore.playlist.length) return
  const song = musicStore.playlist[index]
  musicStore.currentIndex = index
  await musicStore.loadAndPlay(song.id)
  musicStore.setPlaying(true)
  await nextTick()
  if (audioRef.value) {
    try { await audioRef.value.play() } catch (e) { }
  }
}

// 从列表移除
const removeFromList = (index, id) => {
  musicStore.removeFromPlaylist(id)
}

// 清空播放列表
const clearPlaylistAll = () => {
  musicStore.clearPlaylist()
  showPlaylist.value = false
}

// 音频时间更新（同步到store）
const onTimeUpdate = () => {
  if (!audioRef.value) return
  musicStore.setCurrentTime(audioRef.value.currentTime)
}

// 音频加载完成（同步到store）
const onLoadedMetadata = () => {
  if (!audioRef.value) return
  const dur = audioRef.value.duration
  musicStore.setDuration(dur)
  currentSongDuration.value = dur
}

// 播放结束（根据模式处理）
const onEnded = async () => {
  if (playMode.value === 1) {
    // 单曲循环：重新播放当前歌曲
    if (audioRef.value) {
      audioRef.value.currentTime = 0
      try { await audioRef.value.play() } catch (e) { }
    }
  } else if (playMode.value === 2) {
    // 随机播放：随机选择一首
    if (musicStore.playlist.length > 0) {
      const randomIdx = Math.floor(Math.random() * musicStore.playlist.length)
      await playFromList(randomIdx)
    }
  } else {
    // 列表循环/顺序播放：下一首
    musicStore.nextSong()
  }
}
const showMusic = () => {
  showMusicPlayer.value = true;
};
const param = ref({
  id: 3778678,
  limit: 30,
  offset: 0
})

// 分页相关状态
const loading = ref(false) // 是否正在加载
const noMoreData = ref(false) // 是否没有更多数据
const songsListRef = ref(null) // 歌曲列表DOM引用
const currentToplistName = ref('') // 当前选中的歌单名称

// 切换分类歌单
const switchToplist = async (item) => {
  if (param.value.id === item.id) return // 已选中则不重复请求

  // 重置状态
  param.value.id = item.id
  param.value.offset = 0
  currentToplistName.value = item.name
  songsList.value = []
  noMoreData.value = false

  // 滚动回顶部
  if (songsListRef.value) {
    songsListRef.value.scrollTop = 0
  }

  // 加载新歌单的歌曲列表
  await loadSongs()
}

// 加载歌曲列表（首次/切换歌单）
const loadSongs = async () => {
  if (loading.value) return

  loading.value = true
  try {
    const res = await PlaylistTrack(param.value)
    songsList.value = res.songs || []

    // 判断是否有更多数据
    if (!res.songs || res.songs.length < param.value.limit) {
      noMoreData.value = true
    } else {
      noMoreData.value = false
    }
  } catch (e) {
    console.error('加载歌曲失败:', e)
  } finally {
    loading.value = false
  }
}

// 滚动事件处理 - 触底加载
const handleScroll = () => {
  if (!songsListRef.value || loading.value || noMoreData.value) return

  const { scrollTop, scrollHeight, clientHeight } = songsListRef.value
  // 距离底部50px时触发加载
  if (scrollTop + clientHeight >= scrollHeight - 50) {
    loadMoreSongs()
  }
}

// 加载更多歌曲（歌单模式）
const loadMoreSongs = async () => {
  if (loading.value || noMoreData.value) return

  loading.value = true
  try {
    param.value.offset += param.value.limit
    const res = await PlaylistTrack(param.value)

    if (res.songs && res.songs.length > 0) {
      songsList.value = [...songsList.value, ...res.songs]
    } else {
      // 没有数据了
      noMoreData.value = true
    }
  } catch (e) {
    console.error('加载更多歌曲失败:', e)
  } finally {
    loading.value = false
  }
}

const closeMusic = () => {
  showMusicPlayer.value = false;
};
const init = async () => {
  try {
    const res1 = await toplistDetail()
    toplist.value = res1.list

    // 设置默认选中的歌单名称
    if (res1.list && res1.list.length > 0) {
      const defaultItem = res1.list.find(item => item.id === param.value.id) || res1.list[0]
      currentToplistName.value = defaultItem.name
    }

    // 加载歌曲列表
    await loadSongs()

    // 如果store中有之前保存的播放列表和正在播放的歌曲，尝试恢复
    if (musicStore.playlist.length > 0 && musicStore.currentSong.id) {
      musicStore.loadAndPlay(musicStore.currentSong.id)
    }
  } catch (e) {
    console.error('初始化音乐播放器失败:', e)
  }
}
onMounted(() => {
  init()

})
</script>

<!-- 非 scoped：确保 iconfont 字体正常加载 -->
<style lang="scss">
.iconfont {
  font-family: "iconfont" !important;
  font-size: 16px;
  font-style: normal;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}
</style>

<style lang="scss" scoped>
// 音乐播放器按钮
.icon-yinle {
  color: white;
  font-size: 25px;
  font-weight: bold;
}

.music {
  position: fixed;
  bottom: 50px;
  left: -25px;
  z-index: 6666;
  height: 56px;
  width: 56px;
  border-radius: 28px;
  cursor: pointer;
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  align-items: center;
  overflow: hidden;
 
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);

  // 悬浮时展开
  &:hover {
    left: 10px;
    width: 200px;

    .music-ra {
      animation-duration: 1s;
    }

    .music-info {
      opacity: 1;
      color: black;
      transform: translateX(-8px);
    }
  }
}

.music-ra {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  animation: rotate 2s linear infinite;
  position: relative;
  flex-shrink: 0;
  transition: all 0.5s ease;


  background-size: cover;
  background-position: center;

  &::before {
    content: '';
    position: absolute;
    top: 4px;
    left: 4px;
    right: 4px;
    bottom: 4px;
 
    border-radius: 50%;
    z-index: 1;
  }
}

.music-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  z-index: 2;
  font-size: 24px;
  animation: pulse 2s ease-in-out infinite;
  transition: all 0.5s ease;
}

.music-info {
  padding-left: 18px;
  color: white;
  opacity: 0;
  transform: translateX(-20px);
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  white-space: nowrap;
  overflow: hidden;
  min-width: 0;

  .music-title {
    font-size: 13px;
    font-weight: 500;
    margin-bottom: 2px;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .music-artist {
    font-size: 11px;
    opacity: 0.8;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}

// 遮罩层
.music-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.7);
  z-index: 10000;
  backdrop-filter: blur(5px);
}

// 音乐播放器弹窗
.music-modal {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);

  width: 50%;
  background: white;
  border-radius: 10px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  z-index: 10001;
  overflow: hidden;
  padding: 25px;

  .modal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px 25px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;

    h3 {
      margin: 0;
      font-size: 18px;
      font-weight: 500;
    }

    .close-btn {
      background: none;
      border: none;
      cursor: pointer;
      font-size: 20px;
      color: white;
      width: 36px;
      height: 36px;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 50%;
      transition: all 0.3s;

      &:hover {
        background: rgba(255, 255, 255, 0.2);
      }
    }
  }

  .modal-content {
    padding: 25px;

    .current-song {
      display: flex;
      align-items: center;
      gap: 15px;
      margin-bottom: 25px;
      padding: 15px;
      background: #f8f9fa;
      border-radius: 12px;

      .song-cover {
        width: 60px;
        height: 60px;
        border-radius: 8px;
        overflow: hidden;

        .cover-placeholder {
          width: 100%;
          height: 100%;
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 24px;
          color: white;
        }
      }

      .song-info {
        flex: 1;

        .song-name {
          font-size: 16px;
          font-weight: 500;
          color: #333;
          margin-bottom: 4px;
        }

        .song-artist {
          font-size: 14px;
          color: #666;
        }
      }
    }

    .player-controls {
      display: flex;
      justify-content: center;
      align-items: center;
      gap: 20px;
      margin-bottom: 25px;

      .control-btn {
        width: 48px;
        height: 48px;
        border: none;
        background: #f0f0f0;
        border-radius: 50%;
        cursor: pointer;
        font-size: 20px;
        color: #666;
        transition: all 0.3s;
        display: flex;
        align-items: center;
        justify-content: center;

        &:hover {
          background: #e0e0e0;
          color: #667eea;
        }
      }

      .play-btn {
        width: 64px;
        height: 64px;
        border: none;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        border-radius: 50%;
        cursor: pointer;
        font-size: 28px;
        color: white;
        transition: all 0.3s;
        display: flex;
        align-items: center;
        justify-content: center;
        box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);

        &:hover {
          transform: scale(1.05);
          box-shadow: 0 6px 20px rgba(102, 126, 234, 0.6);
        }
      }
    }

    .progress-container {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 20px;

      .time {
        font-size: 12px;
        color: #999;
        min-width: 40px;
      }

      .progress-bar {
        flex: 1;
        height: 4px;
        background: #e0e0e0;
        border-radius: 2px;
        cursor: pointer;
        position: relative;
        overflow: hidden;

        .progress {
          height: 100%;
          background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
          border-radius: 2px;
          width: 30%; // 示例进度
        }
      }
    }

    .volume-container {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 25px;

      .icon-volume {
        font-size: 18px;
        color: #666;
      }

      .volume-slider {
        flex: 1;
        height: 4px;
        background: #e0e0e0;
        border-radius: 2px;
        cursor: pointer;
        position: relative;
        overflow: hidden;

        .volume-level {
          height: 100%;
          background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
          border-radius: 2px;
          width: 70%; // 示例音量
        }
      }
    }

    .playlist-section {
      h4 {
        margin: 0 0 15px 0;
        font-size: 16px;
        color: #333;
      }

      .playlist-items {
        max-height: 200px;
        overflow-y: auto;

        .empty-playlist {
          text-align: center;
          padding: 40px 20px;
          color: #999;

          .icon-list {
            font-size: 48px;
            margin-bottom: 10px;
            display: block;
          }

          p {
            margin: 0;
            font-size: 14px;
          }
        }
      }
    }
  }
}

// 动画
// 淡入淡出
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

// 向上滑入
.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.slide-up-enter-from {
  opacity: 0;
  transform: translate(-50%, 30%) scale(0.9);
}

.slide-up-leave-to {
  opacity: 0;
  transform: translate(-50%, 30%) scale(0.9);
}

// 旋转动画
@keyframes rotate {
  from {
    transform: rotate(0deg);
  }

  to {
    transform: rotate(360deg);
  }
}

// 脉冲动画
@keyframes pulse {

  0%,
  100% {
    transform: translate(-50%, -50%) scale(1);
  }

  50% {
    transform: translate(-50%, -50%) scale(1.2);
  }
}




.music-header {
  display: flex;

  .music-header-left {


    flex: 1;


  }

  .music-header-right {
    flex: 1;
  }

  .toplist {
    display: flex;
    gap: 10px;
    flex-wrap: wrap;
    max-height: 500px;
    overflow-x: hidden;
    justify-content: space-between;

    div {
      width: 80px;
      height: 80px;

      background-position: center center;
      background-size: cover;
      background-repeat: no-repeat;
      cursor: pointer;
      border-radius: 8px;
      transition: all 0.3s ease;
      border: 2px solid transparent;
      box-sizing: border-box;

      &:hover {
        transform: scale(1.05);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
      }

      &.active {
        border-color: #667eea;
        box-shadow: 0 0 12px rgba(102, 126, 234, 0.5);
      }
    }
  }

  .songsList {
    max-height: 500px;
    overflow-x: hidden;
    overflow-y: auto;

    // 加载更多 / 底部提示
    .load-more-tip {
      padding: 15px 0;
      text-align: center;

      .loading-state {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 8px;
        color: #667eea;
        font-size: 13px;

        i.iconfont {
          animation: spin-icon 1s linear infinite;
          font-size: 16px;
        }
      }

      .no-more {
        color: #999;
        font-size: 12px;
      }
    }

    .song-item {
      display: flex;
      align-items: center;
      padding: 10px 12px;
      background: #f8f9fa;
      border-radius: 8px;
      margin-bottom: 8px;
      transition: all 0.3s ease;
      cursor: pointer;

      &:hover {
        background: #e9ecef;
        transform: translateX(5px);
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

        .song-actions {
          opacity: 1;
          transform: translateX(0);
        }
      }

      .song-index {
        width: 30px;
        font-size: 14px;
        font-weight: bold;
        color: #999;
        flex-shrink: 0;

        &:nth-child(-n+3) {
          color: #667eea;
        }
      }

      .song-main {
        flex: 1;
        min-width: 0;
        margin-left: 12px;

        .song-name {
          font-size: 14px;
          font-weight: 500;
          color: #333;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
          margin-bottom: 4px;
        }

        .song-artist {
          font-size: 12px;
          color: #666;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
          margin-bottom: 4px;
        }

        .song-time {
          font-size: 12px;
          color: #999;
        }
      }

      .song-actions {
        display: flex;
        gap: 6px;
        opacity: 0;
        transform: translateX(10px);
        transition: all 0.3s ease;
        flex-shrink: 0;
        margin-left: 10px;

        .action-btn {
          width: 32px;
          height: 32px;
          border: none;
          border-radius: 50%;
          cursor: pointer;
          font-size: 14px;
          display: flex;
          align-items: center;
          justify-content: center;
          transition: all 0.3s ease;

          &.play-btn-small {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;

            &:hover {
              transform: scale(1.1);
              box-shadow: 0 2px 10px rgba(102, 126, 234, 0.5);
            }
          }

          &.add-btn-small {
            background: #f0f0f0;
            color: #666;

            &:hover {
              background: #e0e0e0;
              color: #667eea;
              transform: scale(1.1);
            }
          }
        }
      }
    }
  }


}

.toplist-title,
.songsList-title {
  padding-bottom: 10px;
}

// 标题栏（歌单名称 + 操作按钮）
.header-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;

  .songsList-title {
    margin: 0;
    font-size: 16px;
    font-weight: 600;
    color: #333;
    padding-bottom: 0;
  }

  .header-actions {
    display: flex;
    align-items: center;
    gap: 12px;

    .iconfont {
      font-size: 18px;
      color: #888;
      cursor: pointer;
      transition: all 0.25s ease;

      &:hover {
        color: #667eea;
        transform: scale(1.1);
      }
    }
  }
}

// ========== 音乐播放器控件区 ==========
.music-bottom {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;

  // 第一部分：进度条
  .progress-section {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 15px;

    .current-time,
    .total-time {
      font-size: 12px;
      color: #999;
      min-width: 42px;
      text-align: center;
    }

    .progress-bar {
      flex: 1;
      height: 6px;
      background: #e0e0e0; // 灰色未播放
      border-radius: 3px;
      cursor: pointer;
      position: relative;
      transition: height 0.2s;

      &:hover {
        height: 8px;

        .progress-thumb {
          opacity: 1;
          transform: translateX(-50%) scale(1);
        }
      }

      .progress-bg {
        position: absolute;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        background: #e0e0e0;
        border-radius: 3px;
      }

      .progress-fill {
        position: absolute;
        top: 0;
        left: 0;
        height: 100%;
        background: linear-gradient(90deg, #4facfe 0%, #00f2fe 100%); // 蓝色已播放
        border-radius: 3px;
        transition: width 0.1s linear;
      }

      .progress-thumb {
        position: absolute;
        top: 50%;
        width: 14px;
        height: 14px;
        background: white;
        border: 2px solid #4facfe;
        border-radius: 50%;
        transform: translateY(-50%) translateX(-50%) scale(0.8);
        opacity: 0;
        transition: all 0.2s;
        box-shadow: 0 2px 6px rgba(79, 172, 254, 0.4);
      }
    }
  }

  // 主控制区：左中右三栏
  .controls-main {
    display: flex;
    align-items: center;
    gap: 15px;
    flex-wrap: wrap;

    // 左侧：歌曲信息 + 旋转封面
    .song-info-section {
      display: flex;
      align-items: center;
      gap: 12px;
      min-width: 180px;

      .song-cover-circle {
        width: 50px;
        height: 50px;
        border-radius: 50%;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        background-size: cover;
        background-position: center;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
        border: 3px solid #f0f0f0;
    

        &.is-playing {
          animation-play-state: running;
          border-color: #667eea;
        }

        .iconfont {
          color: white;
          font-size: 22px;
        }
      }

      .now-playing-info {
        min-width: 0;

        .now-song-name {
          font-size: 14px;
          font-weight: 600;
          color: #333;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
          max-width: 120px;
          margin: 0 0 3px 0;
        }

        .now-artist {
          font-size: 12px;
          color: #888;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
          max-width: 120px;
          margin: 0;
        }
      }
    }

    // 中间：上一曲/播放暂停/下一曲
    .playback-controls {
      display: flex;
      align-items: center;
      gap: 10px;

      .ctrl-btn {
        width: 40px;
        height: 40px;
        border: none;
        background: #f5f5f5;
        border-radius: 50%;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: all 0.25s ease;

        .iconfont {
          font-size: 18px;
          color: #555;
        }

        &:hover {
          background: #e8e8e8;
          transform: scale(1.08);

          .iconfont {
            color: #667eea;
          }
        }

        &.play-main {
          width: 52px;
          height: 52px;
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          box-shadow: 0 4px 12px rgba(102, 126, 234, 0.35);

          .iconfont {
            font-size: 24px;
            color: white;
          }

          &:hover {
            transform: scale(1.1);
            box-shadow: 0 6px 16px rgba(102, 126, 234, 0.5);

            .iconfont {
              color: white;
            }
          }
        }
      }
    }

    // 右侧：循环模式 + 时间 + 音量 + 播放列表
    .extra-controls {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-left: auto;

      .ctrl-btn {
        width: 34px;
        height: 34px;
        border: none;
        background: transparent;
        border-radius: 50%;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: all 0.25s ease;

        .iconfont {
          font-size: 17px;
          color: #777;
        }

        &:hover {
          background: #f0f0f0;

          .iconfont {
            color: #667eea;
          }
        }
      }

      .time-display {
        font-size: 11px;
        color: #999;
        white-space: nowrap;
      }

      .volume-wrap {
        display: flex;
        align-items: center;
        gap: 5px;

        .volume-icon {
          font-size: 17px;
          color: #777;
          cursor: pointer;
          transition: color 0.2s;

          &:hover {
            color: #667eea;
          }
        }

        .volume-slider {
          width: 70px;
          height: 4px;
          -webkit-appearance: none;
          appearance: none;
          background: #e0e0e0;
          border-radius: 2px;
          outline: none;
          cursor: pointer;

          &::-webkit-slider-thumb {
            -webkit-appearance: none;
            width: 12px;
            height: 12px;
            background: #667eea;
            border-radius: 50%;
            cursor: pointer;
            transition: transform 0.2s;

            &:hover {
              transform: scale(1.2);
            }
          }

          &::-moz-range-thumb {
            width: 12px;
            height: 12px;
            background: #667eea;
            border-radius: 50%;
            cursor: pointer;
            border: none;
          }
        }
      }
    }
  }

  // ========== 播放列表弹窗（居中弹出）==========
  .playlist-overlay {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.45);
    z-index: 10003;
  }

  .playlist-popup {
    position: fixed;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    width: 480px;
    max-width: 92vw;
    max-height: 70vh;
    background: #fff;
    border-radius: 16px;
    box-shadow: 0 24px 80px rgba(0, 0, 0, 0.22);
    z-index: 10004;
    display: flex;
    flex-direction: column;
    overflow: hidden;

    .popup-head {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 16px 20px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: #fff;

      .head-left {
        display: flex;
        align-items: center;
        gap: 8px;

        i {
          font-size: 20px;
          opacity: 0.9;
        }

        span {
          font-size: 16px;
          font-weight: 600;
          letter-spacing: 1px;
        }

        em {
          font-size: 13px;
          font-style: normal;
          opacity: 0.75;
          margin-left: 2px;
        }
      }

      .clear-btn {
        display: inline-flex;
        align-items: center;
        gap: 4px;
        padding: 6px 14px;
        border: 1px solid rgba(255, 255, 255, 0.5);
        border-radius: 18px;
        background: rgba(255, 255, 255, 0.15);
        color: #fff;
        font-size: 12px;
        cursor: pointer;
        transition: all 0.25s;

        i {
          font-size: 14px;
        }

        &:hover {
          background: rgba(255, 255, 255, 0.28);
          border-color: rgba(255, 255, 255, 0.8);
        }
      }
    }

    .popup-body {
      flex: 1;
      overflow-y: auto;
      padding: 10px 0;

      /* 自定义滚动条 */
      &::-webkit-scrollbar {
        width: 5px;
      }

      &::-webkit-scrollbar-track {
        background: transparent;
      }

      &::-webkit-scrollbar-thumb {
        background: #ddd;
        border-radius: 4px;
      }

      .song-row {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 11px 20px;
        cursor: pointer;
        transition: all 0.2s ease;
        border-left: 3px solid transparent;

        &:hover {
          background: #f5f6fa;
        }

        &.is-active {
          background: linear-gradient(90deg, rgba(102, 126, 234, 0.08), transparent);

          .row-title {
            color: #667eea;
            font-weight: 600;
          }

          .row-index span {
            color: #667eea;
            font-weight: 700;
          }

          border-left-color: #667eea;
        }

        .row-index {
          width: 30px;
          text-align: center;
          flex-shrink: 0;
          color: #bbb;
          font-size: 13px;
          font-variant-numeric: tabular-nums;

          .iconfont {
            color: #667eea;
          }

          .playing-anim {
            animation: spin-icon 1.5s linear infinite;
          }
        }

        .row-info {
          flex: 1;
          min-width: 0;

          .row-title {
            font-size: 14px;
            color: #333;
            line-height: 1.35;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            margin: 0 0 3px;
          }

          .row-sub {
            font-size: 12px;
            color: #999;
            line-height: 1.25;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            margin: 0;
          }
        }

        .row-duration {
          font-size: 12px;
          color: #aaa;
          flex-shrink: 0;
          min-width: 38px;
          text-align: right;
        }

        .row-del {
          width: 26px;
          height: 26px;
          border: none;
          background: transparent;
          border-radius: 50%;
          color: #ccc;
          display: flex;
          align-items: center;
          justify-content: center;
          cursor: pointer;
          opacity: 0;
          transition: all 0.2s;
          flex-shrink: 0;

          .iconfont {
            font-size: 14px;
          }

          &:hover {
            background: #fee;
            color: #e74c3c;
          }
        }

        &:hover .row-del {
          opacity: 1;
        }
      }

      .empty-tip {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        padding: 60px 20px;
        color: #ccc;
        text-align: center;

        .iconfont {
          font-size: 48px;
          margin-bottom: 12px;
          opacity: 0.5;
        }

        p {
          font-size: 15px;
          margin: 0 0 6px;
          color: #999;
        }

        span {
          font-size: 12px;
          color: #bbb;
        }
      }
    }
  }
}

// 封面旋转动画
@keyframes cover-rotate {
  from {
    transform: rotate(0deg);
  }

  to {
    transform: rotate(360deg);
  }
}

// 播放列表滑入（旧）
.slide-down-enter-active,
.slide-down-leave-active {
  transition: all 0.3s ease;
}

.slide-down-enter-from,
.slide-down-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

// 播放列表遮罩淡入
.playlist-fade-enter-active,
.playlist-fade-leave-active {
  transition: opacity 0.25s;
}

.playlist-fade-enter-from,
.playlist-fade-leave-to {
  opacity: 0;
}

// 播放列表弹窗从下往上
.playlist-slide-enter-active,
.playlist-slide-leave-active {
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}

.playlist-slide-enter-from {
  opacity: 0;
  transform: translate(-50%, -40%);
}

.playlist-slide-leave-to {
  opacity: 0;
  transform: translate(-50%, -60%);
}

// 图标旋转
@keyframes spin-icon {
  from {
    transform: rotate(0deg);
  }

  to {
    transform: rotate(360deg);
  }
}

// ========== 歌曲播放弹出框 ==========
.song-popup-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.6);
  z-index: 10002;
  display: flex;
  align-items: center;
  justify-content: center;

  .song-popup {
    position: relative;
    width: 320px;
    background: white;
    border-radius: 16px;
    padding: 30px 25px 25px;
    text-align: center;
    box-shadow: 0 20px 60px rgba(0, 0, 0, 0.35);
    animation: popup-bounce 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);

    .popup-close {
      position: absolute;
      top: 12px;
      right: 15px;
      width: 28px;
      height: 28px;
      border: none;
      background: #f5f5f5;
      border-radius: 50%;
      font-size: 18px;
      color: #999;
      cursor: pointer;
      display: flex;
      align-items: center;
      justify-content: center;
      transition: all 0.2s;

      &:hover {
        background: #eee;
        color: #333;
        transform: rotate(90deg);
      }
    }

    .popup-cover {
      width: 180px;
      height: 180px;
      margin: 0 auto 18px;
      border-radius: 12px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      background-size: cover;
      background-position: center;
      display: flex;
      align-items: center;
      justify-content: center;
      box-shadow: 0 8px 25px rgba(102, 126, 234, 0.3);

      .iconfont {
        font-size: 50px;
        color: white;
        opacity: 0.8;
      }
    }

    .popup-song-name {
      font-size: 18px;
      font-weight: 600;
      color: #333;
      margin: 0 0 8px;
      padding-right: 20px; // 为关闭按钮留空间
    }

    .popup-artist {
      font-size: 14px;
      color: #666;
      margin: 0 0 6px;
    }

    .popup-album {
      font-size: 13px;
      color: #999;
      margin: 0 0 22px;
    }

    .popup-actions {
      display: flex;
      flex-direction: column;
      gap: 10px;

      .popup-btn {
        width: 100%;
        padding: 12px;
        border: none;
        border-radius: 10px;
        font-size: 14px;
        font-weight: 500;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 8px;
        transition: all 0.25s;

        .iconfont {
          font-size: 16px;
        }

        &.primary {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          color: white;
          box-shadow: 0 4px 15px rgba(102, 126, 234, 0.35);

          &:hover {
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(102, 126, 234, 0.5);
          }
        }

        &.secondary {
          background: #f5f5f5;
          color: #555;

          &:hover {
            background: #e8e8e8;
            color: #667eea;
          }
        }
      }
    }
  }
}

// 弹出框动画
@keyframes popup-bounce {
  0% {
    opacity: 0;
    transform: scale(0.8);
  }

  100% {
    opacity: 1;
    transform: scale(1);
  }
}

.popup-fade-enter-active,
.popup-fade-leave-active {
  transition: opacity 0.25s ease;
}

.popup-fade-enter-from,
.popup-fade-leave-to {
  opacity: 0;
}

// ========== 搜索弹出框 ==========
.search-popup-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.65);
  z-index: 10010; // 高于音乐弹窗
  display: flex;
  align-items: flex-start;
  justify-content: center;

  .search-popup {
    width: 560px;
    max-width: 94vw;
    max-height: 80vh;
    margin-top: 8vh;
    background: #fff;
    border-radius: 16px;
    box-shadow: 0 20px 60px rgba(0, 0, 0, 0.35);
    display: flex;
    flex-direction: column;
    overflow: hidden;
  }
}

// 搜索头部
.search-header {
  display: flex;
  align-items: center;
  padding: 18px 20px;
  gap: 12px;
  border-bottom: 1px solid #f0f0f0;

  .el-input { flex: 1; }

  .iconfont { font-size: 16px; color: #bbb; }

  .search-close-btn {
    width: 36px;
    height: 36px;
    border: none;
    background: #f5f5f5;
    border-radius: 50%;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.2s;

    &:hover { background: #eee; }

    .iconfont { font-size: 14px; color: #666; }
  }
}

// 历史搜索
.search-history {
  padding: 16px 20px 12px;
  border-bottom: 1px solid #f5f5f5;

  .history-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12px;

    > span { font-size: 14px; font-weight: 600; color: #333; }

    .iconfont { font-size: 15px; color: #999; cursor: pointer;
      &:hover { color: #666; }
    }
  }

  .history-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }

  .history-tag {
    padding: 6px 14px;
    background: #f5f6fa;
    border-radius: 16px;
    font-size: 13px;
    color: #555;
    cursor: pointer;
    transition: all 0.2s;

    &:hover { background: #eef0fa; color: #667eea; }
  }
}

// 搜索结果列表
.search-result-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px 0;

  &::-webkit-scrollbar { width: 4px; }
  &::-webkit-scrollbar-track { background: transparent; }
  &::-webkit-scrollbar-thumb { background: #ddd; border-radius: 2px; }

  .search-song-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 11px 20px;
    cursor: pointer;
    transition: background-color 0.15s;

    &:hover { background: #f8f9fa; }

    .song-index {
      width: 28px;
      text-align: center;
      font-size: 13px;
      font-weight: 600;
      color: #999;
      flex-shrink: 0;
    }

    .song-main {
      flex: 1;
      min-width: 0;

      .song-name {
        font-size: 14px;
        font-weight: 500;
        color: #333;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
        margin-bottom: 3px;
      }

      .song-artist {
        font-size: 12px;
        color: #888;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }

      .song-time {
        font-size: 12px;
        color: #aaa;
      }
    }

    .song-actions {
      flex-shrink: 0;
      opacity: 0;
      transform: translateX(10px);
      transition: all 0.2s ease;

      .action-btn {
        width: 32px;
        height: 32px;
        border: none;
        border-radius: 50%;
        cursor: pointer;
        font-size: 14px;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: all 0.3s;

        &.add-btn-small {
          background: #f0f0f0;
          color: #666;

          &:hover { background: #e0e0e0; color: #667eea; transform: scale(1.1); }
        }
      }
    }

    &:hover .song-actions { opacity: 1; transform: translateX(0); }
  }
}

// 加载提示
.load-more-tip {
  padding: 15px;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;

  &.no-more span {
    font-size: 12px;
    color: #bbb;
  }

  .is-loading { animation: spin-icon 1s linear infinite; }

  span { font-size: 13px; color: #667eea; }
}

// 空状态
.empty-search,
.search-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #ccc;

  .iconfont { font-size: 48px; margin-bottom: 12px; opacity: 0.5; }
  p { font-size: 14px; margin: 0; }
}

// 搜索动画
.search-fade-enter-active,
.search-fade-leave-active { transition: opacity 0.25s ease; }
.search-fade-enter-from,
.search-fade-leave-to { opacity: 0; }
// 响应式设计
@media (max-width: 768px) {
  .music-modal {
    // 移动端全屏铺满
    position: fixed;
    top: 0 !important;
    left: 0 !important;
    transform: none !important;
    width: 100vw !important;
    height: 100vh !important;
    max-width: none !important;
    border-radius: 0 !important;
    padding: 0 !important;
    display: flex;
    flex-direction: column;
    overflow: visible; // 允许播放列表面板溢出显示

    .music-header {
      flex: 1;
      /* 吃掉所有剩余空间 */
      min-height: 0;
      /* 允许收缩 */
      padding: 10px 12px;
      flex-direction: column;

      // 移动端隐藏分类歌单
      .music-header-left {
        display: none;
      }

      // 热歌榜铺满剩余空间
      .music-header-right {
        flex: 1;
        width: 100%;
        min-height: 0;
        /* 关键：允许子元素收缩 */
        display: flex;
        flex-direction: column;
        overflow: hidden;

        .songsList-title {
          font-size: 15px;
          flex-shrink: 0;
          margin: 0;
          padding-bottom: 8px;
        }

        .songsList {
          flex: 1;
          /* 铺满剩余全部高度 */
          min-height: 0;
          max-height: none !important;
          /* 覆盖PC端的500px限制 */
          overflow-x: hidden;
          overflow-y: auto;

          -webkit-overflow-scrolling: touch;

          &::-webkit-scrollbar {
            width: 3px;
          }

          &::-webkit-scrollbar-thumb {
            background: #ddd;
            border-radius: 2px;
          }
        }

        .song-item {
          padding: 11px 10px;
          margin-bottom: 6px;
          gap: 8px;

          &:hover {
            transform: none;
            box-shadow: none;
          }

          .song-index {
            width: 26px;
            font-size: 13px;
          }

          .song-main {
            margin-left: 8px;

            .song-name {
              font-size: 13px;
            }

            .song-artist {
              font-size: 11px;
            }

            .song-time {
              display: none;
            }

            // 移动端隐藏时间
          }

          .song-actions {
            opacity: 1;
            transform: none;
          }
        }
      }
    }

    // 底部控制区 - 紧凑双栏布局（高度锁定）
    .music-bottom {
      flex-shrink: 0;
      margin-top: auto;
      /* 推到底部 */
      padding: 0;
      border-top: 1px solid #eee;
      max-height: 110px;
      /* 锁定最大高度，防止撑开 */
      overflow: hidden;

      // ===== 进度条（极简顶栏）=====
      .progress-section {
        margin-bottom: 0;
        padding: 4px 12px 2px;

        .current-time,
        .total-time {
          min-width: 32px;
          font-size: 10px;
          color: #bbb;
        }

        .progress-bar {
          height: 3px;

          &:hover {
            height: 5px;
          }

          .progress-fill {
            border-radius: 2px;
          }

          .progress-thumb {
            width: 11px;
            height: 11px;
          }
        }
      }

      // ===== 主控制区：单行紧凑 =====
      .controls-main {
        display: grid;
        grid-template-columns: auto 1fr auto;
        grid-template-rows: 1fr;
        gap: 0;
        align-items: center;
        padding: 2px 4px 5px;

        // ---- 左侧：封面+歌名 ----
        .song-info-section {
          grid-column: 1;
          grid-row: 1;
          gap: 4px;
          min-width: unset;
          max-width: 90%;
          justify-content: flex-start;

          .song-cover-circle {
            width: 32px;
            height: 32px;
            border-width: 2px;
            animation-duration: 6s;
            flex-shrink: 0;

            .iconfont {
              font-size: 14px;
            }
          }

          .now-playing-info {
            overflow: hidden;
            flex: 1;
            min-width: 0;

            .now-song-name {
              font-size: 11px;
              line-height: 1.2;
              margin: 0 0 1px;
            }

            .now-artist {
              font-size: 9px;
              color: #aaa;
              margin: 0;
            }
          }
        }

        // ---- 中间：播放按钮居中 ----
        .playback-controls {
          grid-column: 2;
          grid-row: 1;
          justify-content: center;
          gap: 8px;

          .ctrl-btn {
            width: 34px;
            height: 34px;

            &.play-main {
              width: 44px;
              height: 44px;
            }

            .iconfont {
              font-size: 16px;
            }

            &.play-main .iconfont {
              font-size: 20px;
            }
          }
        }

        // ---- 右侧：模式+音量+列表 ----
        .extra-controls {
          grid-column: 3;
          grid-row: 1;
          flex-direction: row !important;
          justify-content: flex-end;
          gap: 5px;
          margin-left: 0;

          .ctrl-btn {
            width: 26px;
            height: 26px;

            .iconfont {
              font-size: 13px;
            }
          }

          .time-display {
            display: none;
          }

          .volume-wrap {
            .volume-icon {
              font-size: 13px;
            }

            .volume-slider {
              width: 42px;
            }
          }
        }
      }

      // 播放列表 - 移动端底部弹出面板（脱离modal限制）
      .playlist-popup {
        position: fixed !important;
        bottom: 0 !important;
        top: auto !important;
        left: 0 !important;
        right: 0 !important;
        transform: none !important;
        width: 100vw !important;
        max-width: none !important;
        // 降低高度，避免在小屏设备上被截断
        height: 65vh;
        max-height: 65vh;
        border-radius: 18px 18px 0 0;
        box-shadow: 0 -8px 40px rgba(0, 0, 0, 0.35);
        z-index: 10006 !important;
        display: flex;
        flex-direction: column;
        overflow: visible;

        /* ====== 顶部拖拽指示条 ====== */
        &::before {
          content: '';
          position: absolute;
          top: 8px;
          left: 50%;
          transform: translateX(-50%);
          width: 40px;
          height: 4px;
          background: #d0d0d0;
          border-radius: 2px;
          z-index: 10;
        }

        /* ====== 头部区域 ====== */
        .popup-head {
          flex-shrink: 0;
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 22px 16px 10px;
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);

          .head-left {
            display: flex;
            align-items: center;
            gap: 8px;

            >i.iconfont {
              font-size: 20px;
              opacity: 0.95;
            }

            >span {
              font-size: 16px;
              font-weight: 700;
              letter-spacing: 0.5px;
            }

            >em {
              font-size: 13px;
              font-style: normal;
              opacity: 0.8;
              margin-left: 2px;
            }
          }

          .clear-btn {
            display: inline-flex;
            align-items: center;
            gap: 4px;
            padding: 6px 14px;
            border: 1.5px solid rgba(255, 255, 255, 0.6);
            border-radius: 18px;
            background: rgba(255, 255, 255, 0.15);
            backdrop-filter: blur(4px);
            color: #fff;
            font-size: 12px;
            font-weight: 500;
            cursor: pointer;
            transition: all 0.25s ease;

            >i.iconfont {
              font-size: 13px;
            }

            &:active {
              background: rgba(255, 255, 255, 0.32);
              transform: scale(0.96);
            }
          }
        }

        /* ====== 歌曲列表主体 - 可滚动区域 ====== */
        .popup-body {
          flex: 1;
          overflow-y: auto;
          overflow-x: hidden;
          padding: 0;
          -webkit-overflow-scrolling: touch;
          overscroll-behavior: contain;

          /* 显示细滚动条 */
          &::-webkit-scrollbar {
            width: 3px;
          }

          &::-webkit-scrollbar-track {
            background: transparent;
          }

          &::-webkit-scrollbar-thumb {
            background: #ccc;
            border-radius: 2px;

            &:active {
              background: #999;
            }
          }

          /* ====== 每一行歌曲 ====== */
          .song-row {
            display: flex;
            align-items: center;
            gap: 8px;
            padding: 10px 14px;
            min-height: 56px;
            cursor: pointer;
            transition: background-color 0.15s ease;
            border-left: 3px solid transparent;

            /* 点击反馈 */
            &:active {
              background-color: #eef0fa;
            }

            /* ---- 序号/播放图标 ---- */
            .row-index {
              width: 26px;
              height: 100%;
              display: flex;
              align-items: center;
              justify-content: center;
              flex-shrink: 0;

              >span {
                font-size: 13px;
                font-weight: 700;
                color: #bbb;
                font-variant-numeric: tabular-nums;
              }

              >i.iconfont {
                font-size: 15px;
                color: #667eea;
              }

              >i.playing-anim {
                animation: spin-icon 1.4s linear infinite;
              }
            }

            /* ---- 歌曲信息 ---- */
            .row-info {
              flex: 1;
              min-width: 0;
              display: flex;
              flex-direction: column;
              justify-content: center;

              .row-title {
                font-size: 13px;
                line-height: 1.35;
                color: #222;
                font-weight: 600;
                white-space: nowrap;
                overflow: hidden;
                text-overflow: ellipsis;
                margin: 0 0 2px 0;
              }

              .row-sub {
                font-size: 11px;
                line-height: 1.25;
                color: #888;
                white-space: nowrap;
                overflow: hidden;
                text-overflow: ellipsis;
                margin: 0;
              }
            }

            /* ---- 时长 ---- */
            .row-duration {
              flex-shrink: 0;
              min-width: 36px;
              font-size: 11px;
              color: #999;
              text-align: right;
              font-variant-numeric: tabular-nums;
            }

            /* ---- 删除按钮 ---- */
            .row-del {
              flex-shrink: 0;
              width: 28px;
              height: 28px;
              border: none;
              background: transparent;
              border-radius: 50%;
              color: #ccc;
              display: flex;
              align-items: center;
              justify-content: center;
              cursor: pointer;
              opacity: 1;
              transition: all 0.2s ease;

              >i.iconfont {
                font-size: 14px;
              }

              &:active {
                background: #fce8e8;
                color: #e74c3c;
              }
            }

            /* ---- 当前播放高亮状态 ---- */
            &.is-active,
            &.is-playing {
              background: linear-gradient(90deg, rgba(102, 126, 234, 0.1) 0%, rgba(102, 126, 234, 0.02) 60%, transparent 100%);
              border-left-color: #667eea;

              .row-title {
                color: #5850ec;
                font-weight: 800;
              }

              .row-index>span {
                color: #667eea;
                font-weight: 800;
              }
            }
          }

          /* ====== 空状态 ====== */
          .empty-tip {
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            padding: 50px 16px 30px;
            text-align: center;

            >i.iconfont {
              font-size: 52px;
              color: #ddd;
              margin-bottom: 12px;
              opacity: 0.6;
            }

            >p {
              font-size: 15px;
              color: #777;
              margin: 0 0 6px 0;
              font-weight: 500;
            }

            >span {
              font-size: 12px;
              color: #aaa;
            }
          }
        }
      }
    }
  }

  // 移动端动画调整
  .slide-up-enter-from,
  .slide-up-leave-to {
    transform: translateY(30%) scale(0.98) !important;
  }

  .music {
    bottom: 70px; // 避开底部导航
    height: 46px;
    width: 46px;

    &:hover {
      width: 160px;

      .music-ra {
        width: 46px;
        height: 46px;
      }
    }
  }

  .music-ra {
    width: 46px;
    height: 46px;

    .music-icon {
      font-size: 20px;
    }
  }

  // 播放列表移动端优化（通用覆盖已在上面的 .music-bottom 内完成）
  // 此处保留非嵌套在 .music-modal 内的播放列表样式（如独立弹出时）
  .playlist-overlay {
    z-index: 10005;
  }

  // 移动端播放列表底部滑入动画覆盖
  .playlist-slide-enter-active,
  .playlist-slide-leave-active {
    transition: transform 0.4s cubic-bezier(0.32, 0.72, 0, 1), opacity 0.3s ease;
  }

  .playlist-slide-enter-from {
    opacity: 0;
    transform: translateY(100%) !important;
  }

  .playlist-slide-leave-to {
    opacity: 0;
    transform: translateY(30%) !important;
  }

  // 歌曲弹出框移动端适配
  .song-popup-overlay {
    align-items: flex-end;

    .song-popup {
      width: 100vw;
      border-radius: 20px 20px 0 0;
      padding: 25px 20px 35px;
      text-align: left;
      box-shadow: 0 -4px 30px rgba(0, 0, 0, 0.2);

      .popup-cover {
        width: 140px;
        height: 140px;
        margin: 0 auto 15px;
        border-radius: 12px;

        .iconfont {
          font-size: 40px;
        }
      }

      .popup-song-name {
        font-size: 17px;
        text-align: center;
        padding-right: 25px;
      }

      .popup-artist {
        font-size: 13px;
        text-align: center;
      }

      .popup-album {
        font-size: 12px;
        text-align: center;
        margin-bottom: 20px;
      }

      .popup-close {
        top: 15px;
        right: 15px;
        width: 30px;
        height: 30px;
        font-size: 16px;
      }

      .popup-actions {
        .popup-btn {
          padding: 14px;
          font-size: 15px;
        }
      }
    }
  }
}

// ========== 歌词弹窗 ==========
.lyric-popup-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.65);
  z-index: 10007; // 高于搜索弹窗
  display: flex;
  align-items: center;
  justify-content: center;

  .lyric-popup {
    position: relative;
    width: 50%;
    max-width: 720px;
    height: 75vh;
    min-height: 480px;
    max-height: 80vh;
    background: linear-gradient(135deg, #1a1a2e 0%, #16213e 40%, #0f3460 100%);
    border-radius: 16px;
    box-shadow: 0 24px 80px rgba(0, 0, 0, 0.5);
    display: flex;
    flex-direction: column;
    overflow: hidden;

    // ===== 上半部分：内容区 =====
    .lyric-content {
      flex: 1;
      display: flex;
      overflow: hidden;
      padding: 30px 28px 10px;
      

      // ---- 左侧：封面 + 歌名 ----
      .lyric-left {
        width: 38%;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
        gap: 18px;

        .lyric-cover {
          width: 180px;
          height: 180px;
          border-radius: 50%;
          background-size: cover;
          background-position: center;
  
          cursor: pointer;
          transition: transform 0.3s ease;
          animation: cover-rotate 8s linear infinite paused;
          position: relative;
          flex-shrink: 0;

     

          &.is-playing {
            animation-play-state: running;
          }

          &:hover {
            transform: scale(1.03);
          }

          .iconfont {
            font-size: 60px;
            color: rgba(255, 255, 255, 0.5);
            position: absolute;
            top: 50%;
            left: 50%;
            transform: translate(-50%, -50%);
          }
        }

        .lyric-song-name {
          font-size: 17px;
          font-weight: 700;
          color: #fff;
          margin: 0;
          text-align: center;
          max-width: 200px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
          text-shadow: 0 2px 6px rgba(0, 0, 0, 0.3);
        }

        .lyric-artist {
          font-size: 13px;
          color: rgba(255, 255, 255, 0.55);
          margin: 0;
          text-shadow: 0 1px 4px rgba(0, 0, 0, 0.2);
        }
      }

      // ---- 右侧：歌词滚动区 ----
      .lyric-right {
        flex: 1;
        margin-left: 25px;
        overflow: hidden;
        position: relative;

        .lyric-scroll {
          height: 100%;
          overflow-y: auto;
          overflow-x: hidden;
          -webkit-overflow-scrolling: touch;
          scroll-behavior: smooth;
          // 隐藏滚动条
          scrollbar-width: none;
          &::-webkit-scrollbar { display: none; }

          // 占位符让第一行居中
          &::before {
            content: '';
            display: block;
            height: 45%;
          }

          &::after {
            content: '';
            display: block;
            height: 45%;
          }

          // 每行歌词
          .lyric-line {
            font-size: 15.5px;
            line-height: 1.9;
            color: rgba(255, 255, 255, 0.35);
            text-align: center;
            padding: 4px 20px;
            cursor: default;
            transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);

            // 当前播放行
            &.active {
              font-size: 18px;
              font-weight: 700;
              color: #667eea;
              text-shadow: 0 0 20px rgba(102, 126, 234, 0.5), 0 0 40px rgba(102, 126, 234, 0.2);
              transform: scale(1.05);
            }
          }

          // 无歌词状态
          .lyric-empty {
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            height: 200px;
            color: rgba(255, 255, 255, 0.3);

            .iconfont {
              font-size: 48px;
              margin-bottom: 12px;
              opacity: 0.4;
            }

            p {
              margin: 0;
              font-size: 14px;
            }
          }
        }

        // 大封面展示模式（隐藏歌词时）
        &.cover-full-mode {
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          gap: 20px;

          .cover-full-display {
            width: 100%;
            height: 100%;
 
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            background-size: cover;
            background-position: center;
            box-shadow: 0 12px 48px rgba(102, 126, 234, 0.35);
            

            &.is-playing {
              animation-play-state: running;
            }

            .iconfont {
              font-size: 70px;
              color: rgba(255, 255, 255, 0.5);
              position: absolute;
              top: 50%;
              left: 50%;
              transform: translate(-50%, -50%);
            }
          }

          .cover-full-name {
            font-size: 22px;
            font-weight: 800;
            color: #fff;
            margin: 0;
            text-shadow: 0 2px 8px rgba(0, 0, 0, 0.4);
          }

          .cover-full-artist {
            font-size: 15px;
            color: rgba(255, 255, 255, 0.5);
            margin: 0;
          }
        }
      }
    }

    // ===== 下半部分：控制栏 =====
    .lyric-bottom {
      flex-shrink: 0;
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 14px 28px 22px;
      border-top: 1px solid rgba(255, 255, 255, 0.08);

      .lyric-btn {
        width: 42px;
        height: 42px;
        border: none;
        background: transparent;
        border-radius: 50%;
        cursor: pointer;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: all 0.25s ease;
        color: rgba(255, 255, 255, 0.7);

        .iconfont {
          font-size: 20px;
          transition: all 0.25s ease;
        }

        &:hover {
          background: rgba(255, 255, 255, 0.1);
          color: #fff;

          .iconfont {
            transform: scale(1.15);
          }
        }

        &.play-main-btn {
          width: 54px;
          height: 54px;
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          box-shadow: 0 4px 16px rgba(102, 126, 234, 0.4);

          .iconfont {
            font-size: 26px;
            color: #fff;
          }

          &:hover {
            transform: scale(1.08);
            box-shadow: 0 6px 24px rgba(102, 126, 234, 0.55);
          }
        }

        &.close-btn:hover {
          background: rgba(231, 76, 60, 0.2);
          color: #e74c3c;
        }
      }

      // 中间播放控制
      .lyric-playback {
        display: flex;
        align-items: center;
        gap: 18px;
      }

      // 右侧额外按钮
      .lyric-extra {
        display: flex;
        align-items: center;
        gap: 8px;
      }
    }
  }
}

// 歌词弹窗动画
.lyric-fade-enter-active,
.lyric-fade-leave-active { transition: opacity 0.35s ease; }
.lyric-fade-enter-from,
.lyric-fade-leave-to { opacity: 0; }

// 歌词/封面切换动画
.lyric-slide-enter-active,
.lyric-slide-leave-active { transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1); }
.lyric-slide-enter-from { opacity: 0; transform: translateX(20px); }
.lyric-slide-leave-to { opacity: 0; transform: translateX(-20px); }

// 移动端歌词弹窗适配
@media (max-width: 768px) {
  .lyric-popup-overlay {
    .lyric-popup {
      width: 96vw !important;
      max-width: none !important;
      height: 85vh !important;
      max-height: 88vh !important;
      min-height: auto !important;
      border-radius: 14px;

      .lyric-content {
        flex-direction: column;
        padding: 18px 14px 8px;
        gap: 12px;

        .lyric-left {
          width: 100%;
          flex-direction: row;
          justify-content: flex-start;
          gap: 12px;
          flex-shrink: 0;

          .lyric-cover {
            width: 56px;
            height: 56px;
            border-radius: 8px;
            animation-duration: 6s;

            .iconfont {
              font-size: 24px;
            }
          }

          .lyric-song-name {
            font-size: 14px;
            text-align: left;
            max-width: 160px;
          }

          .lyric-artist {
            font-size: 11px;
            text-align: left;
          }
        }

        .lyric-right {
          margin-left: 0;
          flex: 1;
          min-height: 0;

          .lyric-scroll {
            &::before { height: 30%; }
            &::after { height: 30%; }

            .lyric-line {
              font-size: 14px;
              padding: 3px 12px;

              &.active {
                font-size: 16px;
              }
            }
          }

          &.cover-full-mode {
            .cover-full-display {
              width: 100%;
              height: 100%;
              border-radius: 12px;
            }

            .cover-full-name { font-size: 16px; }
            .cover-full-artist { font-size: 12px; }
          }
        }
      }

      .lyric-bottom {
        padding: 10px 16px 16px;

        .lyric-btn {
          width: 36px;
          height: 36px;

          .iconfont { font-size: 17px; }

          &.play-main-btn {
            width: 46px;
            height: 46px;

            .iconfont { font-size: 22px; }
          }
        }

        .lyric-playback { gap: 12px; }
        .lyric-extra { gap: 6px; }
      }
    }
  }
}
</style>
