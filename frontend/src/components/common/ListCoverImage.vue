<template>
  <div class="list-cover-image">
    <el-image
      v-if="displayImage"
      :src="displayImage"
      fit="cover"
      class="cover-image"
      :preview-src-list="previewImages"
      preview-teleported
    >
      <template #error>
        <div class="fallback">
          <el-icon><Picture /></el-icon>
        </div>
      </template>
    </el-image>
    <div v-else class="fallback">
      <el-icon><Picture /></el-icon>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Picture } from '@element-plus/icons-vue'
import { BACKEND_HOST_PREFIX } from '@/config/backend'

const props = defineProps({
  images: {
    type: [Array, String],
    default: () => []
  },
  placeholder: {
    type: String,
    default: ''
  }
})

const normalizeUrl = (url) => {
  if (!url || typeof url !== 'string') return ''
  return url.trim()
    .replace('http://localhost:', BACKEND_HOST_PREFIX)
    .replace('http://127.0.0.1:', BACKEND_HOST_PREFIX)
}

const parsedImages = computed(() => {
  const source = props.images
  if (Array.isArray(source)) {
    return source.map(normalizeUrl).filter(Boolean)
  }
  if (typeof source === 'string' && source.trim()) {
    const raw = source.trim()
    try {
      const json = JSON.parse(raw)
      if (Array.isArray(json)) return json.map(normalizeUrl).filter(Boolean)
    } catch (e) {
      // noop
    }
    if (raw.includes(',')) {
      return raw.split(',').map(item => normalizeUrl(item)).filter(Boolean)
    }
    return [normalizeUrl(raw)].filter(Boolean)
  }
  return []
})

const previewImages = computed(() => parsedImages.value)
const displayImage = computed(() => parsedImages.value[0] || normalizeUrl(props.placeholder))
</script>

<style scoped lang="scss">
.list-cover-image {
  width: 100%;
  aspect-ratio: 16 / 10;
  border-radius: 14px;
  overflow: hidden;
  background: rgba(148, 163, 184, 0.12);
}

.cover-image {
  width: 100%;
  height: 100%;
}

.fallback {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-muted);
  font-size: 28px;
}
</style>
