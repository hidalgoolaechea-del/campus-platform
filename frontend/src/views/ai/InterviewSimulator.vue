<template>
  <div class="interview-simulator-page">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <h2>🤖 AI模拟面试</h2>
        </div>
      </template>

      <!-- 设置阶段 -->
      <div v-if="!interviewStarted && !interviewFinished" class="setup-section">
        <el-form 
          :model="interviewForm" 
          :rules="rules" 
          ref="interviewFormRef" 
          label-width="100px" 
          class="setup-form"
        >
          <el-form-item label="专业" prop="major">
            <el-select
              v-model="interviewForm.major"
              filterable
              allow-create
              placeholder="请选择或输入你的专业"
              style="width: 100%;"
              :popper-class="'interview-select-dropdown'"
            >
              <el-option-group
                v-for="group in majorGroups"
                :key="group.label"
                :label="group.label"
              >
                <el-option
                  v-for="item in group.options"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-option-group>
            </el-select>
          </el-form-item>
          <el-form-item label="目标岗位" prop="targetPosition">
            <el-select
              v-model="interviewForm.targetPosition"
              filterable
              allow-create
              placeholder="请选择或输入目标岗位"
              style="width: 100%;"
              :popper-class="'interview-select-dropdown'"
            >
              <el-option
                v-for="position in positionList"
                :key="position.value"
                :label="position.label"
                :value="position.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" @click="startInterview" :loading="loading" style="width: 200px;">
              开始面试
            </el-button>
          </el-form-item>
        </el-form>

        <div class="interview-tips">
          <h4>💡 面试小贴士</h4>
          <ul>
            <li>请认真回答每个问题，AI面试官会根据你的回答进行点评</li>
            <li>回答时尽量结合实际项目经验</li>
            <li>面试结束后会有详细的评价报告</li>
          </ul>
        </div>
      </div>

      <!-- 面试进行阶段 -->
      <div v-else-if="interviewStarted && !interviewFinished" class="interview-section">
        <div class="interview-header">
          <el-tag type="success">面试进行中</el-tag>
          <span style="margin-left: 16px; color: #666;">目标岗位：{{ interviewForm.targetPosition }}</span>
        </div>

        <div class="chat-container">
          <div class="chat-messages" ref="chatContainer">
            <div v-for="(msg, index) in chatMessages" :key="index" :class="['message', msg.role]">
              <div class="message-avatar">
                {{ msg.role === 'interviewer' ? '🤖' : '👤' }}
              </div>
              <div class="message-content">
                <div class="message-bubble">
                  {{ msg.content }}
                </div>
              </div>
            </div>

            <div v-if="aiTyping" class="message interviewer">
              <div class="message-avatar">🤖</div>
              <div class="message-content">
                <div class="message-bubble typing">
                  <span class="typing-dot">●</span>
                  <span class="typing-dot">●</span>
                  <span class="typing-dot">●</span>
                  AI面试官正在思考...
                </div>
              </div>
            </div>
          </div>

          <div class="chat-input">
            <el-input
              v-model="userInput"
              type="textarea"
              :rows="3"
              placeholder="请输入你的回答，按Enter发送，Shift+Enter换行..."
              :disabled="aiTyping"
              @keydown.enter.exact.prevent="sendMessage"
            />
            <div class="chat-actions">
              <el-button @click="finishInterviewEarly" :disabled="aiTyping">
                结束面试
              </el-button>
              <el-button type="primary" @click="sendMessage" :loading="aiTyping" :disabled="!userInput.trim()">
                发送回答
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 结果展示阶段 -->
      <div v-else class="result-section">
        <div class="result-header">
          <h2>🎉 面试完成！</h2>
          <p style="color: #666; margin-top: 8px;">以下是AI面试官对你的综合评价</p>
        </div>

        <div v-if="evaluationResult" class="evaluation-report">
          <el-card class="evaluation-card">
            <template #header>
              <div class="evaluation-header">
                <span>📊 综合评分</span>
                <span class="score">{{ evaluationData.score || 0 }}分</span>
              </div>
            </template>
            <div class="evaluation-content">
              <div v-if="evaluationData.highlights" class="evaluation-section">
                <h4>✨ 亮点</h4>
                <ul>
                  <li v-for="(item, index) in evaluationData.highlights" :key="index">{{ item }}</li>
                </ul>
              </div>

              <div v-if="evaluationData.weaknesses" class="evaluation-section">
                <h4>📝 待提升</h4>
                <ul>
                  <li v-for="(item, index) in evaluationData.weaknesses" :key="index">{{ item }}</li>
                </ul>
              </div>

              <div v-if="evaluationData.learningSuggestions" class="evaluation-section">
                <h4>💡 学习建议</h4>
                <p>{{ evaluationData.learningSuggestions }}</p>
              </div>
            </div>
          </el-card>
        </div>

        <div v-else-if="evaluationLoading" class="evaluation-loading">
          <el-icon class="is-loading"><Loading /></el-icon>
          <p>AI面试官正在生成评价报告...</p>
        </div>

        <div class="result-actions">
          <el-button type="primary" size="large" @click="restartInterview">
            重新面试
          </el-button>
          <el-button size="large" @click="goBack">
            返回首页
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { interviewChat, evaluateInterview } from '@/api'

const router = useRouter()

// 专业分组数据
const majorGroups = ref([
  {
    label: '计算机与互联网类',
    options: [
      { label: '计算机科学与技术', value: '计算机科学与技术' },
      { label: '软件工程', value: '软件工程' },
      { label: '人工智能', value: '人工智能' },
      { label: '大数据技术', value: '大数据技术' },
      { label: '网络工程', value: '网络工程' },
      { label: '物联网', value: '物联网' },
      { label: '区块链', value: '区块链' },
      { label: '信息安全', value: '信息安全' }
    ]
  },
  {
    label: '电子工科类',
    options: [
      { label: '电子信息工程', value: '电子信息工程' },
      { label: '通信工程', value: '通信工程' },
      { label: '自动化', value: '自动化' },
      { label: '电气工程', value: '电气工程' },
      { label: '机械工程', value: '机械工程' },
      { label: '智能制造', value: '智能制造' }
    ]
  },
  {
    label: '理学类',
    options: [
      { label: '数学与应用数学', value: '数学与应用数学' },
      { label: '物理学', value: '物理学' },
      { label: '化学', value: '化学' },
      { label: '生物科学', value: '生物科学' },
      { label: '统计学', value: '统计学' }
    ]
  },
  {
    label: '经管商科类',
    options: [
      { label: '工商管理', value: '工商管理' },
      { label: '会计学', value: '会计学' },
      { label: '金融学', value: '金融学' },
      { label: '经济学', value: '经济学' },
      { label: '市场营销', value: '市场营销' },
      { label: '人力资源管理', value: '人力资源管理' }
    ]
  },
  {
    label: '文史语言类',
    options: [
      { label: '汉语言文学', value: '汉语言文学' },
      { label: '英语', value: '英语' },
      { label: '翻译', value: '翻译' },
      { label: '新闻传播学', value: '新闻传播学' },
      { label: '历史学', value: '历史学' }
    ]
  },
  {
    label: '艺术设计类',
    options: [
      { label: '数字媒体艺术', value: '数字媒体艺术' },
      { label: '视觉传达设计', value: '视觉传达设计' },
      { label: '环境设计', value: '环境设计' },
      { label: '产品设计', value: '产品设计' }
    ]
  },
  {
    label: '教育师范类',
    options: [
      { label: '教育学', value: '教育学' },
      { label: '学前教育', value: '学前教育' },
      { label: '小学教育', value: '小学教育' }
    ]
  },
  {
    label: '医农公法类',
    options: [
      { label: '临床医学', value: '临床医学' },
      { label: '护理学', value: '护理学' },
      { label: '农学', value: '农学' },
      { label: '法学', value: '法学' },
      { label: '公共管理', value: '公共管理' }
    ]
  },
  {
    label: '通用兜底',
    options: [
      { label: '其他专业', value: '其他专业' }
    ]
  }
])

// 岗位列表数据
const positionList = ref([
  { label: '后端开发工程师', value: '后端开发工程师' },
  { label: '前端开发工程师', value: '前端开发工程师' },
  { label: '全栈开发', value: '全栈开发' },
  { label: '软件测试', value: '软件测试' },
  { label: '数据分析', value: '数据分析' },
  { label: '算法工程师', value: '算法工程师' },
  { label: '运维工程师', value: '运维工程师' },
  { label: '网络安全', value: '网络安全' },
  { label: '产品经理', value: '产品经理' },
  { label: 'UI/UX设计师', value: 'UI/UX设计师' },
  { label: '运营岗', value: '运营岗' },
  { label: '市场岗', value: '市场岗' },
  { label: '行政人事', value: '行政人事' },
  { label: '教师', value: '教师' },
  { label: '公考编制', value: '公考编制' },
  { label: '实习提升', value: '实习提升' },
  { label: '校园竞赛备赛', value: '校园竞赛备赛' },
  { label: '学业能力提升', value: '学业能力提升' },
  { label: '其他岗位', value: '其他岗位' }
])

const interviewStarted = ref(false)
const interviewFinished = ref(false)
const loading = ref(false)
const aiTyping = ref(false)
const evaluationLoading = ref(false)
const evaluationResult = ref(false)
const userInput = ref('')
const chatContainer = ref(null)
const interviewFormRef = ref(null)

const interviewForm = ref({
  major: '',
  targetPosition: ''
})

// 表单验证规则
const rules = ref({
  major: [
    { required: true, message: '请选择或输入你的专业', trigger: 'change' }
  ],
  targetPosition: [
    { required: true, message: '请选择或输入目标岗位', trigger: 'change' }
  ]
})

const chatMessages = ref([])
const chatHistory = ref([])
const evaluationData = ref({})

// 开始面试
const startInterview = async () => {
  if (!interviewFormRef.value) return
  
  await interviewFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      // 初始化面试问题
      const initialQuestion = `你好！我是你的AI面试官。
      
我们今天针对【${interviewForm.value.major}】专业应聘【${interviewForm.value.targetPosition}】岗位进行模拟面试。
      
请先简单介绍一下自己，然后我们开始正式的问答环节。`

      chatMessages.value = [{
        role: 'interviewer',
        content: initialQuestion
      }]
      chatHistory.value = [{
        role: 'interviewer',
        content: initialQuestion
      }]
      interviewStarted.value = true
      interviewFinished.value = false
      scrollToBottom()
    } catch (error) {
      console.error('启动面试失败:', error)
      ElMessage.error('启动面试失败，请稍后重试')
    } finally {
      loading.value = false
    }
  })
}

// 发送消息
const sendMessage = async () => {
  if (!userInput.value.trim() || aiTyping.value) return

  const userMessage = userInput.value.trim()
  chatMessages.value.push({
    role: 'user',
    content: userMessage
  })
  chatHistory.value.push({
    role: 'user',
    content: userMessage
  })

  userInput.value = ''
  aiTyping.value = true
  scrollToBottom()

  try {
    // 检查是否是第5个用户回答（即第5次用户输入后自动结束）
    const userMessageCount = chatHistory.value.filter(m => m.role === 'user').length
    
    if (userMessageCount >= 5) {
      // 自动结束面试
      await finishInterview()
      return
    }

    // 调用AI接口获取下一个问题
    const response = await interviewChat({
      major: interviewForm.value.major,
      targetPosition: interviewForm.value.targetPosition,
      chatHistory: chatHistory.value,
      userInput: userMessage
    })

    if (response.code === 200 && response.data) {
      const aiResponse = response.data
      chatMessages.value.push({
        role: 'interviewer',
        content: aiResponse
      })
      chatHistory.value.push({
        role: 'interviewer',
        content: aiResponse
      })
    } else {
      // 模拟AI响应
      const mockResponses = [
        '很好！这个回答很到位。接下来我们聊聊下一个话题...',
        '不错，有一些自己的见解。那请问...',
        '这个思路是对的，但还可以更完善一些。下一个问题...',
        '好的，我明白你的意思了。那我们继续...',
        '感谢你的分享！让我们进入下一个问题...'
      ]
      const randomResponse = mockResponses[Math.floor(Math.random() * mockResponses.length)]
      
      chatMessages.value.push({
        role: 'interviewer',
        content: randomResponse
      })
      chatHistory.value.push({
        role: 'interviewer',
        content: randomResponse
      })
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    // 即使失败也继续面试流程
    chatMessages.value.push({
      role: 'interviewer',
      content: '好的，我们继续面试。下一个问题...'
    })
    chatHistory.value.push({
      role: 'interviewer',
      content: '好的，我们继续面试。下一个问题...'
    })
  } finally {
    aiTyping.value = false
    scrollToBottom()
  }
}

// 提前结束面试
const finishInterviewEarly = () => {
  ElMessageBox.confirm('确定要结束面试吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    finishInterview()
  }).catch(() => {})
}

// 结束面试并生成评价
const finishInterview = async () => {
  interviewStarted.value = false
  interviewFinished.value = true
  evaluationLoading.value = true
  evaluationResult.value = false

  try {
    const response = await evaluateInterview({
      major: interviewForm.value.major,
      targetPosition: interviewForm.value.targetPosition,
      chatHistory: chatHistory.value
    })

    if (response.code === 200 && response.data) {
      try {
        // 尝试解析JSON格式的评价
        evaluationData.value = typeof response.data === 'string' 
          ? JSON.parse(response.data) 
          : response.data
      } catch (e) {
        // 如果解析失败，使用模拟数据
        evaluationData.value = generateMockEvaluation()
      }
      evaluationResult.value = true
    } else {
      evaluationData.value = generateMockEvaluation()
      evaluationResult.value = true
    }
  } catch (error) {
    console.error('获取评价失败:', error)
    // 即使失败也显示评价结果
    evaluationData.value = generateMockEvaluation()
    evaluationResult.value = true
  } finally {
    evaluationLoading.value = false
  }
}

// 生成模拟评价
const generateMockEvaluation = () => {
  const userMessageCount = chatHistory.value.filter(m => m.role === 'user').length
  
  // 如果一句话都没说，0分
  if (userMessageCount === 0) {
    return {
      score: 0,
      highlights: ['未参与面试问答'],
      weaknesses: ['未进行任何回答', '建议认真参与面试问答'],
      learningSuggestions: '请重新开始面试，认真回答每个问题，这样才能获得真实的面试体验和有效的反馈建议。'
    }
  }

  // 正常评分
  const baseScore = 50 + userMessageCount * 10
  const score = Math.min(95, baseScore)
  
  return {
    score,
    highlights: [
      '表达基本流畅，能够理解面试问题',
      '有一定的专业基础',
      '态度认真，配合面试流程'
    ],
    weaknesses: [
      '回答的深度还有提升空间',
      '建议结合更多实际案例',
      '专业知识的系统性需要加强'
    ],
    learningSuggestions: '建议多进行专业知识的系统学习，积累更多项目经验，在回答问题时更加具体化，这样会让你的回答更有说服力。'
  }
}

// 重新面试
const restartInterview = () => {
  interviewFinished.value = false
  interviewStarted.value = false
  chatMessages.value = []
  chatHistory.value = []
  evaluationData.value = {}
  evaluationResult.value = false
  userInput.value = ''
}

// 返回首页
const goBack = () => {
  router.push('/')
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (chatContainer.value) {
      chatContainer.value.scrollTop = chatContainer.value.scrollHeight
    }
  })
}

onMounted(() => {
  scrollToBottom()
})
</script>

<style lang="scss" scoped>
.interview-simulator-page {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px 0;
}

.page-card {
  border-radius: 16px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;

  h2 {
    margin: 0;
    font-size: 22px;
  }
}

.setup-section {
  padding: 40px 0;
}

.setup-form {
  max-width: 500px;
  margin: 0 auto;
}

.interview-tips {
  max-width: 500px;
  margin: 40px auto 0;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 12px;

  h4 {
    margin: 0 0 12px 0;
    color: #333;
  }

  ul {
    margin: 0;
    padding-left: 20px;

    li {
      color: #666;
      line-height: 1.8;
    }
  }
}

.interview-section {
  padding: 20px 0;
}

.interview-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #eee;
}

.chat-container {
  background: #f5f7fa;
  border-radius: 16px;
  padding: 20px;
  max-height: 500px;
  display: flex;
  flex-direction: column;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding-right: 10px;
  margin-bottom: 16px;

  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-thumb {
    background: #ccc;
    border-radius: 3px;
  }
}

.message {
  display: flex;
  margin-bottom: 16px;

  &.user {
    flex-direction: row-reverse;

    .message-bubble {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
    }
  }

  &.interviewer {
    .message-bubble {
      background: white;
      color: #333;
    }
  }
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #e0e0e0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.message-content {
  max-width: 70%;
  margin: 0 12px;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 16px;
  line-height: 1.6;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);

  &.typing {
    color: #999;
    font-size: 14px;
  }
}

.typing-dot {
  animation: typing 1s infinite;
  margin-right: 4px;

  &:nth-child(2) {
    animation-delay: 0.2s;
  }

  &:nth-child(3) {
    animation-delay: 0.4s;
  }
}

@keyframes typing {
  0%, 60%, 100% {
    opacity: 0.3;
  }
  30% {
    opacity: 1;
  }
}

.chat-input {
  margin-top: auto;
}

.chat-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 12px;
}

.result-section {
  text-align: center;
  padding: 40px 0;
}

.result-header {
  margin-bottom: 40px;

  h2 {
    margin: 0;
    color: #333;
    font-size: 28px;
  }
}

.evaluation-report {
  max-width: 600px;
  margin: 0 auto 40px;
  text-align: left;
}

.evaluation-card {
  border-radius: 12px;

  .evaluation-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .score {
      font-size: 28px;
      font-weight: 700;
      color: #667eea;
    }
  }
}

.evaluation-content {
  .evaluation-section {
    margin-bottom: 20px;

    h4 {
      margin: 0 0 8px 0;
      color: #333;
    }

    ul {
      margin: 0;
      padding-left: 20px;

      li {
        line-height: 1.8;
        color: #666;
      }
    }

    p {
      margin: 0;
      line-height: 1.8;
      color: #666;
    }
  }
}

.evaluation-loading {
  padding: 40px;
  text-align: center;

  p {
    margin: 16px 0 0 0;
    color: #666;
  }
}

.result-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
}
</style>

<style lang="scss">
// 下拉框样式
.interview-select-dropdown {
  .el-select-group__title {
    font-weight: 600;
    color: #303133;
    background-color: #f5f7fa;
    padding: 8px 12px;
    font-size: 13px;
  }

  .el-select-group__wrap:not(:last-of-type) {
    padding-bottom: 0;
  }

  .el-select-group__wrap:not(:last-of-type)::after {
    display: none;
  }

  .el-select-dropdown__item {
    padding: 8px 20px;
    height: auto;
    line-height: 1.5;

    &:hover {
      background-color: #f5f7fa;
    }

    &.is-selected {
      background-color: #ecf5ff;
      color: #667eea;
      font-weight: 500;
    }
  }
}
</style>