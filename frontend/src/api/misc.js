import request from '@/utils/request'

export function submitAlumniVerification(data) {
  return request({
    url: '/alumni/verify',
    method: 'post',
    data
  })
}

export function getMyAlumniVerification() {
  return request({
    url: '/alumni/my-verification',
    method: 'get'
  })
}

export function getPendingAlumniList(page = 1, size = 10) {
  return request({
    url: '/alumni/pending',
    method: 'get',
    params: { page, size }
  })
}

export function approveAlumni(id) {
  return request({
    url: `/alumni/approve/${id}`,
    method: 'post'
  })
}

export function rejectAlumni(id, reason) {
  return request({
    url: `/alumni/reject/${id}`,
    method: 'post',
    data: reason
  })
}

export function submitEnterpriseVerification(data) {
  return request({
    url: '/enterprise/verify',
    method: 'post',
    data
  })
}

export function getMyEnterpriseVerification() {
  return request({
    url: '/enterprise/my-verification',
    method: 'get'
  })
}

export function getPendingEnterpriseList(page = 1, size = 10) {
  return request({
    url: '/enterprise/pending',
    method: 'get',
    params: { page, size }
  })
}

export function approveEnterprise(id) {
  return request({
    url: `/enterprise/approve/${id}`,
    method: 'post'
  })
}

export function rejectEnterprise(id, reason) {
  return request({
    url: `/enterprise/reject/${id}`,
    method: 'post',
    data: reason
  })
}

export function createDonation(amount, purpose, message, isAnonymous = 0) {
  return request({
    url: '/donation/create',
    method: 'post',
    params: { amount, purpose, message, isAnonymous }
  })
}

export function getMyDonations(page = 1, size = 10) {
  return request({
    url: '/donation/my',
    method: 'get',
    params: { page, size }
  })
}

export function getPublicDonations(page = 1, size = 10) {
  return request({
    url: '/donation/public',
    method: 'get',
    params: { page, size }
  })
}

export function confirmDonationPayment(id) {
  return request({
    url: `/donation/confirm/${id}`,
    method: 'post'
  })
}

export function updateLocation(data) {
  return request({
    url: '/location/update',
    method: 'post',
    params: data
  })
}

export function findNearbyUsers(longitude, latitude, radius = 50) {
  return request({
    url: '/location/nearby',
    method: 'get',
    params: { longitude, latitude, radius }
  })
}

export function findUsersByCity(city) {
  return request({
    url: `/location/city/${city}`,
    method: 'get'
  })
}
