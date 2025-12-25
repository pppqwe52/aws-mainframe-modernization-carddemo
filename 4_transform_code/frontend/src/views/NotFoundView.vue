<template>
  <div class="not-found-container">
    <el-result
      icon="error"
      title="404"
      sub-title="抱歉，您訪問的頁面不存在"
    >
      <template #extra>
        <el-button type="primary" @click="goHome">
          返回首頁
        </el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/useAuthStore';

/**
 * NotFoundView Component
 * 
 * 404 error page for non-existent routes
 */

const router = useRouter();
const authStore = useAuthStore();

/**
 * Navigate to home page
 */
function goHome() {
  if (authStore.isAuthenticated) {
    router.push('/dashboard');
  } else {
    router.push('/login');
  }
}
</script>

<style scoped>
.not-found-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background-color: #f5f7fa;
}
</style>
