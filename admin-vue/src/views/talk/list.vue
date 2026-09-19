<template>
  <div class="talk-list-container">
    <el-card>
      <template #header> {{ t('talk.list') }} </template>
      <el-tabs v-model="activeName" @tab-click="handleClick" ref="tabsRef">
        <el-tab-pane v-for="tab in tabs" :key="tab.name" :label="tab.label" :name="tab.name">
          <el-space direction="vertical" v-if="talkList.length > 0">
            <el-card v-for="talk in talkList" :key="talk.id">
              <div class="talk-content">
                <div class="talk-actions">
                  <el-dropdown trigger="click">
                   <!-- <i style="color: red;"> 555555555555555</i>
                   <el-icon><i-ep-more /></el-icon> -->
                    <el-button  link size="small"><el-icon><i-ep-more /></el-icon></el-button>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <template v-if="talk.status !== 3">
                          <el-dropdown-item @click="editTalk(talk.id)"><el-icon><i-ep-edit /></el-icon> {{ t('talk.edit') }}</el-dropdown-item>
                          <el-dropdown-item v-if="talk.status === 1" @click="setTalkPrivate(talk.id)"><el-icon><i-ep-lock /></el-icon> {{ t('talk.setPrivate') }}</el-dropdown-item>
                          <el-dropdown-item v-if="talk.status === 2" @click="setTalkPublic(talk.id)"><el-icon><i-ep-unlock /></el-icon> {{ t('talk.setPublic') }}</el-dropdown-item>
                          <el-dropdown-item divided @click="moveToRecycle(talk.id)"><el-icon><i-ep-delete /></el-icon> {{ t('talk.delete') }}</el-dropdown-item>
                        </template>
                        <template v-else>
                          <el-dropdown-item @click="recoverTalk(talk.id)"><el-icon><i-ep-refresh-left /></el-icon> {{ t('talk.recover') }}</el-dropdown-item>
                          <el-dropdown-item divided @click="deleteTalkForever(talk.id)"><el-icon><i-ep-delete /></el-icon> {{ t('talk.deleteForever') }}</el-dropdown-item>
                        </template>
                      </el-dropdown-menu>
                    </template>
                  </el-dropdown>
                </div>
                <div class="talk-text" :class="{ 'is-expanded': expandedTalks[talk.id] }" :ref="el => setTalkTextRef(talk.id, el)">
                  <span :title="talk.content">{{ talk.content }}</span>
                </div>
                <div class="talk-expand" v-if="overflowTalks[talk.id]">
                  <el-button link size="small" @click="toggleExpand(talk.id)">{{ expandedTalks[talk.id] ? t('talk.collapse') : t('talk.expand') }}</el-button>
                </div>
                <div class="talk-images" v-if="talk.photoUrls?.length">
                  <el-image v-for="(url, i) in talk.photoUrls" :key="i" :src="getImageUrl(url)" fit="cover" lazy :scroll-container="scrollEl" class="talk-image">
                    <template #placeholder><ImagePlaceholder class="talk-img-ph" /></template>
                    <template #error><ImageError class="talk-img-ph" /></template>
                  </el-image>
                </div>
                <div class="talk-info">
                  <span class="talk-time">{{ talk.createdTime }}</span>
                  <span class="talk-status" :class="statusClass(talk.status)">{{ statusText(talk.status) }}</span>
                  <span class="talk-top" v-if="talk.isTop === 1">{{ t('talk.top') }}</span>
                </div>
              </div>
            </el-card>
          </el-space>
          <div v-else class="empty-talk">{{ t('talk.empty') }}</div>
        </el-tab-pane>
      </el-tabs>
      <div class="pagination-container" v-if="talkList.length > 0">
        <el-pagination
          v-model:current-page="params.current" v-model:page-size="params.size"
          :page-sizes="[10, 20, 30, 40, 50]" layout="total, sizes, prev, pager, next, jumper"
          :total="total" @size-change="handleSizeChange" @current-change="handleCurrentChange"
        />
      </div>
      <el-backtop :visibility-height="300" :right="40" :bottom="40" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, getCurrentInstance, nextTick } from "vue"
import { useRouter } from "vue-router"
import { useI18n } from "vue-i18n"
import { getTalkList, updateTalkStatus, deleteTalk } from "@/api/talk"

import ImagePlaceholder from '@/assets/svg/image-placeholder.svg'
import ImageError from '@/assets/svg/image-error.svg'

const { t } = useI18n()
const { proxy } = getCurrentInstance()
const router = useRouter()
const getImageUrl = (p) => p ? proxy.getMinioResourceUrl(p) : ''

const tabs = [
  { name: '1', label: t('talk.public') },
  { name: '2', label: t('talk.private') },
  { name: '3', label: t('talk.status.recycle') }
]
const statusClass = (s) => ({ public: s === 1, private: s === 2, recycle: s === 3 })
const statusText = (s) => s === 1 ? t('talk.status.public') : s === 2 ? t('talk.status.private') : t('talk.status.recycle')

const editTalk = (id) => router.push(`/talk/push?id=${id}`)
const setTalkPrivate = (id) => updateTalkStatus(id, 2).then(r => { if (r.code === 200) { ElMessage.success(t('talk.success.setPrivate')); getTalkListData() } else ElMessage.error(r.msg) })
const setTalkPublic = (id) => updateTalkStatus(id, 1).then(r => { if (r.code === 200) { ElMessage.success(t('talk.success.setPublic')); getTalkListData() } else ElMessage.error(r.msg) })
const moveToRecycle = (id) => updateTalkStatus(id, 3).then(r => { if (r.code === 200) { ElMessage.success(t('talk.success.moveToRecycle')); getTalkListData() } else ElMessage.error(r.msg) })
const recoverTalk = (id) => updateTalkStatus(id, 1).then(r => { if (r.code === 200) { ElMessage.success(t('talk.success.recover')); getTalkListData() } else ElMessage.error(r.msg) })
const deleteTalkForever = (id) => proxy.$confirm(t('talk.confirm.deleteForever'), t('talk.confirm.title'), { confirmButtonText: t('talk.confirm.ok'), cancelButtonText: t('talk.confirm.cancel'), type: 'warning' })
  .then(() => deleteTalk(id).then(r => { if (r.code === 200) { ElMessage.success(t('talk.success.delete')); getTalkListData() } else ElMessage.error(r.msg) })).catch(() => {})

const activeName = ref("1"), params = ref({ status: 1, size: 10, current: 1 }), tabsRef = ref(null)
const scrollEl = computed(() => tabsRef.value?.$el?.querySelector('.el-tabs__content'))
const talkList = ref([]), total = ref(0), loading = ref(false)
const talkTextRefsMap = new Map()
const setTalkTextRef = (id, el) => { if (el) talkTextRefsMap.set(id, el); else talkTextRefsMap.delete(id) }
const expandedTalks = ref({}), overflowTalks = ref({})
const toggleExpand = (id) => { expandedTalks.value[id] = !expandedTalks.value[id] }
const checkOverflow = () => nextTick(() => talkList.value.forEach(t => { const el = talkTextRefsMap.get(t.id); if (el) overflowTalks.value[t.id] = el.scrollHeight > el.clientHeight }))
const handleClick = (tab) => { params.value.status = +tab.props.name; params.value.current = 1; getTalkListData() }
const getTalkListData = () => { loading.value = true; getTalkList(params.value).then(res => { if (res.code === 200) { talkList.value = res.data.records || []; total.value = res.data.total || 0; expandedTalks.value = {}; overflowTalks.value = {}; talkTextRefsMap.clear(); nextTick(checkOverflow) } }).finally(() => loading.value = false) }
const handleSizeChange = (s) => { params.value.size = s; params.value.current = 1; getTalkListData() }
const handleCurrentChange = (c) => { params.value.current = c; getTalkListData() }
onMounted(getTalkListData)
</script>

<style lang="scss" scoped>
.talk-content { padding: 10px; width: 800px; margin: 0 auto; position: relative }
.talk-actions { position: absolute; top: 10px; right: 10px }
.talk-text { margin-bottom: 15px; width: 400px; line-height: 1.6; span { display: -webkit-box; -webkit-box-orient: vertical; -webkit-line-clamp: 3; overflow: hidden; text-overflow: ellipsis; font-size: 14px; word-break: break-word } }
.talk-text.is-expanded span { display: block; -webkit-line-clamp: unset; overflow: visible }
.talk-expand { text-align: left; margin-bottom: 10px }
.talk-images { margin-bottom: 15px; display: flex; flex-wrap: wrap; gap: 8px }
.talk-image { width: 100px; height: 100px; border-radius: 6px; overflow: hidden }
.talk-img-ph { width: 100px; height: 100px }
.talk-info { display: flex; align-items: center; color: #909399; font-size: 14px }
.talk-status { margin: 0 10px; padding: 2px 8px; border-radius: 4px; font-size: 12px }
.talk-status.public { background: #e1f3d8; color: #67c23a }
.talk-status.private { background: #f0f9eb; color: #85ce61 }
.talk-status.recycle { background: #fef0f0; color: #f56c6c }
.talk-top { margin-left: 10px; padding: 2px 8px; background: #fffbe6; color: #e6a23c; border-radius: 4px; font-size: 12px }
.empty-talk { text-align: center; padding: 50px 0; color: #909399 }
.pagination-container { margin-top: 20px; text-align: center }
</style>
