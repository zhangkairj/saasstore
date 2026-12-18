<template>
  <main class="page">
    <h1>拼单管理</h1>
    <form @submit.prevent="create">
      <input v-model.number="form.productId" type="number" placeholder="商品 ID" required />
      <input v-model="form.targetPerSizeJson" placeholder='目标 JSON 如 {"90":2,"100":2}' required />
      <input v-model="form.etaDesc" placeholder="预计到货说明" />
      <button type="submit">创建拼单</button>
    </form>
    <ul>
      <li v-for="c in campaigns" :key="c.id">
        <strong>#{{ c.id }}</strong> 商品 {{ c.productId }} — {{ c.status }}
        <pre>目标: {{ c.targetPerSizeJson }}</pre>
        <pre>进度: {{ JSON.stringify(c.progressBySize) }}</pre>
        <pre>差码: {{ JSON.stringify(c.gapBySize) }}</pre>
        <button v-if="c.status === 'OPEN'" @click="failNotify(c.id)">失败通知</button>
      </li>
    </ul>
  </main>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { http } from '../../api/http';

interface Campaign {
  id: number;
  productId: number;
  status: string;
  targetPerSizeJson: string;
  progressBySize: Record<string, number>;
  gapBySize: Record<string, number>;
}

const campaigns = ref<Campaign[]>([]);
const form = reactive({ productId: 1, targetPerSizeJson: '{"90":2,"100":2}', etaDesc: '' });

async function load() {
  const { data } = await http.get<Campaign[]>('/api/admin/v1/group-buy/campaigns');
  campaigns.value = data;
}

async function create() {
  await http.post('/api/admin/v1/group-buy/campaigns', form);
  await load();
}

async function failNotify(id: number) {
  await http.post(`/api/admin/v1/group-buy/campaigns/${id}/fail-notify`);
  await load();
}

onMounted(load);
</script>

<style scoped>
.page { padding: 1rem; max-width: 960px; }
form { display: flex; flex-wrap: wrap; gap: 0.5rem; margin-bottom: 1rem; }
li { margin-bottom: 1rem; border-bottom: 1px solid #eee; padding-bottom: 0.5rem; }
</style>