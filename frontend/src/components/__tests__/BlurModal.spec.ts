import { beforeEach, describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { nextTick } from 'vue'

import BlurModal from '../BlurModal.vue'
import { useModalStore } from '@/stores/modal'

describe('BlurModal', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  const mountModal = (modalId = 'test-modal') => {
    return mount(BlurModal, {
      props: { modalId },
      global: {
        stubs: {
          teleport: true,
        },
      },
      slots: {
        default: '<p>Test modal content</p>',
      },
    })
  }

  it('does not render when modal is closed', () => {
    const wrapper = mountModal()

    expect(wrapper.find('.blur-modal-overlay').exists()).toBe(false)
  })

  it('renders when the modal is opened in store', async () => {
    const modalId = 'test-modal'
    const modalStore = useModalStore()
    const wrapper = mountModal(modalId)

    modalStore.open(modalId)
    await nextTick()

    expect(wrapper.find('.blur-modal-overlay').exists()).toBe(true)
  })

  it('renders slot content inside modal panel', async () => {
    const modalId = 'slot-modal'
    const modalStore = useModalStore()
    const wrapper = mountModal(modalId)

    modalStore.open(modalId)
    await nextTick()

    expect(wrapper.text()).toContain('Test modal content')
  })

  it('closes when clicking the overlay', async () => {
    const modalId = 'close-modal'
    const modalStore = useModalStore()
    const wrapper = mountModal(modalId)

    modalStore.open(modalId)
    await nextTick()

    await wrapper.find('.blur-modal-overlay').trigger('click')

    expect(modalStore.isOpen(modalId)).toBe(false)
  })

  it('does not close when clicking inside modal panel', async () => {
    const modalId = 'panel-click-modal'
    const modalStore = useModalStore()
    const wrapper = mountModal(modalId)

    modalStore.open(modalId)
    await nextTick()

    await wrapper.find('.blur-modal-panel').trigger('click')

    expect(modalStore.isOpen(modalId)).toBe(true)
  })
})
