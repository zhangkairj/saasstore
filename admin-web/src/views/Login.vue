<template>
  <main class="login">
    <h1>卖家登录</h1>
    <form @submit.prevent="onSubmit">
      <label>租户 ID<input v-model.number="tenantId" type="number" /></label>
      <label>用户名<input v-model="username" /></label>
      <label>密码<input v-model="password" type="password" /></label>
      <button type="submit">登录</button>
      <p v-if="error" class="err">{{ error }}</p>
    </form>
  </main>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { login } from '../api/catalog';

const router = useRouter();
const tenantId = ref(1);
const username = ref('seller');
const password = ref('seller123');
const error = ref('');

async function onSubmit() {
  error.value = '';
  try {
    await login(tenantId.value, username.value, password.value);
    await router.push('/');
  } catch (e) {
    error.value = e instanceof Error ? e.message : '登录失败';
  }
}
</script>

<style scoped>
.login { max-width: 360px; margin: 2rem auto; }
label { display: block; margin-bottom: 0.75rem; }
input { width: 100%; margin-top: 0.25rem; }
.err { color: #c00; }
</style>