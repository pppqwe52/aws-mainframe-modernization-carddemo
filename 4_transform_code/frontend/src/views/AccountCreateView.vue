<template>
  <div class="account-create-view">
    <el-card class="header-card">
      <div class="header-content">
        <div class="header-left">
          <el-button @click="handleBack">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <h1>新增帳戶</h1>
        </div>
      </div>
    </el-card>

    <el-card class="form-card">
      <AccountForm
        mode="create"
        :loading="accountStore.loading"
        @submit="handleSubmit"
        @cancel="handleCancel"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { ArrowLeft } from '@element-plus/icons-vue';
import { useAccountStore } from '@/stores/useAccountStore';
import AccountForm from '@/components/business/AccountForm.vue';
import type { CreateAccountRequest, UpdateAccountRequest } from '@/types/api';

const router = useRouter();
const accountStore = useAccountStore();

/**
 * Handle form submission
 */
const handleSubmit = async (data: CreateAccountRequest | UpdateAccountRequest) => {
  try {
    await accountStore.createAccount(data as CreateAccountRequest);
    ElMessage.success('帳戶建立成功');
    router.push({ name: 'AccountList' });
  } catch (error) {
    ElMessage.error('帳戶建立失敗');
  }
};

/**
 * Handle cancel button click
 */
const handleCancel = () => {
  router.push({ name: 'AccountList' });
};

/**
 * Handle back button click
 */
const handleBack = () => {
  router.push({ name: 'AccountList' });
};
</script>

<style scoped>
.account-create-view {
  padding: 20px;
}

.header-card {
  margin-bottom: 20px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-left h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.form-card {
  margin-bottom: 20px;
}
</style>
