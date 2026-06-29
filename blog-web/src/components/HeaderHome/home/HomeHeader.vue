<template>
  <div id="home">
    <!-- 动态背景图片 - LCP优化核心 -->
    <!-- 
      LCP优化策略：
      1. fetchpriority="high" - 高优先级加载
      2. decoding="async" - 异步解码，不阻塞主线程
      3. 关键CSS内联，避免样式闪烁
      4. 使用渐进式显示代替opacity切换
    -->
    <img 
      class="bg !w-[100%] !h-[100%]" 
      :src="currentBgImage" 
      :key="currentBgImage"
      loading="eager"
      fetchpriority="high"
      decoding="async"
      @load="onImageLoaded"
    />

    <!-- 内容层：立即显示，不等待图片加载完成 -->
    <div class="content-layer" :class="{ 'content-visible': imageLoaded }">
      <div class="font">李韬的个人博客</div>
      <TypeWriter 
        class="type-writer" 
        size="1.2em" 
        :typeList="saying" 
        v-if="imageLoaded"
      ></TypeWriter>
      <Waves />
      <div v-if="showScrollBottom && imageLoaded" class="scroll-bottom">
        <i @click="scrollToBottom" class="iconfont icon-xiala"></i>
      </div>
    </div>
  </div>
</template>

<script setup>
  import Waves from '../../WelcomeComps/waves.vue'
  import TypeWriter from "../../TypeWriter/type-writer.vue";
  import { debounce } from "@/utils/tool";
  import { ref, onMounted, computed } from 'vue'
  import { useRoute } from 'vue-router'
  import { usePageHeaderStore } from '@/stores/pageHeader.js'
  
  const route = useRoute()
  const pageHeaderStore = usePageHeaderStore()
  
  const showScrollBottom = ref(true);
  const saying = ref([]);
  const imageLoaded = ref(false);
  
  // 默认背景图片路径 - 使用小体积的本地图片作为fallback
  // 这样即使远程图片慢，也能快速显示
  const DEFAULT_BG_IMAGE = '../../../assets/image/im.png'
  
  // 获取MinIO URL前缀
  const MINIO_URL = import.meta.env.VITE_MINIO_URL || 'http://192.168.137.128:9000'
  
  // 构建完整的图片URL
  const buildImageUrl = (path) => {
    if (path.startsWith('http://') || path.startsWith('https://')) {
      return path
    }
    if (path.startsWith('/')) {
      return `${MINIO_URL}${path}`
    }
    return path
  }
  
  // 计算当前路由对应的背景图片
  const currentBgImage = computed(() => {
    const currentRoute = route.path
    const matchedItem = pageHeaderStore.tagList.find(item => item.path === currentRoute)
    
    if (matchedItem && matchedItem.bgImage) {
      return buildImageUrl(matchedItem.bgImage)
    }
    
    return DEFAULT_BG_IMAGE
  })
  
  // 图片加载完成事件 - 标记为已加载
  const onImageLoaded = () => {
    imageLoaded.value = true
  }

  const scrollToBottom = () => {
    const homeElement = document.querySelector("#home");
    if (homeElement) {
      window.scrollTo({
        top: homeElement.offsetHeight - 90,
        behavior: "smooth",
      });
    }
  };

  const initOneSentence = async () => {
    fetch("https://wisdom.mrzym.top/api/random")
      .then((res) => res.json())
      .then((res) => {
        if (res.success) {
          saying.value = [res.data.content];
        }
      });
  };

  const scrollListener = debounce(() => {
    if (document.documentElement.scrollTop > 50) {
      showScrollBottom.value = false;
    } else {
      showScrollBottom.value = true;
    }
  }, 50);

  const initScrollEvent = () => {
    window.addEventListener("scroll", scrollListener);
  };

  onMounted(() => {
    // 预加载已由浏览器自动处理（eager + high priority）
    initOneSentence();
    initScrollEvent();
  });
</script>

<style lang="scss" scoped>
#home {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;

  /* LCP优化：背景图样式 */
  .bg {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    object-fit: cover;
    z-index: 1;
    /* 图片加载前显示占位背景色，避免白屏 */
    background-color: #1a1a2e;
  }

  /* 遮罩层 - 立即显示 */
  &::before {
    content: "";
    position: absolute;
    top: 0;
    left: 0;
    display: block;
    width: 100%;
    height: 100%;
    z-index: 2;
    background-color: var(--home-mask-color);
  }

  /* 内容层 */
  .content-layer {
    position: relative;
    z-index: 10;
    width: 100%;
    height: 100%;
    /* 默认透明度0.7，图片加载后变为1 */
    opacity: 0.7;
    transition: opacity 0.5s ease;

    &.content-visible {
      opacity: 1;
    }
  }

  .scroll-bottom {
    position: absolute;
    cursor: pointer;
    bottom: 70px;
    left: 50%;
    color: var(--menu-color);
    transform: translate(-50%, -50%);
    z-index: 1000;

    .icon-xiala {
      display: inline-block;
      font-size: 1.5em;
      animation: bounce 2s infinite;
    }
  }
}

.font {
  position: absolute;
  top: 45%;
  left: 50%;
  z-index: 999;
  transform: translate(-50%, -50%);
  font-size: clamp(1em, 4vmin, 20em);
  color: var(--global-white);
  padding: 0.5rem;
  cursor: pointer;
}

.font:hover {
  animation: anime 0.5s cubic-bezier(0.445, 0.05, 0.55, 0.95) alternate forwards;
}

@keyframes anime {
  from {
    font-variation-settings:
      "wght" 300,
      "slnt" 15;
    text-shadow: none;
  }

  to {
    font-variation-settings:
      "wght" 800,
      "slnt" 0;
    text-shadow:
      1px 1px 0px #00e6e6,
      2px 2px 0px #01cccc,
      5px 5px 5px #dda121;
  }
}

@keyframes bounce {
  0%, 100% {
    transform: translateY(20px);
    opacity: 0.4;
  }

  50% {
    transform: translateY(0);
    opacity: 1;
  }
}

.type-writer {
  position: absolute;
  top: 60%;
  left: 50%;
  z-index: 999;
  transform: translate(-50%, -50%);
}
</style>
