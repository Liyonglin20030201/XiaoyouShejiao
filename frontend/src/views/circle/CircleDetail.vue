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
        <div class="content-tabs">
          <div class="main-tabs">
            <el-button 
              :type="mainTab === 'posts' ? 'primary' : 'default'"
              @click="mainTab = 'posts'"
            >
              帖子
            </el-button>
            <el-button 
              :type="mainTab === 'resources' ? 'primary' : 'default'"
              @click="mainTab = 'resources'; loadResources()"
            >
              资源
            </el-button>
          </div>
          <div class="tab-actions" v-if="mainTab === 'resources' && circle.isJoined">
            <el-button type="primary" size="small" @click="showUploadResourceDialog = true">
              <el-icon><Upload /></el-icon>
              上传资源
            </el-button>
          </div>
        </div>

        <div v-if="mainTab === 'posts'" class="posts-content">
          <div class="post-tabs">
            <el-button 
              :type="postTab === 'latest' ? 'primary' : 'default'"
              size="small"
              @click="postTab = 'latest'; loadPosts()"
            >
              最新
            </el-button>
            <el-button 
              :type="postTab === 'hot' ? 'primary' : 'default'"
              size="small"
              @click="postTab = 'hot'; loadPosts()"
            >
              热门
            </el-button>
            <el-button 
              :type="postTab === 'essence' ? 'primary' : 'default'"
              size="small"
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

        <div v-else-if="mainTab === 'resources'" class="resources-content">
          <div class="resource-list">
            <div 
              v-for="resource in resources" 
              :key="resource.id"
              class="resource-item"
            >
              <div class="resource-icon">
                <el-icon size="32"><Document /></el-icon>
              </div>
              <div class="resource-info">
                <div class="resource-name">{{ resource.fileName }}</div>
                <div class="resource-meta">
                  <span>大小: {{ formatFileSize(resource.fileSize) }}</span>
                  <span>上传者: {{ resource.uploaderProfile?.realName }}</span>
                  <span>下载: {{ resource.downloadCount }}</span>
                  <span>{{ formatTime(resource.createdAt) }}</span>
                </div>
                <div class="resource-desc" v-if="resource.description">{{ resource.description }}</div>
              </div>
              <div class="resource-actions">
                <el-button type="primary" size="small" @click="handleDownload(resource)">
                  <el-icon><Download /></el-icon>
                  下载
                </el-button>
              </div>
            </div>
          </div>

          <el-empty v-if="resources.length === 0 && !loadingResources" description="暂无资源" />

          <div class="pagination" v-if="resourceTotal > 0">
            <el-pagination
              v-model:current-page="resourcePage"
              :page-size="resourceSize"
              :total="resourceTotal"
              layout="total, prev, pager, next"
              @current-change="loadResources"
            />
          </div>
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

    <el-dialog v-model="showUploadResourceDialog" title="上传资源" width="500px">
      <el-form :model="resourceForm" label-width="80px">
        <el-form-item label="话题">
          <el-select v-model="resourceForm.topicId" placeholder="选择话题（可选）" style="width: 100%;">
            <el-option label="无话题" :value="null" />
            <el-option v-for="topic in topics" :key="topic.id" :label="topic.name" :value="topic.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="resourceForm.description" type="textarea" :rows="2" placeholder="资源描述（可选）" maxlength="100" />
        </el-form-item>
        <el-form-item label="文件" required>
          <el-upload
            class="resource-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeUpload"
            :limit="1"
            :file-list="fileList"
            accept=".pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.zip,.rar,.jpg,.jpeg,.png,.gif"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>
              点击上传
            </el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持 pdf, doc, docx, xls, xlsx, ppt, pptx, zip, rar, jpg, jpeg, png, gif 格式，单个文件不超过50MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resetResourceForm">取消</el-button>
        <el-button type="primary" @click="handleUploadResource" :loading="uploadingResource" :disabled="!resourceForm.fileUrl">
          确认上传
        </el-button>
      </template>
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
  setMemberRole as apiSetMemberRole, removeMember as apiRemoveMember, disbandCircle,
  getCircleResources, uploadResource as apiUploadResource, downloadResource as apiDownloadResource
} from '@/api/circle'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()

const circle = ref(null)
const topics = ref([])
const posts = ref([])
const topPosts = ref([])
const members = ref([])
const resources = ref([])

const mainTab = ref('posts')
const currentTopicId = ref(null)
const postTab = ref('latest')
const postPage = ref(1)
const postSize = ref(10)
const postTotal = ref(0)

const resourcePage = ref(1)
const resourceSize = ref(10)
const resourceTotal = ref(0)
const loadingResources = ref(false)

const showCreatePostDialog = ref(false)
const showCreateTopicDialog = ref(false)
const showMemberDialog = ref(false)
const showUploadResourceDialog = ref(false)

const posting = ref(false)
const creatingTopic = ref(false)
const uploadingResource = ref(false)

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

const resourceForm = ref({
  topicId: null,
  description: '',
  fileUrl: '',
  fileName: '',
  fileSize: 0,
  fileType: ''
})

const fileList = ref([])

const circleId = computed(() => route.params.circleId)

const uploadUrl = computed(() => {
  const baseURL = request.defaults?.baseURL || '/api'
  return `${baseURL}/files/upload`
})

const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return token ? { 'Authorization': `Bearer ${token}` } : {}
})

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

const loadResources = async () => {
  loadingResources.value = true
  try {
    const res = await getCircleResources(circleId.value, currentTopicId.value, resourcePage.value, resourceSize.value)
    resources.value = res.data?.content || []
    resourceTotal.value = res.data?.totalElements || 0
  } catch (error) {
    console.error('加载资源列表失败:', error)
  } finally {
    loadingResources.value = false
  }
}

const selectTopic = (topicId) => {
  currentTopicId.value = topicId
  if (mainTab.value === 'posts') {
    postPage.value = 1
    loadPosts()
  } else {
    resourcePage.value = 1
    loadResources()
  }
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

const beforeUpload = (file) => {
  const maxSize = 50 * 1024 * 1024
  if (file.size > maxSize) {
    ElMessage.error('文件大小不能超过50MB')
    return false
  }
  return true
}

const handleUploadSuccess = (response, file) => {
  if (response.code === 200) {
    resourceForm.value.fileUrl = response.data
    resourceForm.value.fileName = file.name
    resourceForm.value.fileSize = file.size
    resourceForm.value.fileType = file.type || file.name.split('.').pop()
    ElMessage.success('文件上传成功')
  } else {
    ElMessage.error(response.message || '文件上传失败')
  }
}

const handleUploadError = (error) => {
  console.error('Upload error:', error)
  ElMessage.error('文件上传失败')
}

const handleUploadResource = async () => {
  if (!resourceForm.value.fileUrl) {
    ElMessage.warning('请先上传文件')
    return
  }
  
  uploadingResource.value = true
  try {
    const data = {
      topicId: resourceForm.value.topicId,
      title: resourceForm.value.fileName,
      description: resourceForm.value.description,
      fileUrl: resourceForm.value.fileUrl,
      fileName: resourceForm.value.fileName,
      fileSize: resourceForm.value.fileSize,
      fileType: resourceForm.value.fileType
    }
    await apiUploadResource(circleId.value, data)
    ElMessage.success('资源上传成功')
    showUploadResourceDialog.value = false
    resetResourceForm()
    loadResources()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '上传失败')
  } finally {
    uploadingResource.value = false
  }
}

const handleDownload = async (resource) => {
  try {
    const baseURL = request.defaults?.baseURL || '/api'
    const token = localStorage.getItem('token')
    const downloadUrl = `${baseURL}/circles/resources/${resource.id}/download`
    
    const link = document.createElement('a')
    link.href = downloadUrl
    link.download = resource.fileName
    link.target = '_blank'
    
    if (token) {
      link.addEventListener('click', (e) => {
        e.preventDefault()
        window.open(downloadUrl, '_blank')
      })
    }
    
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    try {
      await apiDownloadResource(resource.id)
    } catch (e) {
      console.log('Download count update:', e)
    }
    loadResources()
  } catch (error) {
    console.error('Download error:', error)
    ElMessage.error('下载失败')
  }
}

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('MM-DD HH:mm')
}

const formatFileSize = (bytes) => {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return (bytes / Math.pow(k, i)).toFixed(2) + ' ' + sizes[i]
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

const resetResourceForm = () => {
  resourceForm.value = {
    topicId: null,
    description: '',
    fileUrl: '',
    fileName: '',
    fileSize: 0,
    fileType: ''
  }
  fileList.value = []
  showUploadResourceDialog.value = false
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

      .content-tabs {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 20px;
        padding-bottom: 16px;
        border-bottom: 1px solid #f0f0f0;

        .main-tabs {
          display: flex;
          gap: 8px;
        }

        .tab-actions {
          display: flex;
          gap: 8px;
        }
      }

      .posts-content {
        .post-tabs {
          display: flex;
          gap: 8px;
          margin-bottom: 20px;
        }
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

      .resources-content {
        .resource-list {
          .resource-item {
            display: flex;
            align-items: center;
            padding: 16px;
            margin-bottom: 12px;
            background: #f5f7fa;
            border-radius: 8px;
            transition: all 0.2s;

            &:hover {
              background: #ecf5ff;
              box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
            }

            .resource-icon {
              width: 60px;
              height: 60px;
              display: flex;
              align-items: center;
              justify-content: center;
              background: #409eff;
              border-radius: 8px;
              color: #fff;
              flex-shrink: 0;
            }

            .resource-info {
              flex: 1;
              margin-left: 16px;

              .resource-name {
                font-size: 15px;
                font-weight: 500;
                color: #303133;
                margin-bottom: 6px;
              }

              .resource-meta {
                display: flex;
                gap: 16px;
                font-size: 12px;
                color: #909399;
                margin-bottom: 4px;
              }

              .resource-desc {
                font-size: 13px;
                color: #606266;
              }
            }

            .resource-actions {
              flex-shrink: 0;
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

.resource-uploader {
  :deep(.el-upload) {
    width: 100%;
  }
}
</style>
