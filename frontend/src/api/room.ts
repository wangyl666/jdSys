import request from '@/utils/request'
import type { Room, RoomForm } from '@/types/room'

export function getRoomList() {
  return request.get<Room[]>('/rooms')
}

export function getRoomListByStatus(status: string) {
  return request.get<Room[]>(`/rooms/status/${status}`)
}

export function getRoomById(id: number) {
  return request.get<Room>(`/rooms/${id}`)
}

export function addRoom(data: RoomForm) {
  return request.post<Room>('/rooms', data)
}

export function updateRoom(data: Room & RoomForm) {
  return request.put<Room>('/rooms', data)
}

export function deleteRoom(id: number) {
  return request.delete(`/rooms/${id}`)
}
