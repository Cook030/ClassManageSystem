import { defineStore } from 'pinia'

export const useSchedulingStore = defineStore('scheduling', {
  state: () => ({
    currentSchedule: null,
    aiProgress: 0,
    constraints: []
  }),
  actions: {
    async startAIScheduling(params) {
      const { data } = await generateSchedule(params)
      this.currentSchedule = data
    }
  }
}) 