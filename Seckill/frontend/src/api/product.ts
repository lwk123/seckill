import api from './auth'

export const productApi = {
  // 获取所有商品
  getProducts: () => api.get('/products'),
  
  // 获取活跃商品
  getActiveProducts: () => api.get('/products/active'),
  
  // 获取商品详情
  getProductById: (id: number) => api.get(`/products/${id}`),
  
  // 获取秒杀商品
  getSeckillProducts: () => api.get('/products/seckill/active'),
  
  // 获取秒杀商品详情
  getSeckillProductById: (id: number) => api.get(`/products/seckill/${id}`),
  
  // 秒杀请求
  seckill: (seckillId: number) => api.post(`/products/seckill/${seckillId}`)
}