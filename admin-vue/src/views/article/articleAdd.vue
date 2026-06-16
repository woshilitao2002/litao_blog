<template>
  <div>
    <el-card>
      <el-form :inline="true" :model="form" ref="formRef" :rules="rules">
        <el-form-item prop="title" :label="t('article.title')" style="width: 65%">
          <el-input v-model="form.title"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            @click="submitForm"
            :icon="DocumentChecked"
            >{{ isEdit ? t('article.editArticle') : t('article.publishArticle') }}</el-button
          >
        </el-form-item>
        <el-form-item prop="valueHtml" :label="t('article.content')" style="width: 100%">
          <Edit @editorChange="editorChange" ref="editorRef" />
        </el-form-item>
      </el-form>
    </el-card>

    <Dialog v-model:dialogVisible="dialogVisible" :title="title" width="1000">
      <template #content>
        <el-form :model="form" ref="formRef2" :rules="rules">
          <el-form-item prop="title" :label="t('article.title')" style="width: 100%">
            <el-input v-model="form.title"></el-input>
          </el-form-item>
          <el-form-item
            prop="articleDescription"
            :label="t('article.description')"
            style="width: 100%"
          >
            <el-input
              v-model="form.articleDescription"
              maxlength="300"
              :rows="3"
              show-word-limit
              type="textarea"
              :placeholder="t('article.inputDescription')"
            />
          </el-form-item>
          <el-form-item :label="t('article.category')" prop="categoryId" style="width: 100%">
            <el-select v-model="form.categoryId" :placeholder="t('article.selectCategory')">
              <el-option
                v-for="item in categoryList"
                :key="item.id"
                :label="item.categoryName"
                :value="item.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item prop="tagIds" :label="t('article.tags')" style="width: 100%">
            <el-select
              v-model="form.tagIds"
              multiple
              :placeholder="t('article.selectTags')"
            >
              <el-option
                v-for="item in tagList"
                :key="item.id"
                :label="item.tagName"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item prop="cover" :label="t('article.cover')">
            <el-upload
              class="avatar-uploader"
              action="#"
              :auto-upload="false"
              :show-file-list="false"
              :on-change="handleAvatarChange"
            >
              <!-- <el-icon  class="avatar-uploader-icon"><Plus /></el-icon> -->
              <img
                v-if="imageUrl"
                :src="imageUrl"
                alt="avatar"
                class="avatar"
              />
              <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
            </el-upload>
          </el-form-item>
          <el-form-item :label="t('article.isTop')" style="width: 100%">
            <el-switch
              :active-value="1"
              :inactive-value="2"
              v-model="form.isTop"
            />
          </el-form-item>
          <el-form-item v-if="form.isTop == 1" :label="t('article.order')" style="width: 100%">
            <el-input-number
              v-model="form.order"
              :min="1"
              :max="10"
              @change="handleChange"
            />
          </el-form-item>
          <el-form-item :label="t('article.status')">
            <el-radio-group v-model="form.status">
              <el-radio :value="1">{{ t('article.public') }}</el-radio>
              <el-radio :value="2">{{ t('article.private') }}</el-radio>
              <el-radio :value="3">{{ t('article.draft') }}</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item :label="t('article.type')">
            <el-radio-group v-model="form.type">
              <el-radio :value="1">{{ t('article.original') }}</el-radio>
              <el-radio :value="2">{{ t('article.repost') }}</el-radio>
              <el-radio :value="3">{{ t('article.translation') }}</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item prop="originUrl" v-if="form.type != 1" :label="t('article.originUrl')">
            <el-input
              :rows="5"
              resize="none"
              show-word-limit
              maxlength="255"
              v-model="form.originUrl"
              type="textarea"
              :placeholder="t('article.inputOriginUrl')"
            />
          </el-form-item>
        </el-form>
      </template>
      <template #footer>
        <el-button @click="cal">{{ t('btn.cancel') }}</el-button>
        <el-button
          type="primary"
          @click="onSub"
          :loading="isSubmitting"
          :disabled="isSubmitting"
        >
          {{
            isSubmitting
              ? isEdit
                ? t('article.editing')
                : t('article.publishing')
              : isEdit
              ? t('article.editArticle')
              : t('article.publishArticle')
          }}
        </el-button>
      </template>
    </Dialog>
  </div>
</template>

<script setup>
import { DocumentChecked, Plus } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import {
  uploadImage,
  addArticle,
  getArticleDetail,
  updateArticle,
} from "@/api/article";
import { getCategoryDict } from "@/api/ArticleCategory";
import { getTagDictionary } from "@/api/ArticleTag";
import { ref, computed, onMounted } from "vue";
import { onBeforeRouteUpdate } from "vue-router";
import userStore from "@/store/userStore";
import { useRoute } from "vue-router";
import { getMinioUrl } from "@/utils/resourceUtils";
import { useI18n } from "vue-i18n";

const { t } = useI18n();
const minioUrl = getMinioUrl();
const route = useRoute();

const store = userStore();
const dialogVisible = ref(false);
const title = ref(t('article.publishArticle'));
const formRef = ref();
const formRef2 = ref();
const editorRef = ref();
const isSubmitting = ref(false); // 控制提交按钮的加载状态
const isEdit = ref(false); // 控制是编辑还是新增模式
const articleId = ref(null); // 存储文章ID
const form = ref({
  id: "", // 文章ID，编辑时使用
  authorId: "",
  title: "",
  valueHtml: "",
  articleDescription: "",
  categoryId: "",
  tagIds: [],
  articleCover: "",
  cover: "",
  isTop: 2, //是否顶置
  order: 1, //排序
  status: 1, //1公开,2私密,3草稿箱
  originUrl: "", //原文链接
  type: 1, //1原创,2转载,3翻译
});

// 存储分类和标签列表
const categoryList = ref([]);
const tagList = ref([]);
const imageUrl = ref(null);
// 动态规则，编辑模式下背景图不是必填项
const rules = computed(() => ({
  title: [{ required: true, message: t('article.inputTitle'), trigger: "blur" }],
  valueHtml: [{ required: true, message: t('article.inputContent'), trigger: "blur" }],
  articleDescription: [
    { required: true, message: t('article.inputDescription'), trigger: "blur" },
  ],
  categoryId: [
    { required: true, message: t('article.selectCategory'), trigger: "change" },
  ],
  tagIds: [{ required: true, message: t('article.selectTags'), trigger: "change" }],
  cover: [
    { required: !isEdit.value, message: t('article.uploadCover'), trigger: "change" },
  ],
  originUrl: [
    {
      required: form.value.type != 1,
      message: t('article.inputOriginUrl'),
      trigger: "change",
    },
  ],
}));
const beforeAvatarUpload = (rawFile) => {
  const type = ["image/jpeg", "image/jpg", "image/png", "image/svg"];
  if (!type.includes(rawFile.type)) {
    ElMessage.error(t('article.imageFormatError'));
    return false;
  }
  if (rawFile.size / 1024 / 1024 > 2) {
    ElMessage.error(t('article.imageSizeError'));
    return false;
  }
  return true;
};

const handleAvatarChange = (file) => {
  if (beforeAvatarUpload(file.raw)) {
    imageUrl.value = URL.createObjectURL(file.raw);
    form.value.cover = file;
  }
};
const editorChange = (data) => {
  form.value.valueHtml = data;
  if (data === "") {
    form.value.valueHtml = "";
  }
};

const submitForm = () => {
  // 首先手动检查valueHtml是否为空
  if (!form.value.valueHtml || form.value.valueHtml.trim() === "") {
    ElMessage.warning(t('article.inputContent'));

    return;
  }

  formRef.value.validate((valid) => {
    if (valid) {
      dialogVisible.value = true;
    }
  });
};

const cal = () => {
  dialogVisible.value = false;
};
const onSub = async () => {
  // 设置提交中状态
  isSubmitting.value = true;

  try {
    formRef2.value.validate(async (valid) => {
      if (valid) {
        try {
          // 上传图片
          await uploadCover();

          if (form.value.isTop == 2) {
            form.value.order = null;
          }

          // 整合数据
          const finalArticle = arrangeArticle(form.value);

          // 根据是编辑还是新增调用不同的接口
          let articleRes;
          if (isEdit.value) {
            articleRes = await updateArticle(finalArticle);

            ElMessage.success(t('article.editSuccess'));
          } else {
            articleRes = await addArticle(finalArticle);
            ElMessage.success(t('article.publishSuccess'));
            form.value = {
              id: "",
              authorId: "",
              title: "",
              valueHtml: "",
              articleDescription: "",
              categoryId: "",
              tagIds: [],
              articleCover: "",
              cover: "",
              isTop: 2,
              order: 1,
              status: 1,
              originUrl: "",
              type: 1,
            };

            // 重置图片预览
            imageUrl.value = null;

            // 清空编辑器内容
            if (editorRef.value && editorRef.value.clearContent) {
              editorRef.value.clearContent();
            }
          }

          // 关闭对话框
          dialogVisible.value = false;

          // 重置表单
        } catch (error) {
          ElMessage.error(t('article.publishError'));
        } finally {
          // 无论成功失败，都要重置提交状态
          isSubmitting.value = false;
        }
      } else {
        // 表单验证失败时也要重置提交状态
        isSubmitting.value = false;
      }
    });
  } catch (error) {
    ElMessage.error(t('article.operationError'));
    isSubmitting.value = false;
  }
};
// 加载文章详情
const loadArticleDetail = async (id) => {
  try {
    const res = await getArticleDetail(id);
    if (res.code === 200) {
      const articleData = res.data;

      // 设置表单数据
      form.value.id = articleData.id;
      form.value.authorId = articleData.authorId;
      form.value.title = articleData.articleTitle;
      form.value.valueHtml = articleData.articleContent;
      form.value.articleDescription = articleData.articleDescription;
      form.value.categoryId = articleData.category?.id;
      form.value.tagIds = articleData.tagLists?.map((tag) => tag.id) || [];
      form.value.articleCover = articleData.articleCover;
      form.value.isTop = articleData.isTop;
      form.value.order = articleData.order || 1;
      form.value.status = articleData.status;
      form.value.type = articleData.type;
      form.value.originUrl = articleData.originUrl;

      // 设置图片预览
      imageUrl.value = minioUrl + articleData.articleCover;

      // 设置编辑器内容
      if (editorRef.value && editorRef.value.setHtml) {
        editorRef.value.setHtml(articleData.articleContent);
      }

      // 更新页面标题
      title.value = t('article.editArticle');
      isEdit.value = true;
    } else {
      ElMessage.error(t('article.getDetailError'));
    }
  } catch (error) {
    ElMessage.error(t('article.getDetailRetry'));
  }
};

const arrangeArticle = (data) => {
  //   authorId:"",
  // title: "",
  // valueHtml: "",
  // articleDescription: "",
  // categoryId: "",
  // tagIds: [],
  // articleCover:"",
  // cover:'',
  // isTop:2,//是否顶置
  // order:null,//排序
  // status:1,//1公开,2私密,3草稿箱
  // originUrl:"",//原文链接
  // type:1,//1原创,2转载,3翻译
  data.authorId = store.userInfo.id;
  let category = {};
  let tagLists = [];
  categoryList.value.forEach((cateItem) => {
    if (cateItem.id == data.categoryId) {
      category = cateItem;
    }
  });
  data.tagIds.forEach((id) => {
    tagList.value.forEach((itemTag) => {
      if (id == itemTag.id) {
        tagLists.push(itemTag);
      }
    });
  });

  return {
    id: data.id, // 编辑时需要传入ID
    articleTitle: data.title,
    authorId: data.authorId,
    category,
    tagLists,
    articleContent: data.valueHtml,
    articleCover: data.articleCover,
    isTop: data.isTop,
    status: data.status,
    type: data.type,
    originUrl: data.originUrl,
    articleDescription: data.articleDescription,
    order: data.order,
  };
};
const uploadCover = async () => {
  if (form.value.cover) {
    const formData = new FormData();
    formData.append("file", form.value.cover.raw);
    const res = await uploadImage(formData);

    if (res.code === 200) {
      const { url } = res.data;
      form.value.articleCover = url;
    } else {
      // 图片上传失败时抛出错误
      throw new Error(t('article.uploadError'));
    }
  }
};

const resetForm = () => {
  form.value = { id: '', authorId: '', title: '', valueHtml: '', articleDescription: '', categoryId: '', tagIds: [], articleCover: '', cover: '', isTop: 2, order: 1, status: 1, originUrl: '', type: 1 }
}

const init = (isEditMode) => {
  isEdit.value = isEditMode
  articleId.value = isEditMode ? route.query.articleId : null
  if (isEditMode) {
    Promise.all([getCategoryDict(), getTagDictionary()]).then(([cr, tr]) => {
      categoryList.value = cr.data || []; tagList.value = tr.data || []
      loadArticleDetail(articleId.value)
    })
  } else {
    resetForm()
    editorRef.value?.clearContent()
    Promise.all([getCategoryDict(), getTagDictionary()]).then(([cr, tr]) => {
      categoryList.value = cr.data || []; tagList.value = tr.data || []
    })
  }
}

onMounted(() => { init(!!route.query.articleId) })
onBeforeRouteUpdate((to) => { init(!!to.query.articleId) })
</script>

<style lang="scss" scoped>
@import url("../../assets/style/card.scss");
// .el-card {
//   height: 100%;
//   overflow-y: auto;
//   background: var(--bg-color);
//   border: 1px solid var(--table-border);

// }

.el-table :deep(th.el-table__cell) {
  background: var(--bg-color);
  color: var(--color-font);
}

.el-table :deep(tr) {
  background: var(--bg-color);
  color: var(--color-font);
}

.el-table :deep(td.el-table__cell),
.el-table :deep(th.el-table__cell.is-leaf) {
  border: 1px solid var(--table-border);
}

:deep(.el-table--fit) {
  border: none !important;
}

:deep(.el-table__inner-wrapper:before) {
  display: none;
}

.avatar-uploader .avatar {
  width: 200px;
  height: 200px;
  display: block;
  object-fit: cover;
}

.avatar-uploader :deep(.el-upload) {
  border: 1px dashed #dcdfe6;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: 0.2s;
}

.avatar-uploader :deep(.el-upload:hover) {
  border-color: #409eff;
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 200px;
  height: 200px;
  text-align: center;
  line-height: 200px;
}
</style>