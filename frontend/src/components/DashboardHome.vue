<script setup lang="ts">
// role dashboard switch
import { useAuthStore } from '../stores/auth'
import Dashboard from './Dashboard.vue'
import StaffDashboard from './StaffDashboard.vue'

const auth = useAuthStore()
</script>

<template>
  <Dashboard v-if="auth.isAdmin" />
  <StaffDashboard v-else />
</template>
