<template>
  <div class="test-container">
    <h1>输入测试页面</h1>
    
    <div class="test-section">
      <h3>原生输入框测试</h3>
      <input type="text" v-model="testValue" placeholder="请输入内容" />
      <p>输入的值: {{ testValue }}</p>
    </div>
    
    <div class="test-section">
      <h3>Element Plus输入框测试</h3>
      <el-input v-model="elValue" placeholder="Element Plus输入框" />
      <p>输入的值: {{ elValue }}</p>
    </div>
    
    <router-link to="/">返回登录页</router-link>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const testValue = ref('')
const elValue = ref('')
</script>

<style scoped>
.test-container {
  padding: 50px;
}

.test-section {
  margin-bottom: 30px;
}

input {
  width: 300px;
  padding: 10px;
  font-size: 16px;
}

p {
  margin-top: 10px;
  color: #666;
}
</style>