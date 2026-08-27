const app = getApp()

Page({
  data: {
    categories: [],
    categoryIndex: null,
    locations: ['食堂', '教学楼', '宿舍', '体育馆', '其他'],
    locationIndex: null,
    description: '',
    detailLocation: '',
    contactName: '',
    phone: '',
    buildingNo: '',
    unitNo: '',
    roomNo: '',
    files: [],
    videoPreviewVisible: false,
    videoPreviewSrc: '',
    priority: 'normal', // 优先级，默认为普通
    date: '', time: '', appointmentTimeRange: '',
    dateOptions: [],
    timeSlots: [{ value: '09:00-12:00', label: '09:00 ～ 12:00' }, { value: '14:00-17:00', label: '14:00 ～ 17:00' }, { value: '18:00-20:30', label: '18:00 ～ 20:30' }],
    selectedDateIndex: 0, selectedTimeIndex: null,
    dateText: '',
    startDate: '', // 可选日期开始
    endDate: '' // 可选日期结束
    ,confirmType: '', submitting: false, successOrder: '', editId: ''
  },

  onLoad(options) {
    const user = wx.getStorageSync('user')
    const token = app.globalData.token || wx.getStorageSync('token') || user?.token
    if (!user || !token) {
      wx.redirectTo({ url: '/pages/login/login' })
      return
    }
    const buildingNo = user?.buildingNo || '1'
    const unitNo = user?.unitNo || '1'
    const roomNo = user?.roomNo || '101'
    this.setData({
      editId: options && options.editId || '',
      phone: user?.phone || '',
      contactName: user?.nickname || user?.name || '',
      buildingNo,
      unitNo,
      roomNo
    })
    
    const now = new Date()
    const endDate = new Date()
    endDate.setDate(endDate.getDate() + 30)
    
    const formatDate = (date) => {
      const year = date.getFullYear()
      const month = (date.getMonth() + 1).toString().padStart(2, '0')
      const day = date.getDate().toString().padStart(2, '0')
      return `${year}-${month}-${day}`
    }

    const formatTime = (date) => {
      const hours = date.getHours().toString().padStart(2, '0')
      const minutes = date.getMinutes().toString().padStart(2, '0')
      return `${hours}:${minutes}`
    }
    
    const initialDate = formatDate(now)
    const initialTime = '09:00'
    const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
    const dateOptions = Array.from({ length: 7 }, (_, index) => {
      const valueDate = new Date(now); valueDate.setDate(now.getDate() + index)
      const value = formatDate(valueDate)
      const label = index === 0 ? `今天·${weekdays[valueDate.getDay()]}` : index === 1 ? `明天·${weekdays[valueDate.getDay()]}` : `${index}天后·${weekdays[valueDate.getDay()]}`
      return { value, label }
    })

    this.setData({
      date: initialDate, time: initialTime, dateOptions,
      selectedDateIndex: 0, selectedTimeIndex: null,
      dateText: `${initialDate} ${initialTime}`,
      startDate: formatDate(now),
      endDate: formatDate(endDate)
    })
  },

  onShow() {
    this.loadCategories()
  },

  loadEditOrder() {
    if (!this.data.editId) return
    app.request({ url: `/work-orders/${this.data.editId}`, method: 'GET' }).then(res => {
      if (!res || (res.code !== '200' && res.code !== 200)) return
      const order = res.data || {}
      const location = String(order.location || '')
      const locationIndex = this.data.locations.findIndex(item => location.indexOf(item) >= 0)
      const categoryId = order.categoryId || order.category_id
      const categoryName = order.categoryName || order.category || ''
      const categoryIndex = this.data.categories.findIndex(item => String(item.categoryId) === String(categoryId) || item.categoryName === categoryName)
      const appointment = String(order.appointmentTime || order.appointment_time || '')
      const appointmentRange = String(order.appointmentTimeRange || order.appointment_time_range || '')
      const parts = appointment.split(/[ T]/)
      this.setData({
        locationIndex: locationIndex >= 0 ? locationIndex : null,
        categoryIndex: categoryIndex >= 0 ? categoryIndex : null,
        detailLocation: location.replace(locationIndex >= 0 ? this.data.locations[locationIndex] : '', '').trim(),
        description: order.description || order.faultDescription || order.summary || '',
        phone: order.contactPhone || order.phone || this.data.phone,
        date: parts[0] || this.data.date,
        time: (parts[1] || this.data.time).slice(0, 5),
        appointmentTimeRange: appointmentRange,
        selectedDateIndex: this.data.dateOptions.findIndex(item => item.value === (parts[0] || this.data.date)),
        selectedTimeIndex: this.data.timeSlots.findIndex(item => appointmentRange.indexOf(item.value) >= 0),
        dateText: appointmentRange || appointment || this.data.dateText
      })
    })
  },

  chooseMedia() {
    if (this.data.files.length >= 6) {
      wx.showToast({ title: '最多上传6个', icon: 'none' })
      return
    }
    wx.showActionSheet({
      itemList: ['选图片', '选视频'],
      success: (res) => {
        if (res.tapIndex === 0) {
          this.chooseImages()
        } else if (res.tapIndex === 1) {
          this.chooseVideo()
        }
      }
    })
  },

  chooseImages() {
    wx.chooseImage({
      count: 6 - this.data.files.length,
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const paths = res.tempFilePaths || []
        if (!paths.length) {
          return
        }
        const newFiles = paths.map(path => ({ path, type: 'image' }))
        this.setData({ files: this.data.files.concat(newFiles) })
      }
    })
  },

  chooseVideo() {
    if (this.data.files.length >= 6) {
      wx.showToast({ title: '最多上传6个', icon: 'none' })
      return
    }
    wx.chooseVideo({
      sourceType: ['album', 'camera'],
      compressed: true,
      maxDuration: 30,
      success: (res) => {
        if (!res.tempFilePath) {
          return
        }
        wx.showLoading({ title: '转码中' })
        wx.compressVideo({
          src: res.tempFilePath,
          quality: 'medium',
          success: (comp) => {
            const path = comp.tempFilePath || res.tempFilePath
            const newFile = { path, type: 'video' }
            this.setData({ files: this.data.files.concat([newFile]) })
          },
          fail: () => {
            const newFile = { path: res.tempFilePath, type: 'video' }
            this.setData({ files: this.data.files.concat([newFile]) })
          },
          complete: () => {
            wx.hideLoading()
          }
        })
      }
    })
  },

  previewFile(e) {
    const { src, type } = e.currentTarget.dataset
    if (type === 'video') {
      this.setData({
        videoPreviewVisible: true,
        videoPreviewSrc: src
      })
      return
    }
    const imageUrls = this.data.files
      .filter(f => f.type !== 'video')
      .map(f => f.path)
    wx.previewImage({
      current: src,
      urls: imageUrls
    })
  },

  closeVideoPreview() {
    this.setData({
      videoPreviewVisible: false,
      videoPreviewSrc: ''
    })
  },

  stopTap() {},

  deleteFile(e) {
    const index = e.currentTarget.dataset.index
    const files = this.data.files
    files.splice(index, 1)
    this.setData({ files })
  },

  uploadSingleFile(file) {
    return new Promise((resolve, reject) => {
      const rawBaseUrl = wx.getStorageSync('baseUrl') || app.globalData.baseUrl || ''
      const baseUrl = rawBaseUrl.replace(/\/$/, '')
      const storedUser = wx.getStorageSync('user') || {}
      const token = app.globalData.token || wx.getStorageSync('token') || storedUser.token || ''
      const authHeader = token ? (token.startsWith('Bearer ') ? token : `Bearer ${token}`) : ''
      const headers = { Authorization: authHeader, 'X-User-Id': String(storedUser.userId || '') }
      wx.uploadFile({
        url: `${baseUrl}/files/upload`,
        filePath: file.path,
        name: 'file',
        header: headers,
        formData: { folder: 'repair' },
        timeout: 30000,
        success: (res) => {
          if (res.statusCode === 200) {
            try {
              const data = JSON.parse(res.data)
              if (data.code === '200') {
                resolve(data.data)
              } else {
                reject(data.msg || '上传失败')
              }
            } catch (e) {
              reject('响应解析失败')
            }
          } else {
            reject(`上传失败(${res.statusCode})`)
          }
        },
        fail: (err) => {
          reject(err && err.errMsg ? err.errMsg : '上传失败')
        }
      })
    })
  },

  loadCategories() {
    app.request({
      url: '/repair/categories',
      method: 'GET'
    }).then(res => {
      const categories = Array.isArray(res) ? res : res && res.data
      this.setData({ categories: Array.isArray(categories) ? categories : [] }, () => this.loadEditOrder())
    }).catch(() => {
      this.setData({ categories: [] })
    })
  },

  bindCategoryChange(e) {
    this.setData({ categoryIndex: e.detail.value })
  },

  bindLocationChange(e) {
    this.setData({ locationIndex: e.detail.value })
  },

  bindDescriptionInput(e) {
    this.setData({ description: e.detail.value })
  },

  bindDetailInput(e) { this.setData({ detailLocation: e.detail.value }) },
  bindContactNameInput(e) { this.setData({ contactName: e.detail.value }) },
  goBack() { wx.navigateBack() },
  noop() {},
  closeConfirm() { this.setData({ confirmType: '' }) },
  cancel() { this.setData({ confirmType: 'cancel' }) },
  confirmAction() {
    if (this.data.confirmType === 'cancel') {
      this.setData({ confirmType: '', files: [], description: '', detailLocation: '', categoryIndex: null, locationIndex: null })
      wx.navigateBack(); return
    }
    this.setData({ confirmType: '', submitting: true }); this.submitConfirmed()
  },
  callProperty() { wx.makePhoneCall({ phoneNumber: '06321234567' }) },
  viewMine() { this.setData({ successOrder: '' }); wx.navigateTo({ url: '/pages/repair/list/list' }) },
  goHome() { this.setData({ successOrder: '' }); wx.navigateTo({ url: '/pages/index/index' }) },

  bindPhoneInput(e) {
    this.setData({ phone: e.detail.value })
  },

  bindBuildingInput(e) {
    this.setData({ buildingNo: e.detail.value })
  },

  bindUnitInput(e) {
    this.setData({ unitNo: e.detail.value })
  },

  bindRoomInput(e) {
    this.setData({ roomNo: e.detail.value })
  },

  // 处理优先级选择
  bindPriorityChange(e) {
    this.setData({ priority: e.detail.value })
  },

  selectDate(e) { const index = Number(e.currentTarget.dataset.index); const date = this.data.dateOptions[index].value; const slot = this.data.selectedTimeIndex === null ? null : this.data.timeSlots[this.data.selectedTimeIndex]; this.setData({ selectedDateIndex: index, date, appointmentTimeRange: slot ? `${date} ${slot.label}` : '', dateText: slot ? `${date} ${slot.label}` : date }) },
  selectTime(e) { const index = Number(e.currentTarget.dataset.index); const slot = this.data.timeSlots[index]; const date = this.data.date || this.data.dateOptions[0].value; this.setData({ selectedTimeIndex: index, time: slot.value.split('-')[0], appointmentTimeRange: `${date} ${slot.label}`, dateText: `${date} ${slot.label}` }) },

  submit() {
    // 检查表单数据
    if (this.data.categoryIndex === null) {
      wx.showToast({ title: '请选择类别', icon: 'none' })
      return
    }
    if (!this.data.description) {
      wx.showToast({ title: '请填写描述', icon: 'none' })
      return
    }
    if (this.data.locationIndex === null) {
      wx.showToast({ title: '请选择报修位置', icon: 'none' })
      return
    }
    if (!this.data.date || this.data.selectedTimeIndex === null) {
      wx.showToast({ title: '请选择预约上门时间', icon: 'none' })
      return
    }
    if (!this.data.phone) {
      wx.showToast({ title: '请填写联系电话', icon: 'none' })
      return
    }
    if (!this.data.contactName) { wx.showToast({ title: '请填写联系人姓名', icon: 'none' }); return }
    if (!/^1\d{10}$/.test(this.data.phone)) { wx.showToast({ title: '请输入正确的联系电话', icon: 'none' }); return }
    if (!this.data.detailLocation) { wx.showToast({ title: '请填写详细位置', icon: 'none' }); return }
    this.setData({ confirmType: 'submit' })
  },

  submitConfirmed() {
    this.validateUploadFiles().then(() => {
      const uploadPromises = this.data.files.map(file => this.uploadSingleFile(file))
      return Promise.all(uploadPromises).then(urls => this.submitOrder(urls))
    }).catch(err => {
      this.setData({ submitting: false })
      wx.showToast({ title: err || '附件上传失败', icon: 'none' })
    })
  },

  validateUploadFiles() {
    const maxSingleSize = 5 * 1024 * 1024
    const maxTotalSize = 35 * 1024 * 1024
    return Promise.all(this.data.files.map(file => new Promise((resolve, reject) => {
      wx.getFileInfo({
        filePath: file.path,
        success: info => resolve(info.size),
        fail: () => reject('无法读取附件大小，请重新选择')
      })
    }))).then(sizes => {
      if (sizes.some(size => size > maxSingleSize)) {
        return Promise.reject('单张图片或视频不能超过5MB')
      }
      const totalSize = sizes.reduce((total, size) => total + size, 0)
      if (totalSize > maxTotalSize) {
        return Promise.reject('全部附件合计不能超过35MB')
      }
    })
  },

  submitOrder(fileUrls) {
    const user = wx.getStorageSync('user') || {}
    
    const data = {
      userId: user.userId || null,
      categoryId: this.data.categories[this.data.categoryIndex].categoryId,
      location: this.data.locations[this.data.locationIndex],
      description: this.data.description,
      phone: this.data.phone,
      buildingNo: parseInt(this.data.buildingNo) || 0,
      unitNo: parseInt(this.data.unitNo) || 0,
      roomNo: parseInt(this.data.roomNo) || 0,
      priority: this.data.priority,
      appointmentTime: `${this.data.date} ${this.data.time}:00`,
      appointmentTimeRange: this.data.appointmentTimeRange,
      status: '待处理',
      fileUrls: fileUrls // Pass URLs to backend
    }

    const isEditing = Boolean(this.data.editId)
    app.request({
      url: isEditing ? `/work-orders/${this.data.editId}/repair` : '/work-orders/repair',
      method: isEditing ? 'PUT' : 'POST',
      data: {
        title: `${this.data.locations[this.data.locationIndex]}报修`,
        summary: this.data.description,
        priority: this.data.priority === 'urgent' ? 'URGENT' : 'NORMAL',
        categoryId: data.categoryId,
        faultDescription: data.description,
      location: `${data.location} ${this.data.detailLocation}`,
        contactPhone: data.phone,
        appointmentTime: data.appointmentTime,
        appointmentTimeRange: data.appointmentTimeRange
      }
    }).then(res => {
      wx.hideLoading()
      if (res && (res.code === '200' || res.code === 200)) {
        const orderId = res.data && (res.data.workOrderId || res.data.id)
        const links = (fileUrls || []).map(file => {
          if (!file || !file.fileId || !orderId) return Promise.resolve()
          return app.request({
            url: '/files/link', method: 'POST',
            data: { fileId: file.fileId, businessType: 'WORK_ORDER', businessId: orderId, fileRole: '现场附件' }
          })
        })
        Promise.all(links).then(() => {
          this.setData({ submitting: false, successOrder: String(orderId || this.data.editId || '已创建') })
        })
      } else {
        wx.showToast({ title: res.msg || '提交失败', icon: 'none' })
      }
    }).catch(err => {
      wx.hideLoading(); this.setData({ submitting: false })
      wx.showToast({ title: '网络异常', icon: 'none' })
      console.error('提交失败:', err)
    })
  }
})
