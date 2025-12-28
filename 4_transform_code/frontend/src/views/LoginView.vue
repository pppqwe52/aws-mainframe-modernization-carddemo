<template>
  <div class="login-container" data-testid="app">
    <el-card class="login-card" shadow="always">
      <template #header>
        <div class="card-header">
          <h1 class="login-title" data-testid="system-title">CardDemo 系統登入</h1>
          <p class="login-subtitle">信用卡管理系統</p>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-position="top"
        size="large"
        data-testid="login-form"
        @submit.prevent="handleSubmit"
      >
        <el-form-item label="使用者 ID" prop="userId">
          <el-input
            ref="userIdInputRef"
            v-model="formData.userId"
            placeholder="請輸入使用者 ID"
            :prefix-icon="User"
            :disabled="loading"
            maxlength="8"
            show-word-limit
            data-testid="user-id-input"
            input-style="data-testid: user-id-input-field"
            aria-label="使用者 ID"
            autofocus
            @keyup.enter="handleSubmit"
          />
        </el-form-item>

        <el-form-item label="密碼" prop="password">
          <el-input
            v-model="formData.password"
            type="password"
            placeholder="請輸入密碼"
            :prefix-icon="Lock"
            :disabled="loading"
            show-password
            maxlength="100"
            data-testid="password-input"
            input-style="data-testid: password-input-field"
            aria-label="密碼"
            @keyup.enter="handleSubmit"
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            :disabled="loading"
            native-type="submit"
            class="login-button"
            data-testid="login-button"
          >
            {{ loading ? '登入中...' : '登入' }}
          </el-button>
        </el-form-item>

        <el-alert
          v-if="errorMessage"
          :title="errorMessage"
          type="error"
          :closable="true"
          show-icon
          data-testid="error-message"
          role="alert"
          @close="errorMessage = ''"
        />
      </el-form>

      <div class="login-footer">
        <p class="text-muted">
          <el-icon><InfoFilled /></el-icon>
          請使用您的系統帳號登入
        </p>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, type FormInstance, type FormRules } from 'element-plus';
import { User, Lock, InfoFilled } from '@element-plus/icons-vue';
import { useAuthStore } from '@/stores/useAuthStore';
import { signinSchema, type SigninFormData } from '@/utils/validation';
import DOMPurify from 'dompurify';

/**
 * LoginView Component
 * 
 * Provides user authentication interface with form validation
 * Requirements: 1.1, 10.3
 * 
 * Features:
 * - Form validation with Zod schema
 * - Loading state during authentication
 * - Error message display
 * - Redirect to dashboard on success
 * - XSS protection with DOMPurify
 */

const router = useRouter();
const authStore = useAuthStore();

// Form reference for validation
const formRef = ref<FormInstance>();

// User ID input reference for auto-focus
const userIdInputRef = ref();

// Form data
const formData = reactive<SigninFormData>({
  userId: '',
  password: ''
});

// Loading state
const loading = ref(false);

// Error message
const errorMessage = ref('');

// Form validation rules using Element Plus format
// These work in conjunction with Zod schema validation
const formRules: FormRules = {
  userId: [
    { required: true, message: '請輸入使用者 ID', trigger: 'blur' },
    { 
      pattern: /^[A-Z0-9]+$/, 
      message: '使用者 ID 只能包含大寫字母和數字', 
      trigger: 'blur' 
    },
    { 
      min: 1, 
      max: 8, 
      message: '使用者 ID 長度必須在 1-8 個字元之間', 
      trigger: 'blur' 
    }
  ],
  password: [
    { required: true, message: '請輸入密碼', trigger: 'blur' },
    { 
      min: 6, 
      max: 100, 
      message: '密碼長度必須在 6-100 個字元之間', 
      trigger: 'blur' 
    }
  ]
};

/**
 * Auto-focus the User ID field when component mounts
 */
onMounted(async () => {
  await nextTick();
  // Use Element Plus's focus method
  setTimeout(() => {
    if (userIdInputRef.value) {
      userIdInputRef.value.focus();
    }
  }, 500); // Increased delay to ensure DOM is fully ready
});

/**
 * Handle form submission
 * Validates form data and attempts authentication
 */
const handleSubmit = async () => {
  if (!formRef.value) return;

  try {
    // Validate form with Element Plus
    const valid = await formRef.value.validate();
    if (!valid) {
      // Set error message for failed validation
      errorMessage.value = '請檢查輸入欄位';
      return;
    }

    // Additional validation with Zod schema
    const validatedData = signinSchema.parse(formData);

    // Sanitize input to prevent XSS (Property 14)
    const sanitizedData = {
      userId: DOMPurify.sanitize(validatedData.userId, { ALLOWED_TAGS: [] }),
      password: validatedData.password // Password is not sanitized as it's not rendered
    };

    // Set loading state
    loading.value = true;
    errorMessage.value = '';

    // Attempt login
    await authStore.login(sanitizedData);

    // Show success message
    ElMessage.success({
      message: '登入成功',
      duration: 2000
    });

    // Redirect to dashboard
    await router.push('/dashboard');

  } catch (error: any) {
    // Handle validation errors
    if (error.name === 'ZodError') {
      const firstError = error.errors[0];
      errorMessage.value = firstError.message;
      ElMessage.error({
        message: firstError.message,
        duration: 3000
      });
      return;
    }

    // Handle authentication errors
    if (error.response) {
      const status = error.response.status;
      const message = error.response.data?.message;

      if (status === 401) {
        errorMessage.value = '使用者 ID 或密碼錯誤';
      } else if (status === 429) {
        errorMessage.value = '登入嘗試次數過多，請稍後再試';
      } else if (status >= 500) {
        errorMessage.value = '伺服器錯誤，請稍後再試';
      } else {
        errorMessage.value = message || '登入失敗，請重試';
      }
    } else if (error.message) {
      errorMessage.value = error.message;
    } else {
      errorMessage.value = '登入失敗，請檢查網路連線';
    }

    ElMessage.error({
      message: errorMessage.value,
      duration: 3000
    });

  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 1rem;
}

.login-card {
  width: 100%;
  max-width: 420px;
  border-radius: 12px;
}

.card-header {
  text-align: center;
  padding: 0.5rem 0;
}

.login-title {
  font-size: 1.75rem;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin: 0 0 0.5rem 0;
}

.login-subtitle {
  font-size: 0.95rem;
  color: var(--el-text-color-secondary);
  margin: 0;
}

.login-button {
  width: 100%;
  margin-top: 0.5rem;
}

.login-footer {
  margin-top: 1.5rem;
  text-align: center;
}

.text-muted {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  font-size: 0.875rem;
  color: var(--el-text-color-secondary);
  margin: 0;
}

/* Responsive adjustments */
@media (max-width: 640px) {
  .login-card {
    max-width: 100%;
  }

  .login-title {
    font-size: 1.5rem;
  }

  .login-subtitle {
    font-size: 0.875rem;
  }
}

/* Animation for error alert */
.el-alert {
  margin-top: 1rem;
  animation: slideDown 0.3s ease-out;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
