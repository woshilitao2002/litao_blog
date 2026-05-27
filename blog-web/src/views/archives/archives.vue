<template>
  <HeaderHome />

  <div class="archives-container">
    <el-card>
      <!-- 使用骨架屏组件 -->
      <BaseSkeleton :loading="loading" animated>
        <template #template>
          <!-- 自定义时间轴骨架屏模板 -->
          <div v-for="i in 3" :key="i" class="skeleton-year-group">
            <el-skeleton-item variant="h3" class="skeleton-year" />
            <el-timeline>
              <el-timeline-item
                v-for="j in 2"
                :key="j"
                color="#"
                type="primary"
                :hollow="true"
                size="large"
              >
                <div class="el-timeline-item_context_a">
                  <div
                    style="
                      width: 100px;
                      height: 100px;
                      margin-right: 10px;
                      display: flex;
                      justify-content: center;
                      align-items: center;
                    "
                    class="img"
                  >
                    <el-skeleton-item variant="image" class="w-[100%] h-[100%]" />
                  </div>
                  <div style="flex: 1">
                    <el-skeleton-item variant="h3" class="skeleton-title" />
                    <el-skeleton-item variant="text" class="skeleton-date" />
                  </div>
                </div>
              </el-timeline-item>
            </el-timeline>
          </div>
        </template>
        <template #default>
          <!-- 实际内容 -->
          <div v-for="item in activities" :key="item.year">
            <span class="year">{{ item.year }}</span>
            <el-timeline>
              <el-timeline-item
                v-for="activity in item.articleList"
                :key="activity.id"
                color="#"
                type="primary"
                :hollow="true"
                szie="large"
              >
                <div class="el-timeline-item_context_a" @click="toArticle(activity.id)">
                  <div
                    style="
                      width: 100px;
                      height: 100px;
                      margin-right: 10px;
                      display: flex;
                      justify-content: center;
                      align-items: center;
                    "
                    class="img"
                  >
                    <el-image
                      class="w-[100%] h-[100%]"
                      :src="getMinioResourceUrl(activity.articleCover)"
                      :fit="cover"
                    />
                  </div>
                  <div style="">
                    <div class="timeline-info__title "><span class="articleTitle">{{ activity.articleTitle
  }}</span></div>
                    <div class="timeline-info__title">{{ dateFormatYmd(activity.createTime,"YYYY-MM-DD hh:mm:ss") }}</div>
                  </div>
                </div>
              </el-timeline-item>
            </el-timeline>
          </div>
          <div class="pagination">
                <el-pagination @current-change="change" v-model:current-page="params.PageNum" v-model:page-size="params.PageSize"  background layout="prev, pager, next" :total="total"  />
          </div>
        </template>
      </BaseSkeleton>
    </el-card>
  </div>
</template>

<script setup>

import HeaderHome from "../../components/HeaderHome/index.vue";
// 时间轴组件逻辑
import { ref, onMounted, computed,reactive } from "vue";
import { useRouter } from "vue-router";
import { getArchives } from "../../api/archives";
const activities = ref([]);
const router=useRouter()
const total=ref(0)
const loading = ref(true) // 添加loading状态
const params=reactive({
  PageNum:1,
  PageSize:4
})
const toArticle=(id)=>{
  console.log(id);
  router.push({
      path: '/article',
    query: {
      id: id
    }
  })
}
const fetchArticles = () => {
  loading.value = true // 开始加载
  getArchives(params).then((res) => {
    console.log(res, "获取时间轴");
    activities.value = res.data.list;
    total.value=res.data.total
  }).finally(() => {
    loading.value = false // 加载完成
  });
};

const change=(evt)=>{
params.PageNum=evt
fetchArticles()
}
onMounted(() => {
    console.log("时间轴");
  fetchArticles();
});
</script>

<style scoped>
.archives-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  font-size: 2rem;
  margin-bottom: 2rem;
  text-align: center;
  color: var(--text-primary);
}

.loading {
  text-align: center;
  padding: 60px 20px;
  color: var(--text-secondary);
  font-size: 1.1rem;
}

.empty {
  text-align: center;
  padding: 60px 20px;
  color: var(--text-secondary);
  font-size: 1.1rem;
}

.year-group {
  margin-bottom: 40px;
}

.year-title {
  font-size: 1.8rem;
  color: var(--primary-color);
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid var(--primary-color);
}

.month-group {
  margin-bottom: 30px;
  position: relative;
  padding-left: 30px;
}

.month-title {
  font-size: 1.3rem;
  color: var(--text-primary);
  margin-bottom: 15px;
  position: relative;
}

.month-title::before {
  content: "";
  position: absolute;
  left: -30px;
  top: 50%;
  transform: translateY(-50%);
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background-color: var(--primary-color);
  border: 4px solid white;
  box-shadow: 0 0 0 1px var(--primary-color);
}

.article-list {
  margin-left: 15px;
}

.article-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 15px;
  margin-bottom: 10px;
  background-color: rgba(255, 255, 255, 0.9);
  border-radius: 6px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.2s ease;
}

.article-item:hover {
  background-color: white;
  transform: translateX(5px);
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.15);
}

.article-info {
  flex: 1;
  min-width: 0;
}

.article-title {
  font-size: 1rem;
  color: var(--text-primary);
  margin: 0 0 5px 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.article-date {
  font-size: 0.85rem;
  color: var(--text-secondary);
  margin: 0;
}

.article-meta {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 5px;
  margin-left: 20px;
}

.category {
  font-size: 0.8rem;
  color: var(--primary-color);
  background-color: rgba(64, 158, 255, 0.1);
  padding: 2px 8px;
  border-radius: 10px;
}

.views {
  font-size: 0.8rem;
  color: var(--text-secondary);
}
.year {
  color: var(--primary);
  font-weight: 500;
  font-size: 25px;
}
:deep(.el-timeline-item__tail) {
  border-left: 3px solid var(--hr-border);
}
:deep(.el-timeline-item__node.is-hollow) {
  background-color: white;
  border-width: 3px;
  width: 14px;
  height: 14px;
  left: -2px;
}

.el-timeline-item_context_a {
  display: flex;
  justify-content: flex-start;
  align-items: center;
}
.timeline-info__title{
  font-size: 1.2rem;
    padding: 5px;
    font-weight: 700;
    color: var(--font-color);
    cursor: pointer;
}
.pagination{
      width: 100%;

    display: flex;
    align-items: center;
    flex-direction: column;
}
:deep(.el-pagination.is-background .el-pager li.is-active){
background-color: rgb(4, 188, 230) ;
}
.img{
  cursor: pointer;
  transition: all 0.3s ease;
}
.img:hover{
  transform: scale(1.2);
}
.articleTitle{
  font-size: 25px;
  transition: all 0.3s ease;
}
.articleTitle:hover{
  color: red;
}

/* 骨架屏样式 */
.skeleton-year-group {
  margin-bottom: 40px;
}

.skeleton-year {
  width: 100px;
  height: 30px;
  margin-bottom: 20px;
}

.skeleton-title {
  width: 70%;
  height: 24px;
  margin-bottom: 10px;
}

.skeleton-date {
  width: 40%;
  height: 16px;
}
</style>