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
  checkOutTime: string
  roomPrice: number
  totalAmount: number
  deposit: number
  status: string
  remark: string
  createBy: number
  createTime: string
  updateTime: string
}

export interface CheckInForm {
  roomId: number
  roomTypeId: number
  guestName: string
  idCard: string
  phone: string
  roomPrice: number
  deposit: number
  remark: string
}
