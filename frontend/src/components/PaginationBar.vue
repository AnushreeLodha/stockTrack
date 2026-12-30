<script setup lang="ts">
// shared pagination bar
defineProps<{
  page: number
  totalPages: number
  totalElements: number
  size: number
}>()

const emit = defineEmits<{
  (e: 'update:page', value: number): void
  (e: 'update:size', value: number): void
}>()
</script>

<template>
  <div class="flex flex-wrap items-center justify-between gap-3 px-4 py-3 border-t border-slate-200 bg-slate-50 text-sm text-slate-600">
    <div>
      Showing page {{ totalPages === 0 ? 0 : page + 1 }} of {{ totalPages }} ({{ totalElements }} total records)
    </div>

    <div class="flex items-center gap-3">
      <label class="flex items-center gap-2">
        <span>Rows:</span>
        <select
          :value="size"
          @change="emit('update:size', Number(($event.target as HTMLSelectElement).value))"
          class="border border-slate-300 rounded px-2 py-1 bg-white text-slate-700"
        >
          <option :value="10">10</option>
          <option :value="20">20</option>
          <option :value="50">50</option>
        </select>
      </label>

      <div class="flex items-center gap-1">
        <button
          type="button"
          :disabled="page <= 0"
          @click="emit('update:page', page - 1)"
          class="px-3 py-1 rounded border border-slate-300 bg-white text-slate-700 disabled:opacity-40 hover:bg-slate-100"
        >
          Prev
        </button>
        <button
          type="button"
          :disabled="totalPages === 0 || page >= totalPages - 1"
          @click="emit('update:page', page + 1)"
          class="px-3 py-1 rounded border border-slate-300 bg-white text-slate-700 disabled:opacity-40 hover:bg-slate-100"
        >
          Next
        </button>
      </div>
    </div>
  </div>
</template>
