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

  onPullDownRefresh() {
    this.setData({
      list: [],
      page: 1,
      hasMore: true
    })
    this.loadData(() => {
      wx.stopPullDownRefresh()
    })
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.setData({ page: this.data.page + 1 })
      this.loadData()
    }
  },

  loadData(cb) {
    if (this.data.loading) return
    const user = wx.getStorageSync('user')
    const token = app.globalData.token || wx.getStorageSync('token')
    if (!user || !token) {
      wx.redirectTo({ url: '/pages/login/login' })
      return
    }

    this.setData({ loading: true })

    app.request({
      url: `/work-orders/mine?page=${this.data.page}&size=${this.data.size}`,
      method: 'GET'
    }).then(res => {
      if (res && (res.code === '200' || res.code === 200)) {
        const newList = Array.isArray(res.data) ? res.data : []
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

  goToSubmit() {
    wx.navigateTo({ url: '/pages/repair/submit/submit' })
  },

  goToDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/repair/detail/detail?id=${id}` })
  }
})
