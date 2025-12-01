import request from '@/utils/request'

/**
 * 计算充值手续费
 */
export function calculateRechargeFee(fundTypeId, amount) {
  return request({
    url: '/admin/fund/fee/calculate-recharge',
    method: 'post',
    data: { fundTypeId, amount }
  })
}

/**
 * 计算提现手续费
 */
export function calculateWithdrawFee(fundTypeId, amount) {
  return request({
    url: '/admin/fund/fee/calculate-withdraw',
    method: 'post',
    data: { fundTypeId, amount }
  })
}

/**
 * 计算划转手续费
 */
export function calculateTransferFee(fundTypeId, amount) {
  return request({
    url: '/admin/fund/fee/calculate-transfer',
    method: 'post',
    data: { fundTypeId, amount }
  })
}

