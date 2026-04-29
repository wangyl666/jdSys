<template>
  <div class="check-in">
    <a-card>
      <template #title>
        <span>订单管理</span>
      </template>
      <template #extra>
        <a-space>
          <a-radio-group v-model:value="tabActiveKey" @change="handleTabChange">
            <a-radio-button value="active">当前入住</a-radio-button>
            <a-radio-button value="all">全部订单</a-radio-button>
          </a-radio-group>
          <a-button type="primary" @click="handleCheckIn">
            <plus-outlined />
            入住登记
          </a-button>
        </a-space>
      </template>

      <a-form :model="searchForm" layout="inline" class="search-form">
        <a-form-item label="订单号">
          <a-input
            v-model:value="searchForm.orderNo"
            placeholder="请输入订单号"
            allow-clear
            style="width: 200px"
          />
        </a-form-item>
        <a-form-item label="客人姓名">
          <a-input
            v-model:value="searchForm.guestName"
            placeholder="请输入客人姓名"
            allow-clear
            style="width: 150px"
          />
        </a-form-item>
        <a-form-item label="房间号">
          <a-input
            v-model:value="searchForm.roomNumber"
            placeholder="请输入房间号"
            allow-clear
            style="width: 120px"
          />
        </a-form-item>
        <a-form-item label="联系电话">
          <a-input
            v-model:value="searchForm.phone"
            placeholder="请输入联系电话"
            allow-clear
            style="width: 150px"
          />
        </a-form-item>
        <a-form-item label="状态">
          <a-select
            v-model:value="searchForm.status"
            placeholder="请选择状态"
            allow-clear
            style="width: 120px"
          >
            <a-select-option value="入住中">入住中</a-select-option>
            <a-select-option value="已退房">已退房</a-select-option>
            <a-select-option value="已取消">已取消</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="入住时间">
          <a-range-picker
            v-model:value="searchForm.checkInTimeRange"
            :placeholder="['开始日期', '结束日期']"
            style="width: 260px"
          />
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" @click="handleSearch">
              <search-outlined />
              搜索
            </a-button>
            <a-button @click="handleReset">
              <reload-outlined />
              重置
            </a-button>
          </a-space>
        </a-form-item>
      </a-form>

      <a-table 
        :columns="columns" 
        :data-source="filteredCheckInList" 
        :loading="loading" 
        row-key="id" 
        :scroll="{ x: 2400 }"
        :pagination="{ pageSize: 10 }">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button
                v-if="record.status === '入住中'"
                type="primary"
                size="small"
                @click="handleCheckOut(record)"
              >
                退房
              </a-button>
              <a-dropdown v-if="record.status === '入住中'">
                <template #overlay>
                  <a-menu @click="({ key }) => handleMenuClick(key, record)">
                    <a-menu-item key="consumption">
                      <CoffeeOutlined />
                      创建消费订单
                    </a-menu-item>
                    <a-menu-divider />
                    <a-menu-item key="cancel" danger>
                      <CloseCircleOutlined />
                      取消订单
                    </a-menu-item>
                  </a-menu>
                </template>
                <a-button type="link" size="small">
                  更多操作
                </a-button>
              </a-dropdown>
              <a-button type="link" size="small" @click="handleViewDetail(record)">详情</a-button>
            </a-space>
          </template>
          <template v-else-if="column.key === 'status'">
            <a-tag :color="getStatusColor(record.status)">
              {{ record.status }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'checkInTime'">
            {{ formatTime(record.checkInTime) }}
          </template>
          <template v-else-if="column.key === 'checkOutTime'">
            {{ record.checkOutTime ? formatTime(record.checkOutTime) : '-' }}
          </template>
          <template v-else-if="column.key === 'roomPrice'">
            ¥{{ record.roomPrice }}/天
          </template>
          <template v-else-if="column.key === 'totalAmount'">
            {{ record.totalAmount ? `¥${record.totalAmount}` : '-' }}
          </template>
          <template v-else-if="column.key === 'refundAmount'">
            {{ record.refundAmount && record.refundAmount > 0 ? `¥${record.refundAmount}` : '-' }}
          </template>
        </template>
      </a-table>
    </a-card>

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
            <a-form-item label="选择房间" name="roomId">
              <a-select
                v-model:value="checkInFormState.roomId"
                placeholder="请选择空闲房间"
                style="width: 100%"
                @change="handleRoomChange"
              >
                <a-select-option
                  v-for="item in availableRoomList"
                  :key="item.id"
                  :value="item.id"
                >
                  {{ item.roomNumber }} - {{ item.roomTypeName }} (¥{{ item.price }}/天)
                </a-select-option>
              </a-select>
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
              <a-input 
                v-model:value="checkInFormState.phone" 
                placeholder="请输入联系电话" 
                :maxlength="20"
                allow-clear
              />
            </a-form-item>
          </a-col>
        </a-row>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="身份证号" name="idCard">
              <a-input 
                v-model:value="checkInFormState.idCard" 
                placeholder="请输入身份证号" 
                :maxlength="50"
                allow-clear
              />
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
                :show-time="{ defaultValue: dayjs('00:00:00', 'HH:mm:ss') }"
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
                  :maxlength="50"
                  allow-clear
                />
              </a-col>
              <a-col :span="7">
                <a-input 
                  v-model:value="guest.phone" 
                  placeholder="联系电话" 
                  :maxlength="20"
                  allow-clear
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
      v-model:open="detailModalVisible"
      title="入住详情"
      :footer="null"
      :width="800"
    >
      <a-descriptions :column="2" bordered>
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
        <a-descriptions-item label="客房金额">
          {{ currentDetail?.roomPrice && currentDetail?.stayDays 
            ? `¥${currentDetail.roomPrice * currentDetail.stayDays}` 
            : '-' }}
        </a-descriptions-item>
        <a-descriptions-item label="消费金额">
          {{ currentDetail?.consumptionTotal && currentDetail.consumptionTotal > 0 
            ? `¥${currentDetail.consumptionTotal}` 
            : '-' }}
        </a-descriptions-item>
        <a-descriptions-item label="消费总金额">{{ currentDetail?.totalAmount ? `¥${currentDetail?.totalAmount}` : '-' }}</a-descriptions-item>
        <a-descriptions-item label="退款金额">{{ currentDetail?.refundAmount && currentDetail.refundAmount > 0 ? `¥${currentDetail?.refundAmount}` : '-' }}</a-descriptions-item>
        <a-descriptions-item label="状态">
          <a-tag :color="getStatusColor(currentDetail?.status || '')">{{ currentDetail?.status }}</a-tag>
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
      <a-divider v-if="currentDetail?.consumptionOrders && currentDetail.consumptionOrders.length > 0" orientation="left">消费订单</a-divider>
      <a-table 
        v-if="currentDetail?.consumptionOrders && currentDetail.consumptionOrders.length > 0"
        :columns="consumptionColumns" 
        :data-source="currentDetail.consumptionOrders" 
        :pagination="false"
        size="small"
        row-key="id"
        :scroll="{ x: 1100 }"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'amount'">
            ¥{{ record.amount }}
          </template>
          <template v-else-if="column.key === 'status'">
            <a-tag :color="getConsumptionStatusColor(record.status)">
              {{ record.status }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'refundAmount'">
            {{ record.refundAmount && record.refundAmount > 0 ? `¥${record.refundAmount}` : '-' }}
          </template>
          <template v-else-if="column.key === 'createTime'">
            {{ formatTime(record.createTime) }}
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button
                v-if="record.status === '已创建'"
                type="link"
                size="small"
                danger
                @click="handleCancelConsumptionOrder(record)"
              >
                取消退款
              </a-button>
            </a-space>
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
import { ref, reactive, computed, onMounted } from 'vue'
import { message, Modal, Dropdown, Menu } from 'ant-design-vue'
import { PlusOutlined, DeleteOutlined, SearchOutlined, ReloadOutlined, CoffeeOutlined, CloseCircleOutlined } from '@ant-design/icons-vue'
import type { FormInstance } from 'ant-design-vue'
import type { ColumnsType } from 'ant-design-vue/es/table'
import { getCheckInList, getActiveCheckInList, checkIn, checkOut, cancelCheckIn, getCheckInById } from '@/api/check-in'
import { getRoomListByStatus, getRoomById } from '@/api/room'
import { createConsumptionOrder, cancelConsumptionOrder } from '@/api/consumption-order'
import type { CheckIn, CheckInForm, Guest, ConsumptionOrder, ConsumptionOrderForm } from '@/types/check-in'
import type { Room } from '@/types/room'
import dayjs from 'dayjs'
import type { Dayjs } from 'dayjs'

const loading = ref(false)
const tabActiveKey = ref('active')
const checkInModalVisible = ref(false)
const detailModalVisible = ref(false)
const modalLoading = ref(false)
const consumptionModalVisible = ref(false)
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

const checkInFormRef = ref<FormInstance>()
const consumptionFormRef = ref<FormInstance>()
const checkInList = ref<CheckIn[]>([])
const activeCheckInList = ref<CheckIn[]>([])
const availableRoomList = ref<Room[]>([])
const currentDetail = ref<CheckIn | null>(null)
const currentCheckIn = ref<CheckIn | null>(null)

interface SearchForm {
  orderNo: string
  guestName: string
  roomNumber: string
  phone: string
  status: string | undefined
  checkInTimeRange: [Dayjs, Dayjs] | undefined
}

const searchForm = reactive<SearchForm>({
  orderNo: '',
  guestName: '',
  roomNumber: '',
  phone: '',
  status: undefined,
  checkInTimeRange: undefined
})

const filteredCheckInList = computed(() => {
  let list = tabActiveKey.value === 'active' ? activeCheckInList.value : checkInList.value
  
  if (searchForm.orderNo) {
    list = list.filter(item => item.orderNo.toLowerCase().includes(searchForm.orderNo.toLowerCase()))
  }
  if (searchForm.guestName) {
    list = list.filter(item => item.guestName.includes(searchForm.guestName))
  }
  if (searchForm.roomNumber) {
    list = list.filter(item => item.roomNumber.includes(searchForm.roomNumber))
  }
  if (searchForm.phone) {
    list = list.filter(item => item.phone && item.phone.includes(searchForm.phone))
  }
  if (searchForm.status) {
    list = list.filter(item => item.status === searchForm.status)
  }
  if (searchForm.checkInTimeRange && searchForm.checkInTimeRange.length === 2) {
    const start = searchForm.checkInTimeRange[0].startOf('day')
    const end = searchForm.checkInTimeRange[1].endOf('day')
    list = list.filter(item => {
      const checkInTime = dayjs(item.checkInTime)
      return checkInTime.isAfter(start) && checkInTime.isBefore(end)
    })
  }
  
  return list
})

interface CheckInFormState {
  roomId?: number
  roomTypeId?: number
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

const checkInRules = {
  roomId: [{ required: true, message: '请选择房间', trigger: 'change' }],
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

const columns: ColumnsType<CheckIn> = [
  { title: '订单号', dataIndex: 'orderNo', key: 'orderNo', width: 220, fixed: 'left' },
  { title: '房间号', dataIndex: 'roomNumber', key: 'roomNumber', width: 90 },
  { title: '房型', dataIndex: 'roomTypeName', key: 'roomTypeName', width: 110 },
  { title: '主入住人', dataIndex: 'guestName', key: 'guestName', width: 100 },
  { title: '联系电话', dataIndex: 'phone', key: 'phone', width: 130 },
  { title: '入住时间', key: 'checkInTime', width: 170 },
  { title: '预计退房时间', key: 'expectedCheckOutTime', width: 170,
    customRender: ({ record }) => {
      return record.expectedCheckOutTime ? formatTime(record.expectedCheckOutTime) : '-'
    }
  },
  { title: '退房时间', key: 'checkOutTime', width: 170 },
  { title: '房价', key: 'roomPrice', width: 110 },
  { title: '入住天数', key: 'stayDays', width: 100,
    customRender: ({ record }) => {
      return record.stayDays ? `${record.stayDays} 天` : '-'
    }
  },
  { title: '房费总金额', key: 'totalAmount', width: 120,
    customRender: ({ record }) => {
      return record.totalAmount ? `¥${record.totalAmount}` : '-'
    }
  },
  { title: '消费订单金额', key: 'consumptionTotal', width: 120,
    customRender: ({ record }) => {
      return record.consumptionTotal && record.consumptionTotal > 0 ? `¥${record.consumptionTotal}` : '-'
    }
  },
  { title: '退款金额', key: 'refundAmount', width: 100,
    customRender: ({ record }) => {
      return record.refundAmount && record.refundAmount > 0 ? `¥${record.refundAmount}` : '-'
    }
  },
  { title: '实际消费总金额', key: 'actualTotalAmount', width: 130,
    customRender: ({ record }) => {
      const totalAmount = record.totalAmount || 0
      const consumptionTotal = record.consumptionTotal || 0
      const refundAmount = record.refundAmount || 0
      const actualTotal = totalAmount + consumptionTotal - refundAmount
      return actualTotal > 0 ? `¥${actualTotal}` : '-'
    }
  },
  { title: '状态', key: 'status', width: 90 },
  { title: '操作', key: 'action', width: 210, fixed: 'right' }
]

const guestColumns: ColumnsType<Guest> = [
  { title: '姓名', dataIndex: 'name', key: 'name' },
  { title: '身份证号', dataIndex: 'idCard', key: 'idCard' },
  { title: '联系电话', dataIndex: 'phone', key: 'phone' },
  { title: '类型', key: 'isPrimary', width: 100 }
]

const consumptionColumns: ColumnsType<ConsumptionOrder> = [
  { title: '订单号', dataIndex: 'orderNo', key: 'orderNo', width: 200 },
  { title: '消费类型', dataIndex: 'type', key: 'type', width: 100 },
  { title: '描述', dataIndex: 'description', key: 'description', width: 200 },
  { title: '金额', dataIndex: 'amount', key: 'amount', width: 100 },
  { title: '状态', dataIndex: 'status', key: 'status', width: 100 },
  { title: '退款金额', dataIndex: 'refundAmount', key: 'refundAmount', width: 100 },
  { title: '创建时间', dataIndex: 'createTime', key: 'createTime', width: 170 },
  { title: '操作', key: 'action', width: 120 }
]

const getStatusColor = (status: string) => {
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

const resetCheckInForm = () => {
  checkInFormState.roomId = undefined
  checkInFormState.roomTypeId = undefined
  checkInFormState.roomTypeName = ''
  checkInFormState.guestName = ''
  checkInFormState.idCard = ''
  checkInFormState.phone = ''
  checkInFormState.stayDays = 1
  checkInFormState.expectedCheckOutTime = dayjs().add(1, 'day')
  checkInFormState.roomPrice = 0
  checkInFormState.deposit = 0
  checkInFormState.remark = ''
  checkInFormState.guests = []
}

const resetConsumptionForm = () => {
  consumptionFormState.checkInId = undefined
  consumptionFormState.type = ''
  consumptionFormState.description = ''
  consumptionFormState.amount = 0
  consumptionFormState.remark = ''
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

const handleTabChange = () => {
  fetchData()
}

const handleRoomChange = async (value: number) => {
  try {
    const res = await getRoomById(value)
    if (res.data) {
      checkInFormState.roomTypeId = res.data.roomTypeId
      checkInFormState.roomTypeName = res.data.roomTypeName
      checkInFormState.roomPrice = res.data.price
    }
  } catch (error) {
    console.error('获取房间信息失败:', error)
  }
}

const handleStayDaysChange = (value: number | null) => {
  if (value && value > 0) {
    const now = dayjs()
    checkInFormState.expectedCheckOutTime = now.add(value, 'day')
  }
}

const handleExpectedCheckOutTimeChange = (value: Dayjs | null) => {
  if (value) {
    const now = dayjs()
    const diff = value.diff(now, 'day')
    checkInFormState.stayDays = diff > 0 ? diff : 1
  }
}

const addGuest = () => {
  if (!checkInFormState.guests) {
    checkInFormState.guests = []
  }
  checkInFormState.guests.push({
    name: '',
    idCard: '',
    phone: '',
    isPrimary: false
  })
}

const removeGuest = (index: number) => {
  if (checkInFormState.guests) {
    checkInFormState.guests.splice(index, 1)
  }
}

const handleCheckIn = () => {
  resetCheckInForm()
  checkInModalVisible.value = true
}

const handleCheckOut = async (record: CheckIn) => {
  try {
    const res = await getCheckInById(record.id)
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

const handleCancel = (record: CheckIn) => {
  Modal.confirm({
    title: '确认取消',
    content: `确定要取消房间 ${record.roomNumber} 的入住记录吗？`,
    okText: '确定',
    cancelText: '取消',
    okType: 'danger',
    async onOk() {
      try {
        await cancelCheckIn(record.id)
        message.success('取消成功')
        fetchData()
      } catch (error) {
        console.error('取消失败:', error)
      }
    }
  })
}

const handleViewDetail = async (record: CheckIn) => {
  try {
    const res = await getCheckInById(record.id)
    currentDetail.value = res.data
  } catch (error) {
    console.error('获取入住详情失败:', error)
    currentDetail.value = record
  }
  detailModalVisible.value = true
}

const handleMenuClick = (key: string, record: CheckIn) => {
  switch (key) {
    case 'consumption':
      handleCreateConsumptionOrder(record)
      break
    case 'cancel':
      handleCancel(record)
      break
  }
}

const handleCreateConsumptionOrder = (record: CheckIn) => {
  resetConsumptionForm()
  currentCheckIn.value = record
  consumptionFormState.checkInId = record.id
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

const handleCancelConsumptionOrder = (order: ConsumptionOrder) => {
  Modal.confirm({
    title: '确认取消订单',
    content: `确定要取消消费订单 ${order.orderNo} 吗？取消后将退款 ¥${order.amount}`,
    okText: '确定',
    cancelText: '取消',
    okType: 'danger',
    async onOk() {
      try {
        await cancelConsumptionOrder(order.id!, '用户取消订单')
        message.success('取消订单成功，已退款')
        fetchData()
      } catch (error) {
        console.error('取消订单失败:', error)
      }
    }
  })
}

const getConsumptionStatusColor = (status: string) => {
  const colors: Record<string, string> = {
    '已创建': 'processing',
    '已取消': 'default',
    '已退款': 'success'
  }
  return colors[status] || 'default'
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

const handleSearch = () => {
  console.log('搜索条件:', searchForm)
}

const handleReset = () => {
  searchForm.orderNo = ''
  searchForm.guestName = ''
  searchForm.roomNumber = ''
  searchForm.phone = ''
  searchForm.status = undefined
  searchForm.checkInTimeRange = undefined
}

const fetchData = async () => {
  loading.value = true
  try {
    const [allRes, activeRes, roomRes] = await Promise.all([
      getCheckInList(),
      getActiveCheckInList(),
      getRoomListByStatus('空闲')
    ])
    checkInList.value = allRes.data || []
    activeCheckInList.value = activeRes.data || []
    availableRoomList.value = roomRes.data || []
  } catch (error) {
    console.error('获取数据失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.check-in {
  padding: 0;
}

.search-form {
  margin-bottom: 16px;
  padding: 16px;
  background: #fafafa;
  border-radius: 4px;
}

.guest-list {
  margin-bottom: 16px;
}
</style>
