<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>基本信息</span>
          </template>
          <el-form :model="profileForm" label-width="80px">
            <el-form-item label="头像">
              <el-avatar :size="80" :src="profileForm.avatar">
                <el-icon size="40"><User /></el-icon>
              </el-avatar>
              <el-upload
                action="/api/upload/single"
                :headers="uploadHeaders"
                :show-file-list="false"
                :on-success="handleAvatarSuccess"
              >
                <el-button type="primary" text size="small">更换头像</el-button>
              </el-upload>
            </el-form-item>
            <el-form-item label="真实姓名">
              <el-input v-model="profileForm.realName" placeholder="请输入真实姓名" />
            </el-form-item>
            <el-form-item label="性别">
              <el-select v-model="profileForm.gender" placeholder="请选择">
                <el-option label="保密" :value="0" />
                <el-option label="男" :value="1" />
                <el-option label="女" :value="2" />
              </el-select>
            </el-form-item>
            <el-form-item label="毕业年份">
              <el-input-number v-model="profileForm.graduateYear" :min="1950" :max="2030" />
            </el-form-item>
            <el-form-item label="专业">
              <el-input v-model="profileForm.major" placeholder="请输入专业" />
            </el-form-item>
            <el-form-item label="院系">
              <el-input v-model="profileForm.department" placeholder="请输入院系" />
            </el-form-item>
            <el-form-item label="当前城市">
              <el-input v-model="profileForm.currentCity" placeholder="请输入当前城市" />
            </el-form-item>
            <el-form-item label="公司">
              <el-input v-model="profileForm.company" placeholder="请输入公司名称" />
            </el-form-item>
            <el-form-item label="职位">
              <el-input v-model="profileForm.position" placeholder="请输入职位" />
            </el-form-item>
            <el-form-item label="个人简介">
              <el-input v-model="profileForm.bio" type="textarea" :rows="3" placeholder="介绍一下自己吧" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveProfile">保存</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>隐私设置</span>
          </template>
          <el-form :model="privacyForm" label-width="150px">
            <el-form-item label="显示真实姓名">
              <el-switch v-model="privacyForm.showRealName" :active-value="1" :inactive-value="0" />
            </el-form-item>
            <el-form-item label="显示手机号">
              <el-switch v-model="privacyForm.showPhone" :active-value="1" :inactive-value="0" />
            </el-form-item>
            <el-form-item label="显示邮箱">
              <el-switch v-model="privacyForm.showEmail" :active-value="1" :inactive-value="0" />
            </el-form-item>
            <el-form-item label="显示公司和职位">
              <el-switch v-model="privacyForm.showCompany" :active-value="1" :inactive-value="0" />
            </el-form-item>
            <el-form-item label="允许位置搜索">
              <el-switch v-model="privacyForm.allowLocationSearch" :active-value="1" :inactive-value="0" />
            </el-form-item>
            <el-form-item label="允许私信">
              <el-switch v-model="privacyForm.allowPrivateMessage" :active-value="1" :inactive-value="0" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSavePrivacy">保存设置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getMyProfile, updateProfile, getMyPrivacy, updatePrivacy } from '@/api/user'

const userStore = useUserStore()

const profileForm = reactive({
  realName: '',
  avatar: '',
  gender: 0,
  graduateYear: null,
  major: '',
  department: '',
  studentId: '',
  currentCity: '',
  company: '',
  position: '',
  bio: ''
})

const privacyForm = reactive({
  showRealName: 1,
  showPhone: 0,
  showEmail: 0,
  showCompany: 1,
  allowLocationSearch: 1,
  allowPrivateMessage: 1
})

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

const fetchProfile = async () => {
  try {
    const res = await getMyProfile()
    if (res.data) {
      Object.assign(profileForm, res.data)
    }
  } catch (error) {
    console.error('获取用户资料失败:', error)
  }
}

const fetchPrivacy = async () => {
  try {
    const res = await getMyPrivacy()
    if (res.data) {
      Object.assign(privacyForm, res.data)
    }
  } catch (error) {
    console.error('获取隐私设置失败:', error)
  }
}

const handleAvatarSuccess = (response) => {
  if (response.code === 200) {
    profileForm.avatar = response.data
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error('上传失败')
  }
}

const handleSaveProfile = async () => {
  try {
    await updateProfile(profileForm)
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('保存失败:', error)
  }
}

const handleSavePrivacy = async () => {
  try {
    await updatePrivacy(privacyForm)
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('保存失败:', error)
  }
}

onMounted(() => {
  fetchProfile()
  fetchPrivacy()
})
</script>

<style lang="scss" scoped>
.profile-container {
}
</style>
