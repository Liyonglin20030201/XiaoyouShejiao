<template>
  <div class="circle-detail-container">
    <div class="circle-header" v-if="circle">
      <div class="header-left">
        <div class="circle-avatar">
          <el-avatar :size="80" :src="circle.avatar">
            <el-icon size="40"><UserGroup /></el-icon>
          </el-avatar>
        </div>
        <div class="circle-info">
          <h1>{{ circle.name }}</h1>
          <div class="circle-desc">{{ circle.description || '暂无描述' }}</div>
          <div class="circle-meta">
            <span>
              <el-icon><User /></el-icon>
              {{ circle.memberCount }} 成员
            </span>
            <span>
              <el-icon><ChatDotRound /></el-icon>
              {{ circle.postCount }} 帖子
            </span>
            <el-tag :type="circle.isPrivate ? 'danger' : 'success'" size="small">
              {{ circle.isPrivate ? '私密' : '公开' }}
            </el-tag>
            <el-tag size="small" type="info">{{ circle.category }}</el-tag>
          </div>
        </div>
      </div>
      <div class="header-actions">
        <template v-if="!circle.isJoined">
          <el-button type="primary" @click="handleJoin">
            <el-icon><Plus /></el-icon>
            加入圈子
          </el-button>
        </template>
        <template v-else>
          <el-button type="primary" @click="showCreatePostDialog = true">
            <el-icon><Edit /></el-icon>
            发布帖子
          </el-button>
          <el-dropdown>
            <el-button>
              更多 <el-icon><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="showMemberDialog = true">
                  成员列表
                </el-dropdown-item>
                <el-dropdown-item @click="handleLeave" divided v-if="circle.myMemberInfo?.role !== 2">
                  退出圈子
                </el-dropdown-item>
                <el-dropdown-item @click="handleDisband" divided v-if="circle.myMemberInfo?.role === 2">
                  解散圈子
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </div>
    </div>

    <div class="circle-content" v-if="circle">
      <div class="content-left">
        <div class="topics-section">
          <h3>话题分类</h3>
          <div class="topic-list">
            <div 
              class="topic-item" 
              :class="{ active: currentTopicId === null }"
              @click="selectTopic(null)"
            >
              全部
            </div>
            <div 
              v-for="topic in topics" 
              :key="topic.id"
              class="topic-item"
              :class="{ active: currentTopicId === topic.id }"
              :style="{ color: currentTopicId === topic.id ? topic.color : undefined }"
              @click="selectTopic(topic.id)"
            >
              {{ topic.name }}
              <span class="topic-count">({{ topic.postCount }})</span>
            </div>
          </div>
          
          <div v-if="circle.myMemberInfo?.role >= 1">
            <el-divider />
            <el-button type="primary" size="small" @click="showCreateTopicDialog = true" plain>
              <el-icon><Plus /></el-icon>
              新建话题
            </el-button>
          </div>
        </div>

        <div class="announcement-section" v-if="circle.announcement">
          <h3>公告</h3>
          <div class="announcement-content">{{ circle.announcement }}</div>
        </div>
      </div>

      <div class="content-main">
        <div class="post-tabs">
          <el-button 
            :type="postTab === 'latest' ? 'primary' : 'default'"
            @click="postTab = 'latest'; loadPosts()"
          >
            最新
          </el-button>
          <el-button 
            :type="postTab === 'hot' ? 'primary' : 'default'"
            @click="postTab = 'hot'; loadPosts()"
          >
            热门
          </el-button>
          <el-button 
            :type="postTab === 'essence' ? 'primary' : 'default'"
            @click="postTab = 'essence'; loadPosts()"
          >
            精华
          </el-button>
        </div>

        <div class="top-posts" v-if="topPosts.length > 0">
          <div class="top-post-label">置顶</div>
          <div 
            v-for="post in topPosts" 
            :key="post.id"
            class="top-post-item"
            @click="goToPostDetail(post.id)"
          >
            <el-avatar :size="32" :src="post.authorProfile?.avatar">
              <el-icon><User /></el-icon>
            </el-avatar>
            <div class="post-content-info">
              <div class="post-title">
                <el-tag type="danger" size="small" style="margin-right: 8px;">置顶</el-tag>
                {{ post.title || post.content?.slice(0, 50) }}
              </div>
              <div class="post-meta">
                <span>{{ post.authorProfile?.realName }}</span>
                <span>{{ formatTime(post.createdAt) }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="post-list">
          <div 
            v-for="post in posts" 
            :key="post.id"
            class="post-item"
            @click="goToPostDetail(post.id)"
          >
            <el-avatar :size="40" :src="post.authorProfile?.avatar">
              <el-icon><User /></el-icon>
            </el-avatar>
            <div class="post-info">
              <div class="post-author">
                <span class="author-name">{{ post.authorProfile?.realName }}</span>
                <span class="post-time">{{ formatTime(post.createdAt) }}</span>
                <el-tag v-if="post.isEssence" type="warning" size="small">精华</el-tag>
              </div>
              <div class="post-title" v-if="post.title">{{ post.title }}</div>
              <div class="post-content-text">{{ post.content }}</div>
              <div class="post-stats">
                <span>
                  <el-icon><View /></el-icon>
                  {{ post.viewCount }}
                </span>
                <span>
                  <el-icon><Heart /></el-icon>
                  {{ post.likeCount }}
                </span>
                <span>
                  <el-icon><ChatDotRound /></el-icon>
                  {{ post.commentCount }}
                </span>
              </div>
            </div>
          </div>
        </div>

        <el-empty v-if="posts.length === 0" description="暂无帖子" />

        <div class="pagination" v-if="postTotal > 0">
          <el-pagination
            v-model:current-page="postPage"
            v-model:page-size="postSize"
            :page-sizes="[10, 20, 50]"
            :total="postTotal"
            layout="total, prev, pager, next"
            @size-change="loadPosts"
            @current-change="loadPosts"
          />
        </div>
      </div>
    </div>

    <el-dialog v-model="showCreatePostDialog" title="发布帖子" width="600px">
      <el-form :model="postForm" label-width="80px">
        <el-form-item label="话题">
          <el-select v-model="postForm.topicId" placeholder="选择话题" style="width: 100%;">
            <el-option label="无话题" :value="null" />
            <el-option v-for="topic in topics" :key="topic.id" :label="topic.name" :value="topic.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="postForm.title" placeholder="请输入标题（可选）" maxlength="100" />
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="postForm.content" type="textarea" :rows="6" placeholder="请输入内容" maxlength="2000" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreatePostDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreatePost" :loading="posting">发布</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showCreateTopicDialog" title="新建话题" width="400px">
      <el-form :model="topicForm" label-width="80px">
        <el-form-item label="话题名称" required>
          <el-input v-model="topicForm.name" placeholder="请输入话题名称" maxlength="20" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="topicForm.description" type="textarea" :rows="2" placeholder="请输入话题描述" maxlength="100" />
        </el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="topicForm.color" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateTopicDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreateTopic" :loading="creatingTopic">创建</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showMemberDialog" title="成员列表" width="600px">
      <div class="member-list-dialog">
        <div 
          v-for="member in members" 
          :key="member.userId"
          class="member-item"
        >
          <el-avatar :size="40" :src="member.userProfile?.avatar">
            <el-icon><User /></el-icon>
          </el-avatar>
          <div class="member-info">
            <div class="member-name">
              {{ member.userProfile?.realName }}
              <el-tag v-if="member.role === 2" type="danger" size="small">圈主</el-tag>
              <el-tag v-else-if="member.role === 1" type="warning" size="small">管理员</el-tag>
            </div>
            <div class="member-join-time">
              加入时间: {{ formatTime(member.joinedAt) }}
            </div>
          </div>
          <div class="member-actions" v-if="circle.myMemberInfo?.role >= 1 && member.role < circle.myMemberInfo?.role">
            <el-dropdown>
              <el-button size="small" type="primary" plain>
                管理
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="setMemberRole(member, 1)" v-if="member.role === 0">
                    设为管理员
                  </el-dropdown-item>
                  <el-dropdown-item @click="setMemberRole(member, 0)" v-if="member.role === 1">
                    取消管理员
                  </el-dropdown-item>
                  <el-dropdown-item @click="removeMember(member)" divided>
                    移出圈子
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
        <el-empty v-if="members.length === 0" description="暂无成员" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import {
  getCircleDetail, getCircleTopics, getCirclePosts, getTopPosts, getEssencePosts,
  joinCircle, leaveCircle, createPost, createTopic, getCircleMembers,
  setMemberRole as apiSetMemberRole, removeMember as apiRemoveMember, disbandCircle
} from '@/api/circle'

const route = useRoute()
const router = useRouter()

const circle = ref(null)
const topics = ref([])
const posts = ref([])
const topPosts = ref([])
const members = ref([])
const currentTopicId = ref(null)
const postTab = ref('latest')
const postPage = ref(1)
const postSize = ref(10)
const postTotal = ref(0)

const showCreatePostDialog = ref(false)
const showCreateTopicDialog = ref(false)
const showMemberDialog = ref(false)
const posting = ref(false)
const creatingTopic = ref(false)

const postForm = ref({
  topicId: null,
  title: '',
  content: ''
})

const topicForm = ref({
  name: '',
  description: '',
  color: '#409eff'
})

const circleId = computed(() => route.params.circleId)

const loadCircle = async () => {
  try {
    const res = await getCircleDetail(circleId.value)
    circle.value = res.data
  } catch (error) {
    ElMessage.error('加载圈子信息失败')
  }
}

const loadTopics = async () => {
  try {
    const res = await getCircleTopics(circleId.value)
    topics.value = res.data || []
  } catch (error) {
    console.error('加载话题失败:', error)
  }
}

const loadPosts = async () => {
  try {
    let res
    if (postTab.value === 'essence') {
      res = await getEssencePosts(circleId.value, postPage.value, postSize.value)
    } else {
      const orderBy = postTab.value === 'hot' ? 'viewCount' : 'createdAt'
      res = await getCirclePosts(circleId.value, currentTopicId.value, postPage.value, postSize.value, orderBy)
    }
    posts.value = res.data?.content || []
    postTotal.value = res.data?.totalElements || 0
  } catch (error) {
    console.error('加载帖子列表失败:', error)
  }
}

const loadTopPosts = async () => {
  try {
    const res = await getTopPosts(circleId.value)
    topPosts.value = res.data?.content || []
  } catch (error) {
    console.error('加载置顶帖子失败:', error)
  }
}

const loadMembers = async () => {
  try {
    const res = await getCircleMembers(circleId.value, 1, 50)
    members.value = res.data?.content || []
  } catch (error) {
    console.error('加载成员列表失败:', error)
  }
}

const selectTopic = (topicId) => {
  currentTopicId.value = topicId
  postPage.value = 1
  loadPosts()
}

const handleJoin = async () => {
  try {
    await joinCircle(circleId.value, null)
    ElMessage.success('加入成功')
    loadCircle()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '加入失败')
  }
}

const handleLeave = async () => {
  try {
    await ElMessageBox.confirm('确定要退出圈子吗？', '提示', {
      type: 'warning'
    })
    await leaveCircle(circleId.value)
    ElMessage.success('已退出圈子')
    router.push('/circles')
  } catch {
  }
}

const handleDisband = async () => {
  try {
    await ElMessageBox.confirm('确定要解散圈子吗？此操作不可恢复！', '警告', {
      type: 'error'
    })
    await disbandCircle(circleId.value)
    ElMessage.success('已解散圈子')
    router.push('/circles')
  } catch {
  }
}

const handleCreatePost = async () => {
  if (!postForm.value.content.trim()) {
    ElMessage.warning('请输入内容')
    return
  }
  
  posting.value = true
  try {
    await createPost(circleId.value, postForm.value)
    ElMessage.success('发布成功')
    showCreatePostDialog.value = false
    resetPostForm()
    loadPosts()
    loadCircle()
  } catch (error) {
    ElMessage.error('发布失败')
  } finally {
    posting.value = false
  }
}

const handleCreateTopic = async () => {
  if (!topicForm.value.name.trim()) {
    ElMessage.warning('请输入话题名称')
    return
  }
  
  creatingTopic.value = true
  try {
    await createTopic(circleId.value, topicForm.value)
    ElMessage.success('创建成功')
    showCreateTopicDialog.value = false
    resetTopicForm()
    loadTopics()
  } catch (error) {
    ElMessage.error('创建失败')
  } finally {
    creatingTopic.value = false
  }
}

const setMemberRole = async (member, role) => {
  try {
    await apiSetMemberRole(circleId.value, member.userId, role)
    ElMessage.success('设置成功')
    loadMembers()
  } catch (error) {
    ElMessage.error('设置失败')
  }
}

const removeMember = async (member) => {
  try {
    await ElMessageBox.confirm('确定要将该成员移出圈子吗？', '提示', {
      type: 'warning'
    })
    await apiRemoveMember(circleId.value, member.userId)
    ElMessage.success('已移出')
    loadMembers()
    loadCircle()
  } catch {
  }
}

const goToPostDetail = (postId) => {
  router.push(`/circles/${circleId.value}/posts/${postId}`)
}

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('MM-DD HH:mm')
}

const resetPostForm = () => {
  postForm.value = {
    topicId: null,
    title: '',
    content: ''
  }
}

const resetTopicForm = () => {
  topicForm.value = {
    name: '',
    description: '',
    color: '#409eff'
  }
}

watch(showMemberDialog, (val) => {
  if (val) {
    loadMembers()
  }
})

onMounted(() => {
  loadCircle()
  loadTopics()
  loadTopPosts()
  loadPosts()
})
</script>

<style lang="scss" scoped>
.circle-detail-container {
  .circle-header {
    background: #fff;
    padding: 24px;
    border-radius: 8px;
    margin-bottom: 20px;
    display: flex;
    justify-content: space-between;
    align-items: flex-start;

    .header-left {
      display: flex;

      .circle-avatar {
        margin-right: 20px;
      }

      .circle-info {
        h1 {
          margin: 0 0 8px 0;
          font-size: 24px;
          color: #303133;
        }

        .circle-desc {
          color: #606266;
          margin-bottom: 12px;
        }

        .circle-meta {
          display: flex;
          align-items: center;
          gap: 16px;

          span {
            display: flex;
            align-items: center;
            color: #909399;
            font-size: 14px;

            .el-icon {
              margin-right: 4px;
            }
          }
        }
      }
    }

    .header-actions {
      display: flex;
      gap: 12px;
    }
  }

  .circle-content {
    display: flex;
    gap: 20px;

    .content-left {
      width: 220px;
      flex-shrink: 0;

      .topics-section {
        background: #fff;
        padding: 16px;
        border-radius: 8px;
        margin-bottom: 20px;

        h3 {
          margin: 0 0 12px 0;
          font-size: 15px;
          color: #303133;
        }

        .topic-list {
          .topic-item {
            padding: 8px 12px;
            cursor: pointer;
            border-radius: 4px;
            margin-bottom: 4px;
            transition: all 0.2s;
            color: #606266;

            &:hover {
              background: #f5f7fa;
            }

            &.active {
              background: #ecf5ff;
              color: #409eff;
              font-weight: 500;
            }

            .topic-count {
              color: #909399;
              font-size: 12px;
            }
          }
        }
      }

      .announcement-section {
        background: #fff;
        padding: 16px;
        border-radius: 8px;

        h3 {
          margin: 0 0 12px 0;
          font-size: 15px;
          color: #303133;
        }

        .announcement-content {
          color: #606266;
          font-size: 13px;
          line-height: 1.6;
        }
      }
    }

    .content-main {
      flex: 1;
      background: #fff;
      padding: 20px;
      border-radius: 8px;

      .post-tabs {
        display: flex;
        gap: 8px;
        margin-bottom: 20px;
      }

      .top-posts {
        background: #fffbeb;
        border: 1px solid #faecd8;
        border-radius: 8px;
        padding: 12px;
        margin-bottom: 20px;

        .top-post-label {
          color: #e6a23c;
          font-weight: 600;
          margin-bottom: 8px;
        }

        .top-post-item {
          display: flex;
          align-items: center;
          padding: 8px 0;
          cursor: pointer;

          &:hover .post-title {
            color: #409eff;
          }

          .post-content-info {
            margin-left: 12px;
            flex: 1;

            .post-title {
              color: #303133;
              transition: color 0.2s;
            }

            .post-meta {
              font-size: 12px;
              color: #909399;
              margin-top: 4px;

              span {
                margin-right: 12px;
              }
            }
          }
        }
      }

      .post-list {
        .post-item {
          display: flex;
          padding: 16px 0;
          border-bottom: 1px solid #f0f0f0;
          cursor: pointer;
          transition: background 0.2s;

          &:hover {
            background: #fafafa;
          }

          .post-info {
            margin-left: 12px;
            flex: 1;

            .post-author {
              display: flex;
              align-items: center;
              margin-bottom: 8px;

              .author-name {
                font-weight: 500;
                color: #303133;
              }

              .post-time {
                font-size: 12px;
                color: #909399;
                margin-left: 12px;
              }
            }

            .post-title {
              font-weight: 500;
              color: #303133;
              margin-bottom: 6px;
            }

            .post-content-text {
              color: #606266;
              font-size: 14px;
              line-height: 1.6;
              margin-bottom: 8px;
              display: -webkit-box;
              -webkit-line-clamp: 3;
              -webkit-box-orient: vertical;
              overflow: hidden;
            }

            .post-stats {
              display: flex;
              gap: 20px;
              font-size: 13px;
              color: #909399;

              span {
                display: flex;
                align-items: center;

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
        margin-top: 24px;
      }
    }
  }
}
</style>
