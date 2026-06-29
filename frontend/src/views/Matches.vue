<template>
  <div class="matches-container">
    <nav class="navbar">
      <div class="nav-content">
        <div class="logo">💘 AI婚恋</div>
        <div class="nav-links">
          <router-link to="/home" class="nav-link">首页</router-link>
          <router-link to="/matches" class="nav-link active">匹配推荐</router-link>
          <router-link to="/mutual" class="nav-link">双向匹配</router-link>
          <router-link to="/preferences" class="nav-link">偏好设置</router-link>
          <router-link to="/profile" class="nav-link">个人资料</router-link>
          <button @click="handleLogout" class="logout-btn">退出</button>
        </div>
      </div>
    </nav>
    
    <div class="main-content">
      <div class="page-header">
        <h1>💝 智能匹配推荐</h1>
        <p>AI根据您的偏好为您推荐潜在匹配对象</p>
      </div>
      
      <div v-if="loading" class="loading-section">
        <el-loading :text="'正在寻找匹配...'" />
      </div>
      
      <div v-else-if="candidates.length === 0" class="empty-section">
        <div class="empty-icon">🔍</div>
        <h3>暂无匹配候选人</h3>
        <p>请完善您的个人资料和偏好设置，以便我们为您推荐更多匹配</p>
        <router-link to="/preferences" class="empty-btn">去设置偏好</router-link>
      </div>
      
      <div v-else class="candidates-list">
        <div v-for="candidate in candidates" :key="candidate.user.id" class="candidate-card">
          <div class="card-header">
            <div class="user-info">
              <div class="avatar">👤</div>
              <div class="info">
                <h3>{{ candidate.user.username }}</h3>
                <p>{{ candidate.user.gender === 'MALE' ? '男' : candidate.user.gender === 'FEMALE' ? '女' : '其他' }} · {{ candidate.user.age }}岁</p>
              </div>
            </div>
            <div class="compatibility">
              <div class="score-circle" :style="{ background: getScoreColor(candidate.compatibilityScore) }">
                {{ Math.round(candidate.compatibilityScore * 100) }}%
              </div>
              <span class="score-label">匹配度</span>
            </div>
          </div>
          
          <div class="card-body">
            <div v-if="candidate.profile.bio" class="bio">
              <p>{{ candidate.profile.bio }}</p>
            </div>
            
            <div class="details-grid">
              <div class="detail-item">
                <span class="detail-icon">💼</span>
                <span>{{ candidate.profile.occupation || '-' }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-icon">🎓</span>
                <span>{{ candidate.profile.education || '-' }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-icon">📍</span>
                <span>{{ candidate.profile.location || '-' }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-icon">📏</span>
                <span>{{ candidate.profile.height || '-' }}cm</span>
              </div>
            </div>
            
            <div v-if="candidate.profile.interests && candidate.profile.interests.length > 0" class="interests">
              <span class="interests-label">兴趣爱好：</span>
              <span v-for="(interest, index) in candidate.profile.interests.slice(0, 5)" :key="index" class="interest-tag">
                {{ interest }}
              </span>
            </div>
          </div>
          
          <div class="card-footer">
            <button @click="handleDislike(candidate.user.id)" class="action-btn dislike">
              <span>✗</span>
              <span>跳过</span>
            </button>
            <button @click="handleLike(candidate.user.id)" class="action-btn like">
              <span>❤️</span>
              <span>喜欢</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { matchAPI } from '../utils/api'

const candidates = ref([])
const loading = ref(false)

const handleLogout = () => {
  localStorage.removeItem('user')
  window.location.href = '/'
}

const loadCandidates = async () => {
  loading.value = true
  try {
    const response = await matchAPI.getCandidates()
    if (response.success) {
      candidates.value = response.data
    }
  } catch (error) {
    console.error('Load candidates error:', error)
  } finally {
    loading.value = false
  }
}

const getScoreColor = (score) => {
  if (score >= 0.8) return 'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)'
  if (score >= 0.6) return 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  if (score >= 0.4) return 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
  return 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
}

const handleLike = async (targetUserId) => {
  try {
    const response = await matchAPI.performAction({ targetUserId, like: true })
    if (response.success) {
      candidates.value = candidates.value.filter(c => c.user.id !== targetUserId)
      alert('点赞成功！如果对方也喜欢你，你们将成为双向匹配')
    } else {
      alert(response.message)
    }
  } catch (error) {
    alert('操作失败，请重试')
  }
}

const handleDislike = async (targetUserId) => {
  try {
    const response = await matchAPI.performAction({ targetUserId, like: false })
    if (response.success) {
      candidates.value = candidates.value.filter(c => c.user.id !== targetUserId)
    } else {
      alert(response.message)
    }
  } catch (error) {
    alert('操作失败，请重试')
  }
}

onMounted(() => {
  loadCandidates()
})
</script>

<style scoped>
.matches-container {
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

.loading-section {
  padding: 50px;
}

.empty-section {
  text-align: center;
  padding: 60px 20px;
}

.empty-icon {
  font-size: 80px;
  margin-bottom: 20px;
}

.empty-section h3 {
  font-size: 22px;
  color: #333;
  margin-bottom: 10px;
}

.empty-section p {
  color: #999;
  margin-bottom: 20px;
}

.empty-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 12px 30px;
  border-radius: 25px;
  text-decoration: none;
  display: inline-block;
}

.candidates-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.candidate-card {
  background: white;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.avatar {
  font-size: 48px;
}

.user-info h3 {
  font-size: 20px;
  margin-bottom: 3px;
}

.user-info p {
  opacity: 0.9;
  font-size: 14px;
}

.compatibility {
  text-align: center;
}

.score-circle {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
  color: white;
  margin-bottom: 5px;
}

.score-label {
  font-size: 12px;
  opacity: 0.9;
}

.card-body {
  padding: 20px;
}

.bio {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 10px;
  margin-bottom: 15px;
}

.bio p {
  color: #666;
  line-height: 1.6;
}

.details-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  margin-bottom: 15px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
}

.detail-icon {
  font-size: 16px;
}

.interests {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
}

.interests-label {
  font-size: 14px;
  color: #999;
}

.interest-tag {
  background: #e8f4fd;
  color: #667eea;
  padding: 5px 12px;
  border-radius: 15px;
  font-size: 13px;
}

.card-footer {
  display: flex;
  border-top: 1px solid #eee;
}

.action-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 18px;
  border: none;
  cursor: pointer;
  font-size: 16px;
  transition: all 0.3s;
}

.action-btn.dislike {
  background: #f5f5f5;
  color: #999;
}

.action-btn.dislike:hover {
  background: #ffebee;
  color: #ff6b6b;
}

.action-btn.like {
  background: #fff3e0;
  color: #ff9800;
}

.action-btn.like:hover {
  background: #ffe0b2;
  color: #f57c00;
}
</style>