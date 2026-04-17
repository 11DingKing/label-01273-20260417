import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

import App from './App.vue'
import router from './router'
import './styles/index.scss'

// 导入公共组件
import PageHeader from './components/common/PageHeader.vue'
import SearchForm from './components/common/SearchForm.vue'
import DataTable from './components/common/DataTable.vue'
import ConfirmDialog from './components/common/ConfirmDialog.vue'
import LoadingOverlay from './components/common/LoadingOverlay.vue'
import EmptyState from './components/common/EmptyState.vue'
import StatCard from './components/business/StatCard.vue'
import JobCard from './components/business/JobCard.vue'
import ApplicationCard from './components/business/ApplicationCard.vue'

const app = createApp(App)

// 注册所有 Element Plus 图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 注册公共组件
app.component('PageHeader', PageHeader)
app.component('SearchForm', SearchForm)
app.component('DataTable', DataTable)
app.component('ConfirmDialog', ConfirmDialog)
app.component('LoadingOverlay', LoadingOverlay)
app.component('EmptyState', EmptyState)
app.component('StatCard', StatCard)
app.component('JobCard', JobCard)
app.component('ApplicationCard', ApplicationCard)

app.use(createPinia())
app.use(router)
app.use(ElementPlus, { locale: zhCn })

app.mount('#app')
