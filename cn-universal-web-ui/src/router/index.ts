import type {RouteRecordRaw} from 'vue-router'
import {createRouter, createWebHistory} from 'vue-router'
import {useUserStore} from '@/stores/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: {title: '鐧诲綍', requiresAuth: false}
  },
  {
    path: '/',
    name: 'Dashboard',
    component: () => import('@/views/dashboard/index.vue'),
    meta: {title: '棣栭〉', requiresAuth: true}
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 璺敱瀹堝崼
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  const token = userStore.token

  // 璁剧疆椤甸潰鏍囬
  document.title = `${to.meta.title} - LiexIoT`

  if (to.meta.requiresAuth) {
    if (!token) {
      // 鏈櫥褰曪紝璺宠浆鍒扮櫥褰曢〉
      next({name: 'Login', query: {redirect: to.fullPath}})
      return
    }

    // 宸茬櫥褰曚絾娌℃湁鐢ㄦ埛淇℃伅锛岃幏鍙栫敤鎴蜂俊鎭?    if (!userStore.userInfo) {
      try {
        await userStore.getUserInfo()
        next()
      } catch (error) {
        // 鑾峰彇鐢ㄦ埛淇℃伅澶辫触锛屽彲鑳芥槸 token 杩囨湡
        userStore.logout()
        next({name: 'Login', query: {redirect: to.fullPath}})
      }
      return
    }
  }

  // 宸茬櫥褰曠敤鎴疯闂櫥褰曢〉锛岄噸瀹氬悜鍒伴椤?  if (to.name === 'Login' && token) {
    next({name: 'Dashboard'})
    return
  }

  next()
})

export default router 
