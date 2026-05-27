<template>
  <div class="talk-list-container">
    <el-card>
      <template #header> {{ t('talk.list') }} </template>
      <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
        <el-tab-pane ref="pane" :label="t('talk.public')" name="1">
          <el-space direction="vertical" v-if="talkList.length > 0">
            <el-card v-for="talk in talkList" :key="talk.id">
              <div class="talk-content">
                <div class="talk-actions">
                  <el-dropdown trigger="click">
                    <el-button link size="small">
                      <el-icon class="el-icon--right"><More /></el-icon>
                    </el-button>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <!-- public and private talk operations -->
                        <template v-if="talk.status !== 3">
                          <el-dropdown-item @click="editTalk(talk.id)">
                            <el-icon><Edit /></el-icon> {{ t('talk.edit') }}
                          </el-dropdown-item>
                          <el-dropdown-item
                            v-if="talk.status === 1"
                            @click="setTalkPrivate(talk.id)"
                          >
                            <el-icon><Lock /></el-icon> {{ t('talk.setPrivate') }}
                          </el-dropdown-item>
                          <el-dropdown-item
                            v-if="talk.status === 2"
                            @click="setTalkPublic(talk.id)"
                          >
                            <el-icon><Unlock /></el-icon> {{ t('talk.setPublic') }}
                          </el-dropdown-item>
                          <el-dropdown-item
                            divided
                            @click="moveToRecycle(talk.id)"
                          >
                            <el-icon><Delete /></el-icon> {{ t('talk.delete') }}
                          </el-dropdown-item>
                        </template>
                        <!-- recycle talk operations -->
                        <template v-else>
                          <el-dropdown-item @click="recoverTalk(talk.id)">
                            <el-icon><RefreshLeft /></el-icon> {{ t('talk.recover') }}
                          </el-dropdown-item>
                          <el-dropdown-item
                            divided
                            @click="deleteTalkForever(talk.id)"
                          >
                            <el-icon><Delete /></el-icon> {{ t('talk.deleteForever') }}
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
                  <el-button link size="small" @click="toggleExpand(talk.id)">
                    {{ expandedTalks[talk.id] ? t('talk.collapse') : t('talk.expand') }}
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
                        ? t('talk.status.public')
                        : talk.status === 2
                        ? t('talk.status.private')
                        : t('talk.status.recycle')
                    }}
                  </span>
                  <span class="talk-top" v-if="talk.isTop === 1">{{ t('talk.top') }}</span>
                </div>
              </div>
            </el-card>
          </el-space>
          <div v-else class="empty-talk">{{ t('talk.empty') }}</div>
        </el-tab-pane>
        <el-tab-pane :label="t('talk.private')" name="2">
          <el-space direction="vertical" v-if="talkList.length > 0">
            <el-card v-for="talk in talkList" :key="talk.id">
              <div class="talk-content">
                     <div class="talk-actions">
                  <el-dropdown trigger="click">
                    <el-button link size="small">
                      <el-icon class="el-icon--right"><More /></el-icon>
                    </el-button>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <!-- public and private talk operations -->
                        <template v-if="talk.status !== 3">
                          <el-dropdown-item @click="editTalk(talk.id)">
                            <el-icon><Edit /></el-icon> {{ t('talk.edit') }}
                          </el-dropdown-item>
                          <el-dropdown-item
                            v-if="talk.status === 1"
                            @click="setTalkPrivate(talk.id)"
                          >
                            <el-icon><Lock /></el-icon> {{ t('talk.setPrivate') }}
                          </el-dropdown-item>
                          <el-dropdown-item
                            v-if="talk.status === 2"
                            @click="setTalkPublic(talk.id)"
                          >
                            <el-icon><Unlock /></el-icon> {{ t('talk.setPublic') }}
                          </el-dropdown-item>
                          <el-dropdown-item
                            divided
                            @click="moveToRecycle(talk.id)"
                          >
                            <el-icon><Delete /></el-icon> {{ t('talk.delete') }}
                          </el-dropdown-item>
                        </template>
                        <!-- recycle talk operations -->
                        <template v-else>
                          <el-dropdown-item @click="recoverTalk(talk.id)">
                            <el-icon><RefreshLeft /></el-icon> {{ t('talk.recover') }}
                          </el-dropdown-item>
                          <el-dropdown-item
                            divided
                            @click="deleteTalkForever(talk.id)"
                          >
                            <el-icon><Delete /></el-icon> {{ t('talk.deleteForever') }}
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
                  <el-button link size="small" @click="toggleExpand(talk.id)">
                    {{ expandedTalks[talk.id] ? t('talk.collapse') : t('talk.expand') }}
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
                        ? t('talk.status.public')
                        : talk.status === 2
                        ? t('talk.status.private')
                        : t('talk.status.recycle')
                    }}
                  </span>
                  <span class="talk-top" v-if="talk.isTop === 1">{{ t('talk.top') }}</span>
                </div>
              </div>
            </el-card>
          </el-space>
          <div v-else class="empty-talk">{{ t('talk.empty') }}</div>
        </el-tab-pane>
        <el-tab-pane :label="t('talk.status.recycle')" name="3">
          <el-space direction="vertical" v-if="talkList.length > 0">
            <el-card v-for="talk in talkList" :key="talk.id">
              <div class="talk-content">
                     <div class="talk-actions">
                  <el-dropdown trigger="click">
                    <el-button link size="small">
                      <el-icon class="el-icon--right"><More /></el-icon>
                    </el-button>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <!-- public and private talk operations -->
                        <template v-if="talk.status !== 3">
                          <el-dropdown-item @click="editTalk(talk.id)">
                            <el-icon><Edit /></el-icon> {{ t('talk.edit') }}
                          </el-dropdown-item>
                          <el-dropdown-item
                            v-if="talk.status === 1"
                            @click="setTalkPrivate(talk.id)"
                          >
                            <el-icon><Lock /></el-icon> {{ t('talk.setPrivate') }}
                          </el-dropdown-item>
                          <el-dropdown-item
                            v-if="talk.status === 2"
                            @click="setTalkPublic(talk.id)"
                          >
                            <el-icon><Unlock /></el-icon> {{ t('talk.setPublic') }}
                          </el-dropdown-item>
                          <el-dropdown-item
                            divided
                            @click="moveToRecycle(talk.id)"
                          >
                            <el-icon><Delete /></el-icon> {{ t('talk.delete') }}
                          </el-dropdown-item>
                        </template>
                        <!-- recycle talk operations -->
                        <template v-else>
                          <el-dropdown-item @click="recoverTalk(talk.id)">
                            <el-icon><RefreshLeft /></el-icon> {{ t('talk.recover') }}
                          </el-dropdown-item>
                          <el-dropdown-item
                            divided
                            @click="deleteTalkForever(talk.id)"
                          >
                            <el-icon><Delete /></el-icon> {{ t('talk.deleteForever') }}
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
                  <el-button link size="small" @click="toggleExpand(talk.id)">
                    {{ expandedTalks[talk.id] ? t('talk.collapse') : t('talk.expand') }}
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
                        ? t('talk.status.public')
                        : talk.status === 2
                        ? t('talk.status.private')
                        : t('talk.status.recycle')
                    }}
                  </span>
                  <span class="talk-top" v-if="talk.isTop === 1">{{ t('talk.top') }}</span>
                </div>
              </div>
            </el-card>
          </el-space>
          <div v-else class="empty-talk">{{ t('talk.empty') }}</div>
        </el-tab-pane>
      </el-tabs>

      <!-- pagination component -->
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

      <!-- back to top button -->
      <el-backtop :visibility-height="300" :right="40" :bottom="40" />
    </el-card>
  </div>
</template>
<script setup>
import { ref, onMounted, getCurrentInstance, nextTick } from "vue";
import { useRouter } from "vue-router";
import { useI18n } from "vue-i18n";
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

const { t } = useI18n();

// get global properties
const { proxy } = getCurrentInstance();
const router = useRouter();
const pane=ref()
// get full MinIO resource URL
const getImageUrl = (path) => {
  if (!path) return "";
  return proxy.getMinioResourceUrl(path);
};

// edit talk
const editTalk = (id) => {
  router.push(`/talk/push?id=${id}`);
};

// set talk private
const setTalkPrivate = (id) => {
  updateTalkStatus(id, 2)
    .then((res) => {
      if (res.code === 200) {
        ElMessage.success(t('talk.success.setPrivate'));
        getTalkListData();
      } else {
        ElMessage.error(res.msg || t('talk.error.setFail'));
      }
    })
    .catch((error) => {
      ElMessage.error(t('talk.error.setFail'));
    });
};

// set talk public
const setTalkPublic = (id) => {
  updateTalkStatus(id, 1)
    .then((res) => {
      if (res.code === 200) {
        ElMessage.success(t('talk.success.setPublic'));
        getTalkListData();
      } else {
        ElMessage.error(res.msg || t('talk.error.setFail'));
      }
    })
    .catch((error) => {
      ElMessage.error(t('talk.error.setFail'));
    });
};

// move talk to recycle
const moveToRecycle = (id) => {
  updateTalkStatus(id, 3)
    .then((res) => {
      if (res.code === 200) {
        ElMessage.success(t('talk.success.moveToRecycle'));
        getTalkListData();
      } else {
        ElMessage.error(res.msg || t('talk.error.operationFail'));
      }
    })
    .catch((error) => {
      ElMessage.error(t('talk.error.operationFail'));
    });
};

// recover talk from recycle
const recoverTalk = (id) => {
  updateTalkStatus(id, 1)
    .then((res) => {
      if (res.code === 200) {
        ElMessage.success(t('talk.success.recover'));
        getTalkListData();
      } else {
        ElMessage.error(res.msg || t('talk.error.recoverFail'));
      }
    })
    .catch((error) => {
      ElMessage.error(t('talk.error.recoverFail'));
    });
};

// delete talk forever
const deleteTalkForever = (id) => {
  proxy
    .$confirm(t('talk.confirm.deleteForever'), t('talk.confirm.title'), {
      confirmButtonText: t('talk.confirm.ok'),
      cancelButtonText: t('talk.confirm.cancel'),
      type: "warning",
    })
    .then(() => {
      deleteTalk(id)
        .then((res) => {
          if (res.code === 200) {
            ElMessage.success(t('talk.success.delete'));
            getTalkListData();
          } else {
            ElMessage.error(res.msg || t('talk.error.deleteFail'));
          }
        })
        .catch((error) => {
          ElMessage.error(t('talk.error.deleteFail'));
        });
    })
    .catch(() => {
      ElMessage.info(t('talk.info.cancelDelete'));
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

// use Map to store DOM element refs (Vue compliant)
const talkTextRefsMap = new Map();

// collect DOM element refs via Vue dynamic ref callback
const setTalkTextRef = (id, el) => {
  if (el) {
    talkTextRefsMap.set(id, el);
  } else {
    talkTextRefsMap.delete(id);
  }
};

const expandedTalks = ref({});
const overflowTalks = ref({});

// toggle expand/collapse state
const toggleExpand = (id) => {
  expandedTalks.value[id] = !expandedTalks.value[id];
};

// detect text overflow - use Vue ref (no direct DOM manipulation)
const checkOverflow = () => {
  nextTick(() => {
    // iterate through all talk refs on current page
    talkList.value.forEach((talk) => {
      const el = talkTextRefsMap.get(talk.id);
      if (el) {
        // get element via Vue ref and check for overflow
        const spanEl = el.querySelector('span');
        const isOverflow = el.scrollHeight > el.clientHeight ||
                          (spanEl && spanEl.scrollHeight > spanEl.clientHeight);
        overflowTalks.value[talk.id] = isOverflow;
      }
    });
  });
};

// handle tab switch
const handleClick = (tab) => {
  // update status params
  params.value.status = parseInt(tab.props.name);
  params.value.current = 1; // reset to first page when switching tabs
  getTalkListData();
};

// get talk list data
const getTalkListData = () => {
  loading.value = true;
  getTalkList(params.value)
    .then((res) => {
      if (res.code === 200) {
        talkList.value = res.data.records || [];
        total.value = res.data.total || 0;
        // reset expand and overflow states
        expandedTalks.value = {};
        overflowTalks.value = {};
        // clear previous ref cache (Vue will re-collect)
        talkTextRefsMap.clear();
        // detect overflow after DOM update
        nextTick(() => {
          checkOverflow();
        });
      } else {
        ElMessage.error(res.msg || t('talk.error.getListFail'));
      }
    })
    .catch((error) => {
      ElMessage.error(t('talk.error.getListFail'));
    })
    .finally(() => {
      loading.value = false;
    });
};

// handle page size change
const handleSizeChange = (size) => {
  params.value.size = size;
  params.value.current = 1;
  getTalkListData();
};

// handle current page change
const handleCurrentChange = (current) => {
  params.value.current = current;
  getTalkListData();
};

// get data on page load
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

/* expanded state style */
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
