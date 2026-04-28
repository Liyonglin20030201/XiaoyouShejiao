import request from '@/utils/request'

export function getActivityList(page = 1, size = 10, status = null) {
  return request({
    url: '/activities',
    method: 'get',
    params: { page, size, status }
  })
}

export function getActivityDetail(id) {
  return request({
    url: `/activities/${id}`,
    method: 'get'
  })
}

export function createActivity(data) {
  return request({
    url: '/activities',
    method: 'post',
    data
  })
}

export function updateActivity(data) {
  return request({
    url: '/activities',
    method: 'put',
    data
  })
}

export function deleteActivity(id) {
  return request({
    url: `/activities/${id}`,
    method: 'delete'
  })
}

export function registerActivity(activityId, data) {
  return request({
    url: `/activities/${activityId}/register`,
    method: 'post',
    params: data
  })
}

export function cancelRegistration(activityId) {
  return request({
    url: `/activities/${activityId}/cancel`,
    method: 'post'
  })
}
