<template>
  <div class="article-footer-info">
    <div class="article-meta-tags">
      <div class="meta-item" v-if="article?.category">
        <span class="meta-label"><i class="iconfont icon-fenlei1"></i> 文章类型：</span>
        <span class="meta-value">{{ article.category.categoryName }}</span>
      </div>
      <div class="meta-item" v-if="article?.tagLists && article.tagLists.length > 0">
        <span class="meta-label"><i class="iconfont icon-biaoqian_o"></i> 文本链接：</span>
        <div class="tag-list">
          <span v-for="tag in article.tagLists" :key="tag.id" class="tag-item">{{ tag.tagName }}</span>
        </div>
      </div>
    </div>

    <div class="article-author-info" v-if="article?.author">
      <div class="author-avatar">
        <img v-if="article.author.avatar" v-img-lazy="getImageUrl(article.author.avatar)" :alt="article.author.username" />
        <i v-else class="iconfont icon-yonghu"></i>
      </div>
      <div class="author-details">
        <div class="author-name">{{ article.author.username || '匿名作者' }}</div>
        <div class="author-bio" v-if="article.author.intro">{{ article.author.intro }}</div>
      </div>
    </div>

    <div class="article-declaration">
      <div class="declaration-title"><i class="iconfont icon-zhuyi"></i> 文章声明</div>
      <div class="declaration-content">
        <p>1. 本文章内容仅代表作者本人观点，不代表本网站立场。</p>
        <p>2. 未经允许，禁止转载、摘编、复制或建立镜像等任何形式的使用。</p>
        <p>3. 如有侵权嫌疑，请联系站长进行删除处理。</p>
        <p>4. 文章发布于 {{ formatDate(article?.createTime) }}，最后更新于 {{ formatDate(article?.updateTime) }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import urlConfig from '@/utils/urlConfig'

defineProps({ article: { type: Object, default: null } })

const formatDate = (date) => date ? new Date(date).toLocaleDateString() : ''
const getImageUrl = (url) => url ? urlConfig.getUrl(url) : ''
</script>

<style lang="scss" scoped>
.article-footer-info { margin:40px 0; padding:30px; background: var(--card-bg, #f8f9fa); border-radius:8px; border-left:4px solid var(--card-bg, #409eff) }
.article-meta-tags { margin-bottom:30px; padding-bottom:20px; border-bottom:1px solid var(--card-bg, #e8e8e8) }
.meta-item { display:flex; align-items:center; margin-bottom:15px; flex-wrap:wrap; gap:10px }
.meta-label { font-size:14px; color: var(--meta-color, #666); font-weight:500; display:flex; align-items:center; gap:5px }
.meta-value { font-size:14px; color: var(--font-color, #333); font-weight:600; background: rgba(64,158,255,.1); padding:4px 12px; border-radius:16px }
.tag-list { display:flex; flex-wrap:wrap; gap:8px }
.tag-item { font-size:13px; color: var(--primary, #409eff); background: rgba(64,158,255,.1); padding:4px 12px; border-radius:16px; border:1px solid rgba(64,158,255,.3); transition:all .2s ease; &:hover { background:rgba(64,158,255,.2); transform:translateY(-1px) } }
.article-author-info { display:flex; align-items:center; gap:20px; margin-bottom:30px; padding:20px; background: var(--card-bg, #fff); border-radius:8px; box-shadow: var(--card-box-shadow, 0 2px 8px rgba(0,0,0,.05)) }
.author-avatar { width:60px; height:60px; border-radius:50%; overflow:hidden; flex-shrink:0; display:flex; align-items:center; justify-content:center; background: var(--card-bg, #f0f0f0); img { width:100%; height:100%; object-fit:cover }; i { font-size:24px; color:var(--meta-color, #999) } }
.author-details { flex:1 }
.author-name { font-size:18px; font-weight:600; color: var(--font-color, #333); margin-bottom:8px }
.author-bio { font-size:14px; color: var(--meta-color, #666); line-height:1.5; display:-webkit-box; -webkit-line-clamp:2; -webkit-box-orient:vertical; overflow:hidden }
.article-declaration { background:#fff3e0; border:1px solid #ffe0b2; border-radius:8px; padding:20px }
.declaration-title { font-size:16px; font-weight:600; color:#e65100; margin-bottom:15px; display:flex; align-items:center; gap:8px }
.declaration-content { font-size:13px; color: var(--meta-color, #666); line-height:1.6; p { margin-bottom:8px; &:last-child { margin-bottom:0; margin-top:10px; padding-top:10px; border-top:1px dashed #ffe0b2; color:var(--comment-grey, #999) } } }
@media(max-width:768px) { .article-footer-info { margin:20px 0; padding:20px 15px } .article-author-info { flex-direction:column; text-align:center; gap:15px } .author-avatar { margin:0 auto } .meta-item { flex-direction:column; align-items:flex-start } }
</style>
