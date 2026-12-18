<template>
  <main class="page">
    <h1>租户管理</h1>
    <form @submit.prevent="create">
      <input v-model="name" placeholder="租户名称" required />
      <select v-model="planType">
        <option value="BASIC">基础版</option>
        <option value="PRO">专业版</option>
      </select>
      <button type="submit">开通</button>
    </form>
    <table>
      <thead>
        <tr><th>ID</th><th>名称</th><th>套餐</th><th>状态</th><th>操作</th></tr>
      </thead>
      <tbody>
        <tr v-for="t in tenants" :key="t.id">
          <td>{{ t.id }}</td>
          <td>{{ t.name }}</td>
          <td>{{ t.planType }}</td>
          <td>{{ t.status }}</td>
          <td>
            <button @click="toggle(t)">{{ t.status === 'ACTIVE' ? '禁用' : '启用' }}</button>
            <button @click="setPro(t)">升 PRO</button>
          </td>
        </tr>
      </tbody>
    </table>
  </main>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { http } from '../../api/http';

interface Tenant {
  id: number;
  name: string;
  planType: string;
  status: string;
}

const tenants = ref<Tenant[]>([]);
const name = ref('');
const planType = ref('BASIC');

async function load() {
  const { data } = await http.get<Tenant[]>('/api/platform/v1/tenants');
  tenants.value = data;
}

async function create() {
  await http.post('/api/platform/v1/tenants', { name: name.value, planType: planType.value });
  name.value = '';
  await load();
}

async function toggle(t: Tenant) {
  const status = t.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE';
  await http.patch(`/api/platform/v1/tenants/${t.id}/status`, { status });
  await load();
}

async function setPro(t: Tenant) {
  await http.patch(`/api/platform/v1/tenants/${t.id}/plan`, { planType: 'PRO' });
  await load();
}

onMounted(load);
</script>

<style scoped>
.page { padding: 1rem; }
table { width: 100%; border-collapse: collapse; margin-top: 1rem; }
th, td { border: 1px solid #ddd; padding: 0.4rem; }
</style>