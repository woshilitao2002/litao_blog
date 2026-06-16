<template>
  <HeaderHome />
  <div class="link-page">
    <!-- 头部 -->
    <div class="link-hero">
      <h1 class="link-hero-title">友情链接</h1>
      <p class="link-hero-sub">交换友链，一起成长</p>
      <button class="btn-apply" @click="showApplyDialog = true">+ 申请友链</button>
    </div>

    <!-- 友链卡片 -->
    <div class="link-grid" v-loading="loading">
      <a
        v-for="link in links" :key="link.id"
        :href="link.url" target="_blank" rel="noopener noreferrer"
        class="link-card"
      >
        <div class="lc-avatar">
          <img v-if="link.siteAvatar" :src="getAvatar(link.siteAvatar)" alt="" />
          <span v-else class="lc-placeholder">{{ link.siteName?.charAt(0) }}</span>
        </div>
        <div class="lc-info">
          <div class="lc-name">{{ link.siteName }}</div>
          <div class="lc-desc">{{ link.siteDesc }}</div>
        </div>
      </a>
    </div>

    <!-- 申请弹窗 -->
    <Teleport to="body">
      <Transition name="modal">
        <div v-if="showApplyDialog" class="apply-overlay" @click.self="showApplyDialog = false">
          <div class="apply-card" @click.stop>
            <button class="apply-close" @click="showApplyDialog = false">&times;</button>
            <div class="apply-title">申请友链</div>

            <!-- 头像上传 -->
            <div class="apply-avatar" @click="triggerUpload">
              <img v-if="previewAvatar" :src="previewAvatar" alt="" class="avat-preview" />
              <div v-else class="avat-upload">
                <el-icon :size="28" color="#ccc"><Plus /></el-icon>
              </div>
              <input ref="fileInputRef" type="file" accept="image/*" hidden @change="handleUpload" />
            </div>

            <div class="apply-fields">
              <div class="af-item">
                <span class="af-label">网站名称</span>
                <input v-model="form.siteName" class="af-input" placeholder="请输入网站名称" maxlength="50" />
              </div>
              <div class="af-item">
                <span class="af-label">网站描述</span>
                <input v-model="form.siteDesc" class="af-input" placeholder="一句话介绍你的网站" maxlength="100" />
              </div>
              <div class="af-item">
                <span class="af-label">网站地址</span>
                <input v-model="form.url" class="af-input" placeholder="https://" />
              </div>
            </div>

            <button class="btn-submit" :disabled="submitting" @click="submitApply">
              {{ submitting ? '提交中...' : '申请友链' }}
            </button>
          </div>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import http from '@/utils/api'
import HeaderHome from '@/components/HeaderHome/index.vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const links = ref([])
const loading = ref(false)
const showApplyDialog = ref(false)
const submitting = ref(false)
const fileInputRef = ref(null)
const previewAvatar = ref('')
const selectedFile = ref(null)

const form = reactive({
  siteName: '',
  siteDesc: '',
  url: '',
})

const getAvatar = (url) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  if (url.startsWith('data:')) return url
  return (import.meta.env.VITE_MINIO_URL || '') + url
}

const fetchLinks = async () => {
  loading.value = true
  try {
    const res = await http.get('/link/web/list')
    if (res?.code === 200) links.value = res.data || []
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

const triggerUpload = () => fileInputRef.value?.click()

const handleUpload = (e) => {
  const file = e.target.files?.[0]
  if (!file) return
  if (file.size > 2 * 1024 * 1024) { ElMessage.warning('图片大小不能超过2M'); return }
  // 只存文件引用 + 本地预览，不转 base64
  selectedFile.value = file
  previewAvatar.value = URL.createObjectURL(file)
}

const uploadToMinio = async (file) => {
  const fd = new FormData()
  fd.append('file', file)
  return await http.post('/upload/image', fd)
}

const submitApply = async () => {
  if (!form.siteName.trim()) { ElMessage.warning('请输入网站名称'); return }
  if (!form.url.trim()) { ElMessage.warning('请输入网站地址'); return }
  if (!form.url.startsWith('http')) { ElMessage.warning('网站地址必须以 http 开头'); return }
  submitting.value = true
  try {
    // 1. 先上传头像到 MinIO
    let avatarPath = ''
    if (selectedFile.value) {
      const upRes = await uploadToMinio(selectedFile.value)
      avatarPath = upRes?.data?.filePath || ''
    }
    // 2. 提交友链（siteAvatar 是 MinIO 路径，不是 base64）
    const res = await http.post('/link/apply', {
      siteName: form.siteName.trim(),
      siteDesc: form.siteDesc.trim(),
      url: form.url.trim(),
      siteAvatar: avatarPath,
    })
    if (res?.code === 200) {
      ElMessage.success('申请已提交，等待审核')
      showApplyDialog.value = false
      form.siteName = ''
      form.siteDesc = ''
      form.url = ''
      previewAvatar.value = ''
      selectedFile.value = null
    } else {
      ElMessage.warning(res?.msg || '提交失败')
    }
  } catch (e) {
    ElMessage.error('网络异常，请稍后重试')
  } finally {
    submitting.value = false
  }
}

onMounted(fetchLinks)
</script>

<style scoped>
.link-page { max-width: 1000px; margin: 0 auto; padding: 0 20px 40px; }
.link-hero { text-align: center; padding: 48px 20px 36px; }
.link-hero-title { font-size: 28px; font-weight: 700; color: var(--el-text-color-primary); margin: 0 0 12px; letter-spacing: 1px; }
.link-hero-sub { font-size: 15px; color: var(--el-text-color-secondary); margin: 0 0 24px; }
.btn-apply {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 10px 28px; font-size: 15px; border: none; border-radius: 24px;
  background: var(--theme-primary, #409eff); color: #fff; cursor: pointer;
  transition: all .2s; &:hover { opacity: .9; transform: scale(1.02); }
}

.link-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 16px; padding-bottom: 40px;
}
.link-card {
  display: flex; align-items: center; gap: 14px; padding: 20px;
  background: var(--el-bg-color); border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,.04); text-decoration: none;
  transition: all .25s;
  &:hover { transform: translateY(-3px); box-shadow: 0 6px 20px rgba(0,0,0,.08); }
}
.lc-avatar { width: 52px; height: 52px; border-radius: 12px; overflow: hidden; flex-shrink: 0; background: var(--el-fill-color); display: flex; align-items: center; justify-content: center; img { width: 100%; height: 100%; object-fit: cover; } }
.lc-placeholder { font-size: 22px; font-weight: 700; color: var(--el-text-color-secondary); }
.lc-info { flex: 1; min-width: 0; }
.lc-name { font-size: 15px; font-weight: 600; color: var(--el-text-color-primary); margin-bottom: 4px; }
.lc-desc { font-size: 13px; color: var(--el-text-color-secondary); line-height: 1.4; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

/* 申请弹窗 */
.apply-overlay {
  position: fixed; inset: 0; z-index: 3000; background: rgba(0,0,0,.45);
  display: flex; align-items: center; justify-content: center;
}
.apply-card {
  width: 420px; max-width: 92vw; background: #fff; border-radius: 16px;
  padding: 36px 32px 28px; position: relative; box-shadow: 0 20px 60px rgba(0,0,0,.15);
  animation: authIn .3s ease;
}
@keyframes authIn { from { opacity:0; transform:translateY(-15px) scale(.96) } to { opacity:1; transform:translateY(0) scale(1) } }
.apply-close { position: absolute; top: 14px; right: 18px; background: none; border: none; font-size: 24px; color: #bbb; cursor: pointer; &:hover { color: #666; } }
.apply-title { text-align: center; font-size: 20px; font-weight: 700; color: var(--el-text-color-primary); margin-bottom: 24px; }

.apply-avatar { width: 88px; height: 88px; border-radius: 12px; border: 2px dashed #d9d9d9; margin: 0 auto 24px; cursor: pointer; overflow: hidden; display: flex; align-items: center; justify-content: center; transition: border-color .2s; &:hover { border-color: var(--theme-primary, #409eff); } }
.avat-upload { display: flex; align-items: center; justify-content: center; width: 100%; height: 100%; }
.avat-preview { width: 100%; height: 100%; object-fit: cover; }

.apply-fields { display: flex; flex-direction: column; gap: 14px; margin-bottom: 24px; }
.af-item { display: flex; align-items: center; gap: 12px; }
.af-label { font-size: 14px; color: var(--el-text-color-regular); white-space: nowrap; width: 65px; text-align: right; }
.af-input { flex: 1; height: 40px; border: 1px solid #e0e0e0; border-radius: 8px; padding: 0 12px; font-size: 14px; color: var(--el-text-color-primary); outline: none; transition: border-color .2s; background: #fafafa;
  &:focus { border-color: var(--theme-primary, #409eff); background: #fff; }
  &::placeholder { color: #ccc; }
}

.btn-submit {
  width: 100%; height: 44px; border: none; border-radius: 22px;
  background: var(--theme-primary, #409eff); color: #fff;
  font-size: 16px; font-weight: 600; cursor: pointer; transition: all .2s;
  &:hover:not(:disabled) { opacity: .9; }
  &:disabled { opacity: .6; cursor: not-allowed; }
}

.modal-enter-active, .modal-leave-active { transition: opacity .2s; }
.modal-enter-from, .modal-leave-to { opacity: 0; }
</style>
