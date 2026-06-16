<template>
  <div class="search-wrap">
    <!-- 搜索图标 -->
    <i class="iconfont icon-sousuo" @click="openSearch" v-show="!visible"></i>

    <!-- 搜索面板 -->
    <Teleport to="body">
      <Transition name="fade">
        <div v-if="visible" class="search-overlay" @click.self="closeSearch">
          <div class="search-panel" @click.stop>
            <div class="search-input-wrap">
              <i class="iconfont icon-sousuo search-icon"></i>
              <input
                ref="inputRef"
                v-model="keyword"
                class="search-input"
                placeholder="搜索文章标题..."
                @input="onInput"
                @keydown.escape="closeSearch"
              />
              <i class="iconfont icon-guanbi close-btn" @click="closeSearch"></i>
            </div>

            <!-- 结果列表 -->
            <div class="search-results" v-if="keyword.trim()">
              <div v-if="loading" class="search-tip">搜索中...</div>
              <div v-else-if="list.length === 0" class="search-tip">未找到相关文章</div>
              <div v-else class="search-total">共 {{ total }} 条结果</div>
              <div
                v-for="item in list"
                :key="item.id"
                class="search-item"
                @click="goArticle(item.id)"
              >
                <div class="si-cover" v-if="item.cover">
                  <img :src="getMinioResourceUrl(item.cover)" alt="" />
                </div>
                <div class="si-info">
                  <div class="si-title" v-html="highlight(item.title)"></div>
                  <div class="si-desc">{{ item.description || '暂无简介' }}</div>
                  <div class="si-meta">
                    <span v-if="item.categoryName">{{ item.categoryName }}</span>
                    <span v-if="item.createTime">{{ item.createTime }}</span>
                  </div>
                </div>
              </div>
              <div v-if="total > list.length" class="search-more" @click="loadMore">加载更多</div>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { articleApi } from '@/api/articleApi'
import { getMinioResourceUrl } from '@/utils/tool'

const router = useRouter()
const visible = ref(false)
const keyword = ref('')
const list = ref([])
const total = ref(0)
const loading = ref(false)
const inputRef = ref(null)
let timer = null

const openSearch = () => {
  visible.value = true
  nextTick(() => inputRef.value?.focus())
}

const closeSearch = () => {
  visible.value = false
  keyword.value = ''
  list.value = []
  total.value = 0
}

const onInput = () => {
  clearTimeout(timer)
  if (!keyword.value.trim()) {
    list.value = []
    total.value = 0
    return
  }
  timer = setTimeout(() => fetchSearch(1), 300)
}

const fetchSearch = async (pageNum = 1) => {
  loading.value = true
  try {
    const res = await articleApi.searchArticles({ keyword: keyword.value.trim(), pageNum, pageSize: 10 })
    if (res.code === 200 && res.data) {
      if (pageNum === 1) list.value = res.data.records || []
      else list.value = [...list.value, ...(res.data.records || [])]
      total.value = res.data.total || 0
    }
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

const loadMore = () => {
  const nextPage = Math.floor(list.value.length / 10) + 1
  fetchSearch(nextPage)
}

const highlight = (text) => {
  if (!keyword.value.trim() || !text) return text
  const reg = new RegExp(`(${keyword.value.trim().replace(/[.*+?^${}()|[\]\\]/g, '\\$&')})`, 'gi')
  return text.replace(reg, '<em>$1</em>')
}

const goArticle = (id) => {
  closeSearch()
  router.push({ path: '/article', query: { id } })
}
</script>

<style lang="scss" scoped>
.icon-sousuo {
  font-size: 1.6rem;
  color: var(--menu-color);
  cursor: pointer;
}

.search-overlay {
  position: fixed; inset: 0; z-index: 2000;
  background: rgba(0, 0, 0, .45);
  display: flex; justify-content: center; padding-top: 18vh;
}
.search-panel {
  width: 600px; max-width: 94vw; max-height: 70vh;
  background: var(--el-bg-color);
  border-radius: 12px; box-shadow: 0 8px 40px rgba(0, 0, 0, .15);
  display: flex; flex-direction: column; overflow: hidden;
}

.search-input-wrap {
  display: flex; align-items: center; gap: 10px;
  padding: 16px 20px; border-bottom: 1px solid var(--el-border-color-lighter);
}
.search-icon { font-size: 20px; color: var(--el-text-color-secondary); flex-shrink: 0; }
.search-input {
  flex: 1; border: none; outline: none; font-size: 16px;
  background: transparent; color: var(--el-text-color-primary);
  &::placeholder { color: var(--el-text-color-placeholder); }
}
.close-btn {
  font-size: 18px; color: var(--el-text-color-secondary); cursor: pointer;
  &:hover { color: var(--el-text-color-primary); }
}

.search-results { flex: 1; overflow-y: auto; padding: 8px 0; }
.search-tip { text-align: center; padding: 40px 20px; color: var(--el-text-color-secondary); font-size: 14px; }
.search-total { padding: 4px 20px 8px; font-size: 12px; color: var(--el-text-color-secondary); }

.search-item {
  display: flex; gap: 12px; padding: 12px 20px; cursor: pointer;
  transition: background .15s;
  &:hover { background: var(--el-fill-color); }
}
.si-cover {
  width: 60px; height: 42px; border-radius: 4px; overflow: hidden; flex-shrink: 0;
  img { width: 100%; height: 100%; object-fit: cover; }
}
.si-info { flex: 1; min-width: 0; }
.si-title {
  font-size: 14px; font-weight: 600; color: var(--el-text-color-primary);
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
  :deep(em) { color: var(--theme-primary, #00a870); font-style: normal; }
}
.si-desc {
  font-size: 12px; color: var(--el-text-color-secondary);
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis; margin-top: 4px;
}
.si-meta { font-size: 11px; color: var(--el-text-color-placeholder); margin-top: 4px; display: flex; gap: 12px; }

.search-more {
  text-align: center; padding: 12px 20px; font-size: 13px;
  color: var(--theme-primary, #00a870); cursor: pointer;
  &:hover { text-decoration: underline; }
}

.fade-enter-active, .fade-leave-active { transition: opacity .2s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>
