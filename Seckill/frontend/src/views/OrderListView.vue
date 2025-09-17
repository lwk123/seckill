<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { orderApi } from '@/api/order'

interface Order {
  id: number
  userId: number
  productId: number
  productName: string
  orderPrice: number
  quantity: number
  status: number
  createTime: string
  payTime?: string
}

const orders = ref<Order[]>([])
const loading = ref(true)
const statusFilter = ref<number | null>(null)

const statusMap = {
  1: '待支付',
  2: '已支付',
  3: '已取消',
  4: '已完成'
}

const fetchOrders = async () => {
  try {
    const response = await orderApi.getOrders()
    orders.value = response.data
  } catch (error) {
    console.error('获取订单失败:', error)
  } finally {
    loading.value = false
  }
}

const filteredOrders = computed(() => {
  if (statusFilter.value === null) {
    return orders.value
  }
  return orders.value.filter(order => order.status === statusFilter.value)
})

const handlePay = async (orderId: number) => {
  try {
    await orderApi.payOrder(orderId)
    ElMessage.success('支付成功')
    fetchOrders() // 刷新订单列表
  } catch (error) {
    ElMessage.error('支付失败')
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<template>
  <div class="order-list-container">
    <el-container>
      <el-header class="list-header">
        <div class="header-content">
          <h2>我的订单</h2>
          <div class="filter-section">
            <el-select v-model="statusFilter" placeholder="筛选状态" clearable>
              <el-option label="全部" :value="null" />
              <el-option label="待支付" :value="1" />
              <el-option label="已支付" :value="2" />
              <el-option label="已取消" :value="3" />
              <el-option label="已完成" :value="4" />
            </el-select>
          </div>
        </div>
      </el-header>

      <el-main>
        <div v-loading="loading" class="orders-container">
          <div v-if="filteredOrders.length === 0 && !loading" class="empty-state">
            <el-empty description="暂无订单" />
          </div>
          
          <div v-else class="orders-list">
            <el-card
              v-for="order in filteredOrders"
              :key="order.id"
              class="order-card"
              shadow="hover"
            >
              <div class="order-header">
                <span class="order-id">订单号: {{ order.id }}</span>
                <span class="order-status" :class="`status-${order.status}`">
                  {{ statusMap[order.status as keyof typeof statusMap] }}
                </span>
              </div>
              
              <div class="order-content">
                <div class="product-info">
                  <h3>{{ order.productName }}</h3>
                  <p>数量: {{ order.quantity }}</p>
                </div>
                
                <div class="price-info">
                  <span class="total-price">¥{{ order.orderPrice }}</span>
                </div>
              </div>
              
              <div class="order-footer">
                <div class="order-time">
                  下单时间: {{ order.createTime }}
                  <span v-if="order.payTime">| 支付时间: {{ order.payTime }}</span>
                </div>
                
                <div class="order-actions">
                  <el-button
                    v-if="order.status === 1"
                    type="primary"
                    size="small"
                    @click="handlePay(order.id)"
                  >
                    立即支付
                  </el-button>
                  <el-button
                    v-if="order.status === 1"
                    type="danger"
                    size="small"
                  >
                    取消订单
                  </el-button>
                  <el-button
                    v-if="order.status === 2"
                    type="success"
                    size="small"
                  >
                    查看详情
                  </el-button>
                </div>
              </div>
            </el-card>
          </div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<style scoped>
.order-list-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.list-header {
  background: white;
  border-bottom: 1px solid #e6e8eb;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.header-content h2 {
  margin: 0;
  color: #333;
}

.orders-container {
  padding: 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-card {
  transition: transform 0.3s ease;
}

.order-card:hover {
  transform: translateY(-1px);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}

.order-id {
  color: #666;
  font-size: 14px;
}

.order-status {
  font-weight: bold;
  
  &.status-1 { color: #e6a23c; } /* 待支付 */
  &.status-2 { color: #67c23a; } /* 已支付 */
  &.status-3 { color: #f56c6c; } /* 已取消 */
  &.status-4 { color: #909399; } /* 已完成 */
}

.order-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.product-info {
  h3 {
    margin: 0 0 5px;
    color: #333;
  }
  
  p {
    margin: 0;
    color: #666;
    font-size: 14px;
  }
}

.price-info {
  .total-price {
    font-size: 18px;
    font-weight: bold;
    color: #f56c6c;
  }
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
}

.order-time {
  color: #999;
  font-size: 12px;
}

.order-actions {
  display: flex;
  gap: 8px;
}

.empty-state {
  text-align: center;
  padding: 60px 0;
}
</style>