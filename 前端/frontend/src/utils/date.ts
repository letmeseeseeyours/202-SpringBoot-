import dayjs from 'dayjs'

/**
 * 日期时间工具函数
 */

/**
 * 格式化日期
 * @param date 日期字符串或 Date 对象
 * @param format 格式，默认 'YYYY-MM-DD'
 */
export const formatDate = (date: string | Date | null | undefined, format = 'YYYY-MM-DD'): string => {
  if (!date) return ''
  return dayjs(date).format(format)
}

/**
 * 格式化日期时间
 * @param date 日期字符串或 Date 对象
 * @param format 格式，默认 'YYYY-MM-DD HH:mm:ss'
 */
export const formatDateTime = (date: string | Date | null | undefined, format = 'YYYY-MM-DD HH:mm:ss'): string => {
  if (!date) return ''
  return dayjs(date).format(format)
}

/**
 * 格式化时间
 * @param date 日期字符串或 Date 对象
 * @param format 格式，默认 'HH:mm:ss'
 */
export const formatTime = (date: string | Date | null | undefined, format = 'HH:mm:ss'): string => {
  if (!date) return ''
  return dayjs(date).format(format)
}

/**
 * 获取今天的日期字符串
 */
export const getToday = (): string => {
  return dayjs().format('YYYY-MM-DD')
}

/**
 * 获取明天的日期字符串
 */
export const getTomorrow = (): string => {
  return dayjs().add(1, 'day').format('YYYY-MM-DD')
}

/**
 * 判断日期是否为今天
 */
export const isToday = (date: string | Date): boolean => {
  return dayjs(date).isSame(dayjs(), 'day')
}

/**
 * 判断日期是否为明天
 */
export const isTomorrow = (date: string | Date): boolean => {
  return dayjs(date).isSame(dayjs().add(1, 'day'), 'day')
}

/**
 * 判断日期是否在过去
 */
export const isPast = (date: string | Date): boolean => {
  return dayjs(date).isBefore(dayjs(), 'day')
}

/**
 * 判断日期是否在未来
 */
export const isFuture = (date: string | Date): boolean => {
  return dayjs(date).isAfter(dayjs(), 'day')
}

/**
 * 获取时间段选项
 */
export const getTimeSlots = () => {
  return [
    { label: '08:00-12:00', start: '08:00:00', end: '12:00:00' },
    { label: '14:00-18:00', start: '14:00:00', end: '18:00:00' },
    { label: '19:00-22:00', start: '19:00:00', end: '22:00:00' }
  ]
}

/**
 * 禁用过去的日期（用于日期选择器）
 */
export const disablePastDates = (time: Date) => {
  return time.getTime() < new Date().setHours(0, 0, 0, 0)
}

