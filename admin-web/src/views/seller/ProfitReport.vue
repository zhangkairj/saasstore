<template>
  <main>
    <h1>毛利报表</h1>
    <select v-model="period" @change="load">
      <option value="day">日</option>
      <option value="week">周</option>
      <option value="month">月</option>
    </select>
    <a :href="exportUrl" target="_blank">导出 Excel</a>
    <pre v-if="report">{{ JSON.stringify(report, null, 2) }}</pre>
    <router-link to="/orders">订单列表</router-link>
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { fetchProfitReport, profitExportUrl } from '../../api/orders';

const period = ref<'day' | 'week' | 'month'>('day');
const report = ref<Record<string, unknown> | null>(null);
const exportUrl = computed(() => profitExportUrl(period.value));

async function load() {
  report.value = await fetchProfitReport(period.value);
}

onMounted(load);
</script>