<script setup lang="ts">
import { onMounted, ref } from 'vue'
import api, { extractErrorMessage } from '../services/api'
import type {
  PageResponse,
  Product,
  PurchaseOrder,
  PurchaseOrderItem,
  PurchaseOrderStatus,
  Supplier,
  Warehouse
} from '../types'
import { formatCurrency } from '../utils/format'
import PaginationBar from './PaginationBar.vue'

const orders = ref<PurchaseOrder[]>([])
const suppliers = ref<Supplier[]>([])
const warehouses = ref<Warehouse[]>([])
const products = ref<Product[]>([])

const page = ref(0)
const size = ref(10)
const totalPages = ref(0)
const totalElements = ref(0)
const search = ref('')
const statusFilter = ref<PurchaseOrderStatus | ''>('')
const supplierFilter = ref<number | ''>('')
const warehouseFilter = ref<number | ''>('')
const sort = ref('orderDate,desc')

const showForm = ref(false)
const editId = ref<number | null>(null)
const error = ref('')
const success = ref('')

const form = ref({
  orderDate: new Date().toISOString().slice(0, 10),
  supplier: { id: 0 },
  warehouse: { id: 0 }
})

// Order detail / line items panel
const selectedOrder = ref<PurchaseOrder | null>(null)
const orderItems = ref<PurchaseOrderItem[]>([])
const itemForm = ref({ product: { id: 0 }, quantity: 1, unitPrice: 0 })

// Receive modal
const receiveOrder = ref<PurchaseOrder | null>(null)
const receiveItems = ref<Array<{
  purchaseOrderItemId: number
  productName: string
  quantity: number
  batchNumber: string
  manufacturingDate: string
  expiryDate: string
}>>([])

const loadOptions = async () => {
  const [sRes, wRes, pRes] = await Promise.all([
    api.get<PageResponse<Supplier>>('/suppliers', { params: { size: 200, sort: 'name,asc' } }),
    api.get<PageResponse<Warehouse>>('/warehouses', { params: { size: 200, sort: 'name,asc' } }),
    api.get<PageResponse<Product>>('/products', { params: { size: 200, sort: 'name,asc' } })
  ])
  suppliers.value = sRes.data.content
  warehouses.value = wRes.data.content
  products.value = pRes.data.content
}

const loadOrders = async () => {
  error.value = ''
  try {
    const res = await api.get<PageResponse<PurchaseOrder>>('/purchase-orders', {
      params: {
        page: page.value,
        size: size.value,
        sort: sort.value,
        search: search.value || undefined,
        status: statusFilter.value || undefined,
        supplierId: supplierFilter.value || undefined,
        warehouseId: warehouseFilter.value || undefined
      }
    })
    orders.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load purchase orders')
  }
}

const applyFilters = () => {
  page.value = 0
  loadOrders()
}

const resetForm = () => {
  form.value = { orderDate: new Date().toISOString().slice(0, 10), supplier: { id: 0 }, warehouse: { id: 0 } }
  editId.value = null
  showForm.value = false
}

const saveOrder = async () => {
  error.value = ''
  success.value = ''
  try {
    if (editId.value) {
      await api.put(`/purchase-orders/${editId.value}`, form.value)
      success.value = 'Purchase order updated.'
    } else {
      const res = await api.post<PurchaseOrder>('/purchase-orders', form.value)
      success.value = `Purchase order #${res.data.id} created. Add items below.`
      await openItems(res.data)
    }
    resetForm()
    await loadOrders()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not save purchase order')
  }
}

const editOrder = (order: PurchaseOrder) => {
  editId.value = order.id
  form.value = {
    orderDate: order.orderDate,
    supplier: { id: order.supplier.id },
    warehouse: { id: order.warehouse.id }
  }
  showForm.value = true
}

const deleteOrder = async (id: number) => {
  if (!confirm('Delete this pending purchase order?')) return
  error.value = ''
  success.value = ''
  try {
    await api.delete(`/purchase-orders/${id}`)
    if (selectedOrder.value?.id === id) selectedOrder.value = null
    success.value = 'Purchase order deleted.'
    await loadOrders()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not delete purchase order')
  }
}

const openItems = async (order: PurchaseOrder) => {
  selectedOrder.value = order
  itemForm.value = { product: { id: 0 }, quantity: 1, unitPrice: 0 }
  try {
    const res = await api.get<PurchaseOrderItem[]>(`/purchase-order-items/order/${order.id}`)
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
    await api.post('/purchase-order-items', {
      purchaseOrder: { id: selectedOrder.value.id },
      product: { id: itemForm.value.product.id },
      quantity: itemForm.value.quantity,
      unitPrice: itemForm.value.unitPrice
    })
    itemForm.value = { product: { id: 0 }, quantity: 1, unitPrice: 0 }
    await openItems(selectedOrder.value)
    success.value = 'Item added to purchase order.'
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not add item')
  }
}

const deleteOrderItem = async (itemId: number) => {
  if (!selectedOrder.value) return
  error.value = ''
  try {
    await api.delete(`/purchase-order-items/${itemId}`)
    await openItems(selectedOrder.value)
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not remove item')
  }
}

const openReceiveModal = async (order: PurchaseOrder) => {
  error.value = ''
  success.value = ''
  try {
    const res = await api.get<PurchaseOrderItem[]>(`/purchase-order-items/order/${order.id}`)
    if (res.data.length === 0) {
      error.value = 'Add at least one item to this purchase order before receiving.'
      return
    }
    const today = new Date().toISOString().slice(0, 10)
    receiveOrder.value = order
    receiveItems.value = res.data.map((i) => ({
      purchaseOrderItemId: i.id,
      productName: i.product.name,
      quantity: i.quantity,
      batchNumber: '',
      manufacturingDate: today,
      expiryDate: ''
    }))
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not prepare order for receiving')
  }
}

const confirmReceive = async () => {
  if (!receiveOrder.value) return
  error.value = ''
  success.value = ''
  try {
    await api.post(`/purchase/receive/${receiveOrder.value.id}`, {
      items: receiveItems.value.map((i) => ({
        purchaseOrderItemId: i.purchaseOrderItemId,
        batchNumber: i.batchNumber || null,
        manufacturingDate: i.manufacturingDate || null,
        expiryDate: i.expiryDate || null
      }))
    })
    success.value = `Purchase order #${receiveOrder.value.id} received. Batches created and stock updated.`
    if (selectedOrder.value?.id === receiveOrder.value.id) {
      selectedOrder.value = null
    }
    receiveOrder.value = null
    await loadOrders()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not receive purchase order')
  }
}

const orderTotal = () => orderItems.value.reduce((sum, i) => sum + i.quantity * Number(i.unitPrice), 0)

onMounted(async () => {
  try {
    await loadOptions()
    await loadOrders()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load purchases')
  }
})
</script>

<template>
  <div class="space-y-4">
    <div class="flex flex-wrap items-center justify-between gap-3">
      <p class="text-sm text-slate-600">Create purchase orders, manage line items, and receive stock into batches.</p>
      <button @click="showForm = true" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">
        New Purchase Order
      </button>
    </div>

    <div v-if="error" class="px-4 py-3 rounded border border-red-200 bg-red-50 text-red-700 text-sm">{{ error }}</div>
    <div v-if="success" class="px-4 py-3 rounded border border-emerald-200 bg-emerald-50 text-emerald-700 text-sm">{{ success }}</div>

    <!-- Order form -->
    <form v-if="showForm" @submit.prevent="saveOrder" class="bg-white border border-slate-200 rounded-lg p-5 grid grid-cols-1 md:grid-cols-3 gap-4">
      <h3 class="md:col-span-3 text-base font-semibold text-slate-800">{{ editId ? 'Edit Purchase Order' : 'New Purchase Order' }}</h3>
      <div>
        <label class="block text-xs text-slate-600 mb-1">Order Date</label>
        <input v-model="form.orderDate" type="date" required class="w-full border border-slate-300 rounded px-3 py-2 text-sm" />
      </div>
      <div>
        <label class="block text-xs text-slate-600 mb-1">Supplier</label>
        <select v-model.number="form.supplier.id" required class="w-full border border-slate-300 rounded px-3 py-2 text-sm bg-white">
          <option :value="0" disabled>Select Supplier</option>
          <option v-for="s in suppliers" :key="s.id" :value="s.id">{{ s.name }}</option>
        </select>
      </div>
      <div>
        <label class="block text-xs text-slate-600 mb-1">Destination Warehouse</label>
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

    <!-- Filters -->
    <div class="bg-white border border-slate-200 rounded-lg p-4 flex flex-wrap items-center gap-3">
      <input
        v-model="search"
        @keyup.enter="applyFilters"
        placeholder="Search order ID, supplier, warehouse"
        class="border border-slate-300 rounded px-3 py-1.5 text-sm flex-1 min-w-[200px]"
      />
      <select v-model="statusFilter" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="">All statuses</option>
        <option value="PENDING">PENDING</option>
        <option value="RECEIVED">RECEIVED</option>
      </select>
      <select v-model="supplierFilter" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="">All suppliers</option>
        <option v-for="s in suppliers" :key="s.id" :value="s.id">{{ s.name }}</option>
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

    <!-- Orders table -->
    <div class="bg-white border border-slate-200 rounded-lg overflow-hidden">
      <div class="overflow-x-auto">
        <table class="w-full text-sm text-left">
          <thead class="bg-slate-50 text-slate-500 text-xs">
            <tr>
              <th class="px-4 py-3">Order ID</th>
              <th class="px-4 py-3">Date</th>
              <th class="px-4 py-3">Supplier</th>
              <th class="px-4 py-3">Warehouse</th>
              <th class="px-4 py-3">Status</th>
              <th class="px-4 py-3">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="o in orders" :key="o.id" class="border-t border-slate-100">
              <td class="px-4 py-3 font-medium text-slate-800">#{{ o.id }}</td>
              <td class="px-4 py-3 text-slate-600">{{ o.orderDate }}</td>
              <td class="px-4 py-3 text-slate-700">{{ o.supplier?.name }}</td>
              <td class="px-4 py-3 text-slate-600">{{ o.warehouse?.name }}</td>
              <td class="px-4 py-3">
                <span :class="o.status === 'RECEIVED' ? 'text-emerald-700 font-medium' : 'text-amber-700 font-medium'">
                  {{ o.status }}
                </span>
              </td>
              <td class="px-4 py-3 whitespace-nowrap space-x-3">
                <button @click="openItems(o)" class="text-slate-700 hover:underline">Items</button>
                <button v-if="o.status === 'PENDING'" @click="openReceiveModal(o)" class="text-emerald-700 hover:underline font-medium">Receive</button>
                <button v-if="o.status === 'PENDING'" @click="editOrder(o)" class="text-blue-600 hover:underline">Edit</button>
                <button v-if="o.status === 'PENDING'" @click="deleteOrder(o.id)" class="text-red-600 hover:underline">Delete</button>
              </td>
            </tr>
            <tr v-if="orders.length === 0">
              <td colspan="6" class="px-4 py-8 text-center text-slate-500">No purchase orders found.</td>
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

    <!-- Selected Order Items Panel -->
    <div v-if="selectedOrder" class="bg-white border border-slate-200 rounded-lg p-5 space-y-4">
      <div class="flex items-center justify-between">
        <h3 class="text-base font-semibold text-slate-800">
          Purchase Order #{{ selectedOrder.id }} Items ({{ selectedOrder.status }})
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
          <input v-model.number="itemForm.unitPrice" type="number" min="0" step="0.01" required placeholder="Unit Price" class="border border-slate-300 rounded px-3 py-2 text-sm w-full" />
          <button type="submit" class="px-4 py-2 rounded bg-slate-900 text-white text-sm shrink-0">Add</button>
        </div>
      </form>

      <div class="overflow-x-auto">
        <table class="w-full text-sm text-left">
          <thead class="bg-slate-50 text-slate-500 text-xs">
            <tr>
              <th class="px-4 py-2">Product</th>
              <th class="px-4 py-2">Quantity</th>
              <th class="px-4 py-2">Unit Price</th>
              <th class="px-4 py-2">Line Total</th>
              <th v-if="selectedOrder.status === 'PENDING'" class="px-4 py-2">Action</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in orderItems" :key="item.id" class="border-t border-slate-100">
              <td class="px-4 py-2 font-medium text-slate-800">{{ item.product?.name }}</td>
              <td class="px-4 py-2 text-slate-600">{{ item.quantity }}</td>
              <td class="px-4 py-2 text-slate-600">{{ formatCurrency(item.unitPrice) }}</td>
              <td class="px-4 py-2 text-slate-800">{{ formatCurrency(item.quantity * Number(item.unitPrice)) }}</td>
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

    <!-- Receive Modal -->
    <div v-if="receiveOrder" class="fixed inset-0 bg-slate-900/40 flex items-center justify-center p-4 z-50">
      <div class="bg-white border border-slate-200 rounded-lg p-6 w-full max-w-2xl max-h-[85vh] overflow-y-auto space-y-4">
        <h3 class="text-lg font-semibold text-slate-900">Receive Purchase Order #{{ receiveOrder.id }}</h3>
        <p class="text-sm text-slate-600">
          Optional: specify batch numbers, manufacturing dates, and expiry dates. Leave batch number blank to auto-generate one.
        </p>

        <form @submit.prevent="confirmReceive" class="space-y-4">
          <div v-for="item in receiveItems" :key="item.purchaseOrderItemId" class="border border-slate-200 rounded p-3 space-y-2">
            <div class="text-sm font-medium text-slate-800">{{ item.productName }} (Qty: {{ item.quantity }})</div>
            <div class="grid grid-cols-1 sm:grid-cols-3 gap-2">
              <input v-model="item.batchNumber" placeholder="Batch number (auto if blank)" class="border border-slate-300 rounded px-2.5 py-1.5 text-sm" />
              <div>
                <label class="block text-[11px] text-slate-500">Manufacturing date</label>
                <input v-model="item.manufacturingDate" type="date" class="w-full border border-slate-300 rounded px-2.5 py-1.5 text-sm" />
              </div>
              <div>
                <label class="block text-[11px] text-slate-500">Expiry date (optional)</label>
                <input v-model="item.expiryDate" type="date" class="w-full border border-slate-300 rounded px-2.5 py-1.5 text-sm" />
              </div>
            </div>
          </div>

          <div class="flex justify-end gap-2 pt-2">
            <button type="button" @click="receiveOrder = null" class="px-4 py-2 rounded border border-slate-300 text-sm">Cancel</button>
            <button type="submit" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">Receive and Update Stock</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>
