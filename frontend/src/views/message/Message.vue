<template>
  <div class="message-page">
    <el-card class="message-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <h2>消息中心 · 私信</h2>
          <div class="header-actions">
            <el-input
              v-model="conversationKeyword"
              clearable
              size="small"
              placeholder="搜索会话用户"
              class="conversation-search"
            />
            <el-popconfirm title="确认清空全部会话？" @confirm="handleClearConversations">
              <template #reference>
                <el-button size="small" text>清空会话</el-button>
              </template>
            </el-popconfirm>
          </div>
        </div>
      </template>

      <div class="message-layout">
        <aside class="conversation-panel" :class="{ hiddenMobile: isMobile && (activeConversationId || activeInteraction) }">
          <!-- 互动消息 -->
          <div class="interaction-section">
            <div class="section-title interaction-title">互动消息</div>
            <div
              class="interaction-item"
              :class="{ active: activeInteraction === 'likes' }"
              @click="openInteraction('likes')"
            >
              <div class="interaction-item-left">
                <span class="interaction-icon">👍</span>
                <span>收到的赞</span>
              </div>
              <el-badge v-if="interactionSummary.likeCount > 0" :value="interactionSummary.likeCount" :max="99" />
            </div>
            <div
              class="interaction-item"
              :class="{ active: activeInteraction === 'replies' }"
              @click="openInteraction('replies')"
            >
              <div class="interaction-item-left">
                <span class="interaction-icon">💬</span>
                <span>评论和回复</span>
              </div>
              <el-badge v-if="interactionSummary.replyCount > 0" :value="interactionSummary.replyCount" :max="99" />
            </div>
            <div
              class="interaction-item"
              :class="{ active: activeInteraction === 'followers' }"
              @click="openInteraction('followers')"
            >
              <div class="interaction-item-left">
                <span class="interaction-icon">👥</span>
                <span>新关注</span>
              </div>
              <el-badge v-if="interactionSummary.followerCount > 0" :value="interactionSummary.followerCount" :max="99" />
            </div>
          </div>

          <div class="section-title chat-section-title">私信</div>
          <div v-if="filteredConversations.length === 0" class="pretty-empty">
            <el-empty description="暂无消息" :image-size="120" />
            <p class="empty-tip">还没有私信，快去帖子评论区、个人主页发起聊天吧~</p>
          </div>
          <div v-else class="conversation-list">
            <div
              v-for="conv in filteredConversations"
              :key="conv.userId"
              class="conversation-item"
              :class="{ active: Number(activeConversationId) === Number(conv.userId) }"
              @click="openConversation(conv.userId)"
            >
              <el-avatar
                :size="44"
                :src="avatarOrFallback(conv.avatar || conv.userAvatar)"
                class="peer-avatar"
                @click.stop="openConversation(conv.userId)"
              />
              <div class="conversation-info">
                <div class="conversation-top">
                  <span class="name" @click.stop="openConversation(conv.userId)">
                    {{ conv.nickname || conv.username || '用户' }}
                  </span>
                  <span class="time">{{ formatLineTime(conv.lastMessageTime) }}</span>
                </div>
                <div class="conversation-bottom">
                  <span class="preview">{{ messagePreview(conv.lastMessage) }}</span>
                  <el-badge v-if="Number(conv.unreadCount || 0) > 0" :value="Number(conv.unreadCount || 0)" :max="99" />
                </div>
              </div>
              <el-dropdown trigger="click" @command="(cmd) => handleConversationCommand(cmd, conv)">
                <el-button text class="more-btn">···</el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="delete" class="danger">删除会话</el-dropdown-item>
                    <el-dropdown-item command="clear" class="danger">清空聊天记录</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
        </aside>

        <section class="chat-panel" :class="{ hiddenMobile: isMobile && !activeConversationId && !activeInteraction }">
          <!-- 互动详情 -->
          <template v-if="activeInteraction">
            <div class="chat-header">
              <el-button v-if="isMobile" text @click="activeInteraction = null">返回</el-button>
              <el-button text @click="backToInteractionMenu">← 返回</el-button>
              <span class="peer-name">{{ interactionTitle }}</span>
            </div>
            <div class="chat-messages" v-loading="interactionLoading">
              <div v-if="interactionList.length === 0" class="pretty-empty">
                <el-empty :description="'暂无' + interactionTitle" :image-size="100" />
              </div>
              <div v-for="item in interactionList" :key="item.id || item.userId" class="list-item interaction-detail-item" @click="jumpToTarget(item)">
                <el-avatar :size="44" :src="normalizeAvatar(item.userAvatar || item.avatar)" class="item-avatar" @click.stop="goToInteractionUser(item.userId)" />
                <div class="item-info">
                  <div class="item-top">
                    <span class="item-nickname" @click.stop="goToInteractionUser(item.userId)">{{ item.nickname || '用户' }}</span>
                    <span class="item-action">{{ interactionActionText(item) }}</span>
                  </div>
                  <p class="item-target-title" v-if="item.targetTitle">《{{ item.targetTitle }}》</p>
                  <p class="item-content" v-if="item.content">{{ item.content }}</p>
                  <span class="item-time">{{ formatLineTime(item.createTime) }}</span>
                </div>
              </div>
              <div v-if="interactionList.length < interactionTotal" class="load-more-wrap">
                <el-button size="small" text @click="loadMoreInteraction">加载更多</el-button>
              </div>
            </div>
          </template>

          <!-- 聊天面板 -->
          <template v-else-if="activeConversationId">
            <div class="chat-header">
              <el-button v-if="isMobile" text @click="backToConversations">返回</el-button>
              <el-avatar
                :size="36"
                :src="avatarOrFallback(activePeerAvatar)"
                class="peer-avatar"
                @click="goToUserProfile(activeConversationId)"
              />
              <div class="peer-meta">
                <div class="peer-name" @click="goToUserProfile(activeConversationId)">
                  {{ activePeerName }}
                </div>
                <div class="peer-sub">即时私信</div>
              </div>
            </div>

            <div ref="messageScrollRef" class="chat-messages">
              <div v-if="canLoadMoreHistory" class="load-more-wrap">
                <el-button size="small" text @click="loadMoreHistory">加载更早消息</el-button>
              </div>
              <div
                v-for="msg in visibleMessages"
                :key="msg.id"
                class="message-row"
                :class="{ mine: msg.isMine }"
                @contextmenu.prevent="openMessageActions(msg)"
                @touchstart="onMessageTouchStart(msg)"
                @touchend="onMessageTouchEnd"
                @touchmove="onMessageTouchEnd"
              >
                <div class="bubble-wrap">
                  <el-dropdown trigger="click" @command="(cmd) => handleMessageCommand(cmd, msg)">
                    <el-button text class="message-more-btn">···</el-button>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <el-dropdown-item command="copy">复制文本</el-dropdown-item>
                        <el-dropdown-item command="delete" class="danger">
                          {{ msg.isMine ? '删除本条消息' : '本地删除' }}
                        </el-dropdown-item>
                      </el-dropdown-menu>
                    </template>
                  </el-dropdown>
                  <div class="message-bubble" :class="{ mine: msg.isMine }">
                    <template v-if="isImageMessage(stripJumpMeta(msg.content))">
                      <el-image :src="extractImageUrl(stripJumpMeta(msg.content))" fit="cover" class="image-msg" />
                    </template>
                    <template v-else>
                      {{ stripJumpMeta(msg.content) }}
                    </template>
                  </div>
                  <el-button
                    v-if="parseJumpMeta(msg.content)"
                    class="jump-comment-btn"
                    type="primary"
                    text
                    @click="jumpToPostComment(msg)"
                  >
                    查看对应评论
                  </el-button>
                  <div class="message-meta">
                    <span>{{ formatLineTime(msg.createTime) }}</span>
                    <span v-if="msg.isMine">{{ msg.localStatus === 'sending' ? '发送中' : (msg.localStatus === 'failed' ? '发送失败' : (Number(msg.isRead) === 1 ? '已读' : '未读')) }}</span>
                  </div>
                </div>
              </div>
            </div>

            <div class="chat-input">
              <div class="input-tools">
                <el-popover
                  v-model:visible="emojiPanelVisible"
                  placement="top-start"
                  trigger="manual"
                  :width="320"
                  popper-class="emoji-panel-popover"
                >
                  <template #reference>
                    <el-button text class="emoji-toggle-btn" @click="toggleEmojiPanel">😊</el-button>
                  </template>
                  <div class="emoji-panel">
                    <div v-for="group in emojiGroups" :key="group.key" class="emoji-group">
                      <div class="emoji-group-title">{{ group.title }}</div>
                      <div class="emoji-group-list">
                        <button
                          v-for="emoji in group.items"
                          :key="`${group.key}-${emoji}`"
                          type="button"
                          class="emoji-btn"
                          @click="appendEmoji(emoji)"
                        >
                          {{ emoji }}
                        </button>
                      </div>
                    </div>
                  </div>
                </el-popover>
                <el-upload
                  :auto-upload="false"
                  :show-file-list="false"
                  accept="image/jpeg,image/png,image/gif,image/webp"
                  :before-upload="beforeSendImage"
                  :on-change="onSelectImage"
                >
                  <el-button text>图片</el-button>
                </el-upload>
              </div>
              <el-input
                ref="messageInputRef"
                v-model="messageInput"
                type="textarea"
                :rows="2"
                :autosize="{ minRows: 2, maxRows: 5 }"
                placeholder="输入消息，Enter发送，Shift+Enter换行"
                @keydown.enter.exact.prevent="onEnterSend"
              />
              <div class="send-row">
                <el-button type="primary" :loading="sending" @click="sendTextMessage">发送</el-button>
              </div>
            </div>
          </template>

          <!-- 空状态 -->
          <div v-else class="pretty-empty">
            <el-empty description="选择一个会话开始聊天" :image-size="120" />
            <p class="empty-tip">从左侧会话列表进入聊天，或在用户主页点击私信发起新会话</p>
          </div>
        </section>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  clearConversations,
  deleteChatMessage,
  deleteConversation,
  getChatHistory,
  getConversations,
  getInteractionSummary,
  getInteractionLikes,
  getInteractionReplies,
  getInteractionFollowers,
  getUserDetail,
  markAsRead,
  sendMessage as sendMessageApi,
  uploadFile
} from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { normalizeAvatar } from '@/utils/avatar'

const route = useRoute()
const router = useRouter()
const unreadSyncEvent = 'message-unread-sync'

const conversations = ref([])
const allMessages = ref([])
const visibleCount = ref(30)
const messageInput = ref('')
const messageInputRef = ref(null)
const sending = ref(false)
const conversationKeyword = ref('')
const activeConversationId = ref(route.params.id ? Number(route.params.id) : null)
const activePeerName = ref('用户')
const activePeerAvatar = ref('')
const isMobile = ref(window.innerWidth <= 768)
const messageScrollRef = ref(null)
const emojiPanelVisible = ref(false)
const hiddenMessageIds = ref(new Set())
let longPressTimer = null
let pollingTimer = null
let interactionPollingTimer = null

// ===== 互动消息 =====
const activeInteraction = ref(null)
const interactionSummary = ref({ likeCount: 0, replyCount: 0, followerCount: 0 })
const lastSeenCounts = ref({ likeCount: 0, replyCount: 0, followerCount: 0 })
const lastApiInteractionCounts = ref({ likeCount: 0, replyCount: 0, followerCount: 0 })
const interactionList = ref([])
const interactionLoading = ref(false)
const interactionPage = ref(1)
const interactionTotal = ref(0)
const interactionTitleMap = { likes: '赞和收藏', replies: '评论和回复', followers: '新关注' }
const interactionTitle = computed(() => interactionTitleMap[activeInteraction.value] || '')

const emojiGroups = [
  { key: 'smile', title: '笑脸表情', items: ['😀', '😄', '😁', '😆', '😊', '🙂', '😉', '🥰', '😋', '🤗'] },
  { key: 'mood', title: '情绪表情', items: ['😭', '😤', '😡', '😅', '😴', '🤔', '😎', '🥹', '😌', '😮'] },
  { key: 'gesture', title: '互动手势', items: ['👍', '👏', '🤝', '🙏', '✌️', '👌', '🤘', '💪', '🫶', '👋'] },
  { key: 'campus', title: '趣味校园表情', items: ['🏫', '📚', '📝', '🎒', '☕', '🍜', '🎓', '🧪', '🏀', '🎉'] }
]

const myUserId = () => {
  const id = localStorage.getItem('userId')
  return id != null && id !== '' ? Number(id) : null
}

const interactionSeenStorageKey = () => {
  const uid = myUserId()
  return uid ? `interaction_last_seen_${uid}` : null
}

const loadLastSeenCounts = () => {
  const key = interactionSeenStorageKey()
  if (!key) return { likeCount: 0, replyCount: 0, followerCount: 0 }
  try {
    const raw = localStorage.getItem(key)
    if (!raw) return { likeCount: 0, replyCount: 0, followerCount: 0 }
    const parsed = JSON.parse(raw)
    return {
      likeCount: Number(parsed.likeCount) || 0,
      replyCount: Number(parsed.replyCount) || 0,
      followerCount: Number(parsed.followerCount) || 0
    }
  } catch {
    return { likeCount: 0, replyCount: 0, followerCount: 0 }
  }
}

const saveLastSeenCounts = () => {
  const key = interactionSeenStorageKey()
  if (!key) return
  localStorage.setItem(key, JSON.stringify({
    likeCount: Number(lastSeenCounts.value.likeCount) || 0,
    replyCount: Number(lastSeenCounts.value.replyCount) || 0,
    followerCount: Number(lastSeenCounts.value.followerCount) || 0
  }))
}

const applyInteractionUnreadFromApi = (api) => {
  if (!api) return
  lastApiInteractionCounts.value = {
    likeCount: Number(api.likeCount) || 0,
    replyCount: Number(api.replyCount) || 0,
    followerCount: Number(api.followerCount) || 0
  }
  interactionSummary.value = {
    likeCount: Math.max(0, lastApiInteractionCounts.value.likeCount - (lastSeenCounts.value.likeCount || 0)),
    replyCount: Math.max(0, lastApiInteractionCounts.value.replyCount - (lastSeenCounts.value.replyCount || 0)),
    followerCount: Math.max(0, lastApiInteractionCounts.value.followerCount - (lastSeenCounts.value.followerCount || 0))
  }
}

const markInteractionTypeRead = (type, api) => {
  const counts = api || lastApiInteractionCounts.value
  if (type === 'likes') {
    lastSeenCounts.value.likeCount = Number(counts.likeCount) || 0
    interactionSummary.value.likeCount = 0
  } else if (type === 'replies') {
    lastSeenCounts.value.replyCount = Number(counts.replyCount) || 0
    interactionSummary.value.replyCount = 0
  } else if (type === 'followers') {
    lastSeenCounts.value.followerCount = Number(counts.followerCount) || 0
    interactionSummary.value.followerCount = 0
  }
  saveLastSeenCounts()
}

const avatarOrFallback = (raw) => normalizeAvatar(raw || '')

const goToUserProfile = (userId) => {
  if (userId == null) return
  const id = Number(userId)
  if (!Number.isFinite(id) || id <= 0) return
  router.push(`/user/${id}`)
}

const formatLineTime = (t) => (t ? dayjs(t).format('MM-DD HH:mm') : '')

const jumpMetaRegex = /\[jump:post:(\d+):(\d+)\]\s*$/
const parseJumpMeta = (content) => {
  const text = String(content || '')
  const match = text.match(jumpMetaRegex)
  if (!match) return null
  const postId = Number(match[1])
  const commentId = Number(match[2])
  if (!Number.isFinite(postId) || !Number.isFinite(commentId)) return null
  return { postId, commentId }
}
const stripJumpMeta = (content) => String(content || '').replace(jumpMetaRegex, '').trim()
const isImageMessage = (content) => String(content || '').startsWith('[img]')
const extractImageUrl = (content) => String(content || '').replace('[img]', '').trim()
const messagePreview = (content) => {
  const pureText = stripJumpMeta(content)
  return isImageMessage(pureText) ? '[图片]' : (pureText || '暂无消息')
}

const filteredConversations = computed(() => {
  const kw = conversationKeyword.value.trim().toLowerCase()
  if (!kw) return conversations.value
  return conversations.value.filter((c) => {
    const name = `${c.nickname || ''}${c.username || ''}`.toLowerCase()
    return name.includes(kw)
  })
})

const visibleMessages = computed(() => {
  const list = (allMessages.value || []).filter((m) => !hiddenMessageIds.value.has(String(m.id)))
  return list.slice(Math.max(0, list.length - visibleCount.value))
})

const canLoadMoreHistory = computed(() => visibleMessages.value.length < allMessages.value.length)

const patchMessages = (list, peerId = activeConversationId.value) => {
  const me = myUserId()
  const resolveSenderId = (m) => {
    if (!m || typeof m !== 'object') return null
    const raw = m.senderId ?? m.sender_id ?? m.fromUserId ?? m.from_user_id ?? null
    if (raw == null || raw === '') return null
    const n = Number(raw)
    return Number.isFinite(n) ? n : null
  }
  const resolveReceiverId = (m) => {
    if (!m || typeof m !== 'object') return null
    const raw = m.receiverId ?? m.receiver_id ?? m.toUserId ?? m.to_user_id ?? null
    if (raw == null || raw === '') return null
    const n = Number(raw)
    return Number.isFinite(n) ? n : null
  }
  const resolveIsMine = (senderId, receiverId) => {
    if (me != null && Number.isFinite(me)) {
      return senderId === me
    }
    // 兜底：当前会话是双人聊天，发送方为对方则在左侧，其余在右侧
    if (peerId != null && Number.isFinite(Number(peerId))) {
      return senderId !== Number(peerId)
    }
    // 最终兜底：如果接收方是当前会话对象，基本可判定是我发送
    if (peerId != null && Number.isFinite(Number(peerId)) && receiverId != null) {
      return receiverId === Number(peerId)
    }
    return false
  }
  return (list || []).map((m) => ({
    ...m,
    senderId: resolveSenderId(m),
    receiverId: resolveReceiverId(m),
    isMine: resolveIsMine(resolveSenderId(m), resolveReceiverId(m)),
    localStatus: 'sent'
  }))
}

const mergeMessages = (remoteList, peerId = activeConversationId.value) => {
  const remote = patchMessages(remoteList || [], peerId)
  const remoteIds = new Set(remote.map((m) => String(m.id)))
  const pending = (allMessages.value || []).filter((m) => m.localStatus === 'sending' || m.localStatus === 'failed')
  const keptPending = pending.filter((m) => m.localStatus !== 'sending' || !remoteIds.has(String(m.id)))
  const merged = [...remote, ...keptPending]
  merged.sort((a, b) => new Date(a.createTime || 0).getTime() - new Date(b.createTime || 0).getTime())
  allMessages.value = merged
}

const syncUnreadBadge = () => {
  window.dispatchEvent(new CustomEvent(unreadSyncEvent))
}

const setConversationUnread = (peerId, unread = 0) => {
  const idx = conversations.value.findIndex((c) => Number(c.userId) === Number(peerId))
  if (idx >= 0) {
    conversations.value[idx] = {
      ...conversations.value[idx],
      unreadCount: Number(unread || 0)
    }
  }
}

const refreshConversationPreviewFromMessages = (peerId) => {
  const pid = Number(peerId)
  if (!Number.isFinite(pid)) return
  const related = (allMessages.value || []).filter((m) => Number(m.senderId) === pid || Number(m.receiverId) === pid)
  if (related.length === 0) {
    conversations.value = conversations.value.filter((c) => Number(c.userId) !== pid)
    return
  }
  const latest = related[related.length - 1]
  upsertConversationPreview(pid, latest.content, latest.createTime)
}

const upsertConversationPreview = (peerId, content, time) => {
  const idx = conversations.value.findIndex((c) => Number(c.userId) === Number(peerId))
  if (idx >= 0) {
    const current = conversations.value[idx]
    const updated = {
      ...current,
      lastMessage: content,
      lastMessageTime: time
    }
    conversations.value.splice(idx, 1)
    conversations.value.unshift(updated)
  } else {
    conversations.value.unshift({
      userId: peerId,
      nickname: activePeerName.value || '用户',
      avatar: activePeerAvatar.value || '',
      userAvatar: activePeerAvatar.value || '',
      lastMessage: content,
      lastMessageTime: time,
      unreadCount: 0
    })
  }
}

const scrollToBottom = async () => {
  await nextTick()
  if (messageScrollRef.value) {
    messageScrollRef.value.scrollTop = messageScrollRef.value.scrollHeight
  }
}

const fetchConversations = async () => {
  try {
    const res = await getConversations()
    if (res.code === 200) {
      conversations.value = (res.data || []).sort((a, b) => {
        const ta = new Date(a.lastMessageTime || 0).getTime()
        const tb = new Date(b.lastMessageTime || 0).getTime()
        return tb - ta
      })
      syncUnreadBadge()
    }
  } catch (e) {
    console.error('获取会话失败', e)
  }
}

const fetchInteractionSummary = async () => {
  try {
    const res = await getInteractionSummary()
    if (res.code === 200 && res.data) {
      applyInteractionUnreadFromApi(res.data)
    }
  } catch (e) {
    console.error('获取互动摘要失败', e)
  }
}

const openInteraction = async (type) => {
  // 点击即标记该类型已读，并持久化，避免刷新或轮询后红点再次出现
  markInteractionTypeRead(type, lastApiInteractionCounts.value)
  try {
    const res = await getInteractionSummary()
    if (res.code === 200 && res.data) {
      applyInteractionUnreadFromApi(res.data)
      markInteractionTypeRead(type, res.data)
    }
  } catch (e) {
    /* 已用本地缓存计数清除红点 */
  }
  activeInteraction.value = type
  interactionPage.value = 1
  interactionList.value = []
  await fetchInteractionList(type)
}

const fetchInteractionList = async (type) => {
  interactionLoading.value = true
  try {
    let res
    const page = interactionPage.value
    if (type === 'likes') {
      res = await getInteractionLikes(page, 20)
    } else if (type === 'replies') {
      res = await getInteractionReplies(page, 20)
    } else if (type === 'followers') {
      res = await getInteractionFollowers(page, 20)
    }
    if (res && res.code === 200 && res.data) {
      interactionList.value = res.data.list || []
      interactionTotal.value = res.data.total || 0
    }
  } catch (e) {
    console.error('获取互动列表失败', e)
  } finally {
    interactionLoading.value = false
  }
}

const loadMoreInteraction = () => {
  interactionPage.value++
  interactionLoading.value = true
  const type = activeInteraction.value
  const doFetch = async () => {
    try {
      let res
      if (type === 'likes') res = await getInteractionLikes(interactionPage.value, 20)
      else if (type === 'replies') res = await getInteractionReplies(interactionPage.value, 20)
      else if (type === 'followers') res = await getInteractionFollowers(interactionPage.value, 20)
      if (res && res.code === 200 && res.data) {
        interactionList.value = [...interactionList.value, ...(res.data.list || [])]
        interactionTotal.value = res.data.total || 0
      }
    } catch (e) {
      console.error('加载更多互动失败', e)
    } finally {
      interactionLoading.value = false
    }
  }
  doFetch()
}

const backToInteractionMenu = () => {
  activeInteraction.value = null
  interactionList.value = []
}

const jumpToTarget = (item) => {
  const targetType = item.interactionType || ''
  const targetId = item.targetId
  if (targetType === 'follow') {
    goToInteractionUser(item.userId)
    return
  }
  if (!targetId) return
  if (targetType.includes('post') || item.targetType === 'post') {
    router.push(`/post/detail/${targetId}`)
  } else if (targetType.includes('goods') || item.targetType === 'goods') {
    router.push(`/goods/detail/${targetId}`)
  } else if (targetType.includes('material') || item.targetType === 'material') {
    router.push(`/material/detail/${targetId}`)
  }
}

const goToInteractionUser = (userId) => {
  if (!userId) return
  router.push(`/user/${userId}`)
}

const interactionActionText = (item) => {
  if (!item) return ''
  const type = item.interactionType || ''
  if (type.includes('like')) return '赞了你的内容'
  if (type.includes('comment')) return '评论了你'
  if (type === 'follow') return '关注了你'
  return ''
}

const loadPeerInfo = async (peerId) => {
  const conv = conversations.value.find((c) => Number(c.userId) === Number(peerId))
  if (conv) {
    activePeerName.value = conv.nickname || conv.username || '用户'
    activePeerAvatar.value = conv.avatar || conv.userAvatar || ''
    return
  }
  const res = await getUserDetail(peerId)
  if (res.code === 200 && res.data) {
    activePeerName.value = res.data.nickname || res.data.username || '用户'
    activePeerAvatar.value = res.data.avatar || ''
  }
}

const fetchHistory = async (peerId, keepBottom = true) => {
  const res = await getChatHistory(peerId)
  if (res.code === 200) {
    mergeMessages(res.data || [], peerId)
    await markAsRead(peerId)
    setConversationUnread(peerId, 0)
    syncUnreadBadge()
    if (keepBottom) {
      visibleCount.value = Math.max(30, allMessages.value.length)
      await scrollToBottom()
    }
  }
}

const openConversation = async (peerId) => {
  activeConversationId.value = Number(peerId)
  router.push({ name: 'MessageDetail', params: { id: String(peerId) } })
  await loadPeerInfo(peerId)
  await fetchHistory(peerId)
  setConversationUnread(peerId, 0)
  syncUnreadBadge()
}

const backToConversations = () => {
  activeConversationId.value = null
  router.push({ name: 'Message' })
}

const loadMoreHistory = () => {
  visibleCount.value += 30
}

const appendEmoji = (emoji) => {
  const textarea = messageInputRef.value?.textarea || messageInputRef.value?.$el?.querySelector('textarea')
  const text = String(messageInput.value || '')
  if (!textarea) {
    messageInput.value = `${text}${emoji}`
    return
  }
  const start = textarea.selectionStart ?? text.length
  const end = textarea.selectionEnd ?? text.length
  messageInput.value = `${text.slice(0, start)}${emoji}${text.slice(end)}`
  nextTick(() => {
    const pos = start + emoji.length
    textarea.focus()
    textarea.setSelectionRange(pos, pos)
  })
}

const toggleEmojiPanel = () => {
  emojiPanelVisible.value = !emojiPanelVisible.value
}

const beforeSendImage = (file) => {
  const okType = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'].includes(file.type)
  const okSize = file.size / 1024 / 1024 < 10
  if (!okType) ElMessage.warning('仅支持 JPG/PNG/GIF/WebP')
  if (!okSize) ElMessage.warning('图片不能超过 10MB')
  return okType && okSize
}

const sendRawMessage = async (content) => {
  const peerId = activeConversationId.value
  if (!peerId || !content) return
  const me = myUserId()
  const tempId = `tmp-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`
  const optimistic = {
    id: tempId,
    senderId: me,
    receiverId: peerId,
    content,
    createTime: new Date().toISOString(),
    isRead: 0,
    isMine: true,
    localStatus: 'sending'
  }
  allMessages.value.push(optimistic)
  visibleCount.value = Math.max(30, allMessages.value.length)
  await scrollToBottom()
  sending.value = true
  try {
    const res = await sendMessageApi({ receiverId: peerId, content })
    if (res.code === 200) {
      const d = res.data || {}
      const idx = allMessages.value.findIndex((m) => String(m.id) === String(tempId))
      const confirmed = {
        id: d.id || tempId,
        senderId: d.senderId || me,
        receiverId: d.receiverId || peerId,
        content: d.content || content,
        createTime: d.createTime || optimistic.createTime,
        isRead: d.isRead ?? 0,
        isMine: true,
        localStatus: 'sent'
      }
      if (idx >= 0) {
        allMessages.value.splice(idx, 1, confirmed)
      } else {
        allMessages.value.push(confirmed)
      }
      upsertConversationPreview(peerId, confirmed.content, confirmed.createTime)
      await scrollToBottom()
      syncUnreadBadge()
    } else {
      const idx = allMessages.value.findIndex((m) => String(m.id) === String(tempId))
      if (idx >= 0) {
        allMessages.value[idx].localStatus = 'failed'
      }
      ElMessage.error(res.message || '发送失败')
    }
  } catch (e) {
    const idx = allMessages.value.findIndex((m) => String(m.id) === String(tempId))
    if (idx >= 0) {
      allMessages.value[idx].localStatus = 'failed'
    }
    ElMessage.error('发送失败，请稍后重试')
  } finally {
    sending.value = false
  }
}

const sendTextMessage = async () => {
  const text = String(messageInput.value || '').trim()
  if (!text) return
  await sendRawMessage(text)
  messageInput.value = ''
}

const onEnterSend = (e) => {
  if (e.shiftKey) return
  sendTextMessage()
}

const onSelectImage = async (uploadFileInfo) => {
  if (!uploadFileInfo?.raw) return
  const uploaded = await uploadFile(uploadFileInfo.raw)
  const url = uploaded?.data?.url
  if (uploaded?.code === 200 && url) {
    await sendRawMessage(`[img] ${url}`)
  } else {
    ElMessage.error(uploaded?.message || '图片上传失败')
  }
}

const jumpToPostComment = (msg) => {
  const meta = parseJumpMeta(msg?.content)
  if (!meta) return
  router.push(`/post/detail/${meta.postId}?commentId=${meta.commentId}`)
}

const handleConversationCommand = async (cmd, conv) => {
  if (cmd !== 'delete' && cmd !== 'clear') return
  try {
    const message = cmd === 'delete'
      ? `确定删除此会话？聊天记录将被清除`
      : `确认清空与 ${conv.nickname || conv.username || '该用户'} 的聊天记录？`
    await ElMessageBox.confirm(message, '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    const res = await deleteConversation(conv.userId)
    if (res.code === 200) {
      ElMessage.success('会话已删除')
      if (Number(activeConversationId.value) === Number(conv.userId)) {
        backToConversations()
      }
      await fetchConversations()
      syncUnreadBadge()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (_) {}
}

const copyMessageContent = async (msg) => {
  if (isImageMessage(msg.content)) {
    await navigator.clipboard.writeText(extractImageUrl(msg.content))
  } else {
    await navigator.clipboard.writeText(String(msg.content || ''))
  }
  ElMessage.success('已复制')
}

const hideMessageLocally = (msg) => {
  hiddenMessageIds.value.add(String(msg.id))
}

const deleteOwnMessage = async (msg) => {
  const res = await deleteChatMessage(msg.id)
  if (res.code === 200) {
    allMessages.value = allMessages.value.filter((m) => String(m.id) !== String(msg.id))
    refreshConversationPreviewFromMessages(activeConversationId.value)
    syncUnreadBadge()
    ElMessage.success('消息已删除')
  } else {
    ElMessage.error(res.message || '删除失败')
  }
}

const handleMessageCommand = async (cmd, msg) => {
  try {
    if (cmd === 'copy') {
      await copyMessageContent(msg)
      return
    }
    if (cmd === 'delete') {
      if (msg.isMine) {
        await deleteOwnMessage(msg)
      } else {
        hideMessageLocally(msg)
        refreshConversationPreviewFromMessages(activeConversationId.value)
        ElMessage.success('已本地删除')
      }
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const openMessageActions = async (msg) => {
  try {
    await ElMessageBox.confirm('选择操作：确认=删除，取消=复制文本', '消息操作', {
      confirmButtonText: msg.isMine ? '删除' : '本地删除',
      cancelButtonText: '复制文本',
      distinguishCancelAndClose: true,
      type: 'info'
    })
    await handleMessageCommand('delete', msg)
  } catch (action) {
    if (action === 'cancel') {
      await handleMessageCommand('copy', msg)
    }
  }
}

const onMessageTouchStart = (msg) => {
  if (!isMobile.value) return
  longPressTimer = setTimeout(() => openMessageActions(msg), 450)
}

const onMessageTouchEnd = () => {
  if (longPressTimer) {
    clearTimeout(longPressTimer)
    longPressTimer = null
  }
}

const handleClearConversations = async () => {
  const res = await clearConversations()
  if (res.code === 200) {
    ElMessage.success('会话已清空')
    backToConversations()
    allMessages.value = []
    await fetchConversations()
    syncUnreadBadge()
  } else {
    ElMessage.error(res.message || '清空失败')
  }
}

const handleResize = () => {
  isMobile.value = window.innerWidth <= 768
}

const startPolling = () => {
  if (pollingTimer) clearInterval(pollingTimer)
  pollingTimer = setInterval(async () => {
    await fetchConversations()
    if (activeConversationId.value) {
      await fetchHistory(activeConversationId.value, false)
      await markAsRead(activeConversationId.value)
      setConversationUnread(activeConversationId.value, 0)
      syncUnreadBadge()
    }
  }, 3000)

  if (interactionPollingTimer) clearInterval(interactionPollingTimer)
  interactionPollingTimer = setInterval(async () => {
    await fetchInteractionSummary()
  }, 10000)
}

watch(
  () => route.params.id,
  async (id) => {
    const peerId = id ? Number(id) : null
    activeConversationId.value = peerId
    if (peerId) {
      activeInteraction.value = null
      await fetchConversations()
      await loadPeerInfo(peerId)
      await fetchHistory(peerId)
    } else {
      allMessages.value = []
    }
  }
)

onMounted(async () => {
  window.addEventListener('resize', handleResize)
  document.addEventListener('click', handleDocumentClick, true)
  lastSeenCounts.value = loadLastSeenCounts()
  await fetchConversations()
  await fetchInteractionSummary()
  if (activeConversationId.value) {
    await loadPeerInfo(activeConversationId.value)
    await fetchHistory(activeConversationId.value)
  }
  startPolling()
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  document.removeEventListener('click', handleDocumentClick, true)
  if (pollingTimer) clearInterval(pollingTimer)
  if (interactionPollingTimer) clearInterval(interactionPollingTimer)
  if (longPressTimer) clearTimeout(longPressTimer)
})

const handleDocumentClick = (event) => {
  if (!emojiPanelVisible.value) return
  const target = event.target
  const inPopover = target?.closest?.('.emoji-panel-popover')
  const inTrigger = target?.closest?.('.emoji-toggle-btn')
  if (!inPopover && !inTrigger) {
    emojiPanelVisible.value = false
  }
}
</script>

<style lang="scss" scoped>
.message-page {
  padding: 20px 0;
}

.message-card {
  border-radius: 16px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;

  h2 {
    margin: 0;
    font-size: 20px;
    color: #333;
  }

  .header-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .conversation-search {
    width: 220px;
  }
}

.message-layout {
  min-height: 560px;
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 16px;
}

.conversation-panel,
.chat-panel {
  border: 1px solid #eef0f4;
  border-radius: 14px;
  background: #fff;
}

.conversation-list {
  max-height: 560px;
  overflow-y: auto;
}

.conversation-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  border-bottom: 1px solid #f3f4f6;
  transition: all 0.2s ease;
  cursor: pointer;

  &:hover {
    background: #f8faff;
  }

  &.active {
    background: #eef3ff;
  }

  .conversation-info {
    flex: 1;
    min-width: 0;
  }

  .conversation-top,
  .conversation-bottom {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 6px;
  }

  .name {
    font-weight: 600;
    color: #303133;
  }

  .peer-avatar {
    cursor: pointer;
  }

  .time {
    font-size: 12px;
    color: #909399;
    flex-shrink: 0;
  }

  .preview {
    font-size: 13px;
    color: #909399;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .more-btn {
    color: #909399;
    opacity: 0;
    transition: opacity 0.2s ease;
  }

  &:hover .more-btn,
  &.active .more-btn {
    opacity: 1;
  }
}

.chat-panel {
  display: flex;
  flex-direction: column;
  min-height: 560px;
}

.chat-header {
  padding: 12px 14px;
  border-bottom: 1px solid #f3f4f6;
  display: flex;
  align-items: center;
  gap: 10px;

  .peer-avatar {
    cursor: pointer;
  }

  .peer-meta {
    line-height: 1.2;
  }

  .peer-name {
    font-weight: 600;
    color: #303133;
    cursor: pointer;

    &:hover {
      color: #409eff;
    }
  }

  .peer-sub {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
  }
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
  background: #fafbff;
}

.load-more-wrap {
  text-align: center;
  margin-bottom: 8px;
}

.message-row {
  display: flex;
  margin-bottom: 10px;

  &.mine {
    justify-content: flex-end;
  }
}

.bubble-wrap {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  max-width: 78%;
}

.message-row.mine .bubble-wrap {
  flex-direction: row-reverse;
}

.message-bubble {
  border-radius: 12px;
  padding: 10px 12px;
  line-height: 1.5;
  word-break: break-word;
  background: #fff;
  border: 1px solid #ebedf0;

  &.mine {
    color: #fff;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-color: transparent;
  }
}

.message-meta {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  display: flex;
  gap: 8px;
}

.message-row.mine .message-meta {
  justify-content: flex-end;
}

.jump-comment-btn {
  padding: 0;
  margin-top: 2px;
}

.message-more-btn {
  opacity: 0;
  transition: opacity 0.2s ease;
  color: #909399;
}

.message-row:hover .message-more-btn {
  opacity: 1;
}

.image-msg {
  width: 180px;
  max-width: 100%;
  border-radius: 10px;
}

.chat-input {
  border-top: 1px solid #f3f4f6;
  padding: 10px 12px;

  .input-tools {
    display: flex;
    align-items: center;
    gap: 4px;
    margin-bottom: 6px;
  }

  .send-row {
    margin-top: 8px;
    display: flex;
    justify-content: flex-end;
  }
}

:deep(.emoji-panel-popover) {
  padding: 10px 8px !important;
}

.emoji-panel {
  max-height: 280px;
  overflow-y: auto;
}

.emoji-group {
  margin-bottom: 10px;

  &:last-child {
    margin-bottom: 0;
  }
}

.emoji-group-title {
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
}

.emoji-group-list {
  display: grid;
  grid-template-columns: repeat(8, minmax(0, 1fr));
  gap: 4px;
}

.emoji-btn {
  border: none;
  background: #f5f7fa;
  border-radius: 8px;
  line-height: 1;
  padding: 6px 0;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    background: #ecf5ff;
    transform: scale(1.06);
  }
}

.pretty-empty {
  height: 100%;
  min-height: 260px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;

  .empty-tip {
    margin-top: 6px;
    color: #909399;
    font-size: 13px;
  }
}

// 互动消息
.interaction-section {
  padding: 8px 0;
  border-bottom: 1px solid #f3f4f6;
  margin-bottom: 4px;
}

.section-title {
  padding: 8px 14px;
  font-size: 13px;
  font-weight: 600;
  color: #909399;
  letter-spacing: 0.5px;
}

.interaction-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 14px;
  cursor: pointer;
  transition: background 0.2s ease;
  border-radius: 8px;
  margin: 2px 6px;

  &:hover {
    background: #f8faff;
  }

  &.active {
    background: #eef3ff;
  }

  .interaction-item-left {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 14px;
    color: #303133;
  }

  .interaction-icon {
    font-size: 18px;
  }
}

.interaction-detail-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px;
  border-bottom: 1px solid #f3f4f6;
  cursor: pointer;
  transition: background 0.2s ease;

  &:hover {
    background: #f8faff;
  }

  .item-avatar {
    flex-shrink: 0;
  }

  .item-info {
    flex: 1;
    min-width: 0;

    .item-top {
      display: flex;
      align-items: center;
      gap: 6px;
      margin-bottom: 4px;

      .item-nickname {
        font-weight: 600;
        color: #303133;
        cursor: pointer;

        &:hover {
          color: #409eff;
        }
      }

      .item-action {
        font-size: 13px;
        color: #909399;
      }
    }

    .item-target-title {
      font-size: 13px;
      color: #409eff;
      margin-bottom: 2px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .item-content {
      font-size: 13px;
      color: #606266;
      margin-bottom: 4px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .item-time {
      font-size: 12px;
      color: #909399;
    }
  }
}

@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    align-items: stretch;

    .conversation-search {
      width: 100%;
    }
  }

  .message-layout {
    grid-template-columns: 1fr;
    min-height: 640px;
  }

  .hiddenMobile {
    display: none;
  }
}
</style>
