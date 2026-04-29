import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import './style.css'

import HomePage from './pages/HomePage.vue'
import ExileRecordsPage from './pages/ExileRecordsPage.vue'

const routes = [
  { path: '/', component: HomePage },
  { path: '/exile-records', component: ExileRecordsPage }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const app = createApp(App)
app.use(router)
app.mount('#app')
