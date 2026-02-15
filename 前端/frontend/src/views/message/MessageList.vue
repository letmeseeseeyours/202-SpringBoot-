<template>
  <div class="message-container">
    <!-- 管理端：用户来信 + 发布公告 -->
    <el-card v-if="isAdmin" class="admin-inbox-card">
      <template #header>
        <div class="card-header">
          <span>用户来信</span>
          <div class="header-actions">
            <el-button type="primary" size="small" @click="showAnnouncementDialog">
              发布公告
            </el-button>
          </div>
        </div>
      </template>
      <el-table :data="inboxList" stripe v-loading="inboxLoading" style="width: 100%">
        <el-table-column prop="fromUserName" label="发件人" width="120" />
        <el-table-column prop="title" label="标题" min-width="160" show-overflow-tooltip />
        <el-table-column prop="content" label="内容" min-width="240" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'warning'" size="small">
              {{ row.status === 1 ? '已回复' : '待回复' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="replyContent" label="回复内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="留言时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status !== 1"
              type="primary"
              size="small"
              link
              @click="openReplyDialog(row)"
            >
              回复
            </el-button>
            <span v-else class="replied-tip">已回复</span>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="inboxParams.page"
          v-model:page-size="inboxParams.pageSize"
          :total="inboxTotal"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadInbox"
          @current-change="loadInbox"
        />
      </div>
    </el-card>

    <!-- 用户端：消息中心（我的消息 + 给管理员留言） -->
    <el-card v-else>
      <template #header>
        <div class="card-header">
          <span>消息中心</span>
          <div class="header-actions">
            <el-button type="primary" size="small" @click="showSendToAdminDialog">
              给管理员留言
            </el-button>
            <el-button
              type="primary"
              size="small"
              :disabled="selectedMessages.length === 0"
              @click="handleBatchMarkAsRead"
            >
              批量标记已读
            </el-button>
            <el-button
              type="danger"
              size="small"
              :disabled="selectedMessages.length === 0"
              @click="handleBatchDelete"
            >
              批量删除
            </el-button>
            <el-button type="success" size="small" @click="handleMarkAllAsRead">
              全部标记已读
            </el-button>
          </div>
        </div>
      </template>
      <!-- 筛选条件 -->
      <el-form :model="queryParams" :inline="true" class="filter-form">
        <el-form-item label="消息类型">
          <el-select v-model="queryParams.type" placeholder="选择类型" clearable style="min-width: 120px">
            <el-option label="全部" value="" />
            <el-option label="系统通知" value="0" />
            <el-option label="预约提醒" value="1" />
            <el-option label="预约成功" value="2" />
            <el-option label="预约取消" value="3" />
            <el-option label="预约过期" value="4" />
            <el-option label="签到提醒" value="5" />
            <el-option label="管理员回复" value="6" />
            <el-option label="公告" value="7" />
          </el-select>
        </el-form-item>
        <el-form-item label="阅读状态">
          <el-select v-model="queryParams.isRead" placeholder="选择状态" clearable style="min-width: 120px">
            <el-option label="全部" value="" />
            <el-option label="未读" value="0" />
            <el-option label="已读" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <!-- 消息列表 -->
      <el-table
        :data="messageList"
        stripe
        style="width: 100%"
        v-loading="loading"
        :row-class-name="({ row }) => row.isTop === 1 ? 'row-pinned' : ''"
        :selectable="(row) => row.isTop !== 1"
        @selection-change="handleSelectionChange"
        @row-click="handleRowClick"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="{ row }">
            <div class="message-title">
              <el-tag v-if="row.isTop === 1" type="danger" size="small" class="top-tag">置顶</el-tag>
              <el-icon v-if="!row.isRead" class="unread-icon">
                <CircleCheckFilled />
              </el-icon>
              <span :class="{ 'unread-text': !row.isRead }">{{ row.title }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)" size="small">
              {{ getTypeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="isRead" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isRead" type="success" size="small">已读</el-tag>
            <el-tag v-else type="warning" size="small">未读</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="!row.isRead"
              type="primary"
              size="small"
              link
              @click="handleMarkAsRead(row)"
            >
              标记已读
            </el-button>
            <el-button
              v-if="row.isTop !== 1"
              type="danger"
              size="small"
              link
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 消息详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="currentMessage?.title"
      width="600px"
    >
      <div v-if="currentMessage" class="message-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="消息类型">
            <el-tag :type="getTypeTagType(currentMessage.type)" size="small">
              {{ getTypeLabel(currentMessage.type) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="阅读状态">
            <el-tag v-if="currentMessage.isRead" type="success" size="small">已读</el-tag>
            <el-tag v-else type="warning" size="small">未读</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDateTime(currentMessage.createTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="消息内容">
            <div class="message-content">{{ currentMessage.content }}</div>
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button
          v-if="currentMessage && !currentMessage.isRead"
          type="primary"
          @click="handleMarkAsRead(currentMessage)"
        >
          标记已读
        </el-button>
      </template>
    </el-dialog>

    <!-- 用户：给管理员留言 -->
    <el-dialog v-model="sendToAdminVisible" title="给管理员留言" width="500px" @close="resetSendForm">
      <el-form ref="sendFormRef" :model="sendForm" :rules="sendFormRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="sendForm.title" placeholder="请输入留言标题" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="sendForm.content" type="textarea" :rows="4" placeholder="请输入留言内容" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sendToAdminVisible = false">取消</el-button>
        <el-button type="primary" :loading="sendSubmitting" @click="submitSendToAdmin">提交</el-button>
      </template>
    </el-dialog>

    <!-- 管理员：回复用户留言 -->
    <el-dialog v-model="replyDialogVisible" title="回复用户留言" width="500px" @close="replyContent = ''">
      <div v-if="replyingInbox" class="reply-original">
        <div class="reply-original-label">用户留言：</div>
        <div class="reply-original-title">{{ replyingInbox.title }}</div>
        <div class="reply-original-content">{{ replyingInbox.content }}</div>
      </div>
      <el-input v-model="replyContent" type="textarea" :rows="4" placeholder="请输入回复内容" maxlength="500" show-word-limit />
      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="replySubmitting" @click="submitReply">发送回复</el-button>
      </template>
    </el-dialog>

    <!-- 管理员：发布公告 -->
    <el-dialog v-model="announcementDialogVisible" title="发布公告" width="560px" @close="resetAnnouncementForm">
      <el-form ref="announcementFormRef" :model="announcementForm" :rules="announcementRules" label-width="80px">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="announcementForm.title" placeholder="请输入公告标题" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input v-model="announcementForm.content" type="textarea" :rows="6" placeholder="请输入公告内容，将发送给所有用户并在消息中心置顶显示" maxlength="1000" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="announcementDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="announcementSubmitting" @click="submitAnnouncement">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { CircleCheckFilled } from '@element-plus/icons-vue'
import { messageApi } from '@/api/message'
import { adminApi } from '@/api/admin'
import { useMessageStore } from '@/stores/message'
import { useUserStore } from '@/stores/user'
import type { Message, MessageQueryParams } from '@/api/message'
import { formatDateTime } from '@/utils/date'
import type { FormInstance, FormRules } from 'element-plus'

const messageStore = useMessageStore()
const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)

const inboxList = ref<any[]>([])
const inboxLoading = ref(false)
const inboxTotal = ref(0)
const inboxParams = reactive({ page: 1, pageSize: 20 })
const replyDialogVisible = ref(false)
const replyingInbox = ref<any>(null)
const replyContent = ref('')
const replySubmitting = ref(false)
const announcementDialogVisible = ref(false)
const announcementForm = reactive({ title: '', content: '' })
const announcementFormRef = ref<FormInstance>()
const announcementSubmitting = ref(false)
const announcementRules: FormRules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}
const sendToAdminVisible = ref(false)
const sendForm = reactive({ title: '', content: '' })
const sendFormRef = ref<FormInstance>()
const sendSubmitting = ref(false)
const sendFormRules: FormRules = {
  title: [{ required: true, message: '请输入留言标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入留言内容', trigger: 'blur' }]
}

const loading = ref(false)
const messageList = ref<Message[]>([])
const total = ref(0)
const selectedMessages = ref<Message[]>([])
const detailDialogVisible = ref(false)
const currentMessage = ref<Message | null>(null)

const queryParams = reactive<MessageQueryParams & { type?: number | string; isRead?: number | string }>({
  page: 1,
  pageSize: 10,
  type: '',
  isRead: ''
})

// 获取消息类型标签（含管理员回复、公告）
const getTypeLabel = (type: number): string => {
  const typeMap: Record<number, string> = {
    0: '系统通知',
    1: '系统通知',
    2: '预约提醒',
    3: '违规通知',
    4: '其他',
    5: '签到提醒',
    6: '管理员回复',
    7: '公告'
  }
  return typeMap[type] ?? '未知'
}

// 获取消息类型标签颜色
const getTypeTagType = (type: number): string => {
  const typeMap: Record<number, string> = {
    0: 'info',
    1: 'info',
    2: 'primary',
    3: 'danger',
    4: '',
    5: 'success',
    6: 'success',
    7: 'warning'
  }
  return typeMap[type] ?? ''
}

async function loadInbox() {
  inboxLoading.value = true
  try {
    const res = await adminApi.getInboxList({
      page: inboxParams.page,
      pageSize: inboxParams.pageSize
    })
    if (res.code === 200 && res.data) {
      inboxList.value = res.data.list || []
      inboxTotal.value = res.data.total || 0
    }
  } catch (e: any) {
    ElMessage.error(e.message || '加载用户留言失败')
  } finally {
    inboxLoading.value = false
  }
}

function openReplyDialog(row: any) {
  replyingInbox.value = row
  replyContent.value = ''
  replyDialogVisible.value = true
}

async function submitReply() {
  if (!replyingInbox.value || !replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  replySubmitting.value = true
  try {
    const res = await adminApi.replyInbox(replyingInbox.value.id, replyContent.value.trim())
    if (res.code === 200) {
      ElMessage.success('回复成功，用户将收到消息通知')
      replyDialogVisible.value = false
      loadInbox()
    } else {
      ElMessage.error(res.message || '回复失败')
    }
  } catch (e: any) {
    ElMessage.error(e.message || '回复失败')
  } finally {
    replySubmitting.value = false
  }
}

function showAnnouncementDialog() {
  announcementForm.title = ''
  announcementForm.content = ''
  announcementDialogVisible.value = true
}

function resetAnnouncementForm() {
  announcementForm.title = ''
  announcementForm.content = ''
}

async function submitAnnouncement() {
  if (!announcementFormRef.value) return
  try {
    await announcementFormRef.value.validate()
  } catch {
    return
  }
  if (!announcementForm.title.trim() || !announcementForm.content.trim()) {
    ElMessage.warning('请填写公告标题和内容')
    return
  }
  announcementSubmitting.value = true
  try {
    const res = await adminApi.publishAnnouncement({
      title: announcementForm.title.trim(),
      content: announcementForm.content.trim()
    })
    if (res.code === 200) {
      ElMessage.success('公告已发布，所有用户将在消息中心看到')
      announcementDialogVisible.value = false
      resetAnnouncementForm()
    } else {
      ElMessage.error(res.message || '发布失败')
    }
  } catch (e: any) {
    ElMessage.error(e.message || '发布失败')
  } finally {
    announcementSubmitting.value = false
  }
}

function showSendToAdminDialog() {
  sendForm.title = ''
  sendForm.content = ''
  sendToAdminVisible.value = true
}

function resetSendForm() {
  sendForm.title = ''
  sendForm.content = ''
}

async function submitSendToAdmin() {
  if (!sendFormRef.value) return
  await sendFormRef.value.validate(async (valid) => {
    if (!valid) return
    sendSubmitting.value = true
    try {
      const res = await messageApi.sendToAdmin({ title: sendForm.title, content: sendForm.content })
      if (res.code === 200) {
        ElMessage.success('提交成功，管理员将尽快回复')
        sendToAdminVisible.value = false
      } else {
        ElMessage.error(res.message || '提交失败')
      }
    } catch (e: any) {
      ElMessage.error(e.message || '提交失败')
    } finally {
      sendSubmitting.value = false
    }
  })
}

// 加载消息列表
const loadMessages = async () => {
  loading.value = true
  try {
    const params: any = {
      pageNum: queryParams.page,
      pageSize: queryParams.pageSize
    }
    if (queryParams.type !== '' && queryParams.type !== undefined) {
      params.type = Number(queryParams.type)
    }
    if (queryParams.isRead !== '' && queryParams.isRead !== undefined) {
      params.isRead = Number(queryParams.isRead)
    }

    const response = await messageApi.getMessageList(params)
    if (response.code === 200 && response.data) {
      const raw = response.data.messages || response.data.list || []
      messageList.value = raw.map((m: any) => ({
        ...m,
        id: m.messageId ?? m.id,
        isRead: m.isRead === 1 || m.isRead === true
      }))
      total.value = response.data.total || 0
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载消息列表失败')
  } finally {
    loading.value = false
  }
}

// 查询
const handleSearch = () => {
  queryParams.page = 1
  loadMessages()
}

// 重置（使用 '' 以便筛选框显示「全部」）
const handleReset = () => {
  queryParams.type = ''
  queryParams.isRead = ''
  handleSearch()
}

// 选择变化
const handleSelectionChange = (selection: Message[]) => {
  selectedMessages.value = selection
}

// 标记已读
const handleMarkAsRead = async (message: Message) => {
  try {
    const response = await messageApi.markAsRead(message.id)
    if (response.code === 200) {
      ElMessage.success('标记已读成功')
      message.isRead = true
      // 更新未读数量
      messageStore.decreaseUnreadCount()
      // 如果当前查看的是这条消息，更新详情
      if (currentMessage.value?.id === message.id) {
        currentMessage.value.isRead = true
      }
    }
  } catch (error: any) {
    ElMessage.error(error.message || '标记已读失败')
  }
}

// 批量标记已读
const handleBatchMarkAsRead = async () => {
  if (selectedMessages.value.length === 0) {
    ElMessage.warning('请选择要标记的消息')
    return
  }

  const unreadMessages = selectedMessages.value.filter(msg => !msg.isRead)
  if (unreadMessages.length === 0) {
    ElMessage.info('所选消息都已标记为已读')
    return
  }

  try {
    const messageIds = unreadMessages.map(msg => msg.id)
    const response = await messageApi.markAllAsRead(messageIds)
    if (response.code === 200) {
      ElMessage.success(`成功标记 ${unreadMessages.length} 条消息为已读`)
      // 更新列表中的消息状态
      unreadMessages.forEach(msg => {
        msg.isRead = true
      })
      // 更新未读数量
      messageStore.decreaseUnreadCount(unreadMessages.length)
      // 清空选择
      selectedMessages.value = []
    }
  } catch (error: any) {
    ElMessage.error(error.message || '批量标记已读失败')
  }
}

// 全部标记已读
const handleMarkAllAsRead = () => {
  ElMessageBox.confirm(
    '确定要将所有未读消息标记为已读吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 获取所有未读消息的ID
      const unreadMessages = messageList.value.filter(msg => !msg.isRead)
      if (unreadMessages.length === 0) {
        ElMessage.info('没有未读消息')
        return
      }

      const messageIds = unreadMessages.map(msg => msg.id)
      const response = await messageApi.markAllAsRead(messageIds)
      if (response.code === 200) {
        ElMessage.success('全部标记已读成功')
        // 更新列表
        loadMessages()
        // 更新未读数量
        messageStore.fetchUnreadCount()
      }
    } catch (error: any) {
      ElMessage.error(error.message || '操作失败')
    }
  })
}

// 删除消息
const handleDelete = (message: Message) => {
  ElMessageBox.confirm(
    '确定要删除这条消息吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const response = await messageApi.deleteMessage(message.id)
      if (response.code === 200) {
        ElMessage.success('删除成功')
        // 如果删除的是未读消息，更新未读数量
        if (!message.isRead) {
          messageStore.decreaseUnreadCount()
        }
        loadMessages()
      }
    } catch (error: any) {
      ElMessage.error(error.message || '删除失败')
    }
  })
}

// 批量删除
const handleBatchDelete = () => {
  if (selectedMessages.value.length === 0) {
    ElMessage.warning('请选择要删除的消息')
    return
  }

  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedMessages.value.length} 条消息吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const messageIds = selectedMessages.value.map(msg => msg.id)
      const response = await messageApi.deleteMessages(messageIds)
      if (response.code === 200) {
        ElMessage.success('批量删除成功')
        // 更新未读数量（统计删除的未读消息数）
        const deletedUnreadCount = selectedMessages.value.filter(msg => !msg.isRead).length
        if (deletedUnreadCount > 0) {
          messageStore.decreaseUnreadCount(deletedUnreadCount)
        }
        // 清空选择
        selectedMessages.value = []
        loadMessages()
      }
    } catch (error: any) {
      ElMessage.error(error.message || '批量删除失败')
    }
  })
}

// 点击行查看详情
const handleRowClick = (row: Message) => {
  handleViewDetail(row)
}

// 查看详情
const handleViewDetail = (message: Message) => {
  currentMessage.value = message
  detailDialogVisible.value = true
  // 如果是未读消息，自动标记为已读
  if (!message.isRead) {
    handleMarkAsRead(message)
  }
}

// 分页变化
const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.page = 1
  loadMessages()
}

const handlePageChange = (page: number) => {
  queryParams.page = page
  loadMessages()
}

// 初始化：管理端只加载用户来信，用户端加载我的消息
onMounted(() => {
  if (isAdmin.value) {
    loadInbox()
  } else {
    loadMessages()
    messageStore.fetchUnreadCount()
  }
})
</script>

<style scoped>
.message-container {
  max-width: 1400px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.filter-form {
  margin-bottom: 20px;
}

.message-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.top-tag {
  flex-shrink: 0;
}

:deep(.row-pinned) {
  background-color: #fef0f0;
}

.unread-icon {
  color: #f56c6c;
}

.unread-text {
  font-weight: 600;
  color: #303133;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.message-detail {
  padding: 10px 0;
}

.message-content {
  white-space: pre-wrap;
  word-break: break-word;
  line-height: 1.6;
  color: #606266;
}

.replied-tip {
  color: #909399;
  font-size: 12px;
}

.reply-original {
  margin-bottom: 16px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
}

.reply-original-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
}

.reply-original-title {
  font-weight: 600;
  margin-bottom: 6px;
}

.reply-original-content {
  font-size: 13px;
  color: #606266;
  white-space: pre-wrap;
}
</style>
