<template>
  <div>
    <el-card>
      <el-form :inline="true" :model="form" ref="formRef" :rules="rules">
        <el-form-item prop="title" label="文章标题" style="width: 65%">
          <el-input v-model="form.title"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            @click="submitForm"
            :icon="DocumentChecked"
            >{{ isEdit ? "修改文章" : "发布文章" }}</el-button
          >
        </el-form-item>
        <el-form-item prop="valueHtml" label="文章内容" style="width: 100%">
          <Edit @editorChange="editorChange" ref="editorRef" />
        </el-form-item>
      </el-form>
    </el-card>

    <Dialog v-model:dialogVisible="dialogVisible" :title="title" width="1000">
      <template #content>
        <el-form :model="form" ref="formRef2" :rules="rules">
          <el-form-item prop="title" label="文章标题" style="width: 100%">
            <el-input v-model="form.title"></el-input>
          </el-form-item>
          <el-form-item
            prop="articleDescription"
            label="文章描述"
            style="width: 100%"
          >
            <el-input
              v-model="form.articleDescription"
              maxlength="300"
              :rows="3"
              show-word-limit
              type="textarea"
              placeholder="请输入文章描述"
            />
          </el-form-item>
          <el-form-item label="文章分类" prop="categoryId" style="width: 100%">
            <el-select v-model="form.categoryId" placeholder="请选择文章分类">
              <el-option
                v-for="item in categoryList"
                :key="item.id"
                :label="item.categoryName"
                :value="item.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item prop="tagIds" label="文章标签" style="width: 100%">
            <el-select
              v-model="form.tagIds"
              multiple
              placeholder="请选择文章标签"
            >
              <el-option
                v-for="item in tagList"
                :key="item.id"
                :label="item.tagName"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item prop="cover" label="文章背景图">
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
          <el-form-item label="是否顶置" style="width: 100%">
            <el-switch
              :active-value="1"
              :inactive-value="2"
              v-model="form.isTop"
            />
          </el-form-item>
          <el-form-item v-if="form.isTop == 1" label="排序" style="width: 100%">
            <el-input-number
              v-model="form.order"
              :min="1"
              :max="10"
              @change="handleChange"
            />
          </el-form-item>
          <el-form-item label="状态">
            <el-radio-group v-model="form.status">
              <el-radio :value="1">公开</el-radio>
              <el-radio :value="2">私密</el-radio>
              <el-radio :value="3">草稿箱</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="文章类型">
            <el-radio-group v-model="form.type">
              <el-radio :value="1">原创</el-radio>
              <el-radio :value="2">转载</el-radio>
              <el-radio :value="3">翻译</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item prop="originUrl" v-if="form.type != 1" label="原文链接">
            <el-input
              :rows="5"
              resize="none"
              show-word-limit
              maxlength="255"
              v-model="form.originUrl"
              type="textarea"
              placeholder="请输入原文链接"
            />
          </el-form-item>
        </el-form>
      </template>
      <template #footer>
        <el-button @click="cal">取消</el-button>
        <el-button
          type="primary"
          @click="onSub"
          :loading="isSubmitting"
          :disabled="isSubmitting"
        >
          {{
            isSubmitting
              ? isEdit
                ? "修改中..."
                : "发布中..."
              : isEdit
              ? "修改文章"
              : "发布文章"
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
import { ref, onMounted, computed } from "vue";
import userStore from "@/store/userStore";
import { useRoute } from "vue-router";
import { getMinioUrl } from "@/utils/resourceUtils";
const minioUrl = getMinioUrl();
const route = useRoute();

const store = userStore();
const dialogVisible = ref(false);
const title = ref("发布文章");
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
  title: [{ required: true, message: "请输入文章标题", trigger: "blur" }],
  valueHtml: [{ required: true, message: "请输入文章内容", trigger: "blur" }],
  articleDescription: [
    { required: true, message: "请输入文章描述", trigger: "blur" },
  ],
  categoryId: [
    { required: true, message: "请选择文章分类", trigger: "change" },
  ],
  tagIds: [{ required: true, message: "请选择文章标签", trigger: "change" }],
  cover: [
    { required: !isEdit.value, message: "请上传文章背景图", trigger: "change" },
  ],
  originUrl: [
    {
      required: form.value.type != 1,
      message: "请输入链接",
      trigger: "change",
    },
  ],
}));
const beforeAvatarUpload = (rawFile) => {
  const type = ["image/jpeg", "image/jpg", "image/png", "image/svg"];
  if (!type.includes(rawFile.type)) {
    ElMessage.error("上传图片格式必须为jpg、jpeg、png、svg");
    return false;
  }
  if (rawFile.size / 1024 / 1024 > 2) {
    ElMessage.error("上传图片大小不能超过2MB");
    return false;
  }
  return true;
};

const handleAvatarChange = (file) => {
  if (beforeAvatarUpload(file.raw)) {
    console.log("上传", file);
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
    ElMessage.warning("请输入文章内容");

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

            ElMessage.success("文章修改成功！");
          } else {
            articleRes = await addArticle(finalArticle);
            ElMessage.success("文章发布成功！");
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

          console.log(articleRes);

          // 关闭对话框
          dialogVisible.value = false;

          // 重置表单
        } catch (error) {
          console.error("发布文章失败:", error);
          ElMessage.error("发布文章失败，请稍后重试！");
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
    // 捕获外部可能的错误
    console.error("提交处理异常:", error);
    ElMessage.error("操作异常，请稍后重试！");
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
      title.value = "修改文章";
      isEdit.value = true;
    } else {
      ElMessage.error("获取文章详情失败");
    }
  } catch (error) {
    console.error("获取文章详情失败:", error);
    ElMessage.error("获取文章详情失败，请稍后重试！");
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
    console.log(cateItem.id);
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
      console.log("上传的文件", url);
      form.value.articleCover = url;
    } else {
      // 图片上传失败时抛出错误
      throw new Error("图片上传失败");
    }
  }
};

onMounted(() => {
  console.log(route.query.articleId, "路由");

  // 设置articleId和编辑模式
  if (route.query.articleId) {
    articleId.value = route.query.articleId;
  }

  // 使用Promise.all同时调用分类和标签接口
  Promise.all([getCategoryDict(), getTagDictionary()])
    .then(([categoryResponse, tagResponse]) => {
      // 假设接口返回的数据结构是 {data: [...]}
      categoryList.value = categoryResponse.data || [];
      tagList.value = tagResponse.data || [];
      console.log("分类列表:", categoryList.value);
      console.log("标签列表:", tagList.value);

      // 如果有articleId，加载文章详情
      if (articleId.value) {
        loadArticleDetail(articleId.value);
      }
    })
    .catch((error) => {
      ElMessage.error("获取分类和标签数据失败");
      console.error("请求失败:", error);
    });
});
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