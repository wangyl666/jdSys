import request from '@/utils/request'
import type { CheckIn, CheckInForm } from '@/types/check-in'

export function getCheckInList() {
  return request.get<CheckIn[]>('/check-ins')
}

export function getActiveCheckInList() {
  return request.get<CheckIn[]>('/check-ins/active')
}

export function getCheckInById(id: number) {
  return request.get<CheckIn>(`/check-ins/${id}`)
}

export function checkIn(data: CheckInForm) {
  return request.post<CheckIn>('/check-ins', data)
}

export function checkOut(id: number, refundAmount?: number) {
  if (refundAmount !== undefined && refundAmount !== null) {
    return request.post<CheckIn>(`/check-ins/${id}/check-out`, { refundAmount })
  }
  return request.post<CheckIn>(`/check-ins/${id}/check-out`)
}

export function cancelCheckIn(id: number) {
  return request.post(`/check-ins/${id}/cancel`)
}

export function extendCheckIn(id: number, days: number) {
  return request.post<CheckIn>(`/check-ins/${id}/extend`, { days })
}

export function lateCheckOut(id: number, hours: number) {
  return request.post<CheckIn>(`/check-ins/${id}/late-check-out`, { hours })
}
