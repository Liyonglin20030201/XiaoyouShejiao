import request from '@/utils/request'

export function searchUsers(keyword, page = 1, size = 10) {
  return request({
    url: '/search/users',
    method: 'get',
    params: { keyword, page, size }
  })
}

export function searchPosts(keyword, page = 1, size = 10) {
  return request({
    url: '/search/posts',
    method: 'get',
    params: { keyword, page, size }
  })
}

export function searchAll(keyword, page = 1, size = 10) {
  return request({
    url: '/search/all',
    method: 'get',
    params: { keyword, page, size }
  })
}

export function reindexUsers() {
  return request({
    url: '/search/reindex/users',
    method: 'post'
  })
}

export function reindexPosts() {
  return request({
    url: '/search/reindex/posts',
    method: 'post'
  })
}
