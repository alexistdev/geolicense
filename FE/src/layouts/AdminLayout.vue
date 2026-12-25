<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { RouterLink, useRouter, useRoute } from 'vue-router'
import AuthService from '@/modules/auth/services/auth.service'
import type { Menu } from '@/modules/auth/models/login.response'

const router = useRouter()
const route = useRoute()

const menus = ref<Menu[]>([])
const expandedMenus = ref<Record<string, boolean>>({})
const fullName = ref('')
const role = ref('')

const notifications = [
  { title: 'Tasks', icon: 'bx bx-list-ol', count: 3 },
  { title: 'Messages', icon: 'bx bx-envelope', count: 4 },
  { title: 'Alerts', icon: 'bx bx-bell', count: 3 },
]

onMounted(() => {
  const fetchedMenus = AuthService.getMenus()
  if (fetchedMenus !== null) {
    menus.value = fetchedMenus
    fetchedMenus.forEach((m) => {
      if (m.parentId && route.path.startsWith(m.urlink) && m.urlink !== '#') {
        expandedMenus.value[m.parentId] = true
      }
    })
  }
  fullName.value = AuthService.getFullName()
  role.value = AuthService.getRole()

  // Init Porto setelah Vue selesai render layout
  initPorto()
})

const parentMenus = computed(() =>
  menus.value.filter((m) => !m.parentId).sort((a, b) => Number(a.sortOrder) - Number(b.sortOrder)),
)

const getChildren = (parentId: string) =>
  menus.value
    .filter((m) => m.parentId === parentId)
    .sort((a, b) => Number(a.sortOrder) - Number(b.sortOrder))

const toggleMenu = (id: string, hasChildren: boolean, urlink: string) => {
  if (hasChildren) {
    expandedMenus.value[id] = !expandedMenus.value[id]
  } else if (urlink && urlink !== '#') {
    router.push(urlink)
  }
}

// Toggle sidebar desktop: tambah/hapus class di <html>
const toggleSidebarDesktop = () => {
  document.documentElement.classList.toggle('sidebar-left-collapsed')
}

// Toggle sidebar mobile
const toggleSidebarMobile = () => {
  document.documentElement.classList.toggle('sidebar-left-opened')
}

const logout = () => {
  AuthService.logout()
  router.push('/login')
}

// Porto JS init — dipanggil setelah Vue render sidebar ke DOM
const initPorto = () => {
  const w = window as typeof window & { theme?: { Skeleton?: { initialize: () => void } } }
  if (w.theme?.Skeleton) {
    try {
      w.theme.Skeleton.initialize()
    } catch {
      // Skeleton mungkin sudah di-init, abaikan error
    }
  }
}

onUnmounted(() => {
  // Reset class sidebar saat keluar dari admin layout
  document.documentElement.classList.remove('sidebar-left-opened')
})
</script>

<template>
  <section class="body">
    <!-- ===== HEADER ===== -->
    <header class="header">
      <div class="logo-container">
        <RouterLink to="/admin/dashboard" class="logo">
          <span class="brand">GeoLicense</span>
        </RouterLink>
        <!-- Tombol toggle sidebar - mobile only -->
        <div class="d-md-none toggle-sidebar-left" @click="toggleSidebarMobile">
          <i class="fas fa-bars" aria-label="Toggle sidebar"></i>
        </div>
      </div>

      <div class="header-right">
        <!-- Search -->
        <form class="search nav-form" @submit.prevent>
          <div class="input-group">
            <input type="text" class="form-control" placeholder="Search..." />
            <button class="btn btn-default" type="button">
              <i class="bx bx-search"></i>
            </button>
          </div>
        </form>

        <span class="separator"></span>

        <!-- Notifikasi (masih data contoh, belum terhubung ke API) -->
        <ul class="notifications">
          <li v-for="item in notifications" :key="item.title">
            <a href="#" class="dropdown-toggle notification-icon" data-bs-toggle="dropdown" @click.prevent>
              <i :class="item.icon" :aria-label="item.title"></i>
              <span class="badge">{{ item.count }}</span>
            </a>
            <div class="dropdown-menu notification-menu">
              <div class="notification-title">{{ item.title }}</div>
              <div class="content">Belum ada data.</div>
            </div>
          </li>
        </ul>

        <span class="separator"></span>

        <!-- User box -->
        <div id="userbox" class="userbox">
          <a href="#" data-bs-toggle="dropdown" @click.prevent>
            <figure class="profile-picture">
              <img src="/porto/img/!logged-user.jpg" alt="" class="rounded-circle" />
            </figure>
            <div class="profile-info">
              <span class="name">{{ fullName || 'Admin' }}</span>
              <span class="role">{{ role || 'Administrator' }}</span>
            </div>
            <i class="fa custom-caret"></i>
          </a>

          <div class="dropdown-menu">
            <ul class="list-unstyled mb-2">
              <li class="divider"></li>
              <li>
                <a role="menuitem" href="#" @click.prevent="logout">
                  <i class="bx bx-power-off"></i> Logout
                </a>
              </li>
            </ul>
          </div>
        </div>
      </div>
    </header>
    <!-- ===== /HEADER ===== -->

    <div class="inner-wrapper">
      <!-- ===== SIDEBAR ===== -->
      <aside id="sidebar-left" class="sidebar-left">
        <div class="sidebar-header">
          <div class="sidebar-title">Navigation</div>
          <!-- Tombol collapse sidebar - desktop only -->
          <div class="sidebar-toggle d-none d-md-block" @click="toggleSidebarDesktop">
            <i class="fas fa-bars" aria-label="Toggle sidebar"></i>
          </div>
        </div>

        <div class="nano">
          <div class="nano-content">
            <nav id="menu" class="nav-main" role="navigation">
              <ul class="nav nav-main">
                <template v-for="menu in parentMenus" :key="menu.id">
                  <!-- Item tanpa children -->
                  <li
                    v-if="getChildren(menu.id).length === 0"
                    :class="{
                      'nav-active': route.path === menu.urlink,
                    }"
                  >
                    <RouterLink :to="menu.urlink" class="nav-link">
                      <i :class="menu.icon || 'bx bx-circle'" aria-hidden="true"></i>
                      <span>{{ menu.name }}</span>
                    </RouterLink>
                  </li>

                  <!-- Item dengan children -->
                  <li
                    v-else
                    class="nav-parent"
                    :class="{
                      'nav-expanded': expandedMenus[menu.id],
                      'nav-active': route.path.startsWith(menu.urlink) && menu.urlink !== '#',
                    }"
                  >
                    <a
                      class="nav-link"
                      href="#"
                      @click.prevent="toggleMenu(menu.id, true, menu.urlink)"
                    >
                      <i :class="menu.icon || 'bx bx-circle'" aria-hidden="true"></i>
                      <span>{{ menu.name }}</span>
                    </a>
                    <ul class="nav nav-children" v-show="expandedMenus[menu.id]">
                      <li
                        v-for="child in getChildren(menu.id)"
                        :key="child.id"
                        :class="{ 'nav-active': route.path === child.urlink }"
                      >
                        <RouterLink :to="child.urlink" class="nav-link">
                          <span>{{ child.name }}</span>
                        </RouterLink>
                      </li>
                    </ul>
                  </li>
                </template>
              </ul>
            </nav>
          </div>
        </div>
      </aside>
      <!-- ===== /SIDEBAR ===== -->

      <!-- ===== MAIN CONTENT ===== -->
      <section role="main" class="content-body">
        <slot />
      </section>
      <!-- ===== /MAIN CONTENT ===== -->
    </div>
  </section>
</template>

<style scoped>
/* Pengganti gambar logo Porto (75x35) */
.brand {
  display: block;
  font-size: 1.2rem;
  font-weight: 800;
  line-height: 35px;
  letter-spacing: 1px;
}
</style>
