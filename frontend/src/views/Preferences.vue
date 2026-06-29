<template>
  <div class="preferences-container">
    <nav class="navbar">
      <div class="nav-content">
        <div class="logo">💘 AI婚恋</div>
        <div class="nav-links">
          <router-link to="/home" class="nav-link">首页</router-link>
          <router-link to="/matches" class="nav-link">匹配推荐</router-link>
          <router-link to="/mutual" class="nav-link">双向匹配</router-link>
          <router-link to="/preferences" class="nav-link active">偏好设置</router-link>
          <router-link to="/profile" class="nav-link">个人资料</router-link>
          <button @click="handleLogout" class="logout-btn">退出</button>
        </div>
      </div>
    </nav>
    
    <div class="main-content">
      <div class="page-header">
        <h1>⚙️ 匹配偏好设置</h1>
        <p>设置您的理想伴侣条件，AI将为您精准推荐</p>
      </div>
      
      <div class="preferences-form">
        <div class="form-section">
          <h3>基本偏好</h3>
          
          <div class="form-item">
            <label>偏好性别</label>
            <el-select v-model="preferencesForm.preferredGender" placeholder="选择偏好性别">
              <el-option label="男" value="MALE" />
              <el-option label="女" value="FEMALE" />
              <el-option label="不限" value="" />
            </el-select>
          </div>
          
          <div class="form-row">
            <div class="form-item">
              <label>最小年龄</label>
              <el-input v-model.number="preferencesForm.minAge" type="number" placeholder="最小年龄" />
            </div>
            <div class="form-item">
              <label>最大年龄</label>
              <el-input v-model.number="preferencesForm.maxAge" type="number" placeholder="最大年龄" />
            </div>
          </div>
          
          <div class="form-row">
            <div class="form-item">
              <label>最小身高(cm)</label>
              <el-input v-model.number="preferencesForm.minHeight" type="number" placeholder="最小身高" />
            </div>
            <div class="form-item">
              <label>最大身高(cm)</label>
              <el-input v-model.number="preferencesForm.maxHeight" type="number" placeholder="最大身高" />
            </div>
          </div>
          
          <div class="form-item">
            <label>期望地区</label>
            <el-input v-model="preferencesForm.preferredLocation" placeholder="如：北京市" />
          </div>
          
          <div class="form-item">
            <label>婚姻状况</label>
            <el-select v-model="preferencesForm.preferredRelationshipStatus" placeholder="选择婚姻状况">
              <el-option label="单身" value="SINGLE" />
              <el-option label="已婚" value="MARRIED" />
              <el-option label="离异" value="DIVORCED" />
              <el-option label="丧偶" value="WIDOWED" />
              <el-option label="不限" value="" />
            </el-select>
          </div>
        </div>
        
        <div class="form-section">
          <h3>兴趣偏好</h3>
          <div class="form-item">
            <label>期望兴趣爱好</label>
            <el-input v-model="preferredInterestsInput" placeholder="输入期望的兴趣，用逗号分隔" />
            <p class="hint">如：旅行, 阅读, 运动</p>
          </div>
        </div>
        
        <div class="form-section">
          <h3>生活习惯</h3>
          
          <div class="form-item">
            <label>是否接受吸烟</label>
            <el-radio-group v-model="preferencesForm.smokingAcceptable">
              <el-radio :label="true">是</el-radio>
              <el-radio :label="false">否</el-radio>
              <el-radio :label="null">不限</el-radio>
            </el-radio-group>
          </div>
          
          <div class="form-item">
            <label>是否接受饮酒</label>
            <el-radio-group v-model="preferencesForm.drinkingAcceptable">
              <el-radio :label="true">是</el-radio>
              <el-radio :label="false">否</el-radio>
              <el-radio :label="null">不限</el-radio>
            </el-radio-group>
          </div>
        </div>
        
        <div class="save-section">
          <el-button type="primary" :loading="saving" @click="savePreferences">保存偏好设置</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { matchAPI } from '../utils/api'

const saving = ref(false)

const preferencesForm = reactive({
  preferredGender: '',
  minAge: null,
  maxAge: null,
  minHeight: null,
  maxHeight: null,
  preferredLocation: '',
  preferredRelationshipStatus: '',
  preferredInterests: [],
  smokingAcceptable: null,
  drinkingAcceptable: null
})

const preferredInterestsInput = ref('')

const handleLogout = () => {
  localStorage.removeItem('user')
  window.location.href = '/'
}

const loadPreferences = async () => {
  try {
    const response = await matchAPI.getPreferences()
    if (response.success) {
      const data = response.data
      preferencesForm.preferredGender = data.preferredGender || ''
      preferencesForm.minAge = data.minAge || null
      preferencesForm.maxAge = data.maxAge || null
      preferencesForm.minHeight = data.minHeight || null
      preferencesForm.maxHeight = data.maxHeight || null
      preferencesForm.preferredLocation = data.preferredLocation || ''
      preferencesForm.preferredRelationshipStatus = data.preferredRelationshipStatus || ''
      preferencesForm.preferredInterests = data.preferredInterests || []
      preferencesForm.smokingAcceptable = data.smokingAcceptable
      preferencesForm.drinkingAcceptable = data.drinkingAcceptable
      
      preferredInterestsInput.value = preferencesForm.preferredInterests.join(', ')
    }
  } catch (error) {
    console.error('Load preferences error:', error)
  }
}

const savePreferences = async () => {
  saving.value = true
  try {
    preferencesForm.preferredInterests = preferredInterestsInput.value.split(',').map(s => s.trim()).filter(Boolean)
    
    const response = await matchAPI.updatePreferences(preferencesForm)
    if (response.success) {
      alert('偏好设置保存成功')
      // 重新加载数据确保显示最新
      await loadPreferences()
    } else {
      alert(response.message)
    }
  } catch (error) {
    console.error('Save preferences error:', error)
    alert('保存失败，请重试')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadPreferences()
})
</script>

<style scoped>
.preferences-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.navbar {
  background: white;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  padding: 15px 0;
}

.nav-content {
  max-width: 600px;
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
  max-width: 600px;
  margin: 0 auto;
  padding: 30px;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-header h1 {
  font-size: 28px;
  color: #333;
  margin-bottom: 8px;
}

.page-header p {
  color: #999;
}

.preferences-form {
  background: white;
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
}

.form-section {
  margin-bottom: 30px;
}

.form-section h3 {
  color: #333;
  margin-bottom: 20px;
  font-size: 16px;
  padding-bottom: 10px;
  border-bottom: 1px solid #eee;
}

.form-item {
  margin-bottom: 20px;
}

.form-item label {
  display: block;
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.form-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.hint {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.radio-group {
  display: flex;
  gap: 25px;
}

.radio-option {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.radio-option input {
  width: 18px;
  height: 18px;
}

.save-section {
  text-align: right;
  padding-top: 20px;
  border-top: 1px solid #eee;
}
</style>