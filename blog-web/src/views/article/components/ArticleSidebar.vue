<template>
  <div class="sidebar" v-if="articles.length > 0">
    <h3 class="sidebar-title">作者其他文章</h3>
    <div class="article-list">
      <div v-for="item in articles" :key="item.id" class="article-item" @click="$emit('navigate', item.id)">
        <img v-if="item.articleCover" v-img-lazy="getImageUrl(item.articleCover)" class="article-cover" />
        <div class="article-info">
          <div class="article-title">{{ item.articleTitle }}</div>
          <div class="article-date">{{ formatDate(item.createTime) }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import urlConfig from '@/utils/urlConfig'
defineProps({ articles: { type: Array, default: () => [] } })
defineEmits(['navigate'])
const formatDate = (date) => date ? new Date(date).toLocaleDateString() : ''
const getImageUrl = (url) => url ? urlConfig.getUrl(url) : ''
</script>

<style lang="scss" scoped>
.sidebar { width:300px; margin-top:2rem }
.sidebar-title { font-size:18px; font-weight:600; margin-bottom:15px; color:#333 }
.article-item { display:flex; gap:12px; padding:12px; margin-bottom:10px; background:var(--card-bg); border-radius:6px; cursor:pointer; transition:all .2s ease; box-shadow:0 1px 3px rgba(0,0,0,.1); &:hover { transform:translateY(-2px); box-shadow:0 4px 12px rgba(0,0,0,.15) } }
.article-cover { width:60px; height:60px; object-fit:cover; border-radius:4px }
.article-info { flex:1; min-width:0 }
.article-title { font-size:14px; font-weight:500; color:#333; margin-bottom:5px; overflow:hidden; text-overflow:ellipsis; white-space:nowrap }
.article-date { font-size:12px; color:#999 }
@media(max-width:768px) { .sidebar { width:100% } }
</style>
