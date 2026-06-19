<template>
  <div :class="['header_box', headerState.headerClass]" :style="{ background: headerState.scrollTop < 50 ? 'transparent' : 'var(--header-bg)' }">
    <!-- PC 端导航 -->
    <div class="pc_menu flex_r_between">
      <div class="sub-avatar">
        <el-avatar class="el-avatar" :src="getMinioResourceUrl(blogStore.blogConfig.blogAvatar)" />
        <Message type="pc" />
      </div>
      <div class="flex_r_around">
        <BlogSearch />
        <el-menu class="sub-menu" mode="horizontal" :default-active="getPath" :ellipsis="false" menu-trigger="click" @select="handleSelect">
          <el-menu-item index="/home"><el-icon><i-ep-home-filled /></el-icon> 主页</el-menu-item>
          <el-menu-item index="/archives"><el-icon><i-ep-clock /></el-icon> 时间轴</el-menu-item>
          <el-menu-item index="/category"><el-icon><i-ep-collection /></el-icon> 分类</el-menu-item>
          <el-menu-item index="/tag"><el-icon><i-ep-price-tag /></el-icon> 标签</el-menu-item>
          <el-menu-item index="/photoAlbum"><el-icon><i-ep-picture /></el-icon> 相册</el-menu-item>
          <el-menu-item index="/talk"><el-icon><i-ep-chat-dot-round /></el-icon> 说说</el-menu-item>
          <el-menu-item index="/link/list"><el-icon><i-ep-link /></el-icon> 友链</el-menu-item>
          <el-sub-menu index="/resources">
            <template #title><span><el-icon><i-ep-guide /></el-icon> 资源导航</span></template>
            <el-menu-item index="/resources/front">前端推荐</el-menu-item>
            <el-menu-item index="/resources/back">后端推荐</el-menu-item>
          </el-sub-menu>
          <el-menu-item v-if="!userStore.isLogin" @click="openLoginDialog"><el-icon><i-ep-user /></el-icon> 登录</el-menu-item>
          <el-sub-menu v-else>
            <template #title><span class="nickname">{{ userStore.nickname || "用户" }}</span></template>
            <el-menu-item @click="handleLogout">退出登录</el-menu-item>
          </el-sub-menu>
        </el-menu>
        <div class="theme-switch">
          <el-switch v-model="isDark" inline-prompt :active-icon="Moon" :inactive-icon="Sunny" @change="toggleTheme" />
        </div>
      </div>
    </div>

    <!-- 移动端导航 -->
    <div class="mobile_menu">
      <div class="mobile-left">
        <el-avatar :size="36" :src="getMinioResourceUrl(blogStore.blogConfig.blogAvatar)" />
        <Message type="mobile" />
      </div>
      <div class="mobile-right">
        <BlogSearch />
        <el-icon :size="26" class="mobile-hamburger" @click="mobileDrawer = true"><i-ep-menu /></el-icon>
      </div>
    </div>

    <el-drawer v-model="mobileDrawer" direction="ltr" size="75%" :with-header="false">
      <div class="mobile-drawer-content">
        <div v-for="item in mobileMenuItems" :key="item.index" class="md-item" @click="handleSelect(item.index); mobileDrawer = false">
          <el-icon><component :is="item.icon" /></el-icon> {{ item.label }}
        </div>
        <div class="md-divider"></div>
        <div class="md-item" v-if="!userStore.isLogin" @click="openLoginDialog(); mobileDrawer = false"><el-icon><i-ep-user /></el-icon> 登录</div>
        <div class="md-item" v-else @click="handleLogout(); mobileDrawer = false"><el-icon><i-ep-switch-button /></el-icon> 退出登录</div>
      </div>
    </el-drawer>

    <!-- 登录弹窗 -->
    <el-dialog :width="isMobile ? '90%' : '420px'" v-model="centerDialogVisible" :title="title" align-center :close-on-click-modal="false" append-to-body z-index="3000" @close="resetForm" top="10vh">
      <el-form :model="loginForm" ref="loginFormRef" :rules="title === '登录' ? loginRules : loginRegRules" class="auth-form" @keyup.enter="handleSubmit">
        <el-form-item prop="username" class="auth-item"><el-input v-model="loginForm.username" placeholder="用户名" size="large" /></el-form-item>
        <el-form-item prop="password" class="auth-item"><el-input v-model="loginForm.password" type="password" placeholder="密码" size="large" show-password /></el-form-item>
        <el-form-item prop="checkPass" class="auth-item" v-if="title === '注册'"><el-input v-model="loginForm.checkPass" type="password" placeholder="确认密码" size="large" show-password /></el-form-item>
        <el-form-item><el-button :loading="submitLoading" class="auth-btn" type="primary" size="large" @click="handleSubmit" round>{{ title }}</el-button></el-form-item>
        <el-form-item class="auth-tip">
          <span v-if="title === '登录'">没有账号？<el-button link type="primary" @click="switchToRegister">立即注册</el-button></span>
          <span v-else>已有账号？<el-button link type="primary" @click="switchToLogin">返回登录</el-button></span>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, onMounted, onUnmounted, ref, computed, watch, markRaw, resolveComponent } from "vue";
import { useRoute, useRouter } from "vue-router";
import { debounce, getMinioResourceUrl } from "@/utils/tool";
import Message from "../../Message/index.vue";
import BlogSearch from "../../BlogSearch/index.vue";
import { useUserStore } from "@/stores/user";
import { useBlogStore } from "@/stores/blog.js";

const blogStore = useBlogStore();
const router = useRouter();
const route = useRoute();
const centerDialogVisible = ref(false);
const title = ref("登录");
const getPath = computed(() => route.path);
const isDark = ref(localStorage.getItem("theme") === "dark");
const mobileDrawer = ref(false);

const mobileMenuItems = [
  { index: '/home', label: '主页', icon: markRaw(resolveComponent('i-ep-home-filled')) },
  { index: '/archives', label: '时间轴', icon: markRaw(resolveComponent('i-ep-clock')) },
  { index: '/category', label: '分类', icon: markRaw(resolveComponent('i-ep-collection')) },
  { index: '/tag', label: '标签', icon: markRaw(resolveComponent('i-ep-price-tag')) },
  { index: '/photoAlbum', label: '相册', icon: markRaw(resolveComponent('i-ep-picture')) },
  { index: '/talk', label: '说说', icon: markRaw(resolveComponent('i-ep-chat-dot-round')) },
  { index: '/link/list', label: '友链', icon: markRaw(resolveComponent('i-ep-link')) },
  { index: '/resources/front', label: '前端推荐', icon: markRaw(resolveComponent('i-ep-guide')) },
  { index: '/resources/back', label: '后端推荐', icon: markRaw(resolveComponent('i-ep-guide')) },
];

const Moon = markRaw(resolveComponent('i-ep-moon'))
const Sunny = markRaw(resolveComponent('i-ep-sunny'))

const userStore = useUserStore();

const USERNAME_REGEX = /^[a-zA-Z0-9_]{4,16}$/;
const PASSWORD_REGEX = /^(?=.*[a-zA-Z])(?=.*\d)[a-zA-Z\d!@#$%^&*()_+\-|}{\]:;'<>,.?\/]{6,20}$/;

const validateUsername = (rule, value, callback) => {
  if (!value) return callback(new Error("请输入用户名"));
  if (!USERNAME_REGEX.test(value)) return callback(new Error("用户名为4-16位字母、数字或下划线"));
  callback();
};
const validatePassword = (rule, value, callback) => {
  if (!value) return callback(new Error("请输入密码"));
  if (!PASSWORD_REGEX.test(value)) return callback(new Error("密码为6-20位，需包含字母和数字"));
  callback();
};
const validateCheckPass = (rule, value, callback) => {
  if (!value) return callback(new Error("请再次输入密码"));
  if (value !== loginForm.password) return callback(new Error("两次输入的密码不一致"));
  callback();
};

const loginRules = reactive({
  username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
  password: [{ required: true, message: "请输入密码", trigger: "blur" }],
});
const loginRegRules = reactive({
  username: [{ required: true, message: "请输入用户名", trigger: "blur" }, { validator: validateUsername, trigger: "blur" }],
  password: [{ required: true, message: "请输入密码", trigger: "blur" }, { validator: validatePassword, trigger: "blur" }],
  checkPass: [{ required: true, message: "请再次输入密码", trigger: "blur" }, { validator: validateCheckPass, trigger: "blur" }],
});

const submitLoading = ref(false);
const loginFormRef = ref(null);
const loginForm = reactive({ username: "", password: "", checkPass: "", rememberMe: false });

const isMobile = ref(window.innerWidth <= 768);
const updateIsMobile = () => isMobile.value = window.innerWidth <= 768;
onMounted(() => window.addEventListener("resize", updateIsMobile));
onUnmounted(() => window.removeEventListener("resize", updateIsMobile));

const headerState = reactive({ scrollTop: 0, headerClass: '', lastScrollTop: 0 });
const handleScroll = debounce(() => {
  const st = window.scrollY;
  headerState.scrollTop = st;
  if (st > 100 && st > headerState.lastScrollTop) headerState.headerClass = 'hide';
  else headerState.headerClass = '';
  headerState.lastScrollTop = st;
}, 10);
onMounted(() => window.addEventListener("scroll", handleScroll));
onUnmounted(() => window.removeEventListener("scroll", handleScroll));

const toggleTheme = (val) => { document.documentElement.classList.toggle("dark", val); localStorage.setItem("theme", val ? "dark" : "light"); };

const openLoginDialog = () => { centerDialogVisible.value = true; };
watch(() => userStore.loginDialogVisible, (v) => { if (v) { centerDialogVisible.value = true; userStore.loginDialogVisible = false; } });
const switchToRegister = () => { title.value = "注册"; loginFormRef.value?.clearValidate(); };
const switchToLogin = () => { title.value = "登录"; loginFormRef.value?.clearValidate(); };
const resetForm = () => { centerDialogVisible.value = false; title.value = "登录"; loginFormRef.value?.resetFields(); submitLoading.value = false; };

const handleSubmit = async () => {
  const valid = await loginFormRef.value.validate().catch(() => false);
  if (!valid) return;
  submitLoading.value = true;
  try {
    if (title.value === "登录") {
      await userStore.login(loginForm);
      ElMessage.success("登录成功");
      centerDialogVisible.value = false;
      return;
    }
    const result = await userStore.register(loginForm);
    if (result?.success) { ElMessage.success('注册成功，请登录'); switchToLogin(); loginFormRef.value?.resetFields(); }
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || error.message || "操作失败");
  } finally { submitLoading.value = false; }
};

const handleLogout = async () => { await userStore.logout(); ElMessage.success("已退出登录"); router.push("/home"); };
const handleSelect = (val) => router.push(val);
</script>

<style lang="scss" scoped>
::deep(.el-sub-menu__icon-arrow) { display: none !important; }
.nickname { display: inline-block; background: linear-gradient(300deg, #74ebd5 0%, #9face6 100%); border-radius: 50%; width: 30px; height: 30px; font-size: 10px; text-overflow: ellipsis; text-align: center; line-height: 30px; transition: all 0.3s ease; &:hover { transform: rotate(360deg); } }
.header_box { display: flex; justify-content: space-between; align-items: center; height: 60px; position: fixed; top: 0; left: 0; right: 0; z-index: 1000; transition: transform 0.3s ease, background 0.3s ease; &.hide { transform: translateY(-100%); } }
.pc_menu { width: 100%; padding: 0 24px; display: flex; align-items: center; justify-content: space-between; .sub-avatar { display: flex; align-items: center; gap: 12px; .el-avatar { border: 2px solid var(--theme-primary, #49b1f5); } } .flex_r_around { display: flex; align-items: center; gap: 16px; .sub-menu { background: transparent !important; border-bottom: none !important; :deep(.el-menu-item), :deep(.el-sub-menu__title) { border-bottom: none !important; color: var(--font-color2, #4b4948) !important; &:hover, &.is-active { color: var(--theme-primary, #49b1f5) !important; background: transparent !important; } } } } }
.mobile_menu { display: none; width: 100%; padding: 0 16px; justify-content: space-between; align-items: center; .mobile-left { display: flex; align-items: center; gap: 12px; } .mobile-right { display: flex; align-items: center; gap: 16px; .mobile-hamburger { cursor: pointer; color: var(--font-color2); } } }
@media (max-width: 768px) { .pc_menu { display: none; } .mobile_menu { display: flex; } }
.mobile-drawer-content { padding: 20px 0; .md-item { display: flex; align-items: center; gap: 12px; padding: 14px 24px; font-size: 16px; color: var(--font-color2); cursor: pointer; &:hover { background: var(--theme-primary-light); } } .md-divider { height: 1px; background: var(--border-color); margin: 8px 24px; } }
.auth-form { padding: 20px 0; .auth-item { margin-bottom: 20px; } .auth-btn { width: 100%; background: linear-gradient(300deg, #74ebd5 0%, #9face6 100%); border: none; } .auth-tip { text-align: center; font-size: 13px; color: #999; } }
</style>
