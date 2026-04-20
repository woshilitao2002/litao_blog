import router from "@/router/index";
import { getToken } from "@/utils/Cookie";
import userStore from "@/store/userStore";
import NProgress from "nprogress";
import "nprogress/nprogress.css";
NProgress.configure({ showSpinner: false });
//前端白名单路由
const whiteList = ["/login"];
router.beforeEach((to, from, next) => {
  const store = userStore();
  NProgress.start();
  if (getToken()) {
    if (to.path === "/login" || to.path === "/") {
      next("/");
    } else {
      //判断当前用户信息是否存在
      if (store.userInfo === "") {
        console.log("获取用户信息");

        store.getInfos().then(() => {
          next();
        });
      }
      else{
         next()
      }
    }
  } else {
    if (whiteList.includes(to.path)) {
      next();
      NProgress.done();
    } else {
      next("/login");
      NProgress.done();
    }
  }
});
router.afterEach((to) => {
  NProgress.done();
  console.log(to,"2");
  if(to.meta.title){

document.title=to.meta.title+"-"+document.title;
  }
  else{
document.title=document.title;

  }
});
