import type { BaseResponse } from '@/modules/shared/models/base.response.ts'

export interface RecentLicenseItem {
  key: string
  holder: string
  plan: string
  status: string
}

export interface PendingInvoiceItem {
  id: string
  number: string
  total: number
  customer: string
}

export interface DashboardPayload {
  activeLicenses: number
  totalRevenue: number
  pendingClearances: number
  registeredUsers: number
  recentLicenses: RecentLicenseItem[]
  pendingInvoices: PendingInvoiceItem[]
  onlineUsers: unknown[]
}

export type DashboardResponse = BaseResponse<DashboardPayload>
