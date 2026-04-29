export interface Guest {
  id?: number
  checkInId?: number
  name: string
  idCard: string
  phone: string
  isPrimary?: boolean
  createTime?: string
  updateTime?: string
}

export interface ConsumptionOrder {
  id?: number
  checkInId: number
  orderNo?: string
  type: string
  description: string
  amount: number
  status?: string
  refundAmount?: number
  remark?: string
  createTime?: string
  updateTime?: string
  createBy?: number
}

export interface ConsumptionOrderForm {
  checkInId: number
  type: string
  description: string
  amount: number
  remark?: string
}

export interface CheckIn {
  id: number
  orderNo: string
  roomId: number
  roomNumber: string
  roomTypeId: number
  roomTypeName: string
  guestName: string
  idCard: string
  phone: string
  checkInTime: string
  expectedCheckOutTime?: string
  checkOutTime?: string
  stayDays?: number
  roomPrice: number
  totalAmount?: number
  refundAmount?: number
  deposit: number
  status: string
  remark: string
  createBy: number
  createTime: string
  updateTime: string
  guests?: Guest[]
  consumptionOrders?: ConsumptionOrder[]
  consumptionTotal?: number
  consumptionRefundTotal?: number
}

export interface CheckInForm {
  roomId?: number
  roomTypeId?: number
  guestName: string
  idCard: string
  phone: string
  stayDays?: number
  expectedCheckOutTime?: string | null
  roomPrice: number
  deposit: number
  remark: string
  guests?: Guest[]
}
