<template>
  <el-card v-loading="commentsLoading" class="detail-comment-block" :class="variantClass">
    <div class="comment-head">
      <h3>评论 ({{ displayTotal }})</h3>
      <el-radio-group v-if="showSort" v-model="commentSort" size="small">
        <el-radio-button label="time">最新</el-radio-button>
        <el-radio-button label="hot">最热</el-radio-button>
      </el-radio-group>
    </div>

    <div class="comment-input" v-if="userStore.isLoggedIn">
      <el-input
        v-model="commentContent"
        type="textarea"
        :rows="3"
        :maxlength="500"
        show-word-limit
        placeholder="写下你的评论..."
        @keydown="handleCommentInputKeydown"
      />
      <div class="comment-actions">
        <el-button type="primary" @click="submitComment" :loading="submitting">
          发表评论
        </el-button>
      </div>
    </div>
    <div class="login-tip" v-else>
      <el-button type="primary" @click="goToLogin">登录后评论</el-button>
    </div>

    <div v-if="!commentsLoading" class="comment-list">
      <div v-for="comment in sortedRoots" :key="comment.id" :id="`comment-anchor-${comment.id}`" class="comment-item">
        <div class="avatar-wrap" @click.stop="goToUserProfile(comment.userId)">
          <el-avatar :size="40" :src="avatarOf(comment)" />
        </div>
        <div class="comment-content">
          <div class="comment-header">
            <span class="comment-author username-link" @click="goToUserProfile(comment.userId)">
              {{ labelOf(comment) }}
            </span>
          </div>
          <p class="comment-text">
            {{ shouldFoldText(comment.content, comment.id) ? `${truncateText(comment.content)}...` : comment.content }}
          </p>
          <div class="comment-meta-row">
            <span class="comment-time-precise">{{ formatDateTime(comment.createTime) }}</span>
            <el-button
              v-if="userStore.isLoggedIn"
              type="info"
              size="small"
              text
              class="action-btn like-btn"
              :loading="Boolean(commentLikeLoadingMap[comment.id])"
              :class="{ liked: Boolean(comment.liked), 'like-flash': Boolean(commentLikeFlashMap[comment.id]) }"
              @click="toggleCommentLike(comment)"
            >
              {{ comment.liked ? '♥' : '♡' }} {{ Number(comment.likeCount || 0) }}
            </el-button>
            <el-button
              v-if="userStore.isLoggedIn"
              type="info"
              size="small"
              text
              class="action-btn"
              @click="showReplyInput(comment)"
            >
              回复
            </el-button>
            <el-button
              v-if="canDeleteRow(comment)"
              type="danger"
              size="small"
              text
              class="action-btn danger-btn"
              @click="handleDeleteComment(comment.id)"
            >
              删除
            </el-button>
          </div>
          <el-button
            v-if="shouldShowExpandText(comment.content)"
            class="text-expand-btn"
            type="info"
            text
            @click="toggleTextExpand(comment.id)"
          >
            {{ isTextExpanded(comment.id) ? '收起全文' : '展开全文' }}
          </el-button>

          <div v-if="comment.replies && comment.replies.length" class="reply-list">
            <TransitionGroup name="reply-fade" tag="div" class="reply-anim">
              <div
                v-for="reply in getVisibleReplies(comment)"
                :key="reply.id"
                :id="`comment-anchor-${reply.id}`"
                class="reply-item"
                :style="replyItemStyle(reply)"
              >
                <div class="avatar-wrap" @click.stop="goToUserProfile(reply.userId)">
                  <el-avatar :size="32" :src="avatarOf(reply)" />
                </div>
                <div class="reply-content">
                  <div class="reply-header">
                    <span class="reply-author username-link" @click="goToUserProfile(reply.userId)">
                      {{ labelOf(reply) }}
                    </span>
                    <span v-if="reply.replyNickname" class="reply-to"> 回复 @{{ reply.replyNickname }} </span>
                  </div>
                  <p class="reply-text">
                    {{ shouldFoldText(reply.content, reply.id) ? `${truncateText(reply.content)}...` : reply.content }}
                  </p>
                  <div class="reply-meta-row">
                    <span class="reply-time-precise">{{ formatDateTime(reply.createTime) }}</span>
                    <el-button
                      v-if="userStore.isLoggedIn"
                      type="info"
                      size="small"
                      text
                      class="action-btn like-btn"
                      :loading="Boolean(commentLikeLoadingMap[reply.id])"
                      :class="{ liked: Boolean(reply.liked), 'like-flash': Boolean(commentLikeFlashMap[reply.id]) }"
                      @click="toggleCommentLike(reply)"
                    >
                      {{ reply.liked ? '♥' : '♡' }} {{ Number(reply.likeCount || 0) }}
                    </el-button>
                    <el-button
                      v-if="userStore.isLoggedIn"
                      type="info"
                      size="small"
                      text
                      class="action-btn"
                      @click="showReplyInput(comment, reply)"
                    >
                      回复
                    </el-button>
                    <el-button
                      v-if="canDeleteRow(reply)"
                      type="danger"
                      size="small"
                      text
                      class="action-btn danger-btn"
                      @click="handleDeleteComment(reply.id)"
                    >
                      删除
                    </el-button>
                  </div>
                  <el-button
                    v-if="shouldShowExpandText(reply.content)"
                    class="text-expand-btn"
                    type="info"
                    text
                    @click="toggleTextExpand(reply.id)"
                  >
                    {{ isTextExpanded(reply.id) ? '收起全文' : '展开全文' }}
                  </el-button>
                </div>
              </div>
            </TransitionGroup>
            <div v-if="shouldShowFoldButton(comment)" class="reply-toggle-wrap">
              <el-button type="info" text class="reply-toggle-btn" @click="toggleReplyExpand(comment.id)">
                <span class="reply-toggle-line"></span>
                {{ isReplyExpanded(comment.id) ? '收起回复' : `展开${(comment.replies || []).length}条回复` }}
              </el-button>
            </div>
          </div>
          <div v-if="replyingTo === comment.id" class="reply-input">
            <el-input
              v-model="replyContent"
              type="textarea"
              :rows="2"
              :maxlength="500"
              show-word-limit
              :placeholder="replyTargetName ? `回复 ${replyTargetName}…` : '写下回复内容…'"
              @keydown="handleReplyInputKeydown"
            />
            <div class="reply-actions">
              <el-button size="small" @click="cancelReply">取消</el-button>
              <el-button
                type="primary"
                size="small"
                :loading="replying"
                @click="submitReply"
              >
                发送回复
              </el-button>
            </div>
          </div>
        </div>
      </div>
      <AppEmpty v-if="!rootList.length" description="暂无评论，快来抢沙发吧！" />
    </div>
  </el-card>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getCommentList, createComment, replyComment, deleteComment, likeComment } from '@/api'
import { goToLogin } from '@/utils/auth'
import { normalizeAvatar } from '@/utils/avatar'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import AppEmpty from '@/components/common/AppEmpty.vue'

const props = defineProps({
  targetType: { type: String, required: true },
  targetId: { type: [String, Number], required: true },
  /** post 详情卡用 'post' 样式，商品用 'goods'，保持原页面外观 */
  variant: { type: String, default: 'post' },
  showSort: { type: Boolean, default: true },
  /** 详情接口里的评论数（与接口对齐） */
  externalTotal: { type: Number, default: 0 },
  focusCommentId: { type: [String, Number], default: null }
})

const emit = defineEmits(['update:total', 'refetched'])

const router = useRouter()
const userStore = useUserStore()

const commentsLoading = ref(true)
const rootList = ref([])
const allFlat = ref([])
const commentContent = ref('')
const submitting = ref(false)
const replyingTo = ref(null)
const replyContent = ref('')
const replying = ref(false)
const replyParentId = ref(null)
const replyTargetName = ref('')
const commentSort = ref('time')
const replyExpandMap = ref({})
const textExpandMap = ref({})
const commentLikeLoadingMap = ref({})
const commentLikeFlashMap = ref({})
const commentLikeActionAtMap = ref({})
const lastSubmit = ref(0)
const lastReplySubmit = ref(0)
const REPLY_FOLD_AT = 3
const REPLY_FOLD_WINDOW = 2
const submitGapMs = 1200
const COMMENT_TEXT_FOLD_LENGTH = 180

const variantClass = computed(() =>
  props.variant === 'goods' ? 'is-goods' : 'is-post'
)

const getFoldStorageKey = () => `cm-reply-${props.targetType}-${props.targetId}`

const loadReplyExpand = () => {
  try {
    const raw = localStorage.getItem(getFoldStorageKey())
    replyExpandMap.value = raw ? JSON.parse(raw) : {}
  } catch {
    replyExpandMap.value = {}
  }
}

const saveReplyExpand = () => {
  try {
    localStorage.setItem(getFoldStorageKey(), JSON.stringify(replyExpandMap.value || {}))
  } catch {
    // ignore
  }
}

const isReplyExpanded = (id) => Boolean(replyExpandMap.value?.[id])
const toggleReplyExpand = (id) => {
  replyExpandMap.value = { ...replyExpandMap.value, [id]: !isReplyExpanded(id) }
  saveReplyExpand()
}
const isTextExpanded = (id) => Boolean(textExpandMap.value?.[id])
const toggleTextExpand = (id) => {
  textExpandMap.value = { ...textExpandMap.value, [id]: !isTextExpanded(id) }
}
const shouldShowExpandText = (text) => String(text || '').trim().length > COMMENT_TEXT_FOLD_LENGTH
const shouldFoldText = (text, id) => shouldShowExpandText(text) && !isTextExpanded(id)
const truncateText = (text) => String(text || '').trim().slice(0, COMMENT_TEXT_FOLD_LENGTH)

const getSortTime = (c) => new Date(c?.createTime || 0).getTime()
const replyTimeComparator = (a, b) => getSortTime(a) - getSortTime(b)
const commentComparator = (a, b) => {
  if (props.showSort && commentSort.value === 'hot') {
    const likeDiff = Number(b.likeCount || 0) - Number(a.likeCount || 0)
    if (likeDiff !== 0) return likeDiff
  }
  return getSortTime(b) - getSortTime(a)
}

const sortedRoots = computed(() => [...rootList.value].sort(commentComparator))

const displayTotal = computed(() => {
  if (allFlat.value && allFlat.value.length) return allFlat.value.length
  return Number(props.externalTotal) || 0
})

const currentUid = () => {
  if (userStore.userInfo?.id != null) return Number(userStore.userInfo.id)
  const rawUid = localStorage.getItem('userId')
  if (rawUid != null && rawUid !== '') return Number(rawUid)
  try {
    const rawUser = localStorage.getItem('userInfo')
    const parsed = rawUser ? JSON.parse(rawUser) : null
    if (parsed?.id != null) return Number(parsed.id)
  } catch {
    // ignore
  }
  return null
}
const rowUid = (row) => {
  if (!row) return null
  const uid = row.userId ?? row.user_id
  return uid == null ? null : Number(uid)
}

const canDeleteRow = (row) => {
  if (!row) return false
  if (!userStore.isLoggedIn) return false
  return currentUid() != null && rowUid(row) === currentUid()
}

const labelOf = (c) => c?.nickname || c?.username || '用户'
const pickAvatar = (c) => {
  const direct = c?.userAvatar || c?.user_avatar || c?.avatar
  if (direct) return direct
  const uid = currentUid()
  if (uid != null && Number(c?.userId) === uid) {
    return userStore.userInfo?.avatar || ''
  }
  return ''
}

const avatarOf = (c) => normalizeAvatar(pickAvatar(c))

const formatDateTime = (t) => {
  if (t == null) return '—'
  return dayjs(t).format('YYYY-MM-DD HH:mm:ss')
}

const goToUserProfile = (userId) => {
  const uid = userId == null ? null : Number(userId)
  if (!Number.isFinite(uid) || uid <= 0) return
  router.push({ name: 'UserProfile', params: { id: String(uid) } })
}

const buildTree = (allComments) => {
  const all = allComments || []
  allFlat.value = all
  const getIdNum = (item) => Number(item?.id ?? 0)
  const getParentIdNum = (item) => Number(item?.parentId ?? item?.parent_id ?? 0)
  const normalized = all.map((item) => ({
    ...item,
    _idNum: getIdNum(item),
    _parentIdNum: getParentIdNum(item)
  }))
  const idSet = new Set(normalized.map((item) => item._idNum).filter((id) => id > 0))
  for (const item of normalized) {
    if (item._parentIdNum > 0 && !idSet.has(item._parentIdNum)) {
      item._parentIdNum = 0
    }
  }
  const rootComments = normalized.filter((c) => Number(c._parentIdNum || 0) <= 0)
  const childMap = new Map()
  normalized.forEach((item) => {
    const p = Number(item._parentIdNum || 0)
    if (!childMap.has(p)) childMap.set(p, [])
    childMap.get(p).push(item)
  })
  const collectReplies = (parentId, depth, visited) => {
    const direct = [...(childMap.get(Number(parentId)) || [])].sort(replyTimeComparator)
    const out = []
    for (const child of direct) {
      if (visited.has(child.id)) continue
      visited.add(child.id)
      out.push({ ...child, _depth: depth })
      out.push(...collectReplies(child.id, depth + 1, visited))
    }
    return out
  }
  return rootComments.map((comment) => ({
    ...comment,
    replies: collectReplies(comment.id, 1, new Set())
  }))
}

const fetchComments = async () => {
  commentsLoading.value = true
  try {
    const sort = props.showSort ? commentSort.value : 'time'
    const res = await getCommentList(props.targetType, props.targetId, sort)
    if (res.code === 200) {
      const all = res.data || []
      rootList.value = buildTree(all)
      emit('update:total', allFlat.value.length)
      emit('refetched')
      scrollToFocusedComment()
    }
  } catch (e) {
    console.error('获取评论失败', e)
  } finally {
    commentsLoading.value = false
  }
}

const scrollToFocusedComment = () => {
  const id = Number(props.focusCommentId)
  if (!Number.isFinite(id) || id <= 0) return
  const target = document.getElementById(`comment-anchor-${id}`)
  if (target) {
    target.scrollIntoView({ behavior: 'smooth', block: 'center' })
    target.classList.add('comment-focused')
    window.setTimeout(() => target.classList.remove('comment-focused'), 1800)
  }
}

const toggleCommentLike = async (row) => {
  if (!row?.id) return
  const now = Date.now()
  const lastAt = Number(commentLikeActionAtMap.value[row.id] || 0)
  if (now - lastAt < 700) return
  if (commentLikeLoadingMap.value[row.id]) return
  commentLikeActionAtMap.value = { ...commentLikeActionAtMap.value, [row.id]: now }
  const prevLiked = Boolean(row.liked)
  const prevCount = Number(row.likeCount || 0)
  commentLikeLoadingMap.value = { ...commentLikeLoadingMap.value, [row.id]: true }
  try {
    const res = await likeComment(row.id)
    if (res.code === 200) {
      if (typeof res.data?.liked === 'boolean') {
        row.liked = res.data.liked
      } else {
        row.liked = !prevLiked
      }
      row.likeCount = Number(res.data?.likeCount ?? Math.max(prevCount + (row.liked ? 1 : -1), 0))
      commentLikeFlashMap.value = { ...commentLikeFlashMap.value, [row.id]: true }
      window.setTimeout(() => {
        commentLikeFlashMap.value = { ...commentLikeFlashMap.value, [row.id]: false }
      }, 280)
    } else {
      row.liked = prevLiked
      row.likeCount = prevCount
      ElMessage.error(res.message || '操作失败')
    }
  } catch (e) {
    row.liked = prevLiked
    row.likeCount = prevCount
    ElMessage.error('操作失败，请稍后重试')
  } finally {
    commentLikeLoadingMap.value = { ...commentLikeLoadingMap.value, [row.id]: false }
  }
}

const appendLocalRootComment = (row) => {
  rootList.value.unshift({
    ...row,
    replies: []
  })
  allFlat.value = [row, ...(allFlat.value || [])]
  emit('update:total', allFlat.value.length)
}

const appendLocalReplyComment = (row, parentId) => {
  const pid = Number(parentId)
  let targetRoot = rootList.value.find((item) => Number(item.id) === pid)
  if (!targetRoot) {
    targetRoot = rootList.value.find((item) => (item.replies || []).some((r) => Number(r.id) === pid))
  }
  if (!targetRoot) {
    fetchComments()
    return
  }
  const parentInReplies = (targetRoot.replies || []).find((r) => Number(r.id) === pid)
  const depth = parentInReplies ? Number(parentInReplies._depth || 1) + 1 : 1
  targetRoot.replies = [...(targetRoot.replies || []), { ...row, _depth: depth }]
  allFlat.value = [row, ...(allFlat.value || [])]
  emit('update:total', allFlat.value.length)
}

const getVisibleReplies = (comment) => {
  const raw = Array.isArray(comment.replies) ? comment.replies : []
  if (!raw.length) return []
  const sorted = [...raw].sort(replyTimeComparator)
  if (raw.length >= REPLY_FOLD_AT && !isReplyExpanded(comment.id)) {
    return sorted.slice(0, REPLY_FOLD_WINDOW)
  }
  return sorted
}

const shouldShowFoldButton = (comment) => {
  const n = (comment.replies && comment.replies.length) || 0
  return n >= REPLY_FOLD_AT
}

const replyItemStyle = (reply) => {
  const d = Math.max(0, (reply._depth || 1) - 1)
  return { marginLeft: `${12 + d * 10}px` }
}

const submitComment = async () => {
  if (replyingTo.value) {
    ElMessage.warning('当前处于回复模式，请在下方回复框发送')
    return
  }
  const t = dayjs().valueOf()
  if (t - lastSubmit.value < submitGapMs) {
    ElMessage.warning('操作过快，请稍后再试')
    return
  }
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  lastSubmit.value = t
  submitting.value = true
  try {
    const res = await createComment({
      targetType: props.targetType,
      targetId: Number(props.targetId),
      content: commentContent.value.trim()
    })
    if (res.code === 200) {
      ElMessage.success('评论成功')
      commentContent.value = ''
      await fetchComments()
      window.dispatchEvent(new CustomEvent('engagement-updated', { detail: { type: props.targetType, action: 'comment-create', id: Number(props.targetId) } }))
    } else {
      ElMessage.error(res.message || '评论失败')
    }
  } catch (e) {
    console.error('评论失败', e)
    ElMessage.error('评论失败，请重试')
  } finally {
    submitting.value = false
  }
}

const showReplyInput = (root, r = null) => {
  replyingTo.value = root.id
  replyParentId.value = r ? r.id : root.id
  replyTargetName.value = r ? labelOf(r) : labelOf(root)
  replyContent.value = ''
}

const cancelReply = () => {
  replyingTo.value = null
  replyParentId.value = null
  replyTargetName.value = ''
  replyContent.value = ''
}

const submitReply = async () => {
  const t2 = dayjs().valueOf()
  if (t2 - lastReplySubmit.value < submitGapMs) {
    ElMessage.warning('操作过快，请稍后再试')
    return
  }
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  if (!replyParentId.value) {
    ElMessage.warning('回复目标异常，请重试')
    return
  }
  lastReplySubmit.value = t2
  replying.value = true
  try {
    const res = await replyComment({
      parentId: replyParentId.value,
      content: replyContent.value.trim()
    })
    if (res.code === 200) {
      ElMessage.success('回复成功')
      cancelReply()
      await fetchComments()
      window.dispatchEvent(new CustomEvent('engagement-updated', { detail: { type: props.targetType, action: 'comment-reply', id: Number(props.targetId) } }))
    } else {
      ElMessage.error(res.message || '回复失败')
    }
  } catch (e) {
    console.error('回复失败', e)
    ElMessage.error('回复失败，请重试')
  } finally {
    replying.value = false
  }
}

const handleDeleteComment = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该评论及下属全部楼中楼回复吗？', '提示', { type: 'warning' })
    const res = await deleteComment(id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      window.dispatchEvent(new CustomEvent('engagement-updated', { detail: { type: props.targetType, action: 'comment-delete', id: Number(props.targetId) } }))
      await fetchComments()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleCommentInputKeydown = (event) => {
  if (event.key === 'Enter' && !event.shiftKey) {
    event.preventDefault()
    submitComment()
  }
}

const handleReplyInputKeydown = (event) => {
  if (event.key === 'Enter' && !event.shiftKey) {
    event.preventDefault()
    submitReply()
  }
}

watch(
  () => [props.targetType, props.targetId],
  () => {
    loadReplyExpand()
    rootList.value = []
    allFlat.value = []
    fetchComments()
  }
)

watch(
  () => commentSort.value,
  () => {
    if (!props.showSort) return
    fetchComments()
  }
)

watch(
  () => props.focusCommentId,
  () => {
    window.setTimeout(scrollToFocusedComment, 80)
  }
)

onMounted(() => {
  loadReplyExpand()
  fetchComments()
})
</script>

<style lang="scss" scoped>
.detail-comment-block {
  border-radius: 16px;
  margin-bottom: 20px;
}

.is-goods {
  margin-top: 0;
}

.comment-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

h3 {
  font-size: 18px;
  color: #333;
  font-weight: 600;
  margin: 0;
}

.comment-input {
  margin-bottom: 20px;
  .comment-actions {
    margin-top: 10px;
    display: flex;
    justify-content: flex-end;
  }
}

.login-tip {
  margin-bottom: 20px;
}

.comment-list {
  .comment-item {
    display: flex;
    gap: 12px;
    padding: 16px 0;
    border-bottom: 1px solid #f0f0f0;
    align-items: flex-start;

    .avatar-wrap {
      flex-shrink: 0;
      cursor: pointer;
    }

    .comment-content {
      flex: 1;
      min-width: 0;
    }
  }
}

.comment-header,
.reply-header {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px 10px;
  margin-bottom: 4px;
  line-height: 1.4;
}

.username-link,
.comment-author,
.reply-author {
  cursor: pointer;
  font-weight: 600;
  color: #333;
  &:hover {
    color: #667eea;
    text-decoration: underline;
  }
}

.comment-time-precise,
.reply-time-precise {
  font-size: 12px;
  color: #94a3b8;
  font-variant-numeric: tabular-nums;
}

.comment-text,
.reply-text {
  color: #4c5b73;
  line-height: 1.65;
  margin: 0 0 6px 0;
  white-space: pre-wrap;
  word-break: break-word;
}

.comment-meta-row,
.reply-meta-row {
  display: flex;
  align-items: center;
  gap: 6px 10px;
  flex-wrap: wrap;
  margin-bottom: 4px;
}

.reply-input {
  margin-top: 10px;
  margin-left: 18px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
  .reply-actions {
    margin-top: 8px;
    display: flex;
    justify-content: flex-end;
    gap: 8px;
  }
}

.reply-list {
  margin-top: 8px;
  margin-left: 18px;
  padding-left: 10px;
  border-left: 1px solid #e4e7ed;
  border-radius: 8px;
  background: linear-gradient(90deg, rgba(148, 163, 184, 0.07) 0%, rgba(148, 163, 184, 0) 100%);
}

.reply-item {
  display: flex;
  gap: 10px;
  padding: 10px 8px 10px 6px;
  align-items: flex-start;
  border-bottom: 1px dashed #edf1f7;
  &:last-child {
    border-bottom: none;
  }
}

.reply-to {
  color: #94a3b8;
  font-size: 13px;
}

.reply-anim {
  position: relative;
}

.reply-fade-enter-active,
.reply-fade-leave-active {
  transition: opacity 0.2s ease;
}
.reply-fade-enter-from,
.reply-fade-leave-to {
  opacity: 0;
}

.reply-toggle-wrap {
  margin-top: 8px;
  margin-bottom: 2px;
  padding-left: 6px;
}

.reply-toggle-btn {
  color: #6b7280;
  font-size: 13px;
  padding: 0;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.reply-toggle-line {
  display: inline-block;
  width: 24px;
  height: 1px;
  background: #cbd5e1;
}

.text-expand-btn {
  padding: 0;
  margin-top: 0;
  color: #64748b;
}

.liked {
  color: #f56c6c;
}

.action-btn {
  padding: 0;
  color: #64748b;
}

.like-btn {
  font-variant-numeric: tabular-nums;
}

.danger-btn {
  color: #fb7185;
}

.like-flash {
  animation: likeFlashPulse 0.28s ease;
}

@keyframes likeFlashPulse {
  0% {
    transform: scale(1);
    opacity: 0.9;
  }
  50% {
    transform: scale(1.08);
    opacity: 1;
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

:deep(.comment-focused) {
  background: #eef4ff;
  border-radius: 10px;
  transition: background 0.4s ease;
}

@media (max-width: 768px) {
  .comment-list .comment-item {
    gap: 10px;
    padding: 14px 0;
  }
  .reply-list {
    margin-left: 10px;
    padding-left: 6px;
  }
  .reply-item {
    gap: 8px;
    padding: 8px 0 8px 4px;
  }
  .reply-input {
    margin-left: 10px;
  }
  .comment-header,
  .reply-header {
    gap: 6px 10px;
  }
}
</style>
