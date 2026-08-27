const app = getApp()

Page({
  data: {
    user: null,
    nickname: '',
    phone: '',
    saving: false
  },

  onLoad() {
    const user = wx.getStorageSync('user')
    if (user) {
      this.setData({
        user: {
          ...user,
          avatarUrl: user.avatarUrl || app.withAuthUrl(`${app.globalData.baseUrl}/files/download/img.jpg`)
        },
        nickname: user.nickname,
        phone: user.phone
      })
    }
  },

  bindNicknameInput(e) {
    this.setData({ nickname: e.detail.value })
  },

  bindPhoneInput(e) {
    this.setData({ phone: e.detail.value.replace(/\D/g, '').slice(0, 11) })
  },

  clearNickname() { this.setData({ nickname: '' }) },
  clearPhone() { this.setData({ phone: '' }) },
  goBack() { wx.navigateBack() },

  changeAvatar() {
    wx.chooseImage({
      count: 1,
      sizeType: ['compressed'],
      success: (res) => {
        const tempFilePath = res.tempFilePaths[0]
        wx.uploadFile({
          url: app.globalData.baseUrl + '/files/upload', // Assuming endpoint
          filePath: tempFilePath,
          name: 'file',
          header: { 'Authorization': app.getBearerToken(), 'X-User-Id': String((wx.getStorageSync('user') || {}).userId || '') },
          formData: { folder: 'avatar' },
          success: (uploadRes) => {
            const data = JSON.parse(uploadRes.data)
            if (data.code === '200') {
              const newUrl = data.data
              this.updateAvatarUrl(newUrl)
            }
          }
        })
      }
    })
  },

  updateAvatarUrl(url) {
    app.request({
      url: '/LoginRegister/UpdateAvatar',
      method: 'POST',
      data: {
        userId: this.data.user.userId,
        avatarUrl: url
      }
    }).then(res => {
      if (res.code === '200') {
        wx.showToast({ title: '头像更新成功' })
        const user = this.data.user
        user.avatarUrl = url
        this.setData({ user })
        wx.setStorageSync('user', user)
      }
    })
  },

  save() {
    const nickname = this.data.nickname.trim()
    const phone = this.data.phone.trim()
    if (!nickname) {
      wx.showToast({ title: '请输入姓名', icon: 'none' })
      return
    }
    if (!/^1[3-9]\d{9}$/.test(phone)) {
      wx.showToast({ title: '请输入正确的手机号', icon: 'none' })
      return
    }
    if (!this.data.user || !this.data.user.userId) {
      wx.showToast({ title: '用户信息已失效，请重新登录', icon: 'none' })
      return
    }
    this.setData({ saving: true })
    app.request({
      url: '/LoginRegister/UpdateUserData',
      method: 'POST',
      data: {
        userId: this.data.user.userId,
        nickname,
        phone
      }
    }).then(res => {
      if (res.code === '200') {
        wx.showToast({ title: '保存成功' })
        const user = this.data.user
        user.nickname = nickname
        user.phone = phone
        wx.setStorageSync('user', user)
        setTimeout(() => {
          wx.navigateBack()
        }, 1500)
      } else {
        wx.showToast({ title: res.msg || '保存失败', icon: 'none' })
      }
    }).catch(() => {
      wx.showToast({ title: '网络异常，请稍后重试', icon: 'none' })
    }).finally(() => {
      this.setData({ saving: false })
    })
  }
})
