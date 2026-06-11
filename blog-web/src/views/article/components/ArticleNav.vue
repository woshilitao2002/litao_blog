<template>
  <div class="article-nav-wrapper" v-if="prev || next">
    <div class="article-nav">
      <div class="nav-item prev" v-if="prev" @click="$emit('navigate', prev.id)"
        :style="{ backgroundImage: `url(${getImageUrl(prev.articleCover)})` }">
        <div class="nav-content">
          <div class="nav-label">← 上一篇</div>
          <div class="nav-title">{{ prev.articleTitle }}</div>
        </div>
      </div>
      <div class="nav-item next" v-if="next" @click="$emit('navigate', next.id)"
        :style="{ backgroundImage: `url(${getImageUrl(next.articleCover)})` }">
        <div class="nav-content">
          <div class="nav-label">下一篇 →</div>
          <div class="nav-title">{{ next.articleTitle }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import urlConfig from '@/utils/urlConfig'
defineProps({ prev: { type: Object, default: null }, next: { type: Object, default: null } })
defineEmits(['navigate'])
const getImageUrl = (url) => url ? urlConfig.getUrl(url) : ''
</script>

<style lang="scss" scoped>
.article-nav-wrapper { margin-top:30px }
.article-nav { display:flex; justify-content:space-between; gap:20px; border-radius:8px; overflow:hidden; box-shadow:0 2px 12px rgba(0,0,0,.1); height:140px }
.nav-item { flex:1; cursor:pointer; transition:all .3s ease; background-size:cover; background-position:center; position:relative; overflow:hidden;
  &::before { content:''; position:absolute; inset:0; background:rgba(0,0,0,.4); transition:background .3s ease; z-index:1 }
  &:hover::before { background:rgba(0,0,0,.6) }
}
.nav-content { position:relative; z-index:2; height:100%; padding:30px; display:flex; flex-direction:column; justify-content:center }
.nav-item.prev .nav-content { align-items:flex-start; text-align:left }
.nav-item.next .nav-content { align-items:flex-end; text-align:right }
.nav-label { font-size:12px; color:rgba(255,255,255,.85); margin-bottom:8px; text-transform:uppercase; letter-spacing:1px; font-weight:500 }
.nav-title { font-size:16px; font-weight:600; color:white; line-height:1.4; overflow:hidden; text-overflow:ellipsis; display:-webkit-box; -webkit-line-clamp:2; -webkit-box-orient:vertical; max-width:90% }
@media(max-width:768px) { .article-nav-wrapper { padding:0 20px } .article-nav { flex-direction:column; height:auto; gap:15px } .nav-item { height:100px } .nav-content { padding:20px } .nav-title { font-size:14px } }
</style>
