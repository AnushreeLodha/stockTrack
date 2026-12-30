<script setup lang="ts">
// categories page
import { onMounted, ref } from 'vue'
import api, { extractErrorMessage } from '../services/api'
import { useAuthStore } from '../stores/auth'
import type { Category, PageResponse } from '../types'
import PaginationBar from './PaginationBar.vue'

const auth = useAuthStore()
const categories = ref<Category[]>([])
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

const form = ref({ name: '', description: '' })

const loadCategories = async () => {
  error.value = ''
  try {
    const res = await api.get<PageResponse<Category>>('/categories', {
      params: { page: page.value, size: size.value, sort: sort.value, search: search.value || undefined }
    })
    categories.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not load categories')
  }
}

const applyFilters = () => {
  page.value = 0
  loadCategories()
}

const resetForm = () => {
  form.value = { name: '', description: '' }
  editId.value = null
  showForm.value = false
}

const saveCategory = async () => {
  error.value = ''
  success.value = ''
  try {
    if (editId.value) {
      await api.put(`/categories/${editId.value}`, form.value)
      success.value = 'Category updated.'
    } else {
      await api.post('/categories', form.value)
      success.value = 'Category added.'
    }
    resetForm()
    await loadCategories()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not save category')
  }
}

const editCategory = (category: Category) => {
  editId.value = category.id
  form.value = { name: category.name, description: category.description || '' }
  showForm.value = true
}

const deleteCategory = async (id: number) => {
  if (!confirm('Delete this category?')) return
  error.value = ''
  success.value = ''
  try {
    await api.delete(`/categories/${id}`)
    success.value = 'Category deleted.'
    await loadCategories()
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not delete category')
  }
}

onMounted(loadCategories)
</script>

<template>
  <div class="space-y-4">
    <div class="flex flex-wrap items-center justify-between gap-3">
      <p class="text-sm text-slate-600">Organize products by category.</p>
      <button @click="showForm = true" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">
        Add Category
      </button>
    </div>

    <div v-if="error" class="px-4 py-3 rounded border border-red-200 bg-red-50 text-red-700 text-sm">{{ error }}</div>
    <div v-if="success" class="px-4 py-3 rounded border border-emerald-200 bg-emerald-50 text-emerald-700 text-sm">{{ success }}</div>

    <form v-if="showForm" @submit.prevent="saveCategory" class="bg-white border border-slate-200 rounded-lg p-5 space-y-3">
      <h3 class="text-base font-semibold text-slate-800">{{ editId ? 'Edit Category' : 'New Category' }}</h3>
      <input v-model="form.name" placeholder="Category Name" required class="w-full border border-slate-300 rounded px-3 py-2 text-sm" />
      <textarea v-model="form.description" placeholder="Description" rows="2" class="w-full border border-slate-300 rounded px-3 py-2 text-sm"></textarea>
      <div class="flex gap-2">
        <button type="submit" class="px-4 py-2 rounded bg-slate-900 text-white text-sm hover:bg-slate-800">Save</button>
        <button type="button" @click="resetForm" class="px-4 py-2 rounded border border-slate-300 text-sm">Cancel</button>
      </div>
    </form>

    <div class="bg-white border border-slate-200 rounded-lg p-4 flex flex-wrap items-center gap-3">
      <input
        v-model="search"
        @keyup.enter="applyFilters"
        placeholder="Search name or description"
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
              <th class="px-4 py-3">ID</th>
              <th class="px-4 py-3">Name</th>
              <th class="px-4 py-3">Description</th>
              <th class="px-4 py-3">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="c in categories" :key="c.id" class="border-t border-slate-100">
              <td class="px-4 py-3 text-slate-500">{{ c.id }}</td>
              <td class="px-4 py-3 font-medium text-slate-800">{{ c.name }}</td>
              <td class="px-4 py-3 text-slate-600">{{ c.description || '-' }}</td>
              <td class="px-4 py-3 whitespace-nowrap space-x-3">
                <button @click="editCategory(c)" class="text-blue-600 hover:underline">Edit</button>
                <button v-if="auth.isAdmin" @click="deleteCategory(c.id)" class="text-red-600 hover:underline">Delete</button>
              </td>
            </tr>
            <tr v-if="categories.length === 0">
              <td colspan="4" class="px-4 py-8 text-center text-slate-500">No categories found.</td>
            </tr>
          </tbody>
        </table>
      </div>
      <PaginationBar
        :page="page"
        :total-pages="totalPages"
        :total-elements="totalElements"
        :size="size"
        @update:page="(v) => { page = v; loadCategories() }"
        @update:size="(v) => { size = v; page = 0; loadCategories() }"
      />
    </div>
  </div>
</template>
