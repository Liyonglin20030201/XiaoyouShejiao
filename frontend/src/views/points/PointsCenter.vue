<template>
  <div class="points-container">
    <div class="points-header">
      <div class="points-card">
        <div class="points-left">
          <div class="points-icon">
            <el-icon size="48"><Medal /></el-icon>
          </div>
          <div class="points-info">
            <div class="points-value">{{ myPoints?.availablePoints || 0 }}</div>
            <div class="points-label">可用积分</div>
          </div>
        </div>
        <div class="points-right">
          <div class="points-meta">
            <div class="meta-item">
              <div class="meta-value">{{ myPoints?.totalPoints || 0 }}</div>
              <div class="meta-label">累计获得</div>
            </div>
            <div class="meta-divider"></div>
            <div class="meta-item">
              <div class="meta-value">{{ myPoints?.usedPoints || 0 }}</div>
              <div class="meta-label">已使用</div>
            </div>
          </div>
          <div class="points-actions">
            <el-button 
              type="primary" 
              size="large"
              @click="handleSignIn"
              :disabled="todaySigned"
              :loading="signing"
            >
              {{ todaySigned ? '今日已签到' : '立即签到' }}
            </el-button>
            <el-button 
              size="large"
              @click="showExchange = true"
            >
              积分兑换
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <el-dialog 
      v-model="showExchange" 
      title="积分商城" 
      width="800px"
      :close-on-click-modal="false"
    >
      <div class="exchange-dialog">
        <div class="exchange-header">
          <div class="current-points">
            当前可用积分: <span class="points-value">{{ myPoints?.availablePoints || 0 }}</span>
          </div>
        </div>

        <div class="goods-list">
          <div 
            v-for="goods in goodsList" 
            :key="goods.id"
            class="goods-card"
          >
            <div class="goods-image">
              <img :src="goods.image || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=gift%20box%20reward%20product&image_size=square'" :alt="goods.name" />
            </div>
            <div class="goods-info">
              <div class="goods-name">{{ goods.name }}</div>
              <div class="goods-desc">{{ goods.description }}</div>
              <div class="goods-meta">
                <span class="points-price">{{ goods.pointsPrice }} 积分</span>
                <span class="stock">库存: {{ goods.stock }}</span>
              </div>
              <el-button 
                type="primary" 
                size="small"
                :disabled="!goods.canExchange || exchanging"
                :loading="exchangingGoodsId === goods.id"
                @click="handleExchange(goods)"
              >
                {{ goods.stock <= 0 ? '已售罄' : (goods.canExchange ? '立即兑换' : '积分不足') }}
              </el-button>
            </div>
          </div>
        </div>

        <el-empty v-if="goodsList.length === 0 && !loadingGoods" description="暂无兑换商品" />

        <div class="pagination" v-if="goodsTotal > 0">
          <el-pagination
            v-model:current-page="goodsPage"
            :page-size="goodsSize"
            :total="goodsTotal"
            layout="prev, pager, next"
            @current-change="loadGoodsList"
          />
        </div>
      </div>
    </el-dialog>

    <div class="points-content">
      <div class="content-left">
        <div class="sign-calendar-section">
          <h3>签到日历</h3>
          <div class="calendar-header">
            <el-button-group>
              <el-button size="small" @click="changeMonth(-1)">
                <el-icon><ArrowLeft /></el-icon>
              </el-button>
              <span class="calendar-title">{{ currentYear }}年{{ currentMonth }}月</span>
              <el-button size="small" @click="changeMonth(1)">
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </el-button-group>
          </div>
          <div class="calendar-weekdays">
            <div v-for="day in ['日', '一', '二', '三', '四', '五', '六']" :key="day" class="weekday">
              {{ day }}
            </div>
          </div>
          <div class="calendar-days">
            <div 
              v-for="(day, index) in calendarDays" 
              :key="index"
              class="day-cell"
              :class="{ 
                'empty': !day.day,
                'signed': day.signed,
                'today': day.isToday,
                'current-month': day.isCurrentMonth
              }"
            >
              <span v-if="day.day">{{ day.day }}</span>
              <el-icon v-if="day.signed" class="signed-icon"><Check /></el-icon>
            </div>
          </div>
        </div>

        <div class="sign-stats-section">
          <h3>签到统计</h3>
          <div class="stats-grid">
            <div class="stat-card">
              <div class="stat-icon" style="background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);">
                <el-icon><Calendar /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ myPoints?.totalSignDays || 0 }}</div>
                <div class="stat-label">累计签到</div>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon" style="background: linear-gradient(135deg, #f56c6c 0%, #f78989 100%);">
                <el-icon><TrendCharts /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ myPoints?.consecutiveSignDays || 0 }}</div>
                <div class="stat-label">连续签到</div>
              </div>
            </div>
            <div class="stat-card">
              <div class="stat-icon" style="background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);">
                <el-icon><Collection /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ achievedMedalsCount }}</div>
                <div class="stat-label">获得勋章</div>
              </div>
            </div>
          </div>
        </div>

        <div class="rules-section">
          <h3>积分规则</h3>
          <div class="rules-list">
            <div class="rule-item">
              <span class="rule-action">每日签到</span>
              <span class="rule-points">+10积分</span>
            </div>
            <div class="rule-item">
              <span class="rule-action">连续签到7天</span>
              <span class="rule-points">+50积分</span>
            </div>
            <div class="rule-item">
              <span class="rule-action">连续签到30天</span>
              <span class="rule-points">+200积分</span>
            </div>
            <div class="rule-item">
              <span class="rule-action">发布动态</span>
              <span class="rule-points">+5积分</span>
            </div>
            <div class="rule-item">
              <span class="rule-action">发表评论</span>
              <span class="rule-points">+2积分</span>
            </div>
            <div class="rule-item">
              <span class="rule-action">点赞</span>
              <span class="rule-points">+1积分</span>
            </div>
            <div class="rule-item">
              <span class="rule-action">报名活动</span>
              <span class="rule-points">+10积分</span>
            </div>
            <div class="rule-item">
              <span class="rule-action">邀请校友认证</span>
              <span class="rule-points">+50积分</span>
            </div>
            <div class="rule-item">
              <span class="rule-action">发布招聘信息</span>
              <span class="rule-points">+10积分</span>
            </div>
            <div class="rule-item">
              <span class="rule-action">完成捐赠</span>
              <span class="rule-points">+20积分</span>
            </div>
          </div>
        </div>
      </div>

      <div class="content-right">
        <div class="medals-section">
          <div class="section-header">
            <h3>我的勋章</h3>
            <router-link to="/medals" class="view-all">查看全部</router-link>
          </div>
          <div class="medals-grid">
            <div 
              v-for="userMedal in displayedMedals" 
              :key="userMedal.id"
              class="medal-item"
              :class="{ 'achieved': userMedal.isAchieved === 1 }"
            >
              <div class="medal-icon" :style="{ backgroundColor: userMedal.medal?.color || '#909399' }">
                <span>{{ userMedal.medal?.icon || '🏆' }}</span>
              </div>
              <div class="medal-info">
                <div class="medal-name">{{ userMedal.medal?.name }}</div>
                <div class="medal-progress" v-if="userMedal.isAchieved !== 1">
                  进度: {{ userMedal.progress || 0 }}/{{ userMedal.medal?.conditionValue }}
                </div>
              </div>
            </div>
          </div>
          <el-empty v-if="displayedMedals.length === 0" description="暂无展示的勋章" :image-size="60" />
        </div>

        <div class="transactions-section">
          <h3>积分明细</h3>
          <div class="transaction-list">
            <div 
              v-for="transaction in transactions" 
              :key="transaction.id"
              class="transaction-item"
            >
              <div class="transaction-icon" :class="transaction.direction > 0 ? 'income' : 'expense'">
                <el-icon>{{ transaction.direction > 0 ? 'Plus' : 'Minus' }}</el-icon>
              </div>
              <div class="transaction-info">
                <div class="transaction-desc">{{ transaction.description }}</div>
                <div class="transaction-time">{{ formatTime(transaction.createdAt) }}</div>
              </div>
              <div class="transaction-points" :class="transaction.direction > 0 ? 'income' : 'expense'">
                {{ transaction.direction > 0 ? '+' : '' }}{{ transaction.points }}
              </div>
            </div>
          </div>
          <el-empty v-if="transactions.length === 0" description="暂无积分明细" :image-size="60" />
          
          <div class="pagination" v-if="transactionTotal > 0">
            <el-pagination
              v-model:current-page="transactionPage"
              v-model:page-size="transactionSize"
              :page-sizes="[10, 20, 50]"
              :total="transactionTotal"
              layout="prev, pager, next"
              @size-change="loadTransactions"
              @current-change="loadTransactions"
            />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { 
  getMyPoints, signIn, checkTodaySigned, getSignCalendar, 
  getTransactionList, getDisplayedMedals, getGoodsList, exchangeGoods 
} from '@/api/points'

const router = useRouter()

const myPoints = ref(null)
const todaySigned = ref(false)
const signing = ref(false)

const currentYear = ref(dayjs().year())
const currentMonth = ref(dayjs().month() + 1)
const signDays = ref([])

const displayedMedals = ref([])
const achievedMedalsCount = ref(0)

const transactions = ref([])
const transactionPage = ref(1)
const transactionSize = ref(10)
const transactionTotal = ref(0)

const showExchange = ref(false)
const goodsList = ref([])
const goodsPage = ref(1)
const goodsSize = ref(10)
const goodsTotal = ref(0)
const loadingGoods = ref(false)
const exchanging = ref(false)
const exchangingGoodsId = ref(null)

const calendarDays = computed(() => {
  const firstDay = dayjs(`${currentYear.value}-${currentMonth.value}-01`)
  const lastDay = firstDay.endOf('month')
  const firstWeekDay = firstDay.day()
  const daysInMonth = lastDay.date()
  
  const days = []
  
  for (let i = 0; i < firstWeekDay; i++) {
    days.push({ day: null, signed: false, isToday: false, isCurrentMonth: false })
  }
  
  const today = dayjs()
  const isCurrentMonth = today.year() === currentYear.value && today.month() + 1 === currentMonth.value
  
  for (let i = 1; i <= daysInMonth; i++) {
    const isToday = isCurrentMonth && i === today.date()
    const signed = signDays.value.includes(i)
    days.push({ day: i, signed, isToday, isCurrentMonth: true })
  }
  
  const totalCells = 42
  while (days.length < totalCells) {
    days.push({ day: null, signed: false, isToday: false, isCurrentMonth: false })
  }
  
  return days
})

const loadMyPoints = async () => {
  try {
    const res = await getMyPoints()
    myPoints.value = res.data
  } catch (error) {
    console.error('加载积分信息失败:', error)
  }
}

const loadTodaySigned = async () => {
  try {
    const res = await checkTodaySigned()
    todaySigned.value = res.data
  } catch (error) {
    console.error('检查签到状态失败:', error)
  }
}

const loadSignCalendar = async () => {
  try {
    const res = await getSignCalendar(currentYear.value, currentMonth.value)
    signDays.value = res.data || []
  } catch (error) {
    console.error('加载签到日历失败:', error)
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

const loadTransactions = async () => {
  try {
    const res = await getTransactionList(null, transactionPage.value, transactionSize.value)
    transactions.value = res.data?.content || []
    transactionTotal.value = res.data?.totalElements || 0
  } catch (error) {
    console.error('加载积分明细失败:', error)
  }
}

const handleSignIn = async () => {
  if (todaySigned.value) return
  
  signing.value = true
  try {
    const res = await signIn()
    ElMessage.success(`签到成功！获得 ${res.data} 积分`)
    todaySigned.value = true
    loadMyPoints()
    loadTodaySigned()
    loadSignCalendar()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '签到失败')
  } finally {
    signing.value = false
  }
}

const changeMonth = (delta) => {
  let newMonth = currentMonth.value + delta
  let newYear = currentYear.value
  
  if (newMonth > 12) {
    newMonth = 1
    newYear++
  } else if (newMonth < 1) {
    newMonth = 12
    newYear--
  }
  
  currentMonth.value = newMonth
  currentYear.value = newYear
  loadSignCalendar()
}

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('MM-DD HH:mm')
}

const loadGoodsList = async () => {
  loadingGoods.value = true
  try {
    const res = await getGoodsList(null, goodsPage.value, goodsSize.value)
    goodsList.value = res.data?.content || []
    goodsTotal.value = res.data?.totalElements || 0
    goodsList.value.forEach(goods => {
      goods.canExchange = (myPoints.value?.availablePoints || 0) >= goods.pointsPrice && goods.stock > 0
    })
  } catch (error) {
    console.error('加载商品列表失败:', error)
  } finally {
    loadingGoods.value = false
  }
}

const handleExchange = async (goods) => {
  try {
    await ElMessageBox.confirm(
      `确定要用 ${goods.pointsPrice} 积分兑换【${goods.name}】吗？`,
      '确认兑换',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    
    exchanging.value = true
    exchangingGoodsId.value = goods.id
    await exchangeGoods(goods.id)
    ElMessage.success('兑换成功！')
    
    loadMyPoints()
    loadGoodsList()
    loadTransactions()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '兑换失败')
    }
  } finally {
    exchanging.value = false
    exchangingGoodsId.value = null
  }
}

watch(showExchange, (val) => {
  if (val) {
    goodsPage.value = 1
    loadGoodsList()
  }
})

onMounted(() => {
  loadMyPoints()
  loadTodaySigned()
  loadSignCalendar()
  loadDisplayedMedals()
  loadTransactions()
})
</script>

<style lang="scss" scoped>
.points-container {
  .points-header {
    margin-bottom: 20px;

    .points-card {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border-radius: 12px;
      padding: 24px 32px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      color: #fff;

      .points-left {
        display: flex;
        align-items: center;

        .points-icon {
          width: 80px;
          height: 80px;
          background: rgba(255, 255, 255, 0.2);
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .points-info {
          margin-left: 20px;

          .points-value {
            font-size: 48px;
            font-weight: 600;
            line-height: 1;
          }

          .points-label {
            font-size: 14px;
            opacity: 0.8;
            margin-top: 8px;
          }
        }
      }

      .points-right {
        display: flex;
        flex-direction: column;
        align-items: flex-end;
        gap: 20px;

        .points-meta {
          display: flex;
          align-items: center;
          gap: 24px;

          .meta-item {
            text-align: center;

            .meta-value {
              font-size: 24px;
              font-weight: 600;
            }

            .meta-label {
              font-size: 12px;
              opacity: 0.8;
              margin-top: 4px;
            }
          }

          .meta-divider {
            width: 1px;
            height: 40px;
            background: rgba(255, 255, 255, 0.3);
          }
        }
      }
    }
  }

  .points-content {
    display: flex;
    gap: 20px;

    .content-left {
      flex: 1;

      .sign-calendar-section,
      .sign-stats-section,
      .rules-section {
        background: #fff;
        border-radius: 8px;
        padding: 20px;
        margin-bottom: 20px;

        h3 {
          margin: 0 0 16px 0;
          font-size: 16px;
          color: #303133;
        }
      }

      .sign-calendar-section {
        .calendar-header {
          display: flex;
          justify-content: center;
          margin-bottom: 16px;

          .calendar-title {
            margin: 0 16px;
            font-weight: 500;
            color: #303133;
          }
        }

        .calendar-weekdays {
          display: grid;
          grid-template-columns: repeat(7, 1fr);
          margin-bottom: 8px;

          .weekday {
            text-align: center;
            font-size: 13px;
            color: #909399;
            padding: 8px;
          }
        }

        .calendar-days {
          display: grid;
          grid-template-columns: repeat(7, 1fr);
          gap: 4px;

          .day-cell {
            aspect-ratio: 1;
            display: flex;
            align-items: center;
            justify-content: center;
            border-radius: 4px;
            font-size: 14px;
            color: #606266;
            position: relative;
            cursor: default;

            &.empty {
              visibility: hidden;
            }

            &.signed {
              background: #f0f9eb;
              color: #67c23a;
            }

            &.today {
              border: 2px solid #409eff;
              
              &.signed {
                background: #67c23a;
                color: #fff;
              }
            }

            &.current-month {
              background: #f5f7fa;
            }

            .signed-icon {
              position: absolute;
              bottom: 2px;
              right: 2px;
              font-size: 10px;
            }
          }
        }
      }

      .sign-stats-section {
        .stats-grid {
          display: grid;
          grid-template-columns: repeat(3, 1fr);
          gap: 16px;

          .stat-card {
            display: flex;
            align-items: center;
            padding: 16px;
            background: #f5f7fa;
            border-radius: 8px;

            .stat-icon {
              width: 48px;
              height: 48px;
              border-radius: 8px;
              display: flex;
              align-items: center;
              justify-content: center;
              color: #fff;
              font-size: 24px;
            }

            .stat-info {
              margin-left: 12px;

              .stat-value {
                font-size: 24px;
                font-weight: 600;
                color: #303133;
              }

              .stat-label {
                font-size: 12px;
                color: #909399;
                margin-top: 2px;
              }
            }
          }
        }
      }

      .rules-section {
        .rules-list {
          display: grid;
          grid-template-columns: repeat(2, 1fr);
          gap: 12px;

          .rule-item {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 12px 16px;
            background: #f5f7fa;
            border-radius: 6px;

            .rule-action {
              color: #303133;
            }

            .rule-points {
              color: #67c23a;
              font-weight: 500;
            }
          }
        }
      }
    }

    .content-right {
      width: 360px;
      flex-shrink: 0;

      .medals-section,
      .transactions-section {
        background: #fff;
        border-radius: 8px;
        padding: 20px;
        margin-bottom: 20px;

        h3 {
          margin: 0 0 16px 0;
          font-size: 16px;
          color: #303133;
        }

        .section-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 16px;

          h3 {
            margin: 0;
          }

          .view-all {
            color: #409eff;
            font-size: 14px;
            text-decoration: none;

            &:hover {
              text-decoration: underline;
            }
          }
        }
      }

      .medals-section {
        .medals-grid {
          display: grid;
          grid-template-columns: repeat(2, 1fr);
          gap: 12px;

          .medal-item {
            display: flex;
            align-items: center;
            padding: 12px;
            background: #f5f7fa;
            border-radius: 8px;
            opacity: 0.6;

            &.achieved {
              opacity: 1;
            }

            .medal-icon {
              width: 40px;
              height: 40px;
              border-radius: 50%;
              display: flex;
              align-items: center;
              justify-content: center;
              font-size: 20px;
              flex-shrink: 0;
            }

            .medal-info {
              margin-left: 10px;
              overflow: hidden;

              .medal-name {
                font-size: 13px;
                color: #303133;
                white-space: nowrap;
                overflow: hidden;
                text-overflow: ellipsis;
              }

              .medal-progress {
                font-size: 11px;
                color: #909399;
                margin-top: 2px;
              }
            }
          }
        }
      }

      .transactions-section {
        .transaction-list {
          .transaction-item {
            display: flex;
            align-items: center;
            padding: 12px 0;
            border-bottom: 1px solid #f0f0f0;

            &:last-child {
              border-bottom: none;
            }

            .transaction-icon {
              width: 32px;
              height: 32px;
              border-radius: 50%;
              display: flex;
              align-items: center;
              justify-content: center;
              flex-shrink: 0;

              &.income {
                background: #f0f9eb;
                color: #67c23a;
              }

              &.expense {
                background: #fef0f0;
                color: #f56c6c;
              }
            }

            .transaction-info {
              flex: 1;
              margin-left: 12px;
              overflow: hidden;

              .transaction-desc {
                font-size: 13px;
                color: #303133;
                white-space: nowrap;
                overflow: hidden;
                text-overflow: ellipsis;
              }

              .transaction-time {
                font-size: 11px;
                color: #909399;
                margin-top: 2px;
              }
            }

            .transaction-points {
              font-weight: 500;

              &.income {
                color: #67c23a;
              }

              &.expense {
                color: #f56c6c;
              }
            }
          }
        }

        .pagination {
          display: flex;
          justify-content: center;
          margin-top: 16px;
        }
      }
    }
  }

  .exchange-dialog {
    .exchange-header {
      margin-bottom: 20px;
      padding: 12px 16px;
      background: #f5f7fa;
      border-radius: 8px;
      display: flex;
      justify-content: space-between;
      align-items: center;

      .current-points {
        font-size: 15px;
        color: #606266;

        .points-value {
          font-size: 20px;
          font-weight: 600;
          color: #409eff;
          margin: 0 4px;
        }
      }
    }

    .goods-list {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 16px;
      margin-bottom: 20px;

      .goods-card {
        display: flex;
        padding: 16px;
        background: #f5f7fa;
        border-radius: 8px;
        transition: box-shadow 0.2s;

        &:hover {
          box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
        }

        .goods-image {
          width: 100px;
          height: 100px;
          flex-shrink: 0;
          border-radius: 8px;
          overflow: hidden;
          background: #e4e7ed;

          img {
            width: 100%;
            height: 100%;
            object-fit: cover;
          }
        }

        .goods-info {
          flex: 1;
          margin-left: 16px;
          display: flex;
          flex-direction: column;

          .goods-name {
            font-size: 15px;
            font-weight: 600;
            color: #303133;
            margin-bottom: 6px;
          }

          .goods-desc {
            font-size: 13px;
            color: #909399;
            line-height: 1.5;
            margin-bottom: 8px;
            flex: 1;
            overflow: hidden;
            text-overflow: ellipsis;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
          }

          .goods-meta {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 10px;

            .points-price {
              font-size: 16px;
              font-weight: 600;
              color: #409eff;
            }

            .stock {
              font-size: 13px;
              color: #909399;
            }
          }
        }
      }
    }
  }
}
</style>
