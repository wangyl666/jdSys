<template>
  <div class="dashboard">
    <a-row :gutter="[16, 16]">
      <a-col :span="6">
        <a-card>
          <a-statistic title="总房间数" :value="totalRooms" :value-style="{ color: '#1890ff' }">
            <template #prefix>
              <home-outlined />
            </template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card>
          <a-statistic title="空闲房间" :value="availableRooms" :value-style="{ color: '#52c41a' }">
            <template #prefix>
              <check-circle-outlined />
            </template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card>
          <a-statistic title="入住房间" :value="occupiedRooms" :value-style="{ color: '#faad14' }">
            <template #prefix>
              <user-outlined />
            </template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card>
          <a-statistic title="当前入住记录" :value="activeCheckIns" :value-style="{ color: '#722ed1' }">
            <template #prefix>
              <file-text-outlined />
            </template>
          </a-statistic>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="[16, 16]" style="margin-top: 16px">
      <a-col :span="12">
        <a-card title="房间状态分布">
          <div class="room-status">
            <div v-for="item in roomStatusList" :key="item.status" class="status-item">
              <div class="status-box" :style="{ background: item.color }">
                <span class="status-count">{{ item.count }}</span>
              </div>
              <span class="status-label">{{ item.status }}</span>
            </div>
          </div>
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="快捷操作">
          <a-space direction="vertical" :size="16" style="width: 100%">
            <a-button type="primary" size="large" block @click="goTo('/check-in')">
              <login-outlined style="margin-right: 8px" />
              入住登记
            </a-button>
            <a-button type="default" size="large" block @click="goTo('/rooms')">
              <home-outlined style="margin-right: 8px" />
              房间管理
            </a-button>
            <a-button type="default" size="large" block @click="goTo('/room-types')">
              <profile-outlined style="margin-right: 8px" />
              房型管理
            </a-button>
          </a-space>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="[16, 16]" style="margin-top: 16px">
      <a-col :span="24">
        <a-card title="当前入住列表">
          <a-table :columns="columns" :data-source="activeCheckInList" :loading="loading" :pagination="false" row-key="id">
            <template #bodyCell="{ column, record }">
              <template v-if="column.key === 'action'">
                <a-space>
                  <a-button type="link" size="small" @click="handleCheckOut(record)">退房</a-button>
                  <a-button type="link" size="small" @click="handleViewDetail(record)">详情</a-button>
                </a-space>
              </template>
              <template v-else-if="column.key === 'status'">
                <a-tag color="processing">{{ record.status }}</a-tag>
              </template>
              <template v-else-if="column.key === 'checkInTime'">
                {{ formatTime(record.checkInTime) }}
              </template>
              <template v-else-if="column.key === 'roomPrice'">
                ¥{{ record.roomPrice }}/天
              </template>
            </template>
          </a-table>
          <a-empty v-if="activeCheckInList.length === 0 && !loading" description="暂无入住记录" />
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { message, Modal } from 'ant-design-vue'
import {
  HomeOutlined,
  CheckCircleOutlined,
  UserOutlined,
  FileTextOutlined,
  LoginOutlined,
  ProfileOutlined
} from '@ant-design/icons-vue'
import type { ColumnsType } from 'ant-design-vue/es/table'
import { getRoomList } from '@/api/room'
import { getActiveCheckInList, checkOut } from '@/api/check-in'
import type { Room } from '@/types/room'
import type { CheckIn } from '@/types/check-in'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const roomList = ref<Room[]>([])
const activeCheckInList = ref<CheckIn[]>([])

const totalRooms = computed(() => roomList.value.length)
const availableRooms = computed(() => roomList.value.filter(r => r.status === '空闲').length)
const occupiedRooms = computed(() => roomList.value.filter(r => r.status === '入住').length)
const activeCheckIns = computed(() => activeCheckInList.value.length)

const roomStatusList = computed(() => [
  { status: '空闲', count: availableRooms.value, color: '#52c41a' },
  { status: '入住', count: occupiedRooms.value, color: '#faad14' },
  { status: '维护', count: roomList.value.filter(r => r.status === '维护').length, color: '#ff4d4f' }
])

const columns: ColumnsType<CheckIn> = [
  { title: '订单号', dataIndex: 'orderNo', key: 'orderNo', width: 180 },
  { title: '房间号', dataIndex: 'roomNumber', key: 'roomNumber', width: 100 },
  { title: '房型', dataIndex: 'roomTypeName', key: 'roomTypeName', width: 120 },
  { title: '客人姓名', dataIndex: 'guestName', key: 'guestName', width: 100 },
  { title: '联系电话', dataIndex: 'phone', key: 'phone', width: 120 },
  { title: '入住时间', key: 'checkInTime', width: 180 },
  { title: '房价', key: 'roomPrice', width: 100 },
  { title: '状态', key: 'status', width: 80 },
  { title: '操作', key: 'action', width: 150 }
]

const goTo = (path: string) => {
  router.push(path)
}

const formatTime = (time: string) => {
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const handleCheckOut = (record: CheckIn) => {
  Modal.confirm({
    title: '确认退房',
    content: `确定要对房间 ${record.roomNumber} 的客人 ${record.guestName} 办理退房吗？`,
    okText: '确定',
    cancelText: '取消',
    async onOk() {
      try {
        const res = await checkOut(record.id)
        message.success(`退房成功，总金额: ¥${res.data.totalAmount}`)
        fetchData()
      } catch (error) {
        console.error('退房失败:', error)
      }
    }
  })
}

const handleViewDetail = (record: CheckIn) => {
  Modal.info({
    title: '入住详情',
    content: `
      订单号: ${record.orderNo}\n
      房间号: ${record.roomNumber}\n
      房型: ${record.roomTypeName}\n
      客人姓名: ${record.guestName}\n
      身份证: ${record.idCard || '未填写'}\n
      联系电话: ${record.phone || '未填写'}\n
      入住时间: ${formatTime(record.checkInTime)}\n
      房价: ¥${record.roomPrice}/天\n
      押金: ¥${record.deposit || 0}\n
      状态: ${record.status}\n
      备注: ${record.remark || '无'}
    `,
    okText: '关闭'
  })
}

const fetchData = async () => {
  loading.value = true
  try {
    const [roomRes, checkInRes] = await Promise.all([
      getRoomList(),
      getActiveCheckInList()
    ])
    roomList.value = roomRes.data || []
    activeCheckInList.value = checkInRes.data || []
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
.dashboard {
  padding: 0;
}

.room-status {
  display: flex;
  justify-content: space-around;
  align-items: center;
  padding: 20px 0;
}

.status-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.status-box {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.status-count {
  font-size: 28px;
  font-weight: bold;
  color: #fff;
}

.status-label {
  font-size: 14px;
  color: #666;
}
</style>
