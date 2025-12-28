<template>
  <div class="transaction-create-view">
    <el-card class="header-card">
      <div class="header-content">
        <h1>新增交易</h1>
        <el-button @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
          返回列表
        </el-button>
      </div>
    </el-card>

    <el-card class="form-card">
      <TransactionForm
        :loading="transactionStore.loading"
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
import { useTransactionStore } from '@/stores/useTransactionStore';
import TransactionForm from '@/components/business/TransactionForm.vue';
import type { CreateTransactionRequest } from '@/types/api';

/**
 * TransactionCreateView
 * View for creating new transactions
 * Requirements: 3.3
 */

const router = useRouter();
const transactionStore = useTransactionStore();

/**
 * Handle form submission
 */
const handleSubmit = async (data: CreateTransactionRequest) => {
  try {
    await transactionStore.createTransaction(data);
    // 刷新交易列表以顯示新交易
    await transactionStore.fetchTransactions({ page: 0, pageSize: 10 });
    ElMessage.success('交易已成功建立');
    router.push({ name: 'TransactionList' });
  } catch (error) {
    ElMessage.error('建立交易失敗');
  }
};

/**
 * Handle cancel button click
 */
const handleCancel = () => {
  router.push({ name: 'TransactionList' });
};

/**
 * Handle back button click
 */
const handleBack = () => {
  router.push({ name: 'TransactionList' });
};
</script>

<style scoped>
.transaction-create-view {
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

.header-content h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.form-card {
  margin-bottom: 20px;
}
</style>
