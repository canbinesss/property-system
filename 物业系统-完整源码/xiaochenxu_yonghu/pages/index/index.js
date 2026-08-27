Page({
  data: {
    user: null,
    notices: [],
    noticeTotal: 0,
    unreadCount: 0,
    defaultAvatar: '',
    navigating: false
  },

  onShow() {
    const app = getApp()
    const user = wx.getStorageSync('user')
    const token = app.globalData.token || wx.getStorageSync('token')

    if (!token) {
      wx.reLaunch({ url: '/pages/login/login' })
      return
    }

    if (user) {
      user.avatarUrl = app.withAuthUrl(user.avatarUrl)
      this.setData({ user })
    }
    this.setData({
      defaultAvatar: app.withAuthUrl(`${app.globalData.baseUrl}/files/download/img.jpg`)
    })

    this.loadHomeData()
  },

  loadHomeData() {
    const app = getApp()
    app.request({
      url: '/notice/List',
      data: { page: 1, size: 5, status: 1 }
    }).then(res => {
      const page = res && res.data || {}
      const list = Array.isArray(page.list) ? page.list : []
      const notices = list.map(item => Object.assign({}, item, {
        category: item.categoryName || item.category || item.noticeType || '公告',
        isTop: item.isTop === 1 || item.isTop === true || item.topFlag === 1
      }))
      this.setData({ notices, noticeTotal: page.total || notices.length })
    }).catch(err => {
      console.error('获取公告失败', err)
    })
    app.request({ url: '/notifications/mine?limit=100', method: 'GET' }).then(res => {
      const list = res && (res.code === '200' || res.code === 200) && Array.isArray(res.data) ? res.data : []
      this.setData({ unreadCount: list.filter(item => item.readStatus !== 1).length })
    }).catch(() => {})
  },

  navigateTo(e) {
    const url = e.currentTarget.dataset.url
    if (!url || this.data.navigating) return
    this.setData({ navigating: true })
    const replace = ['/pages/notice/list/list', '/pages/notification/list/list', '/pages/profile/index/index', '/pages/repair/list/list']
    const fn = replace.includes(url) ? wx.redirectTo : wx.navigateTo
    fn({ url, complete: () => this.setData({ navigating: false }) })
  },

  switchTab(e) {
    const url = e.currentTarget.dataset.url
    if (url) {
      wx.redirectTo({ url })
    }
  },

  goToLogin() {
    wx.reLaunch({ url: '/pages/login/login' })
  },

  goGuide() {
    wx.redirectTo({ url: '/pages/guide/index' })
  }
})
