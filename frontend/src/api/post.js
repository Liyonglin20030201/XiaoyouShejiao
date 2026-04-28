import request from '@/utils/request'

export function getFeed(page = 1, size = 10) {
  return request({
    url: '/posts/feed',
    method: 'get',
    params: { page, size }
  })
}

export function getUserPosts(userId, page = 1, size = 10) {
  return request({
    url: `/posts/user/${userId}`,
    method: 'get',
    params: { page, size }
  })
}

export function getPostDetail(id) {
  return request({
    url: `/posts/${id}`,
    method: 'get'
  })
}

export function createPost(data) {
  return request({
    url: '/posts',
    method: 'post',
    data
  })
}

export function deletePost(id) {
  return request({
    url: `/posts/${id}`,
    method: 'delete'
  })
}

export function toggleLike(postId) {
  return request({
    url: `/posts/${postId}/like`,
    method: 'post'
  })
}

export function getComments(postId, page = 1, size = 10) {
  return request({
    url: `/posts/${postId}/comments`,
    method: 'get',
    params: { page, size }
  })
}

export function addComment(postId, data) {
  return request({
    url: `/posts/${postId}/comments`,
    method: 'post',
    params: data.params,
    data: data.content
  })
}

export function deleteComment(id) {
  return request({
    url: `/posts/comments/${id}`,
    method: 'delete'
  })
}
