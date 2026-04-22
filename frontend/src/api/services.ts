import api from './index'

export const exampleApi = {
    example: () => api.get('/exampleEndpoint')
}