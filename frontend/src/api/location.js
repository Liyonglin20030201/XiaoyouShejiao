import request from '@/utils/request'

export function updateLocation(data) {
  return request({
    url: '/location/update',
    method: 'post',
    data
  })
}

export function getMyLocation() {
  return request({
    url: '/location/my',
    method: 'get'
  })
}

export function getNearbyAlumni(longitude, latitude, radius = 50, limit = 100) {
  return request({
    url: '/location/nearby',
    method: 'get',
    params: { longitude, latitude, radius, limit }
  })
}

export function getNearbyAlumniByCity(city, limit = 100) {
  return request({
    url: '/location/city',
    method: 'get',
    params: { city, limit }
  })
}
