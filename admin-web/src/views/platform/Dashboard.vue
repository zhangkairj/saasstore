<template>
  <main class="page">
    <h1>SaaS 运营看板</h1>
    <p>活跃租户：{{ metrics?.activeTenants ?? '—' }}</p>
    <p>7 日内到期：{{ metrics?.expiringWithin7Days ?? '—' }}</p>
    <router-link to="/platform/tenants">租户列表</router-link>
  </main>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { http } from '../../api/http';

interface Metrics {
  activeTenants: number;
  expiringWithin7Days: number;
}

const metrics = ref<Metrics | null>(null);

onMounted(async () => {
  const { data } = await http.get<Metrics>('/api/platform/v1/metrics');
  metrics.value = data;
});
</script>

<style scoped>
.page { padding: 1rem; }
</style>