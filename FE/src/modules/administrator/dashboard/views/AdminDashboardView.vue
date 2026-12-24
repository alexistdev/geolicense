<script setup lang="ts">
import { RouterLink } from 'vue-router'

// DATA CONTOH: ganti seluruh objek ini dengan respons API dashboard jika sudah tersedia.
const dashboard = {
  activeLicenses: 10,
  totalRevenue: 100228,
  pendingClearances: 0,
  registeredUsers: 12,
  recentLicenses: [
    { key: 'GEOLIC-XXXXXXXX-00000001', holder: 'Pelanggan A', plan: 'FREE License GeoPOStik', status: 'Active' },
    { key: 'GEOLIC-XXXXXXXX-00000002', holder: 'Pelanggan B', plan: 'FREE GEORESTATE', status: 'Active' },
    { key: 'GEOLIC-XXXXXXXX-00000003', holder: 'Pelanggan C', plan: 'FREE License GeoPOStik', status: 'Active' },
    { key: 'GEOLIC-XXXXXXXX-00000004', holder: 'Pelanggan B', plan: 'FREE License GeoPOStik', status: 'Active' },
    { key: 'GEOLIC-XXXXXXXX-00000005', holder: 'Pelanggan B', plan: 'Free GeoBill', status: 'Active' },
  ],
  pendingInvoices: [] as { id: string; number: string; total: number; customer: string }[],
  onlineUsers: [] as { id: string; fullName: string; email: string }[],
}

const money = (value: number) =>
  new Intl.NumberFormat('id-ID', { style: 'currency', currency: 'IDR', maximumFractionDigits: 0 })
    .format(value)
    .replace(/\s/g, '')

const tiles = [
  { label: 'Active Licenses', value: dashboard.activeLicenses, icon: 'fas fa-check-circle', color: 'primary' },
  { label: 'Total Revenue', value: money(dashboard.totalRevenue), icon: 'fas fa-money-bill-wave', color: 'tertiary' },
  { label: 'Pending Clearances', value: dashboard.pendingClearances, icon: 'fas fa-exclamation', color: 'secondary' },
  { label: 'Registered Users', value: dashboard.registeredUsers, icon: 'fas fa-users', color: 'quaternary' },
]
</script>

<template>
  <div class="container-fluid">
    <header class="page-header">
      <h2>Dashboard</h2>
      <div class="right-wrapper text-end">
        <ol class="breadcrumbs">
          <li>
            <RouterLink to="/admin/dashboard" aria-label="Home"><i class="bx bx-home-alt"></i></RouterLink>
          </li>
          <li><span>Dashboard</span></li>
        </ol>
        <a class="sidebar-right-toggle"><i class="fas fa-chevron-left"></i></a>
      </div>
    </header>

    <p class="mb-4">Real-time overview of licenses, revenue and pending clearances.</p>

    <div class="row">
      <div v-for="tile in tiles" :key="tile.label" class="col-xl-3 col-md-6 mb-4">
        <section class="card card-featured-left h-100" :class="`card-featured-${tile.color}`">
          <div class="card-body">
            <div class="widget-summary">
              <div class="widget-summary-col widget-summary-col-icon">
                <div class="summary-icon" :class="`bg-${tile.color}`">
                  <i :class="tile.icon"></i>
                </div>
              </div>
              <div class="widget-summary-col">
                <div class="summary">
                  <h4 class="title">{{ tile.label }}</h4>
                  <div class="info">
                    <strong class="amount">{{ tile.value }}</strong>
                  </div>
                </div>
                <div class="summary-footer">
                  <span class="text-muted text-uppercase">GeoLicense</span>
                </div>
              </div>
            </div>
          </div>
        </section>
      </div>
    </div>

    <div class="row">
      <div class="col-lg-8 mb-4">
        <section class="card h-100">
          <header class="card-header">
            <div class="card-actions"><i class="fas fa-key"></i></div>
            <h2 class="card-title">Recently Issued Licenses</h2>
          </header>
          <div class="card-body">
            <div class="table-responsive">
              <table class="table table-bordered table-striped mb-0">
                <thead>
                  <tr>
                    <th>License Key</th>
                    <th>Holder</th>
                    <th>Plan</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="license in dashboard.recentLicenses" :key="license.key">
                    <td><span class="text-primary font-monospace">{{ license.key }}</span></td>
                    <td>{{ license.holder }}</td>
                    <td>{{ license.plan }}</td>
                    <td><span class="badge bg-primary text-uppercase">{{ license.status }}</span></td>
                  </tr>
                  <tr v-if="dashboard.recentLicenses.length === 0">
                    <td colspan="4" class="text-center">No licenses issued yet.</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </section>
      </div>

      <div class="col-lg-4 mb-4">
        <section class="card h-100">
          <header class="card-header">
            <h2 class="card-title">Awaiting Verification</h2>
          </header>
          <div class="card-body">
            <ul v-if="dashboard.pendingInvoices.length" class="list-unstyled mb-0">
              <li v-for="invoice in dashboard.pendingInvoices" :key="invoice.id" class="mb-3">
                <RouterLink :to="`/admin/invoices/${invoice.id}`" class="d-flex justify-content-between">
                  <span class="font-monospace">{{ invoice.number }}</span>
                  <strong>{{ money(invoice.total) }}</strong>
                </RouterLink>
                <small class="text-muted">{{ invoice.customer }}</small>
              </li>
            </ul>
            <p v-else class="mb-0">No payments awaiting verification.</p>
          </div>
        </section>
      </div>
    </div>

    <div class="row">
      <div class="col-12 mb-4">
        <section class="card">
          <header class="card-header">
            <div class="card-actions text-uppercase small">Active in last 5 min · Non-admin</div>
            <h2 class="card-title">
              <i class="fas fa-circle text-success me-2 small"></i>Online Now
              <span class="badge bg-secondary ms-2">{{ dashboard.onlineUsers.length }}</span>
            </h2>
          </header>
          <div class="card-body">
            <ul v-if="dashboard.onlineUsers.length" class="list-unstyled mb-0">
              <li v-for="user in dashboard.onlineUsers" :key="user.id">
                <strong>{{ user.fullName }}</strong> <span class="text-muted">{{ user.email }}</span>
              </li>
            </ul>
            <p v-else class="mb-0">No users are currently online.</p>
          </div>
        </section>
      </div>
    </div>
  </div>
</template>

<style scoped>
.card-actions {
  color: #abb4be;
}
</style>
