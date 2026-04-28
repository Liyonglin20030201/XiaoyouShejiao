import request from '@/utils/request'

export function createGroup(data) {
  return request({
    url: '/groups/create',
    method: 'post',
    params: data
  })
}

export function disbandGroup(groupId) {
  return request({
    url: `/groups/${groupId}/disband`,
    method: 'post'
  })
}

export function updateGroupInfo(groupId, data) {
  return request({
    url: `/groups/${groupId}`,
    method: 'put',
    params: data
  })
}

export function addGroupMembers(groupId, userIds) {
  return request({
    url: `/groups/${groupId}/members/add`,
    method: 'post',
    data: userIds
  })
}

export function removeGroupMember(groupId, userId) {
  return request({
    url: `/groups/${groupId}/members/remove`,
    method: 'post',
    params: { userId }
  })
}

export function setMemberRole(groupId, userId, role) {
  return request({
    url: `/groups/${groupId}/members/role`,
    method: 'post',
    params: { userId, role }
  })
}

export function muteMember(groupId, userId, minutes) {
  return request({
    url: `/groups/${groupId}/members/mute`,
    method: 'post',
    params: { userId, minutes }
  })
}

export function unmuteMember(groupId, userId) {
  return request({
    url: `/groups/${groupId}/members/unmute`,
    method: 'post',
    params: { userId }
  })
}

export function getMyGroups() {
  return request({
    url: '/groups/my',
    method: 'get'
  })
}

export function getGroupMembers(groupId) {
  return request({
    url: `/groups/${groupId}/members`,
    method: 'get'
  })
}

export function getGroupDetail(groupId) {
  return request({
    url: `/groups/${groupId}`,
    method: 'get'
  })
}

export function sendGroupMessage(groupId, content, msgType = 1) {
  return request({
    url: `/groups/${groupId}/messages/send`,
    method: 'post',
    params: { content, msgType }
  })
}

export function getGroupMessages(groupId, page = 1, size = 20) {
  return request({
    url: `/groups/${groupId}/messages`,
    method: 'get',
    params: { page, size }
  })
}

export function markGroupMessagesAsRead(groupId) {
  return request({
    url: `/groups/${groupId}/messages/read`,
    method: 'post'
  })
}

export function getTotalGroupUnreadCount() {
  return request({
    url: '/groups/unread-count',
    method: 'get'
  })
}
