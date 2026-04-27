<template>
  <div class="rooms">
    <a-card>
      <template #title>
        <span>房间列表</span>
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

      <a-table :columns="columns" :data-source="filteredRoomList" :loading="loading" row-key="id" :pagination="{ pageSize: 10 }">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleEdit(record)">编辑</a-button>
              <a-button
                type="link"
                size="small"
                danger
                :disabled="record.status === '入住'"
                @click="handleDelete(record)"
              >
                删除
              </a-button>
            </a-space>
          </template>
          <template v-else-if="column.key === 'price'">
            ¥{{ record.price }}
          </template>
          <template v-else-if="column.key === 'status'">
            <a-tag :color="getStatusColor(record.status)">
              {{ record.status }}
            </a-tag>
          </template>
        </template>
      </a-table>
    </a-card>

    <a-modal
      v-model:open="modalVisible"
      :title="isEdit ? '编辑房间' : '新增房间'"
      :ok-text="isEdit ? '保存' : '创建'"
      :confirm-loading="modalLoading"
      @ok="handleSubmit"
      @cancel="handleCancel"
    >
      <a-form
        ref="formRef"
        :model="formState"
        :rules="rules"
        layout="vertical"
        label-col="{ span: 6 }"
        wrapper-col="{ span: 18 }"
      >
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="房间号" name="roomNumber">
              <a-input v-model:value="formState.roomNumber" placeholder="如: 101, 202" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="楼层" name="floor">
              <a-input v-model:value="formState.floor" placeholder="如: 1楼, 2楼" />
            </a-form-item>
          </a-col>
        </a-row>
        <a-form-item label="所属房型" name="roomTypeId">
          <a-select v-model:value="formState.roomTypeId" placeholder="请选择房型" style="width: 100%" @change="handleRoomTypeChange">
            <a-select-option v-for="item in roomTypeList" :key="item.id" :value="item.id">
              {{ item.name }} (¥{{ item.price }}/天)
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="房间价格(元/天)" name="price">
          <a-input-number v-model:value="formState.price" :min="0" :precision="2" placeholder="请输入价格" style="width: 100%" />
        </a-form-item>
        <a-form-item label="房间状态" name="status">
          <a-select v-model:value="formState.status" placeholder="请选择状态" style="width: 100%">
            <a-select-option value="空闲">空闲</a-select-option>
            <a-select-option value="维护">维护</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="备注" name="remark">
          <a-textarea v-model:value="formState.remark" placeholder="请输入备注信息" :rows="2" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { message, Modal } from 'ant-design-vue'
import { PlusOutlined } from '@ant-design/icons-vue'
import type { FormInstance } from 'ant-design-vue'
import type { ColumnsType } from 'ant-design-vue/es/table'
import { getRoomList, addRoom, updateRoom, deleteRoom } from '@/api/room'
import { getRoomTypeList } from '@/api/room-type'
import type { Room, RoomForm } from '@/types/room'
import type { RoomType } from '@/types/room-type'

const loading = ref(false)
const modalVisible = ref(false)
const modalLoading = ref(false)
const isEdit = ref(false)
const editId = ref<number | null>(null)
const statusFilter = ref('')

const formRef = ref<FormInstance>()
const roomList = ref<Room[]>([])
const roomTypeList = ref<RoomType[]>([])

const filteredRoomList = computed(() => {
  if (!statusFilter.value) {
    return roomList.value
  }
  return roomList.value.filter(r => r.status === statusFilter.value)
})

const formState = reactive<RoomForm & Partial<Room>>({
  roomNumber: '',
  floor: '',
  roomTypeId: undefined,
  price: 0,
  status: '空闲',
  remark: ''
})

const rules = {
  roomNumber: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
  roomTypeId: [{ required: true, message: '请选择房型', trigger: 'change' }]
}

const columns: ColumnsType<Room> = [
  { title: '房间号', dataIndex: 'roomNumber', key: 'roomNumber', width: 100 },
  { title: '楼层', dataIndex: 'floor', key: 'floor', width: 100 },
  { title: '房型', dataIndex: 'roomTypeName', key: 'roomTypeName', width: 120 },
  { title: '价格', key: 'price', width: 100 },
  { title: '状态', key: 'status', width: 100 },
  { title: '备注', dataIndex: 'remark', key: 'remark', ellipsis: true },
  { title: '操作', key: 'action', width: 160 }
]

const getStatusColor = (status: string) => {
  const colors: Record<string, string> = {
    '空闲': 'green',
    '入住': 'orange',
    '维护': 'red'
  }
  return colors[status] || 'default'
}

const resetForm = () => {
  formState.roomNumber = ''
  formState.floor = ''
  formState.roomTypeId = undefined
  formState.price = 0
  formState.status = '空闲'
  formState.remark = ''
  isEdit.value = false
  editId.value = null
}

const handleFilterChange = () => {
}

const handleRoomTypeChange = (value: number) => {
  const roomType = roomTypeList.value.find(rt => rt.id === value)
  if (roomType && !isEdit.value) {
    formState.price = roomType.price
  }
}

const handleAdd = () => {
  resetForm()
  modalVisible.value = true
}

const handleEdit = (record: Room) => {
  isEdit.value = true
  editId.value = record.id
  formState.roomNumber = record.roomNumber
  formState.floor = record.floor || ''
  formState.roomTypeId = record.roomTypeId
  formState.price = record.price
  formState.status = record.status
  formState.remark = record.remark || ''
  modalVisible.value = true
}

const handleDelete = (record: Room) => {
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
        fetchRoomList()
      } catch (error) {
        console.error('删除失败:', error)
      }
    }
  })
}

const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
    modalLoading.value = true

    const roomType = roomTypeList.value.find(rt => rt.id === formState.roomTypeId)
    const formData = {
      ...formState,
      roomTypeName: roomType?.name || ''
    }

    if (isEdit.value && editId.value) {
      await updateRoom({ ...formData, id: editId.value } as any)
      message.success('更新成功')
    } else {
      await addRoom(formData as RoomForm)
      message.success('创建成功')
    }

    modalVisible.value = false
    fetchRoomList()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    modalLoading.value = false
  }
}

const handleCancel = () => {
  modalVisible.value = false
  resetForm()
}

const fetchRoomList = async () => {
  loading.value = true
  try {
    const res = await getRoomList()
    roomList.value = res.data || []
  } catch (error) {
    console.error('获取房间列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchRoomTypeList = async () => {
  try {
    const res = await getRoomTypeList()
    roomTypeList.value = res.data || []
  } catch (error) {
    console.error('获取房型列表失败:', error)
  }
}

onMounted(() => {
  fetchRoomList()
  fetchRoomTypeList()
})
</script>

<style scoped>
.rooms {
  padding: 0;
}
</style>
