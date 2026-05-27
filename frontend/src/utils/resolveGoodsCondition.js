const CONDITION_MAP = [
  { keys: ['全新', 'brand_new', 'new'], text: '全新', tagType: 'success' },
  { keys: ['九成新', '9成新', 'almost_new', 'like_new'], text: '九成新', tagType: 'primary' },
  { keys: ['八成新', '8成新', 'good'], text: '八成新', tagType: 'warning' },
  { keys: ['七成新', '7成新', 'fair'], text: '七成新', tagType: 'info' },
  { keys: ['六成', '5成', 'old', 'used'], text: '一般', tagType: 'info' }
]

export const resolveGoodsCondition = (rawCondition) => {
  const value = String(rawCondition || '').trim().toLowerCase()
  if (!value) return { text: '未知', tagType: 'info' }
  const matched = CONDITION_MAP.find(item => item.keys.some(key => value.includes(String(key).toLowerCase())))
  if (matched) {
    return { text: matched.text, tagType: matched.tagType }
  }
  return { text: rawCondition || '未知', tagType: 'info' }
}

