<template>
  <HeaderHome />
  <div class="home_center_box">
    <el-row :gutter="[16, 16]">
      <!-- 左侧文章列表 -->
      <el-col :xs="24" :sm="18">
        <template v-if="articleList.length > 0">
          <el-col
            v-for="(item, index) in articleList"
            :key="item.blogArticle.id"
          >
            <el-card>
              <el-skeleton :loading="loading" animated>
                <template #template>
                  <skeleteonTemplate />
                </template>
                <template #default>
                  <!-- 实际文章列表 -->
                  <skeletonDefalut :index="index" :data="item" />
                </template>
              </el-skeleton>
            </el-card>
          </el-col>
        </template>
        <template v-else>
          <el-col v-for="index in 3" :key="index">
            <el-card>
              <el-skeleton animated>
                <template #template>
                  <skeleteonTemplate />
                </template>
              </el-skeleton>
            </el-card>
          </el-col>
        </template>

        <div class="pagination-container">
          <el-pagination
            v-model:current-page="params.pageNum"
            v-model:page-size="params.pageSize"
            layout=" prev, pager, next"
            :total="totalArticles"
            @current-change="change"
            background
          ></el-pagination>
        </div>
      </el-col>

      <!-- 右侧边栏 -->
      <el-col :xs="24" :sm="6">
        <!-- 右侧边栏骨架屏，快速显示，不阻塞LCP -->
        <SidebarSkeleton v-if="!isSidebarLoaded" />

        <!-- 右侧边栏实际内容，延迟加载以优化LCP -->
        <template v-else>
          <el-col
            ><el-card>
              <div
                class="info-bakcground"
                :style="{
                  backgroundImage: `url(${urlConfig.getUrl(
                    blogConfig.avatarBg
                  )})`,
                }"
              ></div>
              <div class="info-avator">
                <span
                  class="avator"
                  :style="{
                    backgroundImage: `url(${urlConfig.getUrl(
                      blogConfig.avatarBg
                    )})`,
                  }"
                ></span>
                <span class="text">{{ blogConfig.blogName }}</span>
              </div>
              <div class="info-text">{{ blogConfig.personalTagline }}</div>
              <!-- <div class="common-menu">
                <ul class="common-menu-list">
                  <li>
                    <p>文章</p>
                    <p>01</p>
                  </li>
                  <li>
                    <p>分类</p>
                    <p>1</p>
                  </li>
                  <li>
                    <p>标签</p>
                    <p>111</p>
                  </li>
                </ul>
              </div> -->
              <div class="git-ee">
                <span
                  class="button-animated git-ee__item"
                  @click="locations(blogConfig.giteeUrl)"
                >
                  <i class="iconfont icon-gitee1"></i>
                  My Gitee
                </span>
              </div>
              <div class="personal-link">
                <ul>
                  <li>
                    <a :href="blogConfig.bilibiliUrl" target="_blank"
                      ><i class="iconfont icon-bilibili1"></i
                    ></a>
                  </li>
                  <li>
                    <el-popover placement="top-start" trigger="hover">
                      <template #reference>
                        <i class="iconfont icon-QQ"></i>
                      </template>

                      <div>
                        <el-image
                          style="width: 100%; height: 100%"
                          :src="qqImageUrl"
                          :preview-src-list="qqPreviewList"
                          preview-teleported
                          fit="fill"
                        ></el-image>
                      </div>
                    </el-popover>
                  </li>
                  <li>
                    <el-popover placement="top-start" trigger="hover">
                      <template #reference>
                        <i class="iconfont icon-weixin"></i>
                      </template>

                      <div>
                        <el-image
                          style="width: 100%; height: 100%"
                          :src="qqImageUrl"
                          :preview-src-list="qqPreviewList"
                          preview-teleported
                          fit="fill"
                        ></el-image>
                      </div>
                    </el-popover>
                  </li>
                  <li>
                    <a :href="blogConfig.githubUrl" target="_blank"
                      ><i class="iconfont icon-github-fill"></i
                    ></a>
                  </li>
                </ul>
              </div> </el-card
          ></el-col>
          <el-col
            ><el-card>
              <div class="card-title">
                <i class="iconfont icon-gonggao"></i><span>公告</span>
              </div>
              <div>
                <span>{{ blogConfig.blogAccount }}</span>
              </div>
            </el-card></el-col
          >
          <el-col
            ><el-card>
              <div class="card-title">
                <i class="iconfont icon-jiaoliu"></i><span>交流</span>
              </div>
              <div>
                <div class="card-image demo-image__preview">
                  <el-image
                    style="width: 100px; height: 100px"
                    :src="qqImageUrl"
                    :zoom-rate="1.2"
                    :max-scale="7"
                    :min-scale="0.2"
                    :preview-src-list="qqPreviewList"
                    preview-teleported
                    show-progress
                    :initial-index="4"
                    fit="cover"
                  />
                </div>
              </div> </el-card
          ></el-col>
          <el-col
            ><el-card>
              <div class="card-title">
                <i class="iconfont icon-biaoqian"></i><span>标签</span>
              </div>
              <div class="tag-list-wrap">
                <span
                  v-for="(tag, index) in tagList"
                  :key="tag.id || `${tag.tagName}-${index}`"
                  class="tag-item"
                  :style="getTagStyle(tag, index)"
                  @click="toTag(tag)"
                >
                  {{ tag.tagName }}
                </span>
              </div>
            </el-card></el-col
          >
          <el-col
            ><el-card>
              <div class="card-title">
                <i class="iconfont icon-approval"></i><span>网站咨询</span>
              </div>
              <div class="site-stats-wrap">
                <div class="site-stat-item">
                  <span class="site-stat-label">文章数目</span>
                  <span class="site-stat-value">{{
                    siteStats.articleCount
                  }}</span>
                </div>
                <div class="site-stat-item">
                  <span class="site-stat-label">运行时间</span>
                  <span class="site-stat-value"
                    >{{ siteStats.runningDays }} 天</span
                  >
                </div>
                <div class="site-stat-item">
                  <span class="site-stat-label">访问次数</span>
                  <span class="site-stat-value"
                    >{{ siteStats.visitCountW }} 人</span
                  >
                </div>
              </div>
            </el-card></el-col
          >
        </template>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, getCurrentInstance, computed,onBeforeUnmount } from "vue";
import { View } from "@element-plus/icons-vue";
import HeaderHome from "../../components/HeaderHome/index.vue";
import skeletonDefalut from "./component/skeletonDefault/index.vue";
import skeleteonTemplate from "./component/skeletonTemplate/index.vue";
import SidebarSkeleton from "../../components/Skeleton/SidebarSkeleton.vue";
import { articleApi } from "../../api/articleApi";
import { categoryApi } from "../../api/categoryApi";
import { tagApi } from "../../api/tagApi";
import { blogInfo, getSiteStats } from "../../api/blogInfo";
import { useBlogStore } from "../../stores/blog";
import { useRouter } from "vue-router";
const store = useBlogStore();
const router = useRouter();
const visible = ref(false);
const loading = ref(true);
const showPreview = ref(true);
const isSidebarLoaded = ref(false); // 控制右侧边栏是否加载

// 文章列表数据
const articleList = ref([]);
//博客信息
const blogConfig = ref({});
const siteStats = ref({
  articleCount: 0,
  runningDays: 0,
  visitCountW: 0,
});

const totalArticles = ref(0);

// 分类和标签数据
const categoryList = ref([]);
const tagList = ref([]);
const params = ref({
  pageNum: 1,
  pageSize: 5,
});
const { proxy } = getCurrentInstance();
const qqImageUrl = computed(() => {
  if (!blogConfig.value.qq) {
    return "";
  }
  return proxy.urlConfig.getUrl(blogConfig.value.qq);
});
const qqPreviewList = computed(() => {
  if (!qqImageUrl.value) {
    return [];
  }
  return [qqImageUrl.value];
});
const tagColorPalette = [
  "#67c23a",
  "#409eff",
  "#e6a23c",
  "#f56c6c",
  "#909399",
  "#9c27b0",
  "#00acc1",
  "#ff7043",
];

const getTagStyle = (tag, index) => {
  const seed = Number(tag.id || index);
  const color = tagColorPalette[seed % tagColorPalette.length];
  return {
    borderColor: color,
    color,
    backgroundColor: `${color}1A`,
  };
};
const getTag = async () => {
  try {
    const res = await tagApi.getTagList();
    tagList.value = Array.isArray(res?.data) ? res.data : [];
  } catch (error) {
    tagList.value = [];
    console.error("获取标签失败:", error);
  }
};
// 获取文章列表数据
const getArticleList = async () => {
  try {
    loading.value = true;
    const query = { pageNum: params.value.pageNum, pageSize: params.value.pageSize };
    const response = await articleApi.getArticleList(query);
    articleList.value = response?.data?.records || [];
    totalArticles.value = response?.data?.total || 0;
  } catch (error) {
    console.error("获取文章列表失败:", error);
  } finally {
    loading.value = false;
  }
};
//获取博客配置信息
const getBlogInfo = async () => {
  const res = await blogInfo();
  console.log(res.data, "博客信息");
  blogConfig.value = res.data;
  store.setBlogConfig(res.data);
};
const locations = (giteeUrl) => {
  if (!giteeUrl) {
    return;
  }
  window.open(giteeUrl, "_blank", "noopener,noreferrer");
};
const fetchSiteStats = async () => {
  try {
    const res = await getSiteStats();
    if (res && res.data) {
      siteStats.value = {
        articleCount: res.data.articleCount ?? 0,
        runningDays:
          proxy.daysExact(
            proxy.dateFormatYmd(blogConfig.value.createTime, "YYYY-MM-DD")
          ) ?? 0,
        visitCountW: res.data.visitCountW ?? 0,
      };
    }
  } catch (error) {
    siteStats.value = {
      articleCount: 0,
      runningDays: 0,
      visitCountW: 0,
    };
    console.error("获取网站统计失败:", error);
  }
};
const toTag = (tag) => {
  router.push({
    path: "/articleList",
    query: {
tagId: tag.id, tagName: tag.tagName, type:'tag'
    },
  });
};
const change = (evt) => {
  params.value.pageNum = evt;
  getArticleList();
};
onMounted(async () => {

  console.log("主页生命周期");


  await Promise.all([getArticleList(), getBlogInfo()]);


  isSidebarLoaded.value = true;

  setTimeout(() => {
    getTag();
    fetchSiteStats();
  }, 500);
});
onBeforeUnmount(()=>{
  console.log("主页销毁");

})
</script>

<style scoped lang="scss">
.home_center_box {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}
.el-card {
  border: none;
  cursor: pointer;
}
.el-card:hover {
  scale: 1.05;
  transition: scale 0.3s ease;
}
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
.info-bakcground {
  height: 10rem;
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background-repeat: no-repeat;
  background-position: center center;
  background-size: 100% 100%;
}
.info-avator {
  position: relative;
  span:nth-child(1) {
    display: inline-block;
    height: 50px;
    width: 50px;
    background-repeat: no-repeat;
    background-position: center center;
    background-size: 100% 100%;
    border-radius: 50%;
    margin-top: -25px;
    margin-left: 5px;
  }
  span:nth-child(2) {
    display: inline-block;
    position: absolute;
    left: 65px;
  }
}

:deep(.el-card__body) {
  padding: 0 !important;
}
.info-text {
  padding: 8px;
  font-size: 1em;
  font-family: DYBlack, serif;
}
.common-menu {
  font-size: 1rem;
  color: #1f2d3d;
  font-weight: 1.4rem;
  padding: 1rem 3.5rem;
  .common-menu-list {
    display: flex;
    li {
      flex: 1;
      text-align: center;
      p:nth-child(1) {
        font-size: 1rem;
        font-weight: 400;
      }
      p:nth-child(2) {
        margin-top: 0.3rem;

        font-size: 1.4rem;
      }
    }
  }
}
.git-ee {
  padding: 0 2rem;
  display: flex;
  justify-content: space-around;
  align-items: center;
  color: #fff;
}
.button-animated {
  position: relative;
  z-index: 1;
  transition: backgroundColor 1s;
  cursor: pointer;
  overflow: hidden;
}
.git-ee__item {
  width: 100%;
  line-height: 1.6;
  text-align: center;
  background-color: #533737;
  border-radius: 3px;
}
.button-animated:before {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: -1;
  background: #49b1f5;
  content: "";
  transition: transform 0.5s ease-out;
  transform: scaleX(0);
  transform-origin: 0 50%;
}
.button-animated:hover:before {
  transform: scaleX(1);
}
.personal-link {
  padding: 2rem 6rem;
  ul {
    display: flex;

    li {
      flex: 1;
      text-align: center;
    }
  }
}
.icon-bilibili1,
.icon-weixin,
.icon-QQ,
.icon-github-fill {
  color: black;
  font-size: 25px;
}
.card-title {
  font-size: 1.2rem;
  line-height: 2.4;
}
.tag-list-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 8px 0;
}
.tag-item {
  display: inline-block;
  border: 1px solid;
  border-radius: 999px;
  padding: 2px 10px;
  font-size: 12px;
  line-height: 1.6;
}
.icon-gonggao {
  font-size: 1.2rem;
  color: rgb(255, 0, 0);
}
.site-stats-wrap {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 8px 0;
}
.site-stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.site-stat-label {
  color: #606266;
}
.site-stat-value {
  font-weight: 600;
  color: #303133;
}
.card-image {
  width: 100px;
  height: 100px;
  margin: 0 auto;
  padding: -10px;
}
.demo-image__error .image-slot {
  font-size: 30px;
}
.demo-image__error .image-slot .el-icon {
  font-size: 30px;
}
.demo-image__error .el-image {
  width: 100%;
  height: 200px;
}
</style>
