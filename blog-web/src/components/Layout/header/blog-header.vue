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
          <el-menu-item index="/home"><el-icon><HomeFilled /></el-icon> 主页</el-menu-item>
          <el-menu-item index="/archives"><el-icon><Clock /></el-icon> 时间轴</el-menu-item>
          <el-menu-item index="/category"><el-icon><Collection /></el-icon> 分类</el-menu-item>
          <el-menu-item index="/tag"><el-icon><PriceTag /></el-icon> 标签</el-menu-item>
          <el-menu-item index="/photoAlbum"><el-icon><Picture /></el-icon> 相册</el-menu-item>
          <el-menu-item index="/talk"><el-icon><ChatDotRound /></el-icon> 说说</el-menu-item>
          <!-- <el-menu-item index="/message/list"><el-icon><ChatDotRound /></el-icon> 留言</el-menu-item> -->
          <el-menu-item index="/link/list"><el-icon><Link /></el-icon> 友链</el-menu-item>
          <el-sub-menu index="/resources">
            <template #title><span><el-icon><Guide /></el-icon> 资源导航</span></template>
            <el-menu-item index="/resources/front">前端推荐</el-menu-item>
            <el-menu-item index="/resources/back">后端推荐</el-menu-item>
          </el-sub-menu>
          <el-menu-item v-if="!userStore.isLogin" @click="openLoginDialog"><el-icon><User /></el-icon> 登录</el-menu-item>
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
        <el-icon :size="26" class="mobile-hamburger" @click="mobileDrawer = true"><Menu /></el-icon>
      </div>
    </div>

    <!-- 移动端侧边抽屉 -->
    <el-drawer v-model="mobileDrawer" direction="ltr" size="75%" :with-header="false">
      <div class="mobile-drawer-content">
        <div v-for="item in mobileMenuItems" :key="item.index" class="md-item" @click="handleSelect(item.index); mobileDrawer = false">
          <el-icon><component :is="item.icon" /></el-icon> {{ item.label }}
        </div>
        <div class="md-divider"></div>
        <div class="md-item" v-if="!userStore.isLogin" @click="openLoginDialog(); mobileDrawer = false"><el-icon><User /></el-icon> 登录</div>
        <div class="md-item" v-else @click="handleLogout(); mobileDrawer = false"><el-icon><SwitchButton /></el-icon> 退出登录</div>
      </div>
    </el-drawer>
  </div>

  <!-- 登录/注册弹窗 -->
  <Teleport to="body">
    <Transition name="modal">
      <div v-if="centerDialogVisible" class="auth-overlay" @click.self="resetForm">
        <div class="auth-card" @click.stop>
          <button class="auth-close" @click="resetForm">&times;</button>
          <div class="auth-logo">
            <el-avatar :size="56" :src="getMinioResourceUrl(blogStore.blogConfig.blogAvatar)" />
          </div>
          <div class="auth-tabs">
            <span :class="{ active: title === '登录' }" @click="switchToLogin">登录</span>
            <span :class="{ active: title === '注册' }" @click="switchToRegister">注册</span>
          </div>
          <el-form :model="loginForm" ref="loginFormRef" :rules="title === '登录' ? loginRules : loginRegRules" class="auth-form" @keyup.enter="handleSubmit">
            <el-form-item prop="username" class="auth-item"><el-input v-model="loginForm.username" placeholder="用户名" size="large" /></el-form-item>
            <el-form-item prop="password" class="auth-item"><el-input v-model="loginForm.password" type="password" placeholder="密码" size="large" show-password /></el-form-item>
            <el-form-item v-if="title === '注册'" prop="checkPass" class="auth-item"><el-input v-model="loginForm.checkPass" type="password" placeholder="确认密码" size="large" show-password /></el-form-item>
            <el-button type="primary" size="large" class="auth-btn" :loading="submitLoading" @click="handleSubmit" round>{{ title === '登录' ? '登 录' : '注 册' }}</el-button>
          </el-form>
          <div class="auth-footer">
            <span v-if="title === '登录'">还没有账号？<a @click="switchToRegister">立即注册</a></span>
            <span v-else>已有账号？<a @click="switchToLogin">立即登录</a></span>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { reactive, onMounted, onUnmounted, ref, computed, watch, markRaw } from "vue";
import { useRoute, useRouter } from "vue-router";
import { debounce, getMinioResourceUrl } from "@/utils/tool";
import { ElMessage } from "element-plus";
import { Moon, Sunny, Menu, HomeFilled, Clock, Collection, PriceTag, Picture, ChatDotRound, Link, Guide, User, SwitchButton } from "@element-plus/icons-vue";
import Message from "../../Message/index.vue";
import BlogSearch from "../../BlogSearch/index.vue";
import { useUserStore } from "@/stores/user";
import { useBlogStore } from "@/stores/blog.js";

const blogStore = useBlogStore();
const router = useRouter();
const route = useRoute();
const centerDialogVisible = ref(false);
const mobileDrawer = ref(false);
const title = ref("登录");
const submitLoading = ref(false);

const mobileMenuItems = [
  { index: '/home', label: '主页', icon: markRaw(HomeFilled) },
  { index: '/archives', label: '时间轴', icon: markRaw(Clock) },
  { index: '/category', label: '分类', icon: markRaw(Collection) },
  { index: '/tag', label: '标签', icon: markRaw(PriceTag) },
  { index: '/photoAlbum', label: '相册', icon: markRaw(Picture) },
  { index: '/talk', label: '说说', icon: markRaw(ChatDotRound) },
  { index: '/message/list', label: '留言', icon: markRaw(ChatDotRound) },
  { index: '/link/list', label: '友链', icon: markRaw(Link) },
  { index: '/resources/front', label: '前端推荐', icon: markRaw(Guide) },
  { index: '/resources/back', label: '后端推荐', icon: markRaw(Guide) },
];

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
  if (value.length < 6 || value.length > 20) return callback(new Error("密码长度为6-20位"));
  if (!PASSWORD_REGEX.test(value)) return callback(new Error("密码需包含字母和数字"));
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

const loginFormRef = ref(null);
const loginForm = reactive({ username: "", password: "", checkPass: "", rememberMe: false });

const headerState = reactive({ drawerShow: false, startScrollTop: 0, headerClass: "", activeIndex: 0, scrollTop: 0 });
const getPath = computed(() => route.path);
const isDark = ref(false);

onMounted(() => {
  const savedTheme = localStorage.getItem("theme");
  isDark.value = savedTheme === "dark";
  document.documentElement.classList.toggle("dark", isDark.value);
});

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
    ElMessage.error(error.response?.data?.msg || "操作失败");
  } finally { submitLoading.value = false; }
};

const handleLogout = async () => { await userStore.logout(); ElMessage.success("已退出登录"); router.push("/home"); };
const handleSelect = (val) => router.push(val);

const scroll = debounce(() => {
  let scrollTop = document.documentElement.scrollTop || document.body.scrollTop;
  headerState.scrollTop = scrollTop;
  if (scrollTop <= 50) { headerState.headerClass = "fixed-header"; headerState.startScrollTop = scrollTop; return; }
  headerState.headerClass = headerState.startScrollTop > scrollTop ? "fixed-header" : "hide-header";
  headerState.startScrollTop = scrollTop;
}, 5);

onMounted(() => window.addEventListener("scroll", scroll));
onUnmounted(() => window.removeEventListener("scroll", scroll));
</script>

<style lang="scss" scoped>
::deep(.el-sub-menu__icon-arrow) { display: none !important; }
.nickname { display: inline-block; background: linear-gradient(300deg, #74ebd5 0%, #9face6 100%); border-radius: 50%; width: 30px; height: 30px; font-size: 10px; text-overflow: ellipsis; text-align: center; line-height: 30px; transition: all 0.3s ease; &:hover { transform: rotate(360deg); } }
.sub-avatar { padding: 5px 0 0 10px; display: flex; align-items: center; }
.fixed-header { animation-name: header; animation-duration: 0.8s; animation-fill-mode: forwards; }
.hide-header { animation-name: hideHeader; animation-duration: 0.8s; animation-fill-mode: forwards; }
.flex_r_between { display: flex; justify-content: space-between; align-items: center; }
.flex_r_around { display: flex; justify-content: space-around; align-items: center; gap: 20px; }
.theme-switch { margin-right: 20px; }
.sub-menu { height: 53px; .el-menu-item, .el-sub-menu__title { color: var(--menu-color); height: 53px; line-height: 53px; } .el-menu-item:hover, .el-sub-menu__title:hover { color: var(--primary); } .el-menu-item.is-active { color: var(--primary); } }
::deep(.el-menu--horizontal .el-menu-item:not(.is-disabled):hover),
::deep(.el-menu--horizontal .el-menu-item:not(.is-disabled):focus),
::deep(.el-menu--horizontal > .el-sub-menu .el-sub-menu__title:hover) { background-color: transparent; }

.pc_menu { display: flex; }
.mobile_menu { display: none; }
.mobile-hamburger { cursor: pointer; color: var(--menu-color); padding: 4px; }
.mobile-drawer-content { padding: 16px 0; }
.md-item { padding: 14px 20px; font-size: 15px; color: var(--el-text-color-primary); cursor: pointer; display: flex; align-items: center; gap: 8px; &:active { background: var(--el-fill-color); } }
.md-divider { height: 1px; background: var(--el-border-color-lighter); margin: 8px 16px; }

@media (max-width: 768px) {
  .pc_menu { display: none; }
  .mobile_menu { display: flex; justify-content: space-between; align-items: center; padding: 6px 12px; }
  .mobile-left, .mobile-right { display: flex; align-items: center; gap: 10px; }
}
</style>

<style lang="scss">
.auth-overlay { position: fixed; inset: 0; z-index: 3000; background: rgba(0,0,0,.45); display: flex; align-items: center; justify-content: center; }
.auth-card { width: 400px; max-width: 92vw; background: #fff; border-radius: 16px; padding: 40px 36px 32px; position: relative; box-shadow: 0 20px 60px rgba(0,0,0,.15); animation: authIn .3s ease; }
@keyframes authIn { from { opacity:0; transform:translateY(-20px) scale(.96) } to { opacity:1; transform:translateY(0) scale(1) } }
.auth-close { position: absolute; top: 14px; right: 18px; background: none; border: none; font-size: 24px; color: #bbb; cursor: pointer; &:hover { color: #666; } }
.auth-logo { text-align: center; margin-bottom: 20px; }
.auth-tabs { display: flex; margin-bottom: 28px; border-bottom: 2px solid #f0f0f0;
  span { flex: 1; text-align: center; padding: 10px 0; font-size: 16px; font-weight: 600; color: #999; cursor: pointer; transition: .2s; position: relative;
    &.active { color: var(--primary, #409eff);
      &::after { content:''; position:absolute; bottom:-2px; left:50%; transform:translateX(-50%); width:40px; height:3px; border-radius:2px; background: var(--primary, #409eff); }
    }
  }
}
.auth-form { display: flex; flex-direction: column; gap: 0; }
.auth-item { margin-bottom: 16px; }
.auth-btn { width: 100%; margin-top: 8px; height: 44px; font-size: 16px; }
.auth-footer { text-align: center; margin-top: 20px; font-size: 13px; color: #999; a { color: var(--primary, #409eff); cursor: pointer; &:hover { text-decoration: underline; } } }
.modal-enter-active { transition: opacity .2s; .auth-card { transition: all .25s ease; } }
.modal-leave-active { transition: opacity .2s; .auth-card { transition: all .2s ease; } }
.modal-enter-from, .modal-leave-to { opacity: 0; }
.modal-enter-from .auth-card { transform: translateY(-20px) scale(.96); opacity: 0; }
.modal-leave-to .auth-card { transform: translateY(10px) scale(.98); opacity: 0; }
</style>
