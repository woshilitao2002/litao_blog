<template>
  <div class="comment-input-wrapper">
    <div class="comment-input">
      <div class="ci-avatar">
        <img v-if="userAvatar" :src="userAvatar" alt="" />
        <span v-else class="avatar-placeholder">{{ (userName || '?')[0] }}</span>
      </div>
      <div
        ref="inputRef"
        class="input-inputText"
        placeholder="期待能留下你的脚印~"
        :contenteditable="true"
        @focus="focused = true"
        @blur="handleBlur"
        @input="handleInput"
      ></div>
    </div>
    <div v-show="focused" class="comment-toolbar" @mousedown.prevent>
      <span class="emoji-btn" @click.stop="showPicker = !showPicker">😊</span>
      <div v-show="showPicker" class="emoji-picker" @mousedown.prevent>
        <div class="emoji-grid">
          <span v-for="emoji in emojiList" :key="emoji" class="emoji-item" @click="insert(emoji)">{{ emoji }}</span>
        </div>
      </div>
      <template v-if="hasContent">
        <button class="btn-clear" @click="clear">清空</button>
        <button class="btn-submit" @click="submit">发布</button>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const props = defineProps({
  userAvatar: { type: String, default: '' },
  userName: { type: String, default: '' }
})
const emit = defineEmits(['submit'])

const inputRef = ref(null)
const content = ref('')
const focused = ref(false)
const showPicker = ref(false)

const hasContent = computed(() => content.value.trim().length > 0)

const emojiList = [
  '😀','😃','😄','😁','😅','😂','🤣','😊','🥰','😍',
  '🤔','😎','🥳','😢','😭','😡','👍','👎','❤️','💔',
  '🎉','🔥','✨','🌟','💯','🙏','👏','🤝','💪','👀'
]

const handleInput = () => {
  content.value = inputRef.value?.innerText?.trim() || ''
}

const handleBlur = () => {
  focused.value = false
  showPicker.value = false
}

const insert = (emoji) => {
  const el = inputRef.value
  if (!el) return
  el.focus()
  if (window.getSelection) {
    const selection = window.getSelection()
    if (!selection.rangeCount) return
    const range = selection.getRangeAt(0)
    range.deleteContents()
    range.insertNode(document.createTextNode(emoji))
    range.collapse(false)
    selection.removeAllRanges()
    selection.addRange(range)
  } else {
    el.innerText += emoji
  }
  showPicker.value = false
  el.dispatchEvent(new Event('input', { bubbles: true }))
}

const clear = () => {
  if (inputRef.value) inputRef.value.innerText = ''
  content.value = ''
}

const submit = () => {
  if (!content.value.trim()) return
  emit('submit', content.value)
}

defineExpose({ clear, content })
</script>

<style lang="scss" scoped>
.comment-input { display: flex; gap: 12px; align-items: flex-start; }
.ci-avatar {
  width: 40px; height: 40px; border-radius: 50%; overflow: hidden; flex-shrink: 0;
  img { width: 100%; height: 100%; object-fit: cover; }
}
.avatar-placeholder {
  width: 100%; height: 100%; display: flex; align-items: center; justify-content: center;
  background: var(--el-fill-color); color: var(--el-text-color-secondary); font-size: 16px; font-weight: 600;
}
.input-inputText {
  background-color:rgba(255,255,255,.5); border-radius:8px; padding:12px; box-sizing:border-box;
  color:#4b4948; font-size:1.2rem; font-weight:700; transition:all .3s; word-break:break-all;
  box-shadow:0 3px 6px 3px #07111b0f; flex:1; min-height:90px; resize:none; line-height:30px;
  &:focus { outline:none }
  &[placeholder]:empty::before { content:attr(placeholder); color:#999; pointer-events:none }
}
.comment-input-wrapper { position:relative }
.comment-toolbar { display:flex; align-items:center; gap:10px; margin-top:8px; padding-left:4px }
.emoji-btn { font-size:22px; cursor:pointer; user-select:none; transition:transform .2s; &:hover { transform:scale(1.2) } }
.emoji-picker { position:absolute; bottom:100%; left:4px; margin-bottom:8px; background:#fff; border-radius:10px; box-shadow:0 4px 16px rgba(0,0,0,.15); padding:12px; z-index:100 }
.emoji-grid { display:grid; grid-template-columns:repeat(10,1fr); gap:4px }
.emoji-item { width:32px; height:32px; display:flex; align-items:center; justify-content:center; font-size:20px; cursor:pointer; border-radius:6px; &:hover { background:#f0f0f0 } }
.btn-clear,.btn-submit { padding:5px 18px; border:none; border-radius:20px; font-size:14px; cursor:pointer; transition:all .25s; margin-left:auto }
.btn-clear { color:#ff69b4; background:rgba(255,105,180,.1); &:hover { background:rgba(255,105,180,.2) } }
.btn-submit { color:#409eff; background:rgba(64,158,255,.1); &:hover { background:rgba(64,158,255,.25) } }
</style>
