<script setup lang="ts">
import { onMounted, ref } from 'vue'
import api, { extractErrorMessage } from '../services/api'
import type { PageResponse, Product, Warehouse, WarehouseStock } from '../types'
import { formatCurrency, formatNumber } from '../utils/format'
import PaginationBar from './PaginationBar.vue'

const stocks = ref<WarehouseStock[]>([])
const warehouses = ref<Warehouse[]>([])
const products = ref<Product[]>([])

const page = ref(0)
const size = ref(10)
const totalPages = ref(0)
const totalElements = ref(0)
const search = ref('')
const warehouseFilter = ref<number | ''>('')
const productFilter = ref<number | ''>('')
const inStockOnly = ref(true)
const sort = ref('id,desc')

const error = ref('')
const success = ref('')

// Transfer modal state
const transferTarget = ref<WarehouseStock | null>(null)
const transferDestId = ref<number>(0)
const transferQty = ref<number>(1)

// Adjustment modal state
const adjustTarget = ref<WarehouseStock | null>(null)
const adjustType = ref<'INCREASE' | 'DECREASE'>('INCREASE')
const adjustQty = ref<number>(1)
const adjustReason = ref('')

const loadOptions = async () => {
  const [wRes, pRes] = await Promise.all([
    api.get<PageResponse<Warehouse>>('/warehouses', { params: { size: 200, sort: 'name,asc' } }),
    api.get<PageResponse<Product>>('/products', { params: { size: 200, sort: 'name,asc' } })
  ])
  warehouses.value = wRes.data.content
  products.value = pRes.data.content
}

const loadStock = async () => {
  error.value = ''
  try {
    const response = await api.get<PageResponse<WarehouseStock>>('/warehouse-stock', {
      params: {
        page: page.value,
        size: size.value,
        sort: sort.value,
        search: search.value || undefined,
        warehouseId: warehouseFilter.value || undefined,
        productId: productFilter.value || undefined,
        inStockOnly: inStockOnly.value
      }
    })
    stocks.value = response.data.content
    totalPages.value = response.data.totalPages
    totalElements.value = response.data.totalElements
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load warehouse stock')
  }
}

const applyFilters = () => {
  page.value = 0
  loadStock()
}

const openTransfer = (stock: WarehouseStock) => {
  error.value = ''
  success.value = ''
  transferTarget.value = stock
  const other = warehouses.value.find((w) => w.id !== stock.warehouse.id)
  transferDestId.value = other ? other.id : 0
  transferQty.value = 1
}

const submitTransfer = async () => {
  if (!transferTarget.value) return
  error.value = ''
  success.value = ''
  try {
    await api.post('/transfers', {
      stockId: transferTarget.value.id,
      destinationWarehouseId: transferDestId.value,
      quantity: transferQty.value
    })
    success.value = 'Stock transferred successfully.'
    transferTarget.value = null
    await loadStock()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Transfer failed')
  }
}

const openAdjust = (stock: WarehouseStock) => {
  error.value = ''
  success.value = ''
  adjustTarget.value = stock
  adjustType.value = 'INCREASE'
  adjustQty.value = 1
  adjustReason.value = ''
}

const submitAdjust = async () => {
  if (!adjustTarget.value) return
  error.value = ''
  success.value = ''
  try {
    await api.post('/stock-adjustments', {
      stockId: adjustTarget.value.id,
      type: adjustType.value,
      quantity: adjustQty.value,
      reason: adjustReason.value
    })
    success.value = 'Stock adjusted and recorded in the ledger.'
    adjustTarget.value = null
    await loadStock()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Adjustment failed')
  }
}

onMounted(async () => {
  try {
    await loadOptions()
    await loadStock()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load stock data')
  }
})
</script>

<template>
  <div class="space-y-4">
    <p class="text-sm text-slate-600">
      Stock changes happen through purchase receiving, sales processing, transfers, and manual adjustments so every change is recorded in the ledger.
    </p>

    <div v-if="error" class="px-4 py-3 rounded border border-red-200 bg-red-50 text-red-700 text-sm">{{ error }}</div>
    <div v-if="success" class="px-4 py-3 rounded border border-emerald-200 bg-emerald-50 text-emerald-700 text-sm">{{ success }}</div>

    <!-- Filters -->
    <div class="bg-white border border-slate-200 rounded-lg p-4 flex flex-wrap items-center gap-3">
      <input
        v-model="search"
        @keyup.enter="applyFilters"
        placeholder="Search product, SKU, batch, warehouse"
        class="border border-slate-300 rounded px-3 py-1.5 text-sm flex-1 min-w-[200px]"
      />
      <select v-model="warehouseFilter" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="">All warehouses</option>
        <option v-for="w in warehouses" :key="w.id" :value="w.id">{{ w.name }}</option>
      </select>
      <select v-model="productFilter" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="">All products</option>
        <option v-for="p in products" :key="p.id" :value="p.id">{{ p.name }}</option>
      </select>
      <select v-model="sort" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="id,desc">Newest first</option>
        <option value="quantity,desc">Quantity (high to low)</option>
        <option value="quantity,asc">Quantity (low to high)</option>
        <option value="batch.expiryDate,asc">Expiry (earliest first)</option>
      </select>
      <label class="flex items-center gap-1.5 text-sm text-slate-700">
        <input type="checkbox" v-model="inStockOnly" @change="applyFilters" />
        <span>In stock only</span>
      </label>
      <button @click="applyFilters" class="px-4 py-1.5 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">
        Search
      </button>
    </div>

    <!-- Table -->
    <div class="bg-white border border-slate-200 rounded-lg overflow-hidden">
      <div class="overflow-x-auto">
        <table class="w-full text-sm text-left">
          <thead class="bg-slate-50 text-slate-500 text-xs">
            <tr>
              <th class="px-4 py-3">Warehouse</th>
              <th class="px-4 py-3">Product</th>
              <th class="px-4 py-3">Batch</th>
              <th class="px-4 py-3">Expiry</th>
              <th class="px-4 py-3">Unit Cost</th>
              <th class="px-4 py-3">Quantity</th>
              <th class="px-4 py-3">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="s in stocks" :key="s.id" class="border-t border-slate-100">
              <td class="px-4 py-3 text-slate-800">{{ s.warehouse?.name }}</td>
              <td class="px-4 py-3 font-medium text-slate-800">{{ s.batch?.product?.name }}</td>
              <td class="px-4 py-3 text-slate-600">{{ s.batch?.batchNumber }}</td>
              <td class="px-4 py-3 text-slate-600">{{ s.batch?.expiryDate || 'None' }}</td>
              <td class="px-4 py-3 text-slate-600">{{ formatCurrency(s.batch?.purchasePrice) }}</td>
              <td class="px-4 py-3 font-medium text-slate-900">{{ formatNumber(s.quantity) }}</td>
              <td class="px-4 py-3 whitespace-nowrap space-x-3">
                <button
                  :disabled="s.quantity <= 0 || warehouses.length < 2"
                  @click="openTransfer(s)"
                  class="text-blue-600 hover:underline disabled:opacity-40"
                >
                  Transfer
                </button>
                <button @click="openAdjust(s)" class="text-slate-700 hover:underline">
                  Adjust
                </button>
              </td>
            </tr>
            <tr v-if="stocks.length === 0">
              <td colspan="7" class="px-4 py-8 text-center text-slate-500">No stock records found.</td>
            </tr>
          </tbody>
        </table>
      </div>
      <PaginationBar
        :page="page"
        :total-pages="totalPages"
        :total-elements="totalElements"
        :size="size"
        @update:page="(v) => { page = v; loadStock() }"
        @update:size="(v) => { size = v; page = 0; loadStock() }"
      />
    </div>

    <!-- Transfer Modal -->
    <div v-if="transferTarget" class="fixed inset-0 bg-slate-900/40 flex items-center justify-center p-4 z-50">
      <div class="bg-white border border-slate-200 rounded-lg p-6 w-full max-w-md space-y-4">
        <h3 class="text-lg font-semibold text-slate-900">Transfer Stock</h3>
        <p class="text-sm text-slate-600">
          {{ transferTarget.batch.product.name }} ({{ transferTarget.batch.batchNumber }}) from
          <strong>{{ transferTarget.warehouse.name }}</strong>. Available: {{ transferTarget.quantity }}.
        </p>

        <form @submit.prevent="submitTransfer" class="space-y-3">
          <div>
            <label class="block text-sm text-slate-700 mb-1">Destination Warehouse</label>
            <select v-model.number="transferDestId" required class="w-full border border-slate-300 rounded px-3 py-2 text-sm bg-white">
              <option
                v-for="w in warehouses.filter((x) => x.id !== transferTarget?.warehouse.id)"
                :key="w.id"
                :value="w.id"
              >
                {{ w.name }}
              </option>
            </select>
          </div>
          <div>
            <label class="block text-sm text-slate-700 mb-1">Quantity</label>
            <input
              v-model.number="transferQty"
              type="number"
              min="1"
              :max="transferTarget.quantity"
              required
              class="w-full border border-slate-300 rounded px-3 py-2 text-sm"
            />
          </div>
          <div class="flex justify-end gap-2 pt-2">
            <button type="button" @click="transferTarget = null" class="px-4 py-2 rounded border border-slate-300 text-sm">
              Cancel
            </button>
            <button type="submit" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">
              Confirm Transfer
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Adjustment Modal -->
    <div v-if="adjustTarget" class="fixed inset-0 bg-slate-900/40 flex items-center justify-center p-4 z-50">
      <div class="bg-white border border-slate-200 rounded-lg p-6 w-full max-w-md space-y-4">
        <h3 class="text-lg font-semibold text-slate-900">Manual Stock Adjustment</h3>
        <p class="text-sm text-slate-600">
          {{ adjustTarget.batch.product.name }} ({{ adjustTarget.batch.batchNumber }}) at
          <strong>{{ adjustTarget.warehouse.name }}</strong>. Current quantity: {{ adjustTarget.quantity }}.
        </p>

        <form @submit.prevent="submitAdjust" class="space-y-3">
          <div>
            <label class="block text-sm text-slate-700 mb-1">Adjustment Type</label>
            <select v-model="adjustType" class="w-full border border-slate-300 rounded px-3 py-2 text-sm bg-white">
              <option value="INCREASE">Increase</option>
              <option value="DECREASE">Decrease</option>
            </select>
          </div>
          <div>
            <label class="block text-sm text-slate-700 mb-1">Quantity</label>
            <input
              v-model.number="adjustQty"
              type="number"
              min="1"
              required
              class="w-full border border-slate-300 rounded px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label class="block text-sm text-slate-700 mb-1">Reason (required)</label>
            <textarea
              v-model="adjustReason"
              required
              rows="2"
              placeholder="Damaged goods, physical count correction, etc."
              class="w-full border border-slate-300 rounded px-3 py-2 text-sm"
            ></textarea>
          </div>
          <div class="flex justify-end gap-2 pt-2">
            <button type="button" @click="adjustTarget = null" class="px-4 py-2 rounded border border-slate-300 text-sm">
              Cancel
            </button>
            <button type="submit" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">
              Save Adjustment
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>
