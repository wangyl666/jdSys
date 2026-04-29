import request from '@/utils/request'
import type { ConsumptionOrder, ConsumptionOrderForm } from '@/types/check-in'

export function getConsumptionOrderList() {
  return request.get<ConsumptionOrder[]>('/consumption-orders')
}

export function getConsumptionOrdersByCheckInId(checkInId: number) {
  return request.get<ConsumptionOrder[]>(`/consumption-orders/check-in/${checkInId}`)
}

export function getConsumptionOrderById(id: number) {
  return request.get<ConsumptionOrder>(`/consumption-orders/${id}`)
}

export function createConsumptionOrder(data: ConsumptionOrderForm) {
  return request.post<ConsumptionOrder>('/consumption-orders', data)
}

export function cancelConsumptionOrder(id: number, reason?: string) {
  return request.post<ConsumptionOrder>(`/consumption-orders/${id}/cancel`, { reason })
}

export function updateConsumptionOrder(data: ConsumptionOrder) {
  return request.put<ConsumptionOrder>('/consumption-orders', data)
}

export function deleteConsumptionOrder(id: number) {
  return request.delete(`/consumption-orders/${id}`)
}
