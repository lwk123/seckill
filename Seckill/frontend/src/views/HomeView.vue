<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { productApi } from '@/api/product'

interface Product {
  id: number
  name: string
  price: number
  originalPrice?: number
  imageUrl?: string
  stock: number
}

const router = useRouter()
const authStore = useAuthStore()
const products = ref<Product[]>([])
const loading = ref(true)

const logout = () => {
  authStore.logout()
  router.push('/login')
}

const goToProducts = () => {
  router.push('/products')
}

const goToOrders = () => {
  router.push('/orders')
}

const fetchProducts = async () => {
  try {
    const response = await productApi.getActiveProducts()
    products.value = response.data.slice(0, 4) // 只显示4个商品
  } catch (error) {
    console.error('获取商品失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchProducts()
})
</script>

<template>
  <div class="home-container">
    <el-container>
      <el-header class="header">
        <div class="header-content">
          <h1>极速秒杀</h1>
          <div class="header-actions">
            <el-button type="primary" @click="goToProducts">查看全部商品</el-button>
            <el-button @click="goToOrders">我的订单</el-button>
            <el-button type="danger" @click="logout">退出登录</el-button>
          </div>
        </div>
      </el-header>

      <el-main>
        <div class="welcome-section">
          <h2>欢迎回来, {{ authStore.user?.username }}!</h2>
          <p>发现最新秒杀商品，享受极致购物体验</p>
        </div>

        <div class="featured-products">
          <h3>热门秒杀商品</h3>
          <div v-loading="loading" class="products-grid">
            <el-card
              v-for="product in products"
              :key="product.id"
              class="product-card"
              shadow="hover"
            >
              <div class="product-image">
                <img v-if="product.imageUrl" :src="product.imageUrl" :alt="product.name">
                <div v-else class="image-placeholder">暂无图片</div>
              </div>
              <div class="product-info">
                <h4>{{ product.name }}</h4>
                <div class="price-section">
                  <span class="current-price">¥{{ product.price }}</span>
                  <span v-if="product.originalPrice" class="original-price">
                    ¥{{ product.originalPrice }}
                  </span>
                </div>
                <div class="stock-info">库存: {{ product.stock }}</div>
                <el-button type="primary" size="small" @click="router.push(`/products/${product.id}`)">
                  立即抢购
                </el-button>
              </div>
            </el-card>
          </div>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<style scoped>
.home-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.header-content h1 {
  margin: 0;
  font-size: 24px;
}

.welcome-section {
  text-align: center;
  margin-bottom: 40px;
  padding: 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.welcome-section h2 {
  color: #333;
  margin-bottom: 10px;
}

.welcome-section p {
  color: #666;
  margin: 0;
}

.featured-products {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.featured-products h3 {
  margin-bottom: 20px;
  color: #333;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
}

.product-card {
  transition: transform 0.3s ease;
}

.product-card:hover {
  transform: translateY(-2px);
}

.product-image {
  height: 200px;
  overflow: hidden;
  border-radius: 4px;
}

.product-image img {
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
}

.product-info {
  padding: 15px 0 0;
}

.product-info h4 {
  margin: 0 0 10px;
  color: #333;
}

.price-section {
  margin-bottom: 10px;
}

.current-price {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}

.original-price {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
  margin-left: 8px;
}

.stock-info {
  font-size: 12px;
  color: #666;
  margin-bottom: 15px;
}
</style>