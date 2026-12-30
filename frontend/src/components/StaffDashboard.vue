<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import api, { extractErrorMessage } from '../services/api'
import type { StaffDashboardData } from '../types'
import { formatDateTime, formatNumber } from '../utils/format'

const dashboard = ref<StaffDashboardData>({
  availableStock: 0,
  expiredStock: 0,
  pendingPurchaseOrders: 0,
  pendingSalesOrders: 0,
  warehouseStock: [],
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
    const response = await api.get<StaffDashboardData>('/dashboard/staff')
    dashboard.value = response.data
    lastUpdated.value = new Date().toLocaleTimeString('en-IN')
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load staff dashboard')
  } finally {
    loading.value = false
  }
}

const maxWarehouseQty = computed(() => {
  const max = Math.max(...dashboard.value.warehouseStock.map((w) => w.totalQuantity), 0)
  return max > 0 ? max : 1
})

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
      <span>Staff operations view | Auto-refreshes every 30 seconds<span v-if="lastUpdated"> | Last updated: {{ lastUpdated }}</span></span>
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

    <!-- Operational KPIs (no financial metrics) -->
    <section class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
      <div class="bg-white border border-slate-200 rounded-lg p-5">
        <p class="text-xs uppercase tracking-wide text-slate-500">Available Stock</p>
        <p class="text-2xl font-semibold text-slate-900 mt-2">{{ formatNumber(dashboard.availableStock) }}</p>
        <p class="text-xs mt-1" :class="dashboard.expiredStock > 0 ? 'text-red-600' : 'text-slate-500'">
          Expired units: {{ formatNumber(dashboard.expiredStock) }}
        </p>
      </div>

      <div class="bg-white border border-slate-200 rounded-lg p-5">
        <p class="text-xs uppercase tracking-wide text-slate-500">Purchases To Receive</p>
        <p class="text-2xl font-semibold text-amber-700 mt-2">{{ formatNumber(dashboard.pendingPurchaseOrders) }}</p>
        <router-link to="/purchases" class="text-xs text-blue-600 hover:underline mt-1 inline-block">
          Open Purchases
        </router-link>
      </div>

      <div class="bg-white border border-slate-200 rounded-lg p-5">
        <p class="text-xs uppercase tracking-wide text-slate-500">Sales To Dispatch</p>
        <p class="text-2xl font-semibold text-blue-700 mt-2">{{ formatNumber(dashboard.pendingSalesOrders) }}</p>
        <router-link to="/sales" class="text-xs text-blue-600 hover:underline mt-1 inline-block">
          Open Sales
        </router-link>
      </div>

      <div class="bg-white border border-slate-200 rounded-lg p-5">
        <p class="text-xs uppercase tracking-wide text-slate-500">Open Alerts</p>
        <p class="text-2xl font-semibold text-slate-900 mt-2">
          {{ dashboard.lowStockProducts.length + dashboard.nearExpiryBatches.length }}
        </p>
        <p class="text-xs text-slate-500 mt-1">
          {{ dashboard.lowStockProducts.length }} low stock | {{ dashboard.nearExpiryBatches.length }} near expiry
        </p>
      </div>
    </section>

    <!-- Quick actions -->
    <section class="bg-white border border-slate-200 rounded-lg p-5">
      <h3 class="text-sm font-semibold text-slate-800 mb-3">Quick Actions</h3>
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3 text-sm">
        <router-link to="/purchases" class="border border-slate-200 rounded-md px-4 py-3 hover:bg-slate-50">
          <div class="font-medium text-slate-900">Receive Purchase</div>
          <div class="text-xs text-slate-500 mt-0.5">Add received stock and batches</div>
        </router-link>
        <router-link to="/sales" class="border border-slate-200 rounded-md px-4 py-3 hover:bg-slate-50">
          <div class="font-medium text-slate-900">Complete Sale</div>
          <div class="text-xs text-slate-500 mt-0.5">Dispatch earliest-expiring stock</div>
        </router-link>
        <router-link to="/stock" class="border border-slate-200 rounded-md px-4 py-3 hover:bg-slate-50">
          <div class="font-medium text-slate-900">Transfer or Adjust</div>
          <div class="text-xs text-slate-500 mt-0.5">Move stock or log adjustment</div>
        </router-link>
        <router-link to="/alerts" class="border border-slate-200 rounded-md px-4 py-3 hover:bg-slate-50">
          <div class="font-medium text-slate-900">Check Alerts</div>
          <div class="text-xs text-slate-500 mt-0.5">Review low and expiring stock</div>
        </router-link>
      </div>
    </section>

    <!-- Warehouse quantities only -->
    <section class="bg-white border border-slate-200 rounded-lg p-5">
      <h3 class="text-sm font-semibold text-slate-800 mb-4">Available Units by Warehouse</h3>
      <div v-if="dashboard.warehouseStock.length === 0" class="text-sm text-slate-500 py-6 text-center">
        No warehouse stock records yet.
      </div>
      <div v-else class="space-y-4">
        <div v-for="w in dashboard.warehouseStock" :key="w.warehouseId">
          <div class="flex justify-between text-xs mb-1">
            <span class="font-medium text-slate-700">{{ w.warehouseName }}</span>
            <span class="text-slate-500">{{ formatNumber(w.totalQuantity) }} units</span>
          </div>
          <div class="w-full h-3 bg-slate-100 rounded overflow-hidden">
            <div
              class="h-full bg-blue-600 rounded transition-all"
              :style="{ width: Math.round((w.totalQuantity / maxWarehouseQty) * 100) + '%' }"
            ></div>
          </div>
        </div>
      </div>
    </section>

    <!-- Live alerts -->
    <section class="grid grid-cols-1 lg:grid-cols-2 gap-4">
      <div class="bg-white border border-slate-200 rounded-lg overflow-hidden">
        <div class="flex items-center justify-between px-5 py-3 border-b border-slate-200">
          <h3 class="text-sm font-semibold text-slate-800">Low Stock Items</h3>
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
          <h3 class="text-sm font-semibold text-slate-800">Expiring Within 30 Days</h3>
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
              <th class="px-4 py-2.5">Type</th>
              <th class="px-4 py-2.5">Quantity</th>
              <th class="px-4 py-2.5">Date</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="m in dashboard.recentMovements" :key="m.id" class="border-t border-slate-100">
              <td class="px-4 py-2.5 font-medium text-slate-800">{{ m.product?.name }}</td>
              <td class="px-4 py-2.5 text-slate-600">{{ m.warehouse?.name }}</td>
              <td class="px-4 py-2.5 text-slate-700">{{ m.movementType }}</td>
              <td class="px-4 py-2.5 text-slate-800">{{ formatNumber(m.quantity) }}</td>
              <td class="px-4 py-2.5 text-slate-500">{{ formatDateTime(m.movementDate) }}</td>
            </tr>
            <tr v-if="dashboard.recentMovements.length === 0">
              <td colspan="5" class="px-4 py-6 text-center text-slate-500">No recent stock movements.</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </div>
</template>
