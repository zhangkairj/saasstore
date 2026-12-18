<template>
  <main>
    <h1>买家意向单</h1>
    <router-link to="/">返回商品</router-link>
    <table>
      <thead>
        <tr>
          <th>ID</th><th>商品</th><th>尺码</th><th>数量</th><th>状态</th><th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="o in orders" :key="o.id">
          <td>{{ o.id }}</td>
          <td>{{ o.productTitle }}</td>
          <td>{{ o.sizeLabel }}</td>
          <td>{{ o.qty }}</td>
          <td>{{ o.status }}</td>
          <td>
            <button v-if="o.status === 'PENDING'" type="button" @click="confirm(o.id)">转订单</button>
          </td>
        </tr>
      </tbody>
    </table>
  </main>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { listIntentOrders, type IntentOrder } from '../../api/catalog';
import { confirmIntent } from '../../api/orders';

const orders = ref<IntentOrder[]>([]);
async function refresh() {
  orders.value = await listIntentOrders();
}
onMounted(refresh);

async function confirm(intentOrderId: number) {
  const paidFen = Number(prompt('实付金额(分)', '9500') || '0');
  await confirmIntent({
    intentOrderId,
    paidFen,
    freightFen: 0,
    source: 'SPOT',
  });
  await refresh();
}
</script>