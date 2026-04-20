<template>
  <div style="border: 1px solid #ccc; width: 100%; height: 100%;">
    <MdEditor
      v-model="text"
      :theme="theme"
      :language="language"
      :toolbars="toolbars"
      :preview="true"
      :page-fullscreen="false"
      :preview-theme="'default'"
      :code-theme="'atom'"
      @on-change="handleChange"
      @on-upload-img="onUploadImg"
      @on-save="handleSave"
      ref="editorRef"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { MdEditor, config } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import { uploadFile } from '@/api/upload'
import { ElMessage } from 'element-plus'

// 编辑器配置
config({
  editorConfig: {
    // 自定义编辑器配置
  }
})

// 编辑器引用
const editorRef = ref(null)

// 编辑器内容（Markdown格式）
const text = ref('')

// 主题（可根据系统主题切换）
const theme = ref('light') // light | dark

// 语言
const language = ref('zh-CN')

// 工具栏配置
const toolbars = [
  'bold',
  'underline',
  'italic',
  'strikeThrough',
  'title',
  'sub',
  'sup',
  'quote',
  'unorderedList',
  'orderedList',
  'code',
  'link',
  'image',
  'table',
  'mermaid',
  'katex',
  '-',
  'revoke',
  'next',
  'save',
  '=',
  'prettier',
  'pageFullscreen',
  'fullscreen',
  'preview',
  'htmlPreview',
  'catalog'
]

// 内容变化事件
const handleChange = (value) => {
  text.value = value
  emit('editorChange', value)
}

// 保存事件
const handleSave = (value) => {
  ElMessage.success('内容已保存')
  emit('editorChange', value)
}

// 图片上传
const onUploadImg = async (files, callback) => {
  try {
    const results = []
    for (const file of files) {
      const formData = new FormData()
      formData.append('file', file)
      const res = await uploadFile(formData)
      if (res.code === 200) {
        const imageUrl = res.data?.filePath || res.filePath || res.data
        results.push(imageUrl)
      } else {
        ElMessage.error(`图片上传失败: ${res.msg}`)
      }
    }
    // 回调返回图片URL
    callback(results.map(url => ({
      url: url,
      alt: '图片',
      title: '图片'
    })))
  } catch (error) {
    ElMessage.error('图片上传失败')
    console.error('图片上传错误:', error)
  }
}

// 清空编辑器内容
const clearContent = () => {
  text.value = ''
}

// 设置编辑器内容
const setHtml = (html) => {
  // 如果是HTML内容，需要转换为Markdown（这里简化处理，直接设置）
  if (typeof html === 'string') {
    text.value = html
  } else {
    text.value = String(html || '')
  }
}

// 获取Markdown内容
const getMarkdown = () => {
  return text.value
}

// 获取HTML内容（通过预览获取）
const getHtml = () => {
  return editorRef.value?.getHtml() || ''
}

const emit = defineEmits(['editorChange'])

// 暴露方法给父组件
defineExpose({ 
  clearContent, 
  setHtml,
  getMarkdown,
  getHtml 
})
</script>