<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import adminInvoiceService from '@/modules/administrator/billing/invoices/services/invoice.service.ts'
import type { InvoiceDetail } from '@/modules/user/invoice/models/invoice.response.ts'

const route = useRoute()
const router = useRouter()

const invoice = ref<InvoiceDetail | null>(null)
const loading = ref(false)
const error = ref<string | null>(null)

const confirmAction = ref<'approve' | 'reject' | null>(null)
const actionLoading = ref(false)
const actionError = ref<string | null>(null)
const actionSuccess = ref<string | null>(null)

const invoiceId = computed(() => route.params['id'] as string)

async function fetchDetail() {
  if (!invoiceId.value) return
  loading.value = true
  error.value = null
  try {
    const res = await adminInvoiceService.getInvoiceDetail(invoiceId.value)
    if (res.status) {
      invoice.value = res.payload
    } else {
      error.value = res.messages[0] ?? 'Failed to load invoice.'
    }
  } catch (e: unknown) {
    const err = e as { response?: { data?: { messages?: string[] } } }
    error.value = err.response?.data?.messages?.[0] ?? 'Failed to load invoice.'
  } finally {
    loading.value = false
  }
}

async function confirmAndExecute() {
  if (!confirmAction.value) return
  actionLoading.value = true
  actionError.value = null
  try {
    if (confirmAction.value === 'approve') {
      await adminInvoiceService.validateInvoice(invoiceId.value)
      actionSuccess.value = 'Payment approved. License has been issued.'
    } else {
      await adminInvoiceService.rejectPayment(invoiceId.value)
      actionSuccess.value = 'Payment rejected successfully.'
    }
    confirmAction.value = null
    await fetchDetail()
  } catch (e: unknown) {
    const err = e as { response?: { data?: { messages?: string[] } } }
    actionError.value = err.response?.data?.messages?.[0] ?? 'Action failed. Please try again.'
    confirmAction.value = null
  } finally {
    actionLoading.value = false
  }
}

function formatDate(dateStr: string): string {
  return new Intl.DateTimeFormat('en-US', { dateStyle: 'medium' }).format(new Date(dateStr))
}

function formatAmount(amount: number, currency: string): string {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency }).format(amount)
}

function invoiceStatus(status: string): { label: string; cls: string } {
  if (status === 'PAID') return { label: 'Paid', cls: 'bg-success' }
  if (status === 'CANCELLED') return { label: 'Cancelled', cls: 'bg-danger' }
  if (status === 'AWAITING_VERIFICATION') return { label: 'Awaiting Verification', cls: 'bg-info' }
  return { label: 'Unpaid', cls: 'bg-warning text-dark' }
}

onMounted(() => fetchDetail())
</script>

<template>
  <div class="container-fluid">
    <header class="page-header">
      <h2>Invoice Detail</h2>
      <div class="right-wrapper text-end">
        <ol class="breadcrumbs">
          <li>
            <RouterLink to="/admin/dashboard" aria-label="Home"><i class="bx bx-home-alt"></i></RouterLink>
          </li>
          <li><RouterLink :to="{ name: 'admin-invoice' }">Invoices</RouterLink></li>
          <li><span>Detail</span></li>
        </ol>
        <a class="sidebar-right-toggle"><i class="fas fa-chevron-left"></i></a>
      </div>
    </header>

    <div v-if="loading" class="text-center py-5">
      <span class="spinner-border spinner-border-sm me-2"></span> Loading invoice...
    </div>

    <template v-else-if="error">
      <div class="alert alert-danger" role="alert">
        <i class="fas fa-exclamation-circle me-1"></i> {{ error }}
      </div>
      <button type="button" class="btn btn-default" @click="router.push({ name: 'admin-invoice' })">
        Back to Invoices
      </button>
    </template>

    <template v-else-if="invoice">
      <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
        <button type="button" class="btn btn-default" @click="router.push({ name: 'admin-invoice' })">
          <i class="fas fa-arrow-left me-1"></i> Back to Invoices
        </button>
        <div v-if="invoice.status === 'AWAITING_VERIFICATION'" class="d-flex gap-2">
          <button type="button" class="btn btn-success" @click="confirmAction = 'approve'">
            <i class="fas fa-check me-1"></i> Approve
          </button>
          <button type="button" class="btn btn-danger" @click="confirmAction = 'reject'">
            <i class="fas fa-times me-1"></i> Reject
          </button>
        </div>
      </div>

      <div class="row">
        <div class="col-lg-4 mb-4">
          <section class="card card-featured-left card-featured-primary h-100">
            <header class="card-header">
              <h2 class="card-title">Amount Due</h2>
            </header>
            <div class="card-body">
              <h3 class="amount-due">{{ formatAmount(invoice.totalAmount, invoice.currency) }}</h3>
              <p class="mb-0 text-uppercase">{{ invoice.currency }}</p>
            </div>
          </section>
        </div>

        <div class="col-lg-8 mb-4">
          <section class="card h-100">
            <header class="card-header">
              <h2 class="card-title">Invoice Metadata</h2>
            </header>
            <div class="card-body">
              <dl class="row mb-0">
                <dt class="col-sm-4">Invoice Number</dt>
                <dd class="col-sm-8 font-monospace">{{ invoice.invoiceNumber }}</dd>
                <dt class="col-sm-4">Order Number</dt>
                <dd class="col-sm-8 font-monospace">{{ invoice.orderNumber }}</dd>
                <dt class="col-sm-4">Issued Date</dt>
                <dd class="col-sm-8">{{ formatDate(invoice.issuedAt) }}</dd>
                <dt class="col-sm-4">Status</dt>
                <dd class="col-sm-8">
                  <span class="badge" :class="invoiceStatus(invoice.status).cls">
                    {{ invoiceStatus(invoice.status).label }}
                  </span>
                </dd>
                <dt class="col-sm-4">Unique Code</dt>
                <dd class="col-sm-8 font-monospace mb-0">{{ invoice.uniqueCode }}</dd>
              </dl>
            </div>
          </section>
        </div>
      </div>

      <section class="card mb-4">
        <header class="card-header">
          <div class="card-actions item-count">
            {{ invoice.items.length }} item{{ invoice.items.length !== 1 ? 's' : '' }}
          </div>
          <h2 class="card-title">Order Items</h2>
        </header>
        <div class="card-body">
          <div class="table-responsive">
            <table class="table table-bordered table-striped mb-0">
              <thead>
                <tr>
                  <th>Product</th>
                  <th>Plan</th>
                  <th>Billing</th>
                  <th>Duration</th>
                  <th>Qty</th>
                  <th>Unit Price</th>
                  <th>Total</th>
                </tr>
              </thead>
              <tbody>
                <tr v-if="invoice.items.length === 0">
                  <td colspan="7" class="text-center py-5">No items found.</td>
                </tr>
                <tr v-for="(item, idx) in invoice.items" v-else :key="idx">
                  <td class="align-middle">
                    <strong>{{ item.productName }}</strong>
                    <small class="d-block">v{{ item.productVersion }} · {{ item.licenseTypeName }}</small>
                  </td>
                  <td class="align-middle">
                    {{ item.planName }}
                    <span v-if="item.isTrial" class="badge bg-tertiary ms-1">Trial</span>
                  </td>
                  <td class="align-middle text-capitalize">{{ item.billingCycle.toLowerCase() }}</td>
                  <td class="align-middle">{{ item.durationDays }}d</td>
                  <td class="align-middle">{{ item.quantity }}</td>
                  <td class="align-middle">{{ formatAmount(item.unitPrice, invoice.currency) }}</td>
                  <td class="align-middle"><strong>{{ formatAmount(item.totalPrice, invoice.currency) }}</strong></td>
                </tr>
              </tbody>
              <tfoot>
                  <tr>
                    <td colspan="6" class="text-end">Subtotal</td>
                    <td>{{ formatAmount(invoice.amount, invoice.currency) }}</td>
                  </tr>
                  <tr>
                    <td colspan="6" class="text-end">Discount</td>
                    <td><span class="text-success">− {{ formatAmount(invoice.discount, invoice.currency) }}</span></td>
                  </tr>
                  <tr>
                    <td colspan="6" class="text-end">Tax</td>
                    <td>+ {{ formatAmount(invoice.tax, invoice.currency) }}</td>
                  </tr>
                  <tr>
                    <td colspan="6" class="text-end">Unique Code</td>
                    <td><span class="font-monospace">+ {{ invoice.uniqueCode }}</span></td>
                  </tr>
                  <tr>
                    <td colspan="6" class="text-end"><strong>Total</strong></td>
                    <td><strong class="text-primary">{{ formatAmount(invoice.totalAmount, invoice.currency) }}</strong></td>
                  </tr>
              </tfoot>
            </table>
          </div>
        </div>
      </section>
    </template>
  </div>

  <!-- Action success / error banner -->
  <Teleport to="body">
    <div class="toast-stack">
      <Transition name="toast">
        <div v-if="actionSuccess" class="alert alert-success alert-dismissible shadow mb-2" role="alert">
          <i class="fas fa-check-circle me-2"></i>{{ actionSuccess }}
          <button type="button" class="btn-close" aria-label="Dismiss" @click="actionSuccess = null"></button>
        </div>
      </Transition>
      <Transition name="toast">
        <div v-if="actionError" class="alert alert-danger alert-dismissible shadow mb-2" role="alert">
          <i class="fas fa-exclamation-circle me-2"></i>{{ actionError }}
          <button type="button" class="btn-close" aria-label="Dismiss" @click="actionError = null"></button>
        </div>
      </Transition>
    </div>
  </Teleport>

  <!-- Confirmation modal -->
  <Teleport to="body">
    <template v-if="confirmAction">
      <div class="modal d-block" tabindex="-1" role="dialog" aria-modal="true" @click.self="confirmAction = null">
        <div class="modal-dialog modal-dialog-centered">
          <section class="card w-100 mb-0">
            <header class="card-header d-flex align-items-center justify-content-between">
              <h2 class="card-title">
                {{ confirmAction === 'approve' ? 'Approve Payment' : 'Reject Payment' }}
              </h2>
              <button type="button" class="btn-close btn-close-white" aria-label="Close modal" @click="confirmAction = null"></button>
            </header>
            <div class="card-body">
              <p>
                {{ confirmAction === 'approve'
                  ? 'This will validate the payment and issue the license.'
                  : 'This will reject the submitted payment proof.' }}
              </p>
              <p class="mb-0">
                Are you sure you want to
                <strong>{{ confirmAction === 'approve' ? 'approve' : 'reject' }}</strong>
                the payment for invoice <strong class="font-monospace">{{ invoice?.invoiceNumber }}</strong>?
                This action cannot be undone.
              </p>
            </div>
            <footer class="card-footer text-end">
              <button type="button" class="btn btn-default me-2" :disabled="actionLoading" @click="confirmAction = null">
                Cancel
              </button>
              <button
                type="button"
                class="btn"
                :class="confirmAction === 'approve' ? 'btn-success' : 'btn-danger'"
                :disabled="actionLoading"
                @click="confirmAndExecute"
              >
                <span v-if="actionLoading" class="spinner-border spinner-border-sm me-1"></span>
                {{ confirmAction === 'approve' ? 'Approve' : 'Reject' }}
              </button>
            </footer>
          </section>
        </div>
      </div>
      <div class="modal-backdrop show"></div>
    </template>
  </Teleport>
</template>

<style scoped>
.amount-due {
  font-size: 2rem;
  font-weight: 700;
}

.item-count {
  color: #abb4be;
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
