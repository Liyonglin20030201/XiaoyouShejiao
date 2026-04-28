<template>
  <div class="search-result-container">
    <el-card shadow="never">
      <template #header>
        <div class="search-header">
          <span class="search-result-title">搜索结果: "{{ keyword }}"</span>
          <span class="result-count">共 {{ totalCount }} 条结果</span>
        </div>
      </template>

      <el-tabs v-model="activeTab" class="search-tabs">
        <el-tab-pane label="全部" name="all">
          <div v-if="users.length > 0" class="result-section">
            <h3 class="section-title">用户 <span class="section-count">({{ userTotal }})</span></h3>
            <div class="user-list">
              <div 
                v-for="user in users" 
                :key="user.id" 
                class="user-item"
                @click="goToUserProfile(user.userId)"
              >
                <el-avatar :size="48" :src="user.avatar">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <div class="user-info">
                  <div class="user-name">
                    {{ user.realName || user.username }}
                    <el-tag v-if="user.isVerified === 1" type="success" size="small">认证校友</el-tag>
                  </div>
                  <div class="user-detail">
                    <span v-if="user.major">{{ user.major }}</span>
                    <span v-if="user.major && user.department"> | </span>
                    <span v-if="user.department">{{ user.department }}</span>
                    <span v-if="user.currentCity"> | {{ user.currentCity }}</span>
                  </div>
                  <div class="user-company" v-if="user.company || user.position">
                    <span v-if="user.company">{{ user.company }}</span>
                    <span v-if="user.company && user.position"> - </span>
                    <span v-if="user.position">{{ user.position }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div v-if="posts.length > 0" class="result-section">
            <h3 class="section-title">帖子 <span class="section-count">({{ postTotal }})</span></h3>
            <div class="post-list">
              <div 
                v-for="post in posts" 
                :key="post.id" 
                class="post-item"
                @click="goToPostDetail(post.id)"
              >
                <el-avatar :size="40" :src="post.authorAvatar">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <div class="post-content-wrapper">
                  <div class="post-author-info">
                    <span class="author-name">{{ post.authorName }}</span>
                    <span class="post-time">{{ formatTime(post.createdAt) }}</span>
                  </div>
                  <div class="post-content" v-html="highlightKeyword(post.content)"></div>
                  <div class="post-stats">
                    <span class="stat-item">
                      <el-icon><Heart /></el-icon>
                      {{ post.likeCount }}
                    </span>
                    <span class="stat-item">
                      <el-icon><ChatDotRound /></el-icon>
                      {{ post.commentCount }}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <el-empty v-if="users.length === 0 && posts.length === 0" description="暂无搜索结果" />
        </el-tab-pane>

        <el-tab-pane label="用户" name="users">
          <div v-loading="loading" class="user-result-list">
            <div 
              v-for="user in users" 
              :key="user.id" 
              class="user-item"
              @click="goToUserProfile(user.userId)"
            >
              <el-avatar :size="56" :src="user.avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <div class="user-info">
                <div class="user-name">
                  {{ user.realName || user.username }}
                  <el-tag v-if="user.isVerified === 1" type="success" size="small">认证校友</el-tag>
                </div>
                <div class="user-detail">
                  <span v-if="user.major">专业: {{ user.major }}</span>
                  <span v-if="user.major && user.department"> | </span>
                  <span v-if="user.department">院系: {{ user.department }}</span>
                  <span v-if="user.graduateYear"> | 毕业年份: {{ user.graduateYear }}</span>
                </div>
                <div class="user-company" v-if="user.company || user.position">
                  <span v-if="user.company">公司: {{ user.company }}</span>
                  <span v-if="user.company && user.position"> | </span>
                  <span v-if="user.position">职位: {{ user.position }}</span>
                  <span v-if="user.currentCity"> | 城市: {{ user.currentCity }}</span>
                </div>
                <div class="user-bio" v-if="user.bio">
                  简介: {{ user.bio }}
                </div>
              </div>
            </div>
            <el-empty v-if="users.length === 0 && !loading" description="暂无搜索结果" />
          </div>
          
          <div v-if="userTotal > 0" class="pagination">
            <el-pagination
              v-model:current-page="userPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50]"
              :total="userTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="searchUsers"
              @current-change="searchUsers"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="帖子" name="posts">
          <div v-loading="loading" class="post-result-list">
            <div 
              v-for="post in posts" 
              :key="post.id" 
              class="post-item"
              @click="goToPostDetail(post.id)"
            >
              <el-avatar :size="48" :src="post.authorAvatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <div class="post-content-wrapper">
                <div class="post-author-info">
                  <span class="author-name">{{ post.authorName }}</span>
                  <span class="post-time">{{ formatTime(post.createdAt) }}</span>
                </div>
                <div class="post-content" v-html="highlightKeyword(post.content)"></div>
                <div class="post-images" v-if="post.images">
                  <el-image
                    v-for="(img, index) in post.images.split(',')"
                    :key="index"
                    :src="img"
                    fit="cover"
                    class="post-image"
                  />
                </div>
                <div class="post-stats">
                  <span class="stat-item">
                    <el-icon><Heart /></el-icon>
                    {{ post.likeCount }}
                  </span>
                  <span class="stat-item">
                    <el-icon><ChatDotRound /></el-icon>
                    {{ post.commentCount }}
                  </span>
                  <span class="stat-item" v-if="post.locationName">
                    <el-icon><Location /></el-icon>
                    {{ post.locationName }}
                  </span>
                </div>
              </div>
            </div>
            <el-empty v-if="posts.length === 0 && !loading" description="暂无搜索结果" />
          </div>
          
          <div v-if="postTotal > 0" class="pagination">
            <el-pagination
              v-model:current-page="postPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50]"
              :total="postTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="searchPosts"
              @current-change="searchPosts"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import dayjs from 'dayjs'
import { searchAll, searchUsers, searchPosts } from '@/api/search'

const route = useRoute()
const router = useRouter()

const keyword = ref('')
const activeTab = ref('all')
const loading = ref(false)
const pageSize = ref(10)
const userPage = ref(1)
const postPage = ref(1)

const users = ref([])
const posts = ref([])
const userTotal = ref(0)
const postTotal = ref(0)

const totalCount = computed(() => userTotal.value + postTotal.value)

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const highlightKeyword = (content) => {
  if (!content || !keyword.value) return content
  const regex = new RegExp(`(${keyword.value})`, 'gi')
  return content.replace(regex, '<span class="highlight">$1</span>')
}

const fetchAllResults = async () => {
  if (!keyword.value) return
  
  loading.value = true
  try {
    const res = await searchAll(keyword.value, 1, 10)
    users.value = res.data.users?.content || []
    posts.value = res.data.posts?.content || []
    userTotal.value = res.data.users?.totalElements || 0
    postTotal.value = res.data.posts?.totalElements || 0
  } catch (error) {
    console.error('搜索失败:', error)
  } finally {
    loading.value = false
  }
}

const searchUsers = async () => {
  if (!keyword.value) return
  
  loading.value = true
  try {
    const res = await searchUsers(keyword.value, userPage.value, pageSize.value)
    users.value = res.data?.content || []
    userTotal.value = res.data?.totalElements || 0
  } catch (error) {
    console.error('搜索用户失败:', error)
  } finally {
    loading.value = false
  }
}

const searchPosts = async () => {
  if (!keyword.value) return
  
  loading.value = true
  try {
    const res = await searchPosts(keyword.value, postPage.value, pageSize.value)
    posts.value = res.data?.content || []
    postTotal.value = res.data?.totalElements || 0
  } catch (error) {
    console.error('搜索帖子失败:', error)
  } finally {
    loading.value = false
  }
}

const goToUserProfile = (userId) => {
  router.push(`/profile/${userId}`)
}

const goToPostDetail = (postId) => {
  router.push(`/posts/${postId}`)
}

const performSearch = () => {
  if (activeTab.value === 'all') {
    fetchAllResults()
  } else if (activeTab.value === 'users') {
    searchUsers()
  } else {
    searchPosts()
  }
}

watch(
  () => route.query.keyword,
  (newKeyword) => {
    if (newKeyword) {
      keyword.value = newKeyword
      userPage.value = 1
      postPage.value = 1
      performSearch()
    }
  },
  { immediate: true }
)

watch(activeTab, () => {
  performSearch()
})

onMounted(() => {
  if (route.query.keyword) {
    keyword.value = route.query.keyword
    performSearch()
  }
})
</script>

<style lang="scss" scoped>
.search-result-container {
  .search-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .search-result-title {
      font-size: 18px;
      font-weight: bold;
      color: #303133;
    }

    .result-count {
      font-size: 14px;
      color: #909399;
    }
  }

  .search-tabs {
    :deep(.el-tabs__header) {
      margin-bottom: 20px;
    }
  }

  .result-section {
    margin-bottom: 30px;

    .section-title {
      font-size: 16px;
      font-weight: bold;
      color: #303133;
      margin-bottom: 16px;
      display: flex;
      align-items: center;

      .section-count {
        font-size: 14px;
        font-weight: normal;
        color: #909399;
        margin-left: 4px;
      }
    }
  }

  .user-list,
  .user-result-list {
    .user-item {
      display: flex;
      padding: 16px;
      margin-bottom: 12px;
      background-color: #fafafa;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        background-color: #f5f7fa;
      }

      .user-info {
        flex: 1;
        margin-left: 16px;

        .user-name {
          font-size: 16px;
          font-weight: bold;
          color: #303133;
          margin-bottom: 8px;

          .el-tag {
            margin-left: 8px;
          }
        }

        .user-detail,
        .user-company,
        .user-bio {
          font-size: 13px;
          color: #606266;
          margin-bottom: 4px;
        }
      }
    }
  }

  .post-list,
  .post-result-list {
    .post-item {
      display: flex;
      padding: 16px;
      margin-bottom: 12px;
      background-color: #fafafa;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        background-color: #f5f7fa;
      }

      .post-content-wrapper {
        flex: 1;
        margin-left: 12px;

        .post-author-info {
          margin-bottom: 8px;

          .author-name {
            font-weight: bold;
            color: #303133;
          }

          .post-time {
            font-size: 12px;
            color: #909399;
            margin-left: 8px;
          }
        }

        .post-content {
          color: #303133;
          line-height: 1.6;
          margin-bottom: 12px;

          .highlight {
            color: #409eff;
            font-weight: bold;
            background-color: #ecf5ff;
            padding: 0 2px;
            border-radius: 2px;
          }
        }

        .post-images {
          display: flex;
          gap: 8px;
          margin-bottom: 12px;

          .post-image {
            width: 100px;
            height: 100px;
            border-radius: 4px;
          }
        }

        .post-stats {
          display: flex;
          gap: 16px;

          .stat-item {
            display: flex;
            align-items: center;
            font-size: 13px;
            color: #909399;

            .el-icon {
              margin-right: 4px;
            }
          }
        }
      }
    }
  }

  .pagination {
    display: flex;
    justify-content: center;
    margin-top: 20px;
  }
}
</style>
