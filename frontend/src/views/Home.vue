<template>
  <div class="home-container">
    <nav class="navbar">
      <div class="nav-content">
        <div class="logo">💘 AI婚恋</div>
        <div class="nav-links">
          <router-link to="/home" class="nav-link active">首页</router-link>
          <router-link to="/matches" class="nav-link">匹配推荐</router-link>
          <router-link to="/mutual" class="nav-link">双向匹配</router-link>
          <router-link to="/preferences" class="nav-link">偏好设置</router-link>
          <router-link to="/profile" class="nav-link">个人资料</router-link>
          <button @click="handleLogout" class="logout-btn">退出</button>
        </div>
      </div>
    </nav>
    
    <div class="main-content">
      <div class="welcome-section">
        <div class="welcome-card">
          <div class="avatar">👤</div>
          <h2>欢迎回来，{{ user?.username }}</h2>
          <p>今天也要继续寻找缘分哦~</p>
        </div>
        
        <div class="stats-cards">
          <div class="stat-card">
            <div class="stat-icon">💝</div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalMatches }}</div>
              <div class="stat-label">总匹配数</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">❤️</div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.mutualMatches }}</div>
              <div class="stat-label">双向匹配</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">📈</div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.completionRate }}%</div>
              <div class="stat-label">资料完整度</div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="suggestions-section">
        <h3>💡 AI优化建议</h3>
        <div class="suggestions-list">
          <div v-for="(suggestion, index) in suggestions" :key="index" class="suggestion-item">
            <span class="suggestion-icon">✨</span>
            <span>{{ suggestion }}</span>
          </div>
        </div>
      </div>
      
      <div class="quick-actions">
        <h3>🚀 快速操作</h3>
        <div class="action-buttons">
          <router-link to="/matches" class="action-btn primary">
            <span class="btn-icon">🔍</span>
            <span>开始匹配</span>
          </router-link>
          <router-link to="/profile" class="action-btn secondary">
            <span class="btn-icon">📝</span>
            <span>完善资料</span>
          </router-link>
          <router-link to="/preferences" class="action-btn secondary">
            <span class="btn-icon">⚙️</span>
            <span>调整偏好</span>
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { authAPI, matchAPI } from '../utils/api'

const user = ref(null)
const suggestions = ref([])
const stats = reactive({
  totalMatches: 0,
  mutualMatches: 0,
  completionRate: 60
})

const handleLogout = () => {
  localStorage.removeItem('user')
  window.location.href = '/'
}

const loadData = async () => {
  try {
    const storedUser = localStorage.getItem('user')
    if (storedUser) {
      user.value = JSON.parse(storedUser)
    }
    
    const [suggestionsRes, mutualRes] = await Promise.all([
      matchAPI.getSuggestions(),
      matchAPI.getMutualMatches()
    ])
    
    if (suggestionsRes.success) {
      suggestions.value = suggestionsRes.data
    }
    if (mutualRes.success) {
      stats.mutualMatches = mutualRes.data.length
    }
    
    const myMatchesRes = await matchAPI.getMyMatches()
    if (myMatchesRes.success) {
      stats.totalMatches = myMatchesRes.data.length
    }
  } catch (error) {
    console.error('Load data error:', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.navbar {
  background: white;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  padding: 15px 0;
}

.nav-content {
  max-width: 1200px;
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
  gap: 20px;
  align-items: center;
}

.nav-link {
  text-decoration: none;
  color: #666;
  padding: 8px 16px;
  border-radius: 20px;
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
  padding: 8px 20px;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.logout-btn:hover {
  background: #ff5252;
}

.main-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px;
}

.welcome-section {
  margin-bottom: 30px;
}

.welcome-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 30px;
  border-radius: 20px;
  text-align: center;
  margin-bottom: 20px;
}

.avatar {
  font-size: 64px;
  margin-bottom: 15px;
}

.welcome-card h2 {
  font-size: 28px;
  margin-bottom: 8px;
}

.welcome-card p {
  opacity: 0.9;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.stat-card {
  background: white;
  padding: 25px;
  border-radius: 15px;
  display: flex;
  align-items: center;
  gap: 15px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
}

.stat-icon {
  font-size: 36px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
}

.suggestions-section {
  background: white;
  padding: 25px;
  border-radius: 15px;
  margin-bottom: 30px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
}

.suggestions-section h3 {
  margin-bottom: 15px;
  color: #333;
}

.suggestions-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.suggestion-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 15px;
  background: #f8f9fa;
  border-radius: 10px;
}

.suggestion-icon {
  color: #667eea;
}

.quick-actions {
  background: white;
  padding: 25px;
  border-radius: 15px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
}

.quick-actions h3 {
  margin-bottom: 20px;
  color: #333;
}

.action-buttons {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 15px 30px;
  border-radius: 12px;
  text-decoration: none;
  font-weight: bold;
  transition: all 0.3s;
}

.action-btn.primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.action-btn.secondary {
  background: #f0f0f0;
  color: #333;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.15);
}

.btn-icon {
  font-size: 20px;
}
</style>