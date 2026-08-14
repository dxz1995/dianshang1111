/**
 * Mock 路由处理器 —— 依据设计文档第 7 章接口契约实现。
 * handleMock(method, url, body, params) 返回统一响应体 { code, message, data }。
 * 仅在前端演示阶段使用；对接真实后端时由 api/request.js 走 fetch 分支。
 */
import db from './db'
import { uid, nowISO, addHours, genOrderNo, placeholderImg } from './db'
import { getToken } from '../utils/auth'
import { ROLE, PRODUCT_STATUS, ORDER_STATUS, SUPPORT_KEYWORDS, SHIP_TIMEOUT_HOURS } from '../utils/constants'
import regions from '../data/regions'

const ok = (data, message = 'success') => ({ code: 0, message, data })
const fail = (message, code = 1) => ({ code, message, data: null })

function makeToken(role, id) {
  return `MOCK_TOKEN::${role}::${id}`
}
function parseToken() {
  const t = getToken()
  if (!t || !t.startsWith('MOCK_TOKEN::')) return null
  const parts = t.split('::')
  return { role: parts[1], id: Number(parts[2]) }
}
function catName(id) {
  const c = db.categories.find((x) => x.id === Number(id))
  return c ? c.name : '其他'
}
function shopName(id) {
  const m = db.merchants.find((x) => x.id === Number(id))
  return m ? m.shopName : '-'
}
function enrichProduct(p) {
  return { ...p, categoryName: catName(p.categoryId), shopName: shopName(p.merchantId) }
}
function addNotification(userId, type, title, content, refId) {
  db.userNotifications.push({
    id: uid(), userId, type, title, content, refId: refId || null,
    isRead: 0, createdAt: nowISO()
  })
}
function ensureTag(name) {
  let t = db.tags.find((x) => x.name === name)
  if (!t) {
    t = { id: uid(), name, useCount: 0 }
    db.tags.push(t)
  }
  t.useCount += 1
  return t
}

// ===== 路由表 =====
const routes = [
  // ---------- 认证 ----------
  {
    method: 'POST', pattern: /^\/api\/auth\/user\/register$/, handler() {
      const { phone, password, nickname } = this.body
      if (!phone || !password) return fail('手机号与密码必填')
      if (db.users.some((u) => u.phone === phone)) return fail('该手机号已注册')
      const user = { id: uid(), phone, password, nickname: nickname || phone, status: 1, createdAt: nowISO() }
      db.users.push(user)
      // 自动建库语义：初始化用户附属数据空间
      db.userAddresses.push({ id: uid(), userId: user.id, name: nickname || phone, phone, province: '', city: '', district: '', street: '', detail: '', isDefault: 0 })
      return ok({ token: makeToken(ROLE.USER, user.id), role: ROLE.USER, userInfo: { id: user.id, phone: user.phone, nickname: user.nickname, role: ROLE.USER } })
    }
  },
  {
    method: 'POST', pattern: /^\/api\/auth\/user\/login$/, handler() {
      const { phone, password } = this.body
      const user = db.users.find((u) => u.phone === phone && u.password === password)
      if (!user) return fail('账号或密码错误')
      return ok({ token: makeToken(ROLE.USER, user.id), role: ROLE.USER, userInfo: { id: user.id, phone: user.phone, nickname: user.nickname, role: ROLE.USER } })
    }
  },
  {
    method: 'POST', pattern: /^\/api\/auth\/merchant\/register$/, handler() {
      const { phone, password, shopName } = this.body
      if (!phone || !password || !shopName) return fail('手机号、密码、店铺名称均必填')
      if (db.merchants.some((m) => m.phone === phone)) return fail('该手机号已注册')
      const merchant = { id: uid(), phone, password, shopName, status: 1, createdAt: nowISO() }
      db.merchants.push(merchant)
      return ok({ token: makeToken(ROLE.MERCHANT, merchant.id), role: ROLE.MERCHANT, userInfo: { id: merchant.id, phone: merchant.phone, shopName: merchant.shopName, role: ROLE.MERCHANT } })
    }
  },
  {
    method: 'POST', pattern: /^\/api\/auth\/merchant\/login$/, handler() {
      const { phone, password } = this.body
      const m = db.merchants.find((x) => x.phone === phone && x.password === password)
      if (!m) return fail('账号或密码错误')
      return ok({ token: makeToken(ROLE.MERCHANT, m.id), role: ROLE.MERCHANT, userInfo: { id: m.id, phone: m.phone, shopName: m.shopName, role: ROLE.MERCHANT } })
    }
  },
  {
    method: 'POST', pattern: /^\/api\/auth\/admin\/login$/, handler() {
      const { phone, password } = this.body
      const a = db.admins.find((x) => x.phone === phone && x.password === password)
      if (!a) return fail('管理员账号或密码错误')
      return ok({ token: makeToken(ROLE.ADMIN, a.id), role: ROLE.ADMIN, userInfo: { id: a.id, phone: a.phone, name: a.name, role: ROLE.ADMIN } })
    }
  },
  {
    method: 'POST', pattern: /^\/api\/auth\/support\/login$/, handler() {
      const { phone, password } = this.body
      const s = db.supports.find((x) => x.phone === phone && x.password === password)
      if (!s) return fail('客服账号或密码错误')
      return ok({ token: makeToken(ROLE.SUPPORT, s.id), role: ROLE.SUPPORT, userInfo: { id: s.id, phone: s.phone, name: s.name, role: ROLE.SUPPORT } })
    }
  },

  // ---------- 商品 ----------
  {
    method: 'GET', pattern: /^\/api\/products$/, handler() {
      let list = db.products.map(enrichProduct)
      const { keyword, categoryId, tag, shopName: sn, merchantId, status, sort, page = 1, pageSize = 12 } = this.params
      if (keyword) {
        const k = String(keyword).toLowerCase()
        list = list.filter((p) => p.name.toLowerCase().includes(k) || (p.description || '').toLowerCase().includes(k))
      }
      if (categoryId) list = list.filter((p) => p.categoryId === Number(categoryId))
      if (tag) list = list.filter((p) => (p.tags || []).includes(tag))
      if (sn) list = list.filter((p) => p.shopName.includes(sn))
      if (merchantId) list = list.filter((p) => p.merchantId === Number(merchantId))
      if (status !== undefined && status !== '') list = list.filter((p) => p.status === Number(status))
      if (sort === 'price_asc') list.sort((a, b) => a.price - b.price)
      else if (sort === 'price_desc') list.sort((a, b) => b.price - a.price)
      const total = list.length
      const start = (Number(page) - 1) * Number(pageSize)
      const paged = list.slice(start, start + Number(pageSize))
      return ok({ list: paged, total, page: Number(page), pageSize: Number(pageSize) })
    }
  },
  {
    method: 'GET', pattern: /^\/api\/products\/search$/, handler() {
      // 搜索与列表复用同一逻辑
      const r = routes.find((x) => x.method === 'GET' && x.pattern.test('/api/products'))
      return r.handler.call({ body: this.body, params: this.params })
    }
  },
  {
    method: 'GET', pattern: /^\/api\/products\/(\d+)$/, handler(m) {
      const p = db.products.find((x) => x.id === Number(m[1]))
      if (!p) return fail('商品不存在')
      return ok(enrichProduct(p))
    }
  },
  {
    method: 'POST', pattern: /^\/api\/products$/, handler() {
      const cur = parseToken()
      if (!cur || cur.role !== ROLE.MERCHANT) return fail('无权限')
      const { name, categoryId, price, images, tags, description } = this.body
      if (!name || !categoryId || price === undefined) return fail('商品名称、类型、价格必填')
      const product = {
        id: uid(), merchantId: cur.id, name, categoryId: Number(categoryId),
        price: Number(price), images: images && images.length ? images : [placeholderImg(name, catName(categoryId))],
        tags: tags || [], status: PRODUCT_STATUS.PENDING, description: description || '',
        createdAt: nowISO(), updatedAt: nowISO()
      }
      db.products.push(product)
      ;(product.tags || []).forEach((t) => ensureTag(t))
      return ok(enrichProduct(product))
    }
  },
  {
    method: 'PUT', pattern: /^\/api\/products\/(\d+)$/, handler(m) {
      const cur = parseToken()
      const p = db.products.find((x) => x.id === Number(m[1]))
      if (!p) return fail('商品不存在')
      if (cur.role !== ROLE.MERCHANT || p.merchantId !== cur.id) return fail('无权限')
      const { name, categoryId, price, images, tags, description } = this.body
      const priceChanged = price !== undefined && Number(price) !== p.price
      if (name !== undefined) p.name = name
      if (categoryId !== undefined) p.categoryId = Number(categoryId)
      if (price !== undefined) p.price = Number(price)
      if (images !== undefined) p.images = images
      if (tags !== undefined) { p.tags = tags; tags.forEach((t) => ensureTag(t)) }
      if (description !== undefined) p.description = description
      p.updatedAt = nowISO()
      // 关键字段（价格）变更需重新审核
      if (priceChanged) p.status = PRODUCT_STATUS.PENDING
      return ok(enrichProduct(p))
    }
  },
  {
    method: 'PUT', pattern: /^\/api\/products\/(\d+)\/offline$/, handler(m) {
      const cur = parseToken()
      const p = db.products.find((x) => x.id === Number(m[1]))
      if (!p) return fail('商品不存在')
      if (cur.role !== ROLE.MERCHANT || p.merchantId !== cur.id) return fail('无权限')
      p.status = PRODUCT_STATUS.OFFLINE
      p.updatedAt = nowISO()
      return ok(enrichProduct(p))
    }
  },

  // ---------- 订单 ----------
  {
    method: 'POST', pattern: /^\/api\/orders$/, handler() {
      const cur = parseToken()
      if (!cur || cur.role !== ROLE.USER) return fail('无权限')
      const { productId, addressId, quantity = 1 } = this.body
      const p = db.products.find((x) => x.id === Number(productId))
      if (!p) return fail('商品不存在')
      if (p.status !== PRODUCT_STATUS.ONLINE) return fail('该商品暂不可购买')
      const order = {
        id: uid(), orderNo: genOrderNo(), userId: cur.id, merchantId: p.merchantId,
        productId: p.id, quantity: Number(quantity), amount: Number((p.price * quantity).toFixed(2)),
        addressId: addressId || (db.userAddresses.find((a) => a.userId === cur.id && a.isDefault) || {}).id || null,
        status: ORDER_STATUS.UN_SHIPPED, shipNo: '', createdAt: nowISO(),
        shipDeadline: addHours(SHIP_TIMEOUT_HOURS), shippedAt: ''
      }
      db.orders.push(order)
      return ok(order)
    }
  },
  {
    method: 'GET', pattern: /^\/api\/orders\/merchant$/, handler() {
      const cur = parseToken()
      if (!cur || cur.role !== ROLE.MERCHANT) return fail('无权限')
      let list = db.orders.filter((o) => o.merchantId === cur.id)
      if (this.params.status !== undefined && this.params.status !== '') list = list.filter((o) => o.status === Number(this.params.status))
      list = list.map((o) => {
        const p = db.products.find((x) => x.id === o.productId)
        const u = db.users.find((x) => x.id === o.userId)
        return { ...o, productName: p ? p.name : '-', productImage: p ? p.images[0] : '', price: p ? p.price : 0, shopName: shopName(p ? p.merchantId : null), buyerName: u ? u.nickname : '-' }
      })
      const pendingCount = db.orders.filter((o) => o.merchantId === cur.id && o.status === ORDER_STATUS.UN_SHIPPED).length
      return ok({ list, total: list.length, pendingCount })
    }
  },
  {
    method: 'PUT', pattern: /^\/api\/orders\/(\d+)\/ship$/, handler(m) {
      const cur = parseToken()
      const o = db.orders.find((x) => x.id === Number(m[1]))
      if (!o) return fail('订单不存在')
      if (cur.role !== ROLE.MERCHANT || o.merchantId !== cur.id) return fail('无权限')
      if (o.status !== ORDER_STATUS.UN_SHIPPED) return fail('该订单状态不可发货')
      const { shipNo } = this.body
      o.status = ORDER_STATUS.SHIPPED
      o.shipNo = shipNo || ''
      o.shippedAt = nowISO()
      db.logistics.push({ id: uid(), orderId: o.id, status: 'SHIPPED', location: '深圳市', detail: '商家已发货，揽收成功', occurredAt: nowISO() })
      // 推送通知给用户
      const p = db.products.find((x) => x.id === o.productId)
      addNotification(o.userId, 'order_shipped', '订单已发货',
        `您的订单${o.orderNo}（${p ? p.name : '商品'}）已发货，快递单号：${shipNo || '待更新'}`, o.id)
      return ok(o)
    }
  },
  {
    method: 'GET', pattern: /^\/api\/orders\/user$/, handler() {
      const cur = parseToken()
      if (!cur || cur.role !== ROLE.USER) return fail('无权限')
      let list = db.orders.filter((o) => o.userId === cur.id)
      list = list.map((o) => {
        const p = db.products.find((x) => x.id === o.productId)
        return { ...o, productName: p ? p.name : '-', productImage: p ? p.images[0] : '', price: p ? p.price : 0, shopName: shopName(p ? p.merchantId : null) }
      })
      return ok(list)
    }
  },
  {
    method: 'GET', pattern: /^\/api\/orders\/(\d+)\/logistics$/, handler(m) {
      const o = db.orders.find((x) => x.id === Number(m[1]))
      if (!o) return fail('订单不存在')
      const tracks = db.logistics.filter((l) => l.orderId === o.id).sort((a, b) => new Date(a.occurredAt) - new Date(b.occurredAt))
      return ok({ order: o, tracks })
    }
  },

  // ---------- 审核 ----------
  {
    method: 'GET', pattern: /^\/api\/audit\/pending$/, handler() {
      const list = db.products.filter((p) => p.status === PRODUCT_STATUS.PENDING).map(enrichProduct)
      return ok(list)
    }
  },
  {
    method: 'PUT', pattern: /^\/api\/audit\/(\d+)$/, handler(m) {
      const cur = parseToken()
      if (!cur || cur.role !== ROLE.ADMIN) return fail('无权限')
      const p = db.products.find((x) => x.id === Number(m[1]))
      if (!p) return fail('商品不存在')
      const { action, reason } = this.body
      if (action === 'pass') p.status = PRODUCT_STATUS.ONLINE
      else if (action === 'reject') p.status = PRODUCT_STATUS.REJECTED
      else return fail('审核动作非法')
      p.updatedAt = nowISO()
      db.productAudits = db.productAudits || []
      db.productAudits.push({ id: uid(), productId: p.id, adminId: cur.id, action, reason: reason || '', createdAt: nowISO() })
      return ok(enrichProduct(p))
    }
  },

  // ---------- 客服 ----------
  {
    method: 'POST', pattern: /^\/api\/support\/session$/, handler() {
      const { content = '', relatedOrderId, relatedProductId, userType = 0 } = this.body
      const inScope = SUPPORT_KEYWORDS.some((kw) => content.includes(kw))
      if (!inScope) {
        return ok({ inScope: false, autoReply: '您好，当前客服仅受理与「商品」相关的问题（商品咨询、订单、发货/物流、退款、质量等）。您描述的内容不在受理范围内，请通过对应渠道处理，谢谢理解～' })
      }
      const session = {
        id: uid(), userType, userId: parseToken() ? parseToken().id : 0, supportId: db.supports[0].id,
        relatedOrderId: relatedOrderId || null, relatedProductId: relatedProductId || null,
        status: 1, createdAt: nowISO()
      }
      db.supportSessions.push(session)
      db.supportMessages.push({ id: uid(), sessionId: session.id, senderType: 0, content, createdAt: nowISO() })
      return ok({ inScope: true, sessionId: session.id, supportName: db.supports[0].name })
    }
  },
  {
    method: 'GET', pattern: /^\/api\/support\/sessions$/, handler() {
      const list = db.supportSessions.slice().reverse().map((s) => {
        const last = db.supportMessages.filter((m) => m.sessionId === s.id).slice(-1)[0]
        return { ...s, lastMessage: last ? last.content : '', unread: 0 }
      })
      return ok(list)
    }
  },
  {
    method: 'GET', pattern: /^\/api\/support\/sessions\/(\d+)\/messages$/, handler(m) {
      const list = db.supportMessages.filter((x) => x.sessionId === Number(m[1])).sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt))
      return ok(list)
    }
  },
  {
    method: 'POST', pattern: /^\/api\/support\/sessions\/(\d+)\/messages$/, handler(m) {
      const { senderType, content } = this.body
      const msg = { id: uid(), sessionId: Number(m[1]), senderType, content, createdAt: nowISO() }
      db.supportMessages.push(msg)
      // 客服/AI回复时推送通知给用户
      if (senderType === 1) {
        const sess = db.supportSessions.find((s) => s.id === Number(m[1]))
        if (sess && sess.userId) {
          const preview = content.length > 40 ? content.slice(0, 40) + '…' : content
          addNotification(sess.userId, 'support_reply', '客服回复',
            `客服小美回复了您的咨询：${preview}`, sess.id)
        }
      }
      return ok(msg)
    }
  },

  // ---------- 用户消息中心 ----------
  {
    method: 'GET', pattern: /^\/api\/user\/notifications$/, handler() {
      const cur = parseToken()
      if (!cur || cur.role !== ROLE.USER) return fail('请先登录')
      const list = db.userNotifications
        .filter((n) => n.userId === cur.id)
        .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
      return ok(list)
    }
  },
  {
    method: 'GET', pattern: /^\/api\/user\/notifications\/unread-count$/, handler() {
      const cur = parseToken()
      if (!cur) return ok(0)
      const count = db.userNotifications.filter((n) => n.userId === cur.id && n.isRead === 0).length
      return ok(count)
    }
  },
  {
    method: 'PUT', pattern: /^\/api\/user\/notifications\/(\d+)\/read$/, handler(m) {
      const n = db.userNotifications.find((x) => x.id === Number(m[1]))
      if (!n) return fail('通知不存在')
      n.isRead = 1
      return ok(n)
    }
  },
  {
    method: 'PUT', pattern: /^\/api\/user\/notifications\/read-all$/, handler() {
      const cur = parseToken()
      if (!cur) return fail('请先登录')
      db.userNotifications.forEach((n) => {
        if (n.userId === cur.id) n.isRead = 1
      })
      return ok(null, '已全部标为已读')
    }
  },
  // 用户侧：查看我的咨询会话
  {
    method: 'GET', pattern: /^\/api\/user\/chat\/sessions$/, handler() {
      const cur = parseToken()
      if (!cur || cur.role !== ROLE.USER) return fail('请先登录')
      const list = db.supportSessions
        .filter((s) => s.userId === cur.id)
        .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
        .map((s) => {
          const last = db.supportMessages.filter((m) => m.sessionId === s.id).slice(-1)[0]
          return { ...s, lastMessage: last ? last.content : '', lastTime: last ? last.createdAt : s.createdAt }
        })
      return ok(list)
    }
  },
  // 用户侧：获取会话消息
  {
    method: 'GET', pattern: /^\/api\/user\/chat\/sessions\/(\d+)\/messages$/, handler(m) {
      const cur = parseToken()
      if (!cur) return fail('请先登录')
      const sess = db.supportSessions.find((s) => s.id === Number(m[1]))
      if (!sess || sess.userId !== cur.id) return fail('会话不存在')
      const list = db.supportMessages
        .filter((x) => x.sessionId === Number(m[1]))
        .sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt))
      return ok(list)
    }
  },
  // 用户侧：发送消息
  {
    method: 'POST', pattern: /^\/api\/user\/chat\/sessions\/(\d+)\/messages$/, handler(m) {
      const cur = parseToken()
      if (!cur || cur.role !== ROLE.USER) return fail('请先登录')
      const sess = db.supportSessions.find((s) => s.id === Number(m[1]))
      if (!sess || sess.userId !== cur.id) return fail('会话不存在')
      const { content } = this.body
      const msg = { id: uid(), sessionId: Number(m[1]), senderType: 0, content, createdAt: nowISO() }
      db.supportMessages.push(msg)
      return ok(msg)
    }
  },

  // ---------- 字典 / 商家档案 / 管理后台 ----------
  { method: 'GET', pattern: /^\/api\/categories$/, handler: () => ok(db.categories) },
  { method: 'GET', pattern: /^\/api\/tags$/, handler: () => ok(db.tags) },
  {
    method: 'GET', pattern: /^\/api\/merchant\/profile$/, handler() {
      const cur = parseToken()
      const m = db.merchants.find((x) => x.id === cur.id)
      return ok(m || null)
    }
  },
  {
    method: 'PUT', pattern: /^\/api\/merchant\/profile$/, handler() {
      const cur = parseToken()
      const m = db.merchants.find((x) => x.id === cur.id)
      if (!m) return fail('商家不存在')
      if (this.body.shopName) m.shopName = this.body.shopName
      return ok(m)
    }
  },
  {
    method: 'GET', pattern: /^\/api\/merchant\/stats$/, handler() {
      const cur = parseToken()
      const myProducts = db.products.filter((p) => p.merchantId === cur.id)
      const myOrders = db.orders.filter((o) => o.merchantId === cur.id)
      return ok({
        productTotal: myProducts.length,
        onlineTotal: myProducts.filter((p) => p.status === PRODUCT_STATUS.ONLINE).length,
        pendingAudit: myProducts.filter((p) => p.status === PRODUCT_STATUS.PENDING).length,
        orderTotal: myOrders.length,
        pendingShip: myOrders.filter((o) => o.status === ORDER_STATUS.UN_SHIPPED).length,
        shipped: myOrders.filter((o) => o.status === ORDER_STATUS.SHIPPED).length,
        signed: myOrders.filter((o) => o.status === ORDER_STATUS.SIGNED).length
      })
    }
  },
  {
    method: 'GET', pattern: /^\/api\/admin\/stats$/, handler() {
      const pendingAudit = db.products.filter((p) => p.status === PRODUCT_STATUS.PENDING).length
      const shipping = db.orders.filter((o) => o.status === ORDER_STATUS.SHIPPED).length
      // 异常物流：已发货超过 72h 无更新
      const now = Date.now()
      const abnormal = db.orders.filter((o) => o.status === ORDER_STATUS.SHIPPED && (now - new Date(o.shippedAt).getTime()) > 72 * 3600 * 1000).length
      return ok({
        userTotal: db.users.length,
        merchantTotal: db.merchants.length,
        productTotal: db.products.length,
        onlineTotal: db.products.filter((p) => p.status === PRODUCT_STATUS.ONLINE).length,
        pendingAudit,
        orderTotal: db.orders.length,
        shipping,
        abnormal
      })
    }
  },
  { method: 'GET', pattern: /^\/api\/admin\/merchants$/, handler: () => ok(db.merchants) },
  { method: 'GET', pattern: /^\/api\/admin\/users$/, handler: () => ok(db.users) },
  {
    method: 'GET', pattern: /^\/api\/admin\/logistics$/, handler() {
      const now = Date.now()
      const list = db.orders.map((o) => {
        const p = db.products.find((x) => x.id === o.productId)
        const tracks = db.logistics.filter((l) => l.orderId === o.id).sort((a, b) => new Date(a.occurredAt) - new Date(b.occurredAt))
        const last = tracks[tracks.length - 1]
        const abnormal = o.status === ORDER_STATUS.SHIPPED && (now - new Date(o.shippedAt).getTime()) > 72 * 3600 * 1000
        return {
          ...o, productName: p ? p.name : '-', productImage: p ? p.images[0] : '',
          lastStatus: last ? last.status : null, lastDetail: last ? last.detail : '',
          lastLocation: last ? last.location : '', abnormal
        }
      })
      return ok(list)
    }
  },
  {
    method: 'POST', pattern: /^\/api\/admin\/merchants\/(\d+)\/ban$/, handler(m) {
      const mer = db.merchants.find((x) => x.id === Number(m[1]))
      if (!mer) return fail('商家不存在')
      mer.status = mer.status === 1 ? 0 : 1
      return ok(mer)
    }
  },

  // ---------- 收货地址 ----------
  {
    method: 'GET', pattern: /^\/api\/addresses\/default$/, handler() {
      const cur = parseToken()
      if (!cur) return fail('请先登录')
      const addr = db.userAddresses.find((a) => a.userId === cur.id && a.isDefault === 1)
      return ok(addr || null)
    }
  },
  {
    method: 'GET', pattern: /^\/api\/addresses$/, handler() {
      const cur = parseToken()
      if (!cur) return fail('请先登录')
      const list = db.userAddresses.filter((a) => a.userId === cur.id)
      return ok(list)
    }
  },
  {
    method: 'GET', pattern: /^\/api\/addresses\/(\d+)$/, handler(m) {
      const addr = db.userAddresses.find((a) => a.id === Number(m[1]))
      if (!addr) return fail('地址不存在')
      return ok(addr)
    }
  },
  {
    method: 'POST', pattern: /^\/api\/addresses$/, handler() {
      const cur = parseToken()
      if (!cur || cur.role !== ROLE.USER) return fail('无权限')
      const { name, phone, province, city, district, street, detail, isDefault } = this.body
      if (!name || !phone || !province || !city || !district || !detail) return fail('收货信息不完整')
      // 如果设为默认，先取消其他默认地址
      if (isDefault) {
        db.userAddresses.forEach((a) => { if (a.userId === cur.id) a.isDefault = 0 })
      }
      const addr = {
        id: uid(), userId: cur.id, name, phone, province, city, district,
        street: street || '', detail, isDefault: isDefault ? 1 : 0, createdAt: nowISO()
      }
      db.userAddresses.push(addr)
      return ok(addr)
    }
  },
  {
    method: 'PUT', pattern: /^\/api\/addresses\/(\d+)\/default$/, handler(m) {
      const cur = parseToken()
      if (!cur) return fail('请先登录')
      const addr = db.userAddresses.find((a) => a.id === Number(m[1]))
      if (!addr) return fail('地址不存在')
      db.userAddresses.forEach((a) => { if (a.userId === cur.id) a.isDefault = 0 })
      addr.isDefault = 1
      return ok(addr)
    }
  },
  {
    method: 'PUT', pattern: /^\/api\/addresses\/(\d+)$/, handler(m) {
      const cur = parseToken()
      const addr = db.userAddresses.find((a) => a.id === Number(m[1]))
      if (!addr) return fail('地址不存在')
      const { name, phone, province, city, district, street, detail, isDefault } = this.body
      if (name !== undefined) addr.name = name
      if (phone !== undefined) addr.phone = phone
      if (province !== undefined) addr.province = province
      if (city !== undefined) addr.city = city
      if (district !== undefined) addr.district = district
      if (street !== undefined) addr.street = street
      if (detail !== undefined) addr.detail = detail
      if (isDefault) {
        db.userAddresses.forEach((a) => { if (a.userId === cur.id) a.isDefault = 0 })
        addr.isDefault = 1
      }
      return ok(addr)
    }
  },
  {
    method: 'DELETE', pattern: /^\/api\/addresses\/(\d+)$/, handler(m) {
      const cur = parseToken()
      const idx = db.userAddresses.findIndex((a) => a.id === Number(m[1]))
      if (idx === -1) return fail('地址不存在')
      db.userAddresses.splice(idx, 1)
      return ok(null, '删除成功')
    }
  },

  // ---------- 省市区级联 ----------
  { method: 'GET', pattern: /^\/api\/regions\/provinces$/, handler: () => ok(regions.map((p) => ({ name: p.name }))) },
  {
    method: 'GET', pattern: /^\/api\/regions\/cities$/, handler() {
      const { province } = this.params
      const p = regions.find((r) => r.name === province)
      if (!p) return ok([])
      return ok(p.children.map((c) => ({ name: c.name })))
    }
  },
  {
    method: 'GET', pattern: /^\/api\/regions\/districts$/, handler() {
      const { province, city } = this.params
      const p = regions.find((r) => r.name === province)
      if (!p) return ok([])
      const c = p.children.find((x) => x.name === city)
      if (!c) return ok([])
      return ok(c.children.map((d) => ({ name: d.name })))
    }
  },
  {
    method: 'GET', pattern: /^\/api\/regions\/streets$/, handler() {
      const { keyword, city, district } = this.params
      const k = (keyword || '').toLowerCase()
      // 模拟街道模糊搜索
      const mockStreets = [
        '中山路', '解放路', '人民路', '建设路', '文化路', '长安街', '南京路', '北京路',
        '科技园路', '滨海大道', '学府路', '凤凰路', '龙腾路', '新华路', '朝阳路',
        '花园路', '珠江路', '黄河路', '长江路', '和平路', '光明路', '东风路',
        '大学城路', '高新区路', '开发区路', '火车站路', '汽车站路', '机场路',
        '中关村大街', '望京街', '三里屯路', '五道口路', '陆家嘴环路', '外滩路'
      ]
      let results = mockStreets
      if (k) results = mockStreets.filter((s) => s.toLowerCase().includes(k))
      return ok(results.map((name) => ({ name })))
    }
  }
]

export function handleMock(method, url, body = {}, params = {}) {
  const route = routes.find((r) => r.method === method && r.pattern.test(url))
  if (!route) return fail(`接口不存在: ${method} ${url}`)
  const match = url.match(route.pattern)
  return route.handler.call({ body, params }, match)
}

export default handleMock
