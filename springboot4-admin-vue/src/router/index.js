import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

// 配置 NProgress
NProgress.configure({ showSpinner: false })

// 使用 Vite 的 glob 导入预加载所有 views 下的组件
// 这样可以解决动态导入路径无法解析的问题
// 注意：glob 返回的键是相对于项目根目录的路径
const componentModules = import.meta.glob('/src/views/**/*.vue', { eager: false })

/**
 * 动态加载组件
 * @param {string} componentPath - 组件路径，例如 'system/permission/index' 或 'system/permission/index.vue' 或 'Layout'
 * @returns {Promise} 组件导入 Promise
 */
function loadComponent(componentPath) {
  // 规范化路径
  let path = componentPath.trim().replace(/\\/g, '/')
  // 去除开头的斜杠
  if (path.startsWith('/')) {
    path = path.substring(1)
  }
  
  // 特殊处理：Layout 组件在 layouts 目录下
  if (path === 'Layout' || path === 'Layout.vue') {
    return import('@/layouts/index.vue')
  }
  
  // 确保包含 .vue 扩展名
  if (!path.endsWith('.vue')) {
    path = `${path}.vue`
  }
  
  // 构建匹配路径（import.meta.glob 返回的键格式是 '/src/views/...'）
  const fullPath = `/src/views/${path}`
  
  // 尝试从预加载的模块中获取
  if (componentModules[fullPath]) {
    return componentModules[fullPath]()
  }
  
  // 如果预加载中没有，尝试直接导入（作为回退）
  // 使用动态导入，但需要确保路径正确
  return import(/* @vite-ignore */ `@/views/${path}`)
    .catch(error => {
      console.error(`无法加载组件: @/views/${path}`, error)
      console.log('可用的组件路径:', Object.keys(componentModules).filter(k => k.includes(path)))
      // 返回一个简单的错误组件
      return {
        default: {
          name: 'ComponentLoadError',
          template: '<div style="padding: 20px; text-align: center; color: #f56c6c;"><h3>组件加载失败</h3><p>路径: @/views/' + path + '</p><p>请检查组件文件是否存在</p></div>'
        }
      }
    })
}

// 基础路由（不需要权限的页面）
const constantRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: {
      title: '登录',
      requiresAuth: false
    }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/layouts/index.vue'),
    redirect: '/dashboard',
    meta: {
      requiresAuth: true
    },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: {
          title: '首页',
          icon: 'HomeFilled'
        }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: {
          title: '个人中心',
          icon: 'User',
          hidden: true
        }
      }
    ]
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes
})

/**
 * 将后端菜单数据转换为前端路由配置
 * @param {Array} menus - 后端返回的菜单树
 * @param {string} parentPath - 父路由路径（用于计算子路由的相对路径）
 * @returns {Array} 路由配置数组
 */
function convertMenusToRoutes(menus, parentPath = '') {
  const routes = []
  
  if (!menus || !Array.isArray(menus)) {
    return routes
  }
  
  for (const menu of menus) {
    // 只处理菜单类型（type=1），忽略按钮类型（type=2）
    if (menu.type !== 1) {
      continue
    }
    
    // 如果菜单不可见，跳过
    if (menu.visible === 0) {
      continue
    }
    
    // 处理路径：如果是绝对路径，转换为相对路径（去掉开头的 /）
    let routePath = menu.path
    if (routePath) {
      // 如果路径以 / 开头，去掉开头的 /
      if (routePath.startsWith('/')) {
        routePath = routePath.substring(1)
      }
      
      // 如果有父路径，计算相对路径
      if (parentPath && routePath.startsWith(parentPath + '/')) {
        // 子路由的路径应该是相对于父路由的
        routePath = routePath.substring(parentPath.length + 1)
      }
    } else if (menu.code) {
      // 如果没有 path，使用 code 转换为路径
      routePath = menu.code.replace(/:/g, '/')
      // 如果有父路径，计算相对路径
      if (parentPath && routePath.startsWith(parentPath + '/')) {
        routePath = routePath.substring(parentPath.length + 1)
      }
    } else {
      // 最后使用 id
      routePath = `menu-${menu.id}`
    }
    
    // 计算当前路由的完整路径（用于传递给子路由）
    const currentFullPath = parentPath ? `${parentPath}/${routePath}` : routePath
    
    const route = {
      path: routePath,
      name: menu.code?.replace(/:/g, '_') || `Menu_${menu.id}`,
      meta: {
        title: menu.name,
        icon: menu.icon,
        hidden: menu.visible === 0,
        keepAlive: menu.keepAlive === 1,
        dynamic: true
      }
    }
    
    // 如果有子菜单，递归处理
    if (menu.children && menu.children.length > 0) {
      const children = convertMenusToRoutes(menu.children, currentFullPath)
      if (children.length > 0) {
        // 如果有子菜单，父菜单作为容器，不设置component
        // 注意：即使数据库中有 component（如 'Layout'），也不应该设置，避免与主布局重复
        route.children = children
        // 父菜单作为容器路由，不需要 component
      } else {
        // 如果没有有效的子菜单，设置父菜单的组件
        if (menu.component) {
          route.component = () => loadComponent(menu.component)
        } else {
          // 没有组件也没有子菜单，跳过
          continue
        }
      }
    } else {
      // 没有子菜单，必须设置组件
      if (menu.component) {
        route.component = () => loadComponent(menu.component)
      } else {
        // 如果没有组件路径，跳过（可能是父菜单）
        continue
      }
    }
    
    routes.push(route)
  }
  
  return routes
}

/**
 * 动态添加路由
 * @param {Array} menus - 后端返回的菜单树
 */
function addDynamicRoutes(menus) {
  const routes = convertMenusToRoutes(menus)
  
  if (!routes || routes.length === 0) {
    console.warn('没有可用的路由需要添加')
    return
  }
  
  // 找到基础布局路由
  const layoutRoute = router.getRoutes().find(route => route.path === '/' && route.meta?.requiresAuth)
  
  if (!layoutRoute) {
    console.error('找不到布局路由，无法添加动态路由')
    return
  }
  
  // 如果布局路由没有 name，使用 path 作为标识
  const layoutRouteIdentifier = layoutRoute.name || layoutRoute.path
  
  // 将动态路由添加到布局路由的children中
  routes.forEach(route => {
    // 检查 route 是否有效
    if (!route || !route.path) {
      console.warn('跳过无效的路由:', route)
      return
    }
    
    // 标记为动态路由
    route.meta = route.meta || {}
    route.meta.dynamic = true
    
    // 检查路由是否已存在
    // 构建完整路径（作为子路由时的完整路径）
    const fullPath = `/${route.path}`
    const existingRoute = router.getRoutes().find(r => {
      // 检查完整路径是否匹配
      if (r.path === fullPath || r.path === route.path) {
        if (r.meta?.dynamic) {
          return true
        }
      }
      // 检查是否是子路由（在布局路由的 children 中）
      if (r.children && Array.isArray(r.children)) {
        return r.children.some(child => {
          // 检查相对路径或完整路径
          return (child.path === route.path || child.path === fullPath) && child.meta?.dynamic
        })
      }
      return false
    })
    
    if (!existingRoute) {
      try {
        // 使用 name 或 path 添加路由
        if (layoutRoute.name) {
          router.addRoute(layoutRoute.name, route)
          const childrenInfo = route.children && route.children.length > 0 
            ? ` (包含 ${route.children.length} 个子路由: ${route.children.map(c => c.path).join(', ')})` 
            : ''
          console.log(`已添加动态路由到布局路由: ${route.path} (完整路径: /${route.path})${childrenInfo}`)
        } else {
          // 如果没有 name，直接添加到根路由
          router.addRoute(route)
          const childrenInfo = route.children && route.children.length > 0 
            ? ` (包含 ${route.children.length} 个子路由: ${route.children.map(c => c.path).join(', ')})` 
            : ''
          console.log(`已添加动态路由: ${route.path}${childrenInfo}`)
        }
      } catch (error) {
        console.error(`添加路由失败: ${route.path}`, error)
      }
    } else {
      console.log(`路由已存在，跳过: ${route.path}`)
    }
  })
}

/**
 * 移除动态路由（用于重新加载菜单时）
 */
function removeDynamicRoutes() {
  // 获取所有路由
  const routes = router.getRoutes()
  
  // 移除所有动态添加的路由（包括子路由）
  routes.forEach(route => {
    // 移除动态路由本身
    if (route.meta && route.meta.dynamic) {
      if (route.name) {
        router.removeRoute(route.name)
      }
    }
    // 移除动态子路由
    if (route.children && Array.isArray(route.children)) {
      route.children.forEach(child => {
        if (child.meta && child.meta.dynamic && child.name) {
          router.removeRoute(child.name)
        }
      })
    }
  })
  
  // 找到布局路由，清空其 children（如果都是动态路由）
  const layoutRoute = router.getRoutes().find(route => route.path === '/' && route.meta?.requiresAuth)
  if (layoutRoute && layoutRoute.children) {
    // 移除所有动态子路由
    const staticChildren = layoutRoute.children.filter(child => !child.meta?.dynamic)
    if (staticChildren.length !== layoutRoute.children.length) {
      // 如果有动态路由被移除，更新 children
      // 注意：Vue Router 的 removeRoute 会自动更新 children，这里只是确保
      console.log('已移除动态路由，保留静态路由:', staticChildren.map(c => c.path))
    }
  }
}

// 防止路由守卫重复执行的标志
let isProcessingRoute = false
let processedRoutes = new Set()

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  
  // 1. 处理登录页访问（优先处理，避免其他逻辑干扰）
  if (to.path === '/login') {
    if (userStore.isLoggedIn) {
      // 已登录用户访问登录页，重定向到首页
      next('/')
      return
    }
    // 未登录，允许访问登录页
    next()
    return
  }
  
  // 2. 如果路由已经匹配，检查登录状态和权限
  if (to.matched.length > 0) {
    // 检查是否需要认证
    const requiresAuth = to.meta && to.meta.requiresAuth !== false
    // 默认情况下，除了登录页，其他页面都需要认证（根据实际需求调整）
    const needsAuth = requiresAuth || (to.path !== '/' && to.path !== '/login')
    
    if (needsAuth && !userStore.isLoggedIn) {
      // 需要登录但未登录，跳转到登录页
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      })
      return
    }
    
    // 已登录或不需要认证，直接通过
    next()
    return
  }
  
  // 3. 防止重复处理同一个路由（避免循环）
  if (isProcessingRoute || processedRoutes.has(to.path)) {
    // 如果正在处理或已处理过，直接通过（避免循环）
    console.log(`路由正在处理中，跳过: ${to.path}`)
    next()
    return
  }
  
  NProgress.start()
  isProcessingRoute = true
  processedRoutes.add(to.path)
  
  // 5秒后清除处理标志（防止内存泄漏）
  setTimeout(() => {
    processedRoutes.delete(to.path)
    isProcessingRoute = false
  }, 5000)
  
  // 4. 检查登录状态（对于未匹配的路由）
  // 如果已登录，初始化用户信息（从 localStorage 恢复）
  if (userStore.isLoggedIn && !userStore.userInfo) {
    userStore.initUserInfo()
  }
  
  // 5. 对于需要认证的页面，检查是否已登录
  // 判断是否需要认证：有 meta.requiresAuth 且为 true，或者路径不是登录页和首页
  const requiresAuth = (to.meta && to.meta.requiresAuth !== false) || (to.path !== '/' && to.path !== '/login')
  
  if (requiresAuth && !userStore.isLoggedIn) {
    // 需要登录但未登录，跳转到登录页
    isProcessingRoute = false
    processedRoutes.delete(to.path)
    next({
      path: '/login',
      query: { redirect: to.fullPath }
    })
    NProgress.done()
    return
  }
  
  // 3. 对于已登录用户，确保菜单数据已加载（无论是否需要认证）
  if (userStore.isLoggedIn) {
    // 初始化用户信息（从 localStorage 恢复）
    if (!userStore.userInfo) {
      userStore.initUserInfo()
    }
    
    // 如果已登录但没有菜单数据，先获取菜单数据
    if (userStore.userInfo && (!userStore.userInfo.menus || userStore.userInfo.menus.length === 0)) {
      try {
        console.log('菜单数据不存在，正在获取菜单数据...')
        await userStore.fetchUserPermissions()
      } catch (error) {
        console.error('获取菜单数据失败:', error)
        // 如果获取失败，可能是 token 过期，清除登录状态
        const status = error.response?.status || error.status
        if (status === 401 || status === 403) {
          userStore.token = ''
          userStore.refreshToken = ''
          userStore.userInfo = null
          localStorage.removeItem('token')
          localStorage.removeItem('refreshToken')
          localStorage.removeItem('userInfo')
          next({
            path: '/login',
            query: { redirect: to.fullPath }
          })
          NProgress.done()
          return
        }
      }
    }
    
    // 如果有菜单数据，确保路由已添加
    if (userStore.userInfo && userStore.userInfo.menus && userStore.userInfo.menus.length > 0) {
      const routes = router.getRoutes()
      const hasDynamicRoutes = routes.some(route => route.meta && route.meta.dynamic)
      
      if (!hasDynamicRoutes) {
        console.log('动态路由不存在，正在添加动态路由...')
        addDynamicRoutes(userStore.userInfo.menus)
      }
      
      // 添加路由后，检查目标路由是否存在（用于直接访问的情况）
      if (to.path !== '/' && to.path !== '/login') {
        // 辅助函数：检查路由是否存在
        const checkRouteExists = (targetPath) => {
          const normalizedTarget = targetPath.replace(/\/$/, '')
          const allRoutes = router.getRoutes()
          
          return allRoutes.some(r => {
            const normalizedRoutePath = r.path.replace(/\/$/, '')
            if (normalizedRoutePath === normalizedTarget) {
              return true
            }
            
            if (r.children && Array.isArray(r.children)) {
              return r.children.some(child => {
                let childFullPath
                if (r.path === '/') {
                  childFullPath = `/${child.path}`
                } else {
                  const parentPath = normalizedRoutePath.startsWith('/') ? normalizedRoutePath : `/${normalizedRoutePath}`
                  childFullPath = `${parentPath}/${child.path}`
                }
                
                const normalizedChildPath = childFullPath.replace(/\/$/, '')
                if (normalizedChildPath === normalizedTarget) {
                  return true
                }
                
                if (child.children && Array.isArray(child.children)) {
                  return child.children.some(grandChild => {
                    const grandChildFullPath = `${normalizedChildPath}/${grandChild.path}`
                    const normalizedGrandChildPath = grandChildFullPath.replace(/\/$/, '')
                    return normalizedGrandChildPath === normalizedTarget
                  })
                }
                
                return false
              })
            }
            return false
          })
        }
        
        const routeExists = checkRouteExists(to.path)
        
        if (routeExists) {
          // 路由存在，使用 next() 重新导航（不要使用 router.replace，会触发循环）
          console.log(`路由已存在: ${to.path}，重新导航`)
          isProcessingRoute = false
          next({ ...to, replace: true })
          NProgress.done()
          return
        } else {
          console.warn(`路由不存在: ${to.path}，将在后续步骤中处理`)
        }
      }
    }
  }
  
  // 6. 检查需要登录的页面（对于未匹配的路由，如果 to.meta 存在）
  // 注意：步骤5已经检查了登录状态，这里主要是处理 to.meta.requiresAuth 的情况
  if (to.meta && to.meta.requiresAuth) {
    // 需要登录的页面
    if (!userStore.isLoggedIn) {
      // 未登录，跳转到登录页
      isProcessingRoute = false
      processedRoutes.delete(to.path)
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      })
      NProgress.done()
      return
    }
    
    // 已登录，菜单数据应该已经在步骤5中加载
    if (userStore.userInfo && userStore.userInfo.menus) {
      // 如果已有菜单数据，确保路由已添加
      const routes = router.getRoutes()
      const hasDynamicRoutes = routes.some(route => route.meta && route.meta.dynamic)
      
      if (!hasDynamicRoutes) {
        // 添加动态路由
        addDynamicRoutes(userStore.userInfo.menus)
        // 重新导航到目标路由
        next({ ...to, replace: true })
        NProgress.done()
        return
      }
      
      // 检查目标路由是否存在
      // 使用 router.getRoutes() 检查路由是否存在，而不是 router.resolve()
      const allRoutes = router.getRoutes()
      
      // 辅助函数：检查路由是否存在
      const checkRouteExists = (targetPath) => {
        // 规范化目标路径
        const normalizedTarget = targetPath.replace(/\/$/, '')
        
        return allRoutes.some(r => {
          // 检查完整路径（精确匹配）
          const normalizedRoutePath = r.path.replace(/\/$/, '')
          if (normalizedRoutePath === normalizedTarget) {
            return true
          }
          
          // 检查子路由（递归检查嵌套的子路由）
          if (r.children && Array.isArray(r.children)) {
            return r.children.some(child => {
              // 构建子路由的完整路径
              let childFullPath
              if (r.path === '/') {
                // 如果父路由是根路径，子路由路径直接加上 /
                childFullPath = `/${child.path}`
              } else {
                // 否则，拼接父路径和子路径
                const parentPath = normalizedRoutePath.startsWith('/') ? normalizedRoutePath : `/${normalizedRoutePath}`
                childFullPath = `${parentPath}/${child.path}`
              }
              
              // 规范化子路由完整路径
              const normalizedChildPath = childFullPath.replace(/\/$/, '')
              
              // 检查是否匹配
              if (normalizedChildPath === normalizedTarget) {
                return true
              }
              
              // 如果子路由也有子路由，递归检查（处理多层嵌套）
              if (child.children && Array.isArray(child.children)) {
                return child.children.some(grandChild => {
                  const grandChildFullPath = `${normalizedChildPath}/${grandChild.path}`
                  const normalizedGrandChildPath = grandChildFullPath.replace(/\/$/, '')
                  return normalizedGrandChildPath === normalizedTarget
                })
              }
              
              return false
            })
          }
          return false
        })
      }
      
      const routeExists = checkRouteExists(to.path)
      
      // 调试：输出当前所有路由结构
      if (!routeExists && to.path !== '/' && to.path !== '/login') {
        console.log('=== 路由检查调试 ===')
        console.log('目标路径:', to.path)
        console.log('当前所有路由:', allRoutes.map(r => ({
          path: r.path,
          name: r.name,
          children: r.children?.map(c => ({
            path: c.path,
            name: c.name,
            fullPath: r.path === '/' ? `/${c.path}` : `${r.path}/${c.path}`
          }))
        })))
      }
      
      // 如果路由不存在且不是根路径，尝试根据菜单数据加载路由
      if (!routeExists && to.path !== '/' && to.path !== '/login') {
        console.warn(`路由不存在: ${to.path}，尝试根据菜单数据加载路由`)
        
        // 如果还没有菜单数据，先获取菜单数据
        if (!userStore.userInfo || !userStore.userInfo.menus || userStore.userInfo.menus.length === 0) {
          try {
            console.log('菜单数据不存在，正在获取菜单数据...')
            await userStore.fetchUserPermissions()
          } catch (error) {
            console.error('获取菜单数据失败:', error)
            // 如果获取失败，可能是权限问题，跳转到首页
            next('/')
            NProgress.done()
            return
          }
        }
        
        // 如果有菜单数据，重新添加路由
        if (userStore.userInfo && userStore.userInfo.menus && userStore.userInfo.menus.length > 0) {
          console.log('重新添加动态路由...')
          removeDynamicRoutes()
          addDynamicRoutes(userStore.userInfo.menus)
          
          // 重新检查路由是否存在
          const routeExistsAfterAdd = checkRouteExists(to.path)
          
          if (routeExistsAfterAdd) {
            // 路由已存在，重新导航
            console.log(`路由已添加: ${to.path}，重新导航`)
            isProcessingRoute = false
            next({ ...to, replace: true })
            NProgress.done()
            return
          } else {
            // 路由仍然不存在，可能是路径不匹配或用户没有权限
            console.warn(`路由仍然不存在: ${to.path}，可能是路径不匹配或用户没有权限`)
            const allRoutesAfterAdd = router.getRoutes()
            console.log('当前所有路由:', allRoutesAfterAdd.map(r => ({ 
              path: r.path, 
              name: r.name, 
              children: r.children?.map(c => ({ 
                path: c.path, 
                name: c.name,
                fullPath: r.path === '/' ? `/${c.path}` : `${r.path}/${c.path}`
              })) 
            })))
            // 跳转到首页
            isProcessingRoute = false
            next('/')
            NProgress.done()
            return
          }
        }
      }
      
      // 如果路由匹配失败（to.matched.length === 0），也尝试重新加载路由
      if (to.matched.length === 0 && to.path !== '/' && to.path !== '/login') {
        console.warn(`路由匹配失败: ${to.path}，尝试重新加载路由`)
        if (userStore.userInfo && userStore.userInfo.menus && userStore.userInfo.menus.length > 0) {
          removeDynamicRoutes()
          addDynamicRoutes(userStore.userInfo.menus)
          isProcessingRoute = false
          next({ ...to, replace: true })
          NProgress.done()
          return
        } else {
          // 如果没有菜单数据，尝试获取
          try {
            await userStore.fetchUserPermissions()
            if (userStore.userInfo && userStore.userInfo.menus) {
              removeDynamicRoutes()
              addDynamicRoutes(userStore.userInfo.menus)
              isProcessingRoute = false
              next({ ...to, replace: true })
              NProgress.done()
              return
            }
          } catch (error) {
            console.error('获取菜单数据失败:', error)
          }
        }
      }
    }
    
    // 权限检查通过，允许访问
    isProcessingRoute = false
    next()
  } else {
    // 不需要登录的页面，但如果是已登录用户访问未知路径，尝试加载路由
    // 或者 to.meta 未定义的情况（直接访问时）
    if (userStore.isLoggedIn && to.path !== '/' && to.path !== '/login') {
      // 检查路由是否存在
      const allRoutes = router.getRoutes()
      const routeExists = allRoutes.some(r => {
        if (r.path === to.path) return true
        if (r.children && Array.isArray(r.children)) {
          return r.children.some(child => {
            let childFullPath
            if (r.path === '/') {
              childFullPath = `/${child.path}`
            } else if (r.path.endsWith('/')) {
              childFullPath = `${r.path}${child.path}`
            } else {
              childFullPath = `${r.path}/${child.path}`
            }
            const normalizedToPath = to.path.replace(/\/$/, '')
            const normalizedChildPath = childFullPath.replace(/\/$/, '')
            return normalizedChildPath === normalizedToPath
          })
        }
        return false
      })
      
      // 如果路由不存在，且有菜单数据，尝试重新添加路由
      if (!routeExists && userStore.userInfo && userStore.userInfo.menus && userStore.userInfo.menus.length > 0) {
        console.log(`路由不存在: ${to.path}，尝试重新添加动态路由`)
        removeDynamicRoutes()
        addDynamicRoutes(userStore.userInfo.menus)
        // 重新导航
        isProcessingRoute = false
        next({ ...to, replace: true })
        NProgress.done()
        return
      }
    }
    
    // 不需要登录的页面，直接允许访问
    isProcessingRoute = false
    next()
  }
  
  // 确保标志位被清除（防止异常情况下标志位未清除）
  setTimeout(() => {
    isProcessingRoute = false
  }, 1000)
})

router.afterEach(() => {
  NProgress.done()
  
  // 设置页面标题
  if (router.currentRoute.value.meta.title) {
    document.title = `${router.currentRoute.value.meta.title} - SpringBoot4 后台管理系统`
  }
})

// 监听菜单更新事件
window.addEventListener('menus-updated', (event) => {
  const menus = event.detail?.menus
  if (menus) {
    // 移除旧的动态路由
    removeDynamicRoutes()
    // 添加新的动态路由
    addDynamicRoutes(menus)
  }
})

export default router
