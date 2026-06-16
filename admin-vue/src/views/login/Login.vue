<template>
  <div class="login">
    <vue-particles
      id="tsparticles"
    :key="isDark"
      :particlesInit="particlesInit"
      :particlesLoaded="particlesLoaded"
      :options="options"
    />
    <div class="img">
      <titleIcon />
    </div>
    <div class="switch">
 <div class="dropdown">
    <el-dropdown @command="changeLang" >
        <ArtSvgIcon  height="30" icon="ri:translate-2" />
    <template #dropdown>
      <el-dropdown-menu >
        <el-dropdown-item command="zh">{{ t('login.langZh') }}</el-dropdown-item>
        <el-dropdown-item command="en">{{ t('login.langEn') }}</el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
  </div>
 <div> <themSwitch @changeThemeEvent="changeTheme"  :isDark="isDark" /></div>


    </div>
    <div class="form-login">
<div style="width: 100%;height: 80px;">
<svg t="1762061605310" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="8275" width="80" height="80"><path d="M84.05821 959.255884S297.383295 57.691097 928.686032 0c0 0-20.502963 341.480389-201.965972 479.486542 0 0-34.030206 46.096318 73.339335 32.097743 0 0-12.77311 153.512992-201.965972 191.832323 0 0-28.986948 28.986948 55.240168 31.90921 0 0-89.081841 137.534821-312.257775 63.912685 0 0 89.741706-217.425678 165.296305-287.654218A2211.397777 2211.397777 0 0 0 120.727877 943.136313s-15.695372 36.669668-36.669667 16.166704z" fill="#E31637" p-id="8276"></path></svg>
</div>
      <h2 class="h2">{{ t('title') }}</h2>
      <el-form :model="form" ref="loginRef" :rules="loginRules">
        <el-form-item prop="username">
          <el-input input-style="border:20px" size="large" :placeholder="t('login.username')" v-model="form.username">
                <template #prefix>
          <i class="iconfont icon-yonghuming"></i>
          </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input :show-password="true"  size="large" :placeholder="t('login.password')" v-model="form.password">
                      <template #prefix>
             <i class="iconfont icon-mima"></i>
          </template>
          </el-input>
        </el-form-item>
         <el-form-item prop="code">
  <el-input
    v-model="form.code"
    size="large"
    style="width: 63%;"
    :placeholder="t('login.code')"
  >
    <template #prefix>
      <i class="iconfont icon-yanzhengyanzhengma"></i>
    </template>
  </el-input>
  <div class="login-code" ref="codeContainer">
 <img
  ref="codeImage"
  @click="refreshCode"
  style="cursor: pointer; vertical-align: middle; overflow-clip-margin: content-box; overflow: clip"
  :title="t('login.refreshCode')"
  :alt="t('login.codeAlt')"
  width="100%"
  height="100%"
  v-show="form.uuid"
/>
    <!-- 加载占位符 -->
    <!-- <div   v-show="!form.uuid" class="code-placeholder">
      <i class="iconfont icon-loading" style="font-size: 24px;"></i>
    </div> -->
  </div>
</el-form-item>
        <el-form-item class="button">
          <el-button :loading="loading" :disabled="loading"  style="width: 100%;" type="primary" @click="login">
            <span v-if="!loading">{{ t('btn.login.title') }}</span>
            <span v-else>{{ t('login.logging') }}</span>
          </el-button>
        </el-form-item>
        <el-form-item style="position: relative;color: #676767;">
            <el-checkbox   v-model="rememberMe">
{{ t('prompt.title') }}
        </el-checkbox>
        <!-- <div style="position: absolute;right: 0;">没有账号?<span  class="line">去注册</span></div> -->
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import titleIcon from '@/assets/svg/title.svg?component'
import { onMounted, ref, reactive, onBeforeUnmount,watch } from "vue";
import {setToken} from '@/utils/Cookie'
import { ElMessage, ElLoading  } from 'element-plus'
import {useRouter} from 'vue-router'
import {setEncrypt,decrypt} from '@/utils/jsencrypt'
import option from '@/utils/option.js'
import themStore from '@/store/themStore'
import Cookies from 'js-cookie'
import { getCode,Login } from '@/api/Login';
import { loadSlim } from "tsparticles-slim";
import userStore from '@/store/userStore'
import { useI18n } from 'vue-i18n'

// 解构出 locale (当前语言) 和 t (翻译函数，如果在 script 中需要用到翻译)
const { locale, t } = useI18n()
const userstore=userStore()
const store=themStore()
const router=useRouter()
const rememberMe = ref(false);
const form = ref({
  username: "",
  password: "",
  code: "",
  uuid: ''
});
const codeImage = ref(null);
const codeContainer = ref(null);
const codeObserver = ref(null);
const loading = ref(false);
const loginRef = ref(null);
const loadingInstance = ElLoading.service(
  {
    lock: true,
    text: `加载中`,
    background: 'rgba(0, 0, 0, 1)',
  }
)
const loginRules = reactive({
  username: [{ required: true, trigger: "blur", message: t('login.requiredUsername') }],
  password: [{ required: true, trigger: "blur", message: t('login.requiredPassword') }],
  code: [{ required: true, trigger: "change", message: t('login.requiredCode') }]
});
const changeLang=(lang)=>{
  locale.value=lang;
  userstore.setLanguage(lang)
}
const login = () => {
  loginRef.value.validate(valid => {
    if (valid) {
        if(rememberMe.value)
        {
            Cookies.set("username",form.value.username,{expires:30})
            Cookies.set("password",setEncrypt(form.value.password),{expires:30})
            Cookies.set("rememberMe",rememberMe.value,{expires:30})

        }
        else{
          Cookies.remove("username")
          Cookies.remove("password")
          Cookies.remove("rememberMe")
        }


      loading.value = true;
        Login(form.value).then(res=>{
            // 添加状态判断，确保登录真正成功
            if(res && res.code === 200 && res.token) {
                setToken(res.token)
                // 保存权限信息
                userstore.setPermissions(res.permissions || [])
                userstore.setRoles(res.roles || [])

                ElMessage({
                    message: t('prompt.loginSuccess'),
                    type: 'success',
                })

                // 延迟跳转，确保成功消息有时间显示
                setTimeout(() => {
                    router.replace('/')
                }, 500)
            } else {
                // 登录失败的情况
                ElMessage.error(res?.msg || t('prompt.loginFailed'));
            }

            loading.value = false
            getCodes();

        }).catch(error=>{
          loading.value = false;
          ElMessage.error(error?.response?.data?.msg || t('prompt.loginFailed'));
          getCodes();
        })
    }
  });
};



const particlesInit = async (engine) => {
  await loadSlim(engine);
};
const isDark=ref(store.them==='dark'?true:false)


const changeTheme = () => {
  const newTheme = store.them === 'dark' ? null : 'dark'
  store.setThem(newTheme)
  isDark.value = newTheme === 'dark'
  Darks()
}
// 粒子参数
const options = ref(option);

// 判断当前背景
const Darks = () => {

  if (isDark.value) {
    options.value.particles.color.value = "#FF69B4";
    options.value.particles.links.color = "#FF69B4";

  } else {
    options.value.particles.color.value = "#000000";
    options.value.particles.links.color = "#000000";

  }
};

// 获取验证码
const getCodes = async () => {
  try {
    const res = await getCode();
    if (res && res.base64 && res.uuid) {
      codeImage.value.src = "data:image/png;base64," + res.base64;
      form.value.uuid = res.uuid;
      loadingInstance.close()
    }
  } catch (error) {

  }
};

// 刷新验证码
const refreshCode = () => {
  form.value.code = '';
  getCodes();
};

// 初始化 Intersection Observer
const initCodeObserver = () => {
  codeObserver.value = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        getCodes();
        codeObserver.value.unobserve(entry.target);
      }
    });
  }, {
    rootMargin: '100px',
    threshold: 0.01
  });
};

const getCookie=()=>{
  const username=Cookies.get("username")
  const password=Cookies.get("password")
  const rememberMes=Cookies.get("rememberMe")
  form.value.username=username===undefined?form.value.username:username
  form.value.password=password===undefined?form.value.password:decrypt(password)
  rememberMe.value=rememberMes===undefined?false:Boolean(rememberMes)
}

onMounted(() => {


  Darks();
  initCodeObserver();
getCookie()
  // 开始观察验证码容器
  if (codeContainer.value) {
    codeObserver.value.observe(codeContainer.value);
  }
});

onBeforeUnmount(() => {
  // 组件卸载时取消观察
  if (codeObserver.value) {
    codeObserver.value.disconnect();
  }
});
// watch(()=>store.them,(newValue)=>{
//   isDark.value=newValue==='dark'?true:false
// },{immediate:true})
</script>

<style lang="scss" scoped>
@import url('./style/login.scss');
</style>
