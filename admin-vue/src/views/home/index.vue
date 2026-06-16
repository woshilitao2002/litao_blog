<template>
  <div class="dashboard">
    <!-- 顶部：欢迎语 -->
    <div class="card welcome-card">
      <div class="wc-left">
        <div class="wc-avatar">LT</div>
        <div class="wc-text">
          <div class="wc-greeting">
            <component :is="weatherCmp" class="wc-weather" />
            {{ greetingText }}，{{ userInfo?.nickname || userInfo?.username || '管理员' }}
            <span class="wc-online">🟢 {{ stats.onlineCount }} 人在线</span>
          </div>
          <div class="wc-time">{{ currentDateTime }}</div>
        </div>
      </div>
      <div class="wc-notice">
        <NoticeIcon class="notice-icon" />
        <span>欢迎回来！系统已升级至 v1.0.7，新增仪表盘和权限控制功能</span>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stat-grid">
      <div class="stat-item" v-for="s in statList" :key="s.label">
        <div class="si-icon" :style="{ color: s.color, background: s.bg }">
          <component :is="s.icon" class="si-svg" />
        </div>
        <div class="si-body">
          <div class="si-val">{{ stats[s.key] }}</div>
          <div class="si-lbl">{{ s.label }}</div>
        </div>
      </div>
    </div>

    <!-- 快捷入口 -->
    <div class="block-title">快捷入口</div>
    <div class="shortcut-grid">
      <div v-for="item in shortcuts" :key="item.name" class="sc-card" :style="{ '--sc-color': item.color }" @click="handleShortcut(item)">
        <component :is="shortcutIconCmp(item.icon)" class="sc-icon" />
        <span class="sc-name">{{ item.name }}</span>
      </div>
    </div>

    <!-- 更新日志 + 系统信息 -->
    <div class="block-title">更新日志</div>
    <div class="two-col">
      <div class="card changelog-card">
        <div v-for="(log, i) in changelog" :key="i" class="cl-item">
          <div class="cl-dot-row">
            <span class="cl-dot"></span>
            <span v-if="i < changelog.length - 1" class="cl-line"></span>
          </div>
          <div class="cl-body">
            <div class="cl-head">
              <span class="cl-tag">{{ log.version }}</span>
              <span class="cl-date">{{ log.date }}</span>
            </div>
            <ul class="cl-ul">
              <li v-for="(item, j) in log.items" :key="j">{{ item }}</li>
            </ul>
          </div>
        </div>
      </div>

      <div class="card sysinfo-card">
        <div class="si-row" v-for="(val, key) in sysInfo" :key="key">
          <span class="si-key">{{ labelMap[key] || key }}</span>
          <span class="si-val">{{ val }}</span>
        </div>
      </div>
    </div>

    <!-- 关于 -->
    <div class="block-title">关于作者</div>
    <div class="card author-card">
      <div class="ac-top">
        <div class="ac-avatar">LT</div>
        <div>
          <div class="ac-name">李韬</div>
          <div class="ac-role">全栈开发者</div>
        </div>
      </div>
      <div class="ac-desc">专注 Java + Vue 全栈开发，擅长 Spring Boot、MyBatis Plus、Element Plus 等技术栈。</div>
      <div class="ac-nums">
        <span>文章 <b>{{ stats.articleCount }}</b></span>
        <span>评论 <b>{{ stats.messageCount }}</b></span>
        <span>用户 <b>{{ stats.userCount }}</b></span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import http from '@/utils/request'
import { ElMessage } from 'element-plus'

// SVG 图标（vite-svg-loader 作为 Vue 组件导入）
import SunIcon from '@/assets/svg/weather-sun.svg'
import MoonIcon from '@/assets/svg/weather-moon.svg'
import CloudIcon from '@/assets/svg/weather-cloud.svg'
import HomeIcon from '@/assets/svg/weather-home.svg'
import UsersIcon from '@/assets/svg/icon-users.svg'
import RoleIcon from '@/assets/svg/icon-role.svg'
import MenuIcon from '@/assets/svg/icon-menu.svg'
import ArticleIcon from '@/assets/svg/icon-article.svg'
import CommentIcon from '@/assets/svg/icon-comment.svg'
import NoticeIcon from '@/assets/svg/icon-notice.svg'
import SettingIcon from '@/assets/svg/icon-setting.svg'
import TimerIcon from '@/assets/svg/icon-timer.svg'
import MonitorIcon from '@/assets/svg/icon-monitor.svg'

const router = useRouter()
const userInfo = ref({})
const currentDateTime = ref('')
const noticeCount = ref(0)

const stats = reactive({ userCount: 0, roleCount: 0, menuCount: 0, permCount: 0, articleCount: 0, commentCount: 0, messageCount: 0 })
const shortcuts = ref([])
const changelog = ref([])
const sysInfo = ref({})

const labelMap = { name: '系统名称', version: '版本', frontend: '前端', backend: '后端', database: '数据库', jdk: 'JDK' }

const statList = [
  { key: 'userCount', label: '用户总数', color: '#00a870', bg: '#e8f5f0', icon: UsersIcon },
  { key: 'roleCount', label: '角色数量', color: '#2d8cf0', bg: '#e8f2fd', icon: RoleIcon },
  { key: 'menuCount', label: '菜单数量', color: '#f5a623', bg: '#fef7e8', icon: MenuIcon },
  { key: 'permCount', label: '权限数量', color: '#ed4014', bg: '#fdf0ed', icon: RoleIcon },
  { key: 'articleCount', label: '文章总数', color: '#19be6b', bg: '#e8f8f0', icon: ArticleIcon },
  { key: 'messageCount', label: '留言总数', color: '#9b59b6', bg: '#f5ecf9', icon: CommentIcon },
]

const weatherCmp = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return MoonIcon
  if (h < 12) return SunIcon
  if (h < 18) return CloudIcon
  return HomeIcon
})

const greetingText = computed(() => {
  const h = new Date().getHours()
  return h < 6 ? '深夜好' : h < 9 ? '早上好' : h < 12 ? '上午好' : h < 14 ? '中午好' : h < 18 ? '下午好' : '晚上好'
})

const shortcutIconMap = {
  UserFilled: UsersIcon, User: UsersIcon, Menu: MenuIcon,
  Setting: SettingIcon, Timer: TimerIcon, Monitor: MonitorIcon,
}
const shortcutIconCmp = (name) => shortcutIconMap[name] || MonitorIcon

const updateTime = () => {
  const n = new Date()
  currentDateTime.value = `${n.getFullYear()}年${n.getMonth() + 1}月${n.getDate()}日 ${n.toTimeString().slice(0, 8)}`
}

const loadData = async () => {
  try {
    const s = await http.get('/dashboard/stats')
    if (s.code === 200) Object.assign(stats, s.data)
    const u = await http.get('/dashboard/userInfo')
    if (u.code === 200) userInfo.value = u.data?.user || {}
    const sc = await http.get('/dashboard/shortcuts')
    if (sc.code === 200) shortcuts.value = sc.data || []
    const cl = await http.get('/dashboard/changelog')
    if (cl.code === 200) changelog.value = cl.data || []
    const si = await http.get('/dashboard/sysInfo')
    if (si.code === 200) sysInfo.value = si.data || {}
  } catch (e) { /* ignore */ }
}

const handleShortcut = (item) => {
  const map = { 'system:user:list': '/system/user/list', 'system:role:list': '/system/role', 'system:menu:list': '/system/menu', 'article:list': '/article/articleList', 'comment:list': '/site/commentManagement', 'site:manage': '/site/siteManagement' }
  const path = map[item.perm]
  if (path) router.push(path)
  else ElMessage.info('敬请期待')
}

onMounted(() => { updateTime(); loadData(); setInterval(updateTime, 1000) })
</script>

<style lang="scss" scoped>
.dashboard { padding: 24px; }

.card {
  background: var(--el-bg-color); border-radius: 8px;
  box-shadow: var(--el-box-shadow-lighter);
}

.welcome-card {
  padding: 20px 24px; display: flex; align-items: center; justify-content: space-between;
  margin-bottom: 20px; flex-wrap: wrap; gap: 16px;
}
.wc-left { display: flex; align-items: center; gap: 14px; }
.wc-avatar {
  width: 44px; height: 44px; border-radius: 8px; flex-shrink: 0;
  background: var(--theme-primary); color: #fff;
  display: flex; align-items: center; justify-content: center;
  font-size: 18px; font-weight: 700;
}
.wc-greeting { font-size: 15px; color: var(--el-text-color-primary); font-weight: 600; display: flex; align-items: center; gap: 6px; flex-wrap: wrap; }
.wc-weather { width: 22px; height: 22px; color: var(--theme-primary); flex-shrink: 0; }
.wc-online { font-size: 12px; font-weight: 400; color: var(--el-text-color-secondary); margin-left: 8px; }
.wc-time { font-size: 12px; color: var(--el-text-color-secondary); margin-top: 4px; }
.wc-notice {
  display: flex; align-items: center; gap: 8px;
  font-size: 13px; color: var(--el-text-color-regular);
  background: var(--el-fill-color); padding: 10px 16px; border-radius: 6px;
}
.notice-icon { width: 18px; height: 18px; flex-shrink: 0; color: var(--theme-primary); }

.stat-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; margin-bottom: 24px; }
@media (max-width: 768px) { .stat-grid { grid-template-columns: repeat(2, 1fr); } }
.stat-item {
  background: var(--el-bg-color); border-radius: 8px; padding: 18px 20px;
  display: flex; align-items: center; gap: 16px;
  box-shadow: var(--el-box-shadow-lighter); border-left: 3px solid transparent;
  transition: box-shadow .2s;
  &:hover { box-shadow: var(--el-box-shadow); }
  &:nth-child(1) { border-left-color: #00a870 }
  &:nth-child(2) { border-left-color: #2d8cf0 }
  &:nth-child(3) { border-left-color: #f5a623 }
  &:nth-child(4) { border-left-color: #ed4014 }
  &:nth-child(5) { border-left-color: #19be6b }
  &:nth-child(6) { border-left-color: #9b59b6 }
}
.si-icon {
  width: 46px; height: 46px; border-radius: 10px;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
}
.si-svg
 { width: 24px; height: 24px; }
.si-val 
{ font-size: 24px; font-weight: 700; color: var(--el-text-color-primary); line-height: 1.2; }
.si-lbl 
{ font-size: 12px; color: var(--el-text-color-secondary); margin-top: 2px; }

.block-title {
  font-size: 15px; font-weight: 600; color: var(--el-text-color-primary);
  margin-bottom: 14px; padding-left: 10px; border-left: 3px solid var(--theme-primary);
}

.shortcut-grid { display: grid; grid-template-columns: repeat(6, 1fr); gap: 12px; margin-bottom: 24px; }
@media (max-width: 768px) { .shortcut-grid { grid-template-columns: repeat(3, 1fr); } }
.sc-card {
  background: var(--el-bg-color); border-radius: 8px; padding: 18px 8px;
  display: flex; flex-direction: column; align-items: center; gap: 8px;
  box-shadow: var(--el-box-shadow-lighter); cursor: pointer;
  border: 1px solid var(--el-border-color-lighter); transition: all .2s;
  &:hover { border-color: var(--sc-color); box-shadow: var(--el-box-shadow); }
}
.sc-icon { width: 24px; height: 24px; color: var(--sc-color); }
.sc-name { font-size: 13px; color: var(--el-text-color-regular); }

.two-col { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-bottom: 24px; }
@media (max-width: 768px) { .two-col { grid-template-columns: 1fr; } }

.changelog-card { padding: 18px 20px; }
.cl-item { display: flex; gap: 12px; }
.cl-dot-row { display: flex; flex-direction: column; align-items: center; flex-shrink: 0; padding-top: 5px; }
.cl-dot { width: 8px; height: 8px; border-radius: 50%; background: var(--theme-primary); flex-shrink: 0; }
.cl-line { width: 2px; flex: 1; background: var(--el-border-color-lighter); margin: 3px 0; }
.cl-body { padding-bottom: 14px; flex: 1; }
.cl-head { display: flex; align-items: center; gap: 10px; margin-bottom: 6px; }
.cl-tag { background: var(--theme-primary); color: #fff; padding: 1px 8px; border-radius: 12px; font-size: 11px; font-weight: 600; }
.cl-date { font-size: 12px; color: var(--el-text-color-secondary); }
.cl-ul { margin: 0; padding-left: 16px; }
.cl-ul li { font-size: 12px; color: var(--el-text-color-regular); line-height: 1.8; }

.sysinfo-card { padding: 18px 20px; }
.si-row { display: flex; justify-content: space-between; padding: 6px 0; }
.si-row + .si-row { border-top: 1px solid var(--el-border-color-lighter); }
.si-key { font-size: 13px; color: var(--el-text-color-secondary); }
.si-val { font-size: 13px; color: var(--el-text-color-primary); }

.author-card { padding: 20px 24px; }
.ac-top { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; }
.ac-avatar {
  width: 40px; height: 40px; border-radius: 8px;
  background: var(--theme-primary); color: #fff;
  display: flex; align-items: center; justify-content: center;
  font-size: 16px; font-weight: 700;
}
.ac-name { font-size: 15px; font-weight: 600; color: var(--el-text-color-primary); }
.ac-role { font-size: 12px; color: var(--el-text-color-secondary); }
.ac-desc { font-size: 13px; color: var(--el-text-color-regular); line-height: 1.7; margin-bottom: 14px; }
.ac-nums { display: flex; gap: 24px; font-size: 13px; color: var(--el-text-color-secondary); b { color: var(--el-text-color-primary); } }
</style>
