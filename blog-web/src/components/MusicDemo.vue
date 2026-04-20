<template>
  <div class="music-demo">
    <h2>🎵 音乐播放器演示</h2>
    
    <div class="demo-section">
      <h3>1. 搜索并播放歌曲</h3>
      <div class="search-box">
        <el-input 
          v-model="searchKeyword" 
          placeholder="输入歌曲名称、歌手或专辑"
          @keyup.enter="searchAndPlayFirst"
          style="width: 300px; margin-right: 10px;"
        />
        <el-button type="primary" @click="searchAndPlayFirst" :loading="searchLoading">
          <el-icon><Search /></el-icon>
          搜索并播放
        </el-button>
      </div>
    </div>
    
    <div class="demo-section">
      <h3>2. 热门歌曲示例</h3>
      <div class="song-grid">
        <div 
          v-for="song in sampleSongs" 
          :key="song.id"
          class="song-card"
          @click="playDemoSong(song)"
        >
          <img :src="song.cover" :alt="song.name" class="song-cover" />
          <div class="song-info">
            <div class="song-name">{{ song.name }}</div>
            <div class="song-artist">{{ song.artist }}</div>
          </div>
          <el-button class="play-icon" circle>
            <el-icon><VideoPlay /></el-icon>
          </el-button>
        </div>
      </div>
    </div>
    
    <div class="demo-section">
      <h3>3. 播放控制</h3>
      <div class="control-buttons">
        <el-button @click="togglePlay" :type="isPlaying ? 'danger' : 'success'">
          <el-icon><VideoPause v-if="isPlaying" /><VideoPlay v-else /></el-icon>
          {{ isPlaying ? '暂停' : '播放' }}
        </el-button>
        <el-button @click="prevSong">
          <el-icon><DArrowLeft /></el-icon>
          上一首
        </el-button>
        <el-button @click="nextSong">
          下一首
          <el-icon><DArrowRight /></el-icon>
        </el-button>
      </div>
    </div>
    
    <div class="demo-section">
      <h3>4. 当前播放信息</h3>
      <div v-if="currentSong.id" class="current-song">
        <img :src="currentSong.cover" :alt="currentSong.name" class="current-cover" />
        <div class="current-info">
          <div class="current-name">{{ currentSong.name }}</div>
          <div class="current-artist">{{ currentSong.artist }}</div>
        </div>
        <el-button @click="openPlayer" type="primary">
          <el-icon><Headset /></el-icon>
          打开播放器
        </el-button>
      </div>
      <el-empty v-else description="暂无播放歌曲" />
    </div>
    
    <!-- 音乐播放器组件 -->
    <Music ref="musicRef" />
  </div>
</template>

<script setup>
import { ref, computed } from 'vue';
import { storeToRefs } from 'pinia';
import { useMusicStore } from '@/stores/music';
import { searchSongs } from '@/api/music';
import Music from '@/components/Music/index.vue';
import { 
  VideoPlay, 
  VideoPause, 
  DArrowLeft, 
  DArrowRight,
  Headset,
  Search
} from '@element-plus/icons-vue';

const musicStore = useMusicStore();
const musicRef = ref(null);

const searchKeyword = ref('');
const searchLoading = ref(false);

const {
  currentSong,
  isPlaying
} = storeToRefs(musicStore);

// 示例歌曲数据
const sampleSongs = [
  {
    id: 186453,
    name: '晴天',
    artist: '周杰伦',
    cover: 'https://p2.music.126.net/4iI--32tJwZmyEhV5kNfdA==/109951167370115216.jpg',
    album: '叶惠美'
  },
  {
    id: 188141,
    name: '七里香',
    artist: '周杰伦',
    cover: 'https://p2.music.126.net/WX1fTJ4-z3_Mar0R5V4HQQ==/109951167370115865.jpg',
    album: '七里香'
  },
  {
    id: 65752,
    name: '稻香',
    artist: '周杰伦',
    cover: 'https://p2.music.126.net/zG-19Gi1P4cLqTK7gCQ8fw==/109951167370115648.jpg',
    album: '魔杰座'
  },
  {
    id: 5264645,
    name: '演员',
    artist: '薛之谦',
    cover: 'https://p2.music.126.net/34YW1vKfK5Zr9Ao7ePudcw==/109951169528974779.jpg',
    album: '绅士'
  }
];

// 播放示例歌曲
const playDemoSong = (song) => {
  musicStore.playSong(song);
  openPlayer();
};

// 搜索并播放第一首歌曲
const searchAndPlayFirst = async () => {
  if (!searchKeyword.value.trim()) {
    alert('请输入搜索关键词');
    return;
  }
  
  searchLoading.value = true;
  try {
    const res = await searchSongs({
      keywords: searchKeyword.value,
      limit: 10
    });
    
    if (res.result?.songs?.length > 0) {
      const song = res.result.songs[0];
      const formattedSong = {
        id: song.id,
        name: song.name,
        artist: song.artists?.map(a => a.name).join('/'),
        album: song.album?.name,
        cover: song.album?.picUrl
      };
      
      musicStore.playSong(formattedSong);
      openPlayer();
    } else {
      alert('未找到相关歌曲');
    }
  } catch (error) {
    console.error('搜索失败', error);
    alert('搜索失败，请稍后重试');
  } finally {
    searchLoading.value = false;
  }
};

// 播放控制
const togglePlay = () => {
  if (currentSong.value.id) {
    musicStore.togglePlay();
  } else {
    alert('请先选择一首歌曲');
  }
};

const prevSong = () => {
  musicStore.prevSong();
  openPlayer();
};

const nextSong = () => {
  musicStore.nextSong();
  openPlayer();
};

// 打开播放器
const openPlayer = () => {
  musicRef.value?.openPlayer();
};
</script>

<style scoped>
.music-demo {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.demo-section {
  margin-bottom: 30px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.demo-section h3 {
  margin-top: 0;
  margin-bottom: 15px;
  color: #333;
}

.search-box {
  display: flex;
  align-items: center;
}

.song-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 15px;
}

.song-card {
  background: white;
  border-radius: 8px;
  padding: 10px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
}

.song-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.song-cover {
  width: 100%;
  height: 150px;
  object-fit: cover;
  border-radius: 6px;
  margin-bottom: 8px;
}

.song-info {
  text-align: center;
}

.song-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.song-artist {
  font-size: 12px;
  color: #666;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.play-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  opacity: 0;
  transition: opacity 0.3s;
}

.song-card:hover .play-icon {
  opacity: 1;
}

.control-buttons {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.current-song {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: white;
  border-radius: 8px;
}

.current-cover {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 6px;
}

.current-info {
  flex: 1;
}

.current-name {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}

.current-artist {
  font-size: 14px;
  color: #666;
}
</style>
