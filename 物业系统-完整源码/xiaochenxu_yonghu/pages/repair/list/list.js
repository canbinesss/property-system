const app = getApp()

Page({
  data: {
    list: [],
    page: 1,
    size: 10,
    loading: false,
    hasMore: true,
    filter: 'all'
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
        const statusText = { PENDING_ASSIGNMENT: '待处理', ASSIGNED: '待接单', IN_PROGRESS: '处理中', PENDING_REVIEW: '待验收', COMPLETED: '已完成', CANCELLED: '已取消', REJECTED: '已驳回' }
        const rawList = Array.isArray(res.data) ? res.data.map(item => ({
          ...item,
          orderId: item.orderId || item.workOrderId,
          orderNo: item.orderNo || item.workOrderNo,
          createdTime: item.createdTime || item.createdAt,
          description: item.description || item.faultDescription || item.summary,
          categoryName: item.categoryName || item.category || '维修',
          status: statusText[item.status] || item.status || '待处理'
        })) : []
        const statusMap = { pending: ['待处理', '待接单'], processing: ['处理中', '维修中', '已指派'], done: ['已完成'], cancelled: ['已取消', '已撤销'] }
        const newList = this.data.filter === 'all' ? rawList : rawList.filter(item => (statusMap[this.data.filter] || []).includes(item.status))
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

  changeFilter(e) {
    const filter = e.currentTarget.dataset.filter
    if (filter === this.data.filter) return
    this.setData({ filter, list: [], page: 1, hasMore: true })
    this.loadData()
  },

  goToDetail(e) {
    const id = e.currentTarget.dataset.id
    if (!id) {
      wx.showToast({ title: '工单编号缺失，请刷新重试', icon: 'none' })
      return
    }
    wx.navigateTo({ url: `/pages/repair/detail/detail?id=${id}` })
  }
})
