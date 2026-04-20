import { createRouter, createWebHistory } from "vue-router";

export const routes = [
  {
    path: "/",
    name: "layout",
    component: () => import("@/views/layout/Layout.vue"),
    redirect: "/home",
    children: [
      {
        meta: {
          title: "首页",
        },
        path: "/home",
        name: "home",
        component: () => import("@/views/home/index.vue"),
      },
      {
        meta: {
          title: "路由背景",
        },
        path:'/route',
        name:'route',
        component: () => import("@/views/route/index.vue"),

      },
      {
        meta: {
          title: "个人中心",
        },
        path: "/center",
        name: "center",
        component: () => import("@/views/center/index.vue"),
      },
      {
        path: "/article",
        meta: {
          title: "文章",
        },
        reditect: "/article/articleList",
        children: [
      {
        path: "/article/articleList",
        hidden: false,
        meta: {
          title: "文章列表",
          icon:'icon-wenzhangliebiaoxiangqing'
        },
        component: () => import("@/views/article/articleList.vue"),
      },
      {
                path: "/article/editArticle",
        hidden: false,
        meta: {
          title: "编辑文章",
          icon:'icon-wenzhangliebiaoxiangqing'
        },
        component: () => import("@/views/article/articleAdd.vue"),
      },
      {
            path: "/article/articleAdd",
        hidden: false,
        meta: {
          title: "新增文章",
          icon:'icon-wenzhangliebiaoxiangqing'
        },
        component: () => import("@/views/article/articleAdd.vue"),
      },
      {
            path: "/article/labelManagement",
        hidden: false,
        meta: {
          title: "标签管理",
          icon:'icon-wenzhangliebiaoxiangqing'
        },
        component: () => import("@/views/article/labelManagement.vue"),
      },
       {
            path: "/article/sortManagement",
        hidden: false,
        meta: {
          title: "分类管理",
          icon:'icon-wenzhangliebiaoxiangqing'
        },
        component: () => import("@/views/article/sortManagement.vue"),
      }
    ],
      },
    {
              path: "/system/user/list",
            hidden: false,
            meta: {
              title: "用户管理",
              icon: "icon-wenzhangliebiaoxiangqing",
            },
            component: () => import("@/views/system/user/list.vue"),
    },
        {
        path: "/talk",
    meta: {
      title: "说说",
      icon:'icon-wenzhang'
    },
    hidden: false,
    reditect: "/talk/list",
    children:[
      {

        path: "/talk/list",
        hidden: false,
        meta: {
          title: "说说列表",
          icon:'icon-wenzhangliebiaoxiangqing'
        },
        component: () => import("@/views/talk/list.vue"),

      },
      {

        path: "/talk/push",
        hidden: false,
        meta: {
          title: "发布说说",
          icon:'icon-wenzhangliebiaoxiangqing'
        },
        component: () => import("@/views/talk/push.vue"),

      }
    ]
  },
  {
        meta: {
      title: "相册",
      icon:'icon-gerenzhongxin'
    },
    hidden: false,
    path: "/photo",
    meta: {
      title: "相册",
      icon: "icon-xiangceliebiao"
    },
    redirect: "/photo/photoAlbum",
    children: [
      {
        path: "/photo/photoAlbum",
        name: "photoAlbum",
        component: () => import("@/views/photo/photoAlbum.vue"),
        meta: {
          title: "相册管理"
        }
      },
      {
        path: "/photo/photoList/:albumId",
        name: "photoList",
        component: () => import("@/views/photo/photoList.vue"),
        meta: {
          title: "照片列表"
        }
      }
    ]
  },
   {
      path: "/site",
    meta: {
      title: "网站管理",
      icon:'icon-wenzhang'
    },
    hidden: false,
    reditect: "/site/siteManagement",
    children:[
      {

        path: "/site/siteManagement",
        hidden: false,
        meta: {
          title: "网站信息管理",
          icon:'icon-wenzhangliebiaoxiangqing'
        },
        component: () => import("@/views/site/siteManagement.vue"),

      },
      // {

      //   path: "/site/headerManagement",
      //   hidden: false,
      //   meta: {
      //     title: "背景管理",
      //     icon:'icon-wenzhangliebiaoxiangqing'
      //   },
      //   component: () => import("@/views/site/headerManagement.vue"),
      // },
      {
          path: "/site/messageManagement",
        hidden: false,
        meta: {
          title: "留言管理管理",
          icon:'icon-wenzhangliebiaoxiangqing'
        },
        component: () => import("@/views/site/messageManagement.vue"),
      },
        {
    path:"/:matchPath(.*)",
    name:'404',
       hidden: true,
    component:()=>import('@/views/notfound/404.vue')
  }
    ]
  }
    ],
  },
  {
    path:'/weather',
    name:'weather',
    component:()=>import('@/views/weather/index.vue')
  },
  {
    path: "/login",
    name: "login",
    meta: {
      title: "登录",
    },

    component: () => import("@/views/login/Login.vue"),
  },


];
const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;
