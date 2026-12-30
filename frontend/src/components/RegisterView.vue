<script setup lang="ts">
// signup form
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { extractErrorMessage } from '../services/api'
import { useAuthStore } from '../stores/auth'
import type { Role } from '../types'

const router = useRouter()
const auth = useAuthStore()

const fullName = ref('')
const email = ref('')
const password = ref('')
const confirmPassword = ref('')
const role = ref<Role>('STAFF')
const error = ref('')
const submitting = ref(false)

const submit = async () => {
  error.value = ''

  if (password.value.length < 6) {
    error.value = 'Password must be at least 6 characters.'
    return
  }

  if (password.value !== confirmPassword.value) {
    error.value = 'Passwords do not match.'
    return
  }

  submitting.value = true
  try {
    await auth.register(fullName.value, email.value, password.value, role.value)
    router.push('/')
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not create account')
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
        <p class="text-sm text-slate-500 mt-1">Create an account to get started.</p>
      </div>

      <div
        v-if="error"
        class="mb-4 px-3 py-2 rounded border border-red-200 bg-red-50 text-red-700 text-sm"
      >
        {{ error }}
      </div>

      <form @submit.prevent="submit" class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1">Full Name</label>
          <input
            v-model="fullName"
            type="text"
            required
            placeholder="Enter full name"
            class="w-full border border-slate-300 rounded-md px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-slate-900"
          />
        </div>

        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1">Email</label>
          <input
            v-model="email"
            type="email"
            required
            autocomplete="username"
            placeholder="you@company.com"
            class="w-full border border-slate-300 rounded-md px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-slate-900"
          />
        </div>

        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1">Account Role</label>
          <div class="grid grid-cols-2 gap-3">
            <label
              class="border rounded-md p-3 cursor-pointer text-sm"
              :class="role === 'STAFF' ? 'border-slate-900 bg-slate-50' : 'border-slate-300'"
            >
              <input v-model="role" type="radio" value="STAFF" class="mr-2" />
              <span class="font-medium text-slate-900">Staff</span>
              <p class="text-xs text-slate-500 mt-1">Orders, transfers, adjustments, alerts</p>
            </label>

            <label
              class="border rounded-md p-3 cursor-pointer text-sm"
              :class="role === 'ADMIN' ? 'border-slate-900 bg-slate-50' : 'border-slate-300'"
            >
              <input v-model="role" type="radio" value="ADMIN" class="mr-2" />
              <span class="font-medium text-slate-900">Admin</span>
              <p class="text-xs text-slate-500 mt-1">Full access, reports, user management</p>
            </label>
          </div>
        </div>

        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1">Password</label>
          <input
            v-model="password"
            type="password"
            required
            minlength="6"
            autocomplete="new-password"
            placeholder="At least 6 characters"
            class="w-full border border-slate-300 rounded-md px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-slate-900"
          />
        </div>

        <div>
          <label class="block text-sm font-medium text-slate-700 mb-1">Confirm Password</label>
          <input
            v-model="confirmPassword"
            type="password"
            required
            minlength="6"
            autocomplete="new-password"
            placeholder="Re-enter password"
            class="w-full border border-slate-300 rounded-md px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-slate-900"
          />
        </div>

        <button
          type="submit"
          :disabled="submitting"
          class="w-full bg-slate-900 text-white py-2.5 rounded-md text-sm font-medium hover:bg-slate-800 disabled:opacity-50"
        >
          {{ submitting ? 'Creating account...' : 'Create Account' }}
        </button>
      </form>

      <p class="text-sm text-slate-600 text-center mt-5">
        Already have an account?
        <router-link to="/login" class="text-slate-900 font-medium hover:underline">
          Sign in
        </router-link>
      </p>
    </div>
  </div>
</template>
