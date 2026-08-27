Page({
  data: {
    faqs: [
      { question: '报修后多久能上门维修？', answer: '普通报修工单一般在 24 小时内接单并安排上门；影响正常教学、生活的紧急故障（如停电停水、水管爆裂）会在 2 小时内响应处理。可在“我的报修”中随时查看工单进度。', open: false },
      { question: '如何查看报修进度？', answer: '进入首页点击“我的报修”，或点击底部“消息”查看进度通知。工单状态分为待接单、处理中、已完成、已取消四种，状态变化时会通过消息自动提醒您。', open: false },
      { question: '哪些问题属于物业维修范围？', answer: '包括教室及公共区域的水电设施、照明灯具、门窗五金、桌椅家具、门锁、下水管道等损坏问题。个人物品、实验室精密仪器等不在维修范围内，请联系相关归口部门处理。', open: false },
      { question: '提交报修后还能修改或取消吗？', answer: '工单处于“待接单”状态时，可在“我的报修”详情页中修改报修信息或取消工单；进入“处理中”后无法自行修改或取消，如有需要请联系物业服务中心。', open: false },
      { question: '紧急情况如何联系物业？', answer: '紧急情况请直接拨打物业服务中心电话 0632-XXXXXXX（服务时间 08:00 - 20:00），值班人员会第一时间响应；夜间突发情况可联系学校保卫处协助转接。', open: false }
    ],
    feedback: '',
    phone: ''
  },

  toggleFaq(e) {
    const index = e.currentTarget.dataset.index
    const faqs = this.data.faqs.map((item, i) => Object.assign({}, item, { open: i === index ? !item.open : false }))
    this.setData({ faqs })
  },

  onFeedbackInput(e) { this.setData({ feedback: e.detail.value }) },
  onPhoneInput(e) { this.setData({ phone: e.detail.value }) },

  submitFeedback() {
    if (!this.data.feedback.trim()) {
      wx.showToast({ title: '请填写问题和建议', icon: 'none' })
      return
    }
    wx.showToast({ title: '反馈提交成功', icon: 'success' })
    this.setData({ feedback: '', phone: '' })
  },

  goBack() { wx.navigateBack() }
})
