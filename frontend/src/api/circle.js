import request from '@/utils/request'

export function getCircleList(category, keyword, page = 1, size = 10) {
  return request({
    url: '/circles/list',
    method: 'get',
    params: { category, keyword, page, size }
  })
}

export function getMyJoinedCircles(page = 1, size = 10) {
  return request({
    url: '/circles/my/joined',
    method: 'get',
    params: { page, size }
  })
}

export function getMyCreatedCircles(page = 1, size = 10) {
  return request({
    url: '/circles/my/created',
    method: 'get',
    params: { page, size }
  })
}

export function getCircleDetail(circleId) {
  return request({
    url: `/circles/${circleId}`,
    method: 'get'
  })
}

export function createCircle(data) {
  return request({
    url: '/circles/create',
    method: 'post',
    params: data
  })
}

export function updateCircle(circleId, data) {
  return request({
    url: `/circles/${circleId}`,
    method: 'put',
    params: data
  })
}

export function disbandCircle(circleId) {
  return request({
    url: `/circles/${circleId}/disband`,
    method: 'post'
  })
}

export function joinCircle(circleId, inviterId) {
  return request({
    url: `/circles/${circleId}/join`,
    method: 'post',
    params: { inviterId }
  })
}

export function leaveCircle(circleId) {
  return request({
    url: `/circles/${circleId}/leave`,
    method: 'post'
  })
}

export function approveJoinRequest(circleId, targetUserId, approve) {
  return request({
    url: `/circles/${circleId}/members/${targetUserId}/approve`,
    method: 'post',
    params: { approve }
  })
}

export function getCircleMembers(circleId, page = 1, size = 20) {
  return request({
    url: `/circles/${circleId}/members`,
    method: 'get',
    params: { page, size }
  })
}

export function setMemberRole(circleId, targetUserId, role) {
  return request({
    url: `/circles/${circleId}/members/${targetUserId}/role`,
    method: 'post',
    params: { role }
  })
}

export function removeMember(circleId, targetUserId) {
  return request({
    url: `/circles/${circleId}/members/${targetUserId}/remove`,
    method: 'post'
  })
}

export function getCircleTopics(circleId) {
  return request({
    url: `/circles/${circleId}/topics`,
    method: 'get'
  })
}

export function createTopic(circleId, data) {
  return request({
    url: `/circles/${circleId}/topics`,
    method: 'post',
    params: data
  })
}

export function updateTopic(circleId, topicId, data) {
  return request({
    url: `/circles/${circleId}/topics/${topicId}`,
    method: 'put',
    params: data
  })
}

export function deleteTopic(circleId, topicId) {
  return request({
    url: `/circles/${circleId}/topics/${topicId}`,
    method: 'delete'
  })
}

export function getCirclePosts(circleId, topicId, page = 1, size = 10, orderBy = 'createdAt') {
  return request({
    url: `/circles/${circleId}/posts`,
    method: 'get',
    params: { topicId, page, size, orderBy }
  })
}

export function getTopPosts(circleId) {
  return request({
    url: `/circles/${circleId}/posts/top`,
    method: 'get'
  })
}

export function getEssencePosts(circleId, page = 1, size = 10) {
  return request({
    url: `/circles/${circleId}/posts/essence`,
    method: 'get',
    params: { page, size }
  })
}

export function getPostDetail(postId) {
  return request({
    url: `/circles/posts/${postId}`,
    method: 'get'
  })
}

export function createPost(circleId, data) {
  return request({
    url: `/circles/${circleId}/posts`,
    method: 'post',
    params: data
  })
}

export function deletePost(postId) {
  return request({
    url: `/circles/posts/${postId}`,
    method: 'delete'
  })
}

export function toggleTopPost(circleId, postId) {
  return request({
    url: `/circles/${circleId}/posts/${postId}/toggle-top`,
    method: 'post'
  })
}

export function toggleEssencePost(circleId, postId) {
  return request({
    url: `/circles/${circleId}/posts/${postId}/toggle-essence`,
    method: 'post'
  })
}

export function toggleLikePost(postId) {
  return request({
    url: `/circles/posts/${postId}/like`,
    method: 'post'
  })
}

export function getPostComments(postId, page = 1, size = 10) {
  return request({
    url: `/circles/posts/${postId}/comments`,
    method: 'get',
    params: { page, size }
  })
}

export function createComment(postId, content, parentId, replyUserId) {
  return request({
    url: `/circles/posts/${postId}/comments`,
    method: 'post',
    params: { content, parentId, replyUserId }
  })
}

export function deleteComment(commentId) {
  return request({
    url: `/circles/comments/${commentId}`,
    method: 'delete'
  })
}

export function getCircleResources(circleId, topicId, page = 1, size = 10) {
  return request({
    url: `/circles/${circleId}/resources`,
    method: 'get',
    params: { topicId, page, size }
  })
}

export function uploadResource(circleId, data) {
  return request({
    url: `/circles/${circleId}/resources`,
    method: 'post',
    params: data
  })
}

export function deleteResource(resourceId) {
  return request({
    url: `/circles/resources/${resourceId}`,
    method: 'delete'
  })
}

export function downloadResource(resourceId) {
  return request({
    url: `/circles/resources/${resourceId}/download`,
    method: 'post'
  })
}
