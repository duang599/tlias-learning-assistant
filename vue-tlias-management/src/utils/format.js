export function formatDate(value) {
  if (!value) return '—'
  return String(value).replace('T', ' ').slice(0, 10)
}

export function formatDateTime(value) {
  if (!value) return '—'
  return String(value).replace('T', ' ').replace(/\.\d+$/, '').slice(0, 19)
}

export function todayString() {
  const now = new Date()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${now.getFullYear()}-${month}-${day}`
}

export function pageItems(current, pages) {
  if (pages <= 1) return [1]
  if (pages <= 7) return Array.from({ length: pages }, (_, index) => index + 1)

  if (current <= 4) return [1, 2, 3, 4, 5, '...', pages]
  if (current >= pages - 3) return [1, '...', pages - 4, pages - 3, pages - 2, pages - 1, pages]
  return [1, '...', current - 1, current, current + 1, '...', pages]
}
