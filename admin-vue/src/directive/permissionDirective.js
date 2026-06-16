import userStore from '@/store/userStore'

/**
 * 按钮级权限指令
 * 用法：
 *   v-permission="'article:delete'"             // 拥有此权限才显示
 *   v-permission="['article:add','article:edit']" // 拥有任一权限即显示
 */
export const vPermission = {
  mounted(el, binding) {
    const store = userStore()
    const perm = binding.value
    if (!perm) return

    const perms = Array.isArray(perm) ? perm : [perm]
    if (!store.hasAnyPermission(perms)) {
      el.parentNode?.removeChild(el)
    }
  }
}

/**
 * 角色指令
 * 用法：v-role="'admin'" 或 v-role="['admin','editor']"
 */
export const vRole = {
  mounted(el, binding) {
    const store = userStore()
    const value = binding.value
    if (!value) return

    const roles = Array.isArray(value) ? value : [value]
    if (!roles.some(r => store.hasRole(r))) {
      el.parentNode?.removeChild(el)
    }
  }
}
