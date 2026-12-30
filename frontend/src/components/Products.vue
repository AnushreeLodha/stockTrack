<script setup lang="ts">
// products page
import { onMounted, ref } from 'vue'
import api, { extractErrorMessage } from '../services/api'
import { useAuthStore } from '../stores/auth'
import type { Category, PageResponse, Product } from '../types'
import PaginationBar from './PaginationBar.vue'

const auth = useAuthStore()
const products = ref<Product[]>([])
const categories = ref<Category[]>([])

const page = ref(0)
const size = ref(10)
const totalPages = ref(0)
const totalElements = ref(0)
const search = ref('')
const categoryFilter = ref<number | ''>('')
const sort = ref('name,asc')

const showForm = ref(false)
const editId = ref<number | null>(null)
const error = ref('')
const success = ref('')

const form = ref({
  name: '',
  sku: '',
  description: '',
  unit: 'Piece',
  reorderLevel: 5,
  category: { id: 0 }
})

const loadCategories = async () => {
  const res = await api.get<PageResponse<Category>>('/categories', { params: { size: 200, sort: 'name,asc' } })
  categories.value = res.data.content
}

const loadProducts = async () => {
  error.value = ''
  try {
    const res = await api.get<PageResponse<Product>>('/products', {
      params: {
        page: page.value,
        size: size.value,
        sort: sort.value,
        search: search.value || undefined,
        categoryId: categoryFilter.value || undefined
      }
    })
    products.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load products')
  }
}

const applyFilters = () => {
  page.value = 0
  loadProducts()
}

const resetForm = () => {
  form.value = { name: '', sku: '', description: '', unit: 'Piece', reorderLevel: 5, category: { id: 0 } }
  editId.value = null
  showForm.value = false
}

const saveProduct = async () => {
  if (!form.value.category.id) {
    error.value = 'Please select a category.'
    return
  }
  error.value = ''
  success.value = ''
  try {
    if (editId.value) {
      await api.put(`/products/${editId.value}`, form.value)
      success.value = 'Product updated.'
    } else {
      await api.post('/products', form.value)
      success.value = 'Product added.'
    }
    resetForm()
    await loadProducts()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not save product')
  }
}

const editProduct = (product: Product) => {
  editId.value = product.id
  form.value = {
    name: product.name,
    sku: product.sku,
    description: product.description || '',
    unit: product.unit,
    reorderLevel: product.reorderLevel,
    category: { id: product.category.id }
  }
  showForm.value = true
}

const deleteProduct = async (id: number) => {
  if (!confirm('Delete this product?')) return
  error.value = ''
  success.value = ''
  try {
    await api.delete(`/products/${id}`)
    success.value = 'Product deleted.'
    await loadProducts()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not delete product')
  }
}

onMounted(async () => {
  try {
    await loadCategories()
    await loadProducts()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load products')
  }
})
</script>

<template>
  <div class="space-y-4">
    <div class="flex flex-wrap items-center justify-between gap-3">
      <p class="text-sm text-slate-600">
        {{ auth.isAdmin ? 'Manage product catalog and reorder thresholds.' : 'Browse products and reorder thresholds (read-only for Staff).' }}
      </p>
      <button v-if="auth.isAdmin" @click="showForm = true" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">
        Add Product
      </button>
    </div>

    <div v-if="error" class="px-4 py-3 rounded border border-red-200 bg-red-50 text-red-700 text-sm">{{ error }}</div>
    <div v-if="success" class="px-4 py-3 rounded border border-emerald-200 bg-emerald-50 text-emerald-700 text-sm">{{ success }}</div>

    <form v-if="showForm && auth.isAdmin" @submit.prevent="saveProduct" class="bg-white border border-slate-200 rounded-lg p-5 grid grid-cols-1 md:grid-cols-2 gap-4">
      <h3 class="md:col-span-2 text-base font-semibold text-slate-800">{{ editId ? 'Edit Product' : 'New Product' }}</h3>
      <input v-model="form.name" placeholder="Product Name" required class="border border-slate-300 rounded px-3 py-2 text-sm" />
      <input v-model="form.sku" placeholder="SKU" required class="border border-slate-300 rounded px-3 py-2 text-sm" />
      <input v-model="form.description" placeholder="Description" class="border border-slate-300 rounded px-3 py-2 text-sm" />
      <input v-model="form.unit" placeholder="Unit (Piece, Kg, Box)" required class="border border-slate-300 rounded px-3 py-2 text-sm" />
      <input v-model.number="form.reorderLevel" type="number" min="0" placeholder="Reorder Level" required class="border border-slate-300 rounded px-3 py-2 text-sm" />
      <select v-model.number="form.category.id" required class="border border-slate-300 rounded px-3 py-2 text-sm bg-white">
        <option :value="0" disabled>Select Category</option>
        <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
      </select>
      <div class="md:col-span-2 flex gap-2">
        <button type="submit" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">Save</button>
        <button type="button" @click="resetForm" class="px-4 py-2 rounded border border-slate-300 text-sm">Cancel</button>
      </div>
    </form>

    <div class="bg-white border border-slate-200 rounded-lg p-4 flex flex-wrap items-center gap-3">
      <input
        v-model="search"
        @keyup.enter="applyFilters"
        placeholder="Search name, SKU, description"
        class="border border-slate-300 rounded px-3 py-1.5 text-sm flex-1 min-w-[200px]"
      />
      <select v-model="categoryFilter" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="">All categories</option>
        <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
      </select>
      <select v-model="sort" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="name,asc">Name (A-Z)</option>
        <option value="name,desc">Name (Z-A)</option>
        <option value="sku,asc">SKU (A-Z)</option>
        <option value="reorderLevel,desc">Reorder level (high to low)</option>
      </select>
      <button @click="applyFilters" class="px-4 py-1.5 rounded bg-slate-900 text-white text-sm">Search</button>
    </div>

    <div class="bg-white border border-slate-200 rounded-lg overflow-hidden">
      <div class="overflow-x-auto">
        <table class="w-full text-sm text-left">
          <thead class="bg-slate-50 text-slate-500 text-xs">
            <tr>
              <th class="px-4 py-3">Name</th>
              <th class="px-4 py-3">SKU</th>
              <th class="px-4 py-3">Category</th>
              <th class="px-4 py-3">Unit</th>
              <th class="px-4 py-3">Reorder Level</th>
              <th v-if="auth.isAdmin" class="px-4 py-3">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="p in products" :key="p.id" class="border-t border-slate-100">
              <td class="px-4 py-3 font-medium text-slate-800">{{ p.name }}</td>
              <td class="px-4 py-3 text-slate-600">{{ p.sku }}</td>
              <td class="px-4 py-3 text-slate-600">{{ p.category?.name }}</td>
              <td class="px-4 py-3 text-slate-600">{{ p.unit }}</td>
              <td class="px-4 py-3 text-slate-600">{{ p.reorderLevel }}</td>
              <td v-if="auth.isAdmin" class="px-4 py-3 whitespace-nowrap space-x-3">
                <button @click="editProduct(p)" class="text-blue-600 hover:underline">Edit</button>
                <button @click="deleteProduct(p.id)" class="text-red-600 hover:underline">Delete</button>
              </td>
            </tr>
            <tr v-if="products.length === 0">
              <td :colspan="auth.isAdmin ? 6 : 5" class="px-4 py-8 text-center text-slate-500">No products found.</td>
            </tr>
          </tbody>
        </table>
      </div>
      <PaginationBar
        :page="page"
        :total-pages="totalPages"
        :total-elements="totalElements"
        :size="size"
        @update:page="(v) => { page = v; loadProducts() }"
        @update:size="(v) => { size = v; page = 0; loadProducts() }"
      />
    </div>
  </div>
</template>
