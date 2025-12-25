<template>
  <div class="container-custom py-8">
    <div class="page-header">
      <h1 class="page-title">Design System Examples</h1>
      <p class="page-subtitle">
        Demonstration of design tokens, Tailwind utilities, and Element Plus components
      </p>
    </div>

    <!-- Color Palette -->
    <section class="mb-8">
      <h2 class="text-2xl font-semibold mb-4">Color Palette</h2>
      <div class="grid grid-cols-2 md:grid-cols-5 gap-4">
        <div class="card">
          <div class="h-20 bg-primary-500 rounded-t-lg"></div>
          <div class="p-3">
            <p class="font-medium">Primary</p>
            <p class="text-sm text-gray-500">#0ea5e9</p>
          </div>
        </div>
        <div class="card">
          <div class="h-20 bg-success-500 rounded-t-lg"></div>
          <div class="p-3">
            <p class="font-medium">Success</p>
            <p class="text-sm text-gray-500">#22c55e</p>
          </div>
        </div>
        <div class="card">
          <div class="h-20 bg-warning-500 rounded-t-lg"></div>
          <div class="p-3">
            <p class="font-medium">Warning</p>
            <p class="text-sm text-gray-500">#f59e0b</p>
          </div>
        </div>
        <div class="card">
          <div class="h-20 bg-danger-500 rounded-t-lg"></div>
          <div class="p-3">
            <p class="font-medium">Danger</p>
            <p class="text-sm text-gray-500">#ef4444</p>
          </div>
        </div>
        <div class="card">
          <div class="h-20 bg-info-500 rounded-t-lg"></div>
          <div class="p-3">
            <p class="font-medium">Info</p>
            <p class="text-sm text-gray-500">#06b6d4</p>
          </div>
        </div>
      </div>
    </section>

    <!-- Buttons -->
    <section class="mb-8">
      <h2 class="text-2xl font-semibold mb-4">Buttons</h2>
      <div class="card">
        <div class="flex flex-wrap gap-3">
          <el-button type="primary">Primary</el-button>
          <el-button type="success">Success</el-button>
          <el-button type="warning">Warning</el-button>
          <el-button type="danger">Danger</el-button>
          <el-button type="info">Info</el-button>
          <el-button>Default</el-button>
          <el-button plain>Plain</el-button>
          <el-button round>Round</el-button>
          <el-button circle><el-icon><Plus /></el-icon></el-button>
        </div>
      </div>
    </section>

    <!-- Badges -->
    <section class="mb-8">
      <h2 class="text-2xl font-semibold mb-4">Badges</h2>
      <div class="card">
        <div class="flex flex-wrap gap-3">
          <span class="badge badge-primary">Primary</span>
          <span class="badge badge-success">Success</span>
          <span class="badge badge-warning">Warning</span>
          <span class="badge badge-danger">Danger</span>
          <span class="badge badge-info">Info</span>
          <span class="badge badge-gray">Gray</span>
        </div>
      </div>
    </section>

    <!-- Alerts -->
    <section class="mb-8">
      <h2 class="text-2xl font-semibold mb-4">Alerts</h2>
      <div class="space-y-3">
        <div class="alert alert-success">
          <strong>Success!</strong> Your operation completed successfully.
        </div>
        <div class="alert alert-warning">
          <strong>Warning!</strong> Please review the information carefully.
        </div>
        <div class="alert alert-danger">
          <strong>Error!</strong> Something went wrong. Please try again.
        </div>
        <div class="alert alert-info">
          <strong>Info:</strong> Here's some helpful information.
        </div>
      </div>
    </section>

    <!-- Cards -->
    <section class="mb-8">
      <h2 class="text-2xl font-semibold mb-4">Cards</h2>
      <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div class="card">
          <div class="card-header">
            <h3 class="card-title">Card Title</h3>
          </div>
          <div class="card-body">
            <p class="text-gray-600">
              This is a card component with header and body sections.
            </p>
          </div>
        </div>
        <el-card>
          <template #header>
            <span class="font-semibold">Element Plus Card</span>
          </template>
          <p class="text-gray-600">
            This is an Element Plus card component with custom theme.
          </p>
        </el-card>
        <div class="card">
          <div class="card-body">
            <p class="text-gray-600">
              Simple card without header.
            </p>
          </div>
        </div>
      </div>
    </section>

    <!-- Form Elements -->
    <section class="mb-8">
      <h2 class="text-2xl font-semibold mb-4">Form Elements</h2>
      <div class="card">
        <el-form :model="form" label-width="120px">
          <el-form-item label="Username">
            <el-input v-model="form.username" placeholder="Enter username" />
          </el-form-item>
          <el-form-item label="Email">
            <el-input v-model="form.email" type="email" placeholder="Enter email" />
          </el-form-item>
          <el-form-item label="Status">
            <el-select v-model="form.status" placeholder="Select status">
              <el-option label="Active" value="active" />
              <el-option label="Inactive" value="inactive" />
            </el-select>
          </el-form-item>
          <el-form-item label="Date">
            <el-date-picker v-model="form.date" type="date" placeholder="Pick a date" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary">Submit</el-button>
            <el-button>Cancel</el-button>
          </el-form-item>
        </el-form>
      </div>
    </section>

    <!-- Typography -->
    <section class="mb-8">
      <h2 class="text-2xl font-semibold mb-4">Typography</h2>
      <div class="card">
        <div class="space-y-3">
          <h1>Heading 1 - 36px</h1>
          <h2>Heading 2 - 30px</h2>
          <h3>Heading 3 - 24px</h3>
          <h4>Heading 4 - 20px</h4>
          <h5>Heading 5 - 18px</h5>
          <h6>Heading 6 - 16px</h6>
          <p class="text-base">Body text - 16px</p>
          <p class="text-sm text-gray-600">Small text - 14px</p>
          <p class="text-xs text-gray-500">Extra small text - 12px</p>
        </div>
      </div>
    </section>

    <!-- Status Indicators -->
    <section class="mb-8">
      <h2 class="text-2xl font-semibold mb-4">Status Indicators</h2>
      <div class="card">
        <div class="space-y-2">
          <div class="flex items-center">
            <span class="status-dot status-active"></span>
            <span>Active</span>
          </div>
          <div class="flex items-center">
            <span class="status-dot status-inactive"></span>
            <span>Inactive</span>
          </div>
          <div class="flex items-center">
            <span class="status-dot status-pending"></span>
            <span>Pending</span>
          </div>
          <div class="flex items-center">
            <span class="status-dot status-error"></span>
            <span>Error</span>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive } from 'vue';
import { Plus } from '@element-plus/icons-vue';

const form = reactive({
  username: '',
  email: '',
  status: '',
  date: '',
});
</script>

<style scoped>
/* Component-specific styles if needed */
</style>
