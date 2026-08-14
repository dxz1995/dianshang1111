<script setup>
/**
 * 联系客服对话框（用户/商家侧发起，文档 4.5）。
 * 先意图识别：商品相关问题 → 接入人工；非商品相关 → 自动回复边界提示。
 */
import { ref } from 'vue'
import { createSession } from '../api/support'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  relatedOrderId: { type: [Number, String], default: null },
  relatedProductId: { type: [Number, String], default: null }
})
const emit = defineEmits(['update:modelValue'])

const content = ref('')
const sending = ref(false)
const result = ref(null) // { inScope, supportName, autoReply }

async function send() {
  if (!content.value.trim()) {
    ElMessage.warning('请输入您的问题')
    return
  }
  sending.value = true
  try {
    const res = await createSession({
      content: content.value,
      userType: 0,
      relatedOrderId: props.relatedOrderId,
      relatedProductId: props.relatedProductId
    })
    result.value = res
    if (res.inScope) {
      ElMessage.success(`已接入人工客服（${res.supportName}）`)
    }
  } catch (e) {
    ElMessage.error(e.message || '发送失败')
  } finally {
    sending.value = false
  }
}

function close() {
  emit('update:modelValue', false)
  setTimeout(() => {
    content.value = ''
    result.value = null
  }, 200)
}
</script>

<template>
  <el-dialog title="联系客服" :model-value="modelValue" width="420px" @update:model-value="emit('update:modelValue', $event)" @close="close">
    <p class="tip">客服仅受理与「商品」相关的问题（商品咨询、订单、发货/物流、退款、质量等）。</p>
    <el-input
      v-model="content"
      type="textarea"
      :rows="3"
      placeholder="请描述您的问题，例如：这个商品支持七天无理由退货吗？"
    />
    <div v-if="result" class="result" :class="result.inScope ? 'ok' : 'no'">
      <template v-if="result.inScope">
        ✅ 已为您接入人工客服 <b>{{ result.supportName }}</b>，请稍候，客服将尽快回复。
      </template>
      <template v-else>
        ⚠️ {{ result.autoReply }}
      </template>
    </div>
    <template #footer>
      <el-button @click="close">关闭</el-button>
      <el-button type="primary" :loading="sending" @click="send">发送</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.tip {
  font-size: 12px;
  color: var(--text-secondary);
  background: var(--brand-light);
  padding: 6px 10px;
  border-radius: 6px;
  margin: 0 0 12px;
}
.result {
  margin-top: 12px;
  padding: 10px 12px;
  border-radius: 6px;
  font-size: 13px;
  line-height: 1.6;
}
.result.ok {
  background: #f0f9eb;
  color: #67c23a;
}
.result.no {
  background: #fdf6ec;
  color: #e6a23c;
}
</style>
