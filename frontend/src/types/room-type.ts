export interface RoomType {
  id: number
  name: string
  description: string
  price: number
  bedCount: number
  maxGuests: number
  totalRooms: number
  availableRooms: number
  facilities: string
  imageUrl: string
  status: number
  createTime: string
  updateTime: string
}

export interface RoomTypeForm {
  name: string
  description: string
  price: number
  bedCount: number
  maxGuests: number
  totalRooms: number
  facilities: string
}
