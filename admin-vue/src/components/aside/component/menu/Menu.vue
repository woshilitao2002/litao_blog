<template >

    <el-menu
    :router="true"
    :default-active="route.path"
    class="el-menu-vertical-demo"
    :persistent="true"
    :collapse="isCollapse"
    @open="handleOpen"

  >
    <SidebarItem
      v-for="(item, index) in menu"
      :key="item.path + index"
      :item="item"
      :base-path="item.path"
    />
  </el-menu>

</template>

<script setup>
import { useRoute } from "vue-router";
import SidebarItem from "./SidebarItem.vue";
import { defineProps, ref } from "vue";
const route = useRoute();
const menu = ref([
  {
    hidden: false,
    meta: {
      title: "首页",
      icon: "icon-index-copy",
    },
    path: "/home",
    name: "home",
    component: () => import("@/views/home/index.vue"),
  },

    {
        meta: {
          title: "路由背景",
                    icon: "icon-wenzhangliebiaoxiangqing",
        },
        path:'/route',
        name:'route',
        component: () => import("@/views/route/index.vue"),

      },
//   {
//      hidden: false,
//          meta: {
//       title: "天气预报",
//       icon: "icon-index-copy",

//     },
//               path: "/weather",
//     name: "weather",
// component:''
//   },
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
    meta: {
      title: "个人中心",
      icon:'icon-gerenzhongxin'
    },
    hidden: false,
    path: "/center",
    name: "center",
    component: () => import("@/views/center/index.vue"),
  },
  {
        meta: {
      title: "相册",
      icon:'icon-gerenzhongxin'
    },
    hidden: false,
    path: "/photo/photoAlbum",
    name: "photoAlbum",
    component: () => import("@/views/photo/photoAlbum.vue"),
  },
  {
    path: "/article",
    meta: {
      title: "文章",
      icon:'icon-wenzhang'
    },
    hidden: false,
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

      },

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
      }
    ]
  }
]);
const props = defineProps({
  isCollapse: {
    type: Boolean,
    default: false,
  },
});
const handleOpen = (key, keyPath) => {
  console.log(key, keyPath,"打开");
};

</script>

<style lang="scss" scoped>
.el-menu-vertical-demo {
  border: none;
  height: 100%;
  width: 100%;
  background-color: var(--aside-bg-colors);
}
</style>