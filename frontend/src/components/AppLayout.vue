<script setup lang="ts">
// sidebar layout
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const allNavItems = [
  { label: 'Dashboard', to: '/', adminOnly: false },
  { label: 'Products', to: '/products', adminOnly: false },
  { label: 'Categories', to: '/categories', adminOnly: true },
  { label: 'Suppliers', to: '/suppliers', adminOnly: true },
  { label: 'Warehouses', to: '/warehouses', adminOnly: true },
  { label: 'Batches', to: '/batches', adminOnly: false },
  { label: 'Warehouse Stock', to: '/stock', adminOnly: false },
  { label: 'Purchases', to: '/purchases', adminOnly: false },
  { label: 'Sales', to: '/sales', adminOnly: false },
  { label: 'Stock Movements', to: '/movements', adminOnly: false },
  { label: 'Alerts', to: '/alerts', adminOnly: false },
  { label: 'Users', to: '/users', adminOnly: true }
]

const navItems = computed(() =>
  allNavItems.filter((item) => !item.adminOnly || auth.isAdmin)
)

const pageTitle = computed(() => {
  if (route.path === '/') {
    return auth.isAdmin ? 'Admin Dashboard' : 'Staff Dashboard'
  }
  return typeof route.meta.title === 'string' ? route.meta.title : 'stockTrack'
})

const handleLogout = async () => {
  await auth.logout()
  router.push('/login')
}
</script>

<template>
  <div class="min-h-screen bg-slate-100 flex">
    <aside class="w-60 shrink-0 bg-slate-900 text-slate-100 flex flex-col">
      <div class="px-5 py-5 border-b border-slate-800">
        <h1 class="text-xl font-bold tracking-tight">stockTrack</h1>
        <p class="text-xs text-slate-400 mt-0.5">Inventory Management</p>
      </div>

      <nav class="flex-1 p-3 space-y-1 overflow-y-auto">
        <router-link
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          class="block px-3 py-2 rounded-md text-sm transition"
          :class="route.path === item.to
            ? 'bg-slate-700 text-white font-medium'
            : 'text-slate-300 hover:bg-slate-800 hover:text-white'"
        >
          {{ item.label }}
        </router-link>
      </nav>

      <div class="p-4 border-t border-slate-800 text-xs text-slate-400">
        <div class="font-medium text-slate-200 truncate">{{ auth.user?.fullName }}</div>
        <div class="truncate">{{ auth.user?.role }}</div>
        <button
          @click="handleLogout"
          class="mt-3 w-full text-left px-3 py-1.5 rounded border border-slate-700 text-slate-300 hover:bg-slate-800 hover:text-white text-xs"
        >
          Sign Out
        </button>
      </div>
    </aside>

    <main class="flex-1 min-w-0 p-6 md:p-8">
      <header class="flex items-center justify-between mb-6 pb-4 border-b border-slate-200">
        <h2 class="text-2xl font-semibold text-slate-900">{{ pageTitle }}</h2>
        <div class="text-sm text-slate-600">
          {{ auth.user?.email }} ({{ auth.user?.role }})
        </div>
      </header>

      <router-view />
    </main>
  </div>
</template>
