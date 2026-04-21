import { describe, it, expect, beforeEach, vi, afterEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useNotificationStore } from '../notification'

describe('Notification Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.useFakeTimers()
  })

  afterEach(() => {
    vi.restoreAllMocks()
  })

  it('should initialize with empty notifications', () => {
    const store = useNotificationStore()
    expect(store.notificationList).toEqual([])
  })

  describe('showNotification', () => {
    it('should add a notification to the list', () => {
      const store = useNotificationStore()
      store.showNotification('Test message', 3000)
      expect(store.notificationList.length).toBe(1)
      expect(store.notificationList[0]?.message).toBe('Test message')
    })

    it('should assign unique ids to notifications', () => {
      const store = useNotificationStore()
      store.showNotification('Message 1', 3000)
      store.showNotification('Message 2', 3000)
      const ids = store.notificationList.map(n => n.id)
      expect(ids[0]).not.toBe(ids[1])
    })

    it('should add multiple notifications', () => {
      const store = useNotificationStore()
      store.showNotification('Message 1', 3000)
      store.showNotification('Message 2', 3000)
      store.showNotification('Message 3', 3000)
      expect(store.notificationList.length).toBe(3)
    })

    it('should auto-remove notification after the specified duration', () => {
      const store = useNotificationStore()
      store.showNotification('Temporary message', 3000)
      expect(store.notificationList.length).toBe(1)
      
      vi.advanceTimersByTime(3000)
      
      expect(store.notificationList.length).toBe(0)
    })

    it('should auto-remove notification after different durations', () => {
      const store = useNotificationStore()
      store.showNotification('Message 1', 2000)
      store.showNotification('Message 2', 5000)
      
      vi.advanceTimersByTime(2000)
      expect(store.notificationList.length).toBe(1)
      expect(store.notificationList[0]?.message).toBe('Message 2')
      
      vi.advanceTimersByTime(3000)
      expect(store.notificationList.length).toBe(0)
    })
  })

  describe('Integration scenarios', () => {
    it('should handle rapid notification creation and removal', () => {
      const store = useNotificationStore()
      
      for (let i = 0; i < 5; i++) {
        store.showNotification(`Message ${i}`, 1000)
      }
      expect(store.notificationList.length).toBe(5)
      
      vi.advanceTimersByTime(1000)
      expect(store.notificationList.length).toBe(0)
    })

    it('should maintain notification order', () => {
      const store = useNotificationStore()
      store.showNotification('First', 5000)
      store.showNotification('Second', 5000)
      store.showNotification('Third', 5000)
      
      const messages = store.notificationList.map(n => n.message)
      expect(messages).toEqual(['First', 'Second', 'Third'])
    })
  })
})
