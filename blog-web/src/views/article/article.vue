<template>
  <HeaderHome v-if="article" :articleObj="formattedArticle" />
  <div class="article-page">
    <div class="article-container">
      <div v-if="loading" class="loading">正在加载文章...</div>

      <template v-else-if="article">
        <div class="article-main">
          <div class="article-content">
            <!-- 正文 -->
            <div class="article-body">
              <MdPreview :modelValue="article.articleContent" :previewTheme="previewTheme" :codeTheme="codeTheme" />
            </div>

            <!-- 底部信息 -->
            <ArticleMeta :article="article" />

            <!-- 点赞 -->
            <div class="article-like">
              <div class="like-button" @click="toggleArticleLike(userInfo.id)" :class="{ 'is-liked': articleLikeStatus.isLiked }">
                <i class="iconfont" :class="articleLikeStatus.isLiked ? 'icon-icon' : 'icon-dianzan'"></i>
                <span class="like-count">{{ articleLikeStatus.likeCount }}</span>
              </div>
            </div>

            <!-- 上一篇/下一篇 -->
            <ArticleNav :prev="prevArticle" :next="nextArticle" @navigate="goToArticle" />

            <!-- 评论区 -->
            <div class="comment-section">
              <div class="comment-section-header">
                <span class="comment-title">评论</span>
                <span class="comment-count" v-if="comments.length">{{ comments.length }} 条</span>
              </div>

              <CommentInput v-if="isLogin" ref="commentInputRef" :user-avatar="avatarUrl" :user-name="userInfo.name" @submit="onCommentSubmit" />
              <div v-else class="comment-login-tip" @click="doLogin"><svg class="login-tip-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg> 请先 <a>登录</a> 后再发表评论</div>

              <div class="comment-list" v-if="comments.length > 0" v-loading="loadingComments">
                <CommentItem
                  v-for="c in comments" :key="c.id" :comment="c" :author-id="commentAuthorId"
                  @reply="r => handleReply(r, article.id)" @like="handleCommentLike"
                />
              </div>
              <div class="comment-empty" v-else>
                <p>暂无评论，快来发表第一条评论吧</p>
              </div>
            </div>
          </div>

          <!-- 侧边栏 -->
          <ArticleSidebar :articles="authorArticles" @navigate="goToArticle" />
        </div>
      </template>

      <div v-else class="not-found">文章不存在或已被删除</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/preview.css'
import HeaderHome from '@/components/HeaderHome/index.vue'
import CommentItem from '@/components/CommentItem.vue'
import CommentInput from '@/components/comment/CommentInput.vue'
import ArticleMeta from './components/ArticleMeta.vue'
import ArticleNav from './components/ArticleNav.vue'
import ArticleSidebar from './components/ArticleSidebar.vue'
import { useEditorThemeStore } from '@/stores/editorTheme'
import { useUserStore } from '@/stores/user'
import { useArticle } from '@/composables/useArticle'
import { useComment } from '@/composables/useComment'

const userStore = useUserStore()
const isLogin = computed(() => userStore.isLogin)
const doLogin = () => userStore.openLoginDialog()

const editorThemeStore = useEditorThemeStore()
const previewTheme = computed(() => editorThemeStore.previewTheme)
const codeTheme = computed(() => editorThemeStore.codeTheme)

const { article, authorArticles, prevArticle, nextArticle, loading, articleLikeStatus, formattedArticle, goToArticle, fetchArticleLikeStatus, toggleArticleLike } = useArticle()
const { comments, commentContent, userInfo, loadingComments, fetchComments, submitComment, handleReply, handleCommentLike } = useComment()
const commentAuthorId = computed(() => article.value?.authorId ?? null)
const avatarUrl = computed(() => {
  const a = userInfo.value?.avatar
  if (!a) return ''
  if (a.startsWith('http')) return a
  return (import.meta.env.VITE_MINIO_URL || '') + a
})

// 文章加载完成后初始化评论和点赞
const commentInputRef = ref(null)
watch(article, (val) => {
  if (val?.id) {
    fetchComments(val.id)
    fetchArticleLikeStatus(userInfo.value.id)
  }
})

const onCommentSubmit = async (content) => {
  commentContent.value = content
  const ok = await submitComment(article.value?.id)
  if (ok) commentInputRef.value?.clear()
}
</script>

<style lang="scss" scoped>
.article-page { width:100% }
.article-container { max-width:1200px; margin:0 auto; padding:20px }
.article-main { display:flex; gap:30px }
.article-content { flex:1; background-color:var(--card-bg); padding:30px; border-radius:8px; box-shadow:0 2px 12px 0 rgba(0,0,0,.1); margin-top:2rem }
.article-body { line-height:1.8; color:#444; margin-bottom:30px }
.comment-section { margin-top:30px; padding-top:20px; border-top:1px solid #e8e8e8 }
.comment-section-header { display:flex; justify-content:space-between; align-items:center; margin-bottom:20px }
.comment-title { font-size:18px; font-weight:600; color:#333 }
.comment-count { font-size:13px; color:#999; background:#f5f5f5; padding:2px 10px; border-radius:12px }
.comment-list { margin-top:20px; display:flex; flex-direction:column; gap:16px }
.comment-empty { margin-top:30px; text-align:center; padding:40px; color:#999; font-size:14px; p { margin:0 } }
.comment-login-tip { text-align:center; padding:16px; color:var(--el-text-color-secondary); font-size:14px; .login-tip-icon { vertical-align:middle; margin-right:4px; color:var(--meta-color); } a { color:#409eff; cursor:pointer; &:hover{text-decoration:underline} } }
.article-like { text-align:center;
  .icon-dianzan { font-size:25px; display:inline-block; transition:all .3s ease-in-out; &:hover { transform:scale(1.3) } }
  i,span { cursor:pointer }
  span { font-size:20px; padding-left:15px }
}
.is-liked { color:#409eff!important; i { color:#409eff } }
.loading { text-align:center; padding:40px; font-size:1.2rem; color:#666 }
.not-found { text-align:center; padding:40px; font-size:1.2rem; color:#999 }
@media(max-width:768px) { .article-main { flex-direction:column } }
</style>
