<script setup lang="ts">
// suppliers page
import { onMounted, ref } from 'vue'
import api, { extractErrorMessage } from '../services/api'
import { useAuthStore } from '../stores/auth'
import type { PageResponse, Supplier } from '../types'
import PaginationBar from './PaginationBar.vue'

const auth = useAuthStore()
const suppliers = ref<Supplier[]>([])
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

const form = ref({ name: '', contactPerson: '', email: '', phone: '', address: '' })

const loadSuppliers = async () => {
  error.value = ''
  try {
    const res = await api.get<PageResponse<Supplier>>('/suppliers', {
      params: { page: page.value, size: size.value, sort: sort.value, search: search.value || undefined }
    })
    suppliers.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load suppliers')
  }
}

const applyFilters = () => {
  page.value = 0
  loadSuppliers()
}

const resetForm = () => {
  form.value = { name: '', contactPerson: '', email: '', phone: '', address: '' }
  editId.value = null
  showForm.value = false
}

const saveSupplier = async () => {
  error.value = ''
  success.value = ''
  try {
    if (editId.value) {
      await api.put(`/suppliers/${editId.value}`, form.value)
      success.value = 'Supplier updated.'
    } else {
      await api.post('/suppliers', form.value)
      success.value = 'Supplier added.'
    }
    resetForm()
    await loadSuppliers()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not save supplier')
  }
}

const editSupplier = (s: Supplier) => {
  editId.value = s.id
  form.value = {
    name: s.name,
    contactPerson: s.contactPerson || '',
    email: s.email || '',
    phone: s.phone || '',
    address: s.address || ''
  }
  showForm.value = true
}

const deleteSupplier = async (id: number) => {
  if (!confirm('Delete this supplier?')) return
  error.value = ''
  success.value = ''
  try {
    await api.delete(`/suppliers/${id}`)
    success.value = 'Supplier deleted.'
    await loadSuppliers()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not delete supplier')
  }
}

onMounted(loadSuppliers)
</script>

<template>
  <div class="space-y-4">
    <div class="flex flex-wrap items-center justify-between gap-3">
      <p class="text-sm text-slate-600">Manage vendor and supplier contact records.</p>
      <button @click="showForm = true" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">
        Add Supplier
      </button>
    </div>

    <div v-if="error" class="px-4 py-3 rounded border border-red-200 bg-red-50 text-red-700 text-sm">{{ error }}</div>
    <div v-if="success" class="px-4 py-3 rounded border border-emerald-200 bg-emerald-50 text-emerald-700 text-sm">{{ success }}</div>

    <form v-if="showForm" @submit.prevent="saveSupplier" class="bg-white border border-slate-200 rounded-lg p-5 grid grid-cols-1 md:grid-cols-2 gap-4">
      <h3 class="md:col-span-2 text-base font-semibold text-slate-800">{{ editId ? 'Edit Supplier' : 'New Supplier' }}</h3>
      <input v-model="form.name" placeholder="Supplier Name" required class="border border-slate-300 rounded px-3 py-2 text-sm" />
      <input v-model="form.contactPerson" placeholder="Contact Person" class="border border-slate-300 rounded px-3 py-2 text-sm" />
      <input v-model="form.email" type="email" placeholder="Email" class="border border-slate-300 rounded px-3 py-2 text-sm" />
      <input v-model="form.phone" placeholder="Phone" class="border border-slate-300 rounded px-3 py-2 text-sm" />
      <input v-model="form.address" placeholder="Address" class="border border-slate-300 rounded px-3 py-2 text-sm md:col-span-2" />
      <div class="md:col-span-2 flex gap-2">
        <button type="submit" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">Save</button>
        <button type="button" @click="resetForm" class="px-4 py-2 rounded border border-slate-300 text-sm">Cancel</button>
      </div>
    </form>

    <div class="bg-white border border-slate-200 rounded-lg p-4 flex flex-wrap items-center gap-3">
      <input
        v-model="search"
        @keyup.enter="applyFilters"
        placeholder="Search name, contact, email, phone"
        class="border border-slate-300 rounded px-3 py-1.5 text-sm flex-1 min-w-[200px]"
      />
      <select v-model="sort" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="name,asc">Name (A-Z)</option>
        <option value="name,desc">Name (Z-A)</option>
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
              <th class="px-4 py-3">Contact</th>
              <th class="px-4 py-3">Email</th>
              <th class="px-4 py-3">Phone</th>
              <th class="px-4 py-3">Address</th>
              <th class="px-4 py-3">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="s in suppliers" :key="s.id" class="border-t border-slate-100">
              <td class="px-4 py-3 font-medium text-slate-800">{{ s.name }}</td>
              <td class="px-4 py-3 text-slate-600">{{ s.contactPerson || '-' }}</td>
              <td class="px-4 py-3 text-slate-600">{{ s.email || '-' }}</td>
              <td class="px-4 py-3 text-slate-600">{{ s.phone || '-' }}</td>
              <td class="px-4 py-3 text-slate-600">{{ s.address || '-' }}</td>
              <td class="px-4 py-3 whitespace-nowrap space-x-3">
                <button @click="editSupplier(s)" class="text-blue-600 hover:underline">Edit</button>
                <button v-if="auth.isAdmin" @click="deleteSupplier(s.id)" class="text-red-600 hover:underline">Delete</button>
              </td>
            </tr>
            <tr v-if="suppliers.length === 0">
              <td colspan="6" class="px-4 py-8 text-center text-slate-500">No suppliers found.</td>
            </tr>
          </tbody>
        </table>
      </div>
      <PaginationBar
        :page="page"
        :total-pages="totalPages"
        :total-elements="totalElements"
        :size="size"
        @update:page="(v) => { page = v; loadSuppliers() }"
        @update:size="(v) => { size = v; page = 0; loadSuppliers() }"
      />
    </div>
  </div>
</template>
