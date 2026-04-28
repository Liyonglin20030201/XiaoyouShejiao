<template>
  <div class="messages-container">
    <el-row :gutter="0">
      <el-col :span="8" class="session-list-col">
        <el-card shadow="never" class="session-card">
          <template #header>
            <div class="header-actions">
              <el-tabs v-model="activeTab" class="session-tabs">
                <el-tab-pane label="私聊" name="private" />
                <el-tab-pane label="群聊" name="group" />
              </el-tabs>
              <el-button 
                v-if="activeTab === 'group'" 
                type="primary" 
                text 
                @click="showCreateGroup = true"
              >
                <el-icon><Plus /></el-icon>
              </el-button>
            </div>
          </template>
          
          <div class="session-list">
            <template v-if="activeTab === 'private'">
              <div 
                v-for="session in privateSessions" 
                :key="session.targetUserId"
                class="session-item"
                :class="{ active: isPrivateActive(session.targetUserId) }"
                @click="selectPrivateSession(session)"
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
                    <el-badge :value="session.unreadCount" :hidden="session.unreadCount === 0" />
                  </div>
                </div>
              </div>
              <el-empty v-if="privateSessions.length === 0" description="暂无私聊消息" />
            </template>
            
            <template v-else>
              <div 
                v-for="group in myGroups" 
                :key="group.id"
                class="session-item"
                :class="{ active: isGroupActive(group.id) }"
                @click="selectGroup(group)"
              >
                <el-avatar :size="48" :src="group.avatar">
                  <el-icon><UserFilled /></el-icon>
                </el-avatar>
                <div class="session-info">
                  <div class="session-header">
                    <span class="session-name">{{ group.name }}</span>
                    <span class="session-time">{{ formatTime(group.lastMessage?.createdAt) }}</span>
                  </div>
                  <div class="session-content">
                    <span class="last-message">{{ group.lastMessage?.content || '' }}</span>
                    <el-badge :value="group.unreadCount" :hidden="group.unreadCount === 0" />
                  </div>
                </div>
              </div>
              <el-empty v-if="myGroups.length === 0" description="暂无群聊" />
            </template>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="16" class="chat-col">
        <el-card shadow="never" class="chat-card" v-if="currentChatType !== 'none'">
          <template #header>
            <div class="chat-header">
              <el-avatar :size="36" :src="chatAvatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span class="chat-name">{{ chatName }}</span>
              <div class="header-right">
                <el-button 
                  v-if="currentChatType === 'group'" 
                  text 
                  @click="showGroupInfo = true"
                >
                  <el-icon><InfoFilled /></el-icon>
                </el-button>
              </div>
            </div>
          </template>
          
          <div class="chat-messages" ref="messagesContainer">
            <div v-for="msg in messages" :key="msg.id" class="message-item" :class="{ 'message-self': isMessageSelf(msg) }">
              <el-avatar :size="40" :src="getMsgAvatar(msg)">
                <el-icon><User /></el-icon>
              </el-avatar>
              <div class="message-content">
                <div v-if="currentChatType === 'group' && !isMessageSelf(msg)" class="sender-name">
                  {{ msg.fromUserProfile?.realName }}
                </div>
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

    <el-dialog v-model="showCreateGroup" title="创建群聊" width="500px">
      <el-form :model="createGroupForm" label-width="80px">
        <el-form-item label="群名称" required>
          <el-input v-model="createGroupForm.name" placeholder="请输入群名称" />
        </el-form-item>
        <el-form-item label="群描述">
          <el-input v-model="createGroupForm.description" type="textarea" :rows="2" placeholder="请输入群描述" />
        </el-form-item>
        <el-form-item label="选择成员">
          <el-select 
            v-model="createGroupForm.memberUserIds" 
            multiple 
            filterable 
            placeholder="搜索并选择成员"
            style="width: 100%"
          >
            <el-option
              v-for="user in nearbyUsers"
              :key="user.userId"
              :label="user.realName || user.username"
              :value="user.userId"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateGroup = false">取消</el-button>
        <el-button type="primary" :loading="creatingGroup" @click="handleCreateGroup">创建</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showGroupInfo" title="群信息" width="400px">
      <div v-if="currentGroup" class="group-info">
        <div class="group-base">
          <el-avatar :size="64" :src="currentGroup.avatar">
            <el-icon><UserFilled /></el-icon>
          </el-avatar>
          <div class="group-base-info">
            <h3>{{ currentGroup.name }}</h3>
            <p class="desc">{{ currentGroup.description || '暂无描述' }}</p>
            <p class="member-count">成员: {{ currentGroup.memberCount }}人</p>
          </div>
        </div>
        
        <el-divider />
        
        <div class="group-members-section">
          <div class="section-header">
            <span>群成员</span>
            <el-button 
              v-if="isGroupOwnerOrAdmin" 
              type="primary" 
              text 
              size="small"
              @click="showAddMember = true"
            >
              <el-icon><Plus /></el-icon>
              添加成员
            </el-button>
          </div>
          <div class="member-list">
            <div 
              v-for="member in groupMembers" 
              :key="member.userId"
              class="member-item"
            >
              <el-avatar :size="36" :src="member.userProfile?.avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <div class="member-info">
                <span class="member-name">
                  {{ member.userProfile?.realName }}
                  <el-tag v-if="member.role === 1" type="danger" size="small">群主</el-tag>
                  <el-tag v-else-if="member.role === 2" type="warning" size="small">管理员</el-tag>
                </span>
                <span class="member-join-time">加入于 {{ formatTime(member.joinedAt) }}</span>
              </div>
              <div class="member-actions" v-if="isGroupOwnerOrAdmin && member.userId !== myUserId">
                <el-dropdown>
                  <el-icon class="action-icon"><MoreFilled /></el-icon>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item @click="handleSetRole(member, member.role === 2 ? 3 : 2)">
                        {{ member.role === 2 ? '取消管理员' : '设为管理员' }}
                      </el-dropdown-item>
                      <el-dropdown-item @click="handleRemoveMember(member)" divided>
                        移除成员
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </div>
          </div>
        </div>
        
        <el-divider />
        
        <div class="group-actions" v-if="isGroupOwner">
          <el-button type="danger" text @click="handleDisbandGroup">解散群聊</el-button>
        </div>
        <div class="group-actions" v-else>
          <el-button type="danger" text @click="handleQuitGroup">退出群聊</el-button>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="showAddMember" title="添加成员" width="400px">
      <el-select 
        v-model="addMemberUserIds" 
        multiple 
        filterable 
        placeholder="搜索并选择成员"
        style="width: 100%"
      >
        <el-option
          v-for="user in nearbyUsers"
          :key="user.userId"
          :label="user.realName || user.username"
          :value="user.userId"
        />
      </el-select>
      <template #footer>
        <el-button @click="showAddMember = false">取消</el-button>
        <el-button type="primary" :loading="addingMember" @click="handleAddMember">添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { useUserStore } from '@/stores/user'
import { getChatSessions, getHistoryMessages, sendMessage, markAsRead } from '@/api/message'
import { 
  getMyGroups, 
  getGroupMembers, 
  getGroupDetail, 
  getGroupMessages, 
  sendGroupMessage, 
  markGroupMessagesAsRead,
  createGroup,
  addGroupMembers,
  removeGroupMember,
  setMemberRole,
  disbandGroup
} from '@/api/group'
import { findNearbyUsers } from '@/api/misc'

const userStore = useUserStore()

const activeTab = ref('private')
const privateSessions = ref([])
const myGroups = ref([])
const nearbyUsers = ref([])

const currentChatType = ref('none')
const currentPrivateSession = ref(null)
const currentGroup = ref(null)
const groupMembers = ref([])

const messages = ref([])
const inputMessage = ref('')
const loadingMessages = ref(false)
const messagesContainer = ref(null)

const showCreateGroup = ref(false)
const showGroupInfo = ref(false)
const showAddMember = ref(false)
const creatingGroup = ref(false)
const addingMember = ref(false)

const createGroupForm = reactive({
  name: '',
  description: '',
  memberUserIds: []
})

const addMemberUserIds = ref([])

const myUserId = computed(() => userStore.userInfo?.id)

const chatAvatar = computed(() => {
  if (currentChatType.value === 'private') {
    return currentPrivateSession.value?.targetUserProfile?.avatar
  } else if (currentChatType.value === 'group') {
    return currentGroup.value?.avatar
  }
  return ''
})

const chatName = computed(() => {
  if (currentChatType.value === 'private') {
    return currentPrivateSession.value?.targetUserProfile?.realName || '用户'
  } else if (currentChatType.value === 'group') {
    return currentGroup.value?.name
  }
  return ''
})

const isGroupOwner = computed(() => {
  return currentGroup.value?.ownerId === myUserId.value
})

const isGroupOwnerOrAdmin = computed(() => {
  if (!currentGroup.value || !currentGroup.value.myMemberInfo) return false
  return currentGroup.value.myMemberInfo.role <= 2
})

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

const isPrivateActive = (userId) => {
  return currentChatType.value === 'private' && 
         currentPrivateSession.value?.targetUserId === userId
}

const isGroupActive = (groupId) => {
  return currentChatType.value === 'group' && currentGroup.value?.id === groupId
}

const isMessageSelf = (msg) => {
  return msg.fromUserId === myUserId.value
}

const getMsgAvatar = (msg) => {
  return msg.fromUserProfile?.avatar
}

const fetchPrivateSessions = async () => {
  try {
    const res = await getChatSessions()
    privateSessions.value = res.data
  } catch (error) {
    console.error('获取私聊会话列表失败:', error)
  }
}

const fetchMyGroups = async () => {
  try {
    const res = await getMyGroups()
    myGroups.value = res.data
  } catch (error) {
    console.error('获取群组列表失败:', error)
  }
}

const fetchNearbyUsers = async () => {
  try {
    const res = await findNearbyUsers(0, 0, 100)
    nearbyUsers.value = res.data
  } catch (error) {
    console.error('获取附近用户失败:', error)
  }
}

const selectPrivateSession = async (session) => {
  currentChatType.value = 'private'
  currentPrivateSession.value = session
  currentGroup.value = null
  
  try {
    await markAsRead(session.targetUserId)
    session.unreadCount = 0
  } catch (error) {
    console.error('标记已读失败:', error)
  }
  
  await fetchPrivateMessages()
}

const selectGroup = async (group) => {
  currentChatType.value = 'group'
  currentGroup.value = group
  currentPrivateSession.value = null
  
  try {
    await markGroupMessagesAsRead(group.id)
    group.unreadCount = 0
    
    const detailRes = await getGroupDetail(group.id)
    currentGroup.value = detailRes.data
    
    const membersRes = await getGroupMembers(group.id)
    groupMembers.value = membersRes.data
  } catch (error) {
    console.error('获取群详情失败:', error)
  }
  
  await fetchGroupMessages()
}

const fetchPrivateMessages = async () => {
  if (!currentPrivateSession.value) return
  
  loadingMessages.value = true
  try {
    const res = await getHistoryMessages(currentPrivateSession.value.targetUserId, 1, 50)
    messages.value = res.data.records.reverse()
    await scrollToBottom()
  } catch (error) {
    console.error('获取私聊消息失败:', error)
  } finally {
    loadingMessages.value = false
  }
}

const fetchGroupMessages = async () => {
  if (!currentGroup.value) return
  
  loadingMessages.value = true
  try {
    const res = await getGroupMessages(currentGroup.value.id, 1, 50)
    messages.value = res.data.records.reverse()
    await scrollToBottom()
  } catch (error) {
    console.error('获取群消息失败:', error)
  } finally {
    loadingMessages.value = false
  }
}

const scrollToBottom = async () => {
  await nextTick()
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

const handleSend = async () => {
  if (!inputMessage.value.trim()) return
  
  try {
    if (currentChatType.value === 'private') {
      await sendMessage(currentPrivateSession.value.targetUserId, inputMessage.value)
    } else if (currentChatType.value === 'group') {
      await sendGroupMessage(currentGroup.value.id, inputMessage.value)
    }
    
    inputMessage.value = ''
    
    if (currentChatType.value === 'private') {
      await fetchPrivateMessages()
      await fetchPrivateSessions()
    } else {
      await fetchGroupMessages()
      await fetchMyGroups()
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error('发送失败')
  }
}

const handleCreateGroup = async () => {
  if (!createGroupForm.name.trim()) {
    ElMessage.warning('请输入群名称')
    return
  }
  
  creatingGroup.value = true
  try {
    await createGroup({
      name: createGroupForm.name,
      description: createGroupForm.description,
      memberUserIds: createGroupForm.memberUserIds
    })
    ElMessage.success('创建成功')
    showCreateGroup.value = false
    createGroupForm.name = ''
    createGroupForm.description = ''
    createGroupForm.memberUserIds = []
    await fetchMyGroups()
  } catch (error) {
    console.error('创建群聊失败:', error)
  } finally {
    creatingGroup.value = false
  }
}

const handleAddMember = async () => {
  if (addMemberUserIds.value.length === 0) {
    ElMessage.warning('请选择成员')
    return
  }
  
  addingMember.value = true
  try {
    await addGroupMembers(currentGroup.value.id, addMemberUserIds.value)
    ElMessage.success('添加成功')
    showAddMember.value = false
    addMemberUserIds.value = []
    
    const membersRes = await getGroupMembers(currentGroup.value.id)
    groupMembers.value = membersRes.data
    
    const detailRes = await getGroupDetail(currentGroup.value.id)
    currentGroup.value = detailRes.data
  } catch (error) {
    console.error('添加成员失败:', error)
  } finally {
    addingMember.value = false
  }
}

const handleRemoveMember = async (member) => {
  try {
    await ElMessageBox.confirm(`确定要移除 ${member.userProfile?.realName} 吗？`, '提示', {
      type: 'warning'
    })
    await removeGroupMember(currentGroup.value.id, member.userId)
    ElMessage.success('移除成功')
    
    const membersRes = await getGroupMembers(currentGroup.value.id)
    groupMembers.value = membersRes.data
    
    const detailRes = await getGroupDetail(currentGroup.value.id)
    currentGroup.value = detailRes.data
  } catch (error) {
    console.error('移除成员失败:', error)
  }
}

const handleSetRole = async (member, role) => {
  try {
    await setMemberRole(currentGroup.value.id, member.userId, role)
    ElMessage.success('设置成功')
    
    const membersRes = await getGroupMembers(currentGroup.value.id)
    groupMembers.value = membersRes.data
  } catch (error) {
    console.error('设置角色失败:', error)
  }
}

const handleDisbandGroup = async () => {
  try {
    await ElMessageBox.confirm('确定要解散此群聊吗？此操作不可恢复。', '警告', {
      type: 'warning'
    })
    await disbandGroup(currentGroup.value.id)
    ElMessage.success('解散成功')
    showGroupInfo.value = false
    currentChatType.value = 'none'
    currentGroup.value = null
    await fetchMyGroups()
  } catch (error) {
    console.error('解散群聊失败:', error)
  }
}

const handleQuitGroup = async () => {
  try {
    await ElMessageBox.confirm('确定要退出此群聊吗？', '提示', {
      type: 'warning'
    })
    await removeGroupMember(currentGroup.value.id, myUserId.value)
    ElMessage.success('退出成功')
    showGroupInfo.value = false
    currentChatType.value = 'none'
    currentGroup.value = null
    await fetchMyGroups()
  } catch (error) {
    console.error('退出群聊失败:', error)
  }
}

onMounted(() => {
  fetchPrivateSessions()
  fetchMyGroups()
  fetchNearbyUsers()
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

    .header-actions {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .session-tabs {
        :deep(.el-tabs__header) {
          margin-bottom: 0;
        }
      }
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
      justify-content: space-between;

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

          .sender-name {
            font-size: 12px;
            color: #909399;
            margin-bottom: 4px;
          }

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

.group-info {
  .group-base {
    display: flex;
    gap: 16px;

    .group-base-info {
      flex: 1;

      h3 {
        margin: 0 0 8px 0;
        font-size: 18px;
      }

      .desc {
        margin: 0 0 8px 0;
        color: #606266;
        font-size: 14px;
      }

      .member-count {
        margin: 0;
        color: #909399;
        font-size: 12px;
      }
    }
  }

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
    font-weight: bold;
  }

  .member-list {
    .member-item {
      display: flex;
      align-items: center;
      padding: 8px 0;
      border-bottom: 1px solid #f5f5f5;

      &:last-child {
        border-bottom: none;
      }

      .member-info {
        flex: 1;
        margin-left: 12px;

        .member-name {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 14px;
        }

        .member-join-time {
          font-size: 12px;
          color: #909399;
        }
      }

      .action-icon {
        cursor: pointer;
        color: #909399;
      }
    }
  }

  .group-actions {
    text-align: center;
  }
}
</style>
