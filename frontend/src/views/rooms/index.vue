<template>
  <div class="rooms">
    <a-card>
      <template #title>
        <span>房间管理</span>
      </template>
      <template #extra>
        <a-space>
          <a-select v-model:value="statusFilter" placeholder="按状态筛选" style="width: 120px" @change="handleFilterChange">
            <a-select-option value="">全部</a-select-option>
            <a-select-option value="空闲">空闲</a-select-option>
            <a-select-option value="入住">入住</a-select-option>
            <a-select-option value="维护">维护</a-select-option>
          </a-select>
          <a-button type="primary" @click="handleAdd">
            <plus-outlined />
            新增房间
          </a-button>
        </a-space>
      </template>

      <div class="floor-container" v-loading="loading">
        <div class="floor-section" v-for="floor in sortedFloors" :key="floor">
          <div class="floor-title">
            <span class="floor-number">{{ floor }}</span>
            <span class="floor-count">{{ getFloorRoomCount(floor) }} 间房</span>
          </div>
          <div class="room-cards">
            <div
              class="room-card"
              v-for="room in getRoomsByFloor(floor)"
              :key="room.id"
              :class="'status-' + room.status"
              @mouseenter="handleMouseEnter(room)"
              @mouseleave="handleMouseLeave"
              @contextmenu.prevent="handleContextMenu($event, room)"
            >
              <div class="room-header">
                <span class="room-number">{{ room.roomNumber }}</span>
                <a-tag :color="getStatusColor(room.status)" class="room-status">
                  {{ room.status }}
                </a-tag>
              </div>
              <div class="room-info">
                <div class="room-type">{{ room.roomTypeName }}</div>
                <div class="room-price">¥{{ room.price }}/天</div>
              </div>
              <div class="room-hover-info" v-if="hoveredRoom?.id === room.id && room.status === '入住'">
                <div class="guest-info">
                  <div class="guest-name">
                    <span style="font-weight: bold;">主客人:</span> {{ getCheckInInfo(room.id)?.guestName }}
                  </div>
                  <div class="check-in-time">
                    入住时间: {{ formatTime(getCheckInInfo(room.id)?.checkInTime) }}
                  </div>
                  <div class="expected-check-out-time">
                    预计退房: {{ formatTime(getCheckInInfo(room.id)?.expectedCheckOutTime) }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <a-empty v-if="!loading && filteredRoomList.length === 0" description="暂无房间数据">
        <template #description>
          <span>暂无房间数据</span>
        </template>
      </a-empty>
    </a-card>

    <div
      v-if="contextMenuVisible && contextMenuRoom"
      class="context-menu"
      :style="{ left: contextMenuPosition.x + 'px', top: contextMenuPosition.y + 'px' }"
    >
      <a-menu @click="handleMenuClick">
        <a-menu-item v-if="contextMenuRoom?.status === '空闲'" key="checkIn">
          <login-outlined />
          入住登记
        </a-menu-item>
        <a-menu-item v-if="contextMenuRoom?.status === '入住'" key="checkOut">
          <logout-outlined />
          退房
        </a-menu-item>
        <a-menu-item v-if="contextMenuRoom?.status === '入住'" key="extend">
          <clock-circle-outlined />
          续住
        </a-menu-item>
        <a-menu-item v-if="contextMenuRoom?.status === '入住'" key="lateCheckOut">
          <clock-circle-outlined />
          延迟退房
        </a-menu-item>
        <a-menu-item v-if="contextMenuRoom?.status === '入住'" key="viewDetail">
          <eye-outlined />
          查看入住信息
        </a-menu-item>
        <a-menu-item v-if="contextMenuRoom?.status === '入住'" key="cancel">
          <close-outlined />
          取消入住
        </a-menu-item>
        <a-menu-divider v-if="contextMenuRoom?.status === '入住'" />
        <a-menu-item v-if="contextMenuRoom?.status === '入住'" key="consumption">
          <coffee-outlined />
          创建消费订单
        </a-menu-item>
        <a-menu-divider />
        <a-menu-item key="edit">
          <edit-outlined />
          编辑房间
        </a-menu-item>
        <a-menu-item key="delete" :disabled="contextMenuRoom?.status === '入住'">
          <delete-outlined />
          删除房间
        </a-menu-item>
      </a-menu>
    </div>

    <a-modal
      v-model:open="roomModalVisible"
      :title="isEdit ? '编辑房间' : '新增房间'"
      :ok-text="isEdit ? '保存' : '创建'"
      :confirm-loading="modalLoading"
      @ok="handleRoomSubmit"
      @cancel="handleRoomCancel"
    >
      <a-form
        ref="roomFormRef"
        :model="roomFormState"
        :rules="roomRules"
        layout="vertical"
        label-col="{ span: 6 }"
        wrapper-col="{ span: 18 }"
      >
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="房间号" name="roomNumber">
              <a-input v-model:value="roomFormState.roomNumber" placeholder="如: 101, 202" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="楼层" name="floor">
              <a-input v-model:value="roomFormState.floor" placeholder="如: 1楼, 2楼" />
            </a-form-item>
          </a-col>
        </a-row>
        <a-form-item label="所属房型" name="roomTypeId">
          <a-select v-model:value="roomFormState.roomTypeId" placeholder="请选择房型" style="width: 100%" @change="handleRoomTypeChange">
            <a-select-option v-for="item in roomTypeList" :key="item.id" :value="item.id">
              {{ item.name }} (¥{{ item.price }}/天)
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="房间价格(元/天)" name="price">
          <a-input-number v-model:value="roomFormState.price" :min="0" :precision="2" placeholder="请输入价格" style="width: 100%" />
        </a-form-item>
        <a-form-item label="房间状态" name="status">
          <a-select v-model:value="roomFormState.status" placeholder="请选择状态" style="width: 100%">
            <a-select-option value="空闲">空闲</a-select-option>
            <a-select-option value="维护">维护</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="备注" name="remark">
          <a-textarea v-model:value="roomFormState.remark" placeholder="请输入备注信息" :rows="2" />
        </a-form-item>
      </a-form>
    </a-modal>

    <a-modal
      v-model:open="checkInModalVisible"
      title="入住登记"
      ok-text="确认入住"
      :confirm-loading="modalLoading"
      :width="600"
      @ok="handleCheckInSubmit"
      @cancel="handleCheckInCancel"
    >
      <a-form
        ref="checkInFormRef"
        :model="checkInFormState"
        :rules="checkInRules"
        layout="vertical"
        label-col="{ span: 6 }"
        wrapper-col="{ span: 18 }"
      >
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="房间号" name="roomNumber">
              <a-input v-model:value="checkInFormState.roomNumber" disabled />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="房型名称" name="roomTypeName">
              <a-input v-model:value="checkInFormState.roomTypeName" disabled />
            </a-form-item>
          </a-col>
        </a-row>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="客人姓名" name="guestName">
              <a-input v-model:value="checkInFormState.guestName" placeholder="请输入客人姓名" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="联系电话" name="phone">
              <a-input v-model:value="checkInFormState.phone" placeholder="请输入联系电话" />
            </a-form-item>
          </a-col>
        </a-row>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="身份证号" name="idCard">
              <a-input v-model:value="checkInFormState.idCard" placeholder="请输入身份证号" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="押金(元)" name="deposit">
              <a-input-number v-model:value="checkInFormState.deposit" :min="0" :precision="2" placeholder="请输入押金" style="width: 100%" />
            </a-form-item>
          </a-col>
        </a-row>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="房间价格(元/天)" name="roomPrice">
              <a-input-number v-model:value="checkInFormState.roomPrice" :min="0" :precision="2" placeholder="请输入房间价格" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="入住天数" name="stayDays">
              <a-input-number 
                v-model:value="checkInFormState.stayDays" 
                :min="1" 
                :precision="0" 
                placeholder="请输入入住天数" 
                style="width: 100%" 
                @change="handleStayDaysChange"
              />
            </a-form-item>
          </a-col>
        </a-row>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="预计退房日期" name="expectedCheckOutTime">
              <a-date-picker
                v-model:value="checkInFormState.expectedCheckOutTime"
                :show-time="{ defaultValue: dayjs('14:00:00', 'HH:mm:ss') }"
                format="YYYY-MM-DD HH:mm"
                placeholder="请选择预计退房日期"
                style="width: 100%"
                @change="handleExpectedCheckOutTimeChange"
              />
            </a-form-item>
          </a-col>
        </a-row>
        <a-divider orientation="left">同住人信息</a-divider>
        <div class="guest-list">
          <a-form-item
            v-for="(guest, index) in checkInFormState.guests"
            :key="index"
            label="同住人"
          >
            <a-row :gutter="8" align="middle">
              <a-col :span="7">
                <a-input 
                  v-model:value="guest.name" 
                  placeholder="姓名" 
                />
              </a-col>
              <a-col :span="7">
                <a-input 
                  v-model:value="guest.idCard" 
                  placeholder="身份证号" 
                />
              </a-col>
              <a-col :span="7">
                <a-input 
                  v-model:value="guest.phone" 
                  placeholder="联系电话" 
                />
              </a-col>
              <a-col :span="3">
                <a-button 
                  type="text" 
                  danger 
                  @click="removeGuest(index)"
                >
                  <delete-outlined />
                </a-button>
              </a-col>
            </a-row>
          </a-form-item>
          <a-button type="dashed" block @click="addGuest">
            <plus-outlined /> 添加同住人
          </a-button>
        </div>
        <a-form-item label="备注" name="remark" style="margin-top: 16px">
          <a-textarea v-model:value="checkInFormState.remark" placeholder="请输入备注信息" :rows="2" />
        </a-form-item>
      </a-form>
    </a-modal>

    <a-modal
      v-model:open="extendModalVisible"
      title="续住"
      ok-text="确认续住"
      :confirm-loading="modalLoading"
      @ok="handleExtendSubmit"
      @cancel="handleExtendCancel"
    >
      <a-form
        ref="extendFormRef"
        :model="extendFormState"
        layout="vertical"
        label-col="{ span: 6 }"
        wrapper-col="{ span: 18 }"
      >
        <a-form-item label="房间号">
          <a-input v-model:value="extendFormState.roomNumber" disabled />
        </a-form-item>
        <a-form-item label="客人姓名">
          <a-input v-model:value="extendFormState.guestName" disabled />
        </a-form-item>
        <a-form-item label="当前入住时间">
          <a-input :value="formatTime(extendFormState.checkInTime)" disabled />
        </a-form-item>
        <a-form-item label="当前预计退房时间">
          <a-input :value="formatTime(extendFormState.expectedCheckOutTime)" disabled />
        </a-form-item>
        <a-form-item label="房间价格(元/天)">
          <a-input-number v-model:value="extendFormState.roomPrice" disabled />
        </a-form-item>
        <a-form-item label="续住天数">
          <a-input-number v-model:value="extendFormState.extendDays" :min="1" :precision="0" placeholder="请输入续住天数" style="width: 100%" />
        </a-form-item>
        <a-form-item label="续住后预计退房时间">
          <a-input :value="extendFormState.expectedCheckOutTime ? dayjs(extendFormState.expectedCheckOutTime).add(extendFormState.extendDays, 'day').format('YYYY-MM-DD HH:mm') : '-'" disabled />
        </a-form-item>
        <a-form-item label="续住费用">
          <a-input :value="`¥${extendFormState.extendDays * extendFormState.roomPrice}`" disabled />
        </a-form-item>
      </a-form>
    </a-modal>

    <a-modal
      v-model:open="lateCheckOutModalVisible"
      title="延迟退房"
      ok-text="确认延迟退房"
      :confirm-loading="modalLoading"
      @ok="handleLateCheckOutSubmit"
      @cancel="handleLateCheckOutCancel"
    >
      <a-form
        ref="lateCheckOutFormRef"
        :model="lateCheckOutFormState"
        layout="vertical"
        label-col="{ span: 6 }"
        wrapper-col="{ span: 18 }"
      >
        <a-form-item label="房间号">
          <a-input v-model:value="lateCheckOutFormState.roomNumber" disabled />
        </a-form-item>
        <a-form-item label="客人姓名">
          <a-input v-model:value="lateCheckOutFormState.guestName" disabled />
        </a-form-item>
        <a-form-item label="当前预计退房时间">
          <a-input :value="formatTime(lateCheckOutFormState.expectedCheckOutTime)" disabled />
        </a-form-item>
        <a-form-item label="延迟退房小时数">
          <a-input-number v-model:value="lateCheckOutFormState.lateHours" :min="1" :precision="0" placeholder="请输入延迟退房小时数" style="width: 100%" @change="handleLateHoursChange" />
        </a-form-item>
        <a-form-item label="延迟退房费用">
          <a-input :value="`¥${lateCheckOutFormState.lateHours * 20}`" disabled />
          <span style="color: #999; font-size: 12px;">(20元/小时)</span>
        </a-form-item>
      </a-form>
    </a-modal>

    <a-modal
      v-model:open="detailModalVisible"
      title="入住详情"
      :footer="null"
      :width="600"
    >
      <a-descriptions :column="1" bordered>
        <a-descriptions-item label="订单号">{{ currentDetail?.orderNo }}</a-descriptions-item>
        <a-descriptions-item label="房间号">{{ currentDetail?.roomNumber }}</a-descriptions-item>
        <a-descriptions-item label="房型">{{ currentDetail?.roomTypeName }}</a-descriptions-item>
        <a-descriptions-item label="客人姓名">{{ currentDetail?.guestName }}</a-descriptions-item>
        <a-descriptions-item label="身份证号">{{ currentDetail?.idCard || '未填写' }}</a-descriptions-item>
        <a-descriptions-item label="联系电话">{{ currentDetail?.phone || '未填写' }}</a-descriptions-item>
        <a-descriptions-item label="入住时间">{{ formatTime(currentDetail?.checkInTime) }}</a-descriptions-item>
        <a-descriptions-item label="入住天数">{{ currentDetail?.stayDays || 1 }} 天</a-descriptions-item>
        <a-descriptions-item label="预计退房日期">{{ currentDetail?.expectedCheckOutTime ? formatTime(currentDetail?.expectedCheckOutTime) : '-' }}</a-descriptions-item>
        <a-descriptions-item label="实际退房时间">{{ currentDetail?.checkOutTime ? formatTime(currentDetail?.checkOutTime) : '-' }}</a-descriptions-item>
        <a-descriptions-item label="房间价格">¥{{ currentDetail?.roomPrice }}/天</a-descriptions-item>
        <a-descriptions-item label="押金">¥{{ currentDetail?.deposit || 0 }}</a-descriptions-item>
        <a-descriptions-item label="总金额">{{ currentDetail?.totalAmount ? `¥${currentDetail?.totalAmount}` : '-' }}</a-descriptions-item>
        <a-descriptions-item label="状态">
          <a-tag :color="getCheckInStatusColor(currentDetail?.status || '')">{{ currentDetail?.status }}</a-tag>
        </a-descriptions-item>
        <a-descriptions-item label="备注">{{ currentDetail?.remark || '无' }}</a-descriptions-item>
      </a-descriptions>
      <a-divider v-if="currentDetail?.guests && currentDetail.guests.length > 0" orientation="left">同住人信息</a-divider>
      <a-table 
        v-if="currentDetail?.guests && currentDetail.guests.length > 0"
        :columns="guestColumns" 
        :data-source="currentDetail.guests" 
        :pagination="false"
        size="small"
        row-key="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'isPrimary'">
            <a-tag v-if="record.isPrimary" color="blue">主客人</a-tag>
            <span v-else>-</span>
          </template>
        </template>
      </a-table>
    </a-modal>

    <a-modal
      v-model:open="checkOutModalVisible"
      title="退房确认"
      ok-text="确认退房"
      :confirm-loading="modalLoading"
      :width="500"
      @ok="handleCheckOutSubmit"
      @cancel="handleCheckOutCancel"
    >
      <a-descriptions :column="1" bordered size="small">
        <a-descriptions-item label="房间号">{{ checkOutFormState.roomNumber }}</a-descriptions-item>
        <a-descriptions-item label="客人姓名">{{ checkOutFormState.guestName }}</a-descriptions-item>
        <a-descriptions-item label="入住时间">{{ formatTime(checkOutFormState.checkInTime) }}</a-descriptions-item>
        <a-descriptions-item label="预计退房时间">{{ formatTime(checkOutFormState.expectedCheckOutTime) }}</a-descriptions-item>
        <a-descriptions-item label="房间价格">¥{{ checkOutFormState.roomPrice }}/天</a-descriptions-item>
        <a-descriptions-item label="押金">¥{{ checkOutFormState.deposit }}</a-descriptions-item>
      </a-descriptions>
      
      <a-divider orientation="left">费用计算</a-divider>
      
      <a-alert 
        :message="checkOutFormState.feeRuleMessage" 
        :type="checkOutFormState.isBefore18 ? 'success' : 'warning'" 
        show-icon 
        style="margin-bottom: 16px;"
      />
      
      <a-form layout="vertical">
        <a-form-item label="当前时间">
          <a-input :value="currentTime" disabled />
        </a-form-item>
        <a-form-item label="入住天数">
          <a-input :value="`${checkOutFormState.stayDays} 天`" disabled />
        </a-form-item>
        <a-form-item label="应收房费">
          <a-input :value="`¥${checkOutFormState.totalAmount}`" disabled />
          <span style="color: #999; font-size: 12px;">(自动计算)</span>
        </a-form-item>
        <a-form-item label="消费订单总额">
          <a-input :value="`¥${checkOutFormState.consumptionTotal}`" disabled />
        </a-form-item>
        <a-form-item label="应退金额">
          <a-input-number 
            v-model:value="checkOutFormState.refundAmount" 
            :min="0" 
            :precision="2" 
            placeholder="请输入退款金额" 
            style="width: 100%"
          />
          <span style="color: #999; font-size: 12px;">(可编辑，押金 - 应收房费 - 消费总额)</span>
        </a-form-item>
      </a-form>
    </a-modal>

    <a-modal
      v-model:open="consumptionModalVisible"
      title="创建消费订单"
      ok-text="确认创建"
      :confirm-loading="modalLoading"
      :width="500"
      @ok="handleConsumptionOrderSubmit"
      @cancel="handleConsumptionOrderCancel"
    >
      <a-form
        ref="consumptionFormRef"
        :model="consumptionFormState"
        :rules="consumptionRules"
        layout="vertical"
        label-col="{ span: 6 }"
        wrapper-col="{ span: 18 }"
      >
        <a-form-item label="房间号" name="roomNumber">
          <a-input :value="currentCheckIn?.roomNumber" disabled />
        </a-form-item>
        <a-form-item label="客人姓名" name="guestName">
          <a-input :value="currentCheckIn?.guestName" disabled />
        </a-form-item>
        <a-form-item label="消费类型" name="type">
          <a-select
            v-model:value="consumptionFormState.type"
            placeholder="请选择消费类型"
            style="width: 100%"
          >
            <a-select-option
              v-for="item in consumptionTypes"
              :key="item.value"
              :value="item.value"
            >
              {{ item.label }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="消费描述" name="description">
          <a-input 
            v-model:value="consumptionFormState.description" 
            placeholder="请输入消费描述" 
          />
        </a-form-item>
        <a-form-item label="消费金额(元)" name="amount">
          <a-input-number 
            v-model:value="consumptionFormState.amount" 
            :min="0" 
            :precision="2" 
            placeholder="请输入消费金额" 
            style="width: 100%" 
          />
        </a-form-item>
        <a-form-item label="备注" name="remark">
          <a-textarea 
            v-model:value="consumptionFormState.remark" 
            placeholder="请输入备注信息" 
            :rows="2" 
          />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { message, Modal } from 'ant-design-vue'
import {
  PlusOutlined,
  LoginOutlined,
  LogoutOutlined,
  EditOutlined,
  DeleteOutlined,
  CloseOutlined,
  ClockCircleOutlined,
  EyeOutlined,
  CoffeeOutlined
} from '@ant-design/icons-vue'
import type { FormInstance } from 'ant-design-vue'
import type { ColumnsType } from 'ant-design-vue/es/table'
import { getRoomList, addRoom, updateRoom, deleteRoom } from '@/api/room'
import { getRoomTypeList } from '@/api/room-type'
import { getCheckInList, getActiveCheckInList, checkIn, checkOut, cancelCheckIn, extendCheckIn, getCheckInById, lateCheckOut } from '@/api/check-in'
import { createConsumptionOrder } from '@/api/consumption-order'
import type { Room, RoomForm } from '@/types/room'
import type { RoomType } from '@/types/room-type'
import type { CheckIn, CheckInForm, Guest, ConsumptionOrderForm } from '@/types/check-in'
import dayjs from 'dayjs'
import type { Dayjs } from 'dayjs'

const loading = ref(false)
const modalLoading = ref(false)
const statusFilter = ref('')

const roomModalVisible = ref(false)
const checkInModalVisible = ref(false)
const extendModalVisible = ref(false)
const detailModalVisible = ref(false)
const contextMenuVisible = ref(false)

const isEdit = ref(false)
const editId = ref<number | null>(null)

const roomFormRef = ref<FormInstance>()
const checkInFormRef = ref<FormInstance>()
const extendFormRef = ref<FormInstance>()
const consumptionFormRef = ref<FormInstance>()

const roomList = ref<Room[]>([])
const roomTypeList = ref<RoomType[]>([])
const checkInList = ref<CheckIn[]>([])
const activeCheckInList = ref<CheckIn[]>([])

const hoveredRoom = ref<Room | null>(null)
const contextMenuRoom = ref<Room | null>(null)
const contextMenuPosition = ref({ x: 0, y: 0 })
const currentDetail = ref<CheckIn | null>(null)
const currentCheckIn = ref<CheckIn | null>(null)
const consumptionModalVisible = ref(false)

const filteredRoomList = computed(() => {
  if (!statusFilter.value) {
    return roomList.value
  }
  return roomList.value.filter(r => r.status === statusFilter.value)
})

const floors = computed(() => {
  const floorSet = new Set<string>()
  filteredRoomList.value.forEach(room => {
    if (room.floor) {
      floorSet.add(room.floor)
    }
  })
  return Array.from(floorSet)
})

const sortedFloors = computed(() => {
  return [...floors.value].sort((a, b) => {
    const numA = parseInt(a.replace(/[^0-9]/g, '')) || 0
    const numB = parseInt(b.replace(/[^0-9]/g, '')) || 0
    return numB - numA
  })
})

const roomFormState = reactive<RoomForm & Partial<Room>>({
  roomNumber: '',
  floor: '',
  roomTypeId: undefined,
  price: 0,
  status: '空闲',
  remark: ''
})

interface CheckInFormState {
  roomId?: number
  roomTypeId?: number
  roomNumber: string
  roomTypeName: string
  guestName: string
  idCard: string
  phone: string
  stayDays: number
  expectedCheckOutTime?: Dayjs | null
  roomPrice: number
  deposit: number
  remark: string
  guests: Guest[]
}

const checkInFormState = reactive<CheckInFormState>({
  roomId: undefined,
  roomTypeId: undefined,
  roomNumber: '',
  roomTypeName: '',
  guestName: '',
  idCard: '',
  phone: '',
  stayDays: 1,
  expectedCheckOutTime: undefined,
  roomPrice: 0,
  deposit: 0,
  remark: '',
  guests: []
})

const extendFormState = reactive({
  checkInId: undefined as number | undefined,
  roomNumber: '',
  guestName: '',
  checkInTime: '',
  expectedCheckOutTime: '',
  roomPrice: 0,
  extendDays: 1
})

const lateCheckOutModalVisible = ref(false)
const lateCheckOutFormRef = ref<FormInstance>()

const lateCheckOutFormState = reactive({
  checkInId: undefined as number | undefined,
  roomNumber: '',
  guestName: '',
  expectedCheckOutTime: '',
  lateHours: 1
})

const checkOutModalVisible = ref(false)

interface CheckOutFormState {
  checkInId: number | undefined
  roomNumber: string
  guestName: string
  checkInTime: string
  expectedCheckOutTime: string
  roomPrice: number
  deposit: number
  stayDays: number
  totalAmount: number
  consumptionTotal: number
  refundAmount: number
  isBefore18: boolean
  feeRuleMessage: string
}

const checkOutFormState = reactive<CheckOutFormState>({
  checkInId: undefined,
  roomNumber: '',
  guestName: '',
  checkInTime: '',
  expectedCheckOutTime: '',
  roomPrice: 0,
  deposit: 0,
  stayDays: 0,
  totalAmount: 0,
  consumptionTotal: 0,
  refundAmount: 0,
  isBefore18: true,
  feeRuleMessage: ''
})

const currentTime = computed(() => {
  return dayjs().format('YYYY-MM-DD HH:mm:ss')
})

interface ConsumptionFormState {
  checkInId: number | undefined
  type: string
  description: string
  amount: number
  remark: string
}

const consumptionFormState = reactive<ConsumptionFormState>({
  checkInId: undefined,
  type: '',
  description: '',
  amount: 0,
  remark: ''
})

const roomRules = {
  roomNumber: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
  roomTypeId: [{ required: true, message: '请选择房型', trigger: 'change' }]
}

const checkInRules = {
  guestName: [{ required: true, message: '请输入客人姓名', trigger: 'blur' }]
}

const consumptionRules = {
  type: [{ required: true, message: '请选择消费类型', trigger: 'change' }],
  description: [{ required: true, message: '请输入消费描述', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入消费金额', trigger: 'blur' }]
}

const consumptionTypes = [
  { value: '餐饮', label: '餐饮' },
  { value: '洗衣', label: '洗衣' },
  { value: '迷你吧', label: '迷你吧' },
  { value: '电话', label: '电话' },
  { value: '宽带', label: '宽带' },
  { value: '停车', label: '停车' },
  { value: '其他', label: '其他' }
]

const guestColumns: ColumnsType<Guest> = [
  { title: '姓名', dataIndex: 'name', key: 'name' },
  { title: '身份证号', dataIndex: 'idCard', key: 'idCard' },
  { title: '联系电话', dataIndex: 'phone', key: 'phone' },
  { title: '类型', key: 'isPrimary', width: 100 }
]

const getStatusColor = (status: string) => {
  const colors: Record<string, string> = {
    '空闲': 'green',
    '入住': 'orange',
    '维护': 'red'
  }
  return colors[status] || 'default'
}

const getCheckInStatusColor = (status: string) => {
  const colors: Record<string, string> = {
    '入住中': 'processing',
    '已退房': 'success',
    '已取消': 'default'
  }
  return colors[status] || 'default'
}

const formatTime = (time?: string) => {
  if (!time) return '-'
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const getRoomsByFloor = (floor: string) => {
  return filteredRoomList.value.filter(room => room.floor === floor)
}

const getFloorRoomCount = (floor: string) => {
  return getRoomsByFloor(floor).length
}

const getCheckInInfo = (roomId: number) => {
  return activeCheckInList.value.find(ci => ci.roomId === roomId)
}

const resetRoomForm = () => {
  roomFormState.roomNumber = ''
  roomFormState.floor = ''
  roomFormState.roomTypeId = undefined
  roomFormState.price = 0
  roomFormState.status = '空闲'
  roomFormState.remark = ''
  isEdit.value = false
  editId.value = null
}

const resetCheckInForm = () => {
  checkInFormState.roomId = undefined
  checkInFormState.roomTypeId = undefined
  checkInFormState.roomNumber = ''
  checkInFormState.roomTypeName = ''
  checkInFormState.guestName = ''
  checkInFormState.idCard = ''
  checkInFormState.phone = ''
  checkInFormState.stayDays = 1
  checkInFormState.expectedCheckOutTime = dayjs().add(1, 'day').hour(14).minute(0).second(0)
  checkInFormState.roomPrice = 0
  checkInFormState.deposit = 0
  checkInFormState.remark = ''
  checkInFormState.guests = []
}

const resetExtendForm = () => {
  extendFormState.checkInId = undefined
  extendFormState.roomNumber = ''
  extendFormState.guestName = ''
  extendFormState.checkInTime = ''
  extendFormState.expectedCheckOutTime = ''
  extendFormState.roomPrice = 0
  extendFormState.extendDays = 1
}

const resetLateCheckOutForm = () => {
  lateCheckOutFormState.checkInId = undefined
  lateCheckOutFormState.roomNumber = ''
  lateCheckOutFormState.guestName = ''
  lateCheckOutFormState.expectedCheckOutTime = ''
  lateCheckOutFormState.lateHours = 1
}

const resetCheckOutForm = () => {
  checkOutFormState.checkInId = undefined
  checkOutFormState.roomNumber = ''
  checkOutFormState.guestName = ''
  checkOutFormState.checkInTime = ''
  checkOutFormState.expectedCheckOutTime = ''
  checkOutFormState.roomPrice = 0
  checkOutFormState.deposit = 0
  checkOutFormState.stayDays = 0
  checkOutFormState.totalAmount = 0
  checkOutFormState.consumptionTotal = 0
  checkOutFormState.refundAmount = 0
  checkOutFormState.isBefore18 = true
  checkOutFormState.feeRuleMessage = ''
}

const calculateCheckOutFee = (checkInInfo: CheckIn) => {
  const now = dayjs()
  const checkInTime = dayjs(checkInInfo.checkInTime)
  
  let stayDays = now.diff(checkInTime, 'day')
  
  const currentHour = now.hour()
  const isBefore18 = currentHour < 18
  
  let totalAmount = 0
  let feeRuleMessage = ''
  
  if (stayDays === 0) {
    if (isBefore18) {
      totalAmount = 0
      feeRuleMessage = '当日18:00前退房，不收取房费'
    } else {
      totalAmount = checkInInfo.roomPrice
      feeRuleMessage = '当日18:00后退房，收取当天房费'
    }
  } else {
    if (checkInInfo.expectedCheckOutTime) {
      const expectedCheckOutTime = dayjs(checkInInfo.expectedCheckOutTime)
      const expectedCheckOutDate18 = expectedCheckOutTime.startOf('day').hour(18)
      
      if (now.isBefore(expectedCheckOutDate18)) {
        totalAmount = checkInInfo.roomPrice * stayDays
        feeRuleMessage = `预计退房日18:00前退房，收取${stayDays}天房费`
      } else {
        totalAmount = checkInInfo.roomPrice * (stayDays + 1)
        feeRuleMessage = `预计退房日18:00后退房，收取${stayDays + 1}天房费`
        stayDays = stayDays + 1
      }
    } else {
      if (isBefore18) {
        totalAmount = checkInInfo.roomPrice * stayDays
        feeRuleMessage = `18:00前退房，收取${stayDays}天房费`
      } else {
        totalAmount = checkInInfo.roomPrice * (stayDays + 1)
        feeRuleMessage = `18:00后退房，收取${stayDays + 1}天房费`
        stayDays = stayDays + 1
      }
    }
  }
  
  const consumptionTotal = checkInInfo.consumptionTotal || 0
  const deposit = checkInInfo.deposit || 0
  const refundAmount = Math.max(0, deposit - totalAmount - consumptionTotal)
  
  return {
    stayDays,
    totalAmount,
    consumptionTotal,
    refundAmount,
    isBefore18,
    feeRuleMessage
  }
}

const resetConsumptionForm = () => {
  consumptionFormState.checkInId = undefined
  consumptionFormState.type = ''
  consumptionFormState.description = ''
  consumptionFormState.amount = 0
  consumptionFormState.remark = ''
}

const handleStayDaysChange = (value: number | null) => {
  if (value && value > 0) {
    const now = dayjs()
    checkInFormState.expectedCheckOutTime = now.add(value, 'day').hour(14).minute(0).second(0)
  }
}

const handleExpectedCheckOutTimeChange = (value: Dayjs | null) => {
  if (value) {
    const now = dayjs()
    const diff = value.diff(now, 'day')
    checkInFormState.stayDays = diff > 0 ? diff : 1
  }
}

const handleLateHoursChange = () => {
  // 这个函数目前不需要做任何事情，因为费用是实时计算的
}

const addGuest = () => {
  checkInFormState.guests.push({
    name: '',
    idCard: '',
    phone: '',
    isPrimary: false
  })
}

const removeGuest = (index: number) => {
  checkInFormState.guests.splice(index, 1)
}

const handleFilterChange = () => {
}

const handleRoomTypeChange = (value: number) => {
  const roomType = roomTypeList.value.find(rt => rt.id === value)
  if (roomType && !isEdit.value) {
    roomFormState.price = roomType.price
  }
}

const handleMouseEnter = (room: Room) => {
  hoveredRoom.value = room
}

const handleMouseLeave = () => {
  hoveredRoom.value = null
}

const handleContextMenu = (event: MouseEvent, room: Room) => {
  contextMenuRoom.value = room
  
  const menuWidth = 200
  const menuHeight = 400
  const padding = 10
  
  let x = event.clientX
  let y = event.clientY
  
  if (x + menuWidth > window.innerWidth) {
    x = window.innerWidth - menuWidth - padding
  }
  
  if (y + menuHeight > window.innerHeight) {
    y = window.innerHeight - menuHeight - padding
  }
  
  if (x < padding) x = padding
  if (y < padding) y = padding
  
  contextMenuPosition.value = { x, y }
  contextMenuVisible.value = true
}

const handleContextMenuVisibleChange = (visible: boolean) => {
  if (!visible) {
    contextMenuVisible.value = false
  }
}

const handleMenuClick = ({ key }: { key: string }) => {
  contextMenuVisible.value = false
  switch (key) {
    case 'checkIn':
      handleCheckInMenu()
      break
    case 'checkOut':
      handleCheckOutMenu()
      break
    case 'extend':
      handleExtendMenu()
      break
    case 'lateCheckOut':
      handleLateCheckOutMenu()
      break
    case 'viewDetail':
      handleViewDetailMenu()
      break
    case 'cancel':
      handleCancelMenu()
      break
    case 'consumption':
      handleCreateConsumptionOrder()
      break
    case 'edit':
      handleEditMenu()
      break
    case 'delete':
      handleDeleteMenu()
      break
  }
}

const handleCheckInMenu = () => {
  if (!contextMenuRoom.value) return
  resetCheckInForm()
  const room = contextMenuRoom.value
  checkInFormState.roomId = room.id
  checkInFormState.roomTypeId = room.roomTypeId
  checkInFormState.roomNumber = room.roomNumber
  checkInFormState.roomTypeName = room.roomTypeName
  checkInFormState.roomPrice = room.price
  checkInModalVisible.value = true
}

const handleCheckOutMenu = async () => {
  if (!contextMenuRoom.value) return
  const checkInInfo = getCheckInInfo(contextMenuRoom.value.id)
  if (!checkInInfo) {
    message.error('未找到入住记录')
    return
  }
  
  try {
    const res = await getCheckInById(checkInInfo.id)
    const detailInfo = res.data
    
    resetCheckOutForm()
    
    checkOutFormState.checkInId = detailInfo.id
    checkOutFormState.roomNumber = detailInfo.roomNumber
    checkOutFormState.guestName = detailInfo.guestName
    checkOutFormState.checkInTime = detailInfo.checkInTime
    checkOutFormState.expectedCheckOutTime = detailInfo.expectedCheckOutTime || ''
    checkOutFormState.roomPrice = detailInfo.roomPrice
    checkOutFormState.deposit = detailInfo.deposit
    
    const feeInfo = calculateCheckOutFee(detailInfo)
    checkOutFormState.stayDays = feeInfo.stayDays
    checkOutFormState.totalAmount = feeInfo.totalAmount
    checkOutFormState.consumptionTotal = feeInfo.consumptionTotal
    checkOutFormState.refundAmount = feeInfo.refundAmount
    checkOutFormState.isBefore18 = feeInfo.isBefore18
    checkOutFormState.feeRuleMessage = feeInfo.feeRuleMessage
    
    checkOutModalVisible.value = true
  } catch (error) {
    console.error('获取入住详情失败:', error)
    message.error('获取入住详情失败')
  }
}

const handleCheckOutSubmit = async () => {
  try {
    modalLoading.value = true
    
    const res = await checkOut(checkOutFormState.checkInId!, checkOutFormState.refundAmount)
    message.success(`退房成功，总金额: ¥${res.data.totalAmount}`)
    
    checkOutModalVisible.value = false
    fetchData()
  } catch (error) {
    console.error('退房失败:', error)
  } finally {
    modalLoading.value = false
  }
}

const handleCheckOutCancel = () => {
  checkOutModalVisible.value = false
  resetCheckOutForm()
}

const handleExtendMenu = () => {
  if (!contextMenuRoom.value) return
  const checkInInfo = getCheckInInfo(contextMenuRoom.value.id)
  if (!checkInInfo) {
    message.error('未找到入住记录')
    return
  }
  extendFormState.checkInId = checkInInfo.id
  extendFormState.roomNumber = checkInInfo.roomNumber
  extendFormState.guestName = checkInInfo.guestName
  extendFormState.checkInTime = checkInInfo.checkInTime
  extendFormState.expectedCheckOutTime = checkInInfo.expectedCheckOutTime || ''
  extendFormState.roomPrice = checkInInfo.roomPrice
  extendFormState.extendDays = 1
  extendModalVisible.value = true
}

const handleLateCheckOutMenu = () => {
  if (!contextMenuRoom.value) return
  const checkInInfo = getCheckInInfo(contextMenuRoom.value.id)
  if (!checkInInfo) {
    message.error('未找到入住记录')
    return
  }
  lateCheckOutFormState.checkInId = checkInInfo.id
  lateCheckOutFormState.roomNumber = checkInInfo.roomNumber
  lateCheckOutFormState.guestName = checkInInfo.guestName
  lateCheckOutFormState.expectedCheckOutTime = checkInInfo.expectedCheckOutTime || ''
  lateCheckOutFormState.lateHours = 1
  lateCheckOutModalVisible.value = true
}

const handleViewDetailMenu = async () => {
  if (!contextMenuRoom.value) return
  const checkInInfo = getCheckInInfo(contextMenuRoom.value.id)
  if (!checkInInfo) {
    message.error('未找到入住记录')
    return
  }
  try {
    const res = await getCheckInById(checkInInfo.id)
    currentDetail.value = res.data
    detailModalVisible.value = true
  } catch (error) {
    console.error('获取入住详情失败:', error)
    currentDetail.value = checkInInfo
    detailModalVisible.value = true
  }
}

const handleCancelMenu = () => {
  if (!contextMenuRoom.value) return
  const checkInInfo = getCheckInInfo(contextMenuRoom.value.id)
  if (!checkInInfo) {
    message.error('未找到入住记录')
    return
  }
  Modal.confirm({
    title: '确认取消',
    content: `确定要取消房间 ${checkInInfo.roomNumber} 的入住记录吗？`,
    okText: '确定',
    cancelText: '取消',
    okType: 'danger',
    async onOk() {
      try {
        await cancelCheckIn(checkInInfo.id)
        message.success('取消成功')
        fetchData()
      } catch (error) {
        console.error('取消失败:', error)
      }
    }
  })
}

const handleEditMenu = () => {
  if (!contextMenuRoom.value) return
  const record = contextMenuRoom.value
  isEdit.value = true
  editId.value = record.id
  roomFormState.roomNumber = record.roomNumber
  roomFormState.floor = record.floor || ''
  roomFormState.roomTypeId = record.roomTypeId
  roomFormState.price = record.price
  roomFormState.status = record.status
  roomFormState.remark = record.remark || ''
  roomModalVisible.value = true
}

const handleDeleteMenu = () => {
  if (!contextMenuRoom.value) return
  const record = contextMenuRoom.value
  Modal.confirm({
    title: '确认删除',
    content: `确定要删除房间「${record.roomNumber}」吗？`,
    okText: '确定',
    cancelText: '取消',
    okType: 'danger',
    async onOk() {
      try {
        await deleteRoom(record.id)
        message.success('删除成功')
        fetchData()
      } catch (error) {
        console.error('删除失败:', error)
      }
    }
  })
}

const handleCreateConsumptionOrder = () => {
  if (!contextMenuRoom.value) return
  const checkInInfo = getCheckInInfo(contextMenuRoom.value.id)
  if (!checkInInfo) {
    message.error('未找到入住记录')
    return
  }
  resetConsumptionForm()
  currentCheckIn.value = checkInInfo
  consumptionFormState.checkInId = checkInInfo.id
  consumptionModalVisible.value = true
}

const handleConsumptionOrderSubmit = async () => {
  try {
    await consumptionFormRef.value?.validate()
    modalLoading.value = true

    const submitData: ConsumptionOrderForm = {
      checkInId: consumptionFormState.checkInId!,
      type: consumptionFormState.type,
      description: consumptionFormState.description,
      amount: consumptionFormState.amount,
      remark: consumptionFormState.remark
    }

    await createConsumptionOrder(submitData)
    message.success('创建消费订单成功')

    consumptionModalVisible.value = false
    fetchData()
  } catch (error) {
    console.error('创建消费订单失败:', error)
  } finally {
    modalLoading.value = false
  }
}

const handleConsumptionOrderCancel = () => {
  consumptionModalVisible.value = false
  resetConsumptionForm()
}

const handleAdd = () => {
  resetRoomForm()
  roomModalVisible.value = true
}

const handleRoomSubmit = async () => {
  try {
    await roomFormRef.value?.validate()
    modalLoading.value = true

    const roomType = roomTypeList.value.find(rt => rt.id === roomFormState.roomTypeId)
    const formData = {
      ...roomFormState,
      roomTypeName: roomType?.name || ''
    }

    if (isEdit.value && editId.value) {
      await updateRoom({ ...formData, id: editId.value } as any)
      message.success('更新成功')
    } else {
      await addRoom(formData as RoomForm)
      message.success('创建成功')
    }

    roomModalVisible.value = false
    fetchData()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    modalLoading.value = false
  }
}

const handleRoomCancel = () => {
  roomModalVisible.value = false
  resetRoomForm()
}

const handleCheckInSubmit = async () => {
  try {
    await checkInFormRef.value?.validate()
    modalLoading.value = true

    const submitData: CheckInForm = {
      roomId: checkInFormState.roomId,
      roomTypeId: checkInFormState.roomTypeId,
      guestName: checkInFormState.guestName,
      idCard: checkInFormState.idCard,
      phone: checkInFormState.phone,
      stayDays: checkInFormState.stayDays,
      expectedCheckOutTime: checkInFormState.expectedCheckOutTime 
        ? checkInFormState.expectedCheckOutTime.format('YYYY-MM-DD HH:mm:ss')
        : null,
      roomPrice: checkInFormState.roomPrice,
      deposit: checkInFormState.deposit,
      remark: checkInFormState.remark,
      guests: checkInFormState.guests?.filter(g => g.name.trim() !== '')
    }

    await checkIn(submitData)
    message.success('入住登记成功')

    checkInModalVisible.value = false
    fetchData()
  } catch (error) {
    console.error('入住登记失败:', error)
  } finally {
    modalLoading.value = false
  }
}

const handleCheckInCancel = () => {
  checkInModalVisible.value = false
  resetCheckInForm()
}

const handleExtendSubmit = async () => {
  try {
    modalLoading.value = true

    await extendCheckIn(extendFormState.checkInId!, extendFormState.extendDays)
    message.success('续住成功')

    extendModalVisible.value = false
    fetchData()
  } catch (error) {
    console.error('续住失败:', error)
  } finally {
    modalLoading.value = false
  }
}

const handleExtendCancel = () => {
  extendModalVisible.value = false
  resetExtendForm()
}

const handleLateCheckOutSubmit = async () => {
  try {
    modalLoading.value = true

    await lateCheckOut(lateCheckOutFormState.checkInId!, lateCheckOutFormState.lateHours)
    message.success(`延迟退房成功，费用: ¥${lateCheckOutFormState.lateHours * 20}`)

    lateCheckOutModalVisible.value = false
    fetchData()
  } catch (error) {
    console.error('延迟退房失败:', error)
  } finally {
    modalLoading.value = false
  }
}

const handleLateCheckOutCancel = () => {
  lateCheckOutModalVisible.value = false
  resetLateCheckOutForm()
}

const fetchData = async () => {
  loading.value = true
  try {
    const [roomRes, roomTypeRes, checkInRes, activeRes] = await Promise.all([
      getRoomList(),
      getRoomTypeList(),
      getCheckInList(),
      getActiveCheckInList()
    ])
    roomList.value = roomRes.data || []
    roomTypeList.value = roomTypeRes.data || []
    checkInList.value = checkInRes.data || []
    activeCheckInList.value = activeRes.data || []
  } catch (error) {
    console.error('获取数据失败:', error)
  } finally {
    loading.value = false
  }
}

const handleDocumentClick = (event: MouseEvent) => {
  if (contextMenuVisible.value) {
    const target = event.target as HTMLElement
    if (!target.closest('.context-menu')) {
      contextMenuVisible.value = false
    }
  }
}

onMounted(() => {
  fetchData()
  document.addEventListener('click', handleDocumentClick)
})

onUnmounted(() => {
  document.removeEventListener('click', handleDocumentClick)
})
</script>

<style scoped>
.rooms {
  padding: 0;
}

.floor-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.floor-section {
  margin-bottom: 16px;
}

.floor-title {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 2px solid #1890ff;
}

.floor-number {
  font-size: 18px;
  font-weight: bold;
  color: #1890ff;
  margin-right: 12px;
}

.floor-count {
  font-size: 14px;
  color: #666;
}

.room-cards {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.room-card {
  width: 180px;
  height: 120px;
  border-radius: 8px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.room-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.status-空闲 {
  background: linear-gradient(135deg, #f6ffed 0%, #d9f7be 100%);
  border: 1px solid #b7eb8f;
}

.status-入住 {
  background: linear-gradient(135deg, #fff7e6 0%, #ffd591 100%);
  border: 1px solid #ffbb96;
}

.status-维护 {
  background: linear-gradient(135deg, #fff1f0 0%, #ffa39e 100%);
  border: 1px solid #ffa39e;
}

.room-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.room-number {
  font-size: 20px;
  font-weight: bold;
  color: #333;
}

.room-status {
  font-size: 12px;
}

.room-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.room-type {
  font-size: 14px;
  color: #666;
}

.room-price {
  font-size: 16px;
  font-weight: bold;
  color: #ff4d4f;
}

.room-hover-info {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.85);
  color: #fff;
  padding: 16px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  border-radius: 8px;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

.guest-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.guest-name {
  font-size: 14px;
}

.check-in-time,
.expected-check-out-time {
  font-size: 12px;
  color: #ccc;
}

.companions-info {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(255, 255, 255, 0.2);
}

.companion-item {
  font-size: 12px;
  color: #ccc;
  margin-left: 8px;
}

.context-menu {
  position: fixed;
  z-index: 1000;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

:deep(.ant-menu) {
  min-width: 160px;
}

.guest-list {
  margin-bottom: 16px;
}
</style>