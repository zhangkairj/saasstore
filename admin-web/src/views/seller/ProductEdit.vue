<template>
  <main>
    <h1>{{ isNew ? '新建商品' : '商品详情 / 录入 SKU' }}</h1>
    <form v-if="isNew" @submit.prevent="create">
      <label>分类 ID<input v-model.number="form.categoryId" /></label>
      <label>名称<input v-model="form.title" required /></label>
      <label>面料<input v-model="form.fabricDesc" /></label>
      <label>A 类标识<input v-model="form.safetyClassLabel" /></label>
      <label>倍率(190=1.9)<input v-model.number="form.markupRate" /></label>
      <label>图片 URL<input v-model="imageUrl" /></label>
      <button type="submit">创建</button>
    </form>
    <section v-else>
      <p>{{ detail?.title }} — {{ detail?.fabricDesc }}</p>
      <h2>批量录入 SKU</h2>
      <label>尺码<input v-model="skuLine.sizeLabel" /></label>
      <label>进价(分)<input v-model.number="skuLine.costFen" /></label>
      <label>库存<input v-model.number="skuLine.stockQty" /></label>
      <button type="button" @click="addSku">添加 SKU</button>
      <ul>
        <li v-for="s in detail?.skus ?? []" :key="s.id">
          {{ s.sizeLabel }} — ¥{{ (s.priceFen / 100).toFixed(2) }}
          — {{ s.inStock ? '有货' : '无货' }}
        </li>
      </ul>
    </section>
    <router-link to="/">返回列表</router-link>
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import {
  batchSkus,
  createProduct,
  getProduct,
  type ProductDetail,
} from '../../api/catalog';

const route = useRoute();
const router = useRouter();
const productId = computed(() => Number(route.params.id));
const isNew = computed(() => route.path.endsWith('/new'));
const detail = ref<ProductDetail | null>(null);
const imageUrl = ref('https://example.com/product.jpg');
const form = reactive({
  categoryId: 1,
  title: '',
  fabricDesc: '',
  safetyClassLabel: 'A类',
  markupRate: 190,
});
const skuLine = reactive({
  sizeLabel: '90',
  costFen: 5000,
  priceFen: 0,
  stockQty: 10,
});

onMounted(async () => {
  if (!isNew.value && productId.value) {
    detail.value = await getProduct(productId.value);
  }
});

async function create() {
  const { id } = await createProduct({
    ...form,
    sizeChartJson: '{}',
    imageUrls: [imageUrl.value],
  });
  await router.push(`/products/${id}`);
  detail.value = await getProduct(id);
}

async function addSku() {
  if (!productId.value) return;
  await batchSkus(productId.value, [{ ...skuLine }]);
  detail.value = await getProduct(productId.value);
}
</script>