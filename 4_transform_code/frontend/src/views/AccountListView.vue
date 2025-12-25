<template>
  <div class="account-list-view">
    <el-card class="header-card">
      <div class="header-content">
        <h1>帳戶管理</h1>
        <el-button type="primary" @click="handleCreate" :size="isMobile ? 'default' : 'default'">
          <el-icon><Plus /></el-icon>
          <span v-if="!isMobile">新增帳戶</span>
        </el-button>
      </div>
    </el-card>

    <el-card class="filter-card">
      <el-form :inline="!isMobile" :model="filters" class="filter-form" label-position="top">
        <el-form-item label="客戶 ID">
          <el-input
            v-model="filters.customerId"
            placeholder="請輸入客戶 ID"
            clearable
            @clear="handleSearch"
          />
        </el-form-item>
        <el-form-item label="狀態">
          <el-select
            v-model="filters.status"
            placeholder="請選擇狀態"
            clearable
            @clear="handleSearch"
            style="width: 100%"
          >
            <el-option label="啟用" value="Y" />
            <el-option label="停用" value="N" />
          </el-select>
        </el-form-item>
        <el-form-item :label="isMobile ? ' ' : ''">
          <div class="filter-buttons">
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              搜尋
            </el-button>
            <el-button @click="handleReset">
              <el-icon><Refresh /></el-icon>
              重置
            </el-button>
          </div>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card">
      <!-- Desktop Table -->
      <el-table
        v-if="!isMobile"
        v-loading="accountStore.loading"
        :data="accountStore.accounts"
        stripe
        style="width: 100%"
        @sort-change="handleSortChange"
      >
        <el-table-column prop="acctId" label="帳戶 ID" width="150" sortable="custom" />
        <el-table-column label="客戶姓名" width="200">
          <template #default="{ row }">
            <span v-if="row.customer">
              {{ row.customer.custFirstName }} {{ row.customer.custLastName }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="當前餘額" width="150" sortable="custom" prop="acctCurrBal">
          <template #default="{ row }">
            {{ formatCurrency(row.acctCurrBal) }}
          </template>
        </el-table-column>
        <el-table-column label="信用額度" width="150" sortable="custom" prop="acctCreditLimit">
          <template #default="{ row }">
            {{ formatCurrency(row.acctCreditLimit) }}
          </template>
        </el-table-column>
        <el-table-column label="開戶日期" width="150" sortable="custom" prop="acctOpenDate">
          <template #default="{ row }">
            {{ formatDate(row.acctOpenDate) }}
          </template>
        </el-table-column>
        <el-table-column label="狀態" width="100">
          <template #default="{ row }">
            <el-tag :type="row.acctActiveStatus === 'Y' ? 'success' : 'danger'">
              {{ row.acctActiveStatus === 'Y' ? '啟用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleView(row.acctId)">
              <el-icon><View /></el-icon>
              查看
            </el-button>
            <el-button size="small" type="warning" @click="handleEdit(row.acctId)">
              <el-icon><Edit /></el-icon>
              編輯
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>
              刪除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- Mobile Card List -->
      <div v-else class="mobile-list">
        <div v-if="accountStore.loading" class="mobile-loading">
          <el-icon class="is-loading"><Loading /></el-icon>
          <span>載入中...</span>
        </div>
        <div
          v-else
          v-for="account in accountStore.accounts"
          :key="account.acctId"
          class="mobile-card"
          @click="handleView(account.acctId)"
        >
          <div class="mobile-card-header">
            <div class="mobile-card-title">
              <strong>{{ account.acctId }}</strong>
              <el-tag :type="account.acctActiveStatus === 'Y' ? 'success' : 'danger'" size="small">
                {{ account.acctActiveStatus === 'Y' ? '啟用' : '停用' }}
              </el-tag>
            </div>
            <div class="mobile-card-customer" v-if="account.customer">
              {{ account.customer.custFirstName }} {{ account.customer.custLastName }}
            </div>
          </div>
          <div class="mobile-card-body">
            <div class="mobile-card-row">
              <span class="mobile-card-label">當前餘額:</span>
              <span class="mobile-card-value">{{ formatCurrency(account.acctCurrBal) }}</span>
            </div>
            <div class="mobile-card-row">
              <span class="mobile-card-label">信用額度:</span>
              <span class="mobile-card-value">{{ formatCurrency(account.acctCreditLimit) }}</span>
            </div>
            <div class="mobile-card-row">
              <span class="mobile-card-label">開戶日期:</span>
              <span class="mobile-card-value">{{ formatDate(account.acctOpenDate) }}</span>
            </div>
          </div>
          <div class="mobile-card-actions" @click.stop>
            <el-button size="small" type="warning" @click="handleEdit(account.acctId)">
              <el-icon><Edit /></el-icon>
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(account)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
        <el-empty v-if="!accountStore.loading && accountStore.accounts.length === 0" description="暫無資料" />
      </div>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="currentPageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="accountStore.total"
          :layout="isMobile ? 'prev, pager, next' : 'total, sizes, prev, pager, next, jumper'"
          :small="isMobile"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus, Search, Refresh, View, Edit, Delete, Loading } from '@element-plus/icons-vue';
import { useAccountStore } from '@/stores/useAccountStore';
import type { Account } from '@/types/api';

const router = useRouter();
const accountStore = useAccountStore();

// Mobile detection
const isMobile = computed(() => window.innerWidth < 768);

// Filters
const filters = ref({
  customerId: '',
  status: '' as '' | 'Y' | 'N',
});

// Pagination
const currentPage = ref(1);
const currentPageSize = ref(10);

// Sorting
const sortBy = ref<string>('');
const sortDirection = ref<'ASC' | 'DESC'>('ASC');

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
const formatDate = (dateString: string): string => {
  if (!dateString) return '-';
  const date = new Date(dateString);
  return new Intl.DateTimeFormat('zh-TW', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  }).format(date);
};

/**
 * Load accounts with current filters and pagination
 */
const loadAccounts = async () => {
  try {
    await accountStore.fetchAccounts({
      page: currentPage.value - 1, // Backend uses 0-based indexing
      pageSize: currentPageSize.value,
      customerId: filters.value.customerId || undefined,
      status: filters.value.status || undefined,
      sortBy: sortBy.value || undefined,
      sortDirection: sortDirection.value,
    });
  } catch (error) {
    ElMessage.error('載入帳戶列表失敗');
  }
};

/**
 * Handle search button click
 */
const handleSearch = () => {
  currentPage.value = 1; // Reset to first page
  loadAccounts();
};

/**
 * Handle reset button click
 */
const handleReset = () => {
  filters.value.customerId = '';
  filters.value.status = '';
  currentPage.value = 1;
  sortBy.value = '';
  sortDirection.value = 'ASC';
  loadAccounts();
};

/**
 * Handle page change
 */
const handlePageChange = (page: number) => {
  currentPage.value = page;
  loadAccounts();
};

/**
 * Handle page size change
 */
const handleSizeChange = (size: number) => {
  currentPageSize.value = size;
  currentPage.value = 1; // Reset to first page
  loadAccounts();
};

/**
 * Handle sort change
 */
const handleSortChange = ({ prop, order }: { prop: string; order: string | null }) => {
  if (order) {
    sortBy.value = prop;
    sortDirection.value = order === 'ascending' ? 'ASC' : 'DESC';
  } else {
    sortBy.value = '';
    sortDirection.value = 'ASC';
  }
  loadAccounts();
};

/**
 * Handle create button click
 */
const handleCreate = () => {
  router.push({ name: 'AccountCreate' });
};

/**
 * Handle view button click
 */
const handleView = (accountId: string) => {
  router.push({ name: 'AccountDetail', params: { id: accountId } });
};

/**
 * Handle edit button click
 */
const handleEdit = (accountId: string) => {
  router.push({ name: 'AccountEdit', params: { id: accountId } });
};

/**
 * Handle delete button click
 */
const handleDelete = async (account: Account) => {
  try {
    await ElMessageBox.confirm(
      `確定要刪除帳戶 ${account.acctId} 嗎？此操作無法復原。`,
      '確認刪除',
      {
        confirmButtonText: '確定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    );

    await accountStore.deleteAccount(account.acctId);
    ElMessage.success('帳戶已成功刪除');
    
    // Reload current page
    loadAccounts();
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('刪除帳戶失敗');
    }
  }
};

// Load accounts on mount
onMounted(() => {
  loadAccounts();
});
</script>

<style scoped>
.account-list-view {
  padding: 20px;
}

@media (max-width: 768px) {
  .account-list-view {
    padding: 12px;
  }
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

@media (max-width: 768px) {
  .header-content h1 {
    font-size: 20px;
  }
}

.filter-card {
  margin-bottom: 20px;
}

.filter-form {
  margin: 0;
}

@media (max-width: 768px) {
  .filter-form :deep(.el-form-item) {
    margin-right: 0;
    margin-bottom: 12px;
    width: 100%;
  }

  .filter-form :deep(.el-form-item__content) {
    width: 100%;
  }

  .filter-form :deep(.el-input),
  .filter-form :deep(.el-select) {
    width: 100%;
  }
}

.filter-buttons {
  display: flex;
  gap: 8px;
}

@media (max-width: 768px) {
  .filter-buttons {
    width: 100%;
  }

  .filter-buttons .el-button {
    flex: 1;
  }
}

.table-card {
  margin-bottom: 20px;
}

/* Mobile List Styles */
.mobile-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.mobile-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  gap: 12px;
  color: var(--el-text-color-secondary);
}

.mobile-loading .el-icon {
  font-size: 32px;
}

.mobile-card {
  border: 1px solid var(--el-border-color-light);
  border-radius: 8px;
  padding: 16px;
  background-color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.mobile-card:active {
  background-color: var(--el-fill-color-light);
}

.mobile-card-header {
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.mobile-card-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-size: 16px;
}

.mobile-card-customer {
  font-size: 14px;
  color: var(--el-text-color-secondary);
}

.mobile-card-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 12px;
}

.mobile-card-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
}

.mobile-card-label {
  color: var(--el-text-color-secondary);
}

.mobile-card-value {
  font-weight: 500;
  color: var(--el-text-color-primary);
}

.mobile-card-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
  padding-top: 12px;
  border-top: 1px solid var(--el-border-color-lighter);
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .pagination-container {
    justify-content: center;
  }
}
</style>
