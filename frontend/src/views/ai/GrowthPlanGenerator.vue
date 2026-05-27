<template>
  <div class="growth-plan-page">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <h2>AI专属校园成长计划生成器</h2>
          <p class="subtitle">根据您的情况，生成个性化的校园成长和学习计划</p>
        </div>
      </template>

      <div class="tab-content">
        <div v-if="!showResults" class="test-content">
          <div class="question-card">
            <div class="question-item">
              <p class="question-text">1. 您的年级</p>
              <el-select v-model="form.grade" placeholder="请选择年级" class="form-select">
                <el-option label="大一" value="freshman" />
                <el-option label="大二" value="sophomore" />
                <el-option label="大三" value="junior" />
                <el-option label="大四" value="senior" />
              </el-select>
            </div>
            <div class="question-item">
              <p class="question-text">2. 您的主要目标</p>
              <el-select v-model="form.goal" placeholder="请选择目标" class="form-select">
                <el-option label="学术成绩提升" value="academic" />
                <el-option label="职业技能培养" value="career" />
                <el-option label="社交能力提升" value="social" />
                <el-option label="综合发展" value="comprehensive" />
              </el-select>
            </div>
            <div class="question-item">
              <p class="question-text">3. 每周可用于自我提升的空余时间</p>
              <el-select v-model="form.freeTime" placeholder="请选择时间" class="form-select">
                <el-option label="5小时以下" value="less5" />
                <el-option label="5-10小时" value="5-10" />
                <el-option label="10-15小时" value="10-15" />
                <el-option label="15小时以上" value="more15" />
              </el-select>
            </div>
          </div>
          <div class="submit-section">
            <el-button type="primary" @click="generatePlan" :loading="generating">
              <el-icon><MagicStick /></el-icon>
              生成计划
            </el-button>
          </div>
        </div>
        <div v-else class="results-content">
          <div v-if="loading" class="loading-indicator">
            <el-icon class="is-loading"><Loading /></el-icon>
            <span>AI正在生成计划...</span>
          </div>
          <div v-else class="results-display">
            <h4>您的专属校园成长计划</h4>
            <div class="plan-content">
              <div class="plan-section">
                <p class="result-text">{{ typingText }}</p>
                <div v-if="isTyping" class="typing-indicator">
                  <span class="dot"></span>
                  <span class="dot"></span>
                  <span class="dot"></span>
                </div>
              </div>
            </div>
            <el-button type="primary" @click="resetPlan">
              <el-icon><Refresh /></el-icon>
              重新生成
            </el-button>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { MagicStick, Refresh, Loading } from '@element-plus/icons-vue'
import { generateGrowthPlan } from '@/api/index.js'

// 表单数据
const form = reactive({
  grade: '',
  goal: '',
  freeTime: ''
})

const showResults = ref(false)
const loading = ref(false)
const generating = ref(false)
const shortTermGoals = ref('')
const midTermGoals = ref('')
const longTermGoals = ref('')
const timeAllocation = ref('')
const typingText = ref('')
const isTyping = ref(false)
const planContent = ref(null)

// 打字机效果
const typeWriter = (text, index = 0, speed = 30) => {
  if (index < text.length) {
    typingText.value += text.charAt(index)
    setTimeout(() => typeWriter(text, index + 1, speed), speed)
  } else {
    isTyping.value = false
  }
}

// 生成计划
const generatePlan = async () => {
  if (!form.grade || !form.goal || !form.freeTime) {
    ElMessage.warning('请完成所有信息选择')
    return
  }

  generating.value = true
  try {
    // 显示加载动画
    loading.value = true
    
    // 调用真实API
    const response = await generateGrowthPlan({
      grade: form.grade,
      goal: form.goal,
      freeTime: form.freeTime
    })
    
    if (response.code === 200) {
      const data = response.data
      planContent.value = data
      
      // 准备结果文本
      let resultText = ''
      if (data.freshmanPlan) {
        resultText += `【大一计划】\n${data.freshmanPlan}\n\n`
      }
      if (data.sophomorePlan) {
        resultText += `【大二计划】\n${data.sophomorePlan}\n\n`
      }
      if (data.juniorPlan) {
        resultText += `【大三计划】\n${data.juniorPlan}\n\n`
      }
      if (data.seniorPlan) {
        resultText += `【大四计划】\n${data.seniorPlan}\n\n`
      }
      if (data.skillGrowthPath) {
        resultText += `【能力成长路径】\n${data.skillGrowthPath}\n\n`
      }
      if (data.actionSteps && data.actionSteps.length > 0) {
        resultText += `【具体行动步骤】\n${data.actionSteps.join('\n')}`
      }
      
      // 显示结果并开始打字机效果
      showResults.value = true
      loading.value = false
      isTyping.value = true
      typingText.value = ''
      typeWriter(resultText || '感谢完成！')
      
      ElMessage.success('成长计划已生成')
    } else {
      ElMessage.error(response.message || '生成计划失败')
    }
  } catch (error) {
    console.error('生成计划失败:', error)
    ElMessage.error('系统错误，请稍后重试')
  } finally {
    generating.value = false
    loading.value = false
  }
}

// 重置计划
const resetPlan = () => {
  form.grade = ''
  form.goal = ''
  form.freeTime = ''
  showResults.value = false
  shortTermGoals.value = ''
  midTermGoals.value = ''
  longTermGoals.value = ''
  timeAllocation.value = ''
  planContent.value = null
}
</script>

<style scoped>
.growth-plan-page {
  min-height: 100vh;
  padding: 20px;
  background-color: #f5f7fa;
}

.page-card {
  max-width: 800px;
  margin: 0 auto;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  border-radius: 16px;
}

.card-header {
  text-align: center;
}

.card-header h2 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 24px;
  font-weight: 600;
}

.subtitle {
  margin: 0;
  color: #606266;
  font-size: 14px;
}

.tab-content {
  padding: 20px 0;
}

/* 测评内容样式 */
.test-content {
  min-height: 300px;
}

.question-card {
  margin: 20px 0;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 10px;
}

.question-item {
  margin-bottom: 24px;
}

.question-text {
  margin: 0 0 12px 0;
  font-weight: 500;
  color: #303133;
  font-size: 16px;
}

.form-select {
  width: 100%;
}

.submit-section {
  margin-top: 30px;
  text-align: center;
}

/* 结果内容样式 */
.results-content {
  min-height: 300px;
}

.loading-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 60px 0;
  color: #667eea;
  font-size: 16px;
}

.loading-indicator .el-icon {
  font-size: 24px;
}

.results-display {
  padding: 20px 0;
}

.results-display h4 {
  margin: 0 0 16px 0;
  color: #303133;
  font-size: 16px;
  font-weight: 600;
}

.plan-content {
  margin-bottom: 24px;
}

.plan-section {
  margin-bottom: 20px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 10px;
}

.plan-section h5 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 14px;
  font-weight: 600;
}

.plan-section p {
  margin: 0;
  line-height: 1.6;
  color: #606266;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .growth-plan-page {
    padding: 10px;
  }
  
  .page-card {
    margin: 0;
  }
}

/* 动画效果 */
.page-card {
  animation: fadeInUp 0.6s ease-out;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 按钮样式优化 */
.el-button {
  transition: all 0.3s ease;
  border-radius: 8px;
}

.el-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

/* 打字机效果 */
.typing-indicator {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 10px;
}

.typing-indicator .dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #667eea;
  animation: typing 1.4s infinite ease-in-out both;
}

.typing-indicator .dot:nth-child(1) {
  animation-delay: -0.32s;
}

.typing-indicator .dot:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes typing {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}
</style>