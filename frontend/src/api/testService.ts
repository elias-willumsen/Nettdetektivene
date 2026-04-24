import api from './index'

export interface TestResponse {
  message?: string
}

export const testApi = {
  // Test endpoint 1
  test1: () => api.get<TestResponse>('/api/test'),

  // Test endpoint 2
  test2: () => api.get<TestResponse>('/api/test2'),

  // Test endpoint 3
  test3: () => api.get<TestResponse>('/api/test3'),
}
