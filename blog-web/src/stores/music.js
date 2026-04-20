import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getSongUrl } from '@/api/music.js'

export const useMusicStore = defineStore('music', () => {
  // 播放列表
  const playlist = ref([])
  // 当前播放索引
  const currentIndex = ref(0)
  // 播放状态
  const isPlaying = ref(false)
  // 当前播放URL
  const currentPlayUrl = ref('')
  // 当前播放时间
  const currentTime = ref(0)
  // 总时长
  const duration = ref(0)
  // 音量
  const volume = ref(70)
  // 是否静音
  const isMuted = ref(false)

  // 当前歌曲
  const currentSong = computed(() => {
    const song = playlist.value[currentIndex.value]
    if (!song) {
      return {
        id: 0,
        name: '暂无歌曲',
        artist: '',
        album: '',
        cover: ''
      }
    }
    return song
  })

  // 添加歌曲到播放列表
  const addToPlaylist = (song) => {
    const idx = playlist.value.findIndex(s => s.id === song.id)
    if (idx === -1) {
      // 确保歌曲数据格式统一
      const formattedSong = {
        id: song.id,
        name: song.name,
        artist: song.artist || song.ar?.map(a => a.name).join('/') || '未知',
        album: song.album || song.al?.name || '未知',
        cover: song.cover || song.al?.picUrl || song.picUrl || '',
        dt: song.dt || song.duration || 0
      }
      playlist.value.push(formattedSong)
      return playlist.value.length - 1
    }
    return idx
  }

  // 从播放列表移除
  const removeFromPlaylist = (songId) => {
    const idx = playlist.value.findIndex(s => s.id === songId)
    if (idx !== -1) {
      playlist.value.splice(idx, 1)
      if (idx < currentIndex.value) {
        currentIndex.value--
      } else if (idx === currentIndex.value && playlist.value.length > 0) {
        currentIndex.value = Math.min(currentIndex.value, playlist.value.length - 1)
      }
    }
  }

  // 清空播放列表
  const clearPlaylist = () => {
    playlist.value = []
    currentIndex.value = 0
    isPlaying.value = false
    currentPlayUrl.value = ''
    currentTime.value = 0
    duration.value = 0
  }

  // 播放指定歌曲
  const playSong = (song) => {
    const idx = addToPlaylist(song)
    currentIndex.value = idx
    currentTime.value = 0
    isPlaying.value = true
    loadAndPlay(song.id)
  }

  // 加载并播放
  const loadAndPlay = async (id) => {
    try {
      const res = await getSongUrl(id)
      const urlData = res.data?.[0]
      if (urlData?.url) {
        currentPlayUrl.value = urlData.url
      }
    } catch (e) {
      console.error('获取歌曲URL失败', e)
    }
  }

  // 上一首
  const prevSong = () => {
    if (playlist.value.length === 0) return
    currentIndex.value = (currentIndex.value - 1 + playlist.value.length) % playlist.value.length
    currentTime.value = 0
    isPlaying.value = true
    loadAndPlay(playlist.value[currentIndex.value].id)
  }

  // 下一首
  const nextSong = () => {
    if (playlist.value.length === 0) return
    currentIndex.value = (currentIndex.value + 1) % playlist.value.length
    currentTime.value = 0
    isPlaying.value = true
    loadAndPlay(playlist.value[currentIndex.value].id)
  }

  // 切换播放状态
  const togglePlay = () => {
    isPlaying.value = !isPlaying.value
  }

  // 设置播放状态
  const setPlaying = (playing) => {
    isPlaying.value = playing
  }

  // 设置当前时间
  const setCurrentTime = (time) => {
    currentTime.value = time
  }

  // 设置总时长
  const setDuration = (d) => {
    duration.value = d
  }

  // 设置音量
  const setVolume = (v) => {
    volume.value = v
  }

  // 设置静音
  const setMuted = (m) => {
    isMuted.value = m
  }

  // 设置播放URL
  const setCurrentPlayUrl = (url) => {
    currentPlayUrl.value = url
  }

  return {
    playlist,
    currentIndex,
    isPlaying,
    currentPlayUrl,
    currentTime,
    duration,
    volume,
    isMuted,
    currentSong,
    addToPlaylist,
    removeFromPlaylist,
    clearPlaylist,
    playSong,
    loadAndPlay,
    prevSong,
    nextSong,
    togglePlay,
    setPlaying,
    setCurrentTime,
    setDuration,
    setVolume,
    setMuted,
    setCurrentPlayUrl
  }
}, {
  persist: {
    key: 'music-store',
    paths: ['playlist', 'currentIndex', 'volume', 'isMuted']
  }
})
