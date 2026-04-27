import request from '@/utils/request'
import type { RoomType, RoomTypeForm } from '@/types/room-type'

export function getRoomTypeList() {
  return request.get<RoomType[]>('/room-types')
}

export function getRoomTypeById(id: number) {
  return request.get<RoomType>(`/room-types/${id}`)
}

export function addRoomType(data: RoomTypeForm) {
  return request.post<RoomType>('/room-types', data)
}

export function updateRoomType(data: RoomType & RoomTypeForm) {
  return request.put<RoomType>('/room-types', data)
}

export function deleteRoomType(id: number) {
  return request.delete(`/room-types/${id}`)
}
