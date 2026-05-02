import { ref } from 'vue'

/**
 * Module-level ref that holds the in-memory access token.
 * Written by the auth store; read by the Axios request interceptor.
 * Kept here to break the circular dependency between api/index.ts and stores/auth.ts.
 */
export const accessTokenRef = ref<string | null>(null)
