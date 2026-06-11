import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { articleApi } from '@/api/articleApi'
import { toggleLike, getLikeStatus } from '@/api/likeApi'
import urlConfig from '@/utils/urlConfig'
import { ElMessage } from 'element-plus'

export function useArticle() {
  const route = useRoute()
  const router = useRouter()

  const article = ref(null)
  const authorArticles = ref([])
  const prevArticle = ref(null)
  const nextArticle = ref(null)
  const loading = ref(false)
  const articleLikeStatus = ref({ isLiked: false, likeCount: 0 })

  const formatDate = (date) => date ? new Date(date).toLocaleDateString() : ''
  const getImageUrl = (url) => url ? urlConfig.getUrl(url) : ''
  const goToArticle = (id) => { router.push({ path: '/article', query: { id } }); window.scrollTo(0, 0) }

  const formattedArticle = computed(() => {
    if (!article.value) return {}
    return {
      article_title: article.value.articleTitle,
      article_cover: getImageUrl(article.value.articleCover),
      createdAt: formatDate(article.value.createTime),
      updatedAt: formatDate(article.value.updateTime),
      categoryName: article.value.category?.categoryName || '未分类',
      tagNameList: article.value.tagLists?.map(t => t.tagName) || [],
      thumbsUpTimes: article.value.thumbsUpTimes,
      viewTimes: article.value.viewTimes
    }
  })

  const fetchArticleDetail = async () => {
    const id = route.query.id
    if (!id) return
    loading.value = true
    try {
      const res = await articleApi.getArticleDetail(id)
      if (res?.code !== 200) throw new Error(res?.message || '获取失败')
      article.value = res.data.article
      authorArticles.value = res.data.authorArticles || []
      prevArticle.value = res.data.prevArticle
      nextArticle.value = res.data.nextArticle
    } catch (e) {
      article.value = null
    } finally {
      loading.value = false
    }
  }

  const addArticleView = () => articleApi.addArticleView(route.query.id)

  const toggleArticleLike = async (userId) => {
    try {
      const res = await toggleLike(1, article.value.id, userId)
      if (res?.code === 200) {
        articleLikeStatus.value = { isLiked: res.data.isLiked, likeCount: res.data.likeCount }
        ElMessage.success(res.data.isLiked ? '点赞成功' : '取消点赞成功')
      }
    } catch { ElMessage.error('操作失败') }
  }

  const fetchArticleLikeStatus = async (userId) => {
    if (!article.value?.id) return
    try {
      const res = await getLikeStatus(1, article.value.id, userId)
      if (res?.code === 200) articleLikeStatus.value = { isLiked: res.data.isLiked, likeCount: res.data.likeCount }
    } catch { /* silent */ }
  }

  // 初始化
  onMounted(() => { fetchArticleDetail(); addArticleView() })
  watch(() => route.query.id, () => { fetchArticleDetail(); addArticleView() })

  return {
    article, authorArticles, prevArticle, nextArticle, loading,
    articleLikeStatus, formattedArticle,
    formatDate, getImageUrl, goToArticle,
    fetchArticleDetail, fetchArticleLikeStatus, toggleArticleLike
  }
}
