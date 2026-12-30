<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import api, { extractErrorMessage } from '../services/api'
import type { DashboardData } from '../types'
import { formatCurrency, formatDateTime, formatNumber } from '../utils/format'

const dashboard = ref<DashboardData>({
  totalProducts: 0,
  availableStock: 0,
  expiredStock: 0,
  totalSuppliers: 0,
  totalWarehouses: 0,
  inventoryValue: 0,
  warehouseStock: [],
  purchaseSummary: { totalOrders: 0, pendingOrders: 0, completedOrders: 0, totalValue: 0 },
  salesSummary: { totalOrders: 0, pendingOrders: 0, completedOrders: 0, totalValue: 0 },
  lowStockProducts: [],
  nearExpiryBatches: [],
  recentMovements: []
})

const loading = ref(false)
const error = ref('')
const lastUpdated = ref('')

const getDashboard = async () => {
  loading.value = true
  error.value = ''
  try {
    const response = await api.get<DashboardData>('/dashboard')
    dashboard.value = response.data
    lastUpdated.value = new Date().toLocaleTimeString('en-IN')
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load dashboard data')
  } finally {
    loading.value = false
  }
}

const maxWarehouseQty = computed(() => {
  const max = Math.max(...dashboard.value.warehouseStock.map((w) => w.totalQuantity), 0)
  return max > 0 ? max : 1
})

const maxOrderValue = computed(() => {
  const p = Number(dashboard.value.purchaseSummary.totalValue || 0)
  const s = Number(dashboard.value.salesSummary.totalValue || 0)
  const max = Math.max(p, s)
  return max > 0 ? max : 1
})

const purchaseBarHeight = computed(() =>
  Math.round((Number(dashboard.value.purchaseSummary.totalValue || 0) / maxOrderValue.value) * 140)
)

const salesBarHeight = computed(() =>
  Math.round((Number(dashboard.value.salesSummary.totalValue || 0) / maxOrderValue.value) * 140)
)

let interval: ReturnType<typeof setInterval> | undefined

onMounted(() => {
  getDashboard()
  interval = setInterval(getDashboard, 30000)
})

onUnmounted(() => {
  if (interval) clearInterval(interval)
})
</script>

<template>
  <div class="space-y-6">
    <div class="flex flex-wrap items-center justify-between gap-2 text-xs text-slate-500">
      <span>Auto-refreshes every 30 seconds<span v-if="lastUpdated"> | Last updated: {{ lastUpdated }}</span></span>
      <button
        @click="getDashboard"
        :disabled="loading"
        class="px-3 py-1.5 rounded border border-slate-300 bg-white text-slate-700 hover:bg-slate-50 disabled:opacity-50"
      >
        Refresh Now
      </button>
    </div>

    <div v-if="error" class="px-4 py-3 rounded border border-red-200 bg-red-50 text-red-700 text-sm">
      {{ error }}
    </div>

    <!-- Top KPI cards -->
    <section class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
      <div class="bg-white border border-slate-200 rounded-lg p-5">
        <p class="text-xs uppercase tracking-wide text-slate-500">Total Products</p>
        <p class="text-2xl font-semibold text-slate-900 mt-2">{{ formatNumber(dashboard.totalProducts) }}</p>
        <p class="text-xs text-slate-500 mt-1">{{ formatNumber(dashboard.totalSuppliers) }} suppliers | {{ formatNumber(dashboard.totalWarehouses) }} warehouses</p>
      </div>

      <div class="bg-white border border-slate-200 rounded-lg p-5">
        <p class="text-xs uppercase tracking-wide text-slate-500">Available Stock</p>
        <p class="text-2xl font-semibold text-slate-900 mt-2">{{ formatNumber(dashboard.availableStock) }}</p>
        <p class="text-xs mt-1" :class="dashboard.expiredStock > 0 ? 'text-red-600' : 'text-slate-500'">
          Expired units: {{ formatNumber(dashboard.expiredStock) }}
        </p>
      </div>

      <div class="bg-white border border-slate-200 rounded-lg p-5">
        <p class="text-xs uppercase tracking-wide text-slate-500">Inventory Value</p>
        <p class="text-2xl font-semibold text-slate-900 mt-2">{{ formatCurrency(dashboard.inventoryValue) }}</p>
        <p class="text-xs text-slate-500 mt-1">Non-expired stock at purchase cost</p>
      </div>

      <div class="bg-white border border-slate-200 rounded-lg p-5">
        <p class="text-xs uppercase tracking-wide text-slate-500">Active Alerts</p>
        <p class="text-2xl font-semibold text-slate-900 mt-2">
          {{ dashboard.lowStockProducts.length + dashboard.nearExpiryBatches.length }}
        </p>
        <p class="text-xs text-slate-500 mt-1">
          {{ dashboard.lowStockProducts.length }} low stock | {{ dashboard.nearExpiryBatches.length }} near expiry
        </p>
      </div>
    </section>

    <!-- Purchase and Sales summary -->
    <section class="grid grid-cols-1 lg:grid-cols-2 gap-4">
      <div class="bg-white border border-slate-200 rounded-lg p-5">
        <h3 class="text-sm font-semibold text-slate-800 mb-4">Purchase Summary</h3>
        <div class="grid grid-cols-2 gap-4 text-sm">
          <div>
            <p class="text-slate-500">Total Orders</p>
            <p class="text-lg font-semibold text-slate-900">{{ dashboard.purchaseSummary.totalOrders }}</p>
          </div>
          <div>
            <p class="text-slate-500">Total Value</p>
            <p class="text-lg font-semibold text-slate-900">{{ formatCurrency(dashboard.purchaseSummary.totalValue) }}</p>
          </div>
          <div>
            <p class="text-slate-500">Pending</p>
            <p class="font-medium text-amber-700">{{ dashboard.purchaseSummary.pendingOrders }}</p>
          </div>
          <div>
            <p class="text-slate-500">Received</p>
            <p class="font-medium text-emerald-700">{{ dashboard.purchaseSummary.completedOrders }}</p>
          </div>
        </div>
      </div>

      <div class="bg-white border border-slate-200 rounded-lg p-5">
        <h3 class="text-sm font-semibold text-slate-800 mb-4">Sales Summary</h3>
        <div class="grid grid-cols-2 gap-4 text-sm">
          <div>
            <p class="text-slate-500">Total Orders</p>
            <p class="text-lg font-semibold text-slate-900">{{ dashboard.salesSummary.totalOrders }}</p>
          </div>
          <div>
            <p class="text-slate-500">Completed Revenue</p>
            <p class="text-lg font-semibold text-slate-900">{{ formatCurrency(dashboard.salesSummary.totalValue) }}</p>
          </div>
          <div>
            <p class="text-slate-500">Pending</p>
            <p class="font-medium text-amber-700">{{ dashboard.salesSummary.pendingOrders }}</p>
          </div>
          <div>
            <p class="text-slate-500">Completed</p>
            <p class="font-medium text-emerald-700">{{ dashboard.salesSummary.completedOrders }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- Charts (plain CSS + inline SVG) -->
    <section class="grid grid-cols-1 lg:grid-cols-2 gap-4">
      <div class="bg-white border border-slate-200 rounded-lg p-5">
        <h3 class="text-sm font-semibold text-slate-800 mb-4">Warehouse-wise Available Stock</h3>
        <div v-if="dashboard.warehouseStock.length === 0" class="text-sm text-slate-500 py-8 text-center">
          No warehouse stock records yet.
        </div>
        <div v-else class="space-y-4">
          <div v-for="w in dashboard.warehouseStock" :key="w.warehouseId">
            <div class="flex justify-between text-xs mb-1">
              <span class="font-medium text-slate-700">{{ w.warehouseName }}</span>
              <span class="text-slate-500">{{ formatNumber(w.totalQuantity) }} units ({{ formatCurrency(w.totalValue) }})</span>
            </div>
            <div class="w-full h-3 bg-slate-100 rounded overflow-hidden">
              <div
                class="h-full bg-slate-800 rounded transition-all"
                :style="{ width: Math.round((w.totalQuantity / maxWarehouseQty) * 100) + '%' }"
              ></div>
            </div>
          </div>
        </div>
      </div>

      <div class="bg-white border border-slate-200 rounded-lg p-5">
        <h3 class="text-sm font-semibold text-slate-800 mb-4">Purchases vs Completed Sales Value</h3>
        <svg viewBox="0 0 360 190" class="w-full h-48" role="img" aria-label="Purchases vs sales value chart">
          <line x1="30" y1="160" x2="330" y2="160" stroke="#cbd5e1" stroke-width="1" />
          <line x1="30" y1="20" x2="30" y2="160" stroke="#cbd5e1" stroke-width="1" />

          <rect
            x="80"
            :y="160 - purchaseBarHeight"
            width="64"
            :height="purchaseBarHeight"
            fill="#334155"
            rx="3"
          />
          <text x="112" y="178" text-anchor="middle" font-size="12" fill="#334155">Purchases</text>
          <text
            x="112"
            :y="Math.max(14, 152 - purchaseBarHeight)"
            text-anchor="middle"
            font-size="11"
            fill="#475569"
          >
            {{ formatCurrency(dashboard.purchaseSummary.totalValue) }}
          </text>

          <rect
            x="216"
            :y="160 - salesBarHeight"
            width="64"
            :height="salesBarHeight"
            fill="#2563eb"
            rx="3"
          />
          <text x="248" y="178" text-anchor="middle" font-size="12" fill="#334155">Sales</text>
          <text
            x="248"
            :y="Math.max(14, 152 - salesBarHeight)"
            text-anchor="middle"
            font-size="11"
            fill="#475569"
          >
            {{ formatCurrency(dashboard.salesSummary.totalValue) }}
          </text>
        </svg>
      </div>
    </section>

    <!-- Live alerts preview -->
    <section class="grid grid-cols-1 lg:grid-cols-2 gap-4">
      <div class="bg-white border border-slate-200 rounded-lg overflow-hidden">
        <div class="flex items-center justify-between px-5 py-3 border-b border-slate-200">
          <h3 class="text-sm font-semibold text-slate-800">Low Stock Alerts</h3>
          <router-link to="/alerts" class="text-xs text-blue-600 hover:underline">View all</router-link>
        </div>
        <div class="overflow-x-auto">
          <table class="w-full text-sm text-left">
            <thead class="bg-slate-50 text-slate-500 text-xs">
              <tr>
                <th class="px-4 py-2">Product</th>
                <th class="px-4 py-2">Available</th>
                <th class="px-4 py-2">Reorder At</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in dashboard.lowStockProducts.slice(0, 5)" :key="item.product.id" class="border-t border-slate-100">
                <td class="px-4 py-2 font-medium text-slate-800">{{ item.product.name }}</td>
                <td class="px-4 py-2 text-red-600">{{ formatNumber(item.totalStock) }}</td>
                <td class="px-4 py-2 text-slate-600">{{ formatNumber(item.product.reorderLevel) }}</td>
              </tr>
              <tr v-if="dashboard.lowStockProducts.length === 0">
                <td colspan="3" class="px-4 py-5 text-center text-slate-500">No low stock items.</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <div class="bg-white border border-slate-200 rounded-lg overflow-hidden">
        <div class="flex items-center justify-between px-5 py-3 border-b border-slate-200">
          <h3 class="text-sm font-semibold text-slate-800">Near Expiry (Next 30 Days)</h3>
          <router-link to="/alerts" class="text-xs text-blue-600 hover:underline">View all</router-link>
        </div>
        <div class="overflow-x-auto">
          <table class="w-full text-sm text-left">
            <thead class="bg-slate-50 text-slate-500 text-xs">
              <tr>
                <th class="px-4 py-2">Product / Batch</th>
                <th class="px-4 py-2">Warehouse</th>
                <th class="px-4 py-2">Expiry</th>
                <th class="px-4 py-2">Qty</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in dashboard.nearExpiryBatches.slice(0, 5)" :key="item.stockId" class="border-t border-slate-100">
                <td class="px-4 py-2">
                  <div class="font-medium text-slate-800">{{ item.productName }}</div>
                  <div class="text-xs text-slate-500">{{ item.batchNumber }}</div>
                </td>
                <td class="px-4 py-2 text-slate-600">{{ item.warehouseName }}</td>
                <td class="px-4 py-2 text-amber-700">{{ item.expiryDate }} ({{ item.daysUntilExpiry }}d)</td>
                <td class="px-4 py-2 text-slate-700">{{ formatNumber(item.quantity) }}</td>
              </tr>
              <tr v-if="dashboard.nearExpiryBatches.length === 0">
                <td colspan="4" class="px-4 py-5 text-center text-slate-500">No batches expiring soon.</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </section>

    <!-- Recent movements -->
    <section class="bg-white border border-slate-200 rounded-lg overflow-hidden">
      <div class="flex items-center justify-between px-5 py-3 border-b border-slate-200">
        <h3 class="text-sm font-semibold text-slate-800">Recent Stock Movements</h3>
        <router-link to="/movements" class="text-xs text-blue-600 hover:underline">Full ledger</router-link>
      </div>
      <div class="overflow-x-auto">
        <table class="w-full text-sm text-left">
          <thead class="bg-slate-50 text-slate-500 text-xs">
            <tr>
              <th class="px-4 py-2.5">Product</th>
              <th class="px-4 py-2.5">Warehouse</th>
              <th class="px-4 py-2.5">Batch</th>
              <th class="px-4 py-2.5">Type</th>
              <th class="px-4 py-2.5">Quantity</th>
              <th class="px-4 py-2.5">Date</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="m in dashboard.recentMovements" :key="m.id" class="border-t border-slate-100">
              <td class="px-4 py-2.5 font-medium text-slate-800">{{ m.product?.name }}</td>
              <td class="px-4 py-2.5 text-slate-600">{{ m.warehouse?.name }}</td>
              <td class="px-4 py-2.5 text-slate-600">{{ m.batch?.batchNumber || '-' }}</td>
              <td class="px-4 py-2.5 text-slate-700">{{ m.movementType }}</td>
              <td class="px-4 py-2.5 text-slate-800">{{ formatNumber(m.quantity) }}</td>
              <td class="px-4 py-2.5 text-slate-500">{{ formatDateTime(m.movementDate) }}</td>
            </tr>
            <tr v-if="dashboard.recentMovements.length === 0">
              <td colspan="6" class="px-4 py-6 text-center text-slate-500">No recent stock movements.</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </div>
</template>
