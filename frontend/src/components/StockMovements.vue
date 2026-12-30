<script setup lang="ts">
// ledger view
import { onMounted, ref } from 'vue'
import api, { extractErrorMessage } from '../services/api'
import type { MovementType, PageResponse, StockMovement, Warehouse } from '../types'
import { formatDateTime, formatNumber } from '../utils/format'
import PaginationBar from './PaginationBar.vue'

const movements = ref<StockMovement[]>([])
const warehouses = ref<Warehouse[]>([])

const page = ref(0)
const size = ref(15)
const totalPages = ref(0)
const totalElements = ref(0)
const search = ref('')
const warehouseFilter = ref<number | ''>('')
const typeFilter = ref<MovementType | ''>('')
const startDate = ref('')
const endDate = ref('')
const sort = ref('movementDate,desc')
const error = ref('')

const movementTypes: MovementType[] = [
  'PURCHASE',
  'SALE',
  'TRANSFER_OUT',
  'TRANSFER_IN',
  'ADJUSTMENT_IN',
  'ADJUSTMENT_OUT'
]

const loadWarehouses = async () => {
  const res = await api.get<PageResponse<Warehouse>>('/warehouses', { params: { size: 200, sort: 'name,asc' } })
  warehouses.value = res.data.content
}

const loadMovements = async () => {
  error.value = ''
  try {
    const response = await api.get<PageResponse<StockMovement>>('/stock-movements', {
      params: {
        page: page.value,
        size: size.value,
        sort: sort.value,
        search: search.value || undefined,
        warehouseId: warehouseFilter.value || undefined,
        movementType: typeFilter.value || undefined,
        startDate: startDate.value || undefined,
        endDate: endDate.value || undefined
      }
    })
    movements.value = response.data.content
    totalPages.value = response.data.totalPages
    totalElements.value = response.data.totalElements
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load stock movements')
  }
}

const applyFilters = () => {
  page.value = 0
  loadMovements()
}

onMounted(async () => {
  try {
    await loadWarehouses()
    await loadMovements()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load ledger data')
  }
})
</script>

<template>
  <div class="space-y-4">
    <p class="text-sm text-slate-600">Insert-only audit ledger of every inventory change.</p>

    <div v-if="error" class="px-4 py-3 rounded border border-red-200 bg-red-50 text-red-700 text-sm">{{ error }}</div>

    <div class="bg-white border border-slate-200 rounded-lg p-4 flex flex-wrap items-center gap-3">
      <input
        v-model="search"
        @keyup.enter="applyFilters"
        placeholder="Search product, batch, warehouse, reason"
        class="border border-slate-300 rounded px-3 py-1.5 text-sm flex-1 min-w-[200px]"
      />
      <select v-model="warehouseFilter" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="">All warehouses</option>
        <option v-for="w in warehouses" :key="w.id" :value="w.id">{{ w.name }}</option>
      </select>
      <select v-model="typeFilter" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="">All types</option>
        <option v-for="t in movementTypes" :key="t" :value="t">{{ t }}</option>
      </select>
      <input v-model="startDate" type="date" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm" />
      <input v-model="endDate" type="date" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm" />
      <select v-model="sort" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="movementDate,desc">Newest first</option>
        <option value="movementDate,asc">Oldest first</option>
        <option value="quantity,desc">Quantity (high to low)</option>
      </select>
      <button @click="applyFilters" class="px-4 py-1.5 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">
        Filter
      </button>
    </div>

    <div class="bg-white border border-slate-200 rounded-lg overflow-hidden">
      <div class="overflow-x-auto">
        <table class="w-full text-sm text-left">
          <thead class="bg-slate-50 text-slate-500 text-xs">
            <tr>
              <th class="px-4 py-3">ID</th>
              <th class="px-4 py-3">Date</th>
              <th class="px-4 py-3">Type</th>
              <th class="px-4 py-3">Product</th>
              <th class="px-4 py-3">Warehouse</th>
              <th class="px-4 py-3">Batch</th>
              <th class="px-4 py-3">Quantity</th>
              <th class="px-4 py-3">Reason</th>
              <th class="px-4 py-3">User</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="m in movements" :key="m.id" class="border-t border-slate-100">
              <td class="px-4 py-3 text-slate-500">{{ m.id }}</td>
              <td class="px-4 py-3 text-slate-600 whitespace-nowrap">{{ formatDateTime(m.movementDate) }}</td>
              <td class="px-4 py-3 font-medium text-slate-800">{{ m.movementType }}</td>
              <td class="px-4 py-3 text-slate-800">{{ m.product?.name }}</td>
              <td class="px-4 py-3 text-slate-600">{{ m.warehouse?.name }}</td>
              <td class="px-4 py-3 text-slate-600">{{ m.batch?.batchNumber || '-' }}</td>
              <td class="px-4 py-3 font-medium text-slate-900">{{ formatNumber(m.quantity) }}</td>
              <td class="px-4 py-3 text-slate-600">{{ m.reason || '-' }}</td>
              <td class="px-4 py-3 text-slate-500">{{ m.createdBy?.fullName || '-' }}</td>
            </tr>
            <tr v-if="movements.length === 0">
              <td colspan="9" class="px-4 py-8 text-center text-slate-500">No stock movements found.</td>
            </tr>
          </tbody>
        </table>
      </div>
      <PaginationBar
        :page="page"
        :total-pages="totalPages"
        :total-elements="totalElements"
        :size="size"
        @update:page="(v) => { page = v; loadMovements() }"
        @update:size="(v) => { size = v; page = 0; loadMovements() }"
      />
    </div>
  </div>
</template>
