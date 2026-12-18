<template>
  <main>
    <header>
      <h1>商品列表</h1>
      <nav>
        <router-link to="/products/new">新建商品</router-link>
        <router-link to="/intents">意向单</router-link>
        <router-link to="/orders">订单</router-link>
        <router-link to="/reports/profit">毛利</router-link>
        <router-link to="/inventory">库存</router-link>
      </nav>
    </header>
  <ul>
      <li v-for="p in products" :key="p.id">
        <router-link :to="`/products/${p.id}`">{{ p.title }}</router-link>
        <span>{{ p.safetyClassLabel }}</span>
      </li>
    </ul>
  </main>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { listProducts, type ProductSummary } from '../../api/catalog';

const products = ref<ProductSummary[]>([]);

onMounted(async () => {
  products.value = await listProducts();
});
</script>