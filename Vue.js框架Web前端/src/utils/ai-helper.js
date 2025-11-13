export const validateSchedulingParams = (params) => {
  const requiredFields = ['courseList', 'teacherList', 'timeSlots']
  return requiredFields.every(field => params[field]?.length > 0)
}

export const formatForAI = (data) => {
  return data.map(item => ({
    ...item,
    constraints: item.constraints.join(',')
  }))
} 