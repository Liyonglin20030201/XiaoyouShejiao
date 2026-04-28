<template>
  <div class="activity-list-container">
    <div class="header-actions">
      <el-button type="primary" @click="showCreateDialog = true">
        <el-icon><Plus /></el-icon>
        发布活动
      </el-button>
    </div>
    
    <el-card v-loading="loading" class="activity-list">
      <div v-for="activity in activities" :key="activity.id" class="activity-item" @click="goToDetail(activity.id)">
        <div class="activity-cover">
          <el-image v-if="activity.coverImage" :src="activity.coverImage" fit="cover" />
          <div v-else class="default-cover">
            <el-icon size="48"><Calendar /></el-icon>
          </div>
        </div>
        <div class="activity-info">
          <h3 class="title">{{ activity.title }}</h3>
          <div class="meta">
            <span class="meta-item">
              <el-icon><Calendar /></el-icon>
              {{ formatTime(activity.startTime) }}
            </span>
            <span class="meta-item">
              <el-icon><Location /></el-icon>
              {{ activity.locationName || '待定' }}
            </span>
            <span class="meta-item">
              <el-icon><User /></el-icon>
              {{ activity.currentParticipants }}/{{ activity.maxParticipants || '不限' }}人
            </span>
          </div>
          <p class="description">{{ activity.content?.substring(0, 100) }}...</p>
          <div class="footer">
            <el-tag :type="getStatusType(activity.status)" size="small">
              {{ getStatusText(activity.status) }}
            </el-tag>
          </div>
        </div>
      </div>
      
      <el-empty v-if="activities.length === 0 && !loading" description="暂无活动" />
    </el-card>
    
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchActivities"
        @current-change="fetchActivities"
      />
    </div>

    <el-dialog v-model="showCreateDialog" title="发布活动" width="600px">
      <el-form :model="activityForm" label-width="80px">
        <el-form-item label="活动标题" required>
          <el-input v-model="activityForm.title" placeholder="请输入活动标题" />
        </el-form-item>
        <el-form-item label="活动内容" required>
          <el-input v-model="activityForm.content" type="textarea" :rows="4" placeholder="请输入活动内容" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker
            v-model="activityForm.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker
            v-model="activityForm.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="活动地点">
          <el-input v-model="activityForm.locationName" placeholder="请输入活动地点" />
        </el-form-item>
        <el-form-item label="参与人数">
          <el-input-number v-model="activityForm.maxParticipants" :min="0" placeholder="0表示不限制" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreateActivity">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { getActivityList, createActivity } from '@/api/activity'

const router = useRouter()

const loading = ref(false)
const activities = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const showCreateDialog = ref(false)

const activityForm = reactive({
  title: '',
  content: '',
  startTime: null,
  endTime: null,
  locationName: '',
  maxParticipants: 0
})

const formatTime = (time) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const getStatusType = (status) => {
  const types = { 1: 'success', 2: 'primary', 3: 'info', 4: 'danger' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 1: '已发布', 2: '进行中', 3: '已结束', 4: '已取消' }
  return texts[status] || '未知'
}

const fetchActivities = async () => {
  loading.value = true
  try {
    const res = await getActivityList(currentPage.value, pageSize.value)
    activities.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('获取活动列表失败:', error)
  } finally {
    loading.value = false
  }
}

const goToDetail = (id) => {
  router.push(`/activities/${id}`)
}

const handleCreateActivity = async () => {
  if (!activityForm.title || !activityForm.content) {
    ElMessage.warning('请填写活动标题和内容')
    return
  }
  try {
    await createActivity(activityForm)
    ElMessage.success('发布成功')
    showCreateDialog.value = false
    fetchActivities()
  } catch (error) {
    console.error('发布失败:', error)
  }
}

onMounted(() => {
  fetchActivities()
})
</script>

<style lang="scss" scoped>
.activity-list-container {
  .header-actions {
    margin-bottom: 20px;
  }

  .activity-list {
    .activity-item {
      display: flex;
      padding: 16px;
      border-bottom: 1px solid #ebeef5;
      cursor: pointer;

      &:hover {
        background-color: #f5f7fa;
      }

      &:last-child {
        border-bottom: none;
      }

      .activity-cover {
        width: 200px;
        height: 150px;
        flex-shrink: 0;
        border-radius: 8px;
        overflow: hidden;

        .default-cover {
          width: 100%;
          height: 100%;
          background-color: #f5f7fa;
          display: flex;
          align-items: center;
          justify-content: center;
          color: #c0c4cc;
        }
      }

      .activity-info {
        flex: 1;
        margin-left: 16px;

        .title {
          margin: 0 0 12px 0;
          font-size: 18px;
          color: #303133;
        }

        .meta {
          display: flex;
          gap: 20px;
          margin-bottom: 12px;
          color: #909399;
          font-size: 14px;

          .meta-item {
            display: flex;
            align-items: center;

            .el-icon {
              margin-right: 4px;
            }
          }
        }

        .description {
          color: #606266;
          font-size: 14px;
          line-height: 1.6;
          margin-bottom: 12px;
        }
      }
    }
  }

  .pagination {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
}
</style>
