import request from '@/utils/request'

export function getJobList(page = 1, size = 10, keyword = '', location = '') {
  return request({
    url: '/jobs',
    method: 'get',
    params: { page, size, keyword, location }
  })
}

export function getJobDetail(id) {
  return request({
    url: `/jobs/${id}`,
    method: 'get'
  })
}

export function createJobPost(data) {
  return request({
    url: '/jobs',
    method: 'post',
    data
  })
}

export function updateJobPost(data) {
  return request({
    url: '/jobs',
    method: 'put',
    data
  })
}

export function deleteJobPost(id) {
  return request({
    url: `/jobs/${id}`,
    method: 'delete'
  })
}
