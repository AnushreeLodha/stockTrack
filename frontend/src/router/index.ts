import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import LoginView from '../components/LoginView.vue'
import RegisterView from '../components/RegisterView.vue'
import DashboardHome from '../components/DashboardHome.vue'
import Products from '../components/Products.vue'
import Categories from '../components/Categories.vue'
import Suppliers from '../components/Suppliers.vue'
import Warehouses from '../components/Warehouses.vue'
import Batches from '../components/Batches.vue'
import WarehouseStock from '../components/WarehouseStock.vue'
import Purchases from '../components/Purchases.vue'
import Sales from '../components/Sales.vue'
import StockMovements from '../components/StockMovements.vue'
import Alerts from '../components/Alerts.vue'
import Users from '../components/Users.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', name: 'Login', component: LoginView, meta: { public: true } },
    { path: '/register', name: 'Register', component: RegisterView, meta: { public: true } },
    { path: '/', name: 'Dashboard', component: DashboardHome, meta: { title: 'Dashboard' } },
    { path: '/products', name: 'Products', component: Products, meta: { title: 'Products' } },
    { path: '/categories', name: 'Categories', component: Categories, meta: { title: 'Categories', requiresAdmin: true } },
    { path: '/suppliers', name: 'Suppliers', component: Suppliers, meta: { title: 'Suppliers', requiresAdmin: true } },
    { path: '/warehouses', name: 'Warehouses', component: Warehouses, meta: { title: 'Warehouses', requiresAdmin: true } },
    { path: '/batches', name: 'Batches', component: Batches, meta: { title: 'Product Batches' } },
    { path: '/stock', name: 'WarehouseStock', component: WarehouseStock, meta: { title: 'Warehouse Stock' } },
    { path: '/purchases', name: 'Purchases', component: Purchases, meta: { title: 'Purchase Orders' } },
    { path: '/sales', name: 'Sales', component: Sales, meta: { title: 'Sales Orders' } },
    { path: '/movements', name: 'StockMovements', component: StockMovements, meta: { title: 'Stock Movements' } },
    { path: '/alerts', name: 'Alerts', component: Alerts, meta: { title: 'Alerts' } },
    { path: '/users', name: 'Users', component: Users, meta: { title: 'Users', requiresAdmin: true } },
    { path: '/:pathMatch(.*)*', redirect: '/' }
  ]
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  // restore session from /auth/me once on initial page load
  if (!auth.initialized) {
    await auth.fetchCurrentUser()
  }

  if (to.meta.public) {
    return auth.isAuthenticated ? { path: '/' } : true
  }

  if (!auth.isAuthenticated) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  if (to.meta.requiresAdmin && !auth.isAdmin) {
    return { path: '/' }
  }

  return true
})

export default router
