import axios from "axios";
import {
  getToken,
  getRefreshToken,
  setRefreshToken,
  setToken,
  removeToken,
  removeRefreshToken
} from "@/utils/Cookie";
import router from '@/router'  // 导入router实例
import userStore from '@/store/userStore'

const http = axios.create({
  baseURL: import.meta.env.VITE_APP_API_URL,
  timeout: 60000,
});

// 标记是否正在刷新token
let isRefreshing = false;
// 存储等待刷新token的请求队列
let requestQueue = [];

// 请求拦截器
http.interceptors.request.use(config => {
  const token = getToken();
  const url = config.url;

  // Sa-Token 格式：直接传原始 Token，不拼 Bearer 前缀
  if (token) {
    config.headers.Authorization = token;
  }

  return config;
}, error => {
  return Promise.reject(error);
});

// 刷新token
const refreshTokens = async () => {
  try {
    //获取短token
    const refreshToken = getRefreshToken();
    if (!refreshToken) {
      throw new Error('无刷新令牌');
    }
//后端开始刷新新的token生成一个短token和一个长token
    const res = await http.get(`/user/refresh/${refreshToken}`);
    if (res.code === 200) {
      // 更新token和refreshToken
      setToken(res.token);
      setRefreshToken(res.refreshToken);

      // 通知所有等待的请求继续执行
      requestQueue.forEach(cb => cb(res.token));
      // 清空请求队列
      requestQueue.length = 0;

      return res.token;
    } else {
      throw new Error('刷新令牌失败');
    }
  } catch (error) {
    // 刷新失败，清空所有token并跳转到登录页
    removeToken();
    removeRefreshToken();
    userStore().setUserInfo(null);

    // 通知所有等待的请求失败
    requestQueue.forEach(cb => cb(Promise.reject(error)));
    // 清空请求队列
    requestQueue.length = 0;

    throw error;
  }
};
// 响应拦截器
let last401Time = 0;
http.interceptors.response.use(response => {
  return response.data;
}, async error => {
  const { response, config } = error;
  if (response) {
    // 401：未授权，清 token 并跳转登录（2s 内只弹一次消息）
    if (response.status === 401) {
      removeToken();
      removeRefreshToken();
      userStore().setUserInfo(null);
      if (router.currentRoute.value.path !== '/login') {
        if (Date.now() - last401Time > 2000) {
          ElMessage.error('登录已过期，请重新登录');
          last401Time = Date.now();
        }
        router.replace('/login');
      }
      return Promise.reject(error);
    }

    // 403：token过期，尝试刷新token
    if (response.status === 403) {
      // 如果不是正在刷新token
      if (!isRefreshing) {
        isRefreshing = true;
        try {
          // 刷新token
          const newToken = await refreshTokens();

          // 更新当前请求的token并重新发送
          config.headers.Authorization = `Bearer ${newToken}`;
          isRefreshing = false;
          return http(config);
        } catch (refreshError) {
          isRefreshing = false;
          // 刷新失败，跳转到登录页
          router.push('/login');
          ElMessage.error('登录已过期，请重新登录');
          return Promise.reject(refreshError);
        }
      } else {
        // 如果正在刷新token，将请求加入队列
        return new Promise((resolve, reject) => {
          requestQueue.push((token) => {
            if (token) {
              config.headers.Authorization = `Bearer ${token}`;
              resolve(http(config));
            } else {
              reject(new Error('刷新令牌失败'));
            }
          });
        });
      }
    }
  }

  // 其他错误处理
  ElMessage.error(response?.data?.msg || '请求失败');
  return Promise.reject(error);
});

export default http;