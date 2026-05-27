<template>
  <div class="material-publish-page">
    <el-card class="publish-card">
      <template #header>
        <div class="card-header">
          <h2>发布学习资料</h2>
        </div>
      </template>

      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="资料标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入资料标题" maxlength="100" show-word-limit />
        </el-form-item>

        <el-form-item label="资料描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请描述资料内容..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="上传文件" prop="file">
          <div class="upload-container">
            <el-upload
              action="#"
              :auto-upload="false"
              :on-change="handleFileChange"
              :on-remove="handleFileRemove"
              :file-list="fileList"
              :limit="1"
              accept=".pdf,.docx,.pptx"
            >
              <el-button type="primary">
                <el-icon><Upload /></el-icon>
                选择文件
              </el-button>
              <template #tip>
                <div class="upload-tip">
                  支持 PDF、Word、PowerPoint 格式，文件大小不超过 50MB
                </div>
              </template>
            </el-upload>
          </div>
        </el-form-item>

        <el-form-item label="封面图片">
          <div class="upload-container">
            <el-upload
              action="#"
              :auto-upload="false"
              :on-change="handleCoverChange"
              :on-remove="handleCoverRemove"
              :file-list="coverFileList"
              :limit="1"
              accept=".jpg,.jpeg,.png,.webp,.gif"
              list-type="picture-card"
            >
              <el-icon><Upload /></el-icon>
            </el-upload>
            <div class="upload-tip">
              可选，不上传时将自动生成默认封面（支持 JPG/PNG/WebP/GIF，10MB 以内）
            </div>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submit" :loading="submitting">
            发布资料
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { uploadMaterialFile, uploadFile as uploadCoverFile, createMaterial } from '@/api'
import { ElMessage } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const fileList = ref([])
const coverFileList = ref([])

const form = reactive({
  title: '',
  description: '',
  file: null,
  coverImageFile: null,
  coverImage: ''
})

const rules = {
  title: [{ required: true, message: '请输入资料标题', trigger: 'blur' }],
  description: [{ required: true, message: '请输入资料描述', trigger: 'blur' }],
  file: [{ required: true, message: '请上传文件', trigger: 'blur' }]
}

const getFilenameWithoutExtension = (filename) => {
  if (!filename || typeof filename !== 'string') return ''
  return filename.replace(/\.[^/.]+$/, '').trim()
}

const handleFileChange = (file, uploadFiles) => {
  fileList.value = uploadFiles
  form.file = file.raw
  const parsedTitle = getFilenameWithoutExtension(file?.name || '')
  if (parsedTitle) {
    form.title = parsedTitle
  }
}

const handleFileRemove = (file, uploadFiles) => {
  fileList.value = uploadFiles
  form.file = null
}

const handleCoverChange = (file, fileList) => {
  coverFileList.value = fileList
  form.coverImageFile = file.raw
}

const handleCoverRemove = (file, fileList) => {
  coverFileList.value = fileList
  form.coverImageFile = null
  form.coverImage = ''
}

const submit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    // 上传文件
    ElMessage.info('正在上传文件...')
    const uploadRes = await uploadMaterialFile(form.file)
    if (uploadRes.code !== 200) {
      ElMessage.error('文件上传失败')
      return
    }

    const fileInfo = uploadRes.data

    if (form.coverImageFile) {
      ElMessage.info('正在上传封面...')
      const coverRes = await uploadCoverFile(form.coverImageFile)
      if (coverRes.code !== 200 || !coverRes.data?.url) {
        ElMessage.error('封面上传失败')
        return
      }
      form.coverImage = coverRes.data.url
    }
    
    // 创建资料
    const createRes = await createMaterial({
      title: form.title,
      description: form.description,
      filename: fileInfo.filename,
      fileUrl: fileInfo.fileUrl,
      fileType: fileInfo.fileType,
      fileSize: fileInfo.fileSize,
      coverImage: form.coverImage || ''
    })

    if (createRes.code === 200) {
      ElMessage.success('发布成功')
      router.push('/material')
    } else {
      ElMessage.error('发布失败')
    }
  } catch (e) {
    console.error('发布失败', e)
    ElMessage.error('发布失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
.material-publish-page {
  padding: 20px 0;
}

.publish-card {
  border-radius: 16px;

  .card-header {
    h2 {
      font-size: 20px;
      font-weight: 600;
      color: #333;
    }
  }
}

.upload-container {
  .upload-tip {
    font-size: 12px;
    color: #999;
    margin-top: 8px;
  }
}
</style>