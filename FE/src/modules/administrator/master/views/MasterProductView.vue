<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import MasterProductService from '@/modules/administrator/master/services/masterproduct.service'
import type { ProductPayload } from '../models/product.response'

const PAGE_SIZE = 10

const products = ref<ProductPayload[]>([])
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
    fetchProducts()
  }, 300)
}

async function fetchProducts() {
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
      ? await MasterProductService.getAllByFilter({ filter: filterName.value.trim(), ...params })
      : await MasterProductService.getAll(params)
    const page = res.payload
    products.value = page.content
    totalElements.value = page.totalElements
    totalPages.value = page.totalPages
  } catch {
    error.value = 'Failed to load products. Please try again.'
  } finally {
    loading.value = false
  }
}

onMounted(fetchProducts)

function goToPage(page: number) {
  if (page < 0 || page >= totalPages.value || page === currentPage.value) return
  currentPage.value = page
  fetchProducts()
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

function statusBadgeClass(active: boolean) {
  return active ? 'bg-success' : 'bg-danger'
}

const metrics = computed(() => [
  { label: 'Total Products', value: totalElements.value.toLocaleString(), icon: 'fas fa-box', color: 'primary' },
  { label: 'Active', value: products.value.filter((p) => p.active).length, icon: 'fas fa-check-circle', color: 'tertiary' },
  { label: 'Inactive', value: products.value.filter((p) => !p.active).length, icon: 'fas fa-times-circle', color: 'secondary' },
  { label: 'This Page', value: products.value.length, icon: 'fas fa-list', color: 'quaternary' },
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

// --- Add Product Modal ---
const showModal = ref(false)
const modalLoading = ref(false)
const modalError = ref<string | null>(null)

interface ProductForm {
  name: string
  version: string
  description: string
  sku: string
  isActive: boolean
}

const form = ref<ProductForm>({
  name: '',
  version: '',
  description: '',
  sku: '',
  isActive: true,
})

function openModal() {
  form.value = { name: '', version: '', description: '', sku: '', isActive: true }
  modalError.value = null
  showModal.value = true
}

function closeModal() {
  showModal.value = false
}

async function submitProduct() {
  modalError.value = null
  if (!form.value.name.trim() || !form.value.version.trim() || !form.value.sku.trim()) {
    modalError.value = 'Name, version, and SKU are required.'
    return
  }
  modalLoading.value = true
  try {
    await MasterProductService.addProduct({
      name: form.value.name.trim(),
      version: form.value.version.trim(),
      description: form.value.description.trim(),
      sku: form.value.sku.trim(),
      isActive: form.value.isActive,
    })
    closeModal()
    showToast('Product successfully added.')
    await fetchProducts()
  } catch (e: unknown) {
    const err = e as { response?: { data?: { messages?: string[] } } }
    closeModal()
    showToast(
      err.response?.data?.messages?.[0] ?? 'Failed to add product. Please try again.',
      'error',
    )
  } finally {
    modalLoading.value = false
  }
}

// --- Delete Product Modal ---
const showDeleteModal = ref(false)
const deleteLoading = ref(false)
const deleteTarget = ref<ProductPayload | null>(null)

function openDeleteModal(product: ProductPayload) {
  deleteTarget.value = product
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
    await MasterProductService.deleteProduct(deleteTarget.value.id)
    closeDeleteModal()
    showToast('Product successfully deleted.')
    await fetchProducts()
  } catch (e: unknown) {
    const err = e as { response?: { data?: { messages?: string[] } } }
    closeDeleteModal()
    showToast(
      err.response?.data?.messages?.[0] ?? 'Failed to delete product. Please try again.',
      'error',
    )
  } finally {
    deleteLoading.value = false
  }
}

// --- Edit Product Modal ---
const showEditModal = ref(false)
const editModalLoading = ref(false)
const editModalError = ref<string | null>(null)

interface EditProductForm {
  id: string
  name: string
  version: string
  description: string
  sku: string
  isActive: boolean
}

const editForm = ref<EditProductForm>({
  id: '',
  name: '',
  version: '',
  description: '',
  sku: '',
  isActive: true,
})

function openEditModal(product: ProductPayload) {
  editForm.value = {
    id: product.id,
    name: product.name,
    version: product.version,
    description: product.description,
    sku: product.sku,
    isActive: product.active,
  }
  editModalError.value = null
  showEditModal.value = true
}

function closeEditModal() {
  showEditModal.value = false
}

async function submitEditProduct() {
  editModalError.value = null
  if (!editForm.value.name.trim() || !editForm.value.version.trim() || !editForm.value.sku.trim()) {
    editModalError.value = 'Name, version, and SKU are required.'
    return
  }
  editModalLoading.value = true
  try {
    await MasterProductService.updateProduct({
      id: editForm.value.id,
      name: editForm.value.name.trim(),
      version: editForm.value.version.trim(),
      description: editForm.value.description.trim(),
      sku: editForm.value.sku.trim(),
      isActive: editForm.value.isActive,
    })
    closeEditModal()
    showToast('Product successfully updated.')
    await fetchProducts()
  } catch (e: unknown) {
    const err = e as { response?: { data?: { messages?: string[] } } }
    closeEditModal()
    showToast(
      err.response?.data?.messages?.[0] ?? 'Failed to update product. Please try again.',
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
      <h2>Products</h2>
      <div class="right-wrapper text-end">
        <ol class="breadcrumbs">
          <li>
            <RouterLink to="/admin/dashboard" aria-label="Home"><i class="bx bx-home-alt"></i></RouterLink>
          </li>
          <li><span>Products</span></li>
        </ol>
        <a class="sidebar-right-toggle"><i class="fas fa-chevron-left"></i></a>
      </div>
    </header>

    <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
      <p class="mb-0">Manage Products for GeoLicense</p>
      <div class="d-flex gap-2">
        <button type="button" class="btn btn-default">
          <i class="fas fa-file-export me-1"></i> Export CSV
        </button>
        <button type="button" class="btn btn-primary" @click="openModal">
          <i class="fas fa-plus me-1"></i> Add New Product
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
        <h2 class="card-title">Product Catalog</h2>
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
          <div class="d-flex flex-wrap align-items-center gap-2">
            <span class="text-uppercase small bulk-label">Bulk Actions:</span>
            <button type="button" class="btn btn-danger btn-sm">Deactivate Selected</button>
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
                  <input class="form-check-input" type="checkbox" aria-label="Select all products" />
                </th>
                <th>Name</th>
                <th>SKU</th>
                <th>Version</th>
                <th>Description</th>
                <th>Status</th>
                <th class="text-end">Actions</th>
              </tr>
            </thead>
            <tbody>
              <tr v-if="loading">
                <td colspan="7" class="text-center py-5">
                  <span class="spinner-border spinner-border-sm me-2"></span> Loading products...
                </td>
              </tr>

              <tr v-else-if="products.length === 0">
                <td colspan="7" class="text-center py-5">No products found.</td>
              </tr>

              <tr v-for="product in products" v-else :key="product.id">
                <td class="text-center align-middle">
                  <input
                    class="form-check-input"
                    type="checkbox"
                    :aria-label="`Select ${product.name}`"
                  />
                </td>
                <td class="align-middle"><strong>{{ product.name }}</strong></td>
                <td class="align-middle"><span class="font-monospace">{{ product.sku }}</span></td>
                <td class="align-middle">
                  <span class="badge bg-tertiary">v{{ product.version }}</span>
                </td>
                <td class="align-middle">
                  <span class="description text-truncate d-inline-block" :title="product.description">
                    {{ product.description || '—' }}
                  </span>
                </td>
                <td class="align-middle">
                  <span class="badge" :class="statusBadgeClass(product.active)">
                    {{ product.active ? 'Active' : 'Inactive' }}
                  </span>
                </td>
                <td class="actions text-end align-middle">
                  <a href="#" aria-label="Edit product" @click.prevent="openEditModal(product)">
                    <i class="fas fa-pencil-alt"></i>
                  </a>
                  <a href="#" class="delete-row" aria-label="Delete product" @click.prevent="openDeleteModal(product)">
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
            <strong>{{ totalElements.toLocaleString() }}</strong> products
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

  <!-- Delete Confirmation Modal -->
  <Teleport to="body">
    <template v-if="showDeleteModal">
      <div class="modal d-block" tabindex="-1" role="dialog" aria-modal="true" @click.self="closeDeleteModal">
        <div class="modal-dialog modal-dialog-centered">
          <form class="card w-100 mb-0" @submit.prevent="confirmDelete">
            <header class="card-header d-flex align-items-center justify-content-between">
              <h2 class="card-title">Delete Product</h2>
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

  <!-- Edit Product Modal -->
  <Teleport to="body">
    <template v-if="showEditModal">
      <div class="modal d-block" tabindex="-1" role="dialog" aria-modal="true" @click.self="closeEditModal">
        <div class="modal-dialog modal-dialog-centered">
          <form class="card w-100 mb-0" @submit.prevent="submitEditProduct">
            <header class="card-header d-flex align-items-center justify-content-between">
              <h2 class="card-title">Edit Product</h2>
              <button type="button" class="btn-close btn-close-white" aria-label="Close modal" @click="closeEditModal"></button>
            </header>
            <div class="card-body">
              <div class="mb-3">
                <label class="form-label" for="edit-product-name">Product Name</label>
                <input
                  id="edit-product-name"
                  v-model="editForm.name"
                  type="text"
                  class="form-control"
                  placeholder="e.g. GeoLicense Pro"
                  :disabled="editModalLoading"
                />
              </div>
              <div class="mb-3">
                <label class="form-label" for="edit-product-sku">SKU</label>
                <input
                  id="edit-product-sku"
                  v-model="editForm.sku"
                  type="text"
                  class="form-control font-monospace"
                  placeholder="e.g. GLP-001"
                  :disabled="editModalLoading"
                />
              </div>
              <div class="mb-3">
                <label class="form-label" for="edit-product-version">Version</label>
                <input
                  id="edit-product-version"
                  v-model="editForm.version"
                  type="text"
                  class="form-control"
                  placeholder="e.g. 1.0.0"
                  :disabled="editModalLoading"
                />
              </div>
              <div class="mb-3">
                <label class="form-label" for="edit-product-description">Description</label>
                <textarea
                  id="edit-product-description"
                  v-model="editForm.description"
                  rows="3"
                  class="form-control"
                  placeholder="Short product description..."
                  :disabled="editModalLoading"
                ></textarea>
              </div>
              <div class="form-check form-switch mb-3">
                <input
                  id="edit-product-active"
                  v-model="editForm.isActive"
                  class="form-check-input"
                  type="checkbox"
                  role="switch"
                  :disabled="editModalLoading"
                />
                <label class="form-check-label" for="edit-product-active">Active</label>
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

  <!-- Add Product Modal -->
  <Teleport to="body">
    <template v-if="showModal">
      <div class="modal d-block" tabindex="-1" role="dialog" aria-modal="true" @click.self="closeModal">
        <div class="modal-dialog modal-dialog-centered">
          <form class="card w-100 mb-0" @submit.prevent="submitProduct">
            <header class="card-header d-flex align-items-center justify-content-between">
              <h2 class="card-title">Add New Product</h2>
              <button type="button" class="btn-close btn-close-white" aria-label="Close modal" @click="closeModal"></button>
            </header>
            <div class="card-body">
              <div class="mb-3">
                <label class="form-label" for="new-product-name">Product Name</label>
                <input
                  id="new-product-name"
                  v-model="form.name"
                  type="text"
                  class="form-control"
                  placeholder="e.g. GeoLicense Pro"
                  :disabled="modalLoading"
                />
              </div>
              <div class="mb-3">
                <label class="form-label" for="new-product-sku">SKU</label>
                <input
                  id="new-product-sku"
                  v-model="form.sku"
                  type="text"
                  class="form-control font-monospace"
                  placeholder="e.g. GLP-001"
                  :disabled="modalLoading"
                />
              </div>
              <div class="mb-3">
                <label class="form-label" for="new-product-version">Version</label>
                <input
                  id="new-product-version"
                  v-model="form.version"
                  type="text"
                  class="form-control"
                  placeholder="e.g. 1.0.0"
                  :disabled="modalLoading"
                />
              </div>
              <div class="mb-3">
                <label class="form-label" for="new-product-description">Description</label>
                <textarea
                  id="new-product-description"
                  v-model="form.description"
                  rows="3"
                  class="form-control"
                  placeholder="Short product description..."
                  :disabled="modalLoading"
                ></textarea>
              </div>
              <div class="form-check form-switch mb-3">
                <input
                  id="new-product-active"
                  v-model="form.isActive"
                  class="form-check-input"
                  type="checkbox"
                  role="switch"
                  :disabled="modalLoading"
                />
                <label class="form-check-label" for="new-product-active">Active</label>
              </div>
              <p v-if="modalError" class="text-danger mb-0">{{ modalError }}</p>
            </div>
            <footer class="card-footer text-end">
              <button type="button" class="btn btn-default me-2" :disabled="modalLoading" @click="closeModal">
                Cancel
              </button>
              <button type="submit" class="btn btn-primary" :disabled="modalLoading">
                <span v-if="modalLoading" class="spinner-border spinner-border-sm me-1"></span>
                {{ modalLoading ? 'Adding...' : 'Add Product' }}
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
