<template>
  <div class="career-evaluate-page">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <h2>生涯规划</h2>
          <p class="subtitle">专业的大学生职业与成长规划服务</p>
        </div>
      </template>

      <el-tabs v-model="activeTab" class="career-tabs">
        <el-tab-pane label="职业生涯规划" name="career">
          <div class="tab-content">
            <el-card class="feature-card">
              <template #header>
                <div class="card-header-title">
                  <el-icon><ChatDotRound /></el-icon>
                  <h3>AI模拟面试</h3>
                </div>
              </template>
              <div class="card-body" style="text-align: center;">
                <p class="card-description">选择目标岗位，与AI进行真实的模拟面试，提升实战能力</p>
                <div style="margin-top: 30px;">
                  <el-button type="primary" @click="goToInterview" style="width: 200px; border-radius: 8px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border: none;">
                    <el-icon><VideoPlay /></el-icon>
                    开始模拟面试
                  </el-button>
                </div>
              </div>
            </el-card>

            <el-card class="feature-card">
              <template #header>
                <div class="card-header-title">
                  <el-icon><MagicStick /></el-icon>
                  <h3>AI职业兴趣匹配测评</h3>
                </div>
              </template>
              <div class="card-body">
                <div v-if="!showCareerResults" class="test-content">
                  <div v-if="!showCareerQuestions" class="start-test-section">
                    <p class="card-description">通过简短的测评，发现您的职业兴趣和优势能力</p>
                    <div class="start-button-container">
                      <el-button type="primary" size="large" @click="startCareerTest">
                        <el-icon><Check /></el-icon>
                        开始评测
                      </el-button>
                    </div>
                  </div>
                  <div v-else class="questions-section">
                    <div class="question-card">
                      <div v-for="(question, index) in careerQuestions" :key="index" class="question-item">
                        <p class="question-text">{{ index + 1 }}. {{ question.text }}</p>
                        <el-radio-group v-model="careerAnswers[index]" class="options">
                          <el-radio v-for="option in question.options" :key="option.value" :label="option.value">
                            {{ option.label }}
                          </el-radio>
                        </el-radio-group>
                      </div>
                    </div>
                    <div class="submit-section">
                      <el-button type="primary" @click="submitCareerTest" :loading="submittingCareer" :disabled="!isAllAnswered">
                        <el-icon><Check /></el-icon>
                        提交测评
                      </el-button>
                    </div>
                  </div>
                </div>
                <div v-else class="results-content">
                  <div v-if="loadingCareer" class="loading-indicator">
                    <el-icon class="is-loading" style="font-size: 48px;"><Loading /></el-icon>
                    <h4>正在生成专属职业测评报告</h4>
                    <p style="color: #667eea; margin-top: 8px;">AI正在分析您的答题情况，请稍候...</p>
                  </div>
                  <div v-else class="results-display">
                    <h4>您的能力标签</h4>
                    <div class="ability-tags">
                      <el-tag v-for="tag in careerAbilityTags" :key="tag" effect="light" size="large">
                        #{{ tag }}
                      </el-tag>
                    </div>
                    <div class="career-result">
                      <h4>职业兴趣分析</h4>
                      <div class="result-text" v-html="sanitizeAndFormat(typingText)"></div>
                      <div v-if="isTyping" class="typing-indicator">
                        <span class="dot"></span>
                        <span class="dot"></span>
                        <span class="dot"></span>
                      </div>
                    </div>
                    <el-button type="primary" @click="resetCareerTest">
                      <el-icon><Refresh /></el-icon>
                      重新测评
                    </el-button>
                  </div>
                </div>
              </div>
            </el-card>

            <el-card class="feature-card">
              <template #header>
                <div class="card-header-title">
                  <el-icon><Document /></el-icon>
                  <h3>AI简历优化</h3>
                </div>
              </template>
              <div class="card-body">
                <div v-if="!showResumeResult" class="upload-section">
                  <p class="card-description">上传您的简历（支持图片、PDF、Word），AI智能分析并提供专业优化建议</p>
                  <div class="upload-area">
                    <el-upload
                      class="upload-demo"
                      action="#"
                      :auto-upload="false"
                      :on-change="handleResumeUpload"
                      :file-list="resumeFileList"
                      :limit="1"
                      accept=".jpg,.jpeg,.png,.pdf,.doc,.docx"
                    >
                      <el-icon class="upload-icon"><Upload /></el-icon>
                      <div class="upload-text">点击或拖拽上传简历</div>
                      <div class="upload-tip">支持 JPG、PNG、PDF、Word 文件，最大 100MB</div>
                    </el-upload>
                  </div>
                  <div class="content-input">
                    <el-input
                      v-model="resumeContent"
                      type="textarea"
                      :rows="6"
                      placeholder="或者直接粘贴简历内容（可选）"
                      maxlength="5000"
                      show-word-limit
                    />
                  </div>
                  <div class="button-section">
                    <el-button type="primary" @click="optimizeResume" :loading="optimizingResume" :disabled="!canOptimizeResume">
                      <el-icon><MagicStick /></el-icon>
                      开始AI分析
                    </el-button>
                  </div>
                </div>
                <div v-else class="resume-result">
                  <div v-if="optimizingResume" class="loading-indicator">
                    <el-icon class="is-loading" style="font-size: 48px;"><Loading /></el-icon>
                    <h4>正在解析简历+AI深度优化</h4>
                    <p style="color: #667eea; margin-top: 8px;">这可能需要几秒钟时间...</p>
                  </div>
                  <div v-else-if="resumeError" class="error-display">
                    <el-icon style="font-size: 48px; color: #F56C6C; margin-bottom: 16px;"><Warning /></el-icon>
                    <h4 style="color: #F56C6C; margin-bottom: 16px;">简历分析失败</h4>
                    <p class="error-message">{{ resumeError }}</p>
                    <el-button type="primary" @click="resetResumeOptimization" style="margin-top: 20px;">
                      <el-icon><Refresh /></el-icon>
                      重新尝试
                    </el-button>
                  </div>
                  <div v-else>
                    <h4>简历综合评分</h4>
                    <div class="resume-score">
                      <el-progress :percentage="resumeScore" :color="scoreColor" :stroke-width="20" :show-text="false" />
                      <span class="score-value">{{ resumeScore }}分</span>
                    </div>
                    <h4>简历亮点与问题诊断</h4>
                    <div class="resume-analysis">
                      <div class="result-text" v-html="sanitizeAndFormat(resumeTypingText)"></div>
                      <div v-if="isResumingTyping" class="typing-indicator">
                        <span class="dot"></span>
                        <span class="dot"></span>
                        <span class="dot"></span>
                      </div>
                    </div>
                    <h4>优化建议</h4>
                    <div class="optimization-suggestions">
                      <el-list>
                        <el-list-item v-for="(suggestion, index) in resumeSuggestions" :key="index">
                          <el-icon class="suggestion-icon"><CircleCheck /></el-icon>
                          {{ suggestion }}
                        </el-list-item>
                      </el-list>
                    </div>
                    <h4>高分改写参考</h4>
                    <div class="rewrite-examples">
                      <div class="result-text" v-html="sanitizeAndFormat(formattedResumeRewrite)"></div>
                    </div>
                    <el-button type="primary" @click="resetResumeOptimization" style="margin-top: 20px;">
                      <el-icon><Refresh /></el-icon>
                      重新上传
                    </el-button>
                  </div>
                </div>
              </div>
            </el-card>
          </div>
        </el-tab-pane>

        <el-tab-pane label="校园成长规划" name="campus">
          <div class="tab-content">
            <el-card class="feature-card">
              <template #header>
                <div class="card-header-title">
                  <el-icon><UserFilled /></el-icon>
                  <h3>校园性格&社交适配测评</h3>
                </div>
              </template>
              <div class="card-body">
                <p class="card-description">了解您的性格特点，找到最适合的校园社交方式</p>
                <div class="quick-actions">
                  <el-button type="primary" @click="startCampusTest">
                    <el-icon><Check /></el-icon>
                    开始完整测评
                  </el-button>
                  <el-button plain @click="showCampusQuick = !showCampusQuick">
                    <el-icon><MagicStick /></el-icon>
                    {{ showCampusQuick ? '收起AI快速分析' : 'AI快速分析' }}
                  </el-button>
                </div>
                <div v-if="showCampusQuick" class="quick-ai-box">
                  <el-form label-position="top">
                    <el-form-item label="你在校园社交中的主要状态">
                      <el-input v-model="campusQuick.socialStyle" placeholder="如：社交偏慢热，熟悉后很健谈" />
                    </el-form-item>
                    <el-form-item label="遇到冲突时你的处理方式">
                      <el-input v-model="campusQuick.conflictStyle" placeholder="如：先冷静，再沟通" />
                    </el-form-item>
                    <el-form-item label="近期压力来源">
                      <el-input v-model="campusQuick.stressStyle" placeholder="如：课业、人际、就业焦虑" />
                    </el-form-item>
                  </el-form>
                  <el-button type="primary" :loading="campusQuickLoading" @click="runCampusQuickAi">生成AI分析</el-button>
                  <div v-if="campusQuickResult" class="quick-ai-result">{{ campusQuickResult }}</div>
                </div>
              </div>
            </el-card>

            <el-card class="feature-card">
              <template #header>
                <div class="card-header-title">
                  <el-icon><Timer /></el-icon>
                  <h3>学习习惯与自律能力诊断</h3>
                </div>
              </template>
              <div class="card-body">
                <p class="card-description">诊断您的学习习惯，提供针对性的自律提升建议</p>
                <div class="quick-actions">
                  <el-button type="primary" @click="startStudyHabitTest">
                    <el-icon><Check /></el-icon>
                    开始完整诊断
                  </el-button>
                  <el-button plain @click="showStudyQuick = !showStudyQuick">
                    <el-icon><MagicStick /></el-icon>
                    {{ showStudyQuick ? '收起AI快速分析' : 'AI快速分析' }}
                  </el-button>
                </div>
                <div v-if="showStudyQuick" class="quick-ai-box">
                  <el-form label-position="top">
                    <el-form-item label="时间管理现状">
                      <el-input v-model="studyQuick.timeManage" placeholder="如：每天有计划，但执行不稳定" />
                    </el-form-item>
                    <el-form-item label="学习动力情况">
                      <el-input v-model="studyQuick.motivation" placeholder="如：目标感弱，容易分心" />
                    </el-form-item>
                    <el-form-item label="执行力瓶颈">
                      <el-input v-model="studyQuick.execution" placeholder="如：拖延、手机干扰、复盘不足" />
                    </el-form-item>
                  </el-form>
                  <el-button type="primary" :loading="studyQuickLoading" @click="runStudyQuickAi">生成AI分析</el-button>
                  <div v-if="studyQuickResult" class="quick-ai-result">{{ studyQuickResult }}</div>
                </div>
              </div>
            </el-card>

            <el-card class="feature-card">
              <template #header>
                <div class="card-header-title">
                  <el-icon><Calendar /></el-icon>
                  <h3>AI专属校园成长计划生成器</h3>
                </div>
              </template>
              <div class="card-body">
                <p class="card-description">根据您的情况，生成个性化的校园成长和学习计划</p>
                <el-button type="primary" @click="generateGrowthPlan">
                  <el-icon><MagicStick /></el-icon>
                  生成计划
                </el-button>
              </div>
            </el-card>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, watch, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import { careerEvaluate, analyzeResume, analyzeResumeWithFile, analyzeCampusPersonality, analyzeStudyHabits } from '@/api/index.js'
import {
  MagicStick, Document, ChatDotRound, UserFilled,
  Timer, Calendar, Upload, Check, Refresh, Loading, VideoPlay, CircleCheck, Warning
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const sanitizeAndFormat = (text) => {
  if (!text) return ''
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;')
    .replace(/\n/g, '<br>')
}

let typingTimerId = null
let resumeTypingTimerId = null

onUnmounted(() => {
  if (typingTimerId) clearInterval(typingTimerId)
  if (resumeTypingTimerId) clearInterval(resumeTypingTimerId)
})

const resolveTabFromRoute = () => (route.query.tab === 'campus' ? 'campus' : 'career')
const activeTab = ref(resolveTabFromRoute())

const careerQuestions = [
  { text: '当你面对一个新任务时，你更倾向于', options: [{ label: '制定详细计划后再开始', value: 'A' }, { label: '直接动手尝试，边做边调整', value: 'B' }, { label: '先了解其他人的经验', value: 'C' }, { label: '寻找创新的解决方案', value: 'D' }] },
  { text: '在团队合作中，你通常扮演的角色是', options: [{ label: '领导者，负责决策和协调', value: 'A' }, { label: '执行者，专注于完成具体任务', value: 'B' }, { label: '创意者，提供新想法和建议', value: 'C' }, { label: '协调者，确保团队和谐运作', value: 'D' }] },
  { text: '你最享受的工作环境是', options: [{ label: '安静、专注的独立工作环境', value: 'A' }, { label: '充满活力的团队协作环境', value: 'B' }, { label: '有明确规则和流程的结构化环境', value: 'C' }, { label: '灵活多变、充满挑战的环境', value: 'D' }] },
  { text: '你对未来职业的期望是', options: [{ label: '稳定、有保障的工作', value: 'A' }, { label: '具有挑战性和成长空间的工作', value: 'B' }, { label: '能够帮助他人、有意义的工作', value: 'C' }, { label: '高收入、高地位的工作', value: 'D' }] },
  { text: '你认为自己最擅长的是', options: [{ label: '分析和解决复杂问题', value: 'A' }, { label: '与人沟通和建立关系', value: 'B' }, { label: '组织和管理任务', value: 'C' }, { label: '创造和设计新事物', value: 'D' }] }
]

const showCareerQuestions = ref(false)
const careerAnswers = ref(new Array(careerQuestions.length).fill(''))
const showCareerResults = ref(false)
const loadingCareer = ref(false)
const submittingCareer = ref(false)
const careerAbilityTags = ref([])
const typingText = ref('')
const isTyping = ref(false)
const careerReport = ref(null)
const fullCareerReport = ref('')

const resumeFileList = ref([])
const resumeContent = ref('')
const optimizingResume = ref(false)
const resumeResult = ref(null)
const showResumeResult = ref(false)
const isResumingTyping = ref(false)
const resumeTypingText = ref('')
const resumeError = ref('')
const scoreColor = ref('#67C23A')
const resumeScore = ref(0)
const resumeSuggestions = ref([])
const fullResumeAnalysis = ref('')
const fullResumeRewrite = ref('')
const showCampusQuick = ref(false)
const campusQuickLoading = ref(false)
const campusQuickResult = ref('')
const campusQuick = ref({
  socialStyle: '',
  conflictStyle: '',
  stressStyle: ''
})
const showStudyQuick = ref(false)
const studyQuickLoading = ref(false)
const studyQuickResult = ref('')
const studyQuick = ref({
  timeManage: '',
  motivation: '',
  execution: ''
})

const isAllAnswered = computed(() => {
  return careerAnswers.value.every(answer => answer !== '')
})

const canOptimizeResume = computed(() => {
  return resumeFileList.value.length > 0 || resumeContent.value.trim().length > 0
})

const formattedCareerReport = computed(() => {
  return fullCareerReport.value.replace(/\n/g, '<br>')
})

const formattedResumeAnalysis = computed(() => {
  return fullResumeAnalysis.value.replace(/\n/g, '<br>')
})

const formattedResumeRewrite = computed(() => {
  return fullResumeRewrite.value.replace(/\n/g, '<br>')
})

const typeWriter = (text, callback) => {
  console.log('=== 开始typeWriter ===')
  console.log('text:', text)
  
  let index = 0
  typingText.value = ''
  isTyping.value = true
  
  if (typingTimerId) clearInterval(typingTimerId)
  typingTimerId = setInterval(() => {
    if (index < text.length) {
      typingText.value += text.charAt(index)
      index++
    } else {
      clearInterval(typingTimerId)
      typingTimerId = null
      isTyping.value = false
      if (callback) callback()
    }
  }, 30)
}

const startCareerTest = () => {
  showCareerQuestions.value = true
}

const submitCareerTest = async () => {
  console.log('=== 开始提交测评 ===')
  console.log('careerAnswers.value:', careerAnswers.value)
  console.log('isAllAnswered.value:', isAllAnswered.value)
  
  if (!isAllAnswered.value) {
    ElMessage.warning('请完成所有测评题目')
    return
  }
  
  submittingCareer.value = true
  loadingCareer.value = true
  showCareerResults.value = true
  
  try {
    const answersText = careerQuestions.map((q, i) => 
      `第${i + 1}题: ${q.text} - 答案: ${careerAnswers.value[i]}`
    ).join('\n')
    
    console.log('answersText:', answersText)
    
    const response = await careerEvaluate({
      major: '计算机科学与技术',
      grade: '2',
      interests: 'tech',
      content: answersText,
      answers: careerAnswers.value
    })
    
    console.log('收到API响应:', response)
    
    if (response.code === 200) {
      try {
        const data = typeof response.data === 'string' ? JSON.parse(response.data) : response.data
        console.log('解析后的data:', data)
        
        const tags = []
        if (data.advantages && Array.isArray(data.advantages)) {
          tags.push(...data.advantages.slice(0, 4))
        } else {
          tags.push(...['团队协作', '创新能力', '技术能力', '学习能力'].slice(0, 4))
        }
        careerAbilityTags.value = tags
        
        let reportText = ''
        if (data.interestTendency) {
          reportText += `【兴趣倾向】\n${data.interestTendency}\n\n`
        }
        if (data.suitableCareers && Array.isArray(data.suitableCareers)) {
          reportText += `【适合职业】\n${data.suitableCareers.join('\n')}\n\n`
        }
        if (data.advantages && Array.isArray(data.advantages)) {
          reportText += `【优势特点】\n${data.advantages.join('\n')}\n\n`
        }
        if (data.developmentSuggestions) {
          reportText += `【发展建议】\n${data.developmentSuggestions}`
        }
        
        if (!reportText) {
          reportText = '感谢您完成职业兴趣测评！根据您的答题情况，我们发现您对技术和创新有浓厚兴趣，建议关注软件开发、数据分析等方向。'
        }
        
        fullCareerReport.value = reportText
        
      } catch (e) {
        console.error('解析AI响应失败:', e)
        fullCareerReport.value = '感谢您完成职业兴趣测评！根据您的答题情况，我们发现您对技术和创新有浓厚兴趣。建议您关注软件开发、产品管理等岗位，并积极参与项目实践来提升能力。'
      }
      
      typeWriter(fullCareerReport.value)
      ElMessage.success('测评完成，分析结果已生成')
    } else {
      ElMessage.error(response.message || '测评失败')
      fullCareerReport.value = '测评服务暂时不可用，请稍后重试。'
      typeWriter(fullCareerReport.value)
    }
  } catch (error) {
    console.error('测评失败:', error)
    ElMessage.error('系统错误，请稍后重试')
    fullCareerReport.value = '系统错误，请稍后重试。'
    typeWriter(fullCareerReport.value)
  } finally {
    submittingCareer.value = false
    loadingCareer.value = false
  }
}

const resetCareerTest = () => {
  showCareerQuestions.value = false
  careerAnswers.value = new Array(careerQuestions.length).fill('')
  showCareerResults.value = false
  careerAbilityTags.value = []
  typingText.value = ''
  fullCareerReport.value = ''
  isTyping.value = false
  careerReport.value = null
}

const handleResumeUpload = (file, fileList) => {
  resumeFileList.value = fileList
  if (fileList.length > 0) {
    ElMessage.success('简历上传成功')
  }
}

const resumeTypeWriter = (text, callback) => {
  let index = 0
  resumeTypingText.value = ''
  isResumingTyping.value = true
  
  if (resumeTypingTimerId) clearInterval(resumeTypingTimerId)
  resumeTypingTimerId = setInterval(() => {
    if (index < text.length) {
      resumeTypingText.value += text.charAt(index)
      index++
    } else {
      clearInterval(resumeTypingTimerId)
      resumeTypingTimerId = null
      isResumingTyping.value = false
      if (callback) callback()
    }
  }, 20)
}

const optimizeResume = async () => {
  if (!canOptimizeResume.value) {
    ElMessage.warning('请上传简历或粘贴简历内容')
    return
  }

  optimizingResume.value = true
  showResumeResult.value = true
  resumeTypingText.value = ''
  resumeError.value = ''
  isResumingTyping.value = true
  resumeScore.value = 0

  try {
    let aiData = null

    if (resumeFileList.value.length > 0) {
      const file = resumeFileList.value[0].raw
      const response = await analyzeResumeWithFile(file)
      if (response.code === 200) {
        const payload = response.data
        aiData = typeof payload.analysis === 'string' ? JSON.parse(payload.analysis) : payload.analysis
        if (!resumeContent.value.trim() && payload.text) {
          resumeContent.value = payload.text
        }
      } else {
        resumeError.value = response.message || '简历分析失败'
        ElMessage.error(resumeError.value)
        isResumingTyping.value = false
        return
      }
    } else {
      const contentToAnalyze = resumeContent.value.trim()
      const response = await analyzeResume({ content: contentToAnalyze })
      if (response.code === 200) {
        aiData = typeof response.data === 'string' ? JSON.parse(response.data) : response.data
      } else {
        resumeError.value = response.message || '简历分析失败，请稍后重试'
        ElMessage.error(resumeError.value)
        isResumingTyping.value = false
        return
      }
    }

    try {
      resumeResult.value = aiData

      if (aiData.score) {
        resumeScore.value = aiData.score
        if (aiData.score >= 80) scoreColor.value = '#67C23A'
        else if (aiData.score >= 60) scoreColor.value = '#E6A23C'
        else scoreColor.value = '#F56C6C'
      }

      fullResumeAnalysis.value = aiData.analysis || 'AI已完成对您简历的分析，建议您突出个人核心优势和项目经验，量化工作成果，使用具体数据，优化简历格式，保持整洁美观，并根据目标岗位定制简历内容。'

      resumeSuggestions.value = aiData.suggestions && Array.isArray(aiData.suggestions)
        ? aiData.suggestions
        : [
            '建议1：突出个人核心优势和项目经验',
            '建议2：量化工作成果，使用具体数据',
            '建议3：优化简历格式，保持整洁美观',
            '建议4：根据目标岗位定制简历内容'
          ]

      fullResumeRewrite.value = aiData.rewriteExample || '【改写前】\n负责项目开发\n\n【改写后】\n主导完成3个核心项目的开发与上线，提升系统性能30%，节约成本20%'

    } catch (e) {
      console.error('解析简历分析结果失败:', e)
      resumeScore.value = 70
      scoreColor.value = '#E6A23C'
      fullResumeAnalysis.value = '简历分析完成。建议您进一步突出个人核心优势和项目经验，量化工作成果，使用具体数据来展示您的能力。'
      resumeSuggestions.value = [
        '建议1：突出个人核心优势和项目经验',
        '建议2：量化工作成果，使用具体数据',
        '建议3：优化简历格式，保持整洁美观',
        '建议4：根据目标岗位定制简历内容'
      ]
      fullResumeRewrite.value = '【改写前】\n负责项目开发\n\n【改写后】\n主导完成3个核心项目的开发与上线，提升系统性能30%，节约成本20%'
    }

    resumeTypeWriter(fullResumeAnalysis.value)
    ElMessage.success('简历优化完成')
  } catch (error) {
    console.error('简历优化失败:', error)
    resumeError.value = error.message || '系统错误，请稍后重试'
    ElMessage.error(resumeError.value)
    isResumingTyping.value = false
  } finally {
    optimizingResume.value = false
  }
}

const resetResumeOptimization = () => {
  resumeFileList.value = []
  resumeContent.value = ''
  resumeResult.value = null
  resumeError.value = ''
  showResumeResult.value = false
  isResumingTyping.value = false
  resumeTypingText.value = ''
  resumeScore.value = 0
  resumeSuggestions.value = []
  fullResumeAnalysis.value = ''
  fullResumeRewrite.value = ''
}

const startCampusTest = () => { router.push('/ai/campus-personality-test') }
const startStudyHabitTest = () => { router.push('/ai/study-habit-test') }
const goToInterview = () => { router.push('/ai/interview-simulator') }
const generateGrowthPlan = () => { router.push('/ai/growth-plan-generator') }

const parseAiPayload = (payload) => {
  if (!payload) return ''
  if (typeof payload === 'string') {
    try {
      const parsed = JSON.parse(payload)
      return parsed.analysis || parsed.result || payload
    } catch (e) {
      return payload
    }
  }
  return payload.analysis || payload.result || JSON.stringify(payload)
}

const runCampusQuickAi = async () => {
  const answers = [campusQuick.value.socialStyle, campusQuick.value.conflictStyle, campusQuick.value.stressStyle].map(item => String(item || '').trim()).filter(Boolean)
  if (answers.length === 0) {
    ElMessage.warning('请先输入你的性格与社交情况')
    return
  }
  campusQuickLoading.value = true
  try {
    const res = await analyzeCampusPersonality({ answers })
    if (res.code === 200) {
      campusQuickResult.value = parseAiPayload(res.data)
      ElMessage.success('校园性格AI分析完成')
    }
  } catch (e) {
    ElMessage.error('校园性格AI分析失败')
  } finally {
    campusQuickLoading.value = false
  }
}

const runStudyQuickAi = async () => {
  const answers = [studyQuick.value.timeManage, studyQuick.value.motivation, studyQuick.value.execution].map(item => String(item || '').trim()).filter(Boolean)
  if (answers.length === 0) {
    ElMessage.warning('请先输入你的学习习惯情况')
    return
  }
  studyQuickLoading.value = true
  try {
    const res = await analyzeStudyHabits({ answers })
    if (res.code === 200) {
      studyQuickResult.value = parseAiPayload(res.data)
      ElMessage.success('学习习惯AI分析完成')
    }
  } catch (e) {
    ElMessage.error('学习习惯AI分析失败')
  } finally {
    studyQuickLoading.value = false
  }
}

watch(() => route.query.tab, () => {
  const nextTab = resolveTabFromRoute()
  if (activeTab.value !== nextTab) activeTab.value = nextTab
})

watch(activeTab, (value) => {
  const tab = value === 'campus' ? 'campus' : 'career'
  if (route.query.tab !== tab) {
    router.replace({ query: { ...route.query, tab } })
  }
  document.title = `${tab === 'campus' ? '校园成长计划' : '职业生涯规划'} - 校园智友`
}, { immediate: true })
</script>

<style scoped>
.career-evaluate-page { min-height: 100vh; padding: 20px; background-color: #f5f7fa; }
.page-card { max-width: 1000px; margin: 0 auto; box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1); border-radius: 16px; }
.card-header { text-align: center; }
.card-header h2 { margin: 0 0 10px 0; color: #303133; font-size: 24px; font-weight: 600; }
.subtitle { margin: 0; color: #606266; font-size: 14px; }
.career-tabs { margin-top: 20px; }
.tab-content { padding: 20px 0; }
.feature-card { margin-bottom: 24px; border-radius: 12px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08); transition: all 0.3s ease; }
.feature-card:hover { box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12); transform: translateY(-2px); }
.card-header-title { display: flex; align-items: center; gap: 10px; }
.card-header-title h3 { margin: 0; color: #303133; font-size: 18px; font-weight: 600; }
.card-body { padding: 24px; }
.card-description { margin: 0 0 20px 0; color: #606266; line-height: 1.6; }
.test-content { min-height: 300px; }
.start-test-section { display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 60px 20px; text-align: center; }
.start-button-container { margin-top: 30px; }
.questions-section { margin-top: 20px; }
.question-card { margin: 20px 0; padding: 20px; background: #f8f9fa; border-radius: 10px; }
.question-item { margin-bottom: 24px; }
.question-text { margin: 0 0 12px 0; font-weight: 500; color: #303133; font-size: 16px; }
.options { display: flex; flex-direction: column; gap: 10px; }
.submit-section { margin-top: 30px; text-align: center; }
.results-content { min-height: 300px; }
.loading-indicator { display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 80px 0; color: #667eea; font-size: 16px; text-align: center; }
.loading-indicator h4 { margin: 0 0 8px 0; color: #303133; font-size: 18px; font-weight: 600; }
.loading-indicator p { margin: 0; color: #667eea; font-size: 14px; }
.error-display { display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 80px 0; text-align: center; }
.error-message { color: #606266; font-size: 14px; line-height: 1.6; max-width: 400px; }
.results-display { padding: 20px 0; }
.results-display h4 { margin: 0 0 16px 0; color: #303133; font-size: 16px; font-weight: 600; }
.ability-tags { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 24px; }
.ability-tags .el-tag { background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%); border: 1px solid rgba(102, 126, 234, 0.3); color: #667eea; font-size: 14px; padding: 6px 16px; border-radius: 20px; }
.career-result { margin-bottom: 24px; padding: 20px; background: #f8f9fa; border-radius: 10px; }
.result-text { margin: 0; line-height: 1.8; color: #606266; white-space: pre-wrap; }
.upload-section { margin-bottom: 24px; }
.upload-area { border: 2px dashed #d9d9d9; border-radius: 10px; padding: 40px 20px; text-align: center; transition: all 0.3s ease; background: #fafafa; }
.upload-area:hover { border-color: #667eea; background: rgba(102, 126, 234, 0.05); }
.upload-icon { font-size: 48px; color: #d9d9d9; margin-bottom: 16px; transition: color 0.3s ease; }
.upload-area:hover .upload-icon { color: #667eea; }
.upload-text { font-size: 16px; color: #606266; margin-bottom: 8px; }
.upload-tip { font-size: 12px; color: #909399; }
.button-section { text-align: center; margin-top: 20px; }
.content-input { margin-top: 20px; margin-bottom: 20px; }
.quick-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin: 12px 0 10px;
}
.quick-ai-box {
  margin-top: 12px;
  padding: 14px;
  border-radius: 12px;
  background: rgba(102, 126, 234, 0.06);
  border: 1px solid rgba(102, 126, 234, 0.2);
}
.quick-ai-result {
  margin-bottom: 12px;
  padding: 12px;
  border-radius: 10px;
  background: rgba(102, 126, 234, 0.08);
  color: #4b5563;
  line-height: 1.65;
  white-space: pre-wrap;
}
.suggestion-icon { margin-right: 10px; color: #67C23A; font-size: 16px; }
.typing-indicator { display: flex; align-items: center; gap: 4px; margin-top: 10px; }
.typing-indicator .dot { width: 8px; height: 8px; border-radius: 50%; background-color: #667eea; animation: typing 1.4s infinite ease-in-out both; }
.typing-indicator .dot:nth-child(1) { animation-delay: -0.32s; }
.typing-indicator .dot:nth-child(2) { animation-delay: -0.16s; }
@keyframes typing { 0%, 80%, 100% { transform: scale(0); } 40% { transform: scale(1); } }
.el-button { transition: all 0.3s ease; border-radius: 8px; }
.el-button:hover { transform: translateY(-1px); box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3); }
.el-tabs__header { margin-bottom: 24px; }
.el-tabs__item { font-size: 16px; padding: 0 24px; height: 48px; line-height: 48px; }
.el-tabs__item.is-active { color: #667eea; font-weight: 600; }
.el-tabs__active-bar { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); height: 3px; border-radius: 3px; }
.resume-result { padding: 20px 0; }
.resume-score { position: relative; margin-bottom: 24px; }
.score-value { position: absolute; right: 0; top: 0; font-size: 16px; font-weight: 600; color: #667eea; }
.resume-analysis { margin-bottom: 24px; padding: 20px; background: #f8f9fa; border-radius: 10px; }
.optimization-suggestions { margin-bottom: 24px; }
.optimization-suggestions .el-list { background: #f8f9fa; border-radius: 10px; overflow: hidden; }
.optimization-suggestions .el-list-item { border-bottom: 1px solid #e9ecef; padding: 12px 16px; }
.optimization-suggestions .el-list-item:last-child { border-bottom: none; }
.rewrite-examples { margin-bottom: 24px; padding: 20px; background: #f8f9fa; border-radius: 10px; }
</style>