<script setup lang="ts">
import { defineAsyncComponent, Suspense } from 'vue'
import { RouterView } from 'vue-router'
import LoadingSpinner from '@/components/LoadingSpinner.vue'
</script>

<template>
  <div id="app">
    <Suspense>
      <template #default>
        <RouterView v-slot="{ Component }">
          <component :is="Component" />
        </RouterView>
      </template>
      <template #fallback>
        <LoadingSpinner />
      </template>
    </Suspense>
  </div>
</template>

<style scoped>
#app {
  min-height: 100vh;
  background-color: #f5f7fa;
  font-display: swap;
}
</style>