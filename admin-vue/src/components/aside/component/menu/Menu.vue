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
      title: "menu.home",
      icon: "icon-index-copy",
    },
    path: "/home",
    name: "home",
    component: () => import("@/views/home/index.vue"),
  },

    {
        meta: {
          title: "menu.route",
                    icon: "icon-wenzhangliebiaoxiangqing",
        },
        path:'/route',
        name:'route',
        component: () => import("@/views/route/index.vue"),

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
    meta: {
      title: "menu.center",
      icon:'icon-gerenzhongxin'
    },
    hidden: false,
    path: "/center",
    name: "center",
    component: () => import("@/views/center/index.vue"),
  },
  {
        meta: {
      title: "menu.photoAlbum",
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
      title: "menu.article",
      icon:'icon-wenzhang'
    },
    hidden: false,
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

      },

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
      {
          path: "/site/messageManagement",
        hidden: false,
        meta: {
          title: "menu.messageManagement",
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
