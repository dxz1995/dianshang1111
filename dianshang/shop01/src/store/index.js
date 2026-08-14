import { createStore } from 'vuex'
import auth from './modules/auth'
import cart from './modules/cart'
import app from './modules/app'

export default createStore({
  modules: {
    auth,
    cart,
    app
  }
})
