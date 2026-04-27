<template>
  <div class="room-types">
    <a-card>
      <template #title>
        <span>房型列表</span>
      </template>
      <template #extra>
        <a-button type="primary" @click="handleAdd">
          <plus-outlined />
          新增房型
        </a-button>
      </template>

      <a-table :columns="columns" :data-source="roomTypeList" :loading="loading" row-key="id" :pagination="{ pageSize: 10 }">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleEdit(record)">编辑</a-button>
              <a-button type="link" size="small" danger @click="handleDelete(record)">删除</a-button>
            </a-space>
          </template>
          <template v-else-if="column.key === 'price'">
            ¥{{ record.price }}
          </template>
          <template v-else-if="column.key === 'availableRooms'">
            <a-tag :color="record.availableRooms > 0 ? 'green' : 'red'">
              {{ record.availableRooms }}/{{ record.totalRooms }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'status'">
            <a-switch :checked="record.status === 1" :disabled="true" />
          </template>
        </template>
      </a-table>
    </a-card>

    <a-modal
      v-model:open="modalVisible"
      :title="isEdit ? '编辑房型' : '新增房型'"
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
        <a-form-item label="房型名称" name="name">
          <a-input v-model:value="formState.name" placeholder="请输入房型名称" />
        </a-form-item>
        <a-form-item label="房型描述" name="description">
          <a-textarea v-model:value="formState.description" placeholder="请输入房型描述" :rows="3" />
        </a-form-item>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="价格(元/天)" name="price">
              <a-input-number v-model:value="formState.price" :min="0" :precision="2" placeholder="请输入价格" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="床位数" name="bedCount">
              <a-input-number v-model:value="formState.bedCount" :min="1" placeholder="请输入床位数" style="width: 100%" />
            </a-form-item>
          </a-col>
        </a-row>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="最大入住人数" name="maxGuests">
              <a-input-number v-model:value="formState.maxGuests" :min="1" placeholder="请输入最大入住人数" style="width: 100%" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="房间总数" name="totalRooms">
              <a-input-number v-model:value="formState.totalRooms" :min="0" placeholder="请输入房间总数" style="width: 100%" />
            </a-form-item>
          </a-col>
        </a-row>
        <a-form-item label="设施描述" name="facilities">
          <a-textarea v-model:value="formState.facilities" placeholder="请输入设施描述" :rows="2" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { message, Modal } from 'ant-design-vue'
import { PlusOutlined } from '@ant-design/icons-vue'
import type { FormInstance } from 'ant-design-vue'
import type { ColumnsType } from 'ant-design-vue/es/table'
import { getRoomTypeList, addRoomType, updateRoomType, deleteRoomType } from '@/api/room-type'
import type { RoomType, RoomTypeForm } from '@/types/room-type'

const loading = ref(false)
const modalVisible = ref(false)
const modalLoading = ref(false)
const isEdit = ref(false)
const editId = ref<number | null>(null)

const formRef = ref<FormInstance>()
const roomTypeList = ref<RoomType[]>([])

const formState = reactive<RoomTypeForm & Partial<RoomType>>({
  name: '',
  description: '',
  price: 0,
  bedCount: 1,
  maxGuests: 2,
  totalRooms: 0,
  facilities: ''
})

const rules = {
  name: [{ required: true, message: '请输入房型名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

const columns: ColumnsType<RoomType> = [
  { title: '房型名称', dataIndex: 'name', key: 'name', width: 150 },
  { title: '描述', dataIndex: 'description', key: 'description', ellipsis: true },
  { title: '价格', key: 'price', width: 100 },
  { title: '床位数', dataIndex: 'bedCount', key: 'bedCount', width: 80 },
  { title: '最大人数', dataIndex: 'maxGuests', key: 'maxGuests', width: 100 },
  { title: '可用/总数', key: 'availableRooms', width: 120 },
  { title: '设施', dataIndex: 'facilities', key: 'facilities', ellipsis: true },
  { title: '状态', key: 'status', width: 80 },
  { title: '操作', key: 'action', width: 140 }
]

const resetForm = () => {
  formState.name = ''
  formState.description = ''
  formState.price = 0
  formState.bedCount = 1
  formState.maxGuests = 2
  formState.totalRooms = 0
  formState.facilities = ''
  isEdit.value = false
  editId.value = null
}

const handleAdd = () => {
  resetForm()
  modalVisible.value = true
}

const handleEdit = (record: RoomType) => {
  isEdit.value = true
  editId.value = record.id
  formState.name = record.name
  formState.description = record.description || ''
  formState.price = record.price
  formState.bedCount = record.bedCount
  formState.maxGuests = record.maxGuests
  formState.totalRooms = record.totalRooms
  formState.facilities = record.facilities || ''
  modalVisible.value = true
}

const handleDelete = (record: RoomType) => {
  Modal.confirm({
    title: '确认删除',
    content: `确定要删除房型「${record.name}」吗？`,
    okText: '确定',
    cancelText: '取消',
    okType: 'danger',
    async onOk() {
      try {
        await deleteRoomType(record.id)
        message.success('删除成功')
        fetchData()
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

    if (isEdit.value && editId.value) {
      await updateRoomType({ ...formState, id: editId.value } as any)
      message.success('更新成功')
    } else {
      await addRoomType(formState as RoomTypeForm)
      message.success('创建成功')
    }

    modalVisible.value = false
    fetchData()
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

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getRoomTypeList()
    roomTypeList.value = res.data || []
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
.room-types {
  padding: 0;
}
</style>
