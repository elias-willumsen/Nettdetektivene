<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import {
  avatarApi,
  type AvatarGender,
  type AvatarObjectOption,
  type AvatarResponse,
} from '@/api/avatarService'
import avatarIcon from '@/assets/images/avatar_icon.png'
import hatIcon from '@/assets/images/hatt.svg'

type AvatarCategory = 'Hudfarge' | 'Hår' | 'Øyne' | 'Klær' | 'Objekt'
type ColorCategory = Exclude<AvatarCategory, 'Objekt'>
type AccessoryId = string
type AccessoryOption = AvatarObjectOption & { image?: string }

const categories: AvatarCategory[] = ['Hudfarge', 'Hår', 'Øyne', 'Klær', 'Objekt']
const genders: AvatarGender[] = ['Jente', 'Gutt']

const colorOptionMap: Record<ColorCategory, string[]> = {
  Hudfarge: ['#f6d347', '#d7aa4e', '#eadb9c', '#d9cdb5', '#3c3421', '#130d01'],
  Hår: ['#3d2900', '#795d25', '#d09011', '#edcc8a', '#000000'],
  Øyne: ['#29c4dc', '#1d6a28', '#2a2103', '#000000'],
  Klær: ['#5d55d2', '#c7692f', '#5a7c48', '#343434', '#c24a66', '#85734a'],
}

const defaultColors: Record<ColorCategory, string> = {
  Hudfarge: colorOptionMap.Hudfarge[0]!,
  Hår: colorOptionMap.Hår[0]!,
  Øyne: colorOptionMap.Øyne[0]!,
  Klær: colorOptionMap.Klær[0]!,
}

const accessoryImageMap: Record<string, string> = {
  hatt: hatIcon,
}

const defaultDisplayName = localStorage.getItem('username') || 'Detektiv X'

const selectedCategory = ref<AvatarCategory>('Hudfarge')
const selectedGender = ref<AvatarGender>('Jente')
const selectedColors = ref<Record<ColorCategory, string>>({ ...defaultColors })
const equippedAccessory = ref<AccessoryId | null>(null)
const displayName = ref(defaultDisplayName)
const isEditingName = ref(false)
const accessoryOptions = ref<AccessoryOption[]>([
  { key: 'hatt', name: 'Hatt', unlocked: true, equipped: false, image: hatIcon },
])
const isLoading = ref(false)
const isSaving = ref(false)
const errorMessage = ref('')
const successMessage = ref('')

const currentColorOptions = computed(() =>
  selectedCategory.value === 'Objekt' ? [] : colorOptionMap[selectedCategory.value],
)

const currentSelectedColor = computed(() =>
  selectedCategory.value === 'Objekt' ? null : selectedColors.value[selectedCategory.value],
)

function applyAvatarState(avatar: AvatarResponse) {
  selectedGender.value = avatar.gender === 'Gutt' ? 'Gutt' : 'Jente'
  selectedColors.value = {
    Hudfarge: avatar.skinColor || defaultColors.Hudfarge,
    Hår: avatar.hairColor || defaultColors.Hår,
    Øyne: avatar.eyeColor || defaultColors.Øyne,
    Klær: avatar.clothingColor || defaultColors.Klær,
  }
  displayName.value = avatar.displayName || defaultDisplayName
  equippedAccessory.value = avatar.equippedObjectKey
  accessoryOptions.value = avatar.objects.map((option) => ({
    ...option,
    image: accessoryImageMap[option.key],
  }))
}

async function loadAvatar() {
  isLoading.value = true
  errorMessage.value = ''

  try {
    const response = await avatarApi.getMine()
    applyAvatarState(response.data)
  } catch (error) {
    errorMessage.value = (error as { message?: string }).message || 'Kunne ikke laste avatar.'
  } finally {
    isLoading.value = false
  }
}

function selectCategory(category: AvatarCategory) {
  selectedCategory.value = category
}

function selectColor(option: string) {
  if (selectedCategory.value === 'Objekt') {
    return
  }

  selectedColors.value[selectedCategory.value] = option
}

function equipAccessory(accessoryId: AccessoryId) {
  const option = accessoryOptions.value.find((entry) => entry.key === accessoryId)
  if (!option?.unlocked) {
    return
  }

  equippedAccessory.value = equippedAccessory.value === accessoryId ? null : accessoryId
}

async function saveAvatar() {
  isSaving.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    const response = await avatarApi.updateMine({
      gender: selectedGender.value,
      skinColor: selectedColors.value.Hudfarge,
      hairColor: selectedColors.value.Hår,
      eyeColor: selectedColors.value.Øyne,
      clothingColor: selectedColors.value.Klær,
      displayName: displayName.value.trim(),
      equippedObjectKey: equippedAccessory.value,
    })

    applyAvatarState(response.data)
    successMessage.value = 'Avatar lagret.'
  } catch (error) {
    errorMessage.value = (error as { message?: string }).message || 'Kunne ikke lagre avatar.'
  } finally {
    isSaving.value = false
  }
}

onMounted(() => {
  void loadAvatar()
})

function startEditingName() {
  isEditingName.value = true
}
</script>

<template>
  <section class="avatar-editor-page">
    <div class="avatar-editor-content">
      <div class="avatar-editor-actions">
        <button
          type="button"
          class="action-button action-button-warm"
          :disabled="isSaving || isLoading"
          @click="saveAvatar"
        >
          {{ isSaving ? 'Lagrer...' : 'Lagre' }}
        </button>
        <p v-if="successMessage" class="avatar-feedback avatar-feedback-success">
          {{ successMessage }}
        </p>
        <p v-if="errorMessage" class="avatar-feedback avatar-feedback-error">{{ errorMessage }}</p>
      </div>

      <div class="avatar-editor-layout">
        <article class="editor-surface avatar-options-panel">
          <div class="avatar-options-header">
            <div class="toggle" role="tablist" aria-label="Velg kjønn">
              <button
                v-for="gender in genders"
                :key="gender"
                type="button"
                class="toggle-button"
                :class="{ 'is-active': selectedGender === gender }"
                @click="selectedGender = gender"
              >
                {{ gender }}
              </button>
            </div>
          </div>

          <div class="editor-tab-list avatar-tabs">
            <button
              v-for="category in categories"
              :key="category"
              type="button"
              class="editor-tab"
              :class="{ 'is-active': selectedCategory === category }"
              @click="selectCategory(category)"
            >
              {{ category }}
            </button>
          </div>

          <div class="avatar-options-body">
            <div v-if="selectedCategory === 'Objekt'" class="object-grid">
              <button
                v-for="option in accessoryOptions"
                :key="option.key"
                type="button"
                class="surface-frame object-option-button"
                :class="{
                  'is-selected': equippedAccessory === option.key,
                  'is-locked': !option.unlocked,
                }"
                :disabled="!option.unlocked || isLoading"
                @click="equipAccessory(option.key)"
              >
                <img
                  v-if="option.image"
                  :src="option.image"
                  :alt="option.name"
                  class="object-option-image"
                />
                <span class="object-option-label">{{ option.name }}</span>
              </button>
            </div>

            <div v-else class="color-grid">
              <button
                v-for="option in currentColorOptions"
                :key="option"
                type="button"
                class="color-button"
                :class="{ 'is-selected': currentSelectedColor === option }"
                :style="{ '--button-color': option }"
                :disabled="isLoading"
                @click="selectColor(option)"
              ></button>
            </div>
          </div>
        </article>

        <div class="avatar-preview-column">
          <article class="surface-card avatar-preview-card">
            <div class="ui-tape avatar-tape avatar-tape-left"></div>
            <div class="ui-tape avatar-tape avatar-tape-right"></div>

            <div class="surface-frame avatar-preview-frame">
              <div class="avatar-stage">
                <img :src="avatarIcon" alt="Avatar" class="avatar-layer avatar-base-layer" />
                <div class="avatar-layer avatar-face-layer" :data-gender="selectedGender"></div>
                <div class="avatar-layer avatar-accessory-layer">
                  <img
                    v-if="equippedAccessory === 'hatt'"
                    :src="hatIcon"
                    alt="Hatt"
                    class="avatar-accessory-image avatar-accessory-image-hatt"
                  />
                </div>
              </div>
            </div>

            <p class="avatar-preview-name">{{ displayName }}</p>
            <button
              type="button"
              class="avatar-preview-hint avatar-preview-hint-button"
              @click="startEditingName"
            >
              {{
                isEditingName
                  ? 'Rediger navnet under og trykk Lagre'
                  : 'Klikk for å endre visningsnavn'
              }}
            </button>
            <input
              v-if="isEditingName"
              v-model="displayName"
              type="text"
              maxlength="31"
              class="avatar-display-name-input"
              placeholder="Skriv inn nytt visningsnavn"
            />
          </article>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.avatar-editor-page {
  min-height: 100%;
  background: var(--color-white);
}

.avatar-editor-content {
  padding: 4.6rem 1rem calc(118px + 1rem);
}

.avatar-editor-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: flex-end;
  max-width: 1320px;
  margin: 0 auto 1.35rem;
}

.avatar-feedback {
  margin: 0.55rem 0 0;
  font-size: 0.95rem;
}

.avatar-feedback-success {
  color: #2f6d35;
}

.avatar-feedback-error {
  color: #9b2f2f;
}

.avatar-editor-layout {
  display: grid;
  grid-template-columns: minmax(320px, 1.05fr) minmax(320px, 0.95fr);
  gap: clamp(1.75rem, 4vw, 4rem);
  align-items: start;
  max-width: 1320px;
  margin: 0 auto;
}

.avatar-options-panel {
  overflow: hidden;
}

.avatar-options-header {
  padding: 1rem 1rem 0;
}

.avatar-tabs {
  padding: 0.7rem 0.7rem 0;
  gap: 0.2rem;
}

.avatar-options-body {
  padding: 1.5rem;
  min-height: 360px;
  display: flex;
  align-items: center;
}

.object-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 1.35rem;
  width: 100%;
}

.object-option-button {
  height: auto;
  min-height: 0;
  padding: 1rem 0.75rem 0.85rem;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 0.55rem;
  background: var(--color-white);
  color: var(--color-ink-strong);
}

.object-option-button.is-selected {
  border-color: var(--color-cta-warm);
  box-shadow: 0 0 0 2px rgba(255, 161, 28, 0.22);
}

.object-option-button.is-locked,
.object-option-button:disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.object-option-image {
  width: min(100%, 82px);
  height: auto;
}

.object-option-label {
  font-size: 0.95rem;
  color: var(--color-ink-strong);
}

.avatar-preview-column {
  display: flex;
  justify-content: center;
}

.avatar-preview-card {
  position: relative;
  width: min(100%, 455px);
  padding: 0.85rem 0.85rem 0.75rem;
}

.avatar-tape {
  position: absolute;
  top: 0.3rem;
  width: 96px;
  height: 17px;
  opacity: 0.9;
}

.avatar-tape-left {
  left: -1.5rem;
  transform: rotate(-32deg);
}

.avatar-tape-right {
  right: -1.5rem;
  transform: rotate(32deg);
}

.avatar-preview-frame {
  aspect-ratio: 1 / 0.88;
  margin-bottom: 0.6rem;
  padding: 0.65rem;
}

.avatar-stage {
  position: relative;
  display: flex;
  align-items: flex-end;
  justify-content: center;
  width: 100%;
  height: 100%;
}

.avatar-layer {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: flex-end;
  justify-content: center;
  pointer-events: none;
}

.avatar-base-layer {
  position: relative;
  inset: auto;
  width: min(100%, 250px);
  height: auto;
  z-index: 1;
}

.avatar-face-layer {
  z-index: 2;
}

.avatar-accessory-layer {
  z-index: 3;
}

.avatar-accessory-image {
  position: absolute;
  height: auto;
}

.avatar-accessory-image-hatt {
  top: 10%;
  left: 50%;
  width: min(48%, 138px);
  transform: translateX(-50%);
}

.avatar-preview-name {
  margin: 0;
  text-align: center;
  font-size: clamp(1.8rem, 3vw, 2.8rem);
  color: var(--color-ink-strong);
}

.avatar-preview-hint {
  margin: 0.25rem 0 0;
  text-align: center;
  font-size: 0.95rem;
  color: var(--color-ink-soft);
}

.avatar-preview-hint-button {
  display: flex;
  width: 100%;
  align-items: center;
  justify-content: center;
  min-height: 1.65rem;
  background: rgba(255, 255, 255, 0.72);
  border: 1px solid rgba(0, 0, 0, 0.08);
  border-radius: 0.45rem;
  cursor: pointer;
  font: inherit;
  line-height: 1.3;
  padding: 0.32rem 0.6rem;
  transition:
    background-color 0.15s ease,
    border-color 0.15s ease;
}

.avatar-preview-hint-button:hover {
  background: rgba(255, 255, 255, 0.9);
  border-color: rgba(0, 0, 0, 0.14);
}

.avatar-display-name-input {
  display: block;
  width: 100%;
  margin-top: 0.55rem;
  border: 1px solid var(--color-surface-frame);
  border-radius: 0.45rem;
  padding: 0.55rem 0.7rem;
  font: inherit;
  color: var(--color-ink-strong);
  background: var(--color-white);
}

@media (max-width: 980px) {
  .avatar-editor-layout {
    grid-template-columns: 1fr;
  }

  .avatar-preview-column {
    order: -1;
  }
}

@media (max-width: 700px) {
  .avatar-editor-content {
    padding: 4.2rem 0.75rem calc(124px + 1rem);
  }

  .avatar-editor-actions {
    margin-bottom: 1rem;
  }

  .avatar-options-header {
    padding: 0.85rem 0.85rem 0;
  }

  .avatar-tabs {
    padding: 0.6rem 0.6rem 0;
  }

  .avatar-options-body {
    padding: 1rem;
    min-height: auto;
  }

  .avatar-preview-card {
    padding-inline: 0.85rem;
  }

  .avatar-tape {
    width: 82px;
    height: 15px;
  }

  .avatar-tape-left {
    left: -1rem;
  }

  .avatar-tape-right {
    right: -1rem;
  }
}
</style>
