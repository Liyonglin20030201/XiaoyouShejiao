<template>
  <div class="medals-container">
    <div class="medals-header">
      <h2>荣誉勋章</h2>
      <p>完成任务获取勋章，点亮您的校友成就</p>
    </div>

    <div class="medals-stats" v-if="myMedals.length > 0">
      <div class="stat-item">
        <div class="stat-value">{{ achievedCount }}</div>
        <div class="stat-label">已获得</div>
      </div>
      <div class="stat-item">
        <div class="stat-value">{{ myMedals.length }}</div>
        <div class="stat-label">全部勋章</div>
      </div>
      <div class="stat-item">
        <div class="stat-value">{{ displayedCount }}</div>
        <div class="stat-label">已展示</div>
      </div>
    </div>

    <div class="medals-category">
      <el-tabs v-model="activeCategory">
        <el-tab-pane label="全部" name="all">
          <div class="medals-grid">
            <div 
              v-for="userMedal in filteredMedals" 
              :key="userMedal.medalId"
              class="medal-card"
              :class="{ 'achieved': userMedal.isAchieved === 1 }"
            >
              <div class="medal-icon-wrapper" :style="{ backgroundColor: userMedal.medal?.color || '#909399' }">
                <div class="medal-icon">{{ userMedal.medal?.icon || '🏆' }}</div>
                <div class="medal-overlay" v-if="userMedal.isAchieved !== 1">
                  <el-icon size="32"><Lock /></el-icon>
                </div>
              </div>
              <div class="medal-info">
                <div class="medal-name">{{ userMedal.medal?.name }}</div>
                <div class="medal-desc">{{ userMedal.medal?.description }}</div>
                <div class="medal-progress" v-if="userMedal.isAchieved !== 1">
                  <el-progress 
                    :percentage="getProgressPercentage(userMedal)" 
                    :status="getProgressStatus(userMedal)"
                    :text-inside="true"
                    :stroke-width="12"
                  />
                  <span class="progress-text">
                    {{ userMedal.progress || 0 }} / {{ userMedal.medal?.conditionValue }}
                  </span>
                </div>
                <div class="medal-reward" v-if="userMedal.medal?.pointsReward">
                  <el-tag type="success" size="small">
                    <el-icon><Coin /></el-icon>
                    +{{ userMedal.medal.pointsReward }}积分
                  </el-tag>
                </div>
              </div>
              <div class="medal-actions" v-if="userMedal.isAchieved === 1">
                <el-switch
                  v-model="displaySwitchMap[userMedal.id]"
                  @change="handleToggleDisplay(userMedal)"
                  active-text="展示"
                  inactive-text="隐藏"
                />
              </div>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="已获得" name="achieved">
          <div class="medals-grid">
            <div 
              v-for="userMedal in achievedMedals" 
              :key="userMedal.medalId"
              class="medal-card achieved"
            >
              <div class="medal-icon-wrapper" :style="{ backgroundColor: userMedal.medal?.color || '#909399' }">
                <div class="medal-icon">{{ userMedal.medal?.icon || '🏆' }}</div>
              </div>
              <div class="medal-info">
                <div class="medal-name">{{ userMedal.medal?.name }}</div>
                <div class="medal-desc">{{ userMedal.medal?.description }}</div>
                <div class="medal-time">
                  获得时间: {{ formatTime(userMedal.achievedAt) }}
                </div>
              </div>
              <div class="medal-actions">
                <el-switch
                  v-model="displaySwitchMap[userMedal.id]"
                  @change="handleToggleDisplay(userMedal)"
                  active-text="展示"
                  inactive-text="隐藏"
                />
              </div>
            </div>
          </div>
          <el-empty v-if="achievedMedals.length === 0" description="暂无获得的勋章" />
        </el-tab-pane>

        <el-tab-pane label="展示中" name="displayed">
          <div class="displayed-section">
            <div class="displayed-hint">
              <el-icon size="16"><InfoFilled /></el-icon>
              <span>个人主页最多可展示6枚勋章，点击勋章卡片切换展示状态</span>
            </div>
            <div class="displayed-grid">
              <div 
                v-for="userMedal in displayedMedals" 
                :key="userMedal.medalId"
                class="displayed-medal"
                :style="{ backgroundColor: userMedal.medal?.color || '#909399' }"
              >
                <div class="displayed-icon">{{ userMedal.medal?.icon || '🏆' }}</div>
                <div class="displayed-name">{{ userMedal.medal?.name }}</div>
              </div>
            </div>
            <div 
              v-for="i in emptySlots" 
              :key="i"
              class="displayed-medal empty"
            >
              <el-icon size="32" color="#909399"><Plus /></el-icon>
              <span>空槽位</span>
            </div>
          </div>
          <el-empty v-if="displayedMedals.length === 0" description="暂无展示的勋章" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { getMyMedals, toggleMedalDisplay, getDisplayedMedals } from '@/api/points'

const activeCategory = ref('all')
const myMedals = ref([])
const displayedMedals = ref([])
const displaySwitchMap = ref({})

const achievedMedals = computed(() => {
  return myMedals.value.filter(m => m.isAchieved === 1)
})

const achievedCount = computed(() => {
  return achievedMedals.value.length
})

const displayedCount = computed(() => {
  return displayedMedals.value.length
})

const emptySlots = computed(() => {
  return Math.max(0, 6 - displayedMedals.value.length)
})

const filteredMedals = computed(() => {
  return myMedals.value
})

const loadMyMedals = async () => {
  try {
    const res = await getMyMedals()
    myMedals.value = res.data || []
    
    myMedals.value.forEach(m => {
      displaySwitchMap.value[m.id] = m.isDisplayed === 1
    })
  } catch (error) {
    console.error('加载勋章列表失败:', error)
  }
}

const loadDisplayedMedals = async () => {
  try {
    const res = await getDisplayedMedals()
    displayedMedals.value = res.data || []
  } catch (error) {
    console.error('加载展示勋章失败:', error)
  }
}

const handleToggleDisplay = async (userMedal) => {
  const display = displaySwitchMap.value[userMedal.id]
  
  if (display && displayedMedals.value.length >= 6) {
    ElMessage.warning('最多只能展示6枚勋章')
    displaySwitchMap.value[userMedal.id] = false
    return
  }
  
  try {
    await toggleMedalDisplay(userMedal.id, display)
    ElMessage.success(display ? '已添加到展示' : '已取消展示')
    loadDisplayedMedals()
  } catch (error) {
    ElMessage.error('操作失败')
    displaySwitchMap.value[userMedal.id] = !display
  }
}

const getProgressPercentage = (userMedal) => {
  if (!userMedal.medal?.conditionValue) return 0
  const progress = userMedal.progress || 0
  const total = userMedal.medal.conditionValue
  return Math.min(100, Math.round((progress / total) * 100))
}

const getProgressStatus = (userMedal) => {
  const percentage = getProgressPercentage(userMedal)
  if (percentage >= 100) return 'success'
  if (percentage >= 50) return 'warning'
  return ''
}

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

onMounted(() => {
  loadMyMedals()
  loadDisplayedMedals()
})
</script>

<style lang="scss" scoped>
.medals-container {
  .medals-header {
    text-align: center;
    margin-bottom: 24px;

    h2 {
      margin: 0 0 8px 0;
      font-size: 24px;
      color: #303133;
    }

    p {
      margin: 0;
      color: #909399;
      font-size: 14px;
    }
  }

  .medals-stats {
    display: flex;
    justify-content: center;
    gap: 48px;
    margin-bottom: 24px;
    padding: 20px;
    background: #fff;
    border-radius: 8px;

    .stat-item {
      text-align: center;

      .stat-value {
        font-size: 32px;
        font-weight: 600;
        color: #303133;
        line-height: 1;
      }

      .stat-label {
        font-size: 14px;
        color: #909399;
        margin-top: 8px;
      }
    }
  }

  .medals-category {
    background: #fff;
    border-radius: 8px;
    padding: 20px;

    .medals-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
      gap: 20px;

      .medal-card {
        display: flex;
        flex-direction: column;
        padding: 20px;
        background: #f5f7fa;
        border-radius: 12px;
        transition: all 0.3s;
        opacity: 0.7;

        &.achieved {
          opacity: 1;
          background: linear-gradient(135deg, #fff 0%, #fafafa 100%);
          box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
        }

        &:hover {
          transform: translateY(-4px);
          box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
        }

        .medal-icon-wrapper {
          width: 80px;
          height: 80px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          margin: 0 auto 16px;
          position: relative;

          .medal-icon {
            font-size: 36px;
          }

          .medal-overlay {
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            bottom: 0;
            background: rgba(0, 0, 0, 0.5);
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #fff;
          }
        }

        .medal-info {
          text-align: center;
          flex: 1;

          .medal-name {
            font-size: 16px;
            font-weight: 600;
            color: #303133;
            margin-bottom: 4px;
          }

          .medal-desc {
            font-size: 13px;
            color: #909399;
            margin-bottom: 12px;
          }

          .medal-progress {
            margin-bottom: 12px;

            .progress-text {
              display: block;
              font-size: 12px;
              color: #909399;
              margin-top: 4px;
            }
          }

          .medal-time {
            font-size: 12px;
            color: #909399;
            margin-top: 8px;
          }
        }

        .medal-actions {
          display: flex;
          justify-content: center;
          margin-top: 12px;
          padding-top: 12px;
          border-top: 1px solid #e4e7ed;
        }
      }
    }

    .displayed-section {
      .displayed-hint {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 12px 16px;
        background: #ecf5ff;
        border-radius: 8px;
        margin-bottom: 20px;
        color: #409eff;
        font-size: 14px;
      }

      .displayed-grid {
        display: grid;
        grid-template-columns: repeat(6, 1fr);
        gap: 16px;

        .displayed-medal {
          aspect-ratio: 1;
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          border-radius: 12px;
          transition: all 0.3s;
          cursor: pointer;

          &:hover {
            transform: scale(1.05);
          }

          &.empty {
            background: #f5f7fa;
            border: 2px dashed #dcdfe6;

            span {
              font-size: 12px;
              color: #909399;
              margin-top: 8px;
            }
          }

          .displayed-icon {
            font-size: 32px;
          }

          .displayed-name {
            font-size: 12px;
            color: #fff;
            margin-top: 8px;
            text-align: center;
          }
        }
      }
    }
  }
}
</style>
