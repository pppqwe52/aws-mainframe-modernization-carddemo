import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './styles/element-plus-theme.scss'
import { registerCommonIcons } from './composables/useIcons'
import App from './App.vue'
import router from './router'
import './assets/main.css'

const app = createApp(App)

// Register only commonly used Element Plus icons
// Other icons will be lazy loaded on demand
registerCommonIcons(app)

app.use(createPinia())
app.use(router)
app.use(ElementPlus)

app.mount('#app')
