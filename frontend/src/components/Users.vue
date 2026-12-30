<script setup lang="ts">
// admin users page
import { onMounted, ref } from 'vue'
import api, { extractErrorMessage } from '../services/api'
import type { PageResponse, Role, User } from '../types'
import PaginationBar from './PaginationBar.vue'

const users = ref<User[]>([])
const page = ref(0)
const size = ref(10)
const totalPages = ref(0)
const totalElements = ref(0)
const search = ref('')
const roleFilter = ref<Role | ''>('')
const sort = ref('fullName,asc')

const showForm = ref(false)
const editId = ref<number | null>(null)
const error = ref('')
const success = ref('')

const form = ref({
  fullName: '',
  email: '',
  password: '',
  role: 'STAFF' as Role,
  active: true
})

const loadUsers = async () => {
  error.value = ''
  try {
    const res = await api.get<PageResponse<User>>('/users', {
      params: {
        page: page.value,
        size: size.value,
        sort: sort.value,
        search: search.value || undefined,
        role: roleFilter.value || undefined
      }
    })
    users.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load users')
  }
}

const applyFilters = () => {
  page.value = 0
  loadUsers()
}

const resetForm = () => {
  form.value = { fullName: '', email: '', password: '', role: 'STAFF', active: true }
  editId.value = null
  showForm.value = false
}

const saveUser = async () => {
  error.value = ''
  success.value = ''
  try {
    if (editId.value) {
      await api.put(`/users/${editId.value}`, form.value)
      success.value = 'User updated.'
    } else {
      await api.post('/users', form.value)
      success.value = 'User created.'
    }
    resetForm()
    await loadUsers()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not save user')
  }
}

const editUser = (user: User) => {
  editId.value = user.id
  form.value = {
    fullName: user.fullName,
    email: user.email,
    password: '',
    role: user.role,
    active: user.active
  }
  showForm.value = true
}

const deleteUser = async (id: number) => {
  if (!confirm('Delete this user account?')) return
  error.value = ''
  success.value = ''
  try {
    await api.delete(`/users/${id}`)
    success.value = 'User deleted.'
    await loadUsers()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not delete user')
  }
}

onMounted(loadUsers)
</script>

<template>
  <div class="space-y-4">
    <div class="flex flex-wrap items-center justify-between gap-3">
      <p class="text-sm text-slate-600">Manage Admin and Staff user accounts.</p>
      <button @click="showForm = true" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">
        Add User
      </button>
    </div>

    <div v-if="error" class="px-4 py-3 rounded border border-red-200 bg-red-50 text-red-700 text-sm">{{ error }}</div>
    <div v-if="success" class="px-4 py-3 rounded border border-emerald-200 bg-emerald-50 text-emerald-700 text-sm">{{ success }}</div>

    <form v-if="showForm" @submit.prevent="saveUser" class="bg-white border border-slate-200 rounded-lg p-5 grid grid-cols-1 md:grid-cols-2 gap-4">
      <h3 class="md:col-span-2 text-base font-semibold text-slate-800">{{ editId ? 'Edit User' : 'New User' }}</h3>
      <input v-model="form.fullName" placeholder="Full Name" required class="border border-slate-300 rounded px-3 py-2 text-sm" />
      <input v-model="form.email" type="email" placeholder="Email" required class="border border-slate-300 rounded px-3 py-2 text-sm" />
      <input
        v-model="form.password"
        type="password"
        :required="!editId"
        :placeholder="editId ? 'New password (leave blank to keep current)' : 'Password'"
        class="border border-slate-300 rounded px-3 py-2 text-sm"
      />
      <select v-model="form.role" class="border border-slate-300 rounded px-3 py-2 text-sm bg-white">
        <option value="STAFF">STAFF</option>
        <option value="ADMIN">ADMIN</option>
      </select>
      <label class="flex items-center gap-2 text-sm text-slate-700">
        <input type="checkbox" v-model="form.active" />
        <span>Active account</span>
      </label>
      <div class="md:col-span-2 flex gap-2">
        <button type="submit" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">Save</button>
        <button type="button" @click="resetForm" class="px-4 py-2 rounded border border-slate-300 text-sm">Cancel</button>
      </div>
    </form>

    <div class="bg-white border border-slate-200 rounded-lg p-4 flex flex-wrap items-center gap-3">
      <input
        v-model="search"
        @keyup.enter="applyFilters"
        placeholder="Search name or email"
        class="border border-slate-300 rounded px-3 py-1.5 text-sm flex-1 min-w-[200px]"
      />
      <select v-model="roleFilter" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="">All roles</option>
        <option value="ADMIN">ADMIN</option>
        <option value="STAFF">STAFF</option>
      </select>
      <select v-model="sort" @change="applyFilters" class="border border-slate-300 rounded px-3 py-1.5 text-sm bg-white">
        <option value="fullName,asc">Name (A-Z)</option>
        <option value="email,asc">Email (A-Z)</option>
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
              <th class="px-4 py-3">Email</th>
              <th class="px-4 py-3">Role</th>
              <th class="px-4 py-3">Status</th>
              <th class="px-4 py-3">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="u in users" :key="u.id" class="border-t border-slate-100">
              <td class="px-4 py-3 font-medium text-slate-800">{{ u.fullName }}</td>
              <td class="px-4 py-3 text-slate-600">{{ u.email }}</td>
              <td class="px-4 py-3 text-slate-700">{{ u.role }}</td>
              <td class="px-4 py-3" :class="u.active ? 'text-emerald-700' : 'text-slate-400'">
                {{ u.active ? 'Active' : 'Disabled' }}
              </td>
              <td class="px-4 py-3 space-x-3 whitespace-nowrap">
                <button @click="editUser(u)" class="text-blue-600 hover:underline">Edit</button>
                <button @click="deleteUser(u.id)" class="text-red-600 hover:underline">Delete</button>
              </td>
            </tr>
            <tr v-if="users.length === 0">
              <td colspan="5" class="px-4 py-8 text-center text-slate-500">No users found.</td>
            </tr>
          </tbody>
        </table>
      </div>
      <PaginationBar
        :page="page"
        :total-pages="totalPages"
        :total-elements="totalElements"
        :size="size"
        @update:page="(v) => { page = v; loadUsers() }"
        @update:size="(v) => { size = v; page = 0; loadUsers() }"
      />
    </div>
  </div>
</template>
