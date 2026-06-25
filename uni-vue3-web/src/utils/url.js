import { MINIO_URL } from '@/config'

export function getResourceUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return `${MINIO_URL}${path}`
}

export function getCoverUrl(article) {
  const cover = article?.articleCover || article?.cover
  if (!cover) return ''
  return getResourceUrl(cover)
}
