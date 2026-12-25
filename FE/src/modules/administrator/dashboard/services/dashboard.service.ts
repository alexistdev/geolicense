import type { DashboardResponse } from '@/modules/administrator/dashboard/models/dashboard.response.ts'
import apiClient from '@/modules/shared/api/api.client.ts'

class AdminDashboardService {
  async getDashboard(): Promise<DashboardResponse> {
    const response = await apiClient.get<DashboardResponse>('/admin/dashboard')
    return response.data
  }
}

export default new AdminDashboardService()
