const app = getApp()

Page({
  data: {
    order: null,
    rating: 5,
    evaluation: '',
    videoPreviewVisible: false,
    videoPreviewSrc: '',
    loading: true,
    loadError: ''
  },

  onLoad(options) {
    const id = options && options.id
    if (id) this.loadDetail(id)
    else this.setData({ loading: false, loadError: '工单编号缺失' })
  },

  goBack() { wx.navigateBack() },
  retry() { const pages = getCurrentPages(); const current = pages[pages.length - 1]; const id = current && current.options && current.options.id; if (id) this.loadDetail(id) },
  callProperty() { wx.makePhoneCall({ phoneNumber: '06321234567' }) },
  editOrder() {
    const id = this.data.order && (this.data.order.orderId || this.data.order.workOrderId)
    if (id) wx.navigateTo({ url: `/pages/repair/submit/submit?editId=${id}` })
  },

  setRating(e) {
    this.setData({ rating: e.currentTarget.dataset.score })
  },

  bindEvalInput(e) {
    this.setData({ evaluation: e.detail.value })
  },

  previewImage(e) {
    const current = e.currentTarget.dataset.src
    const urls = (this.data.order.userFiles || [])
      .filter(f => f.fileType !== 'video')
      .map(f => f.fileUrl)
    wx.previewImage({
      current,
      urls
    })
  },

  previewVideo(e) {
    const current = e.currentTarget.dataset.src
    if (!current) {
      return
    }
    this.setData({
      videoPreviewVisible: true,
      videoPreviewSrc: current
    })
  },

  closeVideoPreview() {
    this.setData({
      videoPreviewVisible: false,
      videoPreviewSrc: ''
    })
  },

  stopTap() {},

  submitEvaluation() {
    if (!this.data.evaluation) {
      wx.showToast({ title: '请输入评价内容', icon: 'none' })
      return
    }

    wx.showLoading({ title: '提交中' })
    app.request({
      url: '/repair/evaluate',
      method: 'POST',
      data: {
        orderId: this.data.order.orderId,
        evaluation: this.data.evaluation,
        rating: this.data.rating
      }
    }).then(res => {
      wx.hideLoading()
      if (res.code === '200') {
        wx.showToast({ title: '评价成功' })
        this.loadDetail(this.data.order.orderId)
      } else {
        wx.showToast({ title: '评价失败', icon: 'none' })
      }
    }).catch(err => {
      wx.hideLoading()
      console.error(err)
    })
  },

  loadDetail(id) {
    wx.showLoading({ title: '加载中' })
    app.request({
      url: `/work-orders/${id}`,
      method: 'GET'
    }).then(res => {
      wx.hideLoading()
      if (res && (res.code === '200' || res.code === 200)) {
        const raw = res.data || {}
        const statusText = { PENDING_ASSIGNMENT: '待接单', ASSIGNED: '待接单', IN_PROGRESS: '处理中', PENDING_REVIEW: '处理中', COMPLETED: '已完成', CANCELLED: '已取消', REJECTED: '已取消' }
        const categoryName = raw.categoryName || raw.category || raw.faultTypeName || raw.typeName || '维修'
        const appointmentTime = raw.appointmentTimeRange || raw.appointment_time_range || raw.appointmentTime || raw.appointment_time || raw.expectedRepairTime || raw.expectRepairTime || raw.repairTime || ''
        const order = { ...raw,
          orderId: raw.orderId || raw.workOrderId,
          orderNo: raw.orderNo || raw.workOrderNo,
          createdTime: raw.createdTime || raw.createdAt,
          description: raw.description || raw.faultDescription || raw.summary,
          evaluation: raw.evaluation || raw.evaluationContent,
          rating: raw.rating || raw.evaluationScore,
          categoryName,
          appointmentTime,
          userFiles: Array.isArray(raw.userFiles) ? raw.userFiles : [],
          maintenanceFiles: Array.isArray(raw.maintenanceFiles) ? raw.maintenanceFiles : [],
          status: statusText[raw.status] || raw.status || '待处理'
        }
        this.setData({ order, loading: false, loadError: '' })
      } else {
        this.setData({ loading: false, loadError: (res && res.msg) || '工单不存在' })
        wx.showToast({ title: (res && res.msg) || '加载失败', icon: 'none' })
      }
    }).catch(err => {
      wx.hideLoading()
      console.error(err)
      this.setData({ loading: false, loadError: '网络异常，请稍后重试' })
    })
  },

  cancelOrder() {
    wx.showModal({
      title: '提示',
      content: '确定要取消该报修单吗？',
      success: (res) => {
        if (res.confirm) {
          app.request({
            url: `/repair/cancel/${this.data.order.orderId}`,
            method: 'POST'
          }).then(res => {
            if (res.code === '200') {
              wx.showToast({ title: '已取消' })
              this.loadDetail(this.data.order.orderId)
            } else {
              wx.showToast({ title: '取消失败', icon: 'none' })
            }
          })
        }
      }
    })
  }
})
