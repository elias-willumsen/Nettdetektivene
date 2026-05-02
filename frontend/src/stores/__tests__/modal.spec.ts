import { describe, it, expect, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useModalStore } from '../modal'

describe('Modal Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  it('should initialize with empty modals', () => {
    const store = useModalStore()
    expect(store.openModalList.size).toBe(0)
  })

  describe('open', () => {
    it('should add a modal to openModalList', () => {
      const store = useModalStore()
      store.open('modal1')
      expect(store.openModalList.has('modal1')).toBe(true)
    })

    it('should add multiple modals', () => {
      const store = useModalStore()
      store.open('modal1')
      store.open('modal2')
      expect(store.openModalList.size).toBe(2)
      expect(store.openModalList.has('modal1')).toBe(true)
      expect(store.openModalList.has('modal2')).toBe(true)
    })
  })

  describe('close', () => {
    it('should remove a modal from openModalList', () => {
      const store = useModalStore()
      store.open('modal1')
      store.close('modal1')
      expect(store.openModalList.has('modal1')).toBe(false)
    })

    it('should handle closing a non-existent modal gracefully', () => {
      const store = useModalStore()
      expect(() => store.close('nonexistent')).not.toThrow()
      expect(store.openModalList.size).toBe(0)
    })
  })

  describe('toggle', () => {
    it('should open a closed modal', () => {
      const store = useModalStore()
      store.toggle('modal1')
      expect(store.openModalList.has('modal1')).toBe(true)
    })

    it('should close an open modal', () => {
      const store = useModalStore()
      store.open('modal1')
      store.toggle('modal1')
      expect(store.openModalList.has('modal1')).toBe(false)
    })

    it('should toggle state correctly when called multiple times', () => {
      const store = useModalStore()
      store.toggle('modal1')
      expect(store.openModalList.has('modal1')).toBe(true)
      store.toggle('modal1')
      expect(store.openModalList.has('modal1')).toBe(false)
      store.toggle('modal1')
      expect(store.openModalList.has('modal1')).toBe(true)
    })
  })

  describe('isOpen', () => {
    it('should return true for open modals', () => {
      const store = useModalStore()
      store.open('modal1')
      expect(store.isOpen('modal1')).toBe(true)
    })

    it('should return false for closed modals', () => {
      const store = useModalStore()
      expect(store.isOpen('modal1')).toBe(false)
    })
  })

  describe('closeAll', () => {
    it('should close all open modals', () => {
      const store = useModalStore()
      store.open('modal1')
      store.open('modal2')
      store.open('modal3')
      expect(store.openModalList.size).toBe(3)
      store.closeAll()
      expect(store.openModalList.size).toBe(0)
    })

    it('should work when no modals are open', () => {
      const store = useModalStore()
      expect(() => store.closeAll()).not.toThrow()
      expect(store.openModalList.size).toBe(0)
    })
  })
})
