<template>
  <div class="account-edit-view">
    <el-card class="header-card">
      <div class="header-content">
        <div class="header-left">
          <el-button @click="handleBack">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <h1>編輯帳戶</h1>
        </div>
      </div>
    </el-card>

    <div v-loading="accountStore.loading" class="content-container">
      <el-alert
        v-if="accountStore.error"
        type="error"
        :title="accountStore.error"
        show-icon
        :closable="false"
        style="margin-bottom: 20px"
      />

      <el-card v-if="accountStore.currentAccount" class="form-card">
        <AccountForm
          mode="edit"
          :account="accountStore.currentAccount"
          :loading="accountStore.loading"
          @submit="handleSubmit"
          @cancel="handleCancel"
        />
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { ArrowLeft } from '@element-plus/icons-vue';
import { useAccountStore } from '@/stores/useAccountStore';
import AccountForm from '@/components/business/AccountForm.vue';
import type { UpdateAccountRequest } from '@/types/api';

const router = useRouter();
const route = useRoute();
const accountStore = useAccountStore();

const accountId = computed(() => route.params.id as string);

/**
 * Load account details
 */
const loadAccount = async () => {
  try {
    await accountStore.fetchAccountById(accountId.value);
  } catch (error) {
    ElMessage.error('載入帳戶資料失敗');
  }
};

/**
 * Handle form submission
 */
const handleSubmit = async (data: UpdateAccountRequest) => {
  try {
    await accountStore.updateAccount(accountId.value, data);
    ElMessage.success('帳戶更新成功');
    router.push({ name: 'AccountDetail', params: { id: accountId.value } });
  } catch (error) {
    ElMessage.error('帳戶更新失敗');
  }
};

/**
 * Handle cancel button click
 */
const handleCancel = () => {
  router.push({ name: 'AccountDetail', params: { id: accountId.value } });
};

/**
 * Handle back button click
 */
const handleBack = () => {
  router.push({ name: 'AccountDetail', params: { id: accountId.value } });
};

// Load account on mount
onMounted(() => {
  loadAccount();
});
</script>

<style scoped>
.account-edit-view {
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

.content-container {
  min-height: 400px;
}

.form-card {
  margin-bottom: 20px;
}
</style>
