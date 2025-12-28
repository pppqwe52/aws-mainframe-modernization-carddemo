<template>
  <el-container class="app-layout">
    <!-- Mobile Menu Button -->
    <div v-if="isMobile" class="mobile-menu-button">
      <el-button
        :icon="Menu"
        circle
        size="large"
        @click="toggleMobileMenu"
      />
    </div>

    <!-- Sidebar Navigation -->
    <el-aside
      v-show="!isMobile || showMobileMenu"
      :width="isCollapse ? '64px' : '200px'"
      :class="['app-sidebar', { 'mobile-sidebar': isMobile, 'mobile-sidebar-open': showMobileMenu }]"
    >
      <div class="sidebar-header">
        <h2 v-if="!isCollapse" class="app-title">CardDemo</h2>
        <el-icon v-else class="app-icon" :size="24">
          <CreditCard />
        </el-icon>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :router="true"
        class="sidebar-menu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        @select="handleMenuSelect"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <template #title>儀表板</template>
        </el-menu-item>

        <el-menu-item index="/accounts">
          <el-icon><Wallet /></el-icon>
          <template #title>帳戶管理</template>
        </el-menu-item>

        <el-menu-item index="/transactions">
          <el-icon><DocumentCopy /></el-icon>
          <template #title>交易記錄</template>
        </el-menu-item>

        <el-menu-item index="/cards">
          <el-icon><CreditCard /></el-icon>
          <template #title>信用卡管理</template>
        </el-menu-item>

        <el-menu-item v-if="authStore.isAdmin" index="/admin">
          <el-icon><Setting /></el-icon>
          <template #title>系統管理</template>
        </el-menu-item>
      </el-menu>

      <div v-if="!isMobile" class="sidebar-footer">
        <el-button
          :icon="isCollapse ? Expand : Fold"
          circle
          size="small"
          @click="toggleCollapse"
        />
      </div>
    </el-aside>

    <!-- Mobile Overlay -->
    <div
      v-if="isMobile && showMobileMenu"
      class="mobile-overlay"
      @click="closeMobileMenu"
    />

    <!-- Main Content Area -->
    <el-container class="main-container">
      <!-- Header -->
      <el-header class="app-header">
        <div class="header-left">
          <el-breadcrumb v-if="!isMobile" separator="/">
            <el-breadcrumb-item
              v-for="item in breadcrumbs"
              :key="item.path"
              :to="item.path"
            >
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
          <h2 v-else class="mobile-page-title">{{ currentPageTitle }}</h2>
        </div>

        <div class="header-right">
          <!-- User Profile Dropdown -->
          <el-dropdown @command="handleCommand" trigger="click">
            <div class="user-profile">
              <el-avatar :size="32" class="user-avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span v-if="!isMobile" class="user-name">
                {{ authStore.fullName }}
              </span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>
                  <div class="user-info-item">
                    <div class="user-info-label">用戶ID</div>
                    <div class="user-info-value">{{ authStore.user?.userId }}</div>
                  </div>
                </el-dropdown-item>
                <el-dropdown-item disabled>
                  <div class="user-info-item">
                    <div class="user-info-label">角色</div>
                    <div class="user-info-value">
                      {{ authStore.isAdmin ? '管理員' : '一般用戶' }}
                    </div>
                  </div>
                </el-dropdown-item>
                <el-dropdown-item divided command="profile">
                  <el-icon><User /></el-icon>
                  個人資料
                </el-dropdown-item>
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  登出
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- Main Content -->
      <el-main class="app-main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  HomeFilled,
  Wallet,
  DocumentCopy,
  Setting,
  User,
  ArrowDown,
  SwitchButton,
  CreditCard,
  Expand,
  Fold,
  Menu,
} from '@element-plus/icons-vue';
import { useAuthStore } from '@/stores/useAuthStore';

/**
 * AppLayout Component
 * 
 * Main application layout with sidebar navigation, header, and content area
 * Responsive design with mobile navigation support
 * Requirements: 10.1, 10.2
 */

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();

// Sidebar collapse state
const isCollapse = ref(false);

// Mobile detection
const isMobile = ref(window.innerWidth < 768);

// Mobile menu state
const showMobileMenu = ref(false);

// Active menu item based on current route
const activeMenu = computed(() => {
  const path = route.path;
  
  // Match the base path for menu highlighting
  if (path.startsWith('/accounts')) return '/accounts';
  if (path.startsWith('/transactions')) return '/transactions';
  if (path.startsWith('/cards')) return '/cards';
  if (path.startsWith('/admin')) return '/admin';
  return '/dashboard';
});

// Current page title for mobile
const currentPageTitle = computed(() => {
  if (route.path.startsWith('/accounts')) return '帳戶管理';
  if (route.path.startsWith('/transactions')) return '交易記錄';
  if (route.path.startsWith('/cards')) return '信用卡管理';
  if (route.path.startsWith('/admin')) return '系統管理';
  return '儀表板';
});

// Breadcrumb navigation
const breadcrumbs = computed(() => {
  const crumbs: Array<{ path: string; title: string }> = [];
  
  // Always add home
  crumbs.push({ path: '/dashboard', title: '首頁' });
  
  // Add route-specific breadcrumbs
  if (route.path.startsWith('/accounts')) {
    crumbs.push({ path: '/accounts', title: '帳戶管理' });
    
    if (route.name === 'AccountDetail' || route.name === 'AccountEdit') {
      crumbs.push({ path: route.path, title: '帳戶詳情' });
    } else if (route.name === 'AccountCreate') {
      crumbs.push({ path: route.path, title: '新增帳戶' });
    }
  } else if (route.path.startsWith('/transactions')) {
    crumbs.push({ path: '/transactions', title: '交易記錄' });
    
    if (route.name === 'TransactionDetail') {
      crumbs.push({ path: route.path, title: '交易詳情' });
    } else if (route.name === 'TransactionCreate') {
      crumbs.push({ path: route.path, title: '新增交易' });
    }
  }
  
  return crumbs;
});

/**
 * Toggle sidebar collapse state
 */
function toggleCollapse() {
  isCollapse.value = !isCollapse.value;
}

/**
 * Toggle mobile menu
 */
function toggleMobileMenu() {
  showMobileMenu.value = !showMobileMenu.value;
}

/**
 * Close mobile menu
 */
function closeMobileMenu() {
  showMobileMenu.value = false;
}

/**
 * Handle menu item selection (close mobile menu on selection)
 */
function handleMenuSelect() {
  if (isMobile.value) {
    closeMobileMenu();
  }
}

/**
 * Handle dropdown menu commands
 */
async function handleCommand(command: string) {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm(
        '確定要登出嗎？',
        '確認登出',
        {
          confirmButtonText: '確定',
          cancelButtonText: '取消',
          type: 'warning',
        }
      );

      await authStore.logout();
      ElMessage.success('已成功登出');
      await router.push('/login');
    } catch (error) {
      // User cancelled or error occurred
      if (error !== 'cancel') {
        console.error('Logout error:', error);
      }
    }
  } else if (command === 'profile') {
    ElMessage.info('個人資料功能開發中...');
  }
}

/**
 * Handle window resize for mobile detection
 */
function handleResize() {
  const wasMobile = isMobile.value;
  isMobile.value = window.innerWidth < 768;
  
  // Auto-collapse sidebar on mobile
  if (isMobile.value && !wasMobile) {
    isCollapse.value = true;
    showMobileMenu.value = false;
  }
  
  // Restore sidebar on desktop
  if (!isMobile.value && wasMobile) {
    isCollapse.value = false;
    showMobileMenu.value = false;
  }
}

// Setup and cleanup
onMounted(() => {
  window.addEventListener('resize', handleResize);
  handleResize(); // Initial check
});

onUnmounted(() => {
  window.removeEventListener('resize', handleResize);
});
</script>

<style scoped>
.app-layout {
  height: 100vh;
  overflow: hidden;
}

/* Mobile Menu Button */
.mobile-menu-button {
  position: fixed;
  top: 12px;
  left: 12px;
  z-index: 1001;
  display: none;
}

@media (max-width: 768px) {
  .mobile-menu-button {
    display: block;
  }
}

/* Sidebar Styles */
.app-sidebar {
  background-color: #304156;
  transition: width 0.3s;
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 6px rgba(0, 0, 0, 0.1);
  position: relative;
  z-index: 1000;
}

/* Mobile Sidebar */
@media (max-width: 768px) {
  .app-sidebar.mobile-sidebar {
    position: fixed;
    top: 0;
    left: -200px;
    height: 100vh;
    width: 200px !important;
    transition: left 0.3s ease;
    z-index: 1002;
  }

  .app-sidebar.mobile-sidebar.mobile-sidebar-open {
    left: 0;
  }
}

/* Mobile Overlay */
.mobile-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 1001;
}

.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.app-title {
  margin: 0;
  color: #fff;
  font-size: 1.25rem;
  font-weight: 600;
}

.app-icon {
  color: #409EFF;
}

.sidebar-menu {
  flex: 1;
  border-right: none;
  overflow-y: auto;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 200px;
}

.sidebar-footer {
  padding: 16px;
  display: flex;
  justify-content: center;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

/* Main Container Styles */
.main-container {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  flex: 1;
}

/* Header Styles */
.app-header {
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  z-index: 10;
}

@media (max-width: 768px) {
  .app-header {
    padding: 0 60px 0 60px;
  }
}

.header-left {
  flex: 1;
}

.mobile-page-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-profile:hover {
  background-color: var(--el-fill-color-light);
}

.user-avatar {
  background-color: var(--el-color-primary);
}

.user-name {
  font-size: 14px;
  color: var(--el-text-color-primary);
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@media (max-width: 768px) {
  .user-name {
    display: none;
  }
}

.dropdown-icon {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.user-info-item {
  padding: 4px 0;
}

.user-info-label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-bottom: 2px;
}

.user-info-value {
  font-size: 14px;
  color: var(--el-text-color-primary);
  font-weight: 500;
}

/* Main Content Styles */
.app-main {
  background-color: #f5f7fa;
  overflow-y: auto;
  padding: 20px;
}

@media (max-width: 768px) {
  .app-main {
    padding: 12px;
  }
}

/* Transition Styles */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
