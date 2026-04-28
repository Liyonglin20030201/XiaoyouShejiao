<template>
  <div class="circle-container">
    <div class="circle-header">
      <div class="header-left">
        <h2>校友兴趣圈子</h2>
        <el-select v-model="categoryFilter" placeholder="选择分类" size="small" clearable style="width: 120px; margin-left: 16px;">
          <el-option label="全部" value="" />
          <el-option label="专业交流" value="专业" />
          <el-option label="行业交流" value="行业" />
          <el-option label="兴趣爱好" value="兴趣" />
          <el-option label="地域圈子" value="地域" />
        </el-select>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索圈子名称"
          size="small"
          clearable
          style="width: 200px; margin-left: 12px;"
          @keyup.enter="searchCircles"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>
      <el-button type="primary" @click="showCreateDialog = true">
        <el-icon><Plus /></el-icon>
        创建圈子
      </el-button>
    </div>

    <div class="circle-content">
      <div class="my-circles-section" v-if="myCircles.length > 0">
        <h3>我的圈子</h3>
        <div class="my-circles-list">
          <div
            v-for="circle in myCircles"
            :key="circle.id"
            class="my-circle-item"
            @click="goToCircleDetail(circle.id)"
          >
            <el-avatar :size="40" :src="circle.avatar">
              <el-icon><UserGroup /></el-icon>
            </el-avatar>
            <div class="circle-info">
              <div class="circle-name">{{ circle.name }}</div>
              <div class="circle-stats">
                {{ circle.memberCount }}成员 · {{ circle.postCount }}帖子
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="circle-list-section">
        <h3>全部圈子</h3>
        <div class="circle-grid">
          <div
            v-for="circle in circles"
            :key="circle.id"
            class="circle-card"
            @click="goToCircleDetail(circle.id)"
          >
            <div class="card-cover" :style="{ backgroundColor: circle.category === '专业' ? '#409eff' : circle.category === '兴趣' ? '#67c23a' : '#e6a23c' }">
              <el-avatar :size="60" :src="circle.avatar">
                <el-icon size="40"><UserGroup /></el-icon>
              </el-avatar>
            </div>
            <div class="card-content">
              <div class="card-header">
                <span class="card-name">{{ circle.name }}</span>
                <el-tag :type="circle.isPrivate ? 'danger' : 'success'" size="small">
                  {{ circle.isPrivate ? '私密' : '公开' }}
                </el-tag>
              </div>
              <div class="card-desc">{{ circle.description || '暂无描述' }}</div>
              <div class="card-footer">
                <span class="card-category" :style="{ color: circle.category === '专业' ? '#409eff' : circle.category === '兴趣' ? '#67c23a' : '#e6a23c' }">
                  {{ circle.category }}
                </span>
                <span class="card-stats">
                  <el-icon><User /></el-icon>
                  {{ circle.memberCount }}
                  <el-icon style="margin-left: 8px;"><ChatDotRound /></el-icon>
                  {{ circle.postCount }}
                </span>
              </div>
            </div>
          </div>
        </div>
        
        <el-empty v-if="circles.length === 0" description="暂无圈子" />
        
        <div class="pagination" v-if="total > 0">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[12, 24, 36]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadCircles"
            @current-change="loadCircles"
          />
        </div>
      </div>
    </div>

    <el-dialog v-model="showCreateDialog" title="创建圈子" width="500px">
      <el-form :model="createForm" label-width="80px">
        <el-form-item label="圈子名称" required>
          <el-input v-model="createForm.name" placeholder="请输入圈子名称" maxlength="20" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="createForm.category" placeholder="请选择分类" style="width: 100%;">
            <el-option label="专业交流" value="专业" />
            <el-option label="行业交流" value="行业" />
            <el-option label="兴趣爱好" value="兴趣" />
            <el-option label="地域圈子" value="地域" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="createForm.description" type="textarea" :rows="3" placeholder="请输入圈子描述" maxlength="200" />
        </el-form-item>
        <el-form-item label="隐私设置">
          <el-radio-group v-model="createForm.isPrivate">
            <el-radio :value="0">公开</el-radio>
            <el-radio :value="1">私密</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="加入审核">
          <el-radio-group v-model="createForm.needReview">
            <el-radio :value="0">无需审核</el-radio>
            <el-radio :value="1">需要审核</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreateCircle" :loading="creating">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCircleList, getMyJoinedCircles, createCircle } from '@/api/circle'

const router = useRouter()

const circles = ref([])
const myCircles = ref([])
const categoryFilter = ref('')
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const showCreateDialog = ref(false)
const creating = ref(false)

const createForm = ref({
  name: '',
  category: '兴趣',
  description: '',
  isPrivate: 0,
  needReview: 0
})

const loadCircles = async () => {
  try {
    const res = await getCircleList(categoryFilter.value, searchKeyword.value, currentPage.value, pageSize.value)
    circles.value = res.data?.content || []
    total.value = res.data?.totalElements || 0
  } catch (error) {
    console.error('加载圈子列表失败:', error)
  }
}

const loadMyCircles = async () => {
  try {
    const res = await getMyJoinedCircles(1, 6)
    myCircles.value = res.data?.content || []
  } catch (error) {
    console.error('加载我的圈子失败:', error)
  }
}

const searchCircles = () => {
  currentPage.value = 1
  loadCircles()
}

const goToCircleDetail = (circleId) => {
  router.push(`/circles/${circleId}`)
}

const handleCreateCircle = async () => {
  if (!createForm.value.name.trim()) {
    ElMessage.warning('请输入圈子名称')
    return
  }
  
  creating.value = true
  try {
    await createCircle(createForm.value)
    ElMessage.success('创建成功')
    showCreateDialog.value = false
    resetCreateForm()
    loadCircles()
    loadMyCircles()
  } catch (error) {
    ElMessage.error('创建失败')
  } finally {
    creating.value = false
  }
}

const resetCreateForm = () => {
  createForm.value = {
    name: '',
    category: '兴趣',
    description: '',
    isPrivate: 0,
    needReview: 0
  }
}

onMounted(() => {
  loadCircles()
  loadMyCircles()
})
</script>

<style lang="scss" scoped>
.circle-container {
  .circle-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    .header-left {
      display: flex;
      align-items: center;

      h2 {
        margin: 0;
        font-size: 20px;
        color: #303133;
      }
    }
  }

  .circle-content {
    .my-circles-section {
      margin-bottom: 24px;

      h3 {
        margin: 0 0 16px 0;
        font-size: 16px;
        color: #303133;
      }

      .my-circles-list {
        display: flex;
        gap: 12px;
        flex-wrap: wrap;

        .my-circle-item {
          display: flex;
          align-items: center;
          padding: 12px 16px;
          background: #fff;
          border-radius: 8px;
          cursor: pointer;
          transition: all 0.3s;
          border: 1px solid #e4e7ed;
          min-width: 200px;

          &:hover {
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
          }

          .circle-info {
            margin-left: 12px;

            .circle-name {
              font-weight: 600;
              color: #303133;
            }

            .circle-stats {
              font-size: 12px;
              color: #909399;
              margin-top: 2px;
            }
          }
        }
      }
    }

    .circle-list-section {
      h3 {
        margin: 0 0 16px 0;
        font-size: 16px;
        color: #303133;
      }

      .circle-grid {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
        gap: 20px;

        .circle-card {
          background: #fff;
          border-radius: 8px;
          overflow: hidden;
          cursor: pointer;
          transition: all 0.3s;
          border: 1px solid #e4e7ed;

          &:hover {
            transform: translateY(-4px);
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
          }

          .card-cover {
            height: 100px;
            display: flex;
            align-items: center;
            justify-content: center;
            background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);

            .el-avatar {
              background: rgba(255, 255, 255, 0.2);
            }
          }

          .card-content {
            padding: 16px;

            .card-header {
              display: flex;
              justify-content: space-between;
              align-items: center;
              margin-bottom: 8px;

              .card-name {
                font-weight: 600;
                color: #303133;
                font-size: 16px;
              }
            }

            .card-desc {
              font-size: 13px;
              color: #606266;
              margin-bottom: 12px;
              display: -webkit-box;
              -webkit-line-clamp: 2;
              -webkit-box-orient: vertical;
              overflow: hidden;
            }

            .card-footer {
              display: flex;
              justify-content: space-between;
              align-items: center;

              .card-category {
                font-size: 12px;
                font-weight: 500;
              }

              .card-stats {
                display: flex;
                align-items: center;
                font-size: 12px;
                color: #909399;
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
