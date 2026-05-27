<template>
  <div
    :class="['header_box', headerState.headerClass]"
    :style="{
      background:
        headerState.scrollTop < 50 ? 'transparent' : 'var(--header-bg)',
    }"
  >
    <div class="pc_menu flex_r_between">
      <div class="sub-avatar">
        <el-avatar
          class="el-avatar"
          :src="getMinioResourceUrl(blogStore.blogConfig.blogAvatar)"
        />
        <!-- <i class="iconfont icon-xiaoxi" @click="toggleDrawer"></i> -->
        <Message  type="pc" />
      </div>
      <div class="flex_r_around">
        <BlogSearch />
        <el-menu
          class="sub-menu"
          mode="horizontal"
          :default-active="getPath"
          :ellipsis="false"
          menu-trigger="click"
          @select="(val) => handleSelect(val, 'pc')"
        >
          <el-menu-item index="/home"
            ><i class="iconfont icon-zhuye1"></i> 主页</el-menu-item
          >
          <el-menu-item index="/archives"
            ><i class="iconfont icon-icon"></i> 时间轴</el-menu-item
          >
          <el-menu-item index="/category"
            ><i class="iconfont icon-icon"></i> 分类</el-menu-item
          >
          <el-menu-item index="/tag"
            ><i class="iconfont icon-icon"></i> 标签</el-menu-item
          >
          <el-menu-item index="/photoAlbum"
            ><i class="iconfont icon-icon"></i> 相册</el-menu-item
          >
          <el-menu-item index="/talk"
            ><i class="iconfont icon-icon"></i> 说说</el-menu-item
          >
          <el-menu-item index="/link/list"
            ><i class="iconfont icon-icon"></i> 友链</el-menu-item
          >
          <el-sub-menu index="/resources">
            <template #title>
              <span><i class="iconfont icon-icon"></i> 资源导航</span>
            </template>
            <el-menu-item index="/resources/front">前端推荐</el-menu-item>
            <el-menu-item index="/resources/back">后端推荐</el-menu-item>
          </el-sub-menu>
          <el-menu-item v-if="!userStore.isLogin" @click="openLoginDialog"
            ><i class="iconfont icon-icon"></i> 登录</el-menu-item
          >
          <el-sub-menu v-else>
            <template #title>
              <span class="nickname"> {{ userStore.nickname || "用户" }}</span>
            </template>
            <el-menu-item @click="handleLogout">退出登录</el-menu-item>
          </el-sub-menu>
        </el-menu>
        <div class="theme-switch">
          <el-switch
            v-model="isDark"
            inline-prompt
            :active-icon="Moon"
            :inactive-icon="Sunny"
            @change="toggleTheme"
          />
        </div>
      </div>
    </div>
  </div>

  <!-- 登录/注册弹窗 -->
  <el-dialog
    @close="resetForm"
    v-model="centerDialogVisible"
    :title="title"
    center
    class="login-dialog"
  >
    <el-form
      :model="loginForm"
      ref="loginFormRef"
      :rules="title === '登录' ? loginRules : loginRegRules"
    >
      <el-form-item label="用户名:" prop="username">
        <el-input v-model="loginForm.username" placeholder="请输入用户名">
          <template #prefix>
            <i class="iconfont icon-ziyuanxhdpi"></i>
          </template>
        </el-input>
      </el-form-item>
      <el-form-item label="密码:" prop="password">
        <el-input
          v-model="loginForm.password"
          type="password"
          placeholder="请输入密码"
          show-password
        >
          <template #prefix>
            <i class="iconfont icon-mima"></i>
          </template>
        </el-input>
      </el-form-item>
      <el-form-item v-if="title === '注册'" label="确认密码:" prop="checkPass">
        <el-input
          v-model="loginForm.checkPass"
          type="password"
          placeholder="请再次输入密码"
          show-password
        >
          <template #prefix>
            <i class="iconfont icon-mima"></i>
          </template>
        </el-input>
      </el-form-item>
      <el-form-item>
        <div class="userI">
          <div>
            <el-checkbox v-model="loginForm.rememberMe" label="记住我" />
          </div>
          <div>
            <span>没有账号？</span>
            <span v-if="title !== '注册'" @click="switchToRegister" class="reg"
              >去注册</span
            >
            <span @click="switchToLogin" class="reg" v-if="title !== '登录'"
              >去登录</span
            >
          </div>
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button
          type="primary"
          @click="handleSubmit"
          :loading="submitLoading"
        >
          {{ title === "登录" ? "登 录" : "注 册" }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, onMounted, onUnmounted, ref, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { debounce } from "@/utils/tool";
import { ElMessage } from "element-plus";
import { Moon, Sunny } from "@element-plus/icons-vue";
import Message from "../../Message/index.vue";
import BlogSearch from "../../BlogSearch/index.vue";
import { useUserStore } from "@/stores/user";
import { useBlogStore } from "@/stores/blog.js";
const blogStore = useBlogStore();
const router = useRouter();
const route = useRoute();
const centerDialogVisible = ref(false);
const title = ref("登录");
const submitLoading = ref(false);

// 使用用户Store
const userStore = useUserStore();

// ====== 校验规则 ======

const USERNAME_REGEX = /^[a-zA-Z0-9_]{4,16}$/;
const PASSWORD_REGEX =
  /^(?=.*[a-zA-Z])(?=.*\d)[a-zA-Z\d!@#$%^&*()_+\-|}{\]:;'<>,.?\/]{6,20}$/;

/** 验证用户名 */
const validateUsername = (rule, value, callback) => {
  if (!value) return callback(new Error("请输入用户名"));
  if (!USERNAME_REGEX.test(value))
    return callback(new Error("用户名为4-16位字母、数字或下划线"));
  callback();
};

/** 验证密码 */
const validatePassword = (rule, value, callback) => {
  if (!value) return callback(new Error("请输入密码"));
  if (value.length < 6 || value.length > 20)
    return callback(new Error("密码长度为6-20位"));
  if (!PASSWORD_REGEX.test(value))
    return callback(new Error("密码需包含字母和数字"));
  callback();
};

/** 验证确认密码 */
const validateCheckPass = (rule, value, callback) => {
  if (!value) return callback(new Error("请再次输入密码"));
  if (value !== loginForm.password)
    return callback(new Error("两次输入的密码不一致"));
  callback();
};

// 登录规则
const loginRules = reactive({
  username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
  password: [{ required: true, message: "请输入密码", trigger: "blur" }],
});

// 注册规则
const loginRegRules = reactive({
  username: [
    { required: true, message: "请输入用户名", trigger: "blur" },
    { validator: validateUsername, trigger: "blur" },
  ],
  password: [
    { required: true, message: "请输入密码", trigger: "blur" },
    { validator: validatePassword, trigger: "blur" },
  ],
  checkPass: [
    { required: true, message: "请再次输入密码", trigger: "blur" },
    { validator: validateCheckPass, trigger: "blur" },
  ],
});

// 表单数据
const loginFormRef = ref(null);
const loginForm = reactive({
  username: "",
  password: "",
  checkPass: "",
  rememberMe: false,
});

// 状态
const headerState = reactive({
  drawerShow: false,
  startScrollTop: 0,
  headerClass: "",
  activeIndex: 0,
  scrollTop: 0,
});

const getPath = computed(() => route.path);

// 主题切换
const isDark = ref(false);

onMounted(() => {
  const savedTheme = localStorage.getItem("theme");
  isDark.value = savedTheme === "dark";
  document.documentElement.classList.toggle("dark", isDark.value);
});

const toggleTheme = (val) => {
  document.documentElement.classList.toggle("dark", val);
  localStorage.setItem("theme", val ? "dark" : "light");
};

// ====== 弹窗操作 ======

const openLoginDialog = () => {
  centerDialogVisible.value = true;
};

const switchToRegister = () => {
  title.value = "注册";
  loginFormRef.value?.clearValidate();
};

const switchToLogin = () => {
  title.value = "登录";
  loginFormRef.value?.clearValidate();
};

const resetForm = () => {
  title.value = "登录";
  loginFormRef.value?.resetFields();
  submitLoading.value = false;
};

// ====== 提交表单 ======

const handleSubmit = async () => {
  const valid = await loginFormRef.value.validate().catch(() => false);
  if (!valid) return;

  submitLoading.value = true;

  try {
    if (title.value === "登录") {
      // 调用 Store 登录方法（自动存储 token 和用户信息到 Pinia）
      await userStore.login(loginForm);

      ElMessage.success("登录成功");
      centerDialogVisible.value = false;
      return;
    }

    // 注册逻辑
    // await userStore.register(loginForm)

    // ElMessage.success('注册成功，请登录')
    // title.value = "登录";
    // loginFormRef.value?.resetFields()
  } catch (error) {
    console.error(error);
    ElMessage.error(error.response?.data?.msg || "操作失败");
  } finally {
    submitLoading.value = false;
  }
};

// 退出登录
const handleLogout = async () => {
  await userStore.logout();
  ElMessage.success("已退出登录");
  router.push("/home");
};

// 导航
const handleSelect = (val) => router.push(val);

// 滚动监听
const scroll = debounce(() => {
  let scrollTop = document.documentElement.scrollTop || document.body.scrollTop;
  headerState.scrollTop = scrollTop;

  if (scrollTop <= 50) {
    headerState.headerClass = "fixed-header";
    headerState.startScrollTop = scrollTop;
    return;
  }
  if (headerState.startScrollTop > scrollTop) {
    headerState.headerClass = "fixed-header";
  } else {
    headerState.headerClass = "hide-header";
  }
  headerState.startScrollTop = scrollTop;
}, 5);

onMounted(() => window.addEventListener("scroll", scroll));
onUnmounted(() => window.removeEventListener("scroll", scroll));
</script>

<style lang="scss" scoped>
:deep(.el-sub-menu__icon-arrow) {
  display: none;
}
.nickname {
  display: inline-block;
  background: linear-gradient(300deg, #74ebd5 0%, #9face6 100%);
  border-radius: 50%;
  width: 30px;
  height: 30px;
  font-size: 10px;
  text-overflow: ellipsis;
  text-align: center;
  line-height: 30px;
  transition: all 0.3s ease;
  &:hover {
    transform: rotate(360deg);
  }
}
.userI {
  width: 100%;
  display: flex;
  div:nth-child(2) {
    text-align: right;
    .reg {
      cursor: pointer;
      &:hover {
        color: rgb(15, 156, 222);
      }
    }
  }
  div {
    flex: 1;
  }
}
.sub-avatar {
  padding: 5px 0 0 10px;
  display: flex;
  align-items: center;
}
.fixed-header {
  animation-name: header;
  animation-duration: 0.8s;
  animation-fill-mode: forwards;
}
.hide-header {
  animation-name: hideHeader;
  animation-duration: 0.8s;
  animation-fill-mode: forwards;
}
.flex_r_between {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.flex_r_around {
  display: flex;
  justify-content: space-around;
  align-items: center;
  gap: 20px;
}
.theme-switch {
  margin-right: 20px;
}
.el-button {
  width: 80%;
  background: linear-gradient(300deg, #9face6 0%, #74ebd5 100%) !important;
  border: none;
  transition: all 0.3s ease;
  &:hover {
    transform: translateY(-3px);
  }
}
.sub-menu {
  height: 53px;
  .el-menu-item,
  .el-sub-menu__title {
    color: var(--menu-color);
    height: 53px;
    line-height: 53px;
  }
  .el-menu-item:hover,
  .el-sub-menu__title:hover {
    color: var(--primary);
  }
  .el-menu-item.is-active {
    color: var(--primary);
  }
}
::deep(.el-menu--horizontal .el-menu-item:not(.is-disabled):hover),
::deep(.el-menu--horizontal .el-menu-item:not(.is-disabled):focus) {
  background-color: transparent;
}
::deep(.el-menu--horizontal > .el-sub-menu .el-sub-menu__title:hover) {
  background-color: transparent;
}
</style>

/* 隐藏 el-sub-menu 默认的下拉箭头 */
:::deep(.el-sub-menu__icon-arrow) {
  display: none !important;
}

<!-- 全局样式：登录弹窗移动端全屏 -->
<style lang="scss">
.login-dialog {
  @media (max-width: 750px) {
    width: 100vw !important;
    height: 100vh !important;
    margin: 0 !important;
    border-radius: 0 !important;
    .el-dialog__body {
      padding: 20px !important;
    }
    .el-dialog__header {
      padding: 15px 20px 10px !important;
    }
  }
}
</style>
