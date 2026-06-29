<template>
  <div class="profile-container">
    <nav class="navbar">
      <div class="nav-content">
        <div class="logo">💘 AI婚恋</div>
        <div class="nav-links">
          <router-link to="/home" class="nav-link">首页</router-link>
          <router-link to="/matches" class="nav-link">匹配推荐</router-link>
          <router-link to="/mutual" class="nav-link">双向匹配</router-link>
          <router-link to="/preferences" class="nav-link">偏好设置</router-link>
          <router-link to="/profile" class="nav-link active">个人资料</router-link>
          <button @click="handleLogout" class="logout-btn">退出</button>
        </div>
      </div>
    </nav>
    
    <div class="main-content">
      <div class="profile-card">
        <div class="profile-header">
          <div class="avatar-section">
            <div class="avatar">👤</div>
            <h2>{{ user?.username }}</h2>
            <p>{{ user?.email }}</p>
          </div>
          <button @click="editMode = !editMode" class="edit-btn">
            {{ editMode ? '取消' : '编辑资料' }}
          </button>
        </div>
        
        <div class="profile-info">
          <div class="info-section">
            <h3>基本信息</h3>
            <div class="info-grid">
              <div class="info-item">
                <label>性别</label>
                <span v-if="!editMode">{{ genderText }}</span>
                <el-select v-else v-model="profileForm.gender" size="small" class="edit-input">
                  <el-option label="男" value="MALE" />
                  <el-option label="女" value="FEMALE" />
                  <el-option label="其他" value="OTHER" />
                </el-select>
              </div>
              <div class="info-item">
                <label>年龄</label>
                <span v-if="!editMode">{{ user?.age }}</span>
                <el-input v-else v-model.number="profileForm.age" type="number" size="small" class="edit-input" />
              </div>
              <div class="info-item">
                <label>身高</label>
                <span v-if="!editMode">{{ profile?.height || '-' }} cm</span>
                <el-input v-else v-model.number="profileForm.height" type="number" size="small" class="edit-input" />
              </div>
              <div class="info-item">
                <label>体重</label>
                <span v-if="!editMode">{{ profile?.weight || '-' }} kg</span>
                <el-input v-else v-model.number="profileForm.weight" type="number" size="small" class="edit-input" />
              </div>
              <div class="info-item">
                <label>职业</label>
                <span v-if="!editMode">{{ profile?.occupation || '-' }}</span>
                <el-input v-else v-model="profileForm.occupation" size="small" class="edit-input" />
              </div>
              <div class="info-item">
                <label>学历</label>
                <span v-if="!editMode">{{ profile?.education || '-' }}</span>
                <el-input v-else v-model="profileForm.education" size="small" class="edit-input" />
              </div>
              <div class="info-item">
                <label>地区</label>
                <span v-if="!editMode">{{ profile?.location || '-' }}</span>
                <el-input v-else v-model="profileForm.location" size="small" class="edit-input" />
              </div>
              <div class="info-item">
                <label>婚姻状况</label>
                <span v-if="!editMode">{{ relationshipStatusText }}</span>
                <el-select v-else v-model="profileForm.relationshipStatus" size="small" class="edit-input">
                  <el-option label="单身" value="SINGLE" />
                  <el-option label="已婚" value="MARRIED" />
                  <el-option label="离异" value="DIVORCED" />
                  <el-option label="丧偶" value="WIDOWED" />
                </el-select>
              </div>
            </div>
          </div>
          
          <div class="info-section">
            <h3>个人简介</h3>
            <div v-if="!editMode" class="bio-text">{{ profile?.bio || '暂无简介' }}</div>
            <el-textarea v-else v-model="profileForm.bio" rows="4" class="edit-textarea" placeholder="介绍一下自己..." />
          </div>
          
          <div class="info-section">
            <h3>兴趣爱好</h3>
            <div class="hobbies-section">
              <div v-if="!editMode" class="tags">
                <span v-for="(interest, index) in profile?.interests" :key="'interest-' + index" class="tag">
                  {{ interest }}
                </span>
              </div>
              <div v-else>
                <el-input v-model="interestsInput" placeholder="输入兴趣，用逗号分隔" size="small" class="edit-input" />
              </div>
            </div>
            <div class="hobbies-section">
              <div v-if="!editMode" class="tags">
                <span v-for="(hobby, index) in profile?.hobbies" :key="'hobby-' + index" class="tag secondary">
                  {{ hobby }}
                </span>
              </div>
              <div v-else>
                <el-input v-model="hobbiesInput" placeholder="输入爱好，用逗号分隔" size="small" class="edit-input" />
              </div>
            </div>
          </div>
          
          <div class="info-section">
            <h3>生活习惯</h3>
            <div class="lifestyle-section">
              <div class="lifestyle-item">
                <label>吸烟</label>
                <span v-if="!editMode">{{ profile?.smoking ? '是' : '否' }}</span>
                <el-switch v-else v-model="profileForm.smoking" />
              </div>
              <div class="lifestyle-item">
                <label>饮酒</label>
                <span v-if="!editMode">{{ profile?.drinking ? '是' : '否' }}</span>
                <el-switch v-else v-model="profileForm.drinking" />
              </div>
            </div>
          </div>
        </div>
        
        <div v-if="editMode" class="save-section">
          <el-button type="primary" @click="saveProfile">保存修改</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { userAPI } from '../utils/api'

const user = ref(null)
const profile = ref(null)
const editMode = ref(false)
const saving = ref(false)

const profileForm = reactive({
  gender: '',
  age: null,
  height: null,
  weight: null,
  occupation: '',
  education: '',
  location: '',
  relationshipStatus: '',
  bio: '',
  interests: [],
  hobbies: [],
  smoking: false,
  drinking: false
})

const interestsInput = ref('')
const hobbiesInput = ref('')

const genderText = computed(() => {
  const map = { MALE: '男', FEMALE: '女', OTHER: '其他' }
  return map[user.value?.gender] || '-'
})

const relationshipStatusText = computed(() => {
  const map = { SINGLE: '单身', MARRIED: '已婚', DIVORCED: '离异', WIDOWED: '丧偶' }
  return map[profile.value?.relationshipStatus] || '-'
})

const handleLogout = () => {
  localStorage.removeItem('user')
  window.location.href = '/'
}

const loadProfile = async () => {
  try {
    const storedUser = localStorage.getItem('user')
    if (storedUser) {
      user.value = JSON.parse(storedUser)
    }
    
    const response = await userAPI.getMyProfile()
    if (response.success) {
      profile.value = response.data
      populateForm()
    }
  } catch (error) {
    console.error('Load profile error:', error)
  }
}

const populateForm = () => {
  profileForm.gender = user.value?.gender || ''
  profileForm.age = user.value?.age || null
  profileForm.height = profile.value?.height || null
  profileForm.weight = profile.value?.weight || null
  profileForm.occupation = profile.value?.occupation || ''
  profileForm.education = profile.value?.education || ''
  profileForm.location = profile.value?.location || ''
  profileForm.relationshipStatus = profile.value?.relationshipStatus || ''
  profileForm.bio = profile.value?.bio || ''
  profileForm.interests = profile.value?.interests || []
  profileForm.hobbies = profile.value?.hobbies || []
  profileForm.smoking = profile.value?.smoking || false
  profileForm.drinking = profile.value?.drinking || false
  
  interestsInput.value = profileForm.interests.join(', ')
  hobbiesInput.value = profileForm.hobbies.join(', ')
}

watch(editMode, (newVal) => {
  if (newVal) {
    populateForm()
  }
})

const saveProfile = async () => {
  saving.value = true
  try {
    const interests = interestsInput.value.split(',').map(s => s.trim()).filter(Boolean)
    const hobbies = hobbiesInput.value.split(',').map(s => s.trim()).filter(Boolean)
    
    // 只发送后端需要的字段
    const updateData = {
      bio: profileForm.bio,
      occupation: profileForm.occupation,
      education: profileForm.education,
      location: profileForm.location,
      height: profileForm.height,
      weight: profileForm.weight,
      relationshipStatus: profileForm.relationshipStatus,
      interests: interests,
      hobbies: hobbies,
      smoking: profileForm.smoking,
      drinking: profileForm.drinking
    }
    
    const response = await userAPI.updateProfile(updateData)
    if (response.success) {
      alert('资料更新成功')
      profile.value = response.data
      
      editMode.value = false
      // 重新加载数据确保显示最新
      await loadProfile()
    } else {
      alert(response.message)
    }
  } catch (error) {
    console.error('Save profile error:', error)
    alert('保存失败，请重试')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.navbar {
  background: white;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  padding: 15px 0;
}

.nav-content {
  max-width: 800px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 30px;
}

.logo {
  font-size: 24px;
  font-weight: bold;
}

.nav-links {
  display: flex;
  gap: 15px;
  align-items: center;
}

.nav-link {
  text-decoration: none;
  color: #666;
  padding: 6px 12px;
  border-radius: 15px;
  font-size: 14px;
  transition: all 0.3s;
}

.nav-link:hover, .nav-link.active {
  background: #667eea;
  color: white;
}

.logout-btn {
  background: #ff6b6b;
  color: white;
  border: none;
  padding: 6px 15px;
  border-radius: 15px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.logout-btn:hover {
  background: #ff5252;
}

.main-content {
  max-width: 800px;
  margin: 0 auto;
  padding: 30px;
}

.profile-card {
  background: white;
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
}

.profile-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
  margin-bottom: 25px;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar {
  font-size: 56px;
}

.avatar-section h2 {
  font-size: 24px;
  color: #333;
}

.avatar-section p {
  color: #999;
  font-size: 14px;
}

.edit-btn {
  background: #667eea;
  color: white;
  border: none;
  padding: 10px 25px;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.edit-btn:hover {
  background: #5a6fd6;
}

.profile-info {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.info-section h3 {
  color: #333;
  margin-bottom: 15px;
  font-size: 16px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.info-item label {
  font-size: 13px;
  color: #999;
}

.info-item span {
  font-size: 15px;
  color: #333;
}

.edit-input {
  width: 100%;
}

.edit-textarea {
  width: 100%;
}

.bio-text {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 10px;
  color: #666;
  line-height: 1.6;
}

.hobbies-section {
  margin-bottom: 15px;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.tag {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 6px 15px;
  border-radius: 20px;
  font-size: 13px;
}

.tag.secondary {
  background: #e0e0e0;
  color: #666;
}

.lifestyle-section {
  display: flex;
  gap: 40px;
}

.lifestyle-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.lifestyle-item label {
  font-size: 14px;
  color: #666;
}

.save-section {
  margin-top: 25px;
  padding-top: 20px;
  border-top: 1px solid #eee;
  text-align: right;
}
</style>