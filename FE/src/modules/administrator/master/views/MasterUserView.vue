<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import MasterUserService from '@/modules/administrator/master/services/masteruser.service'
import type { UserResponse } from '../models/user.response'
import type { RegisterRequest } from '../models/register.request'

const PAGE_SIZE = 10

const users = ref<UserResponse[]>([])
const totalElements = ref(0)
const totalPages = ref(0)
const currentPage = ref(0)
const loading = ref(false)
const error = ref<string | null>(null)

async function fetchUsers() {
  loading.value = true
  error.value = null
  try {
    const res = await MasterUserService.getAll({
      page: currentPage.value,
      size: PAGE_SIZE,
      sortBy: 'createdDate',
      direction: 'desc',
    })
    const page = res.payload
    users.value = page.content
    totalElements.value = page.totalElements
    totalPages.value = page.totalPages
  } catch {
    error.value = 'Failed to load users. Please try again.'
  } finally {
    loading.value = false
  }
}

onMounted(fetchUsers)

function goToPage(page: number) {
  if (page < 0 || page >= totalPages.value || page === currentPage.value) return
  currentPage.value = page
  fetchUsers()
}

const showingFrom = computed(() =>
  totalElements.value === 0 ? 0 : currentPage.value * PAGE_SIZE + 1,
)
const showingTo = computed(() => Math.min((currentPage.value + 1) * PAGE_SIZE, totalElements.value))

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

function statusBadgeClass(isSuspend: boolean) {
  return isSuspend ? 'bg-danger' : 'bg-success'
}

function getInitials(fullName: string) {
  return fullName
    ?.split(' ')
    .map((n) => n[0])
    .join('')
    .toUpperCase()
    .slice(0, 2) ?? '?'
}

const metrics = computed(() => [
  { label: 'Total Users', value: totalElements.value.toLocaleString(), icon: 'fas fa-users', color: 'primary' },
  { label: 'Active Now', value: '—', icon: 'fas fa-bolt', color: 'tertiary' },
  { label: 'Pending Invitations', value: '—', icon: 'fas fa-envelope', color: 'quaternary' },
  { label: 'Suspended', value: '—', icon: 'fas fa-exclamation-triangle', color: 'secondary' },
])

// --- Toast ---
interface Toast {
  id: number
  message: string
  type: 'success' | 'error'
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

// --- Add User Modal ---
const showModal = ref(false)
const modalLoading = ref(false)
const modalError = ref<string | null>(null)
const showPassword = ref(false)

const form = ref<RegisterRequest>({
  fullName: '',
  email: '',
  password: '',
})

function openModal() {
  form.value = { fullName: '', email: '', password: '' }
  modalError.value = null
  showPassword.value = false
  showModal.value = true
}

function closeModal() {
  showModal.value = false
}

async function submitRegister() {
  modalError.value = null
  if (!form.value.fullName.trim() || !form.value.email.trim() || !form.value.password.trim()) {
    modalError.value = 'All fields are required.'
    return
  }
  modalLoading.value = true
  try {
    const res = await MasterUserService.register(form.value)
    closeModal()
    showToast(res.messages[0] ?? 'User successfully registered.')
    await fetchUsers()
  } catch (e: unknown) {
    const err = e as { response?: { data?: { messages?: string[] } } }
    closeModal()
    showToast(
      err.response?.data?.messages?.[0] ?? 'Failed to register user. Please try again.',
      'error',
    )
  } finally {
    modalLoading.value = false
  }
}
</script>

<template>
  <div class="container-fluid">
    <header class="page-header">
      <h2>Users</h2>
      <div class="right-wrapper text-end">
        <ol class="breadcrumbs">
          <li>
            <RouterLink to="/admin/dashboard" aria-label="Home"><i class="bx bx-home-alt"></i></RouterLink>
          </li>
          <li><span>Users</span></li>
        </ol>
        <a class="sidebar-right-toggle"><i class="fas fa-chevron-left"></i></a>
      </div>
    </header>

    <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
      <p class="mb-0">Manage Users for GeoLicense</p>
      <div class="d-flex gap-2">
        <button type="button" class="btn btn-default">
          <i class="fas fa-file-export me-1"></i> Export CSV
        </button>
        <button type="button" class="btn btn-primary" @click="openModal">
          <i class="fas fa-user-plus me-1"></i> Add New User
        </button>
      </div>
    </div>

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
        <h2 class="card-title">User Directory</h2>
      </header>
      <div class="card-body">
        <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-3">
          <div class="d-flex flex-wrap gap-2">
            <select class="form-select w-auto" aria-label="Filter by role">
              <option>Filter by Role</option>
              <option>Super Admin</option>
              <option>Editor</option>
              <option>Viewer</option>
            </select>
            <select class="form-select w-auto" aria-label="Filter by last login">
              <option>Last Login</option>
              <option>Today</option>
              <option>Past Week</option>
              <option>Past Month</option>
            </select>
          </div>
          <div class="d-flex flex-wrap align-items-center gap-2">
            <span class="text-uppercase small bulk-label">Bulk Actions:</span>
            <button type="button" class="btn btn-danger btn-sm">Deactivate Selected</button>
            <button type="button" class="btn btn-default btn-sm">Transfer Ownership</button>
          </div>
        </div>

        <div v-if="error" class="alert alert-danger" role="alert">
          <i class="fas fa-exclamation-circle me-1"></i> {{ error }}
        </div>

        <div class="table-responsive">
          <table class="table table-bordered table-striped mb-0">
            <thead>
              <tr>
                <th class="text-center">
                  <input class="form-check-input" type="checkbox" aria-label="Select all users" />
                </th>
                <th>Full Name</th>
                <th>Email</th>
                <th>Role</th>
                <th>Status</th>
                <th>Last Login</th>
                <th>Created Date</th>
                <th class="text-end">Actions</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="loading">
                <td colspan="8" class="text-center py-5">
                  <span class="spinner-border spinner-border-sm me-2"></span> Loading users...
                </td>
              </tr>

              <tr v-else-if="users.length === 0">
                <td colspan="8" class="text-center py-5">No users found.</td>
              </tr>

              <tr v-for="user in users" v-else :key="user.id">
                <td class="text-center align-middle">
                  <input
                    class="form-check-input"
                    type="checkbox"
                    :aria-label="`Select ${user.fullName}`"
                  />
                </td>
                <td class="align-middle">
                  <div class="d-flex align-items-center gap-2">
                    <span class="badge bg-primary rounded-circle p-2">{{ getInitials(user.fullName) }}</span>
                    <strong>{{ user.fullName }}</strong>
                  </div>
                </td>
                <td class="align-middle">{{ user.email }}</td>
                <td class="align-middle">{{ user.role }}</td>
                <td class="align-middle">
                  <span class="badge" :class="statusBadgeClass(user.isSuspend)">
                    {{ user.isSuspend ? 'Suspended' : 'Active' }}
                  </span>
                </td>
                <td class="align-middle">{{ user.lastLogin ?? 'Never' }}</td>
                <td class="align-middle">{{ user.createdDate ?? '—' }}</td>
                <td class="actions text-end align-middle">
                  <a href="#" aria-label="Edit user" @click.prevent><i class="fas fa-pencil-alt"></i></a>
                  <a href="#" class="delete-row" aria-label="Delete user" @click.prevent>
                    <i class="far fa-trash-alt"></i>
                  </a>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Pagination -->
        <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mt-3">
          <p class="mb-0">
            Showing <strong>{{ showingFrom }} - {{ showingTo }}</strong> of
            <strong>{{ totalElements.toLocaleString() }}</strong> users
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
          :class="toast.type === 'success' ? 'alert-success' : 'alert-danger'"
          role="alert"
        >
          <i
            class="fas me-2"
            :class="toast.type === 'success' ? 'fa-check-circle' : 'fa-exclamation-circle'"
          ></i>
          {{ toast.message }}
        </div>
      </TransitionGroup>
    </div>
  </Teleport>

  <!-- Add User Modal -->
  <Teleport to="body">
    <template v-if="showModal">
      <div class="modal d-block" tabindex="-1" role="dialog" aria-modal="true" @click.self="closeModal">
        <div class="modal-dialog modal-dialog-centered">
          <form class="card w-100 mb-0" @submit.prevent="submitRegister">
            <header class="card-header d-flex align-items-center justify-content-between">
              <h2 class="card-title">Add New User</h2>
              <button type="button" class="btn-close btn-close-white" aria-label="Close modal" @click="closeModal"></button>
            </header>
            <div class="card-body">
              <div class="mb-3">
                <label class="form-label" for="new-user-name">Full Name</label>
                <input
                  id="new-user-name"
                  v-model="form.fullName"
                  type="text"
                  class="form-control"
                  placeholder="e.g. John Doe"
                  :disabled="modalLoading"
                />
              </div>
              <div class="mb-3">
                <label class="form-label" for="new-user-email">Email</label>
                <input
                  id="new-user-email"
                  v-model="form.email"
                  type="email"
                  class="form-control"
                  placeholder="e.g. john@example.com"
                  :disabled="modalLoading"
                />
              </div>
              <div class="mb-3">
                <label class="form-label" for="new-user-password">Password</label>
                <div class="input-group">
                  <input
                    id="new-user-password"
                    v-model="form.password"
                    :type="showPassword ? 'text' : 'password'"
                    class="form-control"
                    placeholder="Min. 6 characters"
                    :disabled="modalLoading"
                  />
                  <button
                    type="button"
                    class="btn btn-default"
                    :aria-label="showPassword ? 'Hide password' : 'Show password'"
                    @click="showPassword = !showPassword"
                  >
                    <i class="fas" :class="showPassword ? 'fa-eye-slash' : 'fa-eye'"></i>
                  </button>
                </div>
              </div>
              <p v-if="modalError" class="text-danger mb-0">{{ modalError }}</p>
            </div>
            <footer class="card-footer text-end">
              <button type="button" class="btn btn-default me-2" :disabled="modalLoading" @click="closeModal">
                Cancel
              </button>
              <button type="submit" class="btn btn-primary" :disabled="modalLoading">
                <span v-if="modalLoading" class="spinner-border spinner-border-sm me-1"></span>
                {{ modalLoading ? 'Registering...' : 'Register User' }}
              </button>
            </footer>
          </form>
        </div>
      </div>
      <div class="modal-backdrop show"></div>
    </template>
  </Teleport>
</template>

<style scoped>
.bulk-label {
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
