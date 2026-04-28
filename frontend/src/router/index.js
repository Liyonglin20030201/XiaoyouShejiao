import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/Home.vue')
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/user/Profile.vue')
      },
      {
        path: 'profile/:userId',
        name: 'UserProfile',
        component: () => import('@/views/user/UserProfile.vue')
      },
      {
        path: 'messages',
        name: 'Messages',
        component: () => import('@/views/chat/Messages.vue')
      },
      {
        path: 'activities',
        name: 'Activities',
        component: () => import('@/views/activity/ActivityList.vue')
      },
      {
        path: 'activities/:id',
        name: 'ActivityDetail',
        component: () => import('@/views/activity/ActivityDetail.vue')
      },
      {
        path: 'jobs',
        name: 'Jobs',
        component: () => import('@/views/job/JobList.vue')
      },
      {
        path: 'jobs/:id',
        name: 'JobDetail',
        component: () => import('@/views/job/JobDetail.vue')
      },
      {
        path: 'map',
        name: 'Map',
        component: () => import('@/views/map/Map.vue')
      },
      {
        path: 'alumni-verify',
        name: 'AlumniVerify',
        component: () => import('@/views/user/AlumniVerify.vue')
      },
      {
        path: 'enterprise-verify',
        name: 'EnterpriseVerify',
        component: () => import('@/views/user/EnterpriseVerify.vue')
      },
      {
        path: 'donation',
        name: 'Donation',
        component: () => import('@/views/donation/Donation.vue')
      },
      {
        path: 'search',
        name: 'SearchResult',
        component: () => import('@/views/SearchResult.vue')
      },
      {
        path: 'circles',
        name: 'CircleList',
        component: () => import('@/views/circle/CircleList.vue')
      },
      {
        path: 'circles/:circleId',
        name: 'CircleDetail',
        component: () => import('@/views/circle/CircleDetail.vue')
      },
      {
        path: 'points',
        name: 'PointsCenter',
        component: () => import('@/views/points/PointsCenter.vue')
      },
      {
        path: 'medals',
        name: 'MedalsCenter',
        component: () => import('@/views/points/MedalsCenter.vue')
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue')
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/Users.vue')
      },
      {
        path: 'alumni-verify',
        name: 'AdminAlumniVerify',
        component: () => import('@/views/admin/AlumniVerify.vue')
      },
      {
        path: 'enterprise-verify',
        name: 'AdminEnterpriseVerify',
        component: () => import('@/views/admin/EnterpriseVerify.vue')
      },
      {
        path: 'posts',
        name: 'AdminPosts',
        component: () => import('@/views/admin/Posts.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  
  if (to.meta.requiresAuth !== false) {
    if (!userStore.isLoggedIn) {
      next({ name: 'Login', query: { redirect: to.fullPath } })
      return
    }

    if (userStore.isLoggedIn && !userStore.userInfo) {
      try {
        await userStore.fetchUserInfo()
      } catch (error) {
        userStore.logout()
        next({ name: 'Login', query: { redirect: to.fullPath } })
        return
      }
    }

    if (to.meta.requiresAdmin && !userStore.isAdmin) {
      next({ name: 'Home' })
      return
    }
  }

  if ((to.name === 'Login' || to.name === 'Register') && userStore.isLoggedIn) {
    next({ name: 'Home' })
    return
  }

  next()
})

export default router
