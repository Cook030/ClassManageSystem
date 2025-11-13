const statistics = ref({
  totalRooms: 290,          // 总教室数
  scheduledRooms: 188,      // 已排课教室数
  utilizationRate: '64.83', // 利用率 (188/290 * 100).toFixed(2)
  // ... 其他统计数据保持不变 ...
})

// 更新卡片数据
const cardData = ref([
  {
    title: '教室总数',
    value: 290,
    unit: '间',
    icon: 'School',
    color: '#409EFF'
  },
  {
    title: '排班教室',
    value: 188,
    unit: '间',
    icon: 'Calendar',
    color: '#67C23A'
  },
  {
    title: '教室利用率',
    value: '64.83',
    unit: '%',
    icon: 'DataAnalysis',
    color: '#E6A23C'
  },
  // ... 其他卡片数据保持不变 ...
])

// 更新图表数据
const chartData = computed(() => ({
  // ... 其他图表数据保持不变 ...
  roomUtilization: {
    used: 188,
    unused: 102, // 290 - 188
    rate: '64.83%'
  }
}))

// 更新饼图数据
const pieOptions = computed(() => ({
  series: [
    {
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      label: {
        show: true,
        position: 'center',
        formatter: '64.83%\n利用率'
      },
      data: [
        { value: 188, name: '已使用教室' },
        { value: 102, name: '未使用教室' }
      ]
    }
  ]
  // ... 其他配置保持不变 ...
})) 