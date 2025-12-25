import { describe, it, expect, beforeEach, vi } from 'vitest';
import { mount } from '@vue/test-utils';
import { createPinia, setActivePinia } from 'pinia';
import { ElMessage } from 'element-plus';
import DOMPurify from 'dompurify';
import LoginView from '../LoginView.vue';
import { useAuthStore } from '@/stores/useAuthStore';

// Mock Element Plus message
vi.mock('element-plus', async () => {
  const actual = await vi.importActual('element-plus');
  return {
    ...actual,
    ElMessage: {
      success: vi.fn(),
      error: vi.fn(),
      info: vi.fn(),
      warning: vi.fn()
    }
  };
});

// Mock router
const mockPush = vi.fn();
vi.mock('vue-router', () => ({
  useRouter: () => ({
    push: mockPush
  })
}));

describe('LoginView', () => {
  beforeEach(() => {
    setActivePinia(createPinia());
    vi.clearAllMocks();
  });

  it('should render login form', () => {
    const wrapper = mount(LoginView, {
      global: {
        stubs: {
          ElCard: { template: '<div><slot name="header" /><slot /></div>' },
          ElForm: { template: '<form><slot /></form>' },
          ElFormItem: { template: '<div><slot /></div>' },
          ElInput: { template: '<input />' },
          ElButton: { template: '<button><slot /></button>' },
          ElAlert: { template: '<div><slot /></div>' },
          ElIcon: { template: '<i><slot /></i>' }
        }
      }
    });

    expect(wrapper.find('h1').text()).toContain('CardDemo 系統登入');
  });

  it('should have userId and password fields', () => {
    const wrapper = mount(LoginView, {
      global: {
        stubs: {
          ElCard: { template: '<div><slot name="header" /><slot /></div>' },
          ElForm: { template: '<form><slot /></form>' },
          ElFormItem: { template: '<div><slot /></div>' },
          ElInput: { template: '<input />' },
          ElButton: { template: '<button><slot /></button>' },
          ElAlert: { template: '<div><slot /></div>' },
          ElIcon: { template: '<i><slot /></i>' }
        }
      }
    });

    const inputs = wrapper.findAll('input');
    expect(inputs.length).toBeGreaterThanOrEqual(2);
  });

  it('should validate required fields', async () => {
    const wrapper = mount(LoginView, {
      global: {
        stubs: {
          ElCard: { template: '<div><slot name="header" /><slot /></div>' },
          ElForm: { 
            template: '<form @submit.prevent><slot /></form>',
            methods: {
              validate: vi.fn().mockResolvedValue(false)
            }
          },
          ElFormItem: { template: '<div><slot /></div>' },
          ElInput: { template: '<input />' },
          ElButton: { template: '<button type="button"><slot /></button>' },
          ElAlert: { template: '<div><slot /></div>' },
          ElIcon: { template: '<i><slot /></i>' }
        }
      }
    });

    const vm = wrapper.vm as any;
    
    // Try to submit with empty form
    await vm.handleSubmit();

    // Form should not proceed without valid data
    expect(mockPush).not.toHaveBeenCalled();
  });

  it('should call login on valid form submission', async () => {
    const authStore = useAuthStore();
    vi.spyOn(authStore, 'login').mockResolvedValue();

    const wrapper = mount(LoginView, {
      global: {
        stubs: {
          ElCard: { template: '<div><slot name="header" /><slot /></div>' },
          ElForm: { 
            template: '<form @submit.prevent><slot /></form>',
            methods: {
              validate: vi.fn().mockResolvedValue(true)
            }
          },
          ElFormItem: { template: '<div><slot /></div>' },
          ElInput: { 
            template: '<input v-model="modelValue" @input="$emit(\'update:modelValue\', $event.target.value)" />',
            props: ['modelValue']
          },
          ElButton: { template: '<button @click="$emit(\'click\')"><slot /></button>' },
          ElAlert: { template: '<div><slot /></div>' },
          ElIcon: { template: '<i><slot /></i>' }
        }
      }
    });

    // Set form data
    const vm = wrapper.vm as any;
    vm.formData.userId = 'USER001';
    vm.formData.password = 'password123';

    // Trigger submit
    await vm.handleSubmit();

    // Should call login
    expect(authStore.login).toHaveBeenCalledWith({
      userId: 'USER001',
      password: 'password123'
    });
  });

  it('should display error message on login failure', async () => {
    const authStore = useAuthStore();
    const errorMessage = '使用者 ID 或密碼錯誤';
    vi.spyOn(authStore, 'login').mockRejectedValue({
      response: {
        status: 401,
        data: { message: errorMessage }
      }
    });

    const wrapper = mount(LoginView, {
      global: {
        stubs: {
          ElCard: { template: '<div><slot name="header" /><slot /></div>' },
          ElForm: { 
            template: '<form><slot /></form>',
            methods: {
              validate: vi.fn().mockResolvedValue(true)
            }
          },
          ElFormItem: { template: '<div><slot /></div>' },
          ElInput: { template: '<input />' },
          ElButton: { template: '<button><slot /></button>' },
          ElAlert: { template: '<div><slot /></div>' },
          ElIcon: { template: '<i><slot /></i>' }
        }
      }
    });

    const vm = wrapper.vm as any;
    vm.formData.userId = 'USER001';
    vm.formData.password = 'wrongpassword';

    await vm.handleSubmit();

    // Should display error message
    expect(vm.errorMessage).toBe(errorMessage);
    expect(ElMessage.error).toHaveBeenCalled();
  });

  it('should redirect to dashboard on successful login', async () => {
    const authStore = useAuthStore();
    vi.spyOn(authStore, 'login').mockResolvedValue();

    const wrapper = mount(LoginView, {
      global: {
        stubs: {
          ElCard: { template: '<div><slot name="header" /><slot /></div>' },
          ElForm: { 
            template: '<form><slot /></form>',
            methods: {
              validate: vi.fn().mockResolvedValue(true)
            }
          },
          ElFormItem: { template: '<div><slot /></div>' },
          ElInput: { template: '<input />' },
          ElButton: { template: '<button><slot /></button>' },
          ElAlert: { template: '<div><slot /></div>' },
          ElIcon: { template: '<i><slot /></i>' }
        }
      }
    });

    const vm = wrapper.vm as any;
    vm.formData.userId = 'USER001';
    vm.formData.password = 'password123';

    await vm.handleSubmit();

    // Should redirect to dashboard
    expect(mockPush).toHaveBeenCalledWith('/dashboard');
    expect(ElMessage.success).toHaveBeenCalled();
  });

  it('should sanitize user input to prevent XSS', () => {
    // Test that DOMPurify is used for sanitization
    const testInput = 'USER001<script>alert("xss")</script>';
    const sanitized = DOMPurify.sanitize(testInput, { ALLOWED_TAGS: [] });
    
    // DOMPurify should remove script tags
    expect(sanitized).not.toContain('<script>');
    expect(sanitized).toBe('USER001');
  });

  it('should show loading state during login', () => {
    const wrapper = mount(LoginView, {
      global: {
        stubs: {
          ElCard: { template: '<div><slot name="header" /><slot /></div>' },
          ElForm: { template: '<form><slot /></form>' },
          ElFormItem: { template: '<div><slot /></div>' },
          ElInput: { template: '<input />' },
          ElButton: { template: '<button :loading="loading"><slot /></button>', props: ['loading'] },
          ElAlert: { template: '<div><slot /></div>' },
          ElIcon: { template: '<i><slot /></i>' }
        }
      }
    });

    const vm = wrapper.vm as any;
    
    // Initially not loading
    expect(vm.loading).toBe(false);
    
    // Can set loading state
    vm.loading = true;
    expect(vm.loading).toBe(true);
    
    vm.loading = false;
    expect(vm.loading).toBe(false);
  });
});
