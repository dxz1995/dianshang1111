/**
 * 全局常量 —— 与设计文档（第 2 章角色 / 附录 A·B 状态机）保持一致
 * 所有枚举集中维护，避免页面内散落魔法数字。
 */

// 角色标识（文档 2.1）
export const ROLE = {
  USER: 'ROLE_USER',
  MERCHANT: 'ROLE_MERCHANT',
  ADMIN: 'ROLE_ADMIN',
  SUPPORT: 'ROLE_SUPPORT'
}

// 角色中文名（用于界面展示）
export const ROLE_LABEL = {
  ROLE_USER: '消费者',
  ROLE_MERCHANT: '商家',
  ROLE_ADMIN: '管理员',
  ROLE_SUPPORT: '客服'
}

// 商品状态机（附录 B）：待审核 → 在售 → 已下架；驳回 → 已驳回
export const PRODUCT_STATUS = {
  PENDING: 0, // 待审核
  ONLINE: 1, // 在售
  OFFLINE: 2, // 已下架
  REJECTED: 3 // 已驳回
}
export const PRODUCT_STATUS_MAP = {
  0: { label: '待审核', type: 'warning' },
  1: { label: '在售', type: 'success' },
  2: { label: '已下架', type: 'info' },
  3: { label: '已驳回', type: 'danger' }
}

// 订单状态机（附录 A）：待发货 → 已发货 → 已签收；退款 / 自动退款
export const ORDER_STATUS = {
  UN_SHIPPED: 0, // 待发货
  SHIPPED: 1, // 已发货
  SIGNED: 2, // 已签收
  REFUNDED: 3, // 已退款（人工）
  AUTO_REFUNDED: 4 // 已自动退款（48h 超时）
}
export const ORDER_STATUS_MAP = {
  0: { label: '待发货', type: 'warning' },
  1: { label: '已发货', type: 'primary' },
  2: { label: '已签收', type: 'success' },
  3: { label: '已退款', type: 'info' },
  4: { label: '已自动退款', type: 'info' }
}

// 物流节点状态（文档 4.3.4）
export const LOGISTICS_STATUS = {
  WAIT_SHIP: 'WAIT_SHIP', // 待发货
  SHIPPED: 'SHIPPED', // 已发货
  TRANSIT: 'TRANSIT', // 运输中
  SIGNED: 'SIGNED' // 已签收
}
export const LOGISTICS_STATUS_MAP = {
  WAIT_SHIP: { label: '待发货', type: 'info' },
  SHIPPED: { label: '已发货', type: 'primary' },
  TRANSIT: { label: '运输中', type: 'warning' },
  SIGNED: { label: '已签收', type: 'success' }
}

// 发货超时时长（文档 4.2.6 / 4.3.3）：48 小时
export const SHIP_TIMEOUT_HOURS = 48

// 预设商品类型（文档 4.2.3）
export const DEFAULT_CATEGORIES = ['数码', '服饰', '食品', '家居', '美妆', '图书', '其他']

// 客服意图识别词库（文档 4.5.1：仅受理商品相关问题）
export const SUPPORT_KEYWORDS = [
  '商品', '订单', '发货', '物流', '退款', '质量', '价格', '购买', '下单', '到货',
  '售后', '包邮', '尺码', '颜色', '型号', '真假', '破损', '缺货', '退货', '换货',
  '咨询', '客服', '支付', '签收', '快递', '优惠券', '发票'
]

// localStorage 键名
export const STORAGE_KEYS = {
  TOKEN: 'eb_token',
  ROLE: 'eb_role',
  USER_INFO: 'eb_user_info'
}
