import request from '@/utils/request'

export function getMyPoints() {
  return request({
    url: '/points/my',
    method: 'get'
  })
}

export function signIn() {
  return request({
    url: '/points/sign',
    method: 'post'
  })
}

export function checkTodaySigned() {
  return request({
    url: '/points/sign/check',
    method: 'get'
  })
}

export function getSignCalendar(year, month) {
  return request({
    url: '/points/sign/calendar',
    method: 'get',
    params: { year, month }
  })
}

export function getTransactionList(type, page = 1, size = 10) {
  return request({
    url: '/points/transactions',
    method: 'get',
    params: { type, page, size }
  })
}

export function getAllMedals() {
  return request({
    url: '/points/medals/all',
    method: 'get'
  })
}

export function getMyMedals() {
  return request({
    url: '/points/medals/my',
    method: 'get'
  })
}

export function getMyMedalsPage(page = 1, size = 10) {
  return request({
    url: '/points/medals/my/page',
    method: 'get',
    params: { page, size }
  })
}

export function getDisplayedMedals(userId) {
  return request({
    url: '/points/medals/displayed',
    method: 'get',
    params: { userId }
  })
}

export function toggleMedalDisplay(userMedalId, display) {
  return request({
    url: `/points/medals/${userMedalId}/display`,
    method: 'post',
    params: { display }
  })
}

export function initDefaultMedals() {
  return request({
    url: '/points/medals/init',
    method: 'post'
  })
}

export function getPointsStats() {
  return request({
    url: '/points/stats',
    method: 'get'
  })
}

export function getGoodsList(category, page = 1, size = 10) {
  return request({
    url: '/points/goods',
    method: 'get',
    params: { category, page, size }
  })
}

export function getGoodsDetail(goodsId) {
  return request({
    url: `/points/goods/${goodsId}`,
    method: 'get'
  })
}

export function exchangeGoods(goodsId) {
  return request({
    url: `/points/goods/${goodsId}/exchange`,
    method: 'post'
  })
}

export function getExchangeRecords(page = 1, size = 10) {
  return request({
    url: '/points/exchanges',
    method: 'get',
    params: { page, size }
  })
}
