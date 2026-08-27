const app = getApp()
Page({
  data: { task: null, items: [], results: {}, abnormalDescriptions: {}, temporaryMeasures: {}, remark: '', loading: false },
  onLoad(options) { this.taskId = options.id; this.loadData() },
  loadData() {
    this.setData({ loading: true })
    app.request({ url: `/inspection/tasks/${this.taskId}`, method: 'GET' }).then(res => {
      if (res && (res.code === '200' || res.code === 200)) this.setData({ task: res.data.task, items: res.data.items || [], loading: false })
      else this.setData({ loading: false })
    }).catch(() => this.setData({ loading: false }))
  },
  chooseResult(e) {
    const id = e.currentTarget.dataset.id
    const results = Object.assign({}, this.data.results, { [id]: e.detail.value })
    this.setData({ results })
  },
  bindRemark(e) { this.setData({ remark: e.detail.value }) },
  bindAbnormal(e) { const v = Object.assign({}, this.data.abnormalDescriptions, { [e.currentTarget.dataset.id]: e.detail.value }); this.setData({ abnormalDescriptions: v }) },
  bindMeasure(e) { const v = Object.assign({}, this.data.temporaryMeasures, { [e.currentTarget.dataset.id]: e.detail.value }); this.setData({ temporaryMeasures: v }) },
  submit() {
    if (!this.data.items.length) { wx.showToast({ title: '暂无检查项，无法提交', icon: 'none' }); return }
    if (this.data.task && ['COMPLETED', 'ABNORMAL_COMPLETED', 'MISSED'].indexOf(this.data.task.status) >= 0) { wx.showToast({ title: '当前任务不可重复提交', icon: 'none' }); return }
    const itemResults = this.data.items.map(item => ({ taskItemId: item.taskItemId, resultCode: this.data.results[item.taskItemId] || 'NORMAL', abnormalDescription: this.data.abnormalDescriptions[item.taskItemId] || '', severity: 'MEDIUM', temporaryMeasure: this.data.temporaryMeasures[item.taskItemId] || '', responsibleDepartment: '待分派', deadlineAt: null }))
    app.request({ url: `/inspection/tasks/${this.taskId}/submit`, method: 'POST', data: { submissionNo: 0, remark: this.data.remark, resultCodes: itemResults.map(v => v.resultCode), itemResults } }).then(res => {
      if (res && (res.code === '200' || res.code === 200)) { wx.showToast({ title: '提交成功' }); setTimeout(() => wx.navigateBack(), 1000) }
      else wx.showToast({ title: res.msg || '提交失败', icon: 'none' })
    })
  },
  withdraw() { app.request({ url: `/inspection/tasks/${this.taskId}/withdraw`, method: 'POST' }).then(() => { wx.showToast({ title: '已撤回' }); this.loadData() }) }
  ,transfer() {
    wx.showModal({ title: '转派巡检任务', editable: true, placeholderText: '请输入新巡检人员用户ID', success: res => {
      if (!res.confirm || !res.content) return
      app.request({ url: `/inspection/tasks/${this.taskId}/transfer`, method: 'POST', data: { newAssigneeUserId: Number(res.content), reason: '员工端转派' } }).then(result => {
        if (result && (result.code === '200' || result.code === 200)) { wx.showToast({ title: '转派成功' }); wx.navigateBack() }
        else wx.showToast({ title: result.msg || '转派失败', icon: 'none' })
      })
    }})
  }
})
