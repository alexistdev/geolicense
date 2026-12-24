<script setup lang="ts">
import { computed } from 'vue'
import { RouterView, useRoute } from 'vue-router'
import AdminLayout from '@/layouts/AdminLayout.vue'
import DashboardLayout from '@/layouts/DashboardLayout.vue'
const route = useRoute()

const layout = computed(() => {
  if (route.meta.layout === 'admin') return AdminLayout
  if (route.meta.layout === 'dashboard') return DashboardLayout
  return null
})
</script>

<template>
  <component v-if="layout" :is="layout">
    <RouterView />
  </component>
  <RouterView v-else />
</template>

<style>
/* Global styles are in src/assets/main.css */
</style>
