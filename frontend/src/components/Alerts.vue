<script setup lang="ts">
import { onMounted, ref } from 'vue'
import api, { extractErrorMessage } from '../services/api'
import type { LowStockAlert, NearExpiryAlert } from '../types'
import { formatNumber } from '../utils/format'

const lowStock = ref<LowStockAlert[]>([])
const nearExpiry = ref<NearExpiryAlert[]>([])
const expired = ref<NearExpiryAlert[]>([])
const days = ref(30)
const loading = ref(false)
const error = ref('')

const loadAlerts = async () => {
  loading.value = true
  error.value = ''
  try {
    const [lowRes, nearRes, expRes] = await Promise.all([
      api.get<LowStockAlert[]>('/alerts/low-stock'),
      api.get<NearExpiryAlert[]>('/alerts/near-expiry', { params: { days: days.value } }),
      api.get<NearExpiryAlert[]>('/alerts/expired')
    ])
    lowStock.value = lowRes.data
    nearExpiry.value = nearRes.data
    expired.value = expRes.data
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load alerts')
  } finally {
    loading.value = false
  }
}

onMounted(loadAlerts)
</script>

<template>
  <div class="space-y-6">
    <div class="flex flex-wrap items-center justify-between gap-3">
      <div class="flex items-center gap-2 text-sm">
        <label class="text-slate-600">Near-expiry window:</label>
        <select v-model.number="days" @change="loadAlerts" class="border border-slate-300 rounded px-2.5 py-1.5 bg-white">
          <option :value="7">Next 7 days</option>
          <option :value="30">Next 30 days</option>
          <option :value="60">Next 60 days</option>
          <option :value="90">Next 90 days</option>
        </select>
      </div>
      <button
        @click="loadAlerts"
        :disabled="loading"
        class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800 disabled:opacity-50"
      >
        Refresh Alerts
      </button>
    </div>

    <div v-if="error" class="px-4 py-3 rounded border border-red-200 bg-red-50 text-red-700 text-sm">
      {{ error }}
    </div>

    <!-- Low Stock -->
    <section class="bg-white border border-slate-200 rounded-lg overflow-hidden">
      <div class="px-5 py-3 border-b border-slate-200 flex items-center justify-between">
        <h3 class="text-sm font-semibold text-slate-800">Low Stock Products</h3>
        <span class="text-xs text-slate-500">{{ lowStock.length }} items</span>
      </div>
      <div class="overflow-x-auto">
        <table class="w-full text-sm text-left">
          <thead class="bg-slate-50 text-slate-500 text-xs">
            <tr>
              <th class="px-4 py-2.5">Product</th>
              <th class="px-4 py-2.5">SKU</th>
              <th class="px-4 py-2.5">Available Stock</th>
              <th class="px-4 py-2.5">Reorder Level</th>
              <th class="px-4 py-2.5">Shortfall</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in lowStock" :key="item.product.id" class="border-t border-slate-100">
              <td class="px-4 py-2.5 font-medium text-slate-800">{{ item.product.name }}</td>
              <td class="px-4 py-2.5 text-slate-600">{{ item.product.sku }}</td>
              <td class="px-4 py-2.5 text-red-600 font-medium">{{ formatNumber(item.totalStock) }}</td>
              <td class="px-4 py-2.5 text-slate-600">{{ formatNumber(item.product.reorderLevel) }}</td>
              <td class="px-4 py-2.5 text-slate-700">{{ formatNumber(item.product.reorderLevel - item.totalStock) }}</td>
            </tr>
            <tr v-if="lowStock.length === 0">
              <td colspan="5" class="px-4 py-6 text-center text-slate-500">No low stock alerts.</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <!-- Near Expiry -->
    <section class="bg-white border border-slate-200 rounded-lg overflow-hidden">
      <div class="px-5 py-3 border-b border-slate-200 flex items-center justify-between">
        <h3 class="text-sm font-semibold text-slate-800">Near Expiry Batches (Next {{ days }} Days)</h3>
        <span class="text-xs text-slate-500">{{ nearExpiry.length }} batches</span>
      </div>
      <div class="overflow-x-auto">
        <table class="w-full text-sm text-left">
          <thead class="bg-slate-50 text-slate-500 text-xs">
            <tr>
              <th class="px-4 py-2.5">Product</th>
              <th class="px-4 py-2.5">Batch</th>
              <th class="px-4 py-2.5">Warehouse</th>
              <th class="px-4 py-2.5">Quantity</th>
              <th class="px-4 py-2.5">Expiry Date</th>
              <th class="px-4 py-2.5">Days Left</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in nearExpiry" :key="item.stockId" class="border-t border-slate-100">
              <td class="px-4 py-2.5 font-medium text-slate-800">{{ item.productName }}</td>
              <td class="px-4 py-2.5 text-slate-600">{{ item.batchNumber }}</td>
              <td class="px-4 py-2.5 text-slate-600">{{ item.warehouseName }}</td>
              <td class="px-4 py-2.5 text-slate-700">{{ formatNumber(item.quantity) }}</td>
              <td class="px-4 py-2.5 text-amber-700">{{ item.expiryDate }}</td>
              <td class="px-4 py-2.5 text-amber-700 font-medium">{{ item.daysUntilExpiry }}</td>
            </tr>
            <tr v-if="nearExpiry.length === 0">
              <td colspan="6" class="px-4 py-6 text-center text-slate-500">No batches expiring within {{ days }} days.</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <!-- Expired -->
    <section class="bg-white border border-slate-200 rounded-lg overflow-hidden">
      <div class="px-5 py-3 border-b border-slate-200 flex items-center justify-between">
        <h3 class="text-sm font-semibold text-slate-800">Expired Stock Still in Warehouses</h3>
        <span class="text-xs text-slate-500">{{ expired.length }} batches</span>
      </div>
      <div class="overflow-x-auto">
        <table class="w-full text-sm text-left">
          <thead class="bg-slate-50 text-slate-500 text-xs">
            <tr>
              <th class="px-4 py-2.5">Product</th>
              <th class="px-4 py-2.5">Batch</th>
              <th class="px-4 py-2.5">Warehouse</th>
              <th class="px-4 py-2.5">Quantity</th>
              <th class="px-4 py-2.5">Expired On</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in expired" :key="item.stockId" class="border-t border-slate-100">
              <td class="px-4 py-2.5 font-medium text-slate-800">{{ item.productName }}</td>
              <td class="px-4 py-2.5 text-slate-600">{{ item.batchNumber }}</td>
              <td class="px-4 py-2.5 text-slate-600">{{ item.warehouseName }}</td>
              <td class="px-4 py-2.5 text-red-600 font-medium">{{ formatNumber(item.quantity) }}</td>
              <td class="px-4 py-2.5 text-red-600">{{ item.expiryDate }}</td>
            </tr>
            <tr v-if="expired.length === 0">
              <td colspan="5" class="px-4 py-6 text-center text-slate-500">No expired stock found.</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </div>
</template>
