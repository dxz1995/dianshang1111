/**
 * 内存模拟数据库 + 种子数据
 * ------------------------------------------------------------------
 * 仅用于前端演示，无需后端即可跑通设计文档中的核心业务流。
 * 真实项目中这些数据由 MySQL / Redis / 对象存储 提供（见设计文档第 5 章）。
 */

// 生成 SVG 占位图（data-URI，离线可渲染）
function svgImg(label, bg) {
  const svg = `<svg xmlns='http://www.w3.org/2000/svg' width='320' height='320'>` +
    `<rect width='100%' height='100%' fill='${bg}'/>` +
    `<text x='50%' y='50%' font-size='30' fill='#ffffff' text-anchor='middle' dominant-baseline='middle' font-family='sans-serif'>${label}</text>` +
    `</svg>`
  return 'data:image/svg+xml;utf8,' + encodeURIComponent(svg)
}

// 使用 picsum 生成真实感占位图，seed 保证同一商品图片不变
function productImg(seed) {
  return `https://picsum.photos/seed/${seed}/320/320`
}

const CATEGORY_COLORS = {
  数码: '#409eff',
  服饰: '#e6a23c',
  食品: '#67c23a',
  家居: '#909399',
  美妆: '#f56c6c',
  图书: '#9254de',
  其他: '#13c2c2'
}

export function categoryColor(name) {
  return CATEGORY_COLORS[name] || '#13c2c2'
}

export function placeholderImg(label, categoryName) {
  return svgImg(label, categoryColor(categoryName))
}

// 自增 ID 发生器
let _seq = 1000
export function uid() {
  _seq += 1
  return _seq
}

export function nowISO() {
  return new Date().toISOString()
}

export function addHours(hours) {
  return new Date(Date.now() + hours * 3600 * 1000).toISOString()
}

export function genOrderNo() {
  const d = new Date()
  const pad = (n) => String(n).padStart(2, '0')
  const ts = `${d.getFullYear()}${pad(d.getMonth() + 1)}${pad(d.getDate())}${pad(d.getHours())}${pad(d.getMinutes())}${pad(d.getSeconds())}`
  return 'EB' + ts + Math.floor(Math.random() * 1000)
}

// ===== 种子数据 =====
const SEED_DB_KEY = '__EB_MOCK_DB__'
const SEED_VERSION = 3  // 升级种子数据时递增此版本号，旧数据自动清除
function loadDb() {
  try {
    const saved = localStorage.getItem(SEED_DB_KEY)
    if (saved) {
      const d = JSON.parse(saved)
      if (d._version === SEED_VERSION) { _seq = d._seq || 1000; return d }
    }
  } catch (e) { /* ignore */ }
  return null
}
function saveDb() {
  try { localStorage.setItem(SEED_DB_KEY, JSON.stringify({ ...db, _seq, _version: SEED_VERSION })) } catch (e) { /* ignore */ }
}

const seedData = {
  users: [
    { id: 1, phone: '13900000001', password: '123456', nickname: '小明', status: 1, createdAt: nowISO() },
    { id: 2, phone: '13900000002', password: '123456', nickname: '小红', status: 1, createdAt: nowISO() },
    { id: 3, phone: '13900000003', password: '123456', nickname: '阿杰', status: 1, createdAt: nowISO() }
  ],
  merchants: [
    { id: 1, phone: '13800000001', password: '123456', shopName: '数码优选旗舰店', status: 1, createdAt: nowISO() },
    { id: 2, phone: '13800000002', password: '123456', shopName: '衣品服饰专营店', status: 1, createdAt: nowISO() },
    { id: 3, phone: '13800000003', password: '123456', shopName: '美食每刻食品店', status: 1, createdAt: nowISO() },
    { id: 4, phone: '13800000004', password: '123456', shopName: '温馨家居生活馆', status: 1, createdAt: nowISO() },
    { id: 5, phone: '13800000005', password: '123456', shopName: '美丽日记美妆店', status: 1, createdAt: nowISO() }
  ],
  admins: [
    { id: 1, phone: 'admin', password: 'admin123', name: '超级管理员', status: 1 }
  ],
  supports: [
    { id: 1, phone: 'support', password: 'support123', name: '客服小美', status: 1 }
  ],
  categories: [
    { id: 1, name: '数码', parentId: 0, status: 1 },
    { id: 2, name: '服饰', parentId: 0, status: 1 },
    { id: 3, name: '食品', parentId: 0, status: 1 },
    { id: 4, name: '家居', parentId: 0, status: 1 },
    { id: 5, name: '美妆', parentId: 0, status: 1 },
    { id: 6, name: '图书', parentId: 0, status: 1 },
    { id: 7, name: '其他', parentId: 0, status: 1 }
  ],
  tags: [
    { id: 1, name: '新品', useCount: 8 },
    { id: 2, name: '包邮', useCount: 6 },
    { id: 3, name: '热销', useCount: 5 },
    { id: 4, name: '折扣', useCount: 4 },
    { id: 5, name: '限时', useCount: 3 },
    { id: 6, name: '推荐', useCount: 4 }
  ],
  products: [
    // 数码 (merchantId: 1)
    { id: 1, merchantId: 1, name: '无线蓝牙耳机 Pro', categoryId: 1, price: 199.00, images: [productImg('headphone1')], tags: ['新品', '包邮'], status: 1, description: '主动降噪，续航30小时，蓝牙5.3，Type-C快充。', createdAt: nowISO(), updatedAt: nowISO() },
    { id: 2, merchantId: 1, name: '智能运动手表', categoryId: 1, price: 599.00, images: [productImg('watch1')], tags: ['热销', '推荐'], status: 1, description: '血氧心率监测，50米防水，多种运动模式。', createdAt: nowISO(), updatedAt: nowISO() },
    { id: 3, merchantId: 1, name: '机械键盘 87键 RGB', categoryId: 1, price: 399.00, images: [productImg('keyboard1')], tags: ['热销', '包邮'], status: 1, description: 'RGB背光，热插拔轴体，有线/蓝牙双模。', createdAt: nowISO(), updatedAt: nowISO() },
    { id: 4, merchantId: 1, name: '便携充电宝 20000mAh', categoryId: 1, price: 129.00, images: [productImg('powerbank1')], tags: ['包邮', '折扣'], status: 1, description: '大容量快充，Type-C+USB双口输出。', createdAt: nowISO(), updatedAt: nowISO() },
    { id: 5, merchantId: 1, name: 'Type-C 扩展坞 7合1', categoryId: 1, price: 259.00, images: [productImg('dongle1')], tags: ['新品'], status: 1, description: 'HDMI 4K输出，千兆网口，SD/TF读卡。', createdAt: nowISO(), updatedAt: nowISO() },
    // 服饰 (merchantId: 2)
    { id: 6, merchantId: 2, name: '纯棉简约短袖 T恤', categoryId: 2, price: 59.00, images: [productImg('tshirt1')], tags: ['折扣', '包邮'], status: 1, description: '100%新疆棉，亲肤透气，多色可选。', createdAt: nowISO(), updatedAt: nowISO() },
    { id: 7, merchantId: 2, name: '法式碎花连衣裙', categoryId: 2, price: 199.00, images: [productImg('dress1')], tags: ['新品', '推荐'], status: 1, description: '温柔碎花，显瘦版型，适合春夏。', createdAt: nowISO(), updatedAt: nowISO() },
    { id: 8, merchantId: 2, name: '弹力修身牛仔裤', categoryId: 2, price: 159.00, images: [productImg('jeans1')], tags: ['热销'], status: 1, description: '高弹力面料，修身不紧绷，经典百搭。', createdAt: nowISO(), updatedAt: nowISO() },
    { id: 9, merchantId: 2, name: '轻薄羽绒马甲', categoryId: 2, price: 299.00, images: [productImg('vest1')], tags: ['新品', '折扣'], status: 1, description: '90%白鸭绒，轻盈保暖，可折叠收纳。', createdAt: nowISO(), updatedAt: nowISO() },
    // 食品 (merchantId: 3)
    { id: 10, merchantId: 3, name: '坚果大礼包 1580g', categoryId: 3, price: 89.00, images: [productImg('nuts1')], tags: ['热销', '包邮'], status: 1, description: '8种坚果组合，每日一包，健康零食。', createdAt: nowISO(), updatedAt: nowISO() },
    { id: 11, merchantId: 3, name: '有机红枣 500g*2袋', categoryId: 3, price: 45.00, images: [productImg('dates1')], tags: ['折扣', '推荐'], status: 1, description: '新疆若羌灰枣，皮薄肉厚，自然甘甜。', createdAt: nowISO(), updatedAt: nowISO() },
    { id: 12, merchantId: 3, name: '进口黑巧克力 72%', categoryId: 3, price: 68.00, images: [productImg('chocolate1')], tags: ['新品'], status: 1, description: '比利时进口，72%可可含量，丝滑醇厚。', createdAt: nowISO(), updatedAt: nowISO() },
    // 家居 (merchantId: 4)
    { id: 13, merchantId: 4, name: '记忆棉护颈枕头', categoryId: 4, price: 129.00, images: [productImg('pillow1')], tags: ['热销', '包邮'], status: 1, description: '慢回弹记忆棉，人体工学设计，缓解颈椎压力。', createdAt: nowISO(), updatedAt: nowISO() },
    { id: 14, merchantId: 4, name: '北欧风简约台灯', categoryId: 4, price: 89.00, images: [productImg('lamp1')], tags: ['新品', '推荐'], status: 1, description: '三档调光，无频闪护眼，USB充电。', createdAt: nowISO(), updatedAt: nowISO() },
    { id: 15, merchantId: 4, name: '双层收纳鞋架', categoryId: 4, price: 35.00, images: [productImg('shoerack1')], tags: ['折扣'], status: 1, description: '节省50%空间，承重力强，安装简便。', createdAt: nowISO(), updatedAt: nowISO() },
    // 美妆 (merchantId: 5)
    { id: 16, merchantId: 5, name: '保湿精华液 30ml', categoryId: 5, price: 168.00, images: [productImg('serum1')], tags: ['新品', '推荐'], status: 1, description: '玻尿酸+烟酰胺，深层补水，提亮肤色。', createdAt: nowISO(), updatedAt: nowISO() },
    { id: 17, merchantId: 5, name: '哑光口红唇膏套装', categoryId: 5, price: 128.00, images: [productImg('lipstick1')], tags: ['热销', '折扣'], status: 1, description: '6色套装，哑光丝绒质地，持久不脱色。', createdAt: nowISO(), updatedAt: nowISO() },
    // 图书 (merchantId: 1)
    { id: 18, merchantId: 1, name: '三体全集（精装典藏版）', categoryId: 6, price: 88.00, images: [productImg('book1')], tags: ['推荐', '包邮'], status: 1, description: '刘慈欣科幻巨著，雨果奖获奖作品，全三册。', createdAt: nowISO(), updatedAt: nowISO() },
    { id: 19, merchantId: 4, name: '小王子（中英双语插图版）', categoryId: 6, price: 36.00, images: [productImg('book2')], tags: ['新品'], status: 1, description: '圣埃克苏佩里经典，中英对照，全彩插图。', createdAt: nowISO(), updatedAt: nowISO() },
    // 其他 (merchantId: 4)
    { id: 20, merchantId: 4, name: '便携折叠雨伞', categoryId: 7, price: 49.00, images: [productImg('umbrella1')], tags: ['包邮'], status: 1, description: '晴雨两用，UPF50+防晒，一键开合。', createdAt: nowISO(), updatedAt: nowISO() },
    // 待审核的商品
    { id: 21, merchantId: 1, name: '无线降噪头戴耳机', categoryId: 1, price: 499.00, images: [productImg('headphone2')], tags: ['新品'], status: 0, description: '40mm大动圈，LDAC高清传输，60小时续航。', createdAt: nowISO(), updatedAt: nowISO() },
    { id: 22, merchantId: 2, name: '羊毛混纺大衣', categoryId: 2, price: 599.00, images: [productImg('coat1')], tags: ['新品'], status: 0, description: '含70%羊毛，经典双排扣，修身版型。', createdAt: nowISO(), updatedAt: nowISO() }
  ],
  userAddresses: [
    { id: 1, userId: 1, name: '小明', phone: '13900000001', province: '广东省', city: '深圳市', district: '南山区', street: '科技园路', detail: '科技园 1 栋 1101', isDefault: 1 }
  ],
  orders: [
    {
      id: 1, orderNo: genOrderNo(), userId: 1, merchantId: 1, productId: 1, quantity: 1,
      amount: 199.0, addressId: 1, status: 0, shipNo: '',
      createdAt: nowISO(), shipDeadline: addHours(20), shippedAt: ''
    },
    {
      id: 2, orderNo: genOrderNo(), userId: 1, merchantId: 2, productId: 3, quantity: 2,
      amount: 118.0, addressId: 1, status: 1, shipNo: 'SF1234567890',
      createdAt: addHours(-30), shipDeadline: addHours(18), shippedAt: addHours(-28)
    },
    {
      id: 3, orderNo: genOrderNo(), userId: 1, merchantId: 1, productId: 2, quantity: 1,
      amount: 599.0, addressId: 1, status: 2, shipNo: 'YT9876543210',
      createdAt: addHours(-80), shipDeadline: addHours(-32), shippedAt: addHours(-78)
    }
  ],
  logistics: [
    { id: 1, orderId: 2, status: 'TRANSIT', location: '深圳市', detail: '快件已到达【深圳转运中心】', occurredAt: addHours(-20) },
    { id: 2, orderId: 2, status: 'SHIPPED', location: '深圳市', detail: '商家已发货，揽收成功', occurredAt: addHours(-28) },
    { id: 3, orderId: 3, status: 'SIGNED', location: '深圳市', detail: '已签收，签收人：小明', occurredAt: addHours(-34) },
    { id: 4, orderId: 3, status: 'TRANSIT', location: '广州市', detail: '快件离开【广州中心】', occurredAt: addHours(-50) },
    { id: 5, orderId: 3, status: 'SHIPPED', location: '深圳市', detail: '商家已发货', occurredAt: addHours(-78) }
  ],
  supportSessions: [],
  supportMessages: [],
  userNotifications: []
}

// 用 Proxy 包装 db，任何数组 push/write 后自动持久化到 localStorage
function makePersistent(obj) {
  return new Proxy(obj, {
    get(target, prop, receiver) {
      const val = Reflect.get(target, prop, receiver)
      if (Array.isArray(val)) {
        return new Proxy(val, {
          set(arrTarget, arrProp, arrValue, arrReceiver) {
            const result = Reflect.set(arrTarget, arrProp, arrValue, arrReceiver)
            saveDb()
            return result
          },
          get(arrTarget, arrProp, arrReceiver) {
            const arrVal = Reflect.get(arrTarget, arrProp, arrReceiver)
            if (typeof arrVal === 'function' && ['push', 'pop', 'shift', 'unshift', 'splice', 'sort', 'reverse', 'fill'].includes(arrProp)) {
              return function (...args) {
                const result = arrVal.apply(arrTarget, args)
                saveDb()
                return result
              }
            }
            return arrVal
          }
        })
      }
      if (typeof val === 'object' && val !== null && !Array.isArray(val)) {
        return makePersistent(val)
      }
      return val
    },
    set(target, prop, value, receiver) {
      const result = Reflect.set(target, prop, value, receiver)
      saveDb()
      return result
    }
  })
}

const loaded = loadDb()
// 与种子数据合并：旧版本持久化数据缺失的数组（如 userNotifications）用种子默认值补齐
const db = makePersistent({ ...seedData, ...(loaded || {}) })

export default db
