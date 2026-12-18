<template>
  <main>
    <h1>库存运营</h1>
    <p>滞销天数阈值：{{ slow.days }}</p>
    <p>滞销款式 ID：{{ (slow.productIds || []).join(', ') || '无' }}</p>
    <a :href="exportUrl" target="_blank">导出库存 Excel</a>
    <div>
      <label>归档商品 ID<input v-model.number="archiveId" /></label>
      <button type="button" @click="doArchive">标记过季归档</button>
    </div>
    <router-link to="/">返回</router-link>
  </main>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { archiveProduct, fetchSlowMoving, inventoryExportUrl } from '../../api/inventory';

const slow = ref<{ days: number; productIds: number[] }>({ days: 30, productIds: [] });
const archiveId = ref(0);
const exportUrl = inventoryExportUrl();

onMounted(async () => {
  slow.value = await fetchSlowMoving();
});

async function doArchive() {
  if (archiveId.value > 0) {
    await archiveProduct(archiveId.value);
    slow.value = await fetchSlowMoving();
  }
}
</script>