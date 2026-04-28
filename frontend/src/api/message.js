import request from '@/utils/request'

export function getChatSessions() {
  return request({
    url: '/messages/sessions',
    method: 'get'
  })
}

export function getHistoryMessages(targetUserId, page = 1, size = 20) {
  return request({
    url: `/messages/history/${targetUserId}`,
    method: 'get',
    params: { page, size }
  })
}

export function sendMessage(toUserId, content, msgType = 1) {
  return request({
    url: '/messages/send',
    method: 'post',
    params: { toUserId, content, msgType }
  })
}

export function markAsRead(targetUserId) {
  return request({
    url: `/messages/read/${targetUserId}`,
    method: 'post'
  })
}

export function getUnreadCount() {
  return request({
    url: '/messages/unread-count',
    method: 'get'
  })
}
