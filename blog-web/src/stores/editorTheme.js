import { defineStore } from 'pinia'

export const useEditorThemeStore = defineStore('editorTheme', {
  state: () => ({
    // 预览主题
    previewTheme: 'default',
    // 代码主题
    codeTheme: 'atom',
  }),
  
  getters: {
    previewThemeList() {
      return [
        { value: 'default', label: '默认' },
        { value: 'github', label: 'GitHub' },
        { value: 'vuepress', label: 'VuePress' },
        { value: 'mk-cute', label: 'MK Cute' },
        { value: 'smart-blue', label: 'Smart Blue' },
        { value: 'cyanosis', label: 'Cyanosis' },
      ]
    },
    
    codeThemeList() {
      return [
        { value: 'atom', label: 'Atom' },
        { value: 'a11y', label: 'A11y' },
        { value: 'github', label: 'GitHub' },
        { value: 'gradient', label: 'Gradient' },
        { value: 'kimbie', label: 'Kimbie' },
        { value: 'paraiso', label: 'Paraiso' },
        { value: 'qtcreator', label: 'Qt Creator' },
        { value: 'stackoverflow', label: 'Stack Overflow' },
      ]
    },
  },
  
  actions: {
    setPreviewTheme(theme) {
      this.previewTheme = theme
    },
    
    setCodeTheme(theme) {
      this.codeTheme = theme
    },
  },
  
  persist: true, // 持久化存储
})
