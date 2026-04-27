<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h1>酒店管理系统</h1>
        <p>Hotel Management System</p>
      </div>
      <a-form
        ref="formRef"
        :model="formState"
        :rules="rules"
        layout="vertical"
        @finish="handleLogin"
      >
        <a-form-item label="用户名" name="username">
          <a-input
            v-model:value="formState.username"
            placeholder="请输入用户名"
            size="large"
          >
            <template #prefix>
              <user-outlined />
            </template>
          </a-input>
        </a-form-item>
        <a-form-item label="密码" name="password">
          <a-input-password
            v-model:value="formState.password"
            placeholder="请输入密码"
            size="large"
            @pressEnter="handleLogin"
          >
            <template #prefix>
              <lock-outlined />
            </template>
          </a-input-password>
        </a-form-item>
        <a-form-item>
          <a-button
            type="primary"
            html-type="submit"
            size="large"
            :loading="loading"
            block
          >
            登 录
          </a-button>
        </a-form-item>
        <a-form-item>
          <div class="login-tips">
            <span>默认账号: admin / admin123</span>
          </div>
        </a-form-item>
      </a-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import type { FormInstance } from 'ant-design-vue'
import { message } from 'ant-design-vue'
import { UserOutlined, LockOutlined } from '@ant-design/icons-vue'
import { login } from '@/api/auth'
import { useUserStore } from '@/store/user'
import type { LoginParams } from '@/types/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

const formState = reactive<LoginParams>({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  console.log('[登录页面] 开始登录流程')
  
  try {
    console.log('[登录页面] 验证表单...')
    await formRef.value?.validate()
    
    loading.value = true
    console.log('[登录页面] 调用登录API...')
    
    const res = await login(formState)
    console.log('[登录页面] API返回结果:', res)
    
    if (res && res.code === 200) {
      console.log('[登录页面] 登录成功，保存token:', res.data?.token)
      console.log('[登录页面] 用户信息:', res.data?.user)
      
      userStore.setToken(res.data.token)
      userStore.setUserInfo(res.data.user)
      
      console.log('[登录页面] localStorage中的token:', localStorage.getItem('token'))
      
      message.success('登录成功')
      
      const redirect = (route.query.redirect as string) || '/dashboard'
      console.log('[登录页面] 准备跳转到:', redirect)
      
      await router.push(redirect)
      console.log('[登录页面] 路由跳转完成')
    }
  } catch (error) {
    console.error('[登录页面] 登录失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  width: 400px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 12px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header h1 {
  margin: 0 0 10px 0;
  font-size: 28px;
  color: #1890ff;
}

.login-header p {
  margin: 0;
  color: #999;
  font-size: 14px;
}

.login-tips {
  text-align: center;
  color: #999;
  font-size: 12px;
}
</style>
