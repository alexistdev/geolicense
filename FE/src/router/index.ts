import { createRouter, createWebHistory } from 'vue-router'
import DashboardView from '../views/DashboardView.vue'
import AdminDashboardView from '@/modules/administrator/dashboard/views/AdminDashboardView.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import LicenseView from '@/modules/user/license/views/LicenseView.vue'
import MasterUserView from '@/modules/administrator/master/views/MasterUserView.vue'
import MasterProductView from '@/modules/administrator/master/views/MasterProductView.vue'
import MasterLicenseTypeView from '@/modules/administrator/master/views/MasterLicenseTypeView.vue'
import LicenseDetailView from '@/modules/user/license/views/LicenseDetailView.vue'
import MarketplaceView from '@/modules/user/marketplace/views/MarketplaceView.vue'
import MarketplaceDetailView from '@/modules/user/marketplace/views/MarketplaceDetailView.vue'
import InvoiceView from '@/modules/user/invoice/views/InvoiceView.vue'
import InvoiceDetailView from '@/modules/user/invoice/views/InvoiceDetailView.vue'
import InvoicePaymentView from '@/modules/user/invoice/views/InvoicePaymentView.vue'
import BillingInvoiceView from '@/modules/administrator/billing/invoices/views/BillingInvoiceView.vue'
import BillingDetailInvoiceView from '@/modules/administrator/billing/invoices/views/BillingDetailInvoiceView.vue'
declare module 'vue-router' {
  interface RouteMeta {
    layout?: 'admin' | 'dashboard'
    title?: string
  }
}
const title_admin: string = 'Dashboard — GeoLicense Admin';
const title_user: string = 'Licenses — GeoLicense';

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/login',
    },
    {
      path: '/admin/dashboard',
      name: 'admin-dashboard',
      component: AdminDashboardView,
      meta: { layout: 'admin', title: title_admin },
    },
    {
      path: '/admin/users',
      name: 'admin-user',
      component: MasterUserView,
      meta: { layout: 'admin', title: title_admin },
    },
    {
      path: '/admin/products',
      name: 'admin-product',
      component: MasterProductView,
      meta: { layout: 'admin', title: title_admin },
    },
    {
      path: '/admin/invoices',
      name: 'admin-invoice',
      component: BillingInvoiceView,
      meta: { layout: 'admin', title: title_admin },
    },
    {
      path: '/admin/invoices/:id',
      name: 'admin-invoice-detail',
      component: BillingDetailInvoiceView,
      meta: { layout: 'admin', title: title_admin },
    },
    {
      path: '/admin/license_types',
      name: 'admin-license-type',
      component: MasterLicenseTypeView,
      meta: { layout: 'admin', title: title_admin },
    },
    {
      path: '/user/dashboard',
      name: 'user-dashboard',
      component: DashboardView,
      meta: { layout: 'dashboard', title: title_user },
    },
    {
      path: '/user/marketplace',
      name: 'user-marketplace',
      component: MarketplaceView,
      meta: { layout: 'dashboard', title: title_user },
    },
    {
      path: '/user/invoice',
      name: 'user-invoice',
      component: InvoiceView,
      meta: { layout: 'dashboard', title: title_user },
    },
    {
      path: '/user/invoice/:id',
      name: 'user-invoice-detail',
      component: InvoiceDetailView,
      meta: { layout: 'dashboard', title: title_user },
    },
    {
      path: '/user/invoice/:id/payment',
      name: 'user-invoice-payment',
      component: InvoicePaymentView,
      meta: { layout: 'dashboard', title: title_user },
    },
    {
      path: '/user/marketplace/:productId',
      name: 'user-marketplace-detail',
      component: MarketplaceDetailView,
      meta: { layout: 'dashboard', title: title_user },
    },
    {
      path: '/user/license',
      name: 'user-license',
      component: LicenseView,
      meta: { layout: 'dashboard', title: title_user },
    },
    {
      path: '/user/license/:id',
      name: 'user-license-detail',
      component: LicenseDetailView,
      meta: { layout: 'dashboard', title: title_user },
    },
    {
      path: '/login',
      name: 'login',
      component: LoginView,
      meta: { title: title_user },
    },
    {
      path: '/register',
      name: 'register',
      component: RegisterView,
      meta: { title: title_user },
    },
  ],
})

router.afterEach((to) =>{
  const title = to.meta.title;
  document.title = typeof title === 'string' ? title : 'GeoLicense'
})

export default router
