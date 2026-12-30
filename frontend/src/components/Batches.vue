<script setup lang="ts">
// batches page
import { onMounted, ref } from 'vue'
import api, { extractErrorMessage } from '../services/api'
import { useAuthStore } from '../stores/auth'
import type { PageResponse, Product, ProductBatch } from '../types'
import { formatCurrency } from '../utils/format'
import PaginationBar from './PaginationBar.vue'

const auth = useAuthStore()
const batches = ref<ProductBatch[]>([])
const products = ref<Product[]>([])

const page = ref(0)
const size = ref(10)
const totalPages = ref(0)
const totalElements = ref(0)
const search = ref('')
const productFilter = ref<number | ''>('')
const expiryFilter = ref('')
const sort = ref('expiryDate,asc')

const showForm = ref(false)
const editId = ref<number | null>(null)
const error = ref('')
const success = ref('')

const form = ref({
  batchNumber: '',
  manufacturingDate: '',
  expiryDate: '',
  purchasePrice: 0,
  product: { id: 0 }
})

const loadProducts = async () => {
  const res = await api.get<PageResponse<Product>>('/products', { params: { size: 200, sort: 'name,asc' } })
  products.value = res.data.content
}

const loadBatches = async () => {
  error.value = ''
  try {
    const res = await api.get<PageResponse<ProductBatch>>('/batches', {
      params: {
        page: page.value,
        size: size.value,
        sort: sort.value,
        search: search.value || undefined,
        productId: productFilter.value || undefined,
        expiryStatus: expiryFilter.value || undefined
      }
    })
    batches.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load batches')
  }
}

const applyFilters = () => {
  page.value = 0
  loadBatches()
}

const resetForm = () => {
  form.value = { batchNumber: '', manufacturingDate: '', expiryDate: '', purchasePrice: 0, product: { id: 0 } }
  editId.value = null
  showForm.value = false
}

const saveBatch = async () => {
  error.value = ''
  success.value = ''
  const payload = {
    ...form.value,
    manufacturingDate: form.value.manufacturingDate || null,
    expiryDate: form.value.expiryDate || null
  }
  try {
    if (editId.value) {
      await api.put(`/batches/${editId.value}`, payload)
      success.value = 'Batch updated.'
    } else {
      await api.post('/batches', payload)
      success.value = 'Batch added.'
    }
    resetForm()
    await loadBatches()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not save batch')
  }
}

const editBatch = (batch: ProductBatch) => {
  editId.value = batch.id
  form.value = {
    batchNumber: batch.batchNumber,
    manufacturingDate: batch.manufacturingDate || '',
    expiryDate: batch.expiryDate || '',
    purchasePrice: Number(batch.purchasePrice),
    product: { id: batch.product.id }
  }
  showForm.value = true
}

const deleteBatch = async (id: number) => {
  if (!confirm('Delete this batch?')) return
  error.value = ''
  success.value = ''
  try {
    await api.delete(`/batches/${id}`)
    success.value = 'Batch deleted.'
    await loadBatches()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not delete batch')
  }
}

onMounted(async () => {
  try {
    await loadProducts()
    await loadBatches()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load batches')
  }
})
</script>

<template>
  <div class="space-y-4">
    <div class="flex flex-wrap items-center justify-between gap-3">
      <p class="text-sm text-slate-600">Track batch numbers, expiry dates, and unit purchase costs.</p>
      <button @click="showForm = true" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">
        Add Batch
      </button>
    </div>

    <div v-if="error" class="px-4 py-3 rounded border border-red-200 bg-red-50 text-red-700 text-sm">{{ error }}</div>
    <div v-if="success" class="px-4 py-3 rounded border border-emerald-200 bg-emerald-50 text-emerald-700 text-sm">{{ success }}</div>

    <form v-if="showForm" @submit.prevent="saveBatch" class="bg-white border border-slate-200 rounded-lg p-5 grid grid-cols-1 md:grid-cols-2 gap-4">
      <h3 class="md:col-span-2 text-base font-semibold text-slate-800">{{ editId ? 'Edit Batch' : 'New Batch' }}</h3>
      <input v-model="form.batchNumber" placeholder="Batch Number" required class="border border-slate-300 rounded px-3 py-2 text-sm" />
      <select v-model.number="form.product.id" required class="border border-slate-300 rounded px-3 py-2 text-sm bg-white">
        <option :value="0" disabled>Select Product</option>
        <option v-for="p in products" :key="p.id" :value="p.id">{{ p.name }}</option>
      </select>
      <div>
        <label class="block text-xs text-slate-600 mb-1">Manufacturing Date</label>
        <input v-model="form.manufacturingDate" type="date" class="w-full border border-slate-300 rounded px-3 py-2 text-sm" />
      </div>
      <div>
        <label class="block text-xs text-slate-600 mb-1">Expiry Date (optional)</label>
        <input v-model="form.expiryDate" type="date" class="w-full border border-slate-300 rounded px-3 py-2 text-sm" />
      </div>
      <div>
        <label class="block text-xs text-slate-600 mb-1">Purchase Price</label>
        <input v-model.number="form.purchasePrice" type="number" min="0" step="0.01" required class="w-full border border-slate-300 rounded px-3 py-2 text-sm" />
      </div>
      <div class="md:col-span-2 flex gap-2">
        <button type="submit" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">Save</button>
        <button type="button" @click="resetForm" class="px-4 py-2 rounded border border-slate-300 text-sm">Cancel</button>
      </div>
    </form>

    <div class="bg-white border border-slate-200 rounded-lg p-4 flex flex-wrap items-center gap-3">
      <input
        v-model="search"
        @keyup.enter="applyFilters"
        placeholder="Search batch number, product, SKU"
        class="border border-slate-300 rounded px-3 py-1.5 text-sm flex-1 min-w-[200px]"
      />
      <select v-model="productFilter" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="">All products</option>
        <option v-for="p in products" :key="p.id" :value="p.id">{{ p.name }}</option>
      </select>
      <select v-model="expiryFilter" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="">All expiry statuses</option>
        <option value="VALID">Valid</option>
        <option value="NEAR_EXPIRY">Near expiry (30 days)</option>
        <option value="EXPIRED">Expired</option>
      </select>
      <select v-model="sort" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="expiryDate,asc">Expiry (earliest first)</option>
        <option value="expiryDate,desc">Expiry (latest first)</option>
        <option value="batchNumber,asc">Batch number (A-Z)</option>
        <option value="purchasePrice,desc">Price (high to low)</option>
      </select>
      <button @click="applyFilters" class="px-4 py-1.5 rounded bg-slate-900 text-white text-sm">Search</button>
    </div>

    <div class="bg-white border border-slate-200 rounded-lg overflow-hidden">
      <div class="overflow-x-auto">
        <table class="w-full text-sm text-left">
          <thead class="bg-slate-50 text-slate-500 text-xs">
            <tr>
              <th class="px-4 py-3">Batch Number</th>
              <th class="px-4 py-3">Product</th>
              <th class="px-4 py-3">Manufacturing Date</th>
              <th class="px-4 py-3">Expiry Date</th>
              <th class="px-4 py-3">Purchase Price</th>
              <th class="px-4 py-3">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="b in batches" :key="b.id" class="border-t border-slate-100">
              <td class="px-4 py-3 font-medium text-slate-800">{{ b.batchNumber }}</td>
              <td class="px-4 py-3 text-slate-700">{{ b.product?.name }}</td>
              <td class="px-4 py-3 text-slate-600">{{ b.manufacturingDate || '-' }}</td>
              <td class="px-4 py-3 text-slate-600">{{ b.expiryDate || 'None' }}</td>
              <td class="px-4 py-3 text-slate-700">{{ formatCurrency(b.purchasePrice) }}</td>
              <td class="px-4 py-3 whitespace-nowrap space-x-3">
                <button @click="editBatch(b)" class="text-blue-600 hover:underline">Edit</button>
                <button v-if="auth.isAdmin" @click="deleteBatch(b.id)" class="text-red-600 hover:underline">Delete</button>
              </td>
            </tr>
            <tr v-if="batches.length === 0">
              <td colspan="6" class="px-4 py-8 text-center text-slate-500">No batches found.</td>
            </tr>
          </tbody>
        </table>
      </div>
      <PaginationBar
        :page="page"
        :total-pages="totalPages"
        :total-elements="totalElements"
        :size="size"
        @update:page="(v) => { page = v; loadBatches() }"
        @update:size="(v) => { size = v; page = 0; loadBatches() }"
      />
    </div>
  </div>
</template>
