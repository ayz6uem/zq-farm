import { create } from 'zustand'
import { persist } from 'zustand/middleware'

const useUserStore = create(
  persist(
    (set, get) => ({
      user: null,
      token: null,
      userId: null,
      role: 'customer',

      setUser: (user) => set({ user }),
      setToken: (token) => {
        if (token) {
          localStorage.setItem('token', token)
        } else {
          localStorage.removeItem('token')
        }
        set({ token })
      },
      setUserId: (userId) => {
        if (userId) {
          localStorage.setItem('userId', userId)
        } else {
          localStorage.removeItem('userId')
        }
        set({ userId })
      },
      setRole: (role) => set({ role }),

      login: (user, token, userId) => {
        set({ user, token, userId })
        localStorage.setItem('token', token)
        localStorage.setItem('userId', userId)
      },

      logout: () => {
        set({ user: null, token: null, userId: null })
        localStorage.removeItem('token')
        localStorage.removeItem('userId')
      },

      isLoggedIn: () => !!get().token,
    }),
    {
      name: 'user-storage',
    }
  )
)

const useCartStore = create((set, get) => ({
  items: [],

  addItem: (product, quantity = 1) => {
    const items = get().items
    const existing = items.find((item) => item.productId === product.id)

    if (existing) {
      set({
        items: items.map((item) =>
          item.productId === product.id
            ? { ...item, quantity: item.quantity + quantity }
            : item
        ),
      })
    } else {
      set({
        items: [
          ...items,
          {
            productId: product.id,
            productName: product.name,
            productImage: product.images?.[0],
            unitPrice: product.price,
            unit: product.unit,
            quantity,
          },
        ],
      })
    }
  },

  updateQuantity: (productId, quantity) => {
    if (quantity <= 0) {
      set({ items: get().items.filter((item) => item.productId !== productId) })
    } else {
      set({
        items: get().items.map((item) =>
          item.productId === productId ? { ...item, quantity } : item
        ),
      })
    }
  },

  removeItem: (productId) => {
    set({ items: get().items.filter((item) => item.productId !== productId) })
  },

  clearCart: () => {
    set({ items: [] })
  },

  getTotal: () => {
    return get().items.reduce((total, item) => total + item.unitPrice * item.quantity, 0)
  },

  getItemCount: () => {
    return get().items.reduce((total, item) => total + item.quantity, 0)
  },
}))

const useFarmStore = create((set) => ({
  currentFarm: null,
  setCurrentFarm: (farm) => set({ currentFarm: farm }),
}))

export { useUserStore, useCartStore, useFarmStore }
