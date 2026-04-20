import dayjs from 'dayjs'
export const dateFormatYmd=(data,formats)=>{
  return dayjs(data).format(formats)
}