const app = getApp()

Page({
  data: {
    list: [],
    page: 1,
    size: 10,
    loading: false,
    hasMore: true
  },

  onShow() {
    this.setData({
      list: [],
      page: 1,
      hasMore: true
    })
    this.loadData()
  },

  loadData(cb) {
    if (this.data.loading) return
    this.setData({ loading: true })

    const params = {
      page: this.data.page,
      size: this.data.size,
      status: 1,
      currentUserId: (wx.getStorageSync('user') || {}).userId || '' // 用于回显当前账号阅读状态
    }
    
    app.request({
      url: '/notice/List',
      data: params
    }).then(res => {
      if (res.code === '200') {
        const newList = res.data.list || []
        this.setData({
          list: this.data.page === 1 ? newList : this.data.list.concat(newList),
          hasMore: newList.length === this.data.size,
          loading: false
        })
      } else {
        this.setData({ loading: false })
      }
      if (cb) cb()
    }).catch(err => {
      console.error(err)
      this.setData({ loading: false })
      if (cb) cb()
    })
  },

  goToDetail(e) {
    const id = e.currentTarget.dataset.id
    if (!id || this.data.navigating) return
    this.setData({ navigating: true })
    wx.navigateTo({ url: `/pages/notice/detail/detail?id=${id}`, complete: () => this.setData({ navigating: false }) })
  },
  goBack() { wx.navigateBack({ delta: 1 }) },
  goHome() { wx.redirectTo({ url: '/pages/index/index' }) },
  goNotifications() { wx.redirectTo({ url: '/pages/notification/list/list' }) },
  goProfile() { wx.redirectTo({ url: '/pages/profile/index/index' }) }
})
