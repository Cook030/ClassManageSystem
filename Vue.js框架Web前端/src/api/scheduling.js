import axios from '@/utils/request'
import { AI_SCHEDULING_API_BASE } from '@/config/api'

export const generateSchedule = async (params) => {
  return axios.post(`${AI_SCHEDULING_API_BASE}/ai-scheduling/generate`, params)
}

export const getScheduleProgress = (taskId) => {
  return axios.get(`${AI_SCHEDULING_API_BASE}/ai-scheduling/progress/${taskId}`)
} 