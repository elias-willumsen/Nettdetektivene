<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '@/api/services'
import feideIcon from '@/assets/images/feide_icon.svg'

const router = useRouter()
const showAuthBox = ref(false)
const mode = ref<'login' | 'register'>('login')
const isSubmitting = ref(false)
const successMessage = ref('')
const errorMessage = ref('')
const form = reactive({
    firstName: '',
    lastName: '',
    username: '',
    password: '',
    role: '',
    schools: '',
})

function openAuthBox() {
    showAuthBox.value = true
}

function setMode(nextMode: 'login' | 'register') {
    mode.value = nextMode
    errorMessage.value = ''
    if (nextMode === 'register') {
        successMessage.value = ''
    }
}

async function handleContinue() {
    errorMessage.value = ''

    if (!form.username.trim() || !form.password) {
        errorMessage.value = 'Skriv inn brukernavn og passord.'
        successMessage.value = ''
        return
    }

    if (mode.value === 'login') {
        isSubmitting.value = true

        try {
            const response = await authApi.login(form.username.trim(), form.password)
            const { accessToken, refreshToken, role, username } = response.data

            localStorage.setItem('token', accessToken)
            localStorage.setItem('refreshToken', refreshToken)
            localStorage.setItem('role', role)
            localStorage.setItem('username', username)

            successMessage.value = ''
            await router.push(role === 'TEACHER' ? '/teacher/dashboard' : '/pupil/menu')
        } catch (error) {
            errorMessage.value = (error as { message?: string }).message || 'Innlogging feilet.'
            successMessage.value = ''
        } finally {
            isSubmitting.value = false
        }

        return
    }

    if (
        !form.firstName.trim() ||
        !form.lastName.trim() ||
        !form.role ||
        !form.schools.trim()
    ) {
        errorMessage.value = 'Fyll ut alle feltene for å registrere en konto.'
        successMessage.value = ''
        return
    }

    isSubmitting.value = true

    try {
        const response = await authApi.register({
            username: form.username.trim(),
            password: form.password,
            firstName: form.firstName.trim(),
            lastName: form.lastName.trim(),
            role: form.role as 'PUPIL' | 'TEACHER',
            schools: form.schools.trim(),
        })

        successMessage.value = response.data.message
        mode.value = 'login'
        form.firstName = ''
        form.lastName = ''
        form.username = ''
        form.password = ''
        form.role = ''
        form.schools = ''
    } catch (error) {
        errorMessage.value = (error as { message?: string }).message || 'Registreringen feilet.'
        successMessage.value = ''
    } finally {
        isSubmitting.value = false
    }
}
</script>

<template>
    <section class="login-page">
        <h1>Nettdetektivene</h1>
        <div class="auth-section">
            <button class="feide-button" @click="openAuthBox">
                <img :src="feideIcon" alt="Feide" class="feide-icon" />
                Logg inn med Feide
            </button>

            <div v-if="showAuthBox" class="auth-box">
                <div class="auth-tabs">
                    <button
                        type="button"
                        class="tab-button"
                        :class="{ active: mode === 'login' }"
                        @click="setMode('login')"
                    >
                        Logg inn
                    </button>
                    <button
                        type="button"
                        class="tab-button"
                        :class="{ active: mode === 'register' }"
                        @click="setMode('register')"
                    >
                        Registrer
                    </button>
                </div>

                <div class="auth-fields">
                    <label v-if="mode === 'register'" class="field">
                        <span>Fornavn</span>
                        <input v-model="form.firstName" type="text" />
                    </label>

                    <label v-if="mode === 'register'" class="field">
                        <span>Etternavn</span>
                        <input v-model="form.lastName" type="text" />
                    </label>

                    <label class="field">
                        <span>Brukernavn</span>
                        <input v-model="form.username" type="text" />
                    </label>

                    <label class="field">
                        <span>Passord</span>
                        <input v-model="form.password" type="password" />
                    </label>

                    <label v-if="mode === 'register'" class="field">
                        <span>Rolle</span>
                        <select v-model="form.role">
                            <option value="" disabled>Velg rolle</option>
                            <option value="TEACHER">Lærer</option>
                            <option value="PUPIL">Elev</option>
                        </select>
                    </label>

                    <label v-if="mode === 'register'" class="field">
                        <span>Skoler</span>
                        <input
                            v-model="form.schools"
                            type="text"
                            placeholder="Skoler, separert med komma"
                        />
                    </label>
                </div>

                <button type="button" class="continue-button" :disabled="isSubmitting" @click="handleContinue">
                    Gå videre
                </button>

                <p v-if="successMessage" class="feedback success-message">
                    {{ successMessage }}
                </p>

                <p v-if="errorMessage" class="feedback error-message">
                    {{ errorMessage }}
                </p>
            </div>
        </div>
    </section>
</template>

<style scoped>
.login-page {
    min-height: 100vh;
    display: grid;
    grid-template-rows: 1fr auto 1fr;
    justify-items: center;
    align-items: center;
}

h1 {
    margin: 0;
    text-align: center;
    grid-row: 1;
}

.auth-section {
    grid-row: 2;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 1rem;
}

.feide-button {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 0.7rem;
    padding: 0.9rem 1.4rem;
    border: none;
    border-radius: 0.7rem;
    background: #173b6e;
    color: #fff;
    font: inherit;
    font-weight: 600;
    cursor: pointer;
}

.feide-icon {
    width: 1.7rem;
    height: 1.7rem;
    display: block;
}

.auth-box {
    width: min(22rem, calc(100vw - 2rem));
    padding: 1rem;
    border: 1px solid #d7dbe2;
    border-radius: 0.7rem;
    background: #fff;
    display: flex;
    flex-direction: column;
    gap: 1rem;
}

.auth-tabs {
    display: flex;
    gap: 0.5rem;
}

.tab-button {
    flex: 1;
    padding: 0.65rem 0.8rem;
    border: 1px solid #c8ced8;
    border-radius: 0.5rem;
    background: #fff;
    color: #1f2937;
    font: inherit;
    cursor: pointer;
}

.tab-button.active {
    background: #173b6e;
    border-color: #173b6e;
    color: #fff;
}

.auth-fields {
    display: flex;
    flex-direction: column;
    gap: 0.85rem;
}

.field {
    display: flex;
    flex-direction: column;
    gap: 0.35rem;
}

.field input {
    padding: 0.75rem 0.85rem;
    border: 1px solid #c8ced8;
    border-radius: 0.5rem;
    font: inherit;
}

.field select {
    padding: 0.75rem 0.85rem;
    border: 1px solid #c8ced8;
    border-radius: 0.5rem;
    font: inherit;
    background: #fff;
}

.continue-button {
    align-self: stretch;
    padding: 0.8rem 1rem;
    border: none;
    border-radius: 0.5rem;
    background: #d1d5db;
    color: #111827;
    font: inherit;
    font-weight: 600;
    cursor: pointer;
}

.continue-button:disabled {
    cursor: wait;
    opacity: 0.8;
}

.feedback {
    margin: 0;
    font-size: 0.95rem;
    line-height: 1.4;
}

.success-message {
    color: #156c36;
}

.error-message {
    color: #b21919;
}
</style>