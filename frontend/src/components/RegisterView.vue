
<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { extractErrorMessage } from '../services/api'
import { useAuthStore } from '../stores/auth'
import { useAuth } from '../composables/useAuth'
import type { Role } from '../types'

const router = useRouter()
const auth = useAuthStore()

const {
  isValidEmail,
  validatePassword,
  validateConfirmPassword
} = useAuth()

const fullName = ref('')
const email = ref('')
const password = ref('')
const confirmPassword = ref('')
const role = ref<Role>('STAFF')

const error = ref('')
const submitting = ref(false)

const submit = async () => {
  error.value = ''

  if (!fullName.value.trim()) {
    error.value = 'Please enter your full name.'
    return
  }

  if (!isValidEmail(email.value)) {
    error.value = 'Please enter a valid email address.'
    return
  }

  const passwordError = validatePassword(password.value)

  if (passwordError) {
    error.value = passwordError
    return
  }

  const confirmError = validateConfirmPassword(
    password.value,
    confirmPassword.value
  )

  if (confirmError) {
    error.value = confirmError
    return
  }

  submitting.value = true

  try {
    await auth.register(
      fullName.value,
      email.value,
      password.value,
      role.value
    )

    router.push('/')
  } catch (err) {
    error.value = extractErrorMessage(err, 'Could not create account')
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="min-h-screen flex items-center justify-center bg-gray-100 px-4 py-8">
    <div class="w-full max-w-md bg-white p-8 rounded-xl shadow-lg">
      <h1 class="text-3xl font-bold text-center mb-2">
        Create Account
      </h1>

      <p class="text-gray-500 text-center mb-8">
        Register for your account
      </p>

      <form @submit.prevent="submit" class="space-y-5">

        <div>
          <label class="block mb-2 font-medium">Full Name</label>
          <input
            v-model="fullName"
            type="text"
            required
            placeholder="Enter your full name"
            class="w-full border rounded-lg px-4 py-3"
          />
        </div>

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
          <label class="block mb-2 font-medium">Account Role</label>

          <select
            v-model="role"
            class="w-full border rounded-lg px-4 py-3"
          >
            <option value="STAFF">Staff</option>
            <option value="ADMIN">Admin</option>
          </select>
        </div>

        <div>
          <label class="block mb-2 font-medium">Password</label>
          <input
            v-model="password"
            type="password"
            required
            minlength="6"
            placeholder="Enter password"
            class="w-full border rounded-lg px-4 py-3"
          />
        </div>

        <div>
          <label class="block mb-2 font-medium">Confirm Password</label>
          <input
            v-model="confirmPassword"
            type="password"
            required
            minlength="6"
            placeholder="Confirm password"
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
          {{ submitting ? 'Creating Account...' : 'Register' }}
        </button>

      </form>

      <p class="text-center mt-6 text-gray-600">
        Already have an account?
        <RouterLink to="/login" class="text-blue-600 font-medium">
          Sign In
        </RouterLink>
      </p>
    </div>
  </div>
</template>
