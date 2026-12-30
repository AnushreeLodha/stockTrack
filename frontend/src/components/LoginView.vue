
<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { extractErrorMessage } from '../services/api'
import { useAuth } from '../composables/useAuth'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const { isValidEmail } = useAuth()

const email = ref('')
const password = ref('')
const error = ref('')
const submitting = ref(false)

const submit = async () => {
  error.value = ''

  if (!isValidEmail(email.value)) {
    error.value = 'Please enter a valid email address.'
    return
  }

  if (!password.value) {
    error.value = 'Please enter your password.'
    return
  }

  submitting.value = true

  try {
    await auth.login(email.value, password.value)

    const redirect =
      typeof route.query.redirect === 'string'
        ? route.query.redirect
        : '/'

    router.push(redirect)
  } catch (err) {
    error.value = extractErrorMessage(err, 'Invalid email or password')
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="min-h-screen flex items-center justify-center bg-gray-100 px-4">
    <div class="w-full max-w-md bg-white p-8 rounded-xl shadow-lg">
      <h1 class="text-3xl font-bold text-center mb-2">Welcome Back</h1>
      <p class="text-gray-500 text-center mb-8">
        Sign in to your account
      </p>

      <form @submit.prevent="submit" class="space-y-5">
        <div>
          <label class="block mb-2 font-medium">Email</label>
          <input
            v-model="email"
            type="email"
            required
            placeholder="Enter your email"
            class="w-full border rounded-lg px-4 py-3"
          />
        </div>

        <div>
          <label class="block mb-2 font-medium">Password</label>
          <input
            v-model="password"
            type="password"
            required
            placeholder="Enter your password"
            class="w-full border rounded-lg px-4 py-3"
          />
        </div>

        <p v-if="error" class="text-red-600 text-sm">
          {{ error }}
        </p>

        <button
          type="submit"
          :disabled="submitting"
          class="w-full bg-blue-600 text-white py-3 rounded-lg hover:bg-blue-700 disabled:opacity-50"
        >
          {{ submitting ? 'Signing in...' : 'Login' }}
        </button>
      </form>

      <p class="text-center mt-6 text-gray-600">
        Don't have an account?
        <RouterLink to="/register" class="text-blue-600 font-medium">
          Sign Up
        </RouterLink>
      </p>
    </div>
  </div>
</template>
