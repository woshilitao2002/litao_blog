import http from '@/utils/request'

export const getAlbumList = () => http.get('/web/albums/list')
export const getAlbumDetail = (albumId) => http.get(`/web/albums/${albumId}`)
