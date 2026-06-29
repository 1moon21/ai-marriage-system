<template>
  <div class="mutual-container">
    <nav class="navbar">
      <div class="nav-content">
        <div class="logo">💘 AI婚恋</div>
        <div class="nav-links">
          <router-link to="/home" class="nav-link">首页</router-link>
          <router-link to="/matches" class="nav-link">匹配推荐</router-link>
          <router-link to="/mutual" class="nav-link active">双向匹配</router-link>
          <router-link to="/preferences" class="nav-link">偏好设置</router-link>
          <router-link to="/profile" class="nav-link">个人资料</router-link>
          <button @click="handleLogout" class="logout-btn">退出</button>
        </div>
      </div>
    </nav>
    
    <div class="main-content">
      <div class="page-header">
        <h1>❤️ 双向匹配</h1>
        <p>恭喜！这些用户也喜欢您</p>
      </div>
      
      <div v-if="loading" class="loading-section">
        <el-loading :text="'加载中...'" />
      </div>
      
      <div v-else-if="mutualMatches.length === 0" class="empty-section">
        <div class="empty-icon">💔</div>
        <h3>暂无双向匹配</h3>
        <p>继续探索匹配推荐，找到您心仪的另一半</p>
        <router-link to="/matches" class="empty-btn">去匹配</router-link>
      </div>
      
      <div v-else class="matches-list">
        <div v-for="match in mutualMatches" :key="match.id" class="match-card">
          <div class="card-content">
            <div class="user-avatar">👤</div>
            <div class="user-details">
              <h3>{{ match.matchedUser.username }}</h3>
              <p>{{ match.matchedUser.gender === 'MALE' ? '男' : match.matchedUser.gender === 'FEMALE' ? '女' : '其他' }} · {{ match.matchedUser.age }}岁</p>
              <p class="score">匹配度：{{ match.matchScore }}%</p>
            </div>
          </div>
          <div class="card-actions">
            <button class="chat-btn">
              <span>💬</span>
              <span>发起聊天</span>
            </button>
          </div>
        </div>
      </div>
      
      <div class="tips-section">
        <div class="tip-card">
          <span class="tip-icon">💡</span>
          <div class="tip-content">
            <h4>匹配成功后</h4>
            <p>您可以与匹配成功的用户发起聊天，了解彼此更多，开启美好的缘分之旅！</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { matchAPI } from '../utils/api'

const mutualMatches = ref([])
const loading = ref(false)

const handleLogout = () => {
  localStorage.removeItem('user')
  window.location.href = '/'
}

const loadMutualMatches = async () => {
  loading.value = true
  try {
    const response = await matchAPI.getMutualMatches()
    if (response.success) {
      mutualMatches.value = response.data
    }
  } catch (error) {
    console.error('Load mutual matches error:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadMutualMatches()
})
</script>

<style scoped>
.mutual-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #fce4ec 0%, #f8bbd9 100%);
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
  background: #ff4081;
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
  background: linear-gradient(135deg, #ff4081 0%, #f8bbd9 100%);
  color: white;
  padding: 12px 30px;
  border-radius: 25px;
  text-decoration: none;
  display: inline-block;
}

.matches-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-bottom: 30px;
}

.match-card {
  background: white;
  border-radius: 20px;
  padding: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-avatar {
  font-size: 56px;
}

.user-details h3 {
  font-size: 20px;
  color: #333;
  margin-bottom: 5px;
}

.user-details p {
  color: #999;
  font-size: 14px;
  margin-bottom: 3px;
}

.score {
  color: #ff4081 !important;
  font-weight: bold;
}

.chat-btn {
  background: linear-gradient(135deg, #ff4081 0%, #f8bbd9 100%);
  color: white;
  border: none;
  padding: 12px 25px;
  border-radius: 25px;
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 15px;
  transition: all 0.3s;
}

.chat-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 20px rgba(255, 64, 129, 0.3);
}

.tips-section {
  background: white;
  border-radius: 15px;
  padding: 20px;
}

.tip-card {
  display: flex;
  gap: 15px;
}

.tip-icon {
  font-size: 32px;
}

.tip-content h4 {
  color: #333;
  margin-bottom: 8px;
}

.tip-content p {
  color: #999;
  font-size: 14px;
  line-height: 1.5;
}
</style>