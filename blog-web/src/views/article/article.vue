<template>
  <HeaderHome v-if="article" :articleObj="formattedArticle" />
  <div class="article-page">
    <div class="article-container">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading">正在加载文章...</div>

      <!-- 文章内容 -->
      <template v-else-if="article">
        <div class="article-main">
          <!-- 文章正文 -->
          <div class="article-content">
            <div class="article-body">
              <MdPreview :modelValue="article.articleContent" :previewTheme="previewTheme" :codeTheme="codeTheme" />
            </div>

            <!-- 文章底部信息 -->
            <div class="article-footer-info">
              <!-- 分类和标签 -->
              <div class="article-meta-tags">
                <div class="meta-item" v-if="article.category">
                  <span class="meta-label"><i class="iconfont icon-fenlei1"></i> 文章类型：</span>
                  <span class="meta-value">{{ article.category.categoryName }}</span>
                </div>
                <div class="meta-item" v-if="article.tagLists && article.tagLists.length > 0">
                  <span class="meta-label"><i class="iconfont icon-biaoqian_o"></i> 文本链接：</span>
                  <div class="tag-list">
                    <span v-for="tag in article.tagLists" :key="tag.id" class="tag-item">
                      {{ tag.tagName }}
                    </span>
                  </div>
                </div>
              </div>

              <!-- 作者信息 -->
              <div class="article-author-info" v-if="article.author">
                <div class="author-avatar">
                  <img v-if="article.author.avatar" v-img-lazy="getImageUrl(article.author.avatar)"
                    :alt="article.author.username
" />
                  <i v-else class="iconfont icon-yonghu"></i>
                </div>
                <div class="author-details">
                  <div class="author-name">{{ article.author.username
 || '匿名作者' }}</div>
                  <div class="author-bio" v-if="article.author.intro">{{ article.author.intro }}</div>
                </div>
              </div>

              <!-- 文章声明 -->
              <div class="article-declaration">
                <div class="declaration-title">
                  <i class="iconfont icon-zhuyi"></i> 文章声明
                </div>
                <div class="declaration-content">
                  <p>1. 本文章内容仅代表作者本人观点，不代表本网站立场。</p>
                  <p>2. 未经允许，禁止转载、摘编、复制或建立镜像等任何形式的使用。</p>
                  <p>3. 如有侵权嫌疑，请联系站长进行删除处理。</p>
                  <p>4. 文章发布于 {{ formatDate(article.createTime) }}，最后更新于 {{ formatDate(article.updateTime) }}</p>
                </div>
              </div>
            </div>

            <!-- 点赞 -->
            <div class="article-like">
              <div class="like-button" @click="toggleArticleLike" :class="{ 'is-liked': articleLikeStatus.isLiked }">
                <i class="iconfont" :class="articleLikeStatus.isLiked ? 'icon-icon' : 'icon-dianzan'"></i>
                <span class="like-count">{{ articleLikeStatus.likeCount }}</span>
              </div>
            </div>

            <!-- 上一篇/下一篇 -->
            <div class="article-nav-wrapper" v-if="prevArticle || nextArticle">
              <div class="article-nav">
                <div class="nav-item prev" v-if="prevArticle" @click="goToArticle(prevArticle.id)"
                  :style="{ backgroundImage: `url(${getImageUrl(prevArticle.articleCover)})` }">
                  <div class="nav-content">
                    <div class="nav-label">← 上一篇</div>
                    <div class="nav-title">{{ prevArticle.articleTitle }}</div>
                  </div>
                </div>
                <div class="nav-item next" v-if="nextArticle" @click="goToArticle(nextArticle.id)"
                  :style="{ backgroundImage: `url(${getImageUrl(nextArticle.articleCover)})` }">
                  <div class="nav-content">
                    <div class="nav-label">下一篇 →</div>
                    <div class="nav-title">{{ nextArticle.articleTitle }}</div>
                  </div>
                </div>
              </div>
            </div>


<div class="comment">
  <div class="comment-header">
<div class="total-value">评论</div>
<span class="more">发布</span>
  </div>
  <div>
    <div class="comment-input-wrapper">
      <div class="comment-input">
        <div
          ref="commentInputRef"
          class="input-inputText"
          placeholder="期待能留下你的脚印~"
          :contenteditable="true"
          @focus="isCommentFocused = true"
          @blur="handleCommentBlur"
          @input="handleCommentInput"
        ></div>
      </div>
      <!-- 聚焦后显示工具栏，且聚焦期间不会因内部点击而消失 -->
      <div v-show="isCommentFocused" class="comment-toolbar" @mousedown.prevent>
        <span class="emoji-btn" @click.stop="toggleEmojiPicker">😊</span>
        <!-- 表情面板 -->
        <div v-show="showEmojiPicker" class="emoji-picker" @mousedown.prevent>
          <div class="emoji-grid">
            <span v-for="emoji in emojiList" :key="emoji" class="emoji-item" @click="insertEmoji(emoji)">{{ emoji }}</span>
          </div>
        </div>
        <!-- 有内容时显示按钮 -->
        <template v-if="hasCommentContent">
          <button class="btn-clear" @click="clearComment">清空</button>
          <button class="btn-submit" @click="submitComment">发布</button>
        </template>
      </div>
    </div>
    <div class="comment-list"></div>
  </div>
</div>
          </div>

          <!-- 推荐文章侧边栏 -->
          <div class="sidebar" v-if="authorArticles.length > 0">
            <h3 class="sidebar-title">作者其他文章</h3>
            <div class="article-list">
              <div v-for="item in authorArticles" :key="item.id" class="article-item" @click="goToArticle(item.id)">
                <img v-if="item.articleCover" v-img-lazy="getImageUrl(item.articleCover)" class="article-cover" />
                <div class="article-info">
                  <div class="article-title">{{ item.articleTitle }}</div>
                  <div class="article-date">{{ formatDate(item.createTime) }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 上一篇/下一篇 -->

      </template>

      <!-- 文章不存在 -->
      <div v-else class="not-found">文章不存在或已被删除</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { articleApi } from '../../api/articleApi';
import { toggleLike, getLikeStatus } from '../../api/likeApi';
import { getComments, addComment, replyComment } from '../../api/commentApi';
import { MdPreview } from 'md-editor-v3';
import 'md-editor-v3/lib/preview.css';
import HeaderHome from '@/components/HeaderHome/index.vue';
import { useEditorThemeStore } from '@/stores/editorTheme.js';
import urlConfig from '@/utils/urlConfig.js';
import { ElMessage } from 'element-plus';
import {useUserStore} from '@/stores/user.js'
import CommentItem from '@/components/CommentItem.vue';
const userStore=useUserStore()
const route = useRoute();
const router = useRouter();
const article = ref(null);
const authorArticles = ref([]);
const prevArticle = ref(null);
const nextArticle = ref(null);
const loading = ref(false);
const editorThemeStore = useEditorThemeStore();

// 文章点赞状态
const articleLikeStatus = ref({
  isLiked: false,
  likeCount: 0
});

const previewTheme = computed(() => editorThemeStore.previewTheme);
const codeTheme = computed(() => editorThemeStore.codeTheme);

const formatDate = (date) => {
  if (!date) return '';
  return new Date(date).toLocaleDateString();
};

const getImageUrl = (url) => {
  if (!url) return '';
  return urlConfig.getUrl(url);
};

const formattedArticle = computed(() => {
  if (!article.value) return {};
  return {
    article_title: article.value.articleTitle,
    article_cover: getImageUrl(article.value.articleCover),
    createdAt: formatDate(article.value.createTime),
    updatedAt: formatDate(article.value.updateTime),
    categoryName: article.value.category?.categoryName || '未分类',
    tagNameList: article.value.tagLists?.map(tag => tag.tagName) || [],
    thumbsUpTimes:article.value.thumbsUpTimes,
    viewTimes:article.value.viewTimes
  };
});

const goToArticle = (id) => {
  router.push({ path: '/article', query: { id } });
  window.scrollTo(0, 0);
};

const fetchArticleDetail = async () => {
  const id = route.query.id;
  if (!id) return;

  loading.value = true;
  try {
    const response = await articleApi.getArticleDetail(id);

    // 检查响应状态
    if (response?.code !== 200) {
      throw new Error(response?.message || '获取文章详情失败');
    }

    const data = response.data;

    // 设置数据
    article.value = data.article;
    authorArticles.value = data.authorArticles || [];
    prevArticle.value = data.prevArticle;
    nextArticle.value = data.nextArticle;
  } catch (error) {
    console.error('获取文章详情失败:', error);
    article.value = null;
  } finally {
    loading.value = false;
  }
};
const text=ref('')
// 评论相关函数
const commentContent = ref('');
const replyContent = ref('');
const replyingTo = ref(null);
const comments = ref([]);

// 评论输入框相关
const commentInputRef = ref(null);
const isCommentFocused = ref(false);
const showEmojiPicker = ref(false);
const hasCommentContent = computed(() => {
  return commentContent.value.trim().length > 0;
});

const emojiList = [
  '😀','😃','😄','😁','😅','😂','🤣','😊','🥰','😍',
  '🤔','😎','🥳','😢','😭','😡','👍','👎','❤️','💔',
  '🎉','🔥','✨','🌟','💯','🙏','👏','🤝','💪','👀'
];
console.log("用户",userStore.userInfo);

// 模拟用户信息，实际应该从store获取
const userInfo = ref({
  id: 1,
  name: '访客',
  avatar: 'http://mrzym.top/online/9bb507f4bd065759a3d093d04.webp'
});

// 获取评论列表
const fetchComments = async () => {
  if (!article.value?.id) return;

  try {
    const response = await getComments(article.value.id);
    if (response?.code === 200) {
      comments.value = response.data || [];
    }
  } catch (error) {
    console.error('获取评论失败:', error);
  }
};

// 发表评论
const submitComment = async () => {
  if (!commentContent.value.trim() || !article.value?.id) return;

  const comment = {
    parentId: null,
    type: 1,
    forId: article.value.id,
    fromId: userInfo.value.id,
    fromName: userInfo.value.name,
    fromAvatar: userInfo.value.avatar,
    toId: null,
    toName: null,
    toAvatar: null,
    content: commentContent.value,
    thumbsUp: 0
  };
console.log(comment,"发布")
  // try {
  //   const response = await addComment(comment);
  //   if (response?.code === 200) {
  //     comments.value.unshift(response.data);
  //     commentContent.value = '';
  //     ElMessage.success('评论发表成功');
  //   }
  // } catch (error) {
  //   console.error('发表评论失败:', error);
  //   ElMessage.error('发表评论失败');
  // }
};

// 评论输入框失焦（工具栏已用 @mousedown.prevent 阻止了内部点击触发 blur）
const handleCommentBlur = () => {
  isCommentFocused.value = false;
  showEmojiPicker.value = false;
};

const handleCommentInput = () => {
  // 直接读取元素文本内容，支持所有输入方式（打字/粘贴/删减）
  commentContent.value = commentInputRef.value?.innerText?.trim() || '';
  console.log(commentInputRef.value);

};

// 表情面板
const toggleEmojiPicker = () => {
  showEmojiPicker.value = !showEmojiPicker.value;
};

const insertEmoji = (emoji) => {
  const el = commentInputRef.value;
  if (!el) return;

  if (window.getSelection) {
    console.log("选择",window.getSelection());

    const selection = window.getSelection();
    if (!selection.rangeCount) return;
    selection.deleteFromDocument();
    const range = selection.getRangeAt(0);
    console.log("range", range);

    range.insertNode(document.createTextNode(emoji));
    selection.collapseToEnd();
  } else {
    console.log("我不能触发");

    el.innerText += emoji;
  }
  showEmojiPicker.value = false;
  el.focus();
};

const clearComment = () => {
  if (commentInputRef.value) {
    commentInputRef.value.innerText = '';
  }
};

// 处理回复事件（来自递归组件）
const handleReply = (replyData) => {
  if (typeof replyData === 'number') {
    // 如果是数字，表示点击回复按钮
    replyingTo.value = replyData;
    replyContent.value = '';
  } else {
    // 如果是对象，表示提交回复
    submitReply(replyData);
  }
};

// 提交回复
const submitReply = async (replyData) => {
  if (!replyContent.value.trim() && !replyData.content) return;

  const reply = {
    parentId: replyData.parentId,
    type: 1,
    forId: article.value.id,
    fromId: userInfo.value.id,
    fromName: userInfo.value.name,
    fromAvatar: userInfo.value.avatar,
    toId: replyData.toId,
    toName: replyData.toName,
    toAvatar: replyData.toAvatar,
    content: replyContent.value || replyData.content,
    thumbsUp: 0
  };

  try {
    const response = await replyComment(reply);
    if (response?.code === 200) {
      // 刷新评论列表
      await fetchComments();
      replyingTo.value = null;
      replyContent.value = '';
      ElMessage.success('回复发表成功');
    }
  } catch (error) {
    console.error('回复失败:', error);
    ElMessage.error('回复发表失败');
  }
};

// 取消回复（从递归组件调用）
const cancelReply = () => {
  replyingTo.value = null;
  replyContent.value = '';
};

// 点赞评论
const likeComment = async (comment) => {
  try {
    const userId = userInfo.value.id; // 从用户信息获取
    const response = await toggleLike(4, comment.id, userId); // type=4 表示评论

    if (response?.code === 200) {
      comment.thumbsUp = response.data.likeCount;
      comment.isLike = response.data.isLiked;
      ElMessage.success(response.data.isLiked ? '点赞成功' : '取消点赞成功');
    }
  } catch (error) {
    console.error('点赞失败:', error);
    ElMessage.error('操作失败');
  }
};

// 文章点赞
const toggleArticleLike = async () => {
  try {
    const userId = userInfo.value.id;
    const articleId = article.value.id;

    const response = await toggleLike(1, articleId, userId); // type=1 表示文章

    if (response?.code === 200) {
      articleLikeStatus.value.isLiked = response.data.isLiked;
      articleLikeStatus.value.likeCount = response.data.likeCount;
      ElMessage.success(response.data.isLiked ? '点赞成功' : '取消点赞成功');
    }
  } catch (error) {
    console.error('文章点赞失败:', error);
    ElMessage.error('操作失败');
  }
};

// 获取文章点赞状态
const fetchArticleLikeStatus = async () => {
  if (!article.value?.id) return;

  try {
    const userId = userInfo.value.id;
    const response = await getLikeStatus(1, article.value.id, userId);

    if (response?.code === 200) {
      articleLikeStatus.value.isLiked = response.data.isLiked;
      articleLikeStatus.value.likeCount = response.data.likeCount;
    }
  } catch (error) {
    console.error('获取文章点赞状态失败:', error);
  }
};
//新增文章访问量
const addAricleView=async ()=>{
  await articleApi.addArticleView(route.query.id)
}
watch(() => route.query.id, () => {
  fetchArticleDetail().then(() => {
    fetchComments();
    fetchArticleLikeStatus();
  });
  addAricleView()
});

onMounted(() => {
  fetchArticleDetail().then(() => {
    fetchComments();
    fetchArticleLikeStatus();
  });
  addAricleView()
});
</script>
<!-- .input-inputText[data-placeholder]:empty:before {
  content: attr(data-placeholder);
  color: #999;
  pointer-events: none;
} -->
<style lang="scss" scoped>
.input-inputText{
      background-color: rgba(255, 255, 255, .5);
    border-radius: 8px;
    padding: 12px;
    box-sizing: border-box;
    color: #4b4948;
    font-size: 1.2rem;
    font-weight: 700;
    transition: all .3s;
    word-break: break-all;
    box-shadow: 0 3px 6px 3px #07111b0f;
     /* 固定行和列，不可调整大小 */
     width: 100%;

    min-height: 90px;
     resize: none;
     line-height: 30px;
  &:focus{
    outline: none;
  }
  &[placeholder]:empty::before{
    content: attr(placeholder);
    color: #999;
    pointer-events: none;
  }


}

/* 评论输入框容器 */
.comment-input-wrapper {
  position: relative;
}

/* 工具栏：表情 + 按钮 */
.comment-toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 8px;
  padding-left: 4px;
}

.emoji-btn {
  font-size: 22px;
  cursor: pointer;
  user-select: none;
  transition: transform .2s;
  &:hover { transform: scale(1.2); }
}

.emoji-picker {
  position: absolute;
  bottom: 100%;
  left: 4px;
  margin-bottom: 8px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 4px 16px rgba(0,0,0,.15);
  padding: 12px;
  z-index: 100;
}

.emoji-grid {
  display: grid;
  grid-template-columns: repeat(10, 1fr);
  gap: 4px;
}

.emoji-item {
  width: 32px; height: 32px;
  display: flex; align-items: center; justify-content: center;
  font-size: 20px;
  cursor: pointer;
  border-radius: 6px;
  &:hover { background: #f0f0f0; }
}

/* 清空/发布按钮 */
.btn-clear,
.btn-submit {
  padding: 5px 18px;
  border: none;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
  transition: all .25s;
  margin-left: auto;
}
.btn-clear {
  color: #ff69b4;
  background: rgba(255,105,180,.1);
  &:hover { background: rgba(255,105,180,.2); }
}
.btn-submit {
  color: #409eff;
  background: rgba(64,158,255,.1);
  &:hover { background: rgba(64,158,255,.25); }
}

.article-page {
  width: 100%;
}

.article-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.article-main {
  display: flex;
  gap: 30px;
}
.comment{
  padding-top: 20px;
}
.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.comment-tab {
  padding-left: 10px;
}

.article-content {
  flex: 1;
  background-color: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-top: 2rem;
}

.article-body {
  line-height: 1.8;
  color: #444;
  margin-bottom: 30px;
}

/* 文章底部信息 */
.article-footer-info {
  margin: 40px 0;
  padding: 30px;
  background: #f8f9fa;
  border-radius: 8px;
  border-left: 4px solid #409eff;
}

/* 分类和标签 */
.article-meta-tags {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e8e8e8;
}

.meta-item {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  flex-wrap: wrap;
  gap: 10px;
}

.meta-label {
  font-size: 14px;
  color: #666;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 5px;
}

.meta-value {
  font-size: 14px;
  color: #333;
  font-weight: 600;
  background: #e3f2fd;
  padding: 4px 12px;
  border-radius: 16px;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-item {
  font-size: 13px;
  color: #409eff;
  background: rgba(64, 158, 255, 0.1);
  padding: 4px 12px;
  border-radius: 16px;
  border: 1px solid rgba(64, 158, 255, 0.3);
  transition: all 0.2s ease;
}

.tag-item:hover {
  background: rgba(64, 158, 255, 0.2);
  transform: translateY(-1px);
}

/* 作者信息 */
.article-author-info {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
  padding: 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.author-avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f0f0;
}

.author-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.author-avatar i {
  font-size: 24px;
  color: #999;
}

.author-details {
  flex: 1;
}

.author-name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.author-bio {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 文章点赞 */
.article-like-section {
  text-align: center;
  margin: 30px 0;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.like-btn {
  background: white;
  border: 2px solid #409eff;
  color: #409eff;
  padding: 12px 30px;
  border-radius: 25px;
  cursor: pointer;
  font-size: 16px;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s ease;
}

.like-btn:hover {
  background: #409eff;
  color: white;
  transform: translateY(-2px);
}

.like-btn.is-liked {
  background: #409eff;
  color: white;
}

.like-btn i {
  font-size: 20px;
}

/* 文章声明 */
.article-declaration {
  background: #fff3e0;
  border: 1px solid #ffe0b2;
  border-radius: 8px;
  padding: 20px;
}

.declaration-title {
  font-size: 16px;
  font-weight: 600;
  color: #e65100;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.declaration-content {
  font-size: 13px;
  color: #666;
  line-height: 1.6;
}

.declaration-content p {
  margin-bottom: 8px;
}

.declaration-content p:last-child {
  margin-bottom: 0;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed #ffe0b2;
  color: #999;
}

/* 文章评论 */
.article-comments {
  margin-top: 40px;
  padding: 30px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.comments-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e8e8e8;
}

.comments-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.comments-count {
  font-size: 14px;
  color: #999;
  background: #f5f5f5;
  padding: 4px 12px;
  border-radius: 16px;
}

/* 评论表单 */
.comment-form {
  margin-bottom: 40px;
}

.form-header {
  display: flex;
  gap: 15px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f0f0;
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-avatar i {
  font-size: 20px;
  color: #999;
}

.form-content {
  flex: 1;
}

.comment-input {
  width: 100%;
  padding: 12px;
  border: 1px solid #e8e8e8;
  border-radius: 6px;
  resize: vertical;
  font-size: 14px;
  font-family: inherit;
  transition: all 0.3s ease;
}

.comment-input:focus {
  outline: none;
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.1);
}

.form-actions {
  margin-top: 10px;
  text-align: right;
}

.submit-btn {
  background: #409eff;
  color: white;
  border: none;
  padding: 8px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
}

.submit-btn:hover:not(:disabled) {
  background: #66b1ff;
}

.submit-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

/* 评论列表 */
.comments-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.comment-main {
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.comment-main:hover {
  background: #f0f2f5;
}

.reply-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-left: 60px;
}

.comment-item.is-reply {
  background: #fff;
  border-left: 3px solid #409eff;
  padding: 15px;
  border-radius: 6px;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.comment-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e8e8e8;
}

.comment-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.comment-avatar i {
  font-size: 18px;
  color: #999;
}

.comment-meta {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.comment-author {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  display: flex;
  align-items: center;
  gap: 6px;
}

.author-badge {
  font-size: 11px;
  color: #fff;
  background: #409eff;
  padding: 2px 6px;
  border-radius: 10px;
  font-weight: 500;
}

.comment-time {
  font-size: 12px;
  color: #999;
}

.comment-location {
  font-size: 12px;
  color: #999;
  display: flex;
  align-items: center;
  gap: 4px;
}

.comment-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  background: none;
  border: none;
  color: #999;
  cursor: pointer;
  font-size: 13px;
  padding: 4px 8px;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.action-btn:hover {
  color: #409eff;
  background: rgba(64, 158, 255, 0.1);
}

.like-btn.is-liked {
  color: #409eff;
}

.comment-content {
  margin-left: 48px;
}

.reply-info {
  font-size: 12px;
  color: #409eff;
  margin-bottom: 4px;
  font-weight: 500;
}

.comment-text {
  font-size: 14px;
  color: #444;
  line-height: 1.6;
  word-wrap: break-word;
}

/* 回复表单 */
.reply-form {
  margin-left: 48px;
  margin-top: 15px;
  padding: 15px;
  background: white;
  border-radius: 6px;
  border: 1px solid #e8e8e8;
}

.reply-input-wrapper {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.reply-input {
  width: 100%;
  padding: 10px;
  border: 1px solid #e8e8e8;
  border-radius: 6px;
  resize: vertical;
  font-size: 13px;
  font-family: inherit;
  transition: all 0.3s ease;
}

.reply-input:focus {
  outline: none;
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.1);
}

.reply-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.cancel-btn {
  background: #f5f5f5;
  color: #666;
  border: none;
  padding: 6px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.3s ease;
}

.cancel-btn:hover {
  background: #e8e8e8;
}

/* 无评论 */
.no-comments {
  text-align: center;
  padding: 60px 20px;
  color: #999;
}

.no-comments i {
  font-size: 48px;
  color: #e8e8e8;
  margin-bottom: 20px;
}

.no-comments p {
  font-size: 14px;
}

/* 侧边栏 */
.sidebar {
  width: 300px;
  margin-top: 2rem;
}

.sidebar-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 15px;
  color: #333;
}

.article-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  margin-bottom: 10px;
  background: white;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.article-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.article-cover {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 4px;
}

.article-info {
  flex: 1;
  min-width: 0;
}

.article-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 5px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.article-date {
  font-size: 12px;
  color: #999;
}

/* 文章评论 */
.article-comments {
  margin-top: 40px;
  padding: 30px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.comments-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e8e8e8;
}

.comments-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.comments-count {
  font-size: 14px;
  color: #999;
  background: #f5f5f5;
  padding: 4px 12px;
  border-radius: 16px;
}

/* 评论表单 */
.comment-form {
  margin-bottom: 40px;
}

.form-header {
  display: flex;
  gap: 15px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f0f0;
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-avatar i {
  font-size: 20px;
  color: #999;
}

.form-content {
  flex: 1;
}

.comment-input {
  width: 100%;
  padding: 12px;
  border: 1px solid #e8e8e8;
  border-radius: 6px;
  resize: vertical;
  font-size: 14px;
  font-family: inherit;
  transition: all 0.3s ease;
}

.comment-input:focus {
  outline: none;
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.1);
}

.form-actions {
  margin-top: 10px;
  text-align: right;
}

/* 评论列表 */
.comments-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.comment-item:hover {
  background: #f0f2f5;
}

.comment-item.is-reply {
  margin-left: 60px;
  background: #fff;
  border-left: 3px solid #409eff;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.comment-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e8e8e8;
}

.comment-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.comment-avatar i {
  font-size: 18px;
  color: #999;
}

.comment-meta {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.comment-author {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  display: flex;
  align-items: center;
  gap: 6px;
}

.author-badge {
  font-size: 11px;
  color: #fff;
  background: #409eff;
  padding: 2px 6px;
  border-radius: 10px;
  font-weight: 500;
}

.comment-time {
  font-size: 12px;
  color: #999;
}

.comment-location {
  font-size: 12px;
  color: #999;
  display: flex;
  align-items: center;
  gap: 4px;
}

.comment-actions {
  display: flex;
  gap: 8px;
}

.comment-content {
  margin-left: 48px;
}

.reply-info {
  font-size: 12px;
  color: #409eff;
  margin-bottom: 4px;
  font-weight: 500;
}

.comment-text {
  font-size: 14px;
  color: #444;
  line-height: 1.6;
  word-wrap: break-word;
}

/* 回复表单 */
.reply-form {
  margin-left: 48px;
  margin-top: 15px;
  padding: 15px;
  background: white;
  border-radius: 6px;
  border: 1px solid #e8e8e8;
}

.reply-input-wrapper {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.reply-input {
  width: 100%;
  padding: 10px;
  border: 1px solid #e8e8e8;
  border-radius: 6px;
  resize: vertical;
  font-size: 13px;
  font-family: inherit;
  transition: all 0.3s ease;
}

.reply-input:focus {
  outline: none;
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.1);
}

.reply-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

/* 无评论 */
.no-comments {
  text-align: center;
  padding: 60px 20px;
  color: #999;
}

.no-comments i {
  font-size: 48px;
  color: #e8e8e8;
  margin-bottom: 20px;
}

.no-comments p {
  font-size: 14px;
}

.is-liked {
  color: #409eff !important;
}

.is-liked i {
  color: #409eff;
}

/* 上一篇/下一篇 */
.article-nav-wrapper {
  margin-top: 30px;
}

.article-nav {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  height: 140px;
}

.nav-item {
  flex: 1;
  cursor: pointer;
  transition: all 0.3s ease;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  position: relative;
  overflow: hidden;
}

.nav-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.4);
  transition: background 0.3s ease;
  z-index: 1;
}

.nav-item:hover::before {
  background: rgba(0, 0, 0, 0.6);
}

.nav-content {
  position: relative;
  z-index: 2;
  height: 100%;
  padding: 30px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.nav-item.prev .nav-content {
  align-items: flex-start;
  text-align: left;
}

.nav-item.next .nav-content {
  align-items: flex-end;
  text-align: right;
}

.nav-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.85);
  margin-bottom: 8px;
  text-transform: uppercase;
  letter-spacing: 1px;
  font-weight: 500;
}

.nav-title {
  font-size: 16px;
  font-weight: 600;
  color: white;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  max-width: 90%;
}

.loading {
  text-align: center;
  padding: 40px;
  font-size: 1.2rem;
  color: #666;
}

.not-found {
  text-align: center;
  padding: 40px;
  font-size: 1.2rem;
  color: #999;
}

@media (max-width: 768px) {
  .article-main {
    flex-direction: column;
  }

  .sidebar {
    width: 100%;
  }

  .article-nav-wrapper {
    padding: 0 20px;
  }

  .article-nav {
    flex-direction: column;
    height: auto;
    gap: 15px;
  }

  .nav-item {
    height: 100px;
  }

  .nav-content {
    padding: 20px;
  }

  .nav-title {
    font-size: 14px;
  }

  /* 文章底部信息响应式 */
  .article-footer-info {
    margin: 20px 0;
    padding: 20px 15px;
  }

  .article-author-info {
    flex-direction: column;
    text-align: center;
    gap: 15px;
  }

  .author-avatar {
    margin: 0 auto;
  }

  .meta-item {
    flex-direction: column;
    align-items: flex-start;
  }
}
.article-like{

  text-align: center;

  .icon-dianzan{
        font-size:25px;
        display: inline-block;
          transition:all 0.3s ease-in-out;
        &:hover{

          transform: scale(1.3);
        }
  }
  i,span{

    cursor: pointer;
  }
span{
      font-size:20px;
  padding-left: 15px;
}

}
</style>