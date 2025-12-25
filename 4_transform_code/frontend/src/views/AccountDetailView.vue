<template>
  <div class="account-detail-view">
    <el-card class="header-card">
      <div class="header-content">
        <div class="header-left">
          <el-button @click="handleBack">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <h1>帳戶詳情</h1>
        </div>
        <div class="header-actions">
          <el-button type="warning" @click="handleEdit">
            <el-icon><Edit /></el-icon>
            編輯
          </el-button>
          <el-button type="danger" @click="handleDelete">
            <el-icon><Delete /></el-icon>
            刪除
          </el-button>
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

      <template v-if="accountStore.currentAccount">
        <!-- Account Information -->
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">帳戶資訊</span>
              <el-tag :type="accountStore.currentAccount.acctActiveStatus === 'Y' ? 'success' : 'danger'">
                {{ accountStore.currentAccount.acctActiveStatus === 'Y' ? '啟用' : '停用' }}
              </el-tag>
            </div>
          </template>

          <el-descriptions :column="2" border>
            <el-descriptions-item label="帳戶 ID">
              {{ accountStore.currentAccount.acctId }}
            </el-descriptions-item>
            <el-descriptions-item label="帳戶群組 ID">
              {{ accountStore.currentAccount.acctGroupId || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="當前餘額">
              <span class="amount-value">
                {{ formatCurrency(accountStore.currentAccount.acctCurrBal) }}
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="信用額度">
              {{ formatCurrency(accountStore.currentAccount.acctCreditLimit) }}
            </el-descriptions-item>
            <el-descriptions-item label="現金信用額度">
              {{ formatCurrency(accountStore.currentAccount.acctCashCreditLimit) }}
            </el-descriptions-item>
            <el-descriptions-item label="可用額度">
              <span class="amount-value">
                {{ formatCurrency(accountStore.currentAccount.acctCreditLimit - accountStore.currentAccount.acctCurrBal) }}
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="開戶日期">
              {{ formatDate(accountStore.currentAccount.acctOpenDate) }}
            </el-descriptions-item>
            <el-descriptions-item label="到期日期">
              {{ formatDate(accountStore.currentAccount.acctExpirationDate) }}
            </el-descriptions-item>
            <el-descriptions-item label="重發日期">
              {{ formatDate(accountStore.currentAccount.acctReissueDate) }}
            </el-descriptions-item>
            <el-descriptions-item label="本週期貸記">
              {{ formatCurrency(accountStore.currentAccount.acctCurrCycCredit) }}
            </el-descriptions-item>
            <el-descriptions-item label="本週期借記">
              {{ formatCurrency(accountStore.currentAccount.acctCurrCycDebit) }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- Customer Information -->
        <el-card v-if="accountStore.currentAccount.customer" class="info-card">
          <template #header>
            <span class="card-title">客戶資訊</span>
          </template>

          <el-descriptions :column="2" border>
            <el-descriptions-item label="客戶 ID">
              {{ accountStore.currentAccount.customer.custId }}
            </el-descriptions-item>
            <el-descriptions-item label="姓名">
              {{ accountStore.currentAccount.customer.custFirstName }}
              {{ accountStore.currentAccount.customer.custMiddleName || '' }}
              {{ accountStore.currentAccount.customer.custLastName }}
            </el-descriptions-item>
            <el-descriptions-item label="地址" :span="2">
              {{ formatAddress(accountStore.currentAccount.customer) }}
            </el-descriptions-item>
            <el-descriptions-item label="電話 1">
              {{ accountStore.currentAccount.customer.custPhoneNum1 || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="電話 2">
              {{ accountStore.currentAccount.customer.custPhoneNum2 || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="出生日期">
              {{ formatDate(accountStore.currentAccount.customer.custDobYyyyMmDd) }}
            </el-descriptions-item>
            <el-descriptions-item label="信用評分">
              {{ accountStore.currentAccount.customer.custFicoCreditScore || '-' }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <!-- Associated Cards -->
        <el-card class="info-card">
          <template #header>
            <span class="card-title">關聯卡片</span>
          </template>

          <el-table
            v-if="accountStore.currentAccountCards.length > 0"
            :data="accountStore.currentAccountCards"
            stripe
            style="width: 100%"
          >
            <el-table-column prop="cardNum" label="卡號" width="200">
              <template #default="{ row }">
                {{ maskCardNumber(row.cardNum) }}
              </template>
            </el-table-column>
            <el-table-column prop="cardEmbossedName" label="持卡人姓名" />
            <el-table-column prop="cardExpiryDate" label="到期日期" width="150">
              <template #default="{ row }">
                {{ formatDate(row.cardExpiryDate) }}
              </template>
            </el-table-column>
            <el-table-column label="狀態" width="100">
              <template #default="{ row }">
                <el-tag :type="row.cardActiveStatus === 'Y' ? 'success' : 'danger'">
                  {{ row.cardActiveStatus === 'Y' ? '啟用' : '停用' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="無關聯卡片" />
        </el-card>

        <!-- Transaction History -->
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">交易歷史</span>
              <el-button size="small" @click="handleViewAllTransactions">
                查看全部
              </el-button>
            </div>
          </template>

          <el-table
            v-if="recentTransactions.length > 0"
            :data="recentTransactions"
            stripe
            style="width: 100%"
          >
            <el-table-column prop="tranId" label="交易 ID" width="180" />
            <el-table-column prop="tranDesc" label="描述" />
            <el-table-column label="金額" width="150">
              <template #default="{ row }">
                <span :class="getAmountClass(row.tranTypeCd)">
                  {{ formatCurrency(row.tranAmt) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="tranDate" label="交易日期" width="180">
              <template #default="{ row }">
                {{ formatDateTime(row.tranDate) }}
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="無交易記錄" />
        </el-card>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { ArrowLeft, Edit, Delete } from '@element-plus/icons-vue';
import { useAccountStore } from '@/stores/useAccountStore';
import { useTransactionStore } from '@/stores/useTransactionStore';
import type { Customer } from '@/types/api';

const router = useRouter();
const route = useRoute();
const accountStore = useAccountStore();
const transactionStore = useTransactionStore();

const accountId = computed(() => route.params.id as string);

// Get recent transactions (limit to 10)
const recentTransactions = computed(() => {
  return transactionStore.transactions.slice(0, 10);
});

/**
 * Format currency value
 */
const formatCurrency = (value: number): string => {
  return new Intl.NumberFormat('zh-TW', {
    style: 'currency',
    currency: 'TWD',
  }).format(value);
};

/**
 * Format date value
 */
const formatDate = (dateString?: string): string => {
  if (!dateString) return '-';
  const date = new Date(dateString);
  return new Intl.DateTimeFormat('zh-TW', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  }).format(date);
};

/**
 * Format date and time value
 */
const formatDateTime = (dateString: string): string => {
  if (!dateString) return '-';
  const date = new Date(dateString);
  return new Intl.DateTimeFormat('zh-TW', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  }).format(date);
};

/**
 * Format customer address
 */
const formatAddress = (customer: Customer): string => {
  const parts = [
    customer.custAddrLine1,
    customer.custAddrLine2,
    customer.custAddrLine3,
    customer.custAddrStateCd,
    customer.custAddrCountryCd,
    customer.custAddrZip,
  ].filter(Boolean);
  
  return parts.length > 0 ? parts.join(', ') : '-';
};

/**
 * Mask card number for security
 */
const maskCardNumber = (cardNum: string): string => {
  if (!cardNum || cardNum.length < 4) return cardNum;
  return `**** **** **** ${cardNum.slice(-4)}`;
};

/**
 * Get CSS class for transaction amount based on type
 */
const getAmountClass = (tranTypeCd: string): string => {
  // Assuming '01' is credit, '02' is debit
  return tranTypeCd === '01' ? 'amount-credit' : 'amount-debit';
};

/**
 * Load account details
 */
const loadAccountDetails = async () => {
  try {
    await accountStore.fetchAccountById(accountId.value);
    
    // Load associated cards
    if (accountStore.currentAccount) {
      await accountStore.fetchAccountCards(accountId.value);
      
      // Load recent transactions for the account's cards
      if (accountStore.currentAccountCards.length > 0) {
        const cardNum = accountStore.currentAccountCards[0].cardNum;
        await transactionStore.fetchTransactions({
          cardNum,
          page: 0,
          pageSize: 10,
          sortBy: 'tranDate',
          sortDirection: 'DESC',
        });
      }
    }
  } catch (error) {
    ElMessage.error('載入帳戶詳情失敗');
  }
};

/**
 * Handle back button click
 */
const handleBack = () => {
  router.push({ name: 'AccountList' });
};

/**
 * Handle edit button click
 */
const handleEdit = () => {
  router.push({ name: 'AccountEdit', params: { id: accountId.value } });
};

/**
 * Handle delete button click
 */
const handleDelete = async () => {
  if (!accountStore.currentAccount) return;

  try {
    await ElMessageBox.confirm(
      `確定要刪除帳戶 ${accountStore.currentAccount.acctId} 嗎？此操作無法復原。`,
      '確認刪除',
      {
        confirmButtonText: '確定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    );

    await accountStore.deleteAccount(accountStore.currentAccount.acctId);
    ElMessage.success('帳戶已成功刪除');
    router.push({ name: 'AccountList' });
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('刪除帳戶失敗');
    }
  }
};

/**
 * Handle view all transactions button click
 */
const handleViewAllTransactions = () => {
  router.push({
    name: 'TransactionList',
    query: { accountId: accountId.value },
  });
};

// Load account details on mount
onMounted(() => {
  loadAccountDetails();
});
</script>

<style scoped>
.account-detail-view {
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

.header-actions {
  display: flex;
  gap: 8px;
}

.content-container {
  min-height: 400px;
}

.info-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
}

.amount-value {
  font-size: 16px;
  font-weight: 600;
  color: #409eff;
}

.amount-credit {
  color: #67c23a;
  font-weight: 600;
}

.amount-debit {
  color: #f56c6c;
  font-weight: 600;
}
</style>
