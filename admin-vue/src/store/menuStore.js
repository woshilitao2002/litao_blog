import {defineStore} from 'pinia'
import {ref} from 'vue'
const menuStore=defineStore('menu',()=>{
  const tabList=ref([{
    path:'/home',
    meta:{
      title:"menu.home"
    }
  }  ])
  //添加
  const addTab=(tab)=>{
  if(tabList.value.some(item=>item.path===tab.path))
  {
    return
  }
  tabList.value.push(tab)
  }
  //删除
  const removeTab=(tab)=>{
      tabList.value=tab
  }
  // 初始化时修复缓存的旧数据
  const initTabList=()=>{
    const titleMap={
      '首页':'menu.home',
      '路由背景':'menu.route',
      '用户管理':'menu.user',
      '角色管理':'menu.role',
      '菜单管理':'menu.menu',
      '个人中心':'menu.center',
      '相册管理':'photo.albumTitle',
      '相册':'menu.photoAlbum',
      '文章':'menu.article',
      '文章列表':'menu.articleList',
      '新增文章':'menu.articleAdd',
      '标签管理':'menu.labelManagement',
      '分类管理':'menu.sortManagement',
      '说说':'menu.talk',
      '说说列表':'menu.talkList',
      '发布说说':'menu.talkPush',
      '网站管理':'menu.site',
      '网站信息管理':'menu.siteManagement',
      '留言管理':'menu.messageManagement',
      '留言管理管理':'menu.messageManagement'
    }
    tabList.value.forEach(item=>{
      if(titleMap[item.meta.title]){
        item.meta.title=titleMap[item.meta.title]
      }
    })
  }
  return {tabList, addTab,removeTab,initTabList}
},{
        persist:true
})
export default  menuStore