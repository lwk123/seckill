import api from './auth'

export const orderApi = {
  // 获取用户订单
  getOrders: () => api.get('/orders'),
  
  // 根据状态获取订单
  getOrdersByStatus: (status: number) => api.get(`/orders/status/${status}`),
  
  // 获取订单详情
  getOrderById: (id: number) => api.get(`/orders/${id}`),
  
  // 获取用户秒杀订单
  getSeckillOrders: () => api.get('/orders/seckill'),
  
  // 支付订单
  payOrder: (orderId: number) => api.post(`/orders/${orderId}/pay`)
}