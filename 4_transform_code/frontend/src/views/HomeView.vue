<template>
  <div class="home-view">
    <el-container>
      <el-main>
        <div class="welcome-section">
          <h1>Welcome to CardDemo</h1>
          <p>Credit Card Management System</p>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
// Home view component
</script>

<style scoped>
.home-view {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.welcome-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 80vh;
  color: white;
  text-align: center;
}

.welcome-section h1 {
  font-size: 3rem;
  margin-bottom: 1rem;
}

.welcome-section p {
  font-size: 1.5rem;
  opacity: 0.9;
}
</style>
