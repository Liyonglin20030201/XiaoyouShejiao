import request from '@/utils/request'

export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

export function getCurrentUser() {
  return request({
    url: '/auth/current',
    method: 'get'
  })
}

export function getMyProfile() {
  return request({
    url: '/profile/my',
    method: 'get'
  })
}

export function updateProfile(data) {
  return request({
    url: '/profile/my',
    method: 'put',
    data
  })
}

export function getProfile(userId) {
  return request({
    url: `/profile/${userId}`,
    method: 'get'
  })
}

export function getMyPrivacy() {
  return request({
    url: '/profile/privacy',
    method: 'get'
  })
}

export function updatePrivacy(data) {
  return request({
    url: '/profile/privacy',
    method: 'put',
    data
  })
}
