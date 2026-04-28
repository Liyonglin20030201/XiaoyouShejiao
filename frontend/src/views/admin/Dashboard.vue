<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6" v-for="(stat, index) in stats" :key="index">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" :class="stat.iconClass">
              <el-icon :size="32">{{ stat.icon }}</el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最近注册用户</span>
          </template>
          <el-table :data="recentUsers" style="width: 100%">
            <el-table-column prop="username" label="用户名" />
            <el-table-column prop="phone" label="手机号" />
            <el-table-column prop="isVerified" label="是否认证">
              <template #default="scope">
                <el-tag :type="scope.row.isVerified === 1 ? 'success' : 'info'" size="small">
                  {{ scope.row.isVerified === 1 ? '已认证' : '未认证' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="注册时间" width="180">
              <template #default="scope">
                {{ scope.row.createdAt }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>待审核认证</span>
          </template>
          <el-table :data="pendingVerifications" style="width: 100%">
            <el-table-column prop="realName" label="姓名" />
            <el-table-column prop="graduateYear" label="毕业年份" />
            <el-table-column prop="department" label="院系" />
            <el-table-column prop="createdAt" label="申请时间" width="180">
              <template #default="scope">
                {{ scope.row.createdAt }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'

const stats = reactive([
  { icon: 'User', iconClass: 'icon-blue', value: 128, label: '用户总数' },
  { icon: 'ChatDotRound', iconClass: 'icon-green', value: 456, label: '帖子总数' },
  { icon: 'Calendar', iconClass: 'icon-orange', value: 23, label: '活动总数' },
  { icon: 'Document', iconClass: 'icon-purple', value: 5, label: '待审核' }
])

const recentUsers = ref([
  { username: 'zhangsan', phone: '138****0001', isVerified: 1, createdAt: '2024-01-15 10:30:00' },
  { username: 'lisi', phone: '138****0002', isVerified: 0, createdAt: '2024-01-14 14:20:00' },
  { username: 'wangwu', phone: '138****0003', isVerified: 1, createdAt: '2024-01-13 09:15:00' }
])

const pendingVerifications = ref([
  { realName: '张三', graduateYear: 2010, department: '计算机系', createdAt: '2024-01-15 10:00:00' },
  { realName: '李四', graduateYear: 2015, department: '数学系', createdAt: '2024-01-14 16:30:00' }
])

onMounted(() => {
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  .stat-card {
    display: flex;
    align-items: center;

    .stat-icon {
      width: 60px;
      height: 60px;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;

      &.icon-blue {
        background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
      }

      &.icon-green {
        background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
      }

      &.icon-orange {
        background: linear-gradient(135deg, #e6a23c 0%, #ebb563 100%);
      }

      &.icon-purple {
        background: linear-gradient(135deg, #909399 0%, #b1b3b8 100%);
      }
    }

    .stat-info {
      margin-left: 16px;

      .stat-number {
        font-size: 28px;
        font-weight: bold;
        color: #303133;
      }

      .stat-label {
        font-size: 14px;
        color: #909399;
        margin-top: 4px;
      }
    }
  }
}
</style>
