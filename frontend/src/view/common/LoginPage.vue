<script setup lang="ts">
import { reactive, ref } from 'vue'
import feideIcon from '@/assets/images/feide_icon.svg'

const showAuthBox = ref(false)
const mode = ref<'login' | 'register'>('login')
const form = reactive({
    username: '',
    password: '',
    role: '',
    school: '',
})

function openAuthBox() {
    showAuthBox.value = true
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
                        @click="mode = 'login'"
                    >
                        Logg inn
                    </button>
                    <button
                        type="button"
                        class="tab-button"
                        :class="{ active: mode === 'register' }"
                        @click="mode = 'register'"
                    >
                        Registrer
                    </button>
                </div>

                <div class="auth-fields">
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
                            <option value="teacher">Lærer</option>
                            <option value="pupil">Elev</option>
                        </select>
                    </label>

                    <label v-if="mode === 'register'" class="field">
                        <span>Skole</span>
                        <input v-model="form.school" type="text" />
                    </label>
                </div>

                <button type="button" class="continue-button">
                    Gå videre
                </button>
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
</style>