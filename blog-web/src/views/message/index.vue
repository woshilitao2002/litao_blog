<template>
  <div class="msg-wall">
    <!-- 页面标题 -->
    <div class="mw-header">
      <h2 class="mw-title">留言板</h2>
      <p class="mw-sub">已有 {{ messages.length }} 条留言</p>
    </div>

    <!-- 留言卡片瀑布流 -->
    <div class="mw-grid">
      <div v-for="m in messages" :key="m.id" class="mw-card"
        :style="{
          background: m.bgColor || '#f8f9fa',
          color: m.color || '#333',
          fontSize: (m.fontSize || 14) + 'px',
          fontWeight: m.fontWeight || 400,
        }"
      >
        <!-- 头像行 -->
        <div class="mc-top">
          <img v-if="m.avatar" :src="getAvatar(m.avatar)" class="mc-avatar" />
          <span v-else class="mc-avatar-null">{{ (m.nickName || '?')[0] }}</span>
          <span class="mc-nick">{{ m.nickName }}</span>
          <span v-if="m.tag" class="mc-tag">{{ m.tag }}</span>
        </div>
        <!-- 内容 -->
        <div class="mc-body">{{ m.message }}</div>
        <!-- 底部 -->
        <div class="mc-foot">
          <span class="mc-time">{{ fmtTime(m.createdAt) }}</span>
          <span class="mc-like" @click="doLike(m)">
            <i class="iconfont icon-dianzan" :style="{ color: m._liked ? '#e74c3c' : '' }"></i>
            {{ m.likeTimes || 0 }}
          </span>
        </div>
      </div>
    </div>

    <!-- 空态 -->
    <div v-if="!loading && messages.length === 0" class="mw-empty">暂无留言，快来留下脚印吧~</div>

    <!-- 底部发表区 -->
    <div class="mw-form">
      <div class="mw-form-row">
        <input v-model="nickName" class="mwi-nick" placeholder="昵称" maxlength="20" />
        <select v-model="tag" class="mwi-tag">
          <option value="">无标签</option>
          <option v-for="t in tags" :key="t" :value="t">{{ t }}</option>
        </select>
        <div v-for="c in cardColors" :key="c" class="mwi-color" :class="{ active: bgColor === c }"
          :style="{ background: c }" @click="bgColor = c">
        </div>
      </div>
      <div class="mw-form-row">
        <textarea v-model="content" class="mwi-text" placeholder="说点什么..." maxlength="200" rows="3" @keyup.enter.exact.prevent="submit"></textarea>
      </div>
      <div class="mw-form-row mw-form-end">
        <span class="mwi-tip">支持 Markdown，Ctrl+Enter 发送</span>
        <button class="mwi-send" :disabled="submitting" @click="submit">
          {{ submitting ? '提交中...' : '发布留言' }}
        </button>
      </div>
    </div>

    <!-- 加载更多 -->
    <div v-if="hasMore" class="mw-more" @click="loadMore">加载更多</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import http from '@/utils/api'
import { ElMessage } from 'element-plus'

const nickName = ref('')
const content = ref('')
const tag = ref('')
const bgColor = ref('transparent')
const submitting = ref(false)
const loading = ref(false)
const messages = ref([])
const page = ref(1)
const hasMore = ref(true)

const tags = ['赞不绝口', '火钳刘明', '顶一下', '好文推荐', '大佬带带', '学到了', '感谢分享', '马克一下']
const cardColors = ['transparent', '#fff5f5', '#fffbe6', '#f0fff4', '#e6f7ff', '#f9f0ff', '#fff0f6', '#f6ffed']
const colorMap = { '#fff5f5': '#e03e3e', '#fffbe6': '#333', '#f0fff4': '#00a870', '#e6f7ff': '#1677ff', '#f9f0ff': '#722ed1', '#fff0f6': '#eb2f96', '#f6ffed': '#52c41a' }

const getAvatar = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return (import.meta.env.VITE_MINIO_URL || '') + url
}

const fmtTime = (t) => {
  if (!t) return ''
  const d = new Date(t)
  const now = new Date()
  const diff = now - d
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  return d.toLocaleDateString()
}

const fetchList = async (append = false) => {
  if (loading.value) return
  loading.value = true
  try {
    const res = await http.get('/message/web/list', { params: { page: page.value, pageSize: 20 } })
    if (res?.code === 200) {
      const list = res.data?.records || res.data || []
      if (append) messages.value = [...messages.value, ...list]
      else messages.value = list
      hasMore.value = list.length >= 20
    }
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

const loadMore = () => { page.value++; fetchList(true) }

const submit = async () => {
  if (!content.value.trim()) { ElMessage.warning('请输入内容'); return }
  submitting.value = true
  try {
    const data = {
      nickName: nickName.value.trim() || undefined,
      message: content.value.trim(),
      tag: tag.value || undefined,
      bgColor: bgColor.value === 'transparent' ? undefined : bgColor.value,
      color: bgColor.value !== 'transparent' ? (colorMap[bgColor.value] || '#333') : '#676767',
      fontSize: 16,
      fontWeight: 500,
    }
    const res = await http.post('/message/web/submit', data)
    if (res?.code === 200) {
      messages.value.unshift(res.data)
      content.value = ''
      tag.value = ''
      bgColor.value = 'transparent'
      ElMessage.success('留言成功')
    } else {
      ElMessage.warning(res?.msg || '留言失败')
    }
  } catch (e) {
    ElMessage.error('网络异常')
  } finally { submitting.value = false }
}

const doLike = async (m) => {
  try {
    await http.post('/message/web/like', { id: m.id })
    m.likeTimes = (m.likeTimes || 0) + 1
    m._liked = true
  } catch (e) { /* ignore */ }
}

onMounted(() => fetchList())
</script>

<style scoped>
.msg-wall { max-width: 1000px; margin: 0 auto; padding: 0 20px 40px; }
.mw-header { text-align: center; padding: 48px 0 36px; }
.mw-title { font-size: 28px; font-weight: 700; color: var(--el-text-color-primary); margin: 0 0 8px; }
.mw-sub { font-size: 14px; color: var(--el-text-color-secondary); margin: 0; }

.mw-grid { columns: 2; column-gap: 16px; }
@media (max-width: 680px) { .mw-grid { columns: 1; } }

.mw-card {
  break-inside: avoid; margin-bottom: 16px; padding: 20px; border-radius: 12px;
  box-shadow: 0 1px 4px rgba(0,0,0,.06); transition: transform .2s;
  &:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,.08); }
}

.mc-top { display: flex; align-items: center; gap: 10px; margin-bottom: 12px; }
.mc-avatar, .mc-avatar-null { width: 36px; height: 36px; border-radius: 50%; object-fit: cover; flex-shrink: 0; }
.mc-avatar-null { background: var(--el-fill-color); display: flex; align-items: center; justify-content: center; font-size: 14px; font-weight: 600; }
.mc-nick { font-size: 14px; font-weight: 600; }
.mc-tag { font-size: 11px; padding: 2px 10px; border-radius: 10px; background: rgba(0,0,0,.08); margin-left: auto; }

.mc-body { line-height: 1.7; word-break: break-word; margin-bottom: 12px; }

.mc-foot { display: flex; justify-content: space-between; align-items: center; font-size: 12px; }
.mc-time { color: #999; }
.mc-like { cursor: pointer; display: flex; align-items: center; gap: 4px; &:hover { color: var(--theme-primary); } }

.mw-empty { text-align: center; padding: 80px 0; color: #ccc; font-size: 15px; }

/* 发表区 */
.mw-form { margin-top: 40px; padding: 24px; background: var(--el-bg-color); border-radius: 16px; box-shadow: 0 2px 8px rgba(0,0,0,.04); }
.mw-form-row { display: flex; align-items: center; gap: 10px; margin-bottom: 12px; flex-wrap: wrap; }
.mw-form-end { justify-content: space-between; margin-bottom: 0; }
.mwi-nick { width: 100px; height: 36px; border: 1px solid #e0e0e0; border-radius: 8px; padding: 0 10px; font-size: 14px; outline: none; &:focus { border-color: var(--theme-primary); } }
.mwi-tag { height: 36px; border: 1px solid #e0e0e0; border-radius: 8px; padding: 0 8px; font-size: 13px; outline: none; background: #fff; cursor: pointer; }
.mwi-color { width: 28px; height: 28px; border-radius: 50%; border: 2px solid transparent; cursor: pointer; &.active { border-color: var(--theme-primary, #409eff); } }
.mwi-text { flex: 1; width: 100%; border: 1px solid #e0e0e0; border-radius: 10px; padding: 12px; font-size: 14px; outline: none; resize: none; font-family: inherit; &:focus { border-color: var(--theme-primary); } }
.mwi-tip { font-size: 12px; color: #bbb; }
.mwi-send { height: 40px; padding: 0 28px; border: none; border-radius: 20px; background: var(--theme-primary, #409eff); color: #fff; font-size: 15px; cursor: pointer; &:disabled { opacity: .6; } &:hover:not(:disabled) { opacity: .9; } }

.mw-more { text-align: center; padding: 16px; color: var(--theme-primary); cursor: pointer; font-size: 14px; }
</style>
