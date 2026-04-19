import api from './index'

export const testApi = {
    test: () => api.get('/test')
}

export const testApi2 = {
    test: () => api.get('/test2')
}

export const testApi3 = {
    test: () => api.get('/test3')
}

