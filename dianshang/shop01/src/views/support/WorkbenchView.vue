<script setup>
/**
 * 客服工作台 —— 文档 4.5（人工客服侧）。
 * 左侧会话列表，右侧实时会话；可查看关联订单 / 商品上下文。
 * 集成 DeepSeek AI 智能回复（仅限订单相关问题）。
 * 说明：真实环境通过 WebSocket(/ws/support/{sessionId}) 推送消息，
 *       此处用轮询 + 本地追加模拟实时效果。
 */
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { listSessions, sessionMessages, sendMessage } from '../../api/support'
import { getAIReply } from '../../api/deepseek'
import { ElMessage } from 'element-plus'
import { MagicStick } from '@element-plus/icons-vue'

const sessions = ref([])
const activeId = ref(null)
const messages = ref([])
const input = ref('')
const loading = ref(false)
const aiLoading = ref(false)
const aiSuggestion = ref('')
let timer = null

const activeSession = computed(() => sessions.value.find((s) => s.id === activeId.value))

async function loadSessions() {
  try {
    sessions.value = await listSessions()
    if (!activeId.value && sessions.value.length) selectSession(sessions.value[0].id)
  } catch (e) {
    /* ignore */
  }
}
async function selectSession(id) {
  activeId.value = id
  aiSuggestion.value = ''
  await loadMessages(id)
}
async function loadMessages(id) {
  loading.value = true
  try {
    messages.value = await sessionMessages(id)
  } catch (e) {
    ElMessage.error(e.message || '加载消息失败')
  } finally {
    loading.value = false
  }
}
async function send() {
  if (!input.value.trim() || !activeId.value) return
  const content = input.value.trim()
  try {
    await sendMessage(activeId.value, { senderType: 1, content })
    messages.value.push({ senderType: 1, content, createdAt: new Date().toISOString() })
    input.value = ''
    aiSuggestion.value = ''
  } catch (e) {
    ElMessage.error(e.message || '发送失败')
  }
}
// 模拟用户侧新消息（演示双向通信）
async function simulateUser() {
  if (!activeId.value) return
  try {
    await sendMessage(activeId.value, { senderType: 0, content: '请问我的订单什么时候能发货？' })
    await loadMessages(activeId.value)
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

// ---- AI 智能回复 ----
async function genAIReply() {
  if (!activeId.value || !messages.value.length) {
    ElMessage.warning('当前会话无消息，无法生成AI回复')
    return
  }
  aiLoading.value = true
  aiSuggestion.value = ''
  try {
    const ctx = activeSession.value || {}
    const history = messages.value
      .filter((m) => m.senderType === 0 || m.senderType === 1)
      .slice(-10)
      .map((m) => ({
        role: m.senderType === 0 ? 'user' : 'assistant',
        content: m.content
      }))
    const reply = await getAIReply(history, {
      orderId: ctx.relatedOrderId || null,
      productId: ctx.relatedProductId || null
    })
    aiSuggestion.value = reply
  } catch (e) {
    ElMessage.error(e.message || 'AI回复生成失败')
  } finally {
    aiLoading.value = false
  }
}
function useAISuggestion() {
  input.value = aiSuggestion.value
  aiSuggestion.value = ''
}

// ---- 工具函数 ----
function senderClass(t) {
  if (t === 1) return 'mine'
  if (t === 0) return 'other'
  return 'system'
}
function senderName(t) {
  if (t === 1) return '客服'
  if (t === 0) return '用户'
  return '系统'
}

onMounted(() => {
  loadSessions()
  timer = setInterval(loadSessions, 5000)
})
onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})
</script>

<template>
  <div class="workbench">
    <div class="sess-list">
      <div class="sess-title">会话列表</div>
      <div v-if="!sessions.length" class="empty">暂无会话</div>
      <div
        v-for="s in sessions"
        :key="s.id"
        class="sess-item"
        :class="{ active: s.id === activeId }"
        @click="selectSession(s.id)"
      >
        <div class="sess-top">
          <span class="sess-id">会话 #{{ s.id }}</span>
          <span class="sess-time">{{ s.createdAt }}</span>
        </div>
        <div class="sess-last">{{ s.lastMessage || '（无消息）' }}</div>
        <div class="sess-ctx" v-if="s.relatedOrderId || s.relatedProductId">
          关联：<template v-if="s.relatedOrderId">订单#{{ s.relatedOrderId }}</template>
          <template v-if="s.relatedProductId"> 商品#{{ s.relatedProductId }}</template>
        </div>
      </div>
    </div>

    <div class="chat">
      <div class="chat-head">
        <span v-if="activeId">会话 #{{ activeId }}</span>
        <span v-else>请选择左侧会话</span>
        <div class="head-actions">
          <el-button size="small" plain @click="simulateUser" :disabled="!activeId">模拟用户消息</el-button>
          <el-button
            size="small"
            type="primary"
            :loading="aiLoading"
            :disabled="!activeId || !messages.length"
            @click="genAIReply"
          >
            <el-icon><MagicStick /></el-icon> AI 智能回复
          </el-button>
        </div>
      </div>

      <div v-loading="loading" class="chat-body">
        <div v-for="(m, i) in messages" :key="i" class="msg" :class="senderClass(m.senderType)">
          <div class="msg-name">{{ senderName(m.senderType) }}</div>
          <div class="msg-bubble">{{ m.content }}</div>
          <div class="msg-time">{{ m.createdAt }}</div>
        </div>
        <div v-if="!messages.length && !loading" class="no-msg">暂无消息</div>
      </div>

      <div v-if="aiSuggestion" class="ai-suggestion">
        <div class="ai-head">
          <el-icon><MagicStick /></el-icon>
          <span>AI 建议回复</span>
          <span class="ai-hint">（仅限订单相关问题）</span>
        </div>
        <div class="ai-content">{{ aiSuggestion }}</div>
        <div class="ai-actions">
          <el-button size="small" type="primary" @click="useAISuggestion">采纳并填入输入框</el-button>
          <el-button size="small" @click="aiSuggestion = ''">忽略</el-button>
        </div>
      </div>

      <div class="chat-input">
        <el-input
          v-model="input"
          placeholder="输入回复内容，回车发送"
          @keyup.enter="send"
        >
          <template #append>
            <el-button type="primary" @click="send">发送</el-button>
          </template>
        </el-input>
      </div>
    </div>
  </div>
</template>

<style scoped>
.workbench {
  display: flex;
  height: calc(100vh - 60px);
  background: #fff;
}
.sess-list {
  width: 280px;
  border-right: 1px solid var(--border);
  overflow-y: auto;
}
.sess-title {
  padding: 14px 16px;
  font-weight: 600;
  border-bottom: 1px solid var(--border);
}
.empty {
  padding: 30px;
  text-align: center;
  color: var(--text-secondary);
  font-size: 13px;
}
.sess-item {
  padding: 12px 16px;
  border-bottom: 1px solid #f5f5f5;
  cursor: pointer;
}
.sess-item:hover {
  background: #fafafa;
}
.sess-item.active {
  background: var(--brand-light);
}
.sess-top {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
}
.sess-id {
  font-weight: 600;
}
.sess-time {
  color: var(--text-secondary);
  font-size: 12px;
}
.sess-last {
  font-size: 13px;
  color: #555;
  margin: 4px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.sess-ctx {
  font-size: 12px;
  color: var(--brand);
}
.chat {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.chat-head {
  height: 54px;
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  font-weight: 600;
}
.head-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}
.chat-body {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f7f8fa;
}
.msg {
  margin-bottom: 16px;
  max-width: 60%;
}
.msg-name {
  font-size: 12px;
  color: var(--text-secondary);
  margin-bottom: 4px;
}
.msg-bubble {
  display: inline-block;
  padding: 8px 12px;
  border-radius: 8px;
  background: #fff;
  line-height: 1.5;
  word-break: break-all;
}
.msg-time {
  font-size: 11px;
  color: #bbb;
  margin-top: 4px;
}
.msg.other {
  margin-right: auto;
}
.msg.other .msg-bubble {
  background: #fff;
}
.msg.mine {
  margin-left: auto;
  text-align: right;
}
.msg.mine .msg-bubble {
  background: var(--brand);
  color: #fff;
}
.msg.system {
  margin: 0 auto;
  text-align: center;
}
.msg.system .msg-bubble {
  background: #eee;
  color: #999;
  font-size: 12px;
}
.no-msg {
  text-align: center;
  color: var(--text-secondary);
  margin-top: 40px;
}
.chat-input {
  padding: 12px 20px;
  border-top: 1px solid var(--border);
}
.ai-suggestion {
  margin: 0 20px;
  border: 1px solid var(--brand);
  border-radius: 10px;
  background: #f0f6ff;
  overflow: hidden;
}
.ai-head {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 14px;
  background: var(--brand-light);
  font-size: 13px;
  font-weight: 600;
  color: var(--brand);
}
.ai-hint {
  font-weight: 400;
  font-size: 12px;
  color: var(--text-secondary);
}
.ai-content {
  padding: 12px 14px;
  font-size: 14px;
  line-height: 1.6;
  color: #333;
  white-space: pre-wrap;
}
.ai-actions {
  display: flex;
  gap: 8px;
  padding: 0 14px 12px;
}
</style>
