<template>
  <div class="login-page" :class="{ dark: isDark }">
    <vue-particles
      id="tsparticles"
      :key="isDark"
      :particlesInit="particlesInit"
      :options="options"
    />
    <!-- 左右两栏布局 -->
    <div class="login-container" :class="{ full: layoutMode === 'full' }">
      <!-- 左侧品牌区 -->
      <div class="login-left">
        <div class="left-inner">
          <div class="brand-logo">
            <svg t="1762061605310" class="logo-svg" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg"><path d="M84.05821 959.255884S297.383295 57.691097 928.686032 0c0 0-20.502963 341.480389-201.965972 479.486542 0 0-34.030206 46.096318 73.339335 32.097743 0 0-12.77311 153.512992-201.965972 191.832323 0 0-28.986948 28.986948 55.240168 31.90921 0 0-89.081841 137.534821-312.257775 63.912685 0 0 89.741706-217.425678 165.296305-287.654218A2211.397777 2211.397777 0 0 0 120.727877 943.136313s-15.695372 36.669668-36.669667 16.166704z" fill="#fff"/></svg>
            <h1 class="sys-name">Li Tao Blog</h1>
          </div>
          <h2 class="slogan">{{ t('login.slogan') }}</h2>
          <p class="subtitle">{{ t('login.subtitle') }}</p>
          <ul class="feature-list">
            <li><span class="f-dot"></span>{{ t('login.feature1') }}</li>
            <li><span class="f-dot"></span>{{ t('login.feature2') }}</li>
            <li><span class="f-dot"></span>{{ t('login.feature3') }}</li>
          </ul>
        </div>
      </div>

      <!-- 右侧登录区 -->
      <div class="login-right">
        <div class="right-inner">
          <div class="switch-bar">
            <button class="layout-toggle" :title="layoutMode === 'card' ? t('login.layoutFull') : t('login.layoutCard')" @click="toggleLayout">
              <svg v-if="layoutMode === 'card'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="7" height="18" rx="1"/><rect x="14" y="3" width="7" height="18" rx="1"/></svg>
              <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="18" height="18" rx="2"/></svg>
            </button>
            <el-dropdown @command="changeLang">
              <ArtSvgIcon height="22" icon="ri:translate-2" class="switch-icon" />
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="zh">{{ t('login.langZh') }}</el-dropdown-item>
                  <el-dropdown-item command="en">{{ t('login.langEn') }}</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <themSwitch @changeThemeEvent="changeTheme" :isDark="isDark" />
          </div>

          <div class="form-card">
            <h3 class="form-title">{{ t('login.welcomeBack') }}</h3>
            <p class="form-desc">{{ t('login.welcomeDesc') }}</p>
            <el-form :model="form" ref="loginRef" :rules="loginRules">
              <el-form-item prop="username">
                <el-input
                  size="large"
                  :placeholder="t('login.username')"
                  v-model="form.username"
                  class="login-input"
                >
                  <template #prefix>
                    <svg class="input-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
                  </template>
                </el-input>
              </el-form-item>
              <el-form-item prop="password">
                <el-input
                  :show-password="true"
                  size="large"
                  :placeholder="t('login.password')"
                  v-model="form.password"
                  class="login-input"
                >
                  <template #prefix>
                    <svg class="input-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
                  </template>
                </el-input>
              </el-form-item>
              <el-form-item prop="code">
                <div class="code-row">
                  <el-input
                    v-model="form.code"
                    size="large"
                    :placeholder="t('login.code')"
                    class="code-input"
                  >
                    <template #prefix>
                      <svg class="input-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 5-5 5 5 0 0 1 5 5v4"/><circle cx="12" cy="16" r="1"/></svg>
                    </template>
                  </el-input>
                  <div class="captcha-box" ref="codeContainer">
                    <img
                      ref="codeImage"
                      @click="refreshCode"
                      :title="t('login.refreshCode')"
                      :alt="t('login.codeAlt')"
                      v-show="form.uuid"
                      class="captcha-img"
                    />
                  </div>
                </div>
              </el-form-item>
              <el-form-item class="btn-item">
                <el-button
                  :loading="loading"
                  :disabled="loading"
                  class="login-btn"
                  @click="login"
                >
                  <span v-if="!loading">{{ t('btn.login.title') }}</span>
                  <span v-else>{{ t('login.logging') }}</span>
                </el-button>
              </el-form-item>
              <el-form-item style="margin-bottom:0;">
                <el-checkbox v-model="rememberMe" class="remember-me">{{ t('prompt.title') }}</el-checkbox>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, reactive, onBeforeUnmount } from "vue"
import { setToken } from '@/utils/Cookie'
import { useRouter } from 'vue-router'
import { subscribeSSE } from '@/utils/sse'
import { setEncrypt, decrypt } from '@/utils/jsencrypt'
import option from '@/utils/option.js'
import themStore from '@/store/themStore'
import Cookies from 'js-cookie'
import { getCode, Login } from '@/api/Login'
import { loadSlim } from "tsparticles-slim"
import userStore from '@/store/userStore'
import { useI18n } from 'vue-i18n'

const { locale, t } = useI18n()
const userstore = userStore()
const store = themStore()
const router = useRouter()
const rememberMe = ref(false)
const form = ref({ username: "", password: "", code: "", uuid: '' })
const codeImage = ref(null)
const codeContainer = ref(null)
const codeObserver = ref(null)
const loading = ref(false)
const loginRef = ref(null)
const layoutMode = ref('card')
const toggleLayout = () => { layoutMode.value = layoutMode.value === 'card' ? 'full' : 'card' }
const loadingInstance = ElLoading.service({ lock: true, text: t('login.loading'), background: 'rgba(0,0,0,.6)' })
const loginRules = reactive({
  username: [{ required: true, trigger: "blur", message: t('login.requiredUsername') }],
  password: [{ required: true, trigger: "blur", message: t('login.requiredPassword') }],
  code: [{ required: true, trigger: "change", message: t('login.requiredCode') }]
})
const changeLang = (lang) => { locale.value = lang; userstore.setLanguage(lang) }
const login = () => {
  loginRef.value.validate(valid => {
    if (!valid) return
    if (rememberMe.value) {
      Cookies.set("username", form.value.username, { expires: 30 })
      Cookies.set("password", setEncrypt(form.value.password), { expires: 30 })
      Cookies.set("rememberMe", rememberMe.value, { expires: 30 })
    } else {
      Cookies.remove("username"); Cookies.remove("password"); Cookies.remove("rememberMe")
    }
    loading.value = true
    Login(form.value).then(res => {
      if (res && res.code === 200 && res.token) {
        setToken(res.token)
        subscribeSSE(res.token)
        userstore.setPermissions(res.permissions || [])
        userstore.setRoles(res.roles || [])
        ElMessage({ message: t('prompt.loginSuccess'), type: 'success' })
        setTimeout(() => router.replace('/'), 500)
      } else {
        ElMessage.error(res?.msg || t('prompt.loginFailed'))
      }
      loading.value = false; getCodes()
    }).catch(() => {
      loading.value = false
      ElMessage.error(t('prompt.loginFailed'))
      getCodes()
    })
  })
}
const particlesInit = async (engine) => { await loadSlim(engine) }
const isDark = ref(store.them === 'dark')
const changeTheme = () => {
  const n = store.them === 'dark' ? null : 'dark'
  store.setThem(n); isDark.value = n === 'dark'; Darks()
}
const options = ref(option)
const Darks = () => {
  options.value.particles.color.value = isDark.value ? "#FF69B4" : "#000000"
  options.value.particles.links.color = isDark.value ? "#FF69B4" : "#000000"
}
const getCodes = async () => {
  try {
    const res = await getCode()
    if (res?.base64 && res?.uuid) {
      codeImage.value.src = "data:image/png;base64," + res.base64
      form.value.uuid = res.uuid
      loadingInstance.close()
    }
  } catch (_) {}
}
const refreshCode = () => { form.value.code = ''; getCodes() }
const initCodeObserver = () => {
  codeObserver.value = new IntersectionObserver((e) => {
    e.forEach(entry => { if (entry.isIntersecting) { getCodes(); codeObserver.value.unobserve(entry.target) } })
  }, { rootMargin: '100px', threshold: 0.01 })
}
const getCookie = () => {
  const u = Cookies.get("username"); const p = Cookies.get("password")
  const rm = Cookies.get("rememberMe")
  form.value.username = u ?? form.value.username
  form.value.password = p ? decrypt(p) : form.value.password
  rememberMe.value = rm === undefined ? false : Boolean(rm)
}
onMounted(() => { Darks(); initCodeObserver(); getCookie(); if (codeContainer.value) codeObserver.value.observe(codeContainer.value) })
onBeforeUnmount(() => { if (codeObserver.value) codeObserver.value.disconnect() })
</script>

<style lang="scss" scoped>
@import url('./style/login.scss');
</style>
