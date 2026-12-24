<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import adminInvoiceService from '@/modules/administrator/billing/invoices/services/invoice.service.ts'
import type { InvoiceItem } from '@/modules/administrator/billing/invoices/services/invoice.service.ts'

const router = useRouter()
const PAGE_SIZE = 10

const invoices = ref<InvoiceItem[]>([])
const totalElements = ref(0)
const totalPages = ref(0)
const currentPage = ref(0)
const loading = ref(false)
const error = ref<string | null>(null)
const searchKeyword = ref('')

let searchTimer: ReturnType<typeof setTimeout> | null = null
function onSearchInput() {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    currentPage.value = 0
    fetchInvoices()
  }, 300)
}

async function fetchInvoices() {
  loading.value = true
  error.value = null
  try {
    const params = {
      page: currentPage.value,
      size: PAGE_SIZE,
      sortBy: 'createdDate',
      direction: 'desc' as const,
    }
    const res = searchKeyword.value.trim()
      ? await adminInvoiceService.searchInvoices(searchKeyword.value.trim(), params)
      : await adminInvoiceService.getAllInvoices(params)

    if (res.status) {
      invoices.value = res.payload.content
      totalElements.value = res.payload.totalElements
      totalPages.value = res.payload.totalPages
      currentPage.value = res.payload.number
    } else {
      invoices.value = []
      totalElements.value = 0
      totalPages.value = 0
      currentPage.value = 0
    }
  } catch (e: unknown) {
    const err = e as { response?: { data?: { messages?: string[] } } }
    error.value = err.response?.data?.messages?.[0] ?? 'Failed to load invoices. Please try again.'
  } finally {
    loading.value = false
  }
}

onMounted(fetchInvoices)

function goToPage(page: number) {
  if (page < 0 || page >= totalPages.value || page === currentPage.value) return
  currentPage.value = page
  fetchInvoices()
}

const showingFrom = computed(() =>
  totalElements.value === 0 ? 0 : currentPage.value * PAGE_SIZE + 1,
)
const showingTo = computed(() =>
  Math.min((currentPage.value + 1) * PAGE_SIZE, totalElements.value),
)

const pageNumbers = computed<(number | '...')[]>(() => {
  const total = totalPages.value
  const current = currentPage.value
  if (total <= 7) return Array.from({ length: total }, (_, i) => i)

  const pages: (number | '...')[] = [0]
  if (current > 2) pages.push('...')
  for (let i = Math.max(1, current - 1); i <= Math.min(total - 2, current + 1); i++) {
    pages.push(i)
  }
  if (current < total - 3) pages.push('...')
  pages.push(total - 1)
  return pages
})

function invoiceStatus(status: string): { label: string; cls: string } {
  if (status === 'PAID') return { label: 'Paid', cls: 'bg-success' }
  if (status === 'CANCELLED') return { label: 'Cancelled', cls: 'bg-danger' }
  if (status === 'AWAITING_VERIFICATION') return { label: 'Awaiting Verification', cls: 'bg-info' }
  return { label: 'Unpaid', cls: 'bg-warning text-dark' }
}

function formatAmount(amount: number, currency: string): string {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency }).format(amount)
}

function formatDate(dateStr: string): string {
  return new Intl.DateTimeFormat('en-US', { dateStyle: 'medium' }).format(new Date(dateStr))
}

const metrics = computed(() => [
  { label: 'Total Invoices', value: totalElements.value.toLocaleString(), icon: 'fas fa-file-invoice', color: 'primary' },
  { label: 'Paid', value: invoices.value.filter((i) => i.status === 'PAID').length, icon: 'fas fa-check-circle', color: 'tertiary' },
  { label: 'Pending', value: invoices.value.filter((i) => i.status === 'UNPAID').length, icon: 'fas fa-hourglass-half', color: 'secondary' },
  { label: 'This Page', value: invoices.value.length, icon: 'fas fa-list', color: 'quaternary' },
])

const toastClasses = { success: 'alert-success', warning: 'alert-warning', error: 'alert-danger' }

// --- Toast ---
interface Toast {
  id: number
  message: string
  type: 'success' | 'warning' | 'error'
}
const toasts = ref<Toast[]>([])
let toastSeq = 0

function showToast(message: string, type: Toast['type'] = 'success') {
  const id = ++toastSeq
  toasts.value.push({ id, message, type })
  setTimeout(() => {
    toasts.value = toasts.value.filter((t) => t.id !== id)
  }, 4000)
}

void showToast
</script>

<template>
  <div class="container-fluid">
    <header class="page-header">
      <h2>Invoices</h2>
      <div class="right-wrapper text-end">
        <ol class="breadcrumbs">
          <li>
            <RouterLink to="/admin/dashboard" aria-label="Home"><i class="bx bx-home-alt"></i></RouterLink>
          </li>
          <li><span>Invoices</span></li>
        </ol>
        <a class="sidebar-right-toggle"><i class="fas fa-chevron-left"></i></a>
      </div>
    </header>

    <p class="mb-4">Manage all invoices for GeoLicense</p>

    <!-- Metrics Cards -->
    <div class="row">
      <div v-for="metric in metrics" :key="metric.label" class="col-xl-3 col-md-6 mb-4">
        <section class="card card-featured-left h-100" :class="`card-featured-${metric.color}`">
          <div class="card-body">
            <div class="widget-summary">
              <div class="widget-summary-col widget-summary-col-icon">
                <div class="summary-icon" :class="`bg-${metric.color}`">
                  <i :class="metric.icon"></i>
                </div>
              </div>
              <div class="widget-summary-col">
                <div class="summary">
                  <h4 class="title">{{ metric.label }}</h4>
                  <div class="info">
                    <strong class="amount">{{ metric.value }}</strong>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </section>
      </div>
    </div>

    <!-- Data Table -->
    <section class="card mb-4">
      <header class="card-header">
        <h2 class="card-title">Invoice List</h2>
      </header>
      <div class="card-body">
        <div class="mb-3">
          <input
            v-model="searchKeyword"
            type="search"
            class="form-control search-input"
            placeholder="Search by invoice number..."
            aria-label="Search by invoice number"
            @input="onSearchInput"
          />
        </div>

        <div v-if="error" class="alert alert-danger" role="alert">
          <i class="fas fa-exclamation-circle me-1"></i> {{ error }}
        </div>

        <div class="table-responsive">
          <table class="table table-bordered table-striped mb-0">
            <thead>
              <tr>
                <th>Invoice No.</th>
                <th>Order No.</th>
                <th>Amount</th>
                <th>Issued At</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="loading">
                <td colspan="6" class="text-center py-5">
                  <span class="spinner-border spinner-border-sm me-2"></span> Loading invoices...
                </td>
              </tr>

              <tr v-else-if="invoices.length === 0">
                <td colspan="6" class="text-center py-5">No invoices found.</td>
              </tr>

              <tr
                v-for="item in invoices"
                v-else
                :key="item.id"
                role="button"
                @click="router.push({ name: 'admin-invoice-detail', params: { id: item.id } })"
              >
                <td class="align-middle"><strong class="font-monospace">{{ item.invoiceNumber }}</strong></td>
                <td class="align-middle"><span class="font-monospace">{{ item.orderNumber }}</span></td>
                <td class="align-middle"><strong>{{ formatAmount(item.totalAmount, item.currency) }}</strong></td>
                <td class="align-middle">{{ formatDate(item.issuedAt) }}</td>
                <td class="align-middle">
                  <span class="badge" :class="invoiceStatus(item.status).cls">
                    {{ invoiceStatus(item.status).label }}
                  </span>
                </td>
                <td class="align-middle" @click.stop>
                  <button
                    v-if="item.status === 'AWAITING_VERIFICATION'"
                    type="button"
                    class="btn btn-primary btn-sm"
                    @click="router.push({ name: 'admin-invoice-detail', params: { id: item.id } })"
                  >
                    <i class="fas fa-money-check-alt me-1"></i> Review Payment
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Pagination -->
        <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mt-3">
          <p class="mb-0">
            Showing <strong>{{ showingFrom }} - {{ showingTo }}</strong> of
            <strong>{{ totalElements.toLocaleString() }}</strong> invoices
          </p>
          <ul class="pagination mb-0">
            <li class="page-item" :class="{ disabled: currentPage === 0 }">
              <button
                type="button"
                class="page-link"
                aria-label="Previous page"
                :disabled="currentPage === 0"
                @click="goToPage(currentPage - 1)"
              >
                <i class="fas fa-chevron-left"></i>
              </button>
            </li>
            <li
              v-for="(p, i) in pageNumbers"
              :key="i"
              class="page-item"
              :class="{ active: p === currentPage, disabled: p === '...' }"
            >
              <span v-if="p === '...'" class="page-link">...</span>
              <button v-else type="button" class="page-link" @click="goToPage(p)">{{ p + 1 }}</button>
            </li>
            <li class="page-item" :class="{ disabled: currentPage >= totalPages - 1 }">
              <button
                type="button"
                class="page-link"
                aria-label="Next page"
                :disabled="currentPage >= totalPages - 1"
                @click="goToPage(currentPage + 1)"
              >
                <i class="fas fa-chevron-right"></i>
              </button>
            </li>
          </ul>
        </div>
      </div>
    </section>
  </div>

  <!-- Toast Stack -->
  <Teleport to="body">
    <div class="toast-stack">
      <TransitionGroup name="toast">
        <div
          v-for="toast in toasts"
          :key="toast.id"
          class="alert shadow mb-2"
          :class="toastClasses[toast.type]"
          role="alert"
        >
          {{ toast.message }}
        </div>
      </TransitionGroup>
    </div>
  </Teleport>
</template>

<style scoped>
.search-input {
  max-width: 18rem;
}

.toast-stack {
  position: fixed;
  right: 1.5rem;
  bottom: 1.5rem;
  z-index: 3000;
  max-width: 24rem;
}

.toast-enter-active,
.toast-leave-active,
.toast-move {
  transition: all 0.3s ease;
}
.toast-enter-from,
.toast-leave-to {
  opacity: 0;
  transform: translateX(100%);
}
</style>
