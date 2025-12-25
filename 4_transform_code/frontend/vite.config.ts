import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: process.env.VITE_API_BASE_URL || 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  build: {
    outDir: 'dist',
    sourcemap: false,
    // Optimize chunk size
    chunkSizeWarningLimit: 1000,
    // Enable minification with esbuild (default, faster than terser)
    minify: 'esbuild',
    rollupOptions: {
      output: {
        // Enhanced code splitting strategy
        manualChunks: (id) => {
          // Vendor chunks
          if (id.includes('node_modules')) {
            // Element Plus UI library
            if (id.includes('element-plus')) {
              return 'element-plus'
            }
            // Element Plus icons
            if (id.includes('@element-plus/icons-vue')) {
              return 'element-icons'
            }
            // Core Vue libraries
            if (id.includes('vue') || id.includes('pinia') || id.includes('vue-router')) {
              return 'vue-vendor'
            }
            // Form validation libraries
            if (id.includes('zod') || id.includes('vee-validate')) {
              return 'validation'
            }
            // HTTP client
            if (id.includes('axios')) {
              return 'axios'
            }
            // Date utilities
            if (id.includes('dayjs')) {
              return 'dayjs'
            }
            // Other vendor libraries
            return 'vendor'
          }
          
          // Application chunks by feature
          if (id.includes('/src/views/Account')) {
            return 'accounts'
          }
          if (id.includes('/src/views/Transaction')) {
            return 'transactions'
          }
          if (id.includes('/src/components/business/Account')) {
            return 'accounts'
          }
          if (id.includes('/src/components/business/Transaction')) {
            return 'transactions'
          }
        },
        // Optimize chunk file names
        chunkFileNames: 'assets/js/[name]-[hash].js',
        entryFileNames: 'assets/js/[name]-[hash].js',
        assetFileNames: (assetInfo) => {
          // Organize assets by type
          const info = assetInfo.name || ''
          if (/\.(png|jpe?g|gif|svg|webp|avif)$/i.test(info)) {
            return 'assets/images/[name]-[hash][extname]'
          }
          if (/\.(woff2?|eot|ttf|otf)$/i.test(info)) {
            return 'assets/fonts/[name]-[hash][extname]'
          }
          if (/\.css$/i.test(info)) {
            return 'assets/css/[name]-[hash][extname]'
          }
          return 'assets/[name]-[hash][extname]'
        }
      }
    },
    // Optimize asset handling
    assetsInlineLimit: 4096, // Inline assets smaller than 4kb
    cssCodeSplit: true, // Enable CSS code splitting
    reportCompressedSize: false // Disable gzip size reporting for faster builds
  },
  // Optimize dependencies
  optimizeDeps: {
    include: [
      'vue',
      'vue-router',
      'pinia',
      'axios',
      'element-plus',
      '@element-plus/icons-vue',
      'zod',
      'dompurify'
    ]
  },
  test: {
    globals: true,
    environment: 'jsdom',
    coverage: {
      provider: 'v8',
      reporter: ['text', 'json', 'html'],
      exclude: [
        'node_modules/',
        'src/main.ts',
        '**/*.d.ts',
        '**/*.config.*',
        '**/mockData',
        'tests/'
      ]
    }
  }
})
