<template>
  <div class="home-container">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card shadow="never" class="post-create-card">
          <el-input
            v-model="newPost.content"
            type="textarea"
            placeholder="分享你的动态..."
            :rows="3"
          />
          <div class="post-actions">
            <el-upload
              action="/api/upload/image"
              :headers="uploadHeaders"
              multiple
              :limit="9"
              :on-success="handleUploadSuccess"
              :on-remove="handleRemove"
              list-type="picture-card"
            >
              <el-icon><Plus /></el-icon>
            </el-upload>
            <div class="action-buttons">
              <el-button type="primary" :loading="creating" @click="handleCreatePost">
                发布
              </el-button>
            </div>
          </div>
        </el-card>

        <el-card shadow="never" class="posts-card" v-loading="loading">
          <div class="post-list">
            <div v-for="post in posts" :key="post.id" class="post-item">
              <div class="post-header">
                <el-avatar :size="48" :src="post.userProfile?.avatar">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <div class="post-user-info">
                  <span class="username">{{ post.userProfile?.realName || '用户' }}</span>
                  <span class="time">{{ formatTime(post.createdAt) }}</span>
                </div>
                <el-dropdown v-if="post.userId === userStore.userInfo?.id">
                  <el-icon class="more-btn"><MoreFilled /></el-icon>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item @click="handleDeletePost(post)">删除</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
              
              <div class="post-content" @click="goToDetail(post.id)">
                {{ post.content }}
              </div>
              
              <div class="post-images" v-if="post.images" @click="goToDetail(post.id)">
                <el-image
                  v-for="(img, index) in post.images.split(',')"
                  :key="index"
                  :src="img"
                  fit="cover"
                  class="post-image"
                  :preview-src-list="post.images.split(',')"
                />
              </div>
              
              <div class="post-footer">
                <span class="location" v-if="post.locationName">
                  <el-icon><Location /></el-icon>
                  {{ post.locationName }}
                </span>
                <div class="post-stats">
                  <span class="stat-item" :class="{ liked: post.isLiked }" @click.stop="handleToggleLike(post)">
                    <el-icon><Heart /></el-icon>
                    {{ post.likeCount }}
                  </span>
                  <span class="stat-item" @click="goToDetail(post.id)">
                    <el-icon><ChatDotRound /></el-icon>
                    {{ post.commentCount }}
                  </span>
                </div>
              </div>
            </div>
            
            <el-empty v-if="posts.length === 0 && !loading" description="暂无动态" />
          </div>
          
          <div class="load-more" v-if="hasMore">
            <el-button type="primary" text :loading="loadingMore" @click="loadMore">
              加载更多
            </el-button>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card shadow="never" class="user-card">
          <div class="user-info-header">
            <el-avatar :size="64" :src="profile?.avatar">
              <el-icon size="40"><User /></el-icon>
            </el-avatar>
            <div class="user-info-text">
              <span class="name">{{ profile?.realName || userStore.userInfo?.username }}</span>
              <el-tag v-if="userStore.userInfo?.isVerified === 1" type="success" size="small">
                认证校友
              </el-tag>
              <span class="bio">{{ profile?.bio || '这个人很懒，什么都没写' }}</span>
            </div>
          </div>
          <el-divider />
          <div class="user-stats">
            <div class="stat">
              <span class="number">{{ postCount }}</span>
              <span class="label">动态</span>
            </div>
            <div class="stat">
              <span class="number">0</span>
              <span class="label">关注</span>
            </div>
            <div class="stat">
              <span class="number">0</span>
              <span class="label">粉丝</span>
            </div>
          </div>
        </el-card>

        <el-card shadow="never" class="quick-actions-card">
          <template #header>
            <span>快捷入口</span>
          </template>
          <div class="quick-actions">
            <router-link to="/activities" class="action-item">
              <el-icon size="24"><Calendar /></el-icon>
              <span>活动</span>
            </router-link>
            <router-link to="/jobs" class="action-item">
              <el-icon size="24"><Briefcase /></el-icon>
              <span>招聘</span>
            </router-link>
            <router-link to="/map" class="action-item">
              <el-icon size="24"><Location /></el-icon>
              <span>校友地图</span>
            </router-link>
            <router-link to="/donation" class="action-item">
              <el-icon size="24"><Money /></el-icon>
              <span>捐赠</span>
            </router-link>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { useUserStore } from '@/stores/user'
import { getFeed, createPost, deletePost, toggleLike, getUserPosts } from '@/api/post'
import { getMyProfile } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const loadingMore = ref(false)
const creating = ref(false)
const posts = ref([])
const profile = ref(null)
const postCount = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const hasMore = ref(true)

const newPost = reactive({
  content: '',
  images: ''
})

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

const formatTime = (time) => {
  return dayjs(time).fromNow()
}

const fetchPosts = async () => {
  loading.value = true
  try {
    const res = await getFeed(currentPage.value, pageSize.value)
    if (currentPage.value === 1) {
      posts.value = res.data.records
    } else {
      posts.value = [...posts.value, ...res.data.records]
    }
    hasMore.value = currentPage.value < res.data.pages
  } catch (error) {
    console.error('获取动态失败:', error)
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

const fetchProfile = async () => {
  try {
    const res = await getMyProfile()
    profile.value = res.data
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

const fetchUserPosts = async () => {
  try {
    const res = await getUserPosts(userStore.userInfo.id, 1, 1)
    postCount.value = res.data.total
  } catch (error) {
    console.error('获取用户帖子数失败:', error)
  }
}

const loadMore = () => {
  currentPage.value++
  loadingMore.value = true
  fetchPosts()
}

const handleUploadSuccess = (response, file, fileList) => {
  if (response.code === 200) {
    const images = fileList.map(f => f.response?.data || '').filter(Boolean).join(',')
    newPost.images = images
  } else {
    ElMessage.error('上传失败')
  }
}

const handleRemove = (file, fileList) => {
  const images = fileList.map(f => f.response?.data || '').filter(Boolean).join(',')
  newPost.images = images
}

const handleCreatePost = async () => {
  if (!newPost.content.trim()) {
    ElMessage.warning('请输入内容')
    return
  }

  creating.value = true
  try {
    await createPost(newPost)
    ElMessage.success('发布成功')
    newPost.content = ''
    newPost.images = ''
    currentPage.value = 1
    fetchPosts()
    fetchUserPosts()
  } catch (error) {
    console.error('发布失败:', error)
  } finally {
    creating.value = false
  }
}

const handleDeletePost = async (post) => {
  try {
    await ElMessageBox.confirm('确定要删除这条动态吗？', '提示', {
      type: 'warning'
    })
    await deletePost(post.id)
    ElMessage.success('删除成功')
    currentPage.value = 1
    fetchPosts()
    fetchUserPosts()
  } catch {
  }
}

const handleToggleLike = async (post) => {
  try {
    await toggleLike(post.id)
    post.isLiked = !post.isLiked
    post.likeCount += post.isLiked ? 1 : -1
  } catch (error) {
    console.error('点赞失败:', error)
  }
}

const goToDetail = (id) => {
  router.push(`/posts/${id}`)
}

onMounted(() => {
  fetchPosts()
  fetchProfile()
  fetchUserPosts()
})
</script>

<style lang="scss" scoped>
.home-container {
  .post-create-card {
    margin-bottom: 20px;

    .post-actions {
      margin-top: 12px;
      display: flex;
      justify-content: space-between;
      align-items: flex-end;

      .action-buttons {
        display: flex;
        gap: 10px;
      }
    }
  }

  .posts-card {
    .post-list {
      .post-item {
        padding: 16px;
        border-bottom: 1px solid #ebeef5;

        &:last-child {
          border-bottom: none;
        }

        .post-header {
          display: flex;
          align-items: center;

          .post-user-info {
            margin-left: 12px;
            flex: 1;

            .username {
              display: block;
              font-weight: bold;
              color: #303133;
            }

            .time {
              font-size: 12px;
              color: #909399;
            }
          }

          .more-btn {
            cursor: pointer;
            color: #909399;
          }
        }

        .post-content {
          margin-top: 12px;
          color: #303133;
          line-height: 1.6;
          cursor: pointer;
        }

        .post-images {
          margin-top: 12px;
          display: grid;
          grid-template-columns: repeat(3, 1fr);
          gap: 8px;
          cursor: pointer;

          .post-image {
            width: 100%;
            aspect-ratio: 1;
          }
        }

        .post-footer {
          margin-top: 12px;
          display: flex;
          justify-content: space-between;
          align-items: center;

          .location {
            display: flex;
            align-items: center;
            font-size: 12px;
            color: #909399;

            .el-icon {
              margin-right: 4px;
            }
          }

          .post-stats {
            display: flex;
            gap: 20px;

            .stat-item {
              display: flex;
              align-items: center;
              cursor: pointer;
              color: #909399;
              font-size: 14px;

              .el-icon {
                margin-right: 4px;
              }

              &.liked {
                color: #f56c6c;
              }

              &:hover {
                color: #409eff;
              }
            }
          }
        }
      }
    }

    .load-more {
      text-align: center;
      margin-top: 16px;
    }
  }

  .user-card {
    margin-bottom: 20px;

    .user-info-header {
      display: flex;
      align-items: center;

      .user-info-text {
        margin-left: 16px;
        flex: 1;

        .name {
          display: block;
          font-size: 18px;
          font-weight: bold;
          color: #303133;
        }

        .el-tag {
          margin-top: 8px;
        }

        .bio {
          display: block;
          margin-top: 8px;
          font-size: 12px;
          color: #909399;
        }
      }
    }

    .user-stats {
      display: flex;
      justify-content: space-around;

      .stat {
        text-align: center;

        .number {
          display: block;
          font-size: 20px;
          font-weight: bold;
          color: #303133;
        }

        .label {
          font-size: 12px;
          color: #909399;
        }
      }
    }
  }

  .quick-actions-card {
    .quick-actions {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 16px;

      .action-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 16px;
        text-decoration: none;
        color: #606266;
        border-radius: 8px;
        transition: all 0.3s;

        &:hover {
          background-color: #ecf5ff;
          color: #409eff;
        }

        span {
          margin-top: 8px;
          font-size: 14px;
        }
      }
    }
  }
}
</style>
