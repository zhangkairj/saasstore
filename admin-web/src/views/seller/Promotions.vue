<template>
  <main class="page">
    <h1>营销活动（专业版）</h1>
    <form @submit.prevent="create">
      <input v-model="name" placeholder="活动名称" required />
      <input v-model.number="minAmountFen" type="number" placeholder="满额(分)" />
      <input v-model.number="discountFen" type="number" placeholder="减额(分)" />
      <button type="submit">创建满减</button>
    </form>
    <ul>
      <li v-for="p in promotions" :key="p.id">{{ p.name }} — {{ p.type }}</li>
    </ul>
  </main>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { http } from '../../api/http';

interface Promotion {
  id: number;
  name: string;
  type: string;
}

const promotions = ref<Promotion[]>([]);
const name = ref('');
const minAmountFen = ref(10000);
const discountFen = ref(500);

async function load() {
  const { data } = await http.get<Promotion[]>('/api/admin/v1/promotions');
  promotions.value = data;
}

async function create() {
  await http.post('/api/admin/v1/promotions/full-reduction', {
    name: name.value,
    minAmountFen: minAmountFen.value,
    discountFen: discountFen.value,
  });
  name.value = '';
  await load();
}

onMounted(load);
</script>

<style scoped>
.page { padding: 1rem; }
form { display: flex; gap: 0.5rem; margin-bottom: 1rem; flex-wrap: wrap; }
</style>