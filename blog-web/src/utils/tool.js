import dayjs from 'dayjs'
//防抖
export function debounce(fn, delay) {
  let timer = null;
  return function () {
    if (timer) {
      clearTimeout(timer);
    }
    timer = setTimeout(() => {
      fn.apply(this, arguments);
    }, delay);
  };
}
//日期工具
export const dateFormatYmd=(data,formats)=>{
  return dayjs(data).format(formats)
}
//计算天数
export const daysExact=(startDate)=>{
  const now = dayjs(); // 获取当前时
  const start = dayjs(startDate); // 解析起始时间
const diffInMs = now.diff(start);
const oneDayInMs = 24 * 60 * 60 * 1000;
const daysExact = diffInMs / oneDayInMs;
return daysExact.toFixed(0);
}


/**
 * 获取MinIO服务器地址
 * @returns {string} MinIO服务器地址
 */
export const getMinioUrl = () => {
  return import.meta.env.VITE_MINIO_URL;
};
/**
 * 获取完整的MinIO资源URL
 * @param {string} path - 资源相对路径
 * @returns {string} 完整的MinIO资源URL
 */
export const getMinioResourceUrl = (path) => {
  if (!path) return '';
  return `${getMinioUrl()}${path}`;
};