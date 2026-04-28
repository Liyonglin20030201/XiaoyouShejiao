<template>
  <el-container class="main-layout">
    <el-header class="header">
      <div class="logo">
        <router-link to="/">
          <el-icon size="32"><School /></el-icon>
          <span>校友社交平台</span>
        </router-link>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        class="nav-menu"
        mode="horizontal"
        background-color="transparent"
        text-color="#606266"
        active-text-color="#409eff"
        router
      >
        <el-menu-item index="/">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/circles">
          <el-icon><UserGroup /></el-icon>
          <span>圈子</span>
        </el-menu-item>
        <el-menu-item index="/activities">
          <el-icon><Calendar /></el-icon>
          <span>活动</span>
        </el-menu-item>
        <el-menu-item index="/jobs">
          <el-icon><Briefcase /></el-icon>
          <span>招聘</span>
        </el-menu-item>
        <el-menu-item index="/map">
          <el-icon><Location /></el-icon>
          <span>地图</span>
        </el-menu-item>
      </el-menu>
      
      <div class="header-right">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索校友、帖子..."
          style="width: 200px"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        
        <router-link to="/messages" class="message-link">
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="message-badge">
            <el-icon size="20"><ChatDotRound /></el-icon>
          </el-badge>
        </router-link>
        
        <el-dropdown @command="handleCommand">
          <div class="user-info">
            <el-avatar :size="32" :src="avatarUrl">
              <el-icon><User /></el-icon>
            </el-avatar>
            <span class="username">{{ userStore.userInfo?.username }}</span>
            <el-icon><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><User /></el-icon>
                个人中心
              </el-dropdown-item>
              <el-dropdown-item command="points">
                <el-icon><Medal /></el-icon>
                积分中心
              </el-dropdown-item>
              <el-dropdown-item command="medals">
                <el-icon><Trophy /></el-icon>
                荣誉勋章
              </el-dropdown-item>
              <el-dropdown-item command="alumni-verify" :disabled="userStore.userInfo?.isVerified === 1">
                <el-icon><Document /></el-icon>
                校友认证
              </el-dropdown-item>
              <el-dropdown-item command="enterprise-verify">
                <el-icon><OfficeBuilding /></el-icon>
                企业认证
              </el-dropdown-item>
              <el-dropdown-item command="donation">
                <el-icon><Money /></el-icon>
                捐赠
              </el-dropdown-item>
              <el-dropdown-item divided command="admin" v-if="userStore.isAdmin">
                <el-icon><Setting /></el-icon>
                管理后台
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    
    <el-main class="main-content">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getUnreadCount } from '@/api/message'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const searchKeyword = ref('')
const unreadCount = ref(0)

const activeMenu = computed(() => {
  return route.path
})

const avatarUrl = computed(() => {
  return ''
})

const fetchUnreadCount = async () => {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data
  } catch (error) {
    console.error('获取未读消息数失败:', error)
  }
}

const handleSearch = () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  router.push(`/search?keyword=${encodeURIComponent(searchKeyword.value.trim())}`)
}

const handleCommand = async (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'points':
      router.push('/points')
      break
    case 'medals':
      router.push('/medals')
      break
    case 'alumni-verify':
      router.push('/alumni-verify')
      break
    case 'enterprise-verify':
      router.push('/enterprise-verify')
      break
    case 'donation':
      router.push('/donation')
      break
    case 'admin':
      router.push('/admin')
      break
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        userStore.logout()
        router.push('/login')
        ElMessage.success('已退出登录')
      } catch {
      }
      break
  }
}

onMounted(() => {
  fetchUnreadCount()
})
</script>

<style lang="scss" scoped>
.main-layout {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  height: 60px;
  background-color: #fff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  padding: 0 20px;
  position: sticky;
  top: 0;
  z-index: 100;

  .logo {
    display: flex;
    align-items: center;
    margin-right: 30px;

    a {
      display: flex;
      align-items: center;
      text-decoration: none;
      color: #303133;
      font-weight: bold;
      font-size: 18px;

      span {
        margin-left: 8px;
      }
    }
  }

  .nav-menu {
    flex: 1;
    border-bottom: none;
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 20px;

    .message-link {
      text-decoration: none;
      color: #606266;

      .message-badge {
        cursor: pointer;
      }
    }

    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;

      .username {
        margin-left: 8px;
        margin-right: 4px;
      }
    }
  }
}

.main-content {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}
</style>
