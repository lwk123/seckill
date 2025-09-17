<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { productApi } from '@/api/product'

interface Product {
  id: number
  name: string
  price: number
  originalPrice?: number
  imageUrl?: string
  stock: number
  description?: string
}

const products = ref<Product[]>([])
const loading = ref(true)
const searchQuery = ref('')

const fetchProducts = async () => {
  try {
    const response = await productApi.getProducts()
    products.value = response.data
  } catch (error) {
    console.error('获取商品失败:', error)
  } finally {
    loading.value = false
  }
}

const filteredProducts = computed(() => {
  if (!searchQuery.value) {
    return products.value
  }
  return products.value.filter(product =>
    product.name.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
    product.description?.toLowerCase().includes(searchQuery.value.toLowerCase())
  )
})

onMounted(() => {
  fetchProducts()
})
</script>

<template>
  <div class="product-list-container">
    <el-container>
      <el-header class="list-header">
        <div class="header-content">
          <h2>商品列表</h2>
          <el-input
            v-model="searchQuery"
            placeholder="搜索商品..."
            prefix-icon="Search"
            style="width: 300px"
          />
        </div>
      </el-header>

      <el-main>
        <div v-loading="loading" class="products-container">
          <div v-if="filteredProducts.length === 0 && !loading" class="empty-state">
            <el-empty description="暂无商品" />
          </div>
          
          <div v-else class="products-grid">
            <el-card
              v-for="product in filteredProducts"
              :key="product.id"
              class="product-card"
              shadow="hover"
            >
              <div class="product-image">
                <img v-if="product.imageUrl" :src="product.imageUrl" :alt="product.name">
                <div v-else class="image-placeholder">暂无图片</div>
              </div>
              
              <div class="product-content">
                <h3 class="product-name">{{ product.name }}</h3>
                <p v-if="product.description" class="product-desc">
                  {{ product.description }}
                </p>
                
                <div class="price-section">
                  <span class="current-price">¥{{ product.price }}</span>
                  <span v-if="product.originalPrice" class="original-price">
                    ¥{{ product.originalPrice }}
                  </span>
                </div>
                
                <div class="product-meta">
                  <span class="stock">库存: {{ product.stock }}</span>
                </div>
                
                <div class="product-actions">
                  <el-button type="primary" @click="$router.push(`/products/${product.id}`)">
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
.product-list-container {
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

.products-container {
  padding: 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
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
  border-radius: 4px 4px 0 0;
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

.product-content {
  padding: 15px;
}

.product-name {
  margin: 0 0 10px;
  font-size: 16px;
  color: #333;
}

.product-desc {
  margin: 0 0 15px;
  color: #666;
  font-size: 14px;
  line-height: 1.4;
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

.product-meta {
  margin-bottom: 15px;
}

.stock {
  font-size: 12px;
  color: #666;
}

.product-actions {
  display: flex;
  justify-content: center;
}

.empty-state {
  text-align: center;
  padding: 60px 0;
}
</style>