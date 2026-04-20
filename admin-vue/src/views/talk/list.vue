<template>
  <el-card >
    <template #header> 说说列表 </template>
    <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
      <el-tab-pane ref="pane" label="公开说说" name="1">
        <el-space direction="vertical" v-if="talkList.length > 0">
          <el-card v-for="talk in talkList" :key="talk.id">
            <div class="talk-content">
              <div class="talk-actions">
                <el-dropdown trigger="click">
                  <el-button type="text" size="small">
                    <el-icon class="el-icon--right"><More /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <!-- 公开和私密说说的操作 -->
                      <template v-if="talk.status !== 3">
                        <el-dropdown-item @click="editTalk(talk.id)">
                          <el-icon><Edit /></el-icon> 编辑
                        </el-dropdown-item>
                        <el-dropdown-item
                          v-if="talk.status === 1"
                          @click="setTalkPrivate(talk.id)"
                        >
                          <el-icon><Lock /></el-icon> 设为私密
                        </el-dropdown-item>
                        <el-dropdown-item
                          v-if="talk.status === 2"
                          @click="setTalkPublic(talk.id)"
                        >
                          <el-icon><Unlock /></el-icon> 设为公开
                        </el-dropdown-item>
                        <el-dropdown-item
                          divided
                          @click="moveToRecycle(talk.id)"
                        >
                          <el-icon><Delete /></el-icon> 删除
                        </el-dropdown-item>
                      </template>
                      <!-- 回收站说说的操作 -->
                      <template v-else>
                        <el-dropdown-item @click="recoverTalk(talk.id)">
                          <el-icon><RefreshLeft /></el-icon> 恢复
                        </el-dropdown-item>
                        <el-dropdown-item
                          divided
                          @click="deleteTalkForever(talk.id)"
                        >
                          <el-icon><Delete /></el-icon> 彻底删除
                        </el-dropdown-item>
                      </template>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
              <div class="talk-text" :class="{ 'is-expanded': expandedTalks[talk.id] }" :ref="el => setTalkTextRef(talk.id, el)">
                <span :title="talk.content">{{ talk.content }}</span>
              </div>
              <div class="talk-expand" v-if="overflowTalks[talk.id]">
                <el-button type="text" size="small" @click="toggleExpand(talk.id)">
                  {{ expandedTalks[talk.id] ? '收起' : '展开' }}
                </el-button>
              </div>
              <div
                class="talk-images"
                v-if="talk.photoUrls && talk.photoUrls.length > 0"
              >
                <el-image
                  v-for="(url, index) in talk.photoUrls"
                  :key="index"
                  :src="getImageUrl(url)"
                  fit="cover"
                  class="talk-image"
                  style="width: 100px; height: 100px; margin-right: 10px"
                />
              </div>
              <div class="talk-info">
                <span class="talk-time">{{ talk.createdTime }}</span>
                <span
                  class="talk-status"
                  :class="{
                    public: talk.status === 1,
                    private: talk.status === 2,
                    recycle: talk.status === 3,
                  }"
                >
                  {{
                    talk.status === 1
                      ? "公开"
                      : talk.status === 2
                      ? "私密"
                      : "回收站"
                  }}
                </span>
                <span class="talk-top" v-if="talk.isTop === 1">置顶</span>
              </div>
            </div>
          </el-card>
        </el-space>
        <div v-else class="empty-talk">暂无说说</div>
      </el-tab-pane>
      <el-tab-pane label="私密说说" name="2">
        <el-space direction="vertical" v-if="talkList.length > 0">
          <el-card v-for="talk in talkList" :key="talk.id">
            <div class="talk-content">
                   <div class="talk-actions">
                <el-dropdown trigger="click">
                  <el-button type="text" size="small">
                    <el-icon class="el-icon--right"><More /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <!-- 公开和私密说说的操作 -->
                      <template v-if="talk.status !== 3">
                        <el-dropdown-item @click="editTalk(talk.id)">
                          <el-icon><Edit /></el-icon> 编辑
                        </el-dropdown-item>
                        <el-dropdown-item
                          v-if="talk.status === 1"
                          @click="setTalkPrivate(talk.id)"
                        >
                          <el-icon><Lock /></el-icon> 设为私密
                        </el-dropdown-item>
                        <el-dropdown-item
                          v-if="talk.status === 2"
                          @click="setTalkPublic(talk.id)"
                        >
                          <el-icon><Unlock /></el-icon> 设为公开
                        </el-dropdown-item>
                        <el-dropdown-item
                          divided
                          @click="moveToRecycle(talk.id)"
                        >
                          <el-icon><Delete /></el-icon> 删除
                        </el-dropdown-item>
                      </template>
                      <!-- 回收站说说的操作 -->
                      <template v-else>
                        <el-dropdown-item @click="recoverTalk(talk.id)">
                          <el-icon><RefreshLeft /></el-icon> 恢复
                        </el-dropdown-item>
                        <el-dropdown-item
                          divided
                          @click="deleteTalkForever(talk.id)"
                        >
                          <el-icon><Delete /></el-icon> 彻底删除
                        </el-dropdown-item>
                      </template>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
              <div class="talk-text" :class="{ 'is-expanded': expandedTalks[talk.id] }" :ref="el => setTalkTextRef(talk.id, el)">
                <span :title="talk.content">{{ talk.content }}</span>
              </div>
              <div class="talk-expand" v-if="overflowTalks[talk.id]">
                <el-button type="text" size="small" @click="toggleExpand(talk.id)">
                  {{ expandedTalks[talk.id] ? '收起' : '展开' }}
                </el-button>
              </div>
              <div
                class="talk-images"
                v-if="talk.photoUrls && talk.photoUrls.length > 0"
              >
                <el-image
                  v-for="(url, index) in talk.photoUrls"
                  :key="index"
                  :src="getImageUrl(url)"
                  fit="cover"
                  class="talk-image"
                  style="width: 100px; height: 100px; margin-right: 10px"
                />
              </div>
              <div class="talk-info">
                <span class="talk-time">{{ talk.createdTime }}</span>
                <span
                  class="talk-status"
                  :class="{
                    public: talk.status === 1,
                    private: talk.status === 2,
                    recycle: talk.status === 3,
                  }"
                >
                  {{
                    talk.status === 1
                      ? "公开"
                      : talk.status === 2
                      ? "私密"
                      : "回收站"
                  }}
                </span>
                <span class="talk-top" v-if="talk.isTop === 1">置顶</span>
              </div>
            </div>
          </el-card>
        </el-space>
        <div v-else class="empty-talk">暂无说说</div>
      </el-tab-pane>
      <el-tab-pane label="回收站" name="3">
        <el-space direction="vertical" v-if="talkList.length > 0">
          <el-card v-for="talk in talkList" :key="talk.id">
            <div class="talk-content">
                   <div class="talk-actions">
                <el-dropdown trigger="click">
                  <el-button type="text" size="small">
                    <el-icon class="el-icon--right"><More /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <!-- 公开和私密说说的操作 -->
                      <template v-if="talk.status !== 3">
                        <el-dropdown-item @click="editTalk(talk.id)">
                          <el-icon><Edit /></el-icon> 编辑
                        </el-dropdown-item>
                        <el-dropdown-item
                          v-if="talk.status === 1"
                          @click="setTalkPrivate(talk.id)"
                        >
                          <el-icon><Lock /></el-icon> 设为私密
                        </el-dropdown-item>
                        <el-dropdown-item
                          v-if="talk.status === 2"
                          @click="setTalkPublic(talk.id)"
                        >
                          <el-icon><Unlock /></el-icon> 设为公开
                        </el-dropdown-item>
                        <el-dropdown-item
                          divided
                          @click="moveToRecycle(talk.id)"
                        >
                          <el-icon><Delete /></el-icon> 删除
                        </el-dropdown-item>
                      </template>
                      <!-- 回收站说说的操作 -->
                      <template v-else>
                        <el-dropdown-item @click="recoverTalk(talk.id)">
                          <el-icon><RefreshLeft /></el-icon> 恢复
                        </el-dropdown-item>
                        <el-dropdown-item
                          divided
                          @click="deleteTalkForever(talk.id)"
                        >
                          <el-icon><Delete /></el-icon> 彻底删除
                        </el-dropdown-item>
                      </template>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
              <div class="talk-text" :class="{ 'is-expanded': expandedTalks[talk.id] }" :ref="el => setTalkTextRef(talk.id, el)">
                <span :title="talk.content">{{ talk.content }}</span>
              </div>
              <div class="talk-expand" v-if="overflowTalks[talk.id]">
                <el-button type="text" size="small" @click="toggleExpand(talk.id)">
                  {{ expandedTalks[talk.id] ? '收起' : '展开' }}
                </el-button>
              </div>
              <div
                class="talk-images"
                v-if="talk.photoUrls && talk.photoUrls.length > 0"
              >
                <el-image
                  v-for="(url, index) in talk.photoUrls"
                  :key="index"
                  :src="getImageUrl(url)"
                  fit="cover"
                  class="talk-image"
                  style="width: 100px; height: 100px; margin-right: 10px"
                />
              </div>
              <div class="talk-info">
                <span class="talk-time">{{ talk.createdTime }}</span>
                <span
                  class="talk-status"
                  :class="{
                    public: talk.status === 1,
                    private: talk.status === 2,
                    recycle: talk.status === 3,
                  }"
                >
                  {{
                    talk.status === 1
                      ? "公开"
                      : talk.status === 2
                      ? "私密"
                      : "回收站"
                  }}
                </span>
                <span class="talk-top" v-if="talk.isTop === 1">置顶</span>
              </div>
            </div>
          </el-card>
        </el-space>
        <div v-else class="empty-talk">暂无说说</div>
      </el-tab-pane>
    </el-tabs>

    <!-- 分页组件 -->
    <div class="pagination-container" v-if="talkList.length > 0">
      <el-pagination
        v-model:current-page="params.current"
        v-model:page-size="params.size"
        :page-sizes="[10, 20, 30, 40, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </el-card>

<!-- 回到顶部按钮 -->
<el-backtop :visibility-height="300" :right="40" :bottom="40" />
</template>
<script setup>
import { ref, onMounted, getCurrentInstance, nextTick } from "vue";
import { useRouter } from "vue-router";
import { getTalkList, updateTalkStatus, deleteTalk } from "@/api/talk";
import { ElMessage } from "element-plus";
import {
  More,
  Edit,
  Lock,
  Unlock,
  Delete,
  RefreshLeft,
} from "@element-plus/icons-vue";

// 获取全局属性
const { proxy } = getCurrentInstance();
const router = useRouter();
const pane=ref()
// 获取完整的MinIO资源URL
const getImageUrl = (path) => {
  if (!path) return "";
  return proxy.getMinioResourceUrl(path);
};

// 编辑说说
const editTalk = (id) => {
  router.push(`/talk/push?id=${id}`);
};

// 设置说说为私密
const setTalkPrivate = (id) => {
  updateTalkStatus(id, 2)
    .then((res) => {
      if (res.code === 200) {
        ElMessage.success("设置为私密成功");
        getTalkListData();
      } else {
        ElMessage.error(res.msg || "设置失败");
      }
    })
    .catch((error) => {
      ElMessage.error("设置失败");
      console.error("设置失败:", error);
    });
};

// 设置说说为公开
const setTalkPublic = (id) => {
  updateTalkStatus(id, 1)
    .then((res) => {
      if (res.code === 200) {
        ElMessage.success("设置为公开成功");
        getTalkListData();
      } else {
        ElMessage.error(res.msg || "设置失败");
      }
    })
    .catch((error) => {
      ElMessage.error("设置失败");
      console.error("设置失败:", error);
    });
};

// 将说说移到回收站
const moveToRecycle = (id) => {
  updateTalkStatus(id, 3)
    .then((res) => {
      if (res.code === 200) {
        ElMessage.success("已移到回收站");
        getTalkListData();
      } else {
        ElMessage.error(res.msg || "操作失败");
      }
    })
    .catch((error) => {
      ElMessage.error("操作失败");
      console.error("操作失败:", error);
    });
};

// 从回收站恢复
const recoverTalk = (id) => {
  updateTalkStatus(id, 1)
    .then((res) => {
      if (res.code === 200) {
        ElMessage.success("恢复成功");
        getTalkListData();
      } else {
        ElMessage.error(res.msg || "恢复失败");
      }
    })
    .catch((error) => {
      ElMessage.error("恢复失败");
      console.error("恢复失败:", error);
    });
};

// 彻底删除说说
const deleteTalkForever = (id) => {
  proxy
    .$confirm("确定要彻底删除这条说说吗？此操作不可恢复。", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      deleteTalk(id)
        .then((res) => {
          if (res.code === 200) {
            ElMessage.success("删除成功");
            getTalkListData();
          } else {
            ElMessage.error(res.msg || "删除失败");
          }
        })
        .catch((error) => {
          ElMessage.error("删除失败");
          console.error("删除失败:", error);
        });
    })
    .catch(() => {
      ElMessage.info("已取消删除");
    });
};

const activeName = ref("1");
const params = ref({
  status: 1,
  size: 10,
  current: 1,
});
const talkList = ref([]);
const total = ref(0);
const loading = ref(false);

// 使用 Map 存储 DOM 元素引用（符合 Vue 规范）
const talkTextRefsMap = new Map();

// 通过 Vue 的动态 ref 回调收集 DOM 元素引用
const setTalkTextRef = (id, el) => {
  if (el) {
    talkTextRefsMap.set(id, el);
  } else {
    talkTextRefsMap.delete(id);
  }
};

const expandedTalks = ref({});
const overflowTalks = ref({});

// 切换展开/收起状态
const toggleExpand = (id) => {
  expandedTalks.value[id] = !expandedTalks.value[id];
};

// 检测文本是否溢出 - 使用 Vue ref（不直接操作 DOM）
const checkOverflow = () => {
  nextTick(() => {
    // 遍历当前页面所有说说的 ref 引用
    talkList.value.forEach((talk) => {
      const el = talkTextRefsMap.get(talk.id);
      if (el) {
        // 通过 Vue 的 ref 获取元素，检查是否溢出
        const spanEl = el.querySelector('span');
        const isOverflow = el.scrollHeight > el.clientHeight ||
                          (spanEl && spanEl.scrollHeight > spanEl.clientHeight);
        overflowTalks.value[talk.id] = isOverflow;
      }
    });
  });
};

// 处理标签页切换
const handleClick = (tab) => {
  // 更新状态参数
  params.value.status = parseInt(tab.props.name);
  params.value.current = 1; // 切换标签页时重置到第一页
  getTalkListData();
};

// 获取说说列表数据
const getTalkListData = () => {
  loading.value = true;
  getTalkList(params.value)
    .then((res) => {
      if (res.code === 200) {
        talkList.value = res.data.records || [];
        total.value = res.data.total || 0;
        // 重置展开和溢出状态
        expandedTalks.value = {};
        overflowTalks.value = {};
        // 清空之前的 ref 缓存（Vue 会重新收集）
        talkTextRefsMap.clear();
        // 在DOM更新后检测溢出
        nextTick(() => {
          checkOverflow();
        });
      } else {
        ElMessage.error(res.msg || "获取说说列表失败");
      }
    })
    .catch((error) => {
      ElMessage.error("获取说说列表失败");
      console.error("获取说说列表失败:", error);
    })
    .finally(() => {
      loading.value = false;
    });
};

// 分页大小变化处理
const handleSizeChange = (size) => {
  params.value.size = size;
  params.value.current = 1;
  getTalkListData();
};

// 分页当前页变化处理
const handleCurrentChange = (current) => {
  params.value.current = current;
  getTalkListData();
};

// 页面加载时获取数据
onMounted(() => {
  getTalkListData();
});
</script>
<style lang="scss" scoped>
.demo-tabs {
  margin-top: 20px;
  max-height: 70vh;

}
.el-tab-pane {
  max-height: 500px;
overflow-y: auto;
}
.talk-content {
  padding: 10px;
  width: 800px;

  margin: 0 auto;
  position: relative;
}

.talk-actions {
  position: absolute;
  top: 10px;
  right: 10px;
}

.talk-actions .el-button {
  padding: 0;
  color: #909399;
}

.talk-text {
  margin-bottom: 15px;
  width: 400px;

  line-height: 1.6;

  span {
    display: -webkit-box;
    ;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 3;
    overflow: hidden;
    text-overflow: ellipsis;
    font-size: 14px;
   

    word-break: break-word;
  }
}

/* 展开状态下的样式 */
.talk-text.is-expanded {

    height: auto;

  span {
    display: block;
    -webkit-line-clamp: unset;
    overflow: visible;

  }
}

.talk-expand {
  text-align: left;
  margin-bottom: 10px;
}

.talk-images {
  margin-bottom: 15px;
  display: flex;
  flex-wrap: wrap;
}

.talk-image {
  margin-bottom: 10px;
}

.talk-info {
  display: flex;
  align-items: center;
  color: #909399;
  font-size: 14px;
}

.talk-status {
  margin: 0 10px;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.talk-status.public {
  background-color: #e1f3d8;
  color: #67c23a;
}

.talk-status.private {
  background-color: #f0f9eb;
  color: #85ce61;
}

.talk-status.recycle {
  background-color: #fef0f0;
  color: #f56c6c;
}

.talk-top {
  margin-left: 10px;
  padding: 2px 8px;
  background-color: #fffbe6;
  color: #e6a23c;
  border-radius: 4px;
  font-size: 12px;
}

.empty-talk {
  text-align: center;
  padding: 50px 0;
  color: #909399;
}

.pagination-container {
  margin-top: 20px;
  text-align: center;
}
</style>
