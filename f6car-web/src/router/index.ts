import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import LoginView from '../views/LoginView.vue'
import WorkOrderListView from '../views/WorkOrderListView.vue'
import WorkOrderDetailView from '../views/WorkOrderDetailView.vue'
import WorkOrderEditView from '../views/WorkOrderEditView.vue'
import CustomItemsView from '../views/CustomItemsView.vue'
import MemberCardView from '../views/MemberCardView.vue'

const routes: RouteRecordRaw[] = [
  { path: '/', redirect: '/login' },
  { path: '/login', name: 'Login', component: LoginView, meta: { noTab: true } },
  { path: '/home', name: 'Home', component: HomeView },
  { path: '/work-order/list', name: 'WorkOrderList', component: WorkOrderListView },
  { path: '/work-order/detail/:id', name: 'WorkOrderDetail', component: WorkOrderDetailView },
  { path: '/work-order/custom-items', name: 'CustomItems', component: CustomItemsView },
  { path: '/work-order/edit/:id?', name: 'WorkOrderEdit', component: WorkOrderEditView },
  { path: '/member-card', name: 'MemberCard', component: MemberCardView, meta: { noTab: true } },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router
