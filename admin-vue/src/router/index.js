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
          title: "menu.home",
        },
        path: "/home",
        name: "home",
        component: () => import("@/views/home/index.vue"),
      },
      {
        meta: {
          title: "menu.route",
        },
        path:'/route',
        name:'route',
        component: () => import("@/views/route/index.vue"),

      },
      {
        meta: {
          title: "menu.center",
        },
        path: "/center",
        name: "center",
        component: () => import("@/views/center/index.vue"),
      },
      {
        path: "/article",
        meta: {
          title: "menu.article",
        },
        reditect: "/article/articleList",
        children: [
      {
        path: "/article/articleList",
        hidden: false,
        meta: {
          title: "menu.articleList",
          icon:'icon-wenzhangliebiaoxiangqing'
        },
        component: () => import("@/views/article/articleList.vue"),
      },
      {
                path: "/article/editArticle",
        hidden: false,
        meta: {
          title: "menu.articleAdd",
          icon:'icon-wenzhangliebiaoxiangqing'
        },
        component: () => import("@/views/article/articleAdd.vue"),
      },
      {
            path: "/article/articleAdd",
        hidden: false,
        meta: {
          title: "menu.articleAdd",
          icon:'icon-wenzhangliebiaoxiangqing'
        },
        component: () => import("@/views/article/articleAdd.vue"),
      },
      {
            path: "/article/labelManagement",
        hidden: false,
        meta: {
          title: "menu.labelManagement",
          icon:'icon-wenzhangliebiaoxiangqing'
        },
        component: () => import("@/views/article/labelManagement.vue"),
      },
       {
            path: "/article/sortManagement",
        hidden: false,
        meta: {
          title: "menu.sortManagement",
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
              title: "menu.user",
              icon: "icon-wenzhangliebiaoxiangqing",
            },
            component: () => import("@/views/system/user/list.vue"),
    },
        {
        path: "/talk",
    meta: {
      title: "menu.talk",
      icon:'icon-wenzhang'
    },
    hidden: false,
    reditect: "/talk/list",
    children:[
      {

        path: "/talk/list",
        hidden: false,
        meta: {
          title: "menu.talkList",
          icon:'icon-wenzhangliebiaoxiangqing'
        },
        component: () => import("@/views/talk/list.vue"),

      },
      {

        path: "/talk/push",
        hidden: false,
        meta: {
          title: "menu.talkPush",
          icon:'icon-wenzhangliebiaoxiangqing'
        },
        component: () => import("@/views/talk/push.vue"),

      }
    ]
  },
  {
        meta: {
      title: "menu.photoAlbum",
      icon:'icon-gerenzhongxin'
    },
    hidden: false,
    path: "/photo",
    meta: {
      title: "menu.photoAlbum",
      icon: "icon-xiangceliebiao"
    },
    redirect: "/photo/photoAlbum",
    children: [
      {
        path: "/photo/photoAlbum",
        name: "photoAlbum",
        component: () => import("@/views/photo/photoAlbum.vue"),
        meta: {
          title: "photo.albumTitle"
        }
      },
      {
        path: "/photo/photoList/:albumId",
        name: "photoList",
        component: () => import("@/views/photo/photoList.vue"),
        meta: {
          title: "photo.photoList"
        }
      }
    ]
  },
   {
      path: "/site",
    meta: {
      title: "menu.site",
      icon:'icon-wenzhang'
    },
    hidden: false,
    reditect: "/site/siteManagement",
    children:[
      {

        path: "/site/siteManagement",
        hidden: false,
        meta: {
          title: "menu.siteManagement",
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
          title: "menu.messageManagement",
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
      title: "login.title",
    },

    component: () => import("@/views/login/Login.vue"),
  },


];
const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;
