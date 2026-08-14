/**
 * 购物车 —— 用户端本地购物车（文档 5.2.4 user_carts）。
 * 数据持久化在 localStorage，下单后清空对应项。
 */
const CART_KEY = 'eb_cart'

function load() {
  try {
    return JSON.parse(localStorage.getItem(CART_KEY) || '[]')
  } catch (e) {
    return []
  }
}
function save(items) {
  localStorage.setItem(CART_KEY, JSON.stringify(items))
}

export default {
  namespaced: true,
  state: () => ({ items: load() }),
  getters: {
    count: (s) => s.items.reduce((a, b) => a + b.quantity, 0),
    totalPrice: (s) => s.items.reduce((a, b) => a + b.price * b.quantity, 0)
  },
  mutations: {
    ADD_ITEM(state, item) {
      const exist = state.items.find((i) => i.productId === item.productId)
      if (exist) exist.quantity += item.quantity
      else state.items.push({ ...item })
      save(state.items)
    },
    REMOVE_ITEM(state, productId) {
      state.items = state.items.filter((i) => i.productId !== productId)
      save(state.items)
    },
    SET_QUANTITY(state, { productId, quantity }) {
      const item = state.items.find((i) => i.productId === productId)
      if (item) {
        item.quantity = quantity
        save(state.items)
      }
    },
    CLEAR(state) {
      state.items = []
      localStorage.removeItem(CART_KEY)
    }
  }
}
