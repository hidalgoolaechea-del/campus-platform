<template>
  <div class="study-habit-test-page">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <h2>学习习惯与自律能力诊断</h2>
          <p class="subtitle">诊断您的学习习惯，提供针对性的自律提升建议</p>
        </div>
      </template>

      <div class="tab-content">
        <div v-if="!showResults" class="test-content">
          <div class="question-card">
            <div v-for="(question, index) in questions" :key="index" class="question-item">
              <p class="question-text">{{ index + 1 }}. {{ question.text }}</p>
              <el-radio-group v-model="answers[index]" class="options">
                <el-radio v-for="option in question.options" :key="option.value" :label="option.value">
                  {{ option.label }}
                </el-radio>
              </el-radio-group>
            </div>
          </div>
          <div class="submit-section">
            <el-button type="primary" @click="submitTest" :loading="submitting">
              <el-icon><Check /></el-icon>
              提交诊断
            </el-button>
          </div>
        </div>
        <div v-else class="results-content">
          <div v-if="loading" class="loading-indicator">
            <el-icon class="is-loading"><Loading /></el-icon>
            <span>AI正在分析中...</span>
          </div>
          <div v-else class="results-display">
            <h4>您的学习习惯标签</h4>
            <div class="ability-tags">
              <el-tag v-for="tag in habitTags" :key="tag" effect="light" size="large">
                #{{ tag }}
              </el-tag>
            </div>
            <div class="career-result">
              <h4>自律能力分析</h4>
              <p class="result-text">{{ typingText }}</p>
              <div v-if="isTyping" class="typing-indicator">
                <span class="dot"></span>
                <span class="dot"></span>
                <span class="dot"></span>
              </div>
            </div>
            <el-button type="primary" @click="resetTest">
              <el-icon><Refresh /></el-icon>
              重新诊断
            </el-button>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Check, Refresh, Loading } from '@element-plus/icons-vue'
import { analyzeStudyHabits } from '@/api/index.js'

// 测评题目
const questions = [
  {
    text: '您通常如何安排学习时间',
    options: [
      { label: '制定详细计划，严格按照计划执行', value: 'A' },
      { label: '根据任务紧急程度灵活安排', value: 'B' },
      { label: '临近截止日期时集中学习', value: 'C' },
      { label: '随机安排，没有固定计划', value: 'D' }
    ]
  },
  {
    text: '当学习中遇到困难时，您会',
    options: [
      { label: '主动寻找解决方法，不轻易放弃', value: 'A' },
      { label: '寻求老师或同学的帮助', value: 'B' },
      { label: '暂时搁置，等有灵感时再解决', value: 'C' },
      { label: '选择放弃，转向其他任务', value: 'D' }
    ]
  },
  {
    text: '您的学习环境通常是',
    options: [
      { label: '安静、整洁，专门的学习空间', value: 'A' },
      { label: '相对安静，可以接受一些干扰', value: 'B' },
      { label: '随时随地，适应各种环境', value: 'C' },
      { label: '舒适但可能有较多干扰的环境', value: 'D' }
    ]
  },
  {
    text: '您如何处理学习和娱乐的关系',
    options: [
      { label: '先完成学习任务，再安排娱乐', value: 'A' },
      { label: '学习和娱乐交替进行', value: 'B' },
      { label: '娱乐为主，学习为辅', value: 'C' },
      { label: '没有明确界限，随机安排', value: 'D' }
    ]
  },
  {
    text: '您对学习目标的设定是',
    options: [
      { label: '设定具体、可衡量的长期和短期目标', value: 'A' },
      { label: '有大致目标，根据情况调整', value: 'B' },
      { label: '跟随老师或课程要求，没有个人目标', value: 'C' },
      { label: '没有明确目标，走一步看一步', value: 'D' }
    ]
  },
  {
    text: '您如何保持学习动力',
    options: [
      { label: '内在动力，对学习内容感兴趣', value: 'A' },
      { label: '外在动力，如考试、奖励等', value: 'B' },
      { label: '压力驱动，避免负面后果', value: 'C' },
      { label: '没有固定动力，随心情变化', value: 'D' }
    ]
  },
  {
    text: '您的时间管理方式是',
    options: [
      { label: '使用时间管理工具，合理分配时间', value: 'A' },
      { label: '大致估算时间，基本能按时完成任务', value: 'B' },
      { label: '经常拖延，最后一刻才完成', value: 'C' },
      { label: '没有时间概念，随意安排', value: 'D' }
    ]
  },
  {
    text: '您如何评估自己的学习效果',
    options: [
      { label: '定期复习，通过测试检验', value: 'A' },
      { label: '完成作业和任务，认为就是学习效果', value: 'B' },
      { label: '考试成绩是唯一评估标准', value: 'C' },
      { label: '很少评估，不清楚学习效果', value: 'D' }
    ]
  }
]

const answers = ref(new Array(questions.length).fill(''))
const showResults = ref(false)
const loading = ref(false)
const submitting = ref(false)
const habitTags = ref([])
const resultText = ref('')
const typingText = ref('')
const isTyping = ref(false)
const studyResult = ref(null)

// 打字机效果
const typeWriter = (text, index = 0, speed = 30) => {
  if (index < text.length) {
    typingText.value += text.charAt(index)
    setTimeout(() => typeWriter(text, index + 1, speed), speed)
  } else {
    isTyping.value = false
  }
}

// 提交测评
const submitTest = async () => {
  if (answers.value.some(answer => answer === '')) {
    ElMessage.warning('请完成所有诊断题目')
    return
  }

  submitting.value = true
  try {
    // 显示加载动画
    loading.value = true
    
    // 调用真实API
    const response = await analyzeStudyHabits({
      answers: answers.value
    })
    
    if (response.code === 200) {
      const data = response.data
      studyResult.value = data
      
      // 生成学习习惯标签
      habitTags.value = data.studyStrengths ? data.studyStrengths.slice(0, 4) : ['时间管理', '目标设定', '学习环境', '自我激励']
      
      // 准备结果文本
      let resultText = ''
      if (data.procrastinationAnalysis) {
        resultText += `【拖延痛点分析】\n${data.procrastinationAnalysis}\n\n`
      }
      if (data.improvementPlan) {
        resultText += `【提升方案】\n${data.improvementPlan}\n\n`
      }
      if (data.studyWeaknesses && data.studyWeaknesses.length > 0) {
        resultText += `【待提升方向】\n${data.studyWeaknesses.join('\n')}`
      }
      
      // 显示结果并开始打字机效果
      showResults.value = true
      loading.value = false
      isTyping.value = true
      typingText.value = ''
      typeWriter(resultText || '感谢完成诊断！')
      
      ElMessage.success('诊断完成，分析结果已生成')
    } else {
      ElMessage.error(response.message || '诊断失败')
    }
  } catch (error) {
    console.error('诊断失败:', error)
    ElMessage.error('系统错误，请稍后重试')
  } finally {
    submitting.value = false
    loading.value = false
  }
}

// 重置测评
const resetTest = () => {
  answers.value = new Array(questions.length).fill('')
  showResults.value = false
  habitTags.value = []
  resultText.value = ''
  studyResult.value = null
}
</script>

<style scoped>
.study-habit-test-page {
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

.options {
  display: flex;
  flex-direction: column;
  gap: 10px;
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

.ability-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 24px;
}

.ability-tags .el-tag {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  border: 1px solid rgba(102, 126, 234, 0.3);
  color: #667eea;
  font-size: 14px;
  padding: 6px 16px;
  border-radius: 20px;
}

.career-result {
  margin-bottom: 24px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 10px;
}

.result-text {
  margin: 0;
  line-height: 1.6;
  color: #606266;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .study-habit-test-page {
    padding: 10px;
  }
  
  .page-card {
    margin: 0;
  }
  
  .options {
    gap: 8px;
  }
  
  .ability-tags {
    gap: 8px;
  }
  
  .ability-tags .el-tag {
    font-size: 12px;
    padding: 4px 12px;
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