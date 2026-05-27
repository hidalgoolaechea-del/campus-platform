/** 空头像占位（由 Vite public 提供） */
export const DEFAULT_AVATAR = '/images/avatar-placeholder.svg'

/**
 * 将后端返回的头像地址转为与当前页同源的 /uploads/... 或保留外链。
 * 避免硬编码后端地址导致在其它端口/域名下图片无法加载。
 */
export function normalizeAvatar(rawAvatar) {
  const s = String(rawAvatar || '').trim()
  if (!s) {
    return DEFAULT_AVATAR
  }

  // 前端 public 下静态图（含 mock）
  if (s.startsWith('/images/') || s === DEFAULT_AVATAR) {
    return s
  }

  if (s.startsWith('/uploads/')) {
    return s
  }
  if (s.startsWith('uploads/')) {
    return `/${s}`
  }

  if (s.startsWith('http://') || s.startsWith('https://')) {
    try {
      const u = new URL(s)
      if (u.pathname.startsWith('/uploads/')) {
        return u.pathname + u.search
      }
      return s
    } catch {
      return s
    }
  }

  return s
}
