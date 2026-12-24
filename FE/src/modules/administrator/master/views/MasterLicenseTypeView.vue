<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import MasterLicenseTypeService from '@/modules/administrator/master/services/masterlicensetype.service'
import type { LicenseTypePayload } from '../models/licensetype.response'

const PAGE_SIZE = 10

const licenseTypes = ref<LicenseTypePayload[]>([])
const totalElements = ref(0)
const totalPages = ref(0)
const currentPage = ref(0)
const loading = ref(false)
const error = ref<string | null>(null)
const filterName = ref('')

let filterTimer: ReturnType<typeof setTimeout> | null = null
function onFilterInput() {
  if (filterTimer) clearTimeout(filterTimer)
  filterTimer = setTimeout(() => {
    currentPage.value = 0
    fetchLicenseTypes()
  }, 300)
}

async function fetchLicenseTypes() {
  loading.value = true
  error.value = null
  try {
    const params = {
      page: currentPage.value,
      size: PAGE_SIZE,
      sortBy: 'createdDate',
      direction: 'desc' as const,
    }
    const res = filterName.value.trim()
      ? await MasterLicenseTypeService.getAllByFilter({ filter: filterName.value.trim(), ...params })
      : await MasterLicenseTypeService.getAll(params)
    const page = res.payload
    licenseTypes.value = page.content
    totalElements.value = page.totalElements
    totalPages.value = page.totalPages
  } catch {
    error.value = 'Failed to load license types. Please try again.'
  } finally {
    loading.value = false
  }
}

onMounted(fetchLicenseTypes)

function goToPage(page: number) {
  if (page < 0 || page >= totalPages.value || page === currentPage.value) return
  currentPage.value = page
  fetchLicenseTypes()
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

function trialBadgeClass(isTrial: boolean) {
  return isTrial ? 'bg-tertiary' : 'bg-primary'
}

const metrics = computed(() => [
  { label: 'Total Types', value: totalElements.value.toLocaleString(), icon: 'fas fa-id-badge', color: 'primary' },
  { label: 'Trial', value: licenseTypes.value.filter((l) => l.isTrial).length, icon: 'fas fa-hourglass-half', color: 'tertiary' },
  { label: 'Full', value: licenseTypes.value.filter((l) => !l.isTrial).length, icon: 'fas fa-certificate', color: 'secondary' },
  { label: 'This Page', value: licenseTypes.value.length, icon: 'fas fa-list', color: 'quaternary' },
])

const toastClasses = { success: 'alert-success', warning: 'alert-warning', error: 'alert-danger' }
const toastIcons = { success: 'fa-check-circle', warning: 'fa-pencil-alt', error: 'fa-trash-alt' }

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

// --- Add Modal ---
const showModal = ref(false)
const modalLoading = ref(false)
const modalError = ref<string | null>(null)

interface LicenseTypeForm {
  name: string
  description: string
  isTrial: boolean
}

const form = ref<LicenseTypeForm>({
  name: '',
  description: '',
  isTrial: false,
})

function openModal() {
  form.value = { name: '', description: '', isTrial: false }
  modalError.value = null
  showModal.value = true
}

function closeModal() {
  showModal.value = false
}

async function submitLicenseType() {
  modalError.value = null
  if (!form.value.name.trim()) {
    modalError.value = 'Name is required.'
    return
  }
  modalLoading.value = true
  try {
    await MasterLicenseTypeService.addLicenseType({
      name: form.value.name.trim(),
      description: form.value.description.trim(),
      isTrial: form.value.isTrial,
    })
    closeModal()
    showToast('License type successfully added.')
    await fetchLicenseTypes()
  } catch (e: unknown) {
    const err = e as { response?: { data?: { messages?: string[] } } }
    closeModal()
    showToast(
      err.response?.data?.messages?.[0] ?? 'Failed to add license type. Please try again.',
      'error',
    )
  } finally {
    modalLoading.value = false
  }
}

// --- Delete Modal ---
const showDeleteModal = ref(false)
const deleteLoading = ref(false)
const deleteTarget = ref<LicenseTypePayload | null>(null)

function openDeleteModal(licenseType: LicenseTypePayload) {
  deleteTarget.value = licenseType
  showDeleteModal.value = true
}

function closeDeleteModal() {
  showDeleteModal.value = false
  deleteTarget.value = null
}

async function confirmDelete() {
  if (!deleteTarget.value) return
  deleteLoading.value = true
  try {
    await MasterLicenseTypeService.deleteLicenseType(deleteTarget.value.id)
    closeDeleteModal()
    showToast('License type successfully deleted.', 'error')
    await fetchLicenseTypes()
  } catch (e: unknown) {
    const err = e as { response?: { data?: { messages?: string[] } } }
    closeDeleteModal()
    showToast(
      err.response?.data?.messages?.[0] ?? 'Failed to delete license type. Please try again.',
      'error',
    )
  } finally {
    deleteLoading.value = false
  }
}

// --- Edit Modal ---
const showEditModal = ref(false)
const editModalLoading = ref(false)
const editModalError = ref<string | null>(null)

interface EditLicenseTypeForm {
  id: string
  name: string
  description: string
  isTrial: boolean
}

const editForm = ref<EditLicenseTypeForm>({
  id: '',
  name: '',
  description: '',
  isTrial: false,
})

function openEditModal(licenseType: LicenseTypePayload) {
  editForm.value = {
    id: licenseType.id,
    name: licenseType.name,
    description: licenseType.description,
    isTrial: licenseType.isTrial,
  }
  editModalError.value = null
  showEditModal.value = true
}

function closeEditModal() {
  showEditModal.value = false
}

async function submitEditLicenseType() {
  editModalError.value = null
  if (!editForm.value.name.trim()) {
    editModalError.value = 'Name is required.'
    return
  }
  editModalLoading.value = true
  try {
    await MasterLicenseTypeService.updateLicenseType({
      id: editForm.value.id,
      name: editForm.value.name.trim(),
      description: editForm.value.description.trim(),
      isTrial: editForm.value.isTrial,
    })
    closeEditModal()
    showToast('License type successfully updated.', 'warning')
    await fetchLicenseTypes()
  } catch (e: unknown) {
    const err = e as { response?: { data?: { messages?: string[] } } }
    closeEditModal()
    showToast(
      err.response?.data?.messages?.[0] ?? 'Failed to update license type. Please try again.',
      'error',
    )
  } finally {
    editModalLoading.value = false
  }
}
</script>

<template>
  <div class="container-fluid">
    <header class="page-header">
      <h2>License Types</h2>
      <div class="right-wrapper text-end">
        <ol class="breadcrumbs">
          <li>
            <RouterLink to="/admin/dashboard" aria-label="Home"><i class="bx bx-home-alt"></i></RouterLink>
          </li>
          <li><span>License Types</span></li>
        </ol>
        <a class="sidebar-right-toggle"><i class="fas fa-chevron-left"></i></a>
      </div>
    </header>

    <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
      <p class="mb-0">Manage License Types for GeoLicense</p>
      <div class="d-flex gap-2">
        <button type="button" class="btn btn-default">
          <i class="fas fa-file-export me-1"></i> Export CSV
        </button>
        <button type="button" class="btn btn-primary" @click="openModal">
          <i class="fas fa-plus me-1"></i> Add License Type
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
        <h2 class="card-title">License Type List</h2>
      </header>
      <div class="card-body">
        <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-3">
          <input
            v-model="filterName"
            type="search"
            class="form-control w-auto"
            placeholder="Search by name..."
            aria-label="Search by name"
            @input="onFilterInput"
          />
        </div>

        <div v-if="error" class="alert alert-danger" role="alert">
          <i class="fas fa-exclamation-circle me-1"></i> {{ error }}
        </div>

        <div class="table-responsive">
          <table class="table table-bordered table-striped mb-0">
            <thead>
              <tr>
                <th>Name</th>
                <th>Description</th>
                <th>Type License</th>
                <th class="text-end">Actions</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="loading">
                <td colspan="4" class="text-center py-5">
                  <span class="spinner-border spinner-border-sm me-2"></span> Loading license types...
                </td>
              </tr>

              <tr v-else-if="licenseTypes.length === 0">
                <td colspan="4" class="text-center py-5">No license types found.</td>
              </tr>

              <tr v-for="licenseType in licenseTypes" v-else :key="licenseType.id">
                <td class="align-middle"><strong>{{ licenseType.name }}</strong></td>
                <td class="align-middle">
                  <span class="description text-truncate d-inline-block" :title="licenseType.description">
                    {{ licenseType.description || '\u2014' }}
                  </span>
                </td>
                <td class="align-middle">
                  <span class="badge" :class="trialBadgeClass(licenseType.isTrial)">
                    {{ licenseType.isTrial ? 'Trial' : 'Full' }}
                  </span>
                </td>
                <td class="actions text-end align-middle">
                  <a href="#" aria-label="Edit license type" @click.prevent="openEditModal(licenseType)">
                    <i class="fas fa-pencil-alt"></i>
                  </a>
                  <a href="#" class="delete-row" aria-label="Delete license type" @click.prevent="openDeleteModal(licenseType)">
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
            <strong>{{ totalElements.toLocaleString() }}</strong> license types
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
          <i class="fas me-2" :class="toastIcons[toast.type]"></i>
          {{ toast.message }}
        </div>
      </TransitionGroup>
    </div>
  </Teleport>

  <!-- Delete Confirmation Modal -->
  <Teleport to="body">
    <template v-if="showDeleteModal">
      <div class="modal d-block" tabindex="-1" role="dialog" aria-modal="true" @click.self="closeDeleteModal">
        <div class="modal-dialog modal-dialog-centered">
          <form class="card w-100 mb-0" @submit.prevent="confirmDelete">
            <header class="card-header d-flex align-items-center justify-content-between">
              <h2 class="card-title">Delete License Type</h2>
              <button type="button" class="btn-close btn-close-white" aria-label="Close modal" @click="closeDeleteModal"></button>
            </header>
            <div class="card-body">
              <p class="mb-0">
                Are you sure you want to delete <strong>{{ deleteTarget?.name }}</strong>?
                This action cannot be undone.
              </p>
            </div>
            <footer class="card-footer text-end">
              <button type="button" class="btn btn-default me-2" :disabled="deleteLoading" @click="closeDeleteModal">
                Cancel
              </button>
              <button type="submit" class="btn btn-danger" :disabled="deleteLoading">
                <span v-if="deleteLoading" class="spinner-border spinner-border-sm me-1"></span>
                {{ deleteLoading ? 'Deleting...' : 'Delete' }}
              </button>
            </footer>
          </form>
        </div>
      </div>
      <div class="modal-backdrop show"></div>
    </template>
  </Teleport>

  <!-- Edit License Type Modal -->
  <Teleport to="body">
    <template v-if="showEditModal">
      <div class="modal d-block" tabindex="-1" role="dialog" aria-modal="true" @click.self="closeEditModal">
        <div class="modal-dialog modal-dialog-centered">
          <form class="card w-100 mb-0" @submit.prevent="submitEditLicenseType">
            <header class="card-header d-flex align-items-center justify-content-between">
              <h2 class="card-title">Edit License Type</h2>
              <button type="button" class="btn-close btn-close-white" aria-label="Close modal" @click="closeEditModal"></button>
            </header>
            <div class="card-body">
              <div class="mb-3">
                <label class="form-label" for="edit-type-name">Name</label>
                <input
                  id="edit-type-name"
                  v-model="editForm.name"
                  type="text"
                  class="form-control"
                  placeholder="e.g. Enterprise Annual"
                  :disabled="editModalLoading"
                />
              </div>
              <div class="mb-3">
                <label class="form-label" for="edit-type-description">Description</label>
                <textarea
                  id="edit-type-description"
                  v-model="editForm.description"
                  rows="3"
                  class="form-control"
                  placeholder="Short description..."
                  :disabled="editModalLoading"
                ></textarea>
              </div>
              <div class="form-check form-switch mb-3">
                <input
                  id="edit-type-trial"
                  v-model="editForm.isTrial"
                  class="form-check-input"
                  type="checkbox"
                  role="switch"
                  :disabled="editModalLoading"
                />
                <label class="form-check-label" for="edit-type-trial">Trial</label>
              </div>
              <p v-if="editModalError" class="text-danger mb-0">{{ editModalError }}</p>
            </div>
            <footer class="card-footer text-end">
              <button type="button" class="btn btn-default me-2" :disabled="editModalLoading" @click="closeEditModal">
                Cancel
              </button>
              <button type="submit" class="btn btn-primary" :disabled="editModalLoading">
                <span v-if="editModalLoading" class="spinner-border spinner-border-sm me-1"></span>
                {{ editModalLoading ? 'Saving...' : 'Save Changes' }}
              </button>
            </footer>
          </form>
        </div>
      </div>
      <div class="modal-backdrop show"></div>
    </template>
  </Teleport>

  <!-- Add License Type Modal -->
  <Teleport to="body">
    <template v-if="showModal">
      <div class="modal d-block" tabindex="-1" role="dialog" aria-modal="true" @click.self="closeModal">
        <div class="modal-dialog modal-dialog-centered">
          <form class="card w-100 mb-0" @submit.prevent="submitLicenseType">
            <header class="card-header d-flex align-items-center justify-content-between">
              <h2 class="card-title">Add License Type</h2>
              <button type="button" class="btn-close btn-close-white" aria-label="Close modal" @click="closeModal"></button>
            </header>
            <div class="card-body">
              <div class="mb-3">
                <label class="form-label" for="new-type-name">Name</label>
                <input
                  id="new-type-name"
                  v-model="form.name"
                  type="text"
                  class="form-control"
                  placeholder="e.g. Enterprise Annual"
                  :disabled="modalLoading"
                />
              </div>
              <div class="mb-3">
                <label class="form-label" for="new-type-description">Description</label>
                <textarea
                  id="new-type-description"
                  v-model="form.description"
                  rows="3"
                  class="form-control"
                  placeholder="Short description..."
                  :disabled="modalLoading"
                ></textarea>
              </div>
              <div class="form-check form-switch mb-3">
                <input
                  id="new-type-trial"
                  v-model="form.isTrial"
                  class="form-check-input"
                  type="checkbox"
                  role="switch"
                  :disabled="modalLoading"
                />
                <label class="form-check-label" for="new-type-trial">Trial</label>
              </div>
              <p v-if="modalError" class="text-danger mb-0">{{ modalError }}</p>
            </div>
            <footer class="card-footer text-end">
              <button type="button" class="btn btn-default me-2" :disabled="modalLoading" @click="closeModal">
                Cancel
              </button>
              <button type="submit" class="btn btn-primary" :disabled="modalLoading">
                <span v-if="modalLoading" class="spinner-border spinner-border-sm me-1"></span>
                {{ modalLoading ? 'Adding...' : 'Add License Type' }}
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
.description {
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
