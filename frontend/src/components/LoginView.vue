<script setup lang="ts">
// login form
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { extractErrorMessage } from '../services/api'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const email = ref('')
const password = ref('')
const error = ref('')
const submitting = ref(false)

const submit = async () => {
  error.value = ''
  submitting.value = true
  try {
    await auth.login(email.value, password.value)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    router.push(redirect)
  } catch (err) {
    error.value = extractErrorMessage(err, 'Invalid email or password')
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="min-h-screen bg-slate-100 flex items-center justify-center p-4">
    <div class="w-full max-w-md bg-white border border-slate-200 rounded-lg shadow-sm p-8">
      <div class="mb-6">
        <h1 class="text-2xl font-bold text-slate-900">stockTrack</h1>
        <p class="text-sm text-slate-500 mt-1">Sign in to manage inventory and warehouses.</p>
      </div>

      <div
        v-if="error"
        class="mb-4 px-3 py-2 rounded border border-red-200 bg-red-50 text-red-700 text-sm"
      >
        {{ error }}
      </div>

      <form @submit.prevent="submit" class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1">Email</label>
          <input
            v-model="email"
            type="email"
            required
            autocomplete="username"
            placeholder="admin@stocktrack.local"
            class="w-full border border-slate-300 rounded-md px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-slate-900"
          />
        </div>

        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1">Password</label>
          <input
            v-model="password"
            type="password"
            required
            autocomplete="current-password"
            placeholder="Enter password"
            class="w-full border border-slate-300 rounded-md px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-slate-900"
          />
        </div>

        <button
          type="submit"
          :disabled="submitting"
          class="w-full bg-slate-900 text-white py-2.5 rounded-md text-sm font-medium hover:bg-slate-800 disabled:opacity-50"
        >
          {{ submitting ? 'Signing in...' : 'Sign In' }}
        </button>
      </form>

      <p class="text-sm text-slate-600 text-center mt-5">
        New here?
        <router-link to="/register" class="text-slate-900 font-medium hover:underline">
          Create an account
        </router-link>
      </p>
    </div>
  </div>
</template>
