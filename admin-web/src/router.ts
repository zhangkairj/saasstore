import { createRouter, createWebHistory } from 'vue-router';
import Login from './views/Login.vue';
import ProductList from './views/seller/ProductList.vue';
import ProductEdit from './views/seller/ProductEdit.vue';
import IntentOrders from './views/seller/IntentOrders.vue';
import OrderList from './views/seller/OrderList.vue';
import ProfitReport from './views/seller/ProfitReport.vue';
import InventoryReport from './views/seller/InventoryReport.vue';
import GroupBuyManage from './views/seller/GroupBuyManage.vue';
import CrmCustomers from './views/seller/CrmCustomers.vue';
import Promotions from './views/seller/Promotions.vue';
import TenantList from './views/platform/TenantList.vue';
import Dashboard from './views/platform/Dashboard.vue';
import { getToken } from './api/http';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: Login },
    { path: '/', component: ProductList },
    { path: '/products/new', component: ProductEdit },
    { path: '/products/:id', component: ProductEdit, props: true },
    { path: '/intents', component: IntentOrders },
    { path: '/orders', component: OrderList },
    { path: '/reports/profit', component: ProfitReport },
    { path: '/inventory', component: InventoryReport },
    { path: '/group-buy', component: GroupBuyManage },
    { path: '/crm', component: CrmCustomers },
    { path: '/promotions', component: Promotions },
    { path: '/platform', component: Dashboard },
    { path: '/platform/tenants', component: TenantList },
  ],
});

router.beforeEach((to) => {
  if (to.path !== '/login' && !getToken()) {
    return '/login';
  }
  return true;
});

export default router;