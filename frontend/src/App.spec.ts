import { describe, it, expect } from 'vitest'

import { mount } from '@vue/test-utils'
import App from '@/App.vue'

describe('App', () => {
  it('renders mount', () => {
    const wrapper = mount(App)
  })
})
