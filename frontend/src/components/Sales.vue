<script setup lang="ts">
// sales orders page
import { onMounted, ref } from 'vue'
import api, { extractErrorMessage } from '../services/api'
import type {
  PageResponse,
  Product,
  SalesOrder,
  SalesOrderItem,
  SalesOrderStatus,
  Warehouse
} from '../types'
import { formatCurrency } from '../utils/format'
import PaginationBar from './PaginationBar.vue'

const orders = ref<SalesOrder[]>([])
const warehouses = ref<Warehouse[]>([])
const products = ref<Product[]>([])

const page = ref(0)
const size = ref(10)
const totalPages = ref(0)
const totalElements = ref(0)
const search = ref('')
const statusFilter = ref<SalesOrderStatus | ''>('')
const warehouseFilter = ref<number | ''>('')
const sort = ref('orderDate,desc')

const showForm = ref(false)
const editId = ref<number | null>(null)
const error = ref('')
const success = ref('')

const form = ref({
  customerName: '',
  orderDate: new Date().toISOString().slice(0, 10),
  warehouse: { id: 0 }
})

const selectedOrder = ref<SalesOrder | null>(null)
const orderItems = ref<SalesOrderItem[]>([])
const itemForm = ref({ product: { id: 0 }, quantity: 1, sellingPrice: 0 })

const loadOptions = async () => {
  const [wRes, pRes] = await Promise.all([
    api.get<PageResponse<Warehouse>>('/warehouses', { params: { size: 200, sort: 'name,asc' } }),
    api.get<PageResponse<Product>>('/products', { params: { size: 200, sort: 'name,asc' } })
  ])
  warehouses.value = wRes.data.content
  products.value = pRes.data.content
}

const loadOrders = async () => {
  error.value = ''
  try {
    const res = await api.get<PageResponse<SalesOrder>>('/sales-orders', {
      params: {
        page: page.value,
        size: size.value,
        sort: sort.value,
        search: search.value || undefined,
        status: statusFilter.value || undefined,
        warehouseId: warehouseFilter.value || undefined
      }
    })
    orders.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load sales orders')
  }
}

const applyFilters = () => {
  page.value = 0
  loadOrders()
}

const resetForm = () => {
  form.value = { customerName: '', orderDate: new Date().toISOString().slice(0, 10), warehouse: { id: 0 } }
  editId.value = null
  showForm.value = false
}

const saveOrder = async () => {
  error.value = ''
  success.value = ''
  try {
    if (editId.value) {
      await api.put(`/sales-orders/${editId.value}`, form.value)
      success.value = 'Sales order updated.'
    } else {
      const res = await api.post<SalesOrder>('/sales-orders', form.value)
      success.value = `Sales order #${res.data.id} created. Add items below.`
      await openItems(res.data)
    }
    resetForm()
    await loadOrders()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not save sales order')
  }
}

const editOrder = (order: SalesOrder) => {
  editId.value = order.id
  form.value = {
    customerName: order.customerName,
    orderDate: order.orderDate,
    warehouse: { id: order.warehouse.id }
  }
  showForm.value = true
}

const deleteOrder = async (id: number) => {
  if (!confirm('Delete this pending sales order?')) return
  error.value = ''
  success.value = ''
  try {
    await api.delete(`/sales-orders/${id}`)
    if (selectedOrder.value?.id === id) selectedOrder.value = null
    success.value = 'Sales order deleted.'
    await loadOrders()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not delete sales order')
  }
}

const openItems = async (order: SalesOrder) => {
  selectedOrder.value = order
  itemForm.value = { product: { id: 0 }, quantity: 1, sellingPrice: 0 }
  try {
    const res = await api.get<SalesOrderItem[]>(`/sales-order-items/order/${order.id}`)
    orderItems.value = res.data
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load order items')
  }
}

const addOrderItem = async () => {
  if (!selectedOrder.value) return
  error.value = ''
  success.value = ''
  try {
    await api.post('/sales-order-items', {
      salesOrder: { id: selectedOrder.value.id },
      product: { id: itemForm.value.product.id },
      quantity: itemForm.value.quantity,
      sellingPrice: itemForm.value.sellingPrice
    })
    itemForm.value = { product: { id: 0 }, quantity: 1, sellingPrice: 0 }
    await openItems(selectedOrder.value)
    success.value = 'Item added to sales order.'
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not add item')
  }
}

const deleteOrderItem = async (itemId: number) => {
  if (!selectedOrder.value) return
  error.value = ''
  try {
    await api.delete(`/sales-order-items/${itemId}`)
    await openItems(selectedOrder.value)
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not remove item')
  }
}

const processSale = async (id: number) => {
  if (!confirm('Complete this sale using earliest-expiring batches first (FEFO)?')) return
  error.value = ''
  success.value = ''
  try {
    await api.post(`/sales/process/${id}`)
    success.value = `Sales order #${id} completed and stock deducted using FEFO.`
    if (selectedOrder.value?.id === id) selectedOrder.value = null
    await loadOrders()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not complete sale')
  }
}

const orderTotal = () => orderItems.value.reduce((sum, i) => sum + i.quantity * Number(i.sellingPrice), 0)

onMounted(async () => {
  try {
    await loadOptions()
    await loadOrders()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load sales')
  }
})
</script>

<template>
  <div class="space-y-4">
    <div class="flex flex-wrap items-center justify-between gap-3">
      <p class="text-sm text-slate-600">Create sales orders and deduct stock from the earliest-expiring batches first.</p>
      <button @click="showForm = true" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">
        New Sales Order
      </button>
    </div>

    <div v-if="error" class="px-4 py-3 rounded border border-red-200 bg-red-50 text-red-700 text-sm">{{ error }}</div>
    <div v-if="success" class="px-4 py-3 rounded border border-emerald-200 bg-emerald-50 text-emerald-700 text-sm">{{ success }}</div>

    <form v-if="showForm" @submit.prevent="saveOrder" class="bg-white border border-slate-200 rounded-lg p-5 grid grid-cols-1 md:grid-cols-3 gap-4">
      <h3 class="md:col-span-3 text-base font-semibold text-slate-800">{{ editId ? 'Edit Sales Order' : 'New Sales Order' }}</h3>
      <div>
        <label class="block text-xs text-slate-600 mb-1">Customer Name</label>
        <input v-model="form.customerName" placeholder="Customer Name" required class="w-full border border-slate-300 rounded px-3 py-2 text-sm" />
      </div>
      <div>
        <label class="block text-xs text-slate-600 mb-1">Order Date</label>
        <input v-model="form.orderDate" type="date" required class="w-full border border-slate-300 rounded px-3 py-2 text-sm" />
      </div>
      <div>
        <label class="block text-xs text-slate-600 mb-1">Dispatch Warehouse</label>
        <select v-model.number="form.warehouse.id" required class="w-full border border-slate-300 rounded px-3 py-2 text-sm bg-white">
          <option :value="0" disabled>Select Warehouse</option>
          <option v-for="w in warehouses" :key="w.id" :value="w.id">{{ w.name }}</option>
        </select>
      </div>
      <div class="md:col-span-3 flex gap-2">
        <button type="submit" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">Save</button>
        <button type="button" @click="resetForm" class="px-4 py-2 rounded border border-slate-300 text-sm">Cancel</button>
      </div>
    </form>

    <div class="bg-white border border-slate-200 rounded-lg p-4 flex flex-wrap items-center gap-3">
      <input
        v-model="search"
        @keyup.enter="applyFilters"
        placeholder="Search order ID, customer, warehouse"
        class="border border-slate-300 rounded px-3 py-1.5 text-sm flex-1 min-w-[200px]"
      />
      <select v-model="statusFilter" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="">All statuses</option>
        <option value="PENDING">PENDING</option>
        <option value="COMPLETED">COMPLETED</option>
      </select>
      <select v-model="warehouseFilter" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="">All warehouses</option>
        <option v-for="w in warehouses" :key="w.id" :value="w.id">{{ w.name }}</option>
      </select>
      <select v-model="sort" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="orderDate,desc">Date (newest first)</option>
        <option value="orderDate,asc">Date (oldest first)</option>
        <option value="id,desc">ID (newest first)</option>
      </select>
      <button @click="applyFilters" class="px-4 py-1.5 rounded bg-slate-900 text-white text-sm">Filter</button>
    </div>

    <div class="bg-white border border-slate-200 rounded-lg overflow-hidden">
      <div class="overflow-x-auto">
        <table class="w-full text-sm text-left">
          <thead class="bg-slate-50 text-slate-500 text-xs">
            <tr>
              <th class="px-4 py-3">Order ID</th>
              <th class="px-4 py-3">Customer</th>
              <th class="px-4 py-3">Date</th>
              <th class="px-4 py-3">Warehouse</th>
              <th class="px-4 py-3">Status</th>
              <th class="px-4 py-3">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="o in orders" :key="o.id" class="border-t border-slate-100">
              <td class="px-4 py-3 font-medium text-slate-800">#{{ o.id }}</td>
              <td class="px-4 py-3 text-slate-700">{{ o.customerName }}</td>
              <td class="px-4 py-3 text-slate-600">{{ o.orderDate }}</td>
              <td class="px-4 py-3 text-slate-600">{{ o.warehouse?.name }}</td>
              <td class="px-4 py-3">
                <span :class="o.status === 'COMPLETED' ? 'text-emerald-700 font-medium' : 'text-amber-700 font-medium'">
                  {{ o.status }}
                </span>
              </td>
              <td class="px-4 py-3 whitespace-nowrap space-x-3">
                <button @click="openItems(o)" class="text-slate-700 hover:underline">Items</button>
                <button v-if="o.status === 'PENDING'" @click="processSale(o.id)" class="text-emerald-700 hover:underline font-medium">Complete</button>
                <button v-if="o.status === 'PENDING'" @click="editOrder(o)" class="text-blue-600 hover:underline">Edit</button>
                <button v-if="o.status === 'PENDING'" @click="deleteOrder(o.id)" class="text-red-600 hover:underline">Delete</button>
              </td>
            </tr>
            <tr v-if="orders.length === 0">
              <td colspan="6" class="px-4 py-8 text-center text-slate-500">No sales orders found.</td>
            </tr>
          </tbody>
        </table>
      </div>
      <PaginationBar
        :page="page"
        :total-pages="totalPages"
        :total-elements="totalElements"
        :size="size"
        @update:page="(v) => { page = v; loadOrders() }"
        @update:size="(v) => { size = v; page = 0; loadOrders() }"
      />
    </div>

    <div v-if="selectedOrder" class="bg-white border border-slate-200 rounded-lg p-5 space-y-4">
      <div class="flex items-center justify-between">
        <h3 class="text-base font-semibold text-slate-800">
          Sales Order #{{ selectedOrder.id }} Items ({{ selectedOrder.status }})
        </h3>
        <button @click="selectedOrder = null" class="text-sm text-slate-500 hover:text-slate-800">Close</button>
      </div>

      <form v-if="selectedOrder.status === 'PENDING'" @submit.prevent="addOrderItem" class="grid grid-cols-1 md:grid-cols-4 gap-3">
        <select v-model.number="itemForm.product.id" required class="border border-slate-300 rounded px-3 py-2 text-sm bg-white md:col-span-2">
          <option :value="0" disabled>Select Product</option>
          <option v-for="p in products" :key="p.id" :value="p.id">{{ p.name }} ({{ p.sku }})</option>
        </select>
        <input v-model.number="itemForm.quantity" type="number" min="1" required placeholder="Qty" class="border border-slate-300 rounded px-3 py-2 text-sm" />
        <div class="flex gap-2">
          <input v-model.number="itemForm.sellingPrice" type="number" min="0" step="0.01" required placeholder="Selling Price" class="border border-slate-300 rounded px-3 py-2 text-sm w-full" />
          <button type="submit" class="px-4 py-2 rounded bg-slate-900 text-white text-sm shrink-0">Add</button>
        </div>
      </form>

      <div class="overflow-x-auto">
        <table class="w-full text-sm text-left">
          <thead class="bg-slate-50 text-slate-500 text-xs">
            <tr>
              <th class="px-4 py-2">Product</th>
              <th class="px-4 py-2">Quantity</th>
              <th class="px-4 py-2">Selling Price</th>
              <th class="px-4 py-2">Line Total</th>
              <th v-if="selectedOrder.status === 'PENDING'" class="px-4 py-2">Action</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in orderItems" :key="item.id" class="border-t border-slate-100">
              <td class="px-4 py-2 font-medium text-slate-800">{{ item.product?.name }}</td>
              <td class="px-4 py-2 text-slate-600">{{ item.quantity }}</td>
              <td class="px-4 py-2 text-slate-600">{{ formatCurrency(item.sellingPrice) }}</td>
              <td class="px-4 py-2 text-slate-800">{{ formatCurrency(item.quantity * Number(item.sellingPrice)) }}</td>
              <td v-if="selectedOrder.status === 'PENDING'" class="px-4 py-2">
                <button @click="deleteOrderItem(item.id)" class="text-red-600 hover:underline">Remove</button>
              </td>
            </tr>
            <tr v-if="orderItems.length === 0">
              <td :colspan="selectedOrder.status === 'PENDING' ? 5 : 4" class="px-4 py-5 text-center text-slate-500">
                No items added yet.
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="text-right text-sm font-semibold text-slate-900">
        Order Total: {{ formatCurrency(orderTotal()) }}
      </div>
    </div>
  </div>
</template>
