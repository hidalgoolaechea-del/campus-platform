<template>
  <div class="campus-test-page">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <h2>校园性格&社交适配测评</h2>
          <p class="subtitle">了解您的性格特点，找到最适合的校园社交方式</p>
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
              提交测评
            </el-button>
          </div>
        </div>
        <div v-else class="results-content">
          <div v-if="loading" class="loading-indicator">
            <el-icon class="is-loading"><Loading /></el-icon>
            <span>AI正在分析中...</span>
          </div>
          <div v-else class="results-display">
            <h4>您的性格标签</h4>
            <div class="ability-tags">
              <el-tag v-for="tag in personalityTags" :key="tag" effect="light" size="large">
                #{{ tag }}
              </el-tag>
            </div>
            <div class="career-result">
              <h4>社交适配分析</h4>
              <p class="result-text">{{ typingText }}</p>
              <div v-if="isTyping" class="typing-indicator">
                <span class="dot"></span>
                <span class="dot"></span>
                <span class="dot"></span>
              </div>
            </div>
            <el-button type="primary" @click="resetTest">
              <el-icon><Refresh /></el-icon>
              重新测评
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
import { analyzeCampusPersonality } from '@/api/index.js'

// 测评题目
const questions = [
  {
    text: '在校园活动中，你更倾向于',
    options: [
      { label: '主动组织活动，成为核心人物', value: 'A' },
      { label: '积极参与，配合他人工作', value: 'B' },
      { label: '默默观察，在需要时提供帮助', value: 'C' },
      { label: '选择感兴趣的活动，保持独立', value: 'D' }
    ]
  },
  {
    text: '当与同学意见分歧时，你通常会',
    options: [
      { label: '坚持自己的观点，说服他人', value: 'A' },
      { label: '尝试理解对方，寻求折中方案', value: 'B' },
      { label: '避免冲突，暂时妥协', value: 'C' },
      { label: '分析利弊，提出客观建议', value: 'D' }
    ]
  },
  {
    text: '你更喜欢的社交方式是',
    options: [
      { label: '大型聚会，认识新朋友', value: 'A' },
      { label: '小范围深度交流', value: 'B' },
      { label: '一对一的私人谈话', value: 'C' },
      { label: '线上社交，保持距离', value: 'D' }
    ]
  },
  {
    text: '在团队合作中，你更注重',
    options: [
      { label: '目标达成，效率优先', value: 'A' },
      { label: '团队和谐，人际关系', value: 'B' },
      { label: '个人成长，学习机会', value: 'C' },
      { label: '公平公正，规则明确', value: 'D' }
    ]
  },
  {
    text: '当面对压力时，你更倾向于',
    options: [
      { label: '直面挑战，解决问题', value: 'A' },
      { label: '寻求支持，与他人倾诉', value: 'B' },
      { label: '独自思考，冷静分析', value: 'C' },
      { label: '转移注意力，放松心情', value: 'D' }
    ]
  },
  {
    text: '你对校园生活的期待是',
    options: [
      { label: '丰富多彩，充满挑战', value: 'A' },
      { label: '温馨和谐，稳定有序', value: 'B' },
      { label: '学术为主，追求卓越', value: 'C' },
      { label: '自由探索，多元发展', value: 'D' }
    ]
  },
  {
    text: '你更倾向于如何处理人际关系',
    options: [
      { label: '广交朋友，建立广泛网络', value: 'A' },
      { label: '深交几个知心朋友', value: 'B' },
      { label: '保持适度距离，尊重隐私', value: 'C' },
      { label: '根据兴趣和需求选择朋友', value: 'D' }
    ]
  },
  {
    text: '在社交场合中，你通常是',
    options: [
      { label: '活跃气氛的中心人物', value: 'A' },
      { label: '认真倾听的观察者', value: 'B' },
      { label: '提供支持的辅助者', value: 'C' },
      { label: '理性分析的思考者', value: 'D' }
    ]
  }
]

const answers = ref(new Array(questions.length).fill(''))
const showResults = ref(false)
const loading = ref(false)
const submitting = ref(false)
const personalityTags = ref([])
const resultText = ref('')
const typingText = ref('')
const isTyping = ref(false)
const personalityResult = ref(null)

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
    ElMessage.warning('请完成所有测评题目')
    return
  }

  submitting.value = true
  try {
    // 显示加载动画
    loading.value = true
    
    // 调用真实API
    const response = await analyzeCampusPersonality({
      answers: answers.value
    })
    
    if (response.code === 200) {
      const data = response.data
      personalityResult.value = data
      
      // 生成性格标签
      personalityTags.value = data.socialStrengths ? data.socialStrengths.slice(0, 4) : ['外向开朗', '善于倾听', '理性分析', '团队协作']
      
      // 准备结果文本
      let resultText = ''
      if (data.personalityType) {
        resultText += `【性格类型】\n${data.personalityType}\n\n`
      }
      if (data.campusRecommendations) {
        resultText += `【校园适配建议】\n${data.campusRecommendations}\n\n`
      }
      if (data.socialSuggestions && data.socialSuggestions.length > 0) {
        resultText += `【社交建议】\n${data.socialSuggestions.join('\n')}`
      }
      
      // 显示结果并开始打字机效果
      showResults.value = true
      loading.value = false
      isTyping.value = true
      typingText.value = ''
      typeWriter(resultText || '感谢完成测评！')
      
      ElMessage.success('测评完成，分析结果已生成')
    } else {
      ElMessage.error(response.message || '测评失败')
    }
  } catch (error) {
    console.error('测评失败:', error)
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
  personalityTags.value = []
  resultText.value = ''
  personalityResult.value = null
}
</script>

<style scoped>
.campus-test-page {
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
  .campus-test-page {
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