<template>
  <main class="page">
    <h1>CRM 客户（专业版）</h1>
    <p v-if="error" class="err">{{ error }}</p>
    <table v-if="buyers.length">
      <thead>
        <tr><th>买家 ID</th><th>昵称</th><th>订单数</th><th>累计实付(分)</th><th>标签</th></tr>
      </thead>
      <tbody>
        <tr v-for="b in buyers" :key="b.buyerId">
          <td>{{ b.buyerId }}</td>
          <td>{{ b.nickname }}</td>
          <td>{{ b.orderCount }}</td>
          <td>{{ b.paidTotalFen }}</td>
          <td>
            <button @click="loadTags(b.buyerId)">查看</button>
            <span v-for="t in tags[b.buyerId] || []" :key="t">{{ t }} </span>
          </td>
        </tr>
      </tbody>
    </table>
  </main>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { http } from '../../api/http';

interface Buyer {
  buyerId: number;
  nickname: string;
  orderCount: number;
  paidTotalFen: number;
}

const buyers = ref<Buyer[]>([]);
const tags = ref<Record<number, string[]>>({});
const error = ref('');

onMounted(async () => {
  try {
    const { data } = await http.get<Buyer[]>('/api/admin/v1/crm/buyers');
    buyers.value = data;
  } catch (e: unknown) {
    error.value = '需要专业版套餐';
  }
});

async function loadTags(buyerId: number) {
  const { data } = await http.get<string[]>(`/api/admin/v1/crm/buyers/${buyerId}/tags`);
  tags.value[buyerId] = data;
}
</script>

<style scoped>
.page { padding: 1rem; }
.err { color: #c00; }
table { width: 100%; border-collapse: collapse; }
th, td { border: 1px solid #ddd; padding: 0.4rem; }
</style>