export const SCHEDULE_PERIODS = [
  { period: 1, label: '第1节', startTime: '08:20', endTime: '09:05' },
  { period: 2, label: '第2节', startTime: '09:15', endTime: '10:00' },
  { period: 3, label: '第3节', startTime: '10:10', endTime: '10:55' },
  { period: 4, label: '第4节', startTime: '11:05', endTime: '11:50' },
  { period: 5, label: '中午1', startTime: '12:00', endTime: '13:00' },
  { period: 6, label: '中午2', startTime: '13:00', endTime: '14:00' },
  { period: 7, label: '第5节', startTime: '14:00', endTime: '14:45' },
  { period: 8, label: '第6节', startTime: '14:55', endTime: '15:40' },
  { period: 9, label: '第7节', startTime: '15:50', endTime: '16:35' },
  { period: 10, label: '第8节', startTime: '16:45', endTime: '17:30' },
  { period: 11, label: '第9节', startTime: '19:00', endTime: '19:45' },
  { period: 12, label: '第10节', startTime: '19:55', endTime: '20:40' },
  { period: 13, label: '第11节', startTime: '20:50', endTime: '21:35' },
  { period: 14, label: '第12节', startTime: '21:45', endTime: '22:30' }
]

export const GRID_START_TIME = '08:20'
export const GRID_END_TIME = '22:30'

export const timeToMinutes = (t) => {
  if (!t) return 0
  const [h, m] = String(t).split(':').map(Number)
  return h * 60 + (m || 0)
}

export const getPeriodByNumber = (period) => {
  return SCHEDULE_PERIODS.find((item) => item.period === Number(period))
}

export const applyPeriodTimes = (course) => {
  const startPeriod = Number(course.startPeriod ?? course.start_period)
  const endPeriod = Number(course.endPeriod ?? course.end_period ?? startPeriod)
  const start = getPeriodByNumber(startPeriod)
  const end = getPeriodByNumber(endPeriod || startPeriod)
  if (start) {
    course.startTime = start.startTime
  }
  if (end) {
    course.endTime = end.endTime
  }
  return course
}

export const normalizeScheduleCourse = (course) => {
  const normalized = {
    courseName: course.courseName || course.course_name || course['课程名'] || '',
    teacher: course.teacher || course['教师'] || '',
    classroom: course.classroom || course['教室'] || course['上课地点'] || '',
    dayOfWeek: course.dayOfWeek || course.day_of_week || 1,
    startTime: course.startTime || course.start_time || GRID_START_TIME,
    endTime: course.endTime || course.end_time || '09:05',
    startWeek: course.startWeek || course.start_week || 1,
    endWeek: course.endWeek || course.end_week || 16,
    weekPattern: course.weekPattern || course.week_pattern || 'all',
    color: course.color,
    remarks: course.remarks || course['备注'] || '',
    startPeriod: course.startPeriod ?? course.start_period,
    endPeriod: course.endPeriod ?? course.end_period
  }
  if (normalized.startPeriod) {
    applyPeriodTimes(normalized)
  }
  return normalized
}
