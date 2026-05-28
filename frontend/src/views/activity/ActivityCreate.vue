<template>
  <div class="activity-create-page">
    <div class="page-header">
      <el-button text @click="$router.push('/activities')"><el-icon><ArrowLeft /></el-icon> 返回列表</el-button>
    </div>

    <div class="form-card el-card">
      <h2>{{ isEdit ? '编辑活动' : '发起活动' }}</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="活动标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入活动标题" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="活动描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="详细介绍活动内容、注意事项等" />
        </el-form-item>
        <el-form-item label="封面图片">
          <el-upload :http-request="handleUpload" :show-file-list="false" accept="image/*">
            <div v-if="form.coverImage" class="cover-preview">
              <img :src="form.coverImage" alt="cover" />
              <div class="cover-overlay"><el-icon><Edit /></el-icon> 更换</div>
            </div>
            <el-button v-else><el-icon><Plus /></el-icon> 上传封面</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="活动地点" prop="location">
          <el-input v-model="form.location" placeholder="如：图书馆学术报告厅" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择开始时间" value-format="YYYY-MM-DD HH:mm:ss" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择结束时间" value-format="YYYY-MM-DD HH:mm:ss" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="报名截止">
              <el-date-picker v-model="form.signupDeadline" type="datetime" placeholder="选择截止时间" value-format="YYYY-MM-DD HH:mm:ss" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="人数上限">
              <el-input-number v-model="form.maxParticipants" :min="0" :max="9999" />
              <span class="hint-text">0 表示不限人数</span>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="类型">
              <el-radio-group v-model="form.type">
                <el-radio value="activity">活动</el-radio>
                <el-radio value="club">社团</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类">
              <el-select v-model="form.category">
                <el-option label="学术" value="学术" />
                <el-option label="文体" value="文体" />
                <el-option label="志愿" value="志愿" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="联系方式">
          <el-input v-model="form.contact" placeholder="如：微信号、QQ号或邮箱" />
        </el-form-item>

        <el-form-item class="submit-row">
          <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting">
            {{ isEdit ? '保存修改' : '发起活动' }}
          </el-button>
          <el-button size="large" @click="$router.push('/activities')">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Edit, Plus } from '@element-plus/icons-vue'
import { createActivity, updateActivity, getActivityDetail, uploadFile } from '@/api'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const isEdit = ref(false)

const form = reactive({
  id: null,
  title: '',
  description: '',
  coverImage: '',
  location: '',
  startTime: '',
  endTime: '',
  signupDeadline: '',
  maxParticipants: 0,
  type: 'activity',
  category: '其他',
  contact: ''
})

const rules = {
  title: [{ required: true, message: '请输入活动标题', trigger: 'blur' }],
  location: [{ required: true, message: '请输入活动地点', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

const buildPayload = () => {
  const payload = {
    title: form.title,
    description: form.description || null,
    coverImage: form.coverImage || null,
    location: form.location,
    startTime: form.startTime,
    endTime: form.endTime,
    signupDeadline: form.signupDeadline || null,
    maxParticipants: form.maxParticipants,
    type: form.type,
    category: form.category,
    contact: form.contact || null
  }
  if (isEdit.value) {
    payload.id = form.id
  }
  return payload
}

const getErrorMessage = (error) => {
  return error?.response?.data?.message || error?.message || '操作失败'
}

const handleUpload = async (options) => {
  try {
    const res = await uploadFile(options.file)
    if (res.code === 200 && res.data) {
      form.coverImage = res.data.url || res.data
      ElMessage.success('上传成功')
    }
  } catch (e) {
    ElMessage.error('上传失败')
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEdit.value) {
      const res = await updateActivity(form.id, buildPayload())
      if (res.code === 200) {
        ElMessage.success('更新成功')
        router.push(`/activities/detail/${form.id}`)
      } else {
        ElMessage.error(res.message || '更新失败')
      }
    } else {
      const res = await createActivity(buildPayload())
      if (res.code === 200) {
        ElMessage.success('创建成功')
        router.push(`/activities/detail/${res.data.id}`)
      } else {
        ElMessage.error(res.message || '创建失败')
      }
    }
  } catch (e) {
    ElMessage.error(getErrorMessage(e))
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  const editId = route.query.id
  if (editId) {
    isEdit.value = true
    try {
      const res = await getActivityDetail(editId)
      if (res.code === 200) {
        const a = res.data.activity
        Object.assign(form, {
          id: a.id,
          title: a.title || '',
          description: a.description || '',
          coverImage: a.coverImage || '',
          location: a.location || '',
          startTime: a.startTime || '',
          endTime: a.endTime || '',
          signupDeadline: a.signupDeadline || '',
          maxParticipants: a.maxParticipants || 0,
          type: a.type || 'activity',
          category: a.category || '其他',
          contact: a.contact || ''
        })
      }
    } catch (e) {}
  }
})
</script>

<style lang="scss" scoped>
.activity-create-page {
  max-width: 700px;
  margin: 0 auto;
}

.page-header { margin-bottom: 16px; }

.form-card {
  padding: 28px 32px;

  h2 { margin: 0 0 24px 0; font-size: 20px; }
}

.cover-preview {
  width: 200px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
  cursor: pointer;

  img { width: 100%; height: 100%; object-fit: cover; }

  .cover-overlay {
    position: absolute;
    inset: 0;
    background: rgba(0,0,0,0.4);
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 13px;
    gap: 4px;
    opacity: 0;
    transition: opacity var(--transition-fast);
  }

  &:hover .cover-overlay { opacity: 1; }
}

.hint-text {
  margin-left: 8px;
  font-size: 12px;
  color: var(--text-muted);
}

.submit-row {
  margin-top: 24px;

  :deep(.el-form-item__content) {
    display: flex;
    gap: 12px;
  }
}

@media (max-width: 768px) {
  .form-card { padding: 20px 16px; }
}
</style>
