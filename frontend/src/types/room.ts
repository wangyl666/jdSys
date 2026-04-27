export interface Room {
  id: number
  roomNumber: string
  roomTypeId: number
  roomTypeName: string
  price: number
  floor: string
  status: string
  remark: string
  createTime: string
  updateTime: string
}

export interface RoomForm {
  roomNumber: string
  roomTypeId: number
  price: number
  floor: string
  status: string
  remark: string
}
