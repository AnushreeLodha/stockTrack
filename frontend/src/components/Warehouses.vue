<script setup lang="ts">
// warehouses page
import { onMounted, ref } from 'vue'
import api, { extractErrorMessage } from '../services/api'
import { useAuthStore } from '../stores/auth'
import type { PageResponse, Warehouse } from '../types'
import PaginationBar from './PaginationBar.vue'

const auth = useAuthStore()
const warehouses = ref<Warehouse[]>([])
const page = ref(0)
const size = ref(10)
const totalPages = ref(0)
const totalElements = ref(0)
const search = ref('')
const sort = ref('name,asc')

const showForm = ref(false)
const editId = ref<number | null>(null)
const error = ref('')
const success = ref('')

const form = ref({ name: '', location: '', address: '', contactPerson: '', phone: '' })

const loadWarehouses = async () => {
  error.value = ''
  try {
    const res = await api.get<PageResponse<Warehouse>>('/warehouses', {
      params: { page: page.value, size: size.value, sort: sort.value, search: search.value || undefined }
    })
    warehouses.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load warehouses')
  }
}

const applyFilters = () => {
  page.value = 0
  loadWarehouses()
}

const resetForm = () => {
  form.value = { name: '', location: '', address: '', contactPerson: '', phone: '' }
  editId.value = null
  showForm.value = false
}

const saveWarehouse = async () => {
  error.value = ''
  success.value = ''
  try {
    if (editId.value) {
      await api.put(`/warehouses/${editId.value}`, form.value)
      success.value = 'Warehouse updated.'
    } else {
      await api.post('/warehouses', form.value)
      success.value = 'Warehouse added.'
    }
    resetForm()
    await loadWarehouses()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not save warehouse')
  }
}

const editWarehouse = (w: Warehouse) => {
  editId.value = w.id
  form.value = {
    name: w.name,
    location: w.location,
    address: w.address || '',
    contactPerson: w.contactPerson || '',
    phone: w.phone || ''
  }
  showForm.value = true
}

const deleteWarehouse = async (id: number) => {
  if (!confirm('Delete this warehouse?')) return
  error.value = ''
  success.value = ''
  try {
    await api.delete(`/warehouses/${id}`)
    success.value = 'Warehouse deleted.'
    await loadWarehouses()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not delete warehouse')
  }
}

onMounted(loadWarehouses)
</script>

<template>
  <div class="space-y-4">
    <div class="flex flex-wrap items-center justify-between gap-3">
      <p class="text-sm text-slate-600">Manage storage locations and contacts.</p>
      <button @click="showForm = true" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">
        Add Warehouse
      </button>
    </div>

    <div v-if="error" class="px-4 py-3 rounded border border-red-200 bg-red-50 text-red-700 text-sm">{{ error }}</div>
    <div v-if="success" class="px-4 py-3 rounded border border-emerald-200 bg-emerald-50 text-emerald-700 text-sm">{{ success }}</div>

    <form v-if="showForm" @submit.prevent="saveWarehouse" class="bg-white border border-slate-200 rounded-lg p-5 grid grid-cols-1 md:grid-cols-2 gap-4">
      <h3 class="md:col-span-2 text-base font-semibold text-slate-800">{{ editId ? 'Edit Warehouse' : 'New Warehouse' }}</h3>
      <input v-model="form.name" placeholder="Warehouse Name" required class="border border-slate-300 rounded px-3 py-2 text-sm" />
      <input v-model="form.location" placeholder="Location / City" required class="border border-slate-300 rounded px-3 py-2 text-sm" />
      <input v-model="form.address" placeholder="Address" class="border border-slate-300 rounded px-3 py-2 text-sm md:col-span-2" />
      <input v-model="form.contactPerson" placeholder="Contact Person" class="border border-slate-300 rounded px-3 py-2 text-sm" />
      <input v-model="form.phone" placeholder="Phone" class="border border-slate-300 rounded px-3 py-2 text-sm" />
      <div class="md:col-span-2 flex gap-2">
        <button type="submit" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">Save</button>
        <button type="button" @click="resetForm" class="px-4 py-2 rounded border border-slate-300 text-sm">Cancel</button>
      </div>
    </form>

    <div class="bg-white border border-slate-200 rounded-lg p-4 flex flex-wrap items-center gap-3">
      <input
        v-model="search"
        @keyup.enter="applyFilters"
        placeholder="Search name, location, contact"
        class="border border-slate-300 rounded px-3 py-1.5 text-sm flex-1 min-w-[200px]"
      />
      <select v-model="sort" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="name,asc">Name (A-Z)</option>
        <option value="location,asc">Location (A-Z)</option>
        <option value="id,desc">Newest first</option>
      </select>
      <button @click="applyFilters" class="px-4 py-1.5 rounded bg-slate-900 text-white text-sm">Search</button>
    </div>

    <div class="bg-white border border-slate-200 rounded-lg overflow-hidden">
      <div class="overflow-x-auto">
        <table class="w-full text-sm text-left">
          <thead class="bg-slate-50 text-slate-500 text-xs">
            <tr>
              <th class="px-4 py-3">Name</th>
              <th class="px-4 py-3">Location</th>
              <th class="px-4 py-3">Address</th>
              <th class="px-4 py-3">Contact</th>
              <th class="px-4 py-3">Phone</th>
              <th class="px-4 py-3">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="w in warehouses" :key="w.id" class="border-t border-slate-100">
              <td class="px-4 py-3 font-medium text-slate-800">{{ w.name }}</td>
              <td class="px-4 py-3 text-slate-600">{{ w.location }}</td>
              <td class="px-4 py-3 text-slate-600">{{ w.address || '-' }}</td>
              <td class="px-4 py-3 text-slate-600">{{ w.contactPerson || '-' }}</td>
              <td class="px-4 py-3 text-slate-600">{{ w.phone || '-' }}</td>
              <td class="px-4 py-3 whitespace-nowrap space-x-3">
                <button @click="editWarehouse(w)" class="text-blue-600 hover:underline">Edit</button>
                <button v-if="auth.isAdmin" @click="deleteWarehouse(w.id)" class="text-red-600 hover:underline">Delete</button>
              </td>
            </tr>
            <tr v-if="warehouses.length === 0">
              <td colspan="6" class="px-4 py-8 text-center text-slate-500">No warehouses found.</td>
            </tr>
          </tbody>
        </table>
      </div>
      <PaginationBar
        :page="page"
        :total-pages="totalPages"
        :total-elements="totalElements"
        :size="size"
        @update:page="(v) => { page = v; loadWarehouses() }"
        @update:size="(v) => { size = v; page = 0; loadWarehouses() }"
      />
    </div>
  </div>
</template>
