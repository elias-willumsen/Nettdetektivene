<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import AvatarFigure from '@/components/avatar/AvatarFigure.vue'
import { useHelpStore } from '@/stores/helpStore'
import {
  accessoryCatalog,
  colorOptionMap,
  defaultColors,
  type AccessoryDefinition,
  type AccessoryId,
  type AvatarCategory,
  type ColorCategory,
} from '@/components/avatar/avatarFigureConfig'
import {
  avatarApi,
  type AvatarGender,
  type AvatarObjectOption,
  type AvatarResponse,
} from '@/api/avatarService'

type AccessoryOption = AvatarObjectOption & AccessoryDefinition

const categories: AvatarCategory[] = ['Hudfarge', 'Hår', 'Øyne', 'Klær', 'Tilbehør']
const genders: AvatarGender[] = ['Jente', 'Gutt']

const defaultDisplayName = localStorage.getItem('username') || 'Detektiv X'
const defaultAccessoryOptions: AccessoryOption[] = accessoryCatalog.map((option) => ({
  ...option,
  unlocked: option.availableForTesting,
  equipped: false,
}))

const selectedCategory = ref<AvatarCategory>('Hudfarge')
const selectedGender = ref<AvatarGender>('Jente')
const selectedColors = ref<Record<ColorCategory, string>>({ ...defaultColors })
const equippedAccessory = ref<AccessoryId | null>(null)
const displayName = ref(defaultDisplayName)
const isEditingName = ref(false)
const accessoryOptions = ref<AccessoryOption[]>(defaultAccessoryOptions)
const isLoading = ref(false)
const isSaving = ref(false)
const errorMessage = ref('')
const successMessage = ref('')

const currentColorOptions = computed(() =>
  selectedCategory.value === 'Tilbehør' ? [] : colorOptionMap[selectedCategory.value],
)

const currentSelectedColor = computed(() =>
  selectedCategory.value === 'Tilbehør' ? null : selectedColors.value[selectedCategory.value],
)

function applyAvatarState(avatar: AvatarResponse) {
  const backendOptionsByKey = new Map(avatar.objects.map((option) => [option.key, option]))

  selectedGender.value = avatar.gender === 'Gutt' ? 'Gutt' : 'Jente'
  selectedColors.value = {
    Hudfarge: avatar.skinColor || defaultColors.Hudfarge,
    Hår: avatar.hairColor || defaultColors.Hår,
    Øyne: avatar.eyeColor || defaultColors.Øyne,
    Klær: avatar.clothingColor || defaultColors.Klær,
  }
  displayName.value = avatar.displayName || defaultDisplayName
  equippedAccessory.value = avatar.equippedObjectKey
  accessoryOptions.value = accessoryCatalog.map((definition) => {
    const backendOption = backendOptionsByKey.get(definition.key)
    return {
      ...definition,
      name: backendOption?.name || definition.name,
      unlocked: backendOption?.unlocked ?? definition.availableForTesting,
      equipped: backendOption?.equipped ?? false,
    }
  })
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
  if (selectedCategory.value === 'Tilbehør') {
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

function startEditingName() {
  isEditingName.value = true
}

const helpStore = useHelpStore()

onMounted(() => {
  helpStore.setHelpContent({
    title: 'Min avatar',
    text: 'Her kan du lage og endre avataren din. Velg kjønn, farger og tilbehør, og trykk Lagre når du er fornøyd. Noe tilbehør kan være låst til du får det senere.',
    buttonColor: '#ffa11c',
    backgroundColor: '#fff8cf',
  })

  void loadAvatar()
})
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
            <div v-if="selectedCategory === 'Tilbehør'" class="object-grid">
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
                <img :src="option.image" :alt="option.name" class="object-option-image" />
                <span class="object-option-label">{{ option.name }}</span>
                <span v-if="!option.unlocked" class="object-option-state">Låst</span>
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
                <div class="avatar-figure-shell">
                  <AvatarFigure
                    :gender="selectedGender"
                    :colors="selectedColors"
                    :equipped-accessory-key="equippedAccessory"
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
  width: min(100%, 92px);
  height: 90px;
  object-fit: contain;
}

.object-option-label {
  font-size: 0.95rem;
  color: var(--color-ink-strong);
}

.object-option-state {
  font-size: 0.82rem;
  color: var(--color-ink-soft);
}

.avatar-preview-column {
  display: flex;
  justify-content: center;
}

.avatar-preview-card {
  position: relative;
  width: min(100%, 410px);
  padding: 0.72rem 0.72rem 0.65rem;
}

.avatar-tape {
  position: absolute;
  top: 0.3rem;
  width: 82px;
  height: 15px;
  opacity: 0.9;
}

.avatar-tape-left {
  left: -1.85rem;
  transform: rotate(-32deg);
}

.avatar-tape-right {
  right: -1.85rem;
  transform: rotate(32deg);
}

.avatar-preview-frame {
  aspect-ratio: 1 / 0.88;
  margin-bottom: 0.5rem;
  padding: 0.55rem;
}

.avatar-stage {
  display: flex;
  align-items: flex-end;
  justify-content: center;
  width: 100%;
  height: 100%;
}

.avatar-figure-shell {
  width: min(100%, 220px);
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

  .avatar-options-body {
    min-height: 310px;
    padding: 1rem;
  }

  .object-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 0.95rem;
  }

  .avatar-preview-card {
    width: min(100%, 360px);
  }

  .avatar-tape {
    width: 70px;
    height: 13px;
  }

  .avatar-tape-left {
    left: -1.5rem;
  }

  .avatar-tape-right {
    right: -1.5rem;
  }

  .avatar-figure-shell {
    width: min(100%, 195px);
  }
}
</style>