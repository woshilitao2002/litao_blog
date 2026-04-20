import http2 from '../utils/api2.js'
export const toplistDetail=()=>{
    return http2.get('/toplist/detail')
}
export const PlaylistTrack=(param)=>{
    return http2.get('/playlist/track/all',{
        params:param
    })
}
export const getSongUrl=(id)=>{
    return http2.get('/song/url/v1',{
        params:{
            id:id,
            level:'exhigh', // 尝试更高音质级别: standard, higher, exhigh, lossless, hires
            br: 320000      // 比特率参数，可能影响是否获取完整歌曲
        }
    })
}
export const getLyric=(id)=>{
    return http2.get('/lyric',{
        params:{ id }
    })
}
export const searchSongs=(params)=>{
    return http2.get('/search',{
        params:{
            keywords: params.keywords,
            offset: params.offset || 0,
            limit: params.limit || 20
        }
    })
}
