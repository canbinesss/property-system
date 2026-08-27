const app = getApp()

Page({
  data: {
    order: null,
    loading: true,
    images: [],
    uploading: false,
    evaluation: null,
    replyText: ''
  },

  onLoad(options) {
    if (options.id) {
      // 预设状态用于避免后端缓存造成的显示延迟
      if (options.status) {
        this.setData({ order: { ...(this.data.order || {}), orderId: Number(options.id), status: decodeURIComponent(options.status) } })
      }
      this.loadDetail(options.id)
    }
  },

  loadDetail(id) {
    app.request({
      url: `/work-orders/admin/${id}`
    }).then(res => {
      if (res.code === '200') {
        const raw = res.data || {}
        const statusText = {
          PENDING_ASSIGNMENT: '待接单', ASSIGNED: '已派单', ACCEPTED: '已接单',
          PROCESSING: '处理中', PENDING_REVIEW: '待复核', CLOSED: '已完成', CANCELLED: '已取消'
        }
        const status = statusText[raw.status] || raw.status || ''
        const merged = {
          ...raw,
          orderId: raw.workOrderId || raw.orderId,
          orderNo: raw.workOrderNo || raw.orderNo,
          createdTime: raw.createdAt || raw.createdTime || '',
          description: raw.faultDescription || raw.summary || raw.description || '',
          phone: raw.contactPhone || raw.phone || '',
          appointmentTime: raw.appointmentTimeRange || raw.appointment_time_range || raw.appointmentTime || raw.appointment_time || '',
          rawStatus: raw.status || '',
          status,
          statusClass: status === '待接单' ? 'pending' : (status === '已完成' ? 'done' : (status === '已取消' ? 'cancelled' : 'processing')),
          statusDesc: status === '待接单' ? '等待维修人员接单处理' : (status === '已完成' ? '工单已完成' : (status === '已取消' ? '工单已取消' : '工单正在处理中')),
          contactInitial: '业'
        }
        this.setData({ order: merged, loading: false })
      } else {
        wx.showToast({ title: res.msg || '加载失败', icon: 'none' })
      }
    }).catch(err => {
      console.error(err)
      this.setData({ loading: false })
    })
  },

  callUser(e) {
    const phone = e.currentTarget.dataset.phone
    if (phone) wx.makePhoneCall({ phoneNumber: String(phone) })
  },

  goBack() {
    wx.navigateBack({ delta: 1 })
  },

  acceptOrder() {
    const id = this.data.order && this.data.order.orderId
    if (!id) return
    wx.showModal({ title: '确认接单', content: '确认接收该报修工单吗？', success: result => {
      if (!result.confirm) return
      wx.showLoading({ title: '接单中...' })
      app.request({ url: `/work-orders/${id}/accept`, method: 'POST' }).then(res => {
        wx.hideLoading()
        if (res && (res.code === '200' || res.code === 200)) {
          wx.showToast({ title: '接单成功' })
          this.loadDetail(id)
        } else wx.showToast({ title: (res && res.msg) || '接单失败', icon: 'none' })
      }).catch(() => { wx.hideLoading(); wx.showToast({ title: '网络异常', icon: 'none' }) })
    } })
  },

  previewImage(e) {
    const current = e.currentTarget.dataset.src
    const urls = (this.data.order && this.data.order.files || [])
      .filter(file => file.fileType !== 'video' && file.fileUrl)
      .map(file => file.fileUrl)
    wx.previewImage({ current, urls: urls.length ? urls : [current] })
  },

  chooseImages() {
    const remain = 9 - this.data.images.length
    if (remain <= 0) {
      wx.showToast({ title: '最多选择9张', icon: 'none' })
      return
    }
    wx.chooseImage({
      count: remain,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        this.setData({ images: this.data.images.concat(res.tempFilePaths) })
      }
    })
  },

  removeImage(e) {
    const idx = e.currentTarget.dataset.index
    const arr = this.data.images.slice()
    arr.splice(idx, 1)
    this.setData({ images: arr })
  },

  handleAction(e) {
    const action = e.currentTarget.dataset.action
    // action: 'accept' (接单/开始维修), 'complete' (完成)
    let newStatus = ''
    let confirmContent = ''
    
    if (action === 'accept') {
      newStatus = '维修中'
      confirmContent = '确认接单并开始维修吗？'
    }

    wx.showModal({
      title: '确认操作',
      content: confirmContent,
      success: (res) => {
        if (res.confirm) {
          this.updateStatus(newStatus)
        }
      }
    })
  },

  updateStatus(status) {
    wx.showLoading({ title: '提交中...' })
    const employee = wx.getStorageSync('employee') || app.globalData.employee || {}
    const workerId = employee.employeeId || employee.id || 0
    const req = status === '维修中' 
      ? { url: '/repair/accept', method: 'POST', data: { orderId: this.data.order.orderId, workerId } }
      : { url: '/repair/updateStatus', method: 'POST', data: { orderId: this.data.order.orderId, status } }
    app.request(req).then(res => {
      wx.hideLoading()
      if (res.code === '200') {
        wx.showToast({ title: '操作成功' })
        // 本地更新状态，避免等待接口刷新
        this.setData({ 'order.status': status })
        // 重新拉取详情确保数据和附件最新
        this.loadDetail(this.data.order.orderId)
      } else {
        wx.showToast({ title: res.msg || '操作失败', icon: 'none' })
      }
    }).catch(err => {
      wx.hideLoading()
      wx.showToast({ title: '网络错误', icon: 'none' })
    })
  },

  // 上传所有选择的图片并完成维修
  async completeWithImages() {
    if (!this.data.order) return
    if (this.data.images.length === 0) {
      wx.showToast({ title: '请先选择图片', icon: 'none' })
      return
    }
    try {
      await this.validateImageSizes()
    } catch (err) {
      wx.showToast({ title: err || '附件大小不符合要求', icon: 'none' })
      return
    }
    const baseUrl = app.globalData.baseUrl
    const token = app.globalData.token || wx.getStorageSync('token') || ''
    this.setData({ uploading: true })
    try {
      const uploadOne = (filePath) => new Promise((resolve, reject) => {
        wx.uploadFile({
          url: `${baseUrl}/files/upload`,
          name: 'file',
          filePath,
          header: token ? { Authorization: 'Bearer ' + token, 'X-User-Id': String((wx.getStorageSync('employee') || {}).userId || '') } : {},
          formData: { folder: 'repair' },
          success: (res) => {
            try {
              const data = JSON.parse(res.data)
              if (data.code === '200') {
                resolve(data.data) // 返回文件URL
              } else {
                reject(data.msg || '上传失败')
              }
            } catch (e) {
              reject('响应解析失败')
            }
          },
          fail: reject
        })
      })
      const urls = []
      for (const p of this.data.images) {
        const url = await uploadOne(p)
        urls.push(url)
      }
      // 调用完成接口，保存附件并置为已完成
      const employee = wx.getStorageSync('employee') || app.globalData.employee || {}
      await app.request({
        url: '/repair/complete',
        method: 'POST',
        data: {
          orderId: this.data.order.orderId,
          fileUrls: urls,
          uploaderId: employee.employeeId || employee.id || 0
        }
      })
      wx.showToast({ title: '已完成维修' })
      // 状态更新及清理
      this.setData({ images: [], uploading: false, 'order.status': '已完成' })
      // 重新加载详情
      setTimeout(() => {
        this.loadDetail(this.data.order.orderId)
      }, 1000)
    } catch (err) {
      console.error(err)
      this.setData({ uploading: false })
      wx.showToast({ title: '上传失败', icon: 'none' })
    }
  }
  ,
  validateImageSizes() {
    const maxSingleSize = 5 * 1024 * 1024
    const maxTotalSize = 35 * 1024 * 1024
    return Promise.all(this.data.images.map(filePath => new Promise((resolve, reject) => {
      wx.getFileInfo({
        filePath,
        success: info => resolve(info.size),
        fail: () => reject('无法读取图片大小，请重新选择')
      })
    }))).then(sizes => {
      if (sizes.some(size => size > maxSingleSize)) {
        return Promise.reject('单张图片不能超过5MB')
      }
      if (sizes.reduce((total, size) => total + size, 0) > maxTotalSize) {
        return Promise.reject('全部图片合计不能超过35MB')
      }
    })
  }
  ,
  loadEvaluation(orderId) {
    app.request({
      url: `/repair/evaluation/${orderId}`,
      method: 'GET'
    }).then(res => {
      if (res.code === '200') {
        this.setData({ evaluation: res.data || null })
      }
    })
  },
  submitReply() {
    if (!this.data.replyText) {
      wx.showToast({ title: '请输入回复内容', icon: 'none' })
      return
    }
    wx.showLoading({ title: '提交中...' })
    const evalId = this.data.evaluation && this.data.evaluation.evalId
    app.request({
      url: `/repair/evaluation/reply?evalId=${evalId}&replyContent=${encodeURIComponent(this.data.replyText)}`,
      method: 'POST'
    }).then(res => {
      wx.hideLoading()
      if (res.code === '200') {
        wx.showToast({ title: '已回复' })
        this.setData({ replyText: '' })
        this.loadEvaluation(this.data.order.orderId)
      } else {
        wx.showToast({ title: res.msg || '提交失败', icon: 'none' })
      }
    }).catch(() => {
      wx.hideLoading()
      wx.showToast({ title: '网络错误', icon: 'none' })
    })
  }
})
