<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { productApi } from '@/api/product'
import { useAuthStore } from '@/stores/auth'

interface Product {
  id: number
  name: string
  price: number
  originalPrice?: number
  imageUrl?: string
  stock: number
  description?: string
  isSeckill: boolean
  seckillPrice?: number
  seckillStock?: number
  startTime?: string
  endTime?: string
}

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const product = ref<Product | null>(null)
const loading = ref(true)
const seckilling = ref(false)
const countdown = ref('')
const isSeckillActive = ref(false)

const fetchProduct = async () => {
  try {
    const productId = parseInt(route.params.id as string)
    const response = await productApi.getProductById(productId)
    product.value = response.data
    checkSeckillStatus()
  } catch (error) {
    console.error('获取商品详情失败:', error)
  } finally {
    loading.value = false
  }
}

const checkSeckillStatus = () => {
  if (product.value?.isSeckill && product.value.startTime && product.value.endTime) {
    const now = new Date()
    const startTime = new Date(product.value.startTime)
    const endTime = new Date(product.value.endTime)
    
    isSeckillActive.value = now >= startTime && now <= endTime
    
    // 更新倒计时
    updateCountdown()
    setInterval(updateCountdown, 1000)
  }
}

const updateCountdown = () => {
  if (!product.value?.startTime) return
  
  const now = new Date()
  const startTime = new Date(product.value.startTime)
  const diff = startTime.getTime() - now.getTime()
  
  if (diff <= 0) {
    countdown.value = '秒杀已开始'
    isSeckillActive.value = true
    return
  }
  
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60))
  const seconds = Math.floor((diff % (1000 * 60)) / 1000)
  
  countdown.value = `${hours}小时${minutes}分${seconds}秒`
}

const handleSeckill = async () => {
  if (!product.value) return
  
  seckilling.value = true
  try {
    const response = await productApi.seckill(product.value.id)
    if (response.data.success) {
      ElMessage.success('秒杀成功！请前往订单页面支付')
      router.push('/orders')
    } else {
      ElMessage.error('秒杀失败：' + response.data.message)
    }
  } catch (error: any) {
    ElMessage.error('秒杀失败：' + (error.response?.data || '网络错误'))
  } finally {
    seckilling.value = false
  }
}

onMounted(() => {
  fetchProduct()
})
</script>

<template>
  <div class="product-detail-container">
    <el-container>
      <el-header class="detail-header">
        <div class="header-content">
          <el-button icon="ArrowLeft" @click="router.go(-1)">返回</el-button>
          <h2>商品详情</h2>
        </div>
      </el-header>

      <el-main>
        <div v-loading="loading" class="product-detail">
          <div v-if="!product" class="empty-state">
            <el-empty description="商品不存在" />
          </div>
          
          <div v-else class="product-content">
            <div class="product-image-section">
              <div class="main-image">
                <img v-if="product.imageUrl" :src="product.imageUrl" :alt="product.name">
                <div v-else class="image-placeholder">暂无图片</div>
              </div>
            </div>
            
            <div class="product-info-section">
              <h1 class="product-title">{{ product.name }}</h1>
              <p v-if="product.description" class="product-description">
                {{ product.description }}
              </p>
              
              <div class="price-section">
                <div v-if="product.isSeckill" class="seckill-price">
                  <span class="label">秒杀价:</span>
                  <span class="price">¥{{ product.seckillPrice || product.price }}</span>
                </div>
                <div class="original-price">
                  <span class="label">原价:</span>
                  <span class="price">¥{{ product.originalPrice || product.price }}</span>
                </div>
              </div>
              
              <div class="stock-info">
                <span>库存: {{ product.stock }}</span>
                <span v-if="product.isSeckill">秒杀库存: {{ product.seckillStock }}</span>
              </div>
              
              <div v-if="product.isSeckill" class="seckill-info">
                <div class="countdown" v-if="!isSeckillActive">
                  距离秒杀开始: {{ countdown }}
                </div>
                <div v-else class="seckill-active">
                  秒杀进行中！
                </div>
                <div class="time-range">
                  活动时间: {{ product.startTime }} - {{ product.endTime }}
                </div>
              </div>
              
              <div class="action-buttons">
                <el-button
                  v-if="product.isSeckill && isSeckillActive"
                  type="danger"
                  size="large"
                  :loading="seckilling"
                  :disabled="!product.seckillStock || product.seckillStock <= 0"
                  @click="handleSeckill"
                >
                  {{ product.seckillStock && product.seckillStock > 0 ? '立即秒杀' : '已售罄' }}
                </el-button>
                
                <el-button
                  v-else
                  type="primary"
                  size="large"
                  :disabled="product.stock <= 0"
                >
                  {{ product.stock > 0 ? '立即购买' : '已售罄' }}
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<style scoped>
.product-detail-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.detail-header {
  background: white;
  border-bottom: 1px solid #e6e8eb;
}

.header-content {
  display: flex;
  align-items: center;
  height: 100%;
  gap: 20px;
}

.header-content h2 {
  margin: 0;
  color: #333;
}

.product-detail {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.product-content {
  display: grid;
  grid-template-columns: 400px 1fr;
  gap: 40px;
}

.product-image-section {
  .main-image {
    height: 400px;
    border-radius: 8px;
    overflow: hidden;
  }
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  
  .image-placeholder {
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f0f2f5;
    color: #999;
    border-radius: 8px;
  }
}

.product-info-section {
  .product-title {
    font-size: 24px;
    margin: 0 0 15px;
    color: #333;
  }
  
  .product-description {
    color: #666;
    line-height: 1.6;
    margin-bottom: 20px;
  }
}

.price-section {
  margin-bottom: 20px;
  
  .seckill-price {
    margin-bottom: 10px;
    
    .label {
      color: #666;
      margin-right: 8px;
    }
    
    .price {
      font-size: 24px;
      font-weight: bold;
      color: #f56c6c;
    }
  }
  
  .original-price {
    .label {
      color: #666;
      margin-right: 8px;
    }
    
    .price {
      font-size: 16px;
      color: #999;
      text-decoration: line-through;
    }
  }
}

.stock-info {
  margin-bottom: 20px;
  color: #666;
  
  span {
    margin-right: 15px;
  }
}

.seckill-info {
  margin-bottom: 30px;
  padding: 15px;
  background: #fff8e6;
  border-radius: 6px;
  border: 1px solid #ffd591;
  
  .countdown {
    color: #f56c6c;
    font-weight: bold;
    margin-bottom: 5px;
  }
  
  .seckill-active {
    color: #52c41a;
    font-weight: bold;
    margin-bottom: 5px;
  }
  
  .time-range {
    color: #666;
    font-size: 14px;
  }
}

.action-buttons {
  margin-top: 30px;
}

.empty-state {
  text-align: center;
  padding: 60px 0;
}
</style>