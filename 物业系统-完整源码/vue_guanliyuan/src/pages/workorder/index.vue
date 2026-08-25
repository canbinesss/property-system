<template>
  <div class="page"><div class="heading"><div><h2>统一工单</h2><p>统一查看报修与巡检异常工单，并按状态推进流程</p></div><el-button @click="load">刷新</el-button></div>
    <el-card shadow="never"><el-table :data="rows" v-loading="loading" stripe><el-table-column prop="workOrderNo" label="工单号" width="220"/><el-table-column prop="sourceType" label="来源" width="170"/><el-table-column prop="title" label="标题" min-width="220"/><el-table-column prop="priority" label="优先级" width="100"/><el-table-column label="状态" width="170"><template #default="scope"><StatusTag :type="scope.row.status === 'CLOSED' ? 'success' : scope.row.status === 'REJECTED' ? 'danger' : 'info'">{{ scope.row.status }}</StatusTag></template></el-table-column><el-table-column prop="createdAt" label="创建时间" width="180"/><el-table-column label="操作" width="260"><template #default="scope"><el-button v-if="scope.row.status === 'PENDING_ASSIGNMENT'" link type="primary" @click="assign(scope.row)">派单</el-button><el-button v-if="['PROCESSING','REJECTED'].includes(scope.row.status)" link type="primary" @click="advance(scope.row)">推进</el-button><el-button v-if="scope.row.status === 'PENDING_REVIEW'" link type="success" @click="review(scope.row)">复核</el-button></template></el-table-column></el-table></el-card>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listAdminWorkOrders, transitionWorkOrder, assignWorkOrder, reviewWorkOrder } from '@/api/unified'
import StatusTag from '@/components/StatusTag.vue'
const rows = ref([]); const loading = ref(false)
const load = async () => { loading.value = true; try { const res = await listAdminWorkOrders({ page: 1, size: 100 }); rows.value = res.data || [] } finally { loading.value = false } }
const nextStatus = { PENDING_ASSIGNMENT: 'ASSIGNED', ASSIGNED: 'ACCEPTED', ACCEPTED: 'PROCESSING', PROCESSING: 'PENDING_REVIEW', PENDING_REVIEW: 'CLOSED' }
const advance = async row => { const target = nextStatus[row.status]; if (!target) return ElMessage.info('当前状态无需推进'); try { await ElMessageBox.confirm(`确认将工单推进到 ${target}？`, '状态变更'); await transitionWorkOrder(row.workOrderId, { targetStatus: target, actorIsReporter: false, comment: '管理端推进' }); ElMessage.success('状态已更新'); await load() } catch (e) { if (e !== 'cancel') ElMessage.error(e?.msg || '状态更新失败') } }
const assign = async row => { try { const { value } = await ElMessageBox.prompt('请输入巡检/维修人员用户ID', '派单'); await assignWorkOrder(row.workOrderId, { assigneeUserId: Number(value), reason: '管理端派单' }); ElMessage.success('派单成功'); await load() } catch (e) { if (e !== 'cancel') ElMessage.error(e?.msg || '派单失败') } }
const review = async row => { try { const { value } = await ElMessageBox.prompt('请输入复核意见（留空也可）', '复核'); await reviewWorkOrder(row.workOrderId, { result: 'APPROVED', comment: value || '审核通过' }); ElMessage.success('复核通过'); await load() } catch (e) { if (e !== 'cancel') ElMessage.error(e?.msg || '复核失败') } }
onMounted(load)
</script>
<style scoped>.page{padding:4px}.heading{display:flex;justify-content:space-between;align-items:center;margin-bottom:18px}.heading h2{margin:0;color:#172033}.heading p{color:#8290a5;margin:6px 0 0}.el-card{border-radius:12px}</style>
