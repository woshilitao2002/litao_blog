<template>
  <div>
    <ul class="menu-root">
      <template v-for="item in menu" :key="item.id">
        <!-- SubMenu -->
        <li v-if="item.children?.length" class="menu-group"
          :class="{ open: expandedKeys.has(item.id), 'is-parent-active': isParentActive(item) }">
          <div class="menu-title" @click="toggleExpand(item)">
            <i v-if="item.icon" :class="item.icon.split(' ')" />
            <span v-if="!isCollapse" class="label">{{ item.menuName }}</span>
            <i v-if="!isCollapse" class="arrow" />
          </div>
          <ul class="menu-sub" :class="{ hide: !expandedKeys.has(item.id) }">
            <li v-for="child in item.children" :key="child.id" class="menu-item"
              :class="{ active: route.path === child.path }"
              @click.stop="$router.push(child.path)">
              <i v-if="child.icon" :class="child.icon.split(' ')" />
              <span v-if="!isCollapse" class="label">{{ child.menuName }}</span>
            </li>
          </ul>
        </li>

        <!-- 单菜单 -->
        <li v-else class="menu-item solo"
          :class="{ active: route.path === item.path }"
          @click="$router.push(item.path)">
          <i v-if="item.icon" :class="item.icon.split(' ')" />
          <span v-if="!isCollapse" class="label">{{ item.menuName }}</span>
        </li>
      </template>
    </ul>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import http from '@/utils/request'
import { getToken } from '@/utils/Cookie'

const props = defineProps({ isCollapse: Boolean })
const route = useRoute()
const router = useRouter()
const menu = ref([])
const expandedKeys = ref(new Set())

const fetch = async () => {
  if (!getToken()) return
  try { const r = await http.get('/menu/userTree'); if (r.code === 200) menu.value = r.data || [] } catch {}
}
const isParentActive = (i) => i.children?.some(c => route.path === c.path)
const toggleExpand = (i) => {
  if (props.isCollapse) return
  expandedKeys.value.has(i.id) ? expandedKeys.value.delete(i.id) : expandedKeys.value.add(i.id)
}
watch(menu, (l) => { if (!l) return; const s = new Set(); l.forEach(i => { if (i.children?.some(c => c.path === route.path)) s.add(i.id) }); expandedKeys.value = s })
onMounted(fetch)
watch(() => route.path, () => { if (!menu.value.length) fetch() })
</script>

<style scoped>
.menu-root { list-style: none; margin: 0; padding: 8px; display: flex; flex-direction: column; gap: 2px; }

/* 通用 */
.menu-item, .menu-title {
  display: flex; align-items: center;
  height: 40px; padding: 0 12px;
  border-radius: 6px;
  color: var(--aside-text);
  font-size: 14px; cursor: pointer;
  transition: background .15s, color .15s;
  gap: 10px;
  user-select: none;
}
.menu-title { margin-bottom: 0; }
.menu-item i, .menu-title i { font-size: 16px; width: 16px; text-align: center; flex-shrink: 0; }
.label { flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

/* hover */
.menu-item:hover, .menu-title:hover { 
  color: var(--theme-primary); 
  background: var(--el-fill-color-light); 
}

/* active */
.menu-item.active, .solo.active {
  color: var(--theme-primary) !important;
  background: var(--el-fill-color-light) !important;
  font-weight: 700;
}

/* submenu 箭头 */
.arrow {
  width: 14px; height: 14px;
  display: inline-block; position: relative;
  transition: transform .2s; flex-shrink: 0;
  margin-left: auto;
}
.arrow::after {
  content: ''; position: absolute; top: 3px; left: 4px;
  width: 5px; height: 5px;
  border-right: 1.5px solid currentColor;
  border-bottom: 1.5px solid currentColor;
  transform: rotate(45deg);
}
.open > .menu-title .arrow { transform: rotate(90deg); }

/* 子菜单 */
.menu-sub { list-style: none; margin: 0; padding: 0 0 0 28px; overflow: hidden; max-height: 500px; transition: max-height .3s; }
.menu-sub .menu-item { height: 36px; font-size: 13px; color: var(--el-text-color-secondary); }
.menu-sub .menu-item:hover { color: var(--theme-primary); background: var(--el-fill-color-light); }
.menu-sub .menu-item.active { color: var(--theme-primary) !important; background: var(--el-fill-color-light) !important; font-weight: 700; }
.menu-sub.hide { max-height: 0; }

/* 折叠 */
.is-collapsed .menu-item, .is-collapsed .menu-title { justify-content: center; padding: 0; }
.is-collapsed .label, .is-collapsed .arrow, .is-collapsed .menu-sub { display: none; }
</style>
