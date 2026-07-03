<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import AppLayout from '@/components/layout/AppLayout.vue'

const route = useRoute()

const hideLayout = computed(() => Boolean(route.meta?.hideLayout))
</script>

<template>
  <router-view v-if="hideLayout" />
  <AppLayout v-else>
    <router-view />
  </AppLayout>
</template>
