<template>
  <div class="messages-container">
    <el-row :gutter="0">
      <el-col :span="8" class="session-list-col">
        <el-card shadow="never" class="session-card">
          <template #header>
            <span>消息</span>
          </template>
          <div class="session-list">
            <div 
              v-for="session in sessions" 
              :key="session.targetUserId"
              class="session-item"
              :class="{ active: selectedSessionId === session.targetUserId }"
              @click="selectSession(session)"
            >
              <el-avatar :size="48" :src="session.targetUserProfile?.avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <div class="session-info">
                <div class="session-header">
                  <span class="session-name">{{ session.targetUserProfile?.realName || '用户' }}</span>
                  <span class="session-time">{{ formatTime(session.lastMessageTime) }}</span>
                </div>
                <div class="session-content">
                  <span class="last-message">{{ session.lastMessage }}</span>
                  <el-badge :value="session.unreadCount" :hidden="session.unreadCount === 0" class="unread-badge" />
                </div>
              </div>
            </div>
            <el-empty v-if="sessions.length === 0" description="暂无消息" />
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="16" class="chat-col">
        <el-card shadow="never" class="chat-card" v-if="selectedSession">
          <template #header>
            <div class="chat-header">
              <el-avatar :size="36" :src="selectedSession.targetUserProfile?.avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span class="chat-name">{{ selectedSession.targetUserProfile?.realName || '用户' }}</span>
            </div>
          </template>
          
          <div class="chat-messages" ref="messagesContainer">
            <div v-for="msg in messages" :key="msg.id" class="message-item" :class="{ 'message-self': isSelf(msg.fromUserId) }">
              <el-avatar :size="40" :src="msg.fromUserProfile?.avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <div class="message-content">
                <div class="message-bubble">{{ msg.content }}</div>
                <div class="message-time">{{ formatTime(msg.createdAt) }}</div>
              </div>
            </div>
            <div v-if="loadingMessages" class="loading-more">
              <el-icon class="is-loading"><Loading /></el-icon>
            </div>
          </div>
          
          <div class="chat-input">
            <el-input
              v-model="inputMessage"
              type="textarea"
              :rows="2"
              placeholder="输入消息..."
              @keyup.enter.exact="handleSend"
            />
            <div class="input-actions">
              <el-button type="primary" @click="handleSend">发送</el-button>
            </div>
          </div>
        </el-card>
        
        <el-card shadow="never" class="chat-card empty-chat" v-else>
          <el-empty description="选择一个会话开始聊天" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { getChatSessions, getHistoryMessages, sendMessage, markAsRead } from '@/api/message'

const sessions = ref([])
const selectedSession = ref(null)
const selectedSessionId = ref(null)
const messages = ref([])
const inputMessage = ref('')
const loadingMessages = ref(false)
const messagesContainer = ref(null)

const formatTime = (time) => {
  if (!time) return ''
  const now = dayjs()
  const msgTime = dayjs(time)
  if (now.isSame(msgTime, 'day')) {
    return msgTime.format('HH:mm')
  }
  if (now.isSame(msgTime, 'year')) {
    return msgTime.format('MM-DD HH:mm')
  }
  return msgTime.format('YYYY-MM-DD')
}

const isSelf = (fromUserId) => {
  // 这里需要根据实际登录用户判断
  return false
}

const fetchSessions = async () => {
  try {
    const res = await getChatSessions()
    sessions.value = res.data
  } catch (error) {
    console.error('获取会话列表失败:', error)
  }
}

const selectSession = async (session) => {
  selectedSession.value = session
  selectedSessionId.value = session.targetUserId
  
  try {
    await markAsRead(session.targetUserId)
    session.unreadCount = 0
  } catch (error) {
    console.error('标记已读失败:', error)
  }
  
  await fetchMessages()
}

const fetchMessages = async () => {
  if (!selectedSessionId.value) return
  
  loadingMessages.value = true
  try {
    const res = await getHistoryMessages(selectedSessionId.value, 1, 50)
    messages.value = res.data.records.reverse()
    await nextTick()
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  } catch (error) {
    console.error('获取消息历史失败:', error)
  } finally {
    loadingMessages.value = false
  }
}

const handleSend = async () => {
  if (!inputMessage.value.trim() || !selectedSessionId.value) return
  
  try {
    await sendMessage(selectedSessionId.value, inputMessage.value)
    inputMessage.value = ''
    await fetchMessages()
    await fetchSessions()
  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error('发送失败')
  }
}

onMounted(() => {
  fetchSessions()
})
</script>

<style lang="scss" scoped>
.messages-container {
  height: calc(100vh - 100px);
  display: flex;
}

.session-list-col {
  height: 100%;
  border-right: 1px solid #ebeef5;

  .session-card {
    height: 100%;
    display: flex;
    flex-direction: column;

    :deep(.el-card__header) {
      padding: 12px 16px;
    }

    :deep(.el-card__body) {
      flex: 1;
      overflow-y: auto;
      padding: 0;
    }

    .session-list {
      .session-item {
        display: flex;
        padding: 12px 16px;
        cursor: pointer;
        border-bottom: 1px solid #f5f5f5;

        &:hover {
          background-color: #f5f7fa;
        }

        &.active {
          background-color: #ecf5ff;
        }

        .session-info {
          flex: 1;
          margin-left: 12px;
          overflow: hidden;

          .session-header {
            display: flex;
            justify-content: space-between;
            align-items: center;

            .session-name {
              font-weight: bold;
              color: #303133;
            }

            .session-time {
              font-size: 12px;
              color: #909399;
            }
          }

          .session-content {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-top: 4px;

            .last-message {
              font-size: 13px;
              color: #909399;
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
              flex: 1;
            }
          }
        }
      }
    }
  }
}

.chat-col {
  height: 100%;

  .chat-card {
    height: 100%;
    display: flex;
    flex-direction: column;

    :deep(.el-card__header) {
      padding: 12px 16px;
      border-bottom: 1px solid #ebeef5;
    }

    :deep(.el-card__body) {
      flex: 1;
      display: flex;
      flex-direction: column;
      padding: 0;
      overflow: hidden;
    }

    .chat-header {
      display: flex;
      align-items: center;

      .chat-name {
        margin-left: 12px;
        font-weight: bold;
      }
    }

    .chat-messages {
      flex: 1;
      overflow-y: auto;
      padding: 16px;

      .message-item {
        display: flex;
        margin-bottom: 16px;

        &.message-self {
          flex-direction: row-reverse;

          .message-content {
            align-items: flex-end;
          }

          .message-bubble {
            background-color: #409eff;
            color: #fff;
          }
        }

        .message-content {
          max-width: 60%;
          margin: 0 12px;
          display: flex;
          flex-direction: column;

          .message-bubble {
            padding: 10px 12px;
            border-radius: 8px;
            background-color: #fff;
            word-break: break-word;
            box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
          }

          .message-time {
            font-size: 12px;
            color: #909399;
            margin-top: 4px;
          }
        }
      }

      .loading-more {
        text-align: center;
        color: #909399;
      }
    }

    .chat-input {
      padding: 16px;
      border-top: 1px solid #ebeef5;

      .input-actions {
        margin-top: 8px;
        display: flex;
        justify-content: flex-end;
      }
    }

    &.empty-chat {
      justify-content: center;
      align-items: center;
    }
  }
}
</style>
