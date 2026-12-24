<script setup lang="ts">
const activeClearances = [
  { id: '#L-992-X', holder: 'AquaDynamics Corp.', initials: 'AQ', status: 'Active', date: 'Aug 12, 2023', value: '$142,000' },
  { id: '#L-042-S', holder: 'Nebula Systems', initials: 'NS', status: 'Active', date: 'Jul 28, 2023', value: '$89,200' },
  { id: '#L-811-C', holder: 'CoreTech Indust.', initials: 'CT', status: 'Pending', date: 'Sep 01, 2023', value: '$210,000' },
]

const securityPulse = [
  { color: 'bg-primary', title: 'Key Generated: UNIT_42', time: '2 minutes ago by System' },
  { color: 'bg-danger', title: 'Failed Login Attempt', time: '14 minutes ago from IP: 192.0.0.1' },
  { color: 'bg-success', title: 'Licence Renewed: Ent_Sovereign', time: '1 hour ago' },
  { color: 'bg-secondary', title: 'Migration Complete', time: '3 hours ago' },
]

const chartBars = [40, 65, 55, 85, 45, 70, 60, 90]
</script>

<template>
  <div class="container-fluid">

    <!-- Page Header -->
    <section class="page-header">
      <div class="page-header-row">
        <div class="page-header-column">
          <h2 class="page-title">Dashboard</h2>
          <ol class="breadcrumbs">
            <li><a href="#">Home</a></li>
            <li class="active">Dashboard</li>
          </ol>
        </div>
      </div>
    </section>

    <!-- Row 1: Stat Cards -->
    <div class="row">

      <div class="col-xl-3 col-md-6 mb-4">
        <section class="card card-featured-left card-featured-primary h-100">
          <div class="card-body">
            <div class="widget-summary">
              <div class="widget-summary-col widget-summary-col-icon">
                <div class="summary-icon bg-primary">
                  <i class="fas fa-key"></i>
                </div>
              </div>
              <div class="widget-summary-col">
                <div class="summary">
                  <h4 class="title">Active Licenses</h4>
                  <div class="info">
                    <strong class="amount">12,842</strong>
                  </div>
                </div>
                <div class="summary-footer">
                  <span class="text-primary"><i class="fas fa-arrow-up me-1"></i>+14.2% from last cycle</span>
                </div>
              </div>
            </div>
          </div>
        </section>
      </div>

      <div class="col-xl-3 col-md-6 mb-4">
        <section class="card card-featured-left card-featured-secondary h-100">
          <div class="card-body">
            <div class="widget-summary">
              <div class="widget-summary-col widget-summary-col-icon">
                <div class="summary-icon bg-secondary">
                  <i class="fas fa-dollar-sign"></i>
                </div>
              </div>
              <div class="widget-summary-col">
                <div class="summary">
                  <h4 class="title">Total Revenue</h4>
                  <div class="info">
                    <strong class="amount">$4.2M</strong>
                  </div>
                </div>
                <div class="summary-footer">
                  <span class="text-muted">Invoiced Monthly</span>
                </div>
              </div>
            </div>
          </div>
        </section>
      </div>

      <div class="col-xl-3 col-md-6 mb-4">
        <section class="card card-featured-left card-featured-tertiary h-100">
          <div class="card-body">
            <div class="widget-summary">
              <div class="widget-summary-col widget-summary-col-icon">
                <div class="summary-icon bg-tertiary">
                  <i class="fas fa-exclamation-triangle"></i>
                </div>
              </div>
              <div class="widget-summary-col">
                <div class="summary">
                  <h4 class="title">Pending Clearances</h4>
                  <div class="info">
                    <strong class="amount">84</strong>
                    <span class="text-tertiary ms-1">(12 critical)</span>
                  </div>
                </div>
                <div class="summary-footer">
                  <a class="text-muted text-uppercase" href="#">(view all)</a>
                </div>
              </div>
            </div>
          </div>
        </section>
      </div>

      <div class="col-xl-3 col-md-6 mb-4">
        <section class="card card-featured-left card-featured-quaternary h-100">
          <div class="card-body">
            <div class="widget-summary">
              <div class="widget-summary-col widget-summary-col-icon">
                <div class="summary-icon bg-quaternary">
                  <i class="fas fa-shield-alt"></i>
                </div>
              </div>
              <div class="widget-summary-col">
                <div class="summary">
                  <h4 class="title">Security Score</h4>
                  <div class="info">
                    <strong class="amount">98%</strong>
                  </div>
                </div>
                <div class="summary-footer">
                  <span class="text-success"><i class="fas fa-check-circle me-1"></i>Optimal Integrity</span>
                </div>
              </div>
            </div>
          </div>
        </section>
      </div>

    </div>

    <!-- Row 2: Chart + Security Pulse -->
    <div class="row">

      <!-- License Distribution Chart -->
      <div class="col-lg-8 mb-4">
        <section class="card">
          <header class="card-header">
            <div class="card-actions">
              <a href="#" class="card-action card-action-toggle" data-card-toggle></a>
            </div>
            <h2 class="card-title">License Distribution</h2>
            <p class="card-subtitle">Real-time throughput and allocation volume across clusters.</p>
          </header>
          <div class="card-body">
            <div class="d-flex justify-content-end gap-2 mb-3">
              <span class="badge bg-primary">30 DAYS</span>
              <span class="badge bg-secondary">ALL TIME</span>
            </div>
            <!-- Mock Bar Chart -->
            <div class="d-flex align-items-end gap-2" style="height: 200px;">
              <div
                v-for="(bar, i) in chartBars"
                :key="i"
                class="flex-fill bg-primary rounded-top"
                :style="{ height: bar + '%', opacity: i === 3 ? '1' : '0.4' }"
              ></div>
            </div>
            <div class="d-flex justify-content-between mt-2">
              <small class="text-muted">AUG 01</small>
              <small class="text-muted">AUG 08</small>
              <small class="text-muted">AUG 15</small>
              <small class="text-muted">AUG 22</small>
              <small class="text-muted">AUG 29</small>
            </div>
          </div>
        </section>
      </div>

      <!-- Security Pulse -->
      <div class="col-lg-4 mb-4">
        <section class="card">
          <header class="card-header">
            <h2 class="card-title">Security Pulse</h2>
          </header>
          <div class="card-body">
            <ul class="simple-bullet-list" style="list-style: none; padding: 0; margin: 0;">
              <li v-for="(item, i) in securityPulse" :key="i" class="d-flex align-items-start gap-3 mb-3">
                <span class="rounded-circle mt-1 flex-shrink-0" :class="item.color" style="width: 10px; height: 10px; display: inline-block;"></span>
                <div>
                  <p class="mb-0 fw-bold" style="font-size: 0.875rem;">{{ item.title }}</p>
                  <small class="text-muted">{{ item.time }}</small>
                </div>
              </li>
            </ul>
            <div class="mt-3">
              <a href="#" class="btn btn-default btn-sm w-100">View Security Audit</a>
            </div>
          </div>
        </section>
      </div>

    </div>

    <!-- Row 3: Active Clearances Table -->
    <div class="row">
      <div class="col-12 mb-4">
        <section class="card">
          <header class="card-header">
            <div class="card-actions">
              <a href="#" class="card-action card-action-toggle" data-card-toggle></a>
            </div>
            <h2 class="card-title">Active Clearances Ledger</h2>
          </header>
          <div class="card-body">
            <div class="table-responsive">
              <table class="table table-bordered table-striped mb-0">
                <thead>
                  <tr>
                    <th>License ID</th>
                    <th>Holder</th>
                    <th>Status</th>
                    <th>Issued</th>
                    <th class="text-end">Value</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="item in activeClearances" :key="item.id">
                    <td><strong>{{ item.id }}</strong></td>
                    <td>
                      <div class="d-flex align-items-center gap-2">
                        <span class="badge bg-secondary">{{ item.initials }}</span>
                        {{ item.holder }}
                      </div>
                    </td>
                    <td>
                      <span :class="item.status === 'Active' ? 'badge bg-success' : 'badge bg-warning text-dark'">
                        {{ item.status }}
                      </span>
                    </td>
                    <td class="text-muted">{{ item.date }}</td>
                    <td class="text-end fw-bold">{{ item.value }}</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </section>
      </div>
    </div>

  </div>
</template>
