<template>
  <main>
    <h1>订单与毛利</h1>
    <nav>
      <router-link to="/">商品</router-link>
      <router-link to="/intents">意向单</router-link>
      <router-link to="/reports/profit">毛利报表</router-link>
    </nav>
    <table>
      <thead>
        <tr>
          <th>单号</th><th>来源</th><th>实付(分)</th><th>运费</th><th>毛利</th><th>状态</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="o in orders" :key="o.id">
          <td>{{ o.orderNo }}</td>
          <td>{{ o.source }}</td>
          <td>{{ o.paidFen }}</td>
          <td>{{ o.freightFen }}</td>
          <td>{{ o.profitFen }}</td>
          <td>{{ o.status }}</td>
        </tr>
      </tbody>
    </table>
  </main>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { listOrders, type OrderRow } from '../../api/orders';

const orders = ref<OrderRow[]>([]);
onMounted(async () => {
  orders.value = await listOrders();
});
</script>