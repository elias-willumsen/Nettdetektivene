<script setup lang="ts">
import { computed } from 'vue'
import type { AvatarGender } from '@/api/avatarService'
import {
  getAccessoryDefinition,
  getAvatarLayers,
  isMaskLayer,
  type AvatarColors,
  type MaskLayerDefinition,
} from './avatarFigureConfig'

const props = defineProps<{
  gender: AvatarGender
  colors: AvatarColors
  equippedAccessoryKey: string | null
}>()

const currentAvatarLayers = computed(() => getAvatarLayers(props.gender))
const equippedAccessory = computed(() => getAccessoryDefinition(props.equippedAccessoryKey))

function maskLayerStyle(layer: MaskLayerDefinition) {
  return {
    backgroundColor: props.colors[layer.colorCategory],
    maskImage: `url("${layer.image}")`,
    WebkitMaskImage: `url("${layer.image}")`,
    maskRepeat: 'no-repeat',
    WebkitMaskRepeat: 'no-repeat',
    maskPosition: 'center',
    WebkitMaskPosition: 'center',
    maskSize: '100% 100%',
    WebkitMaskSize: '100% 100%',
  }
}
</script>

<template>
  <div class="avatar-figure">
    <template v-for="layer in currentAvatarLayers" :key="layer.key">
      <div
        v-if="isMaskLayer(layer)"
        class="avatar-layer avatar-mask-layer"
        :class="layer.className"
        :style="maskLayerStyle(layer)"
      ></div>
      <img
        v-else
        :src="layer.image"
        alt=""
        class="avatar-layer avatar-image-layer"
        :class="layer.className"
      />
    </template>

    <img
      v-if="equippedAccessory"
      :src="equippedAccessory.image"
      alt=""
      class="avatar-layer avatar-accessory-image"
      :class="equippedAccessory.previewClass"
    />
  </div>
</template>

<style scoped>
.avatar-figure {
  position: relative;
  width: 100%;
  aspect-ratio: 501 / 800;
  height: auto;
}

.avatar-layer {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.avatar-mask-layer {
  background-repeat: no-repeat;
}

.avatar-image-layer,
.avatar-accessory-image {
  object-fit: fill;
}

.avatar-layer-skin {
  z-index: 1;
}

.avatar-layer-clothes {
  z-index: 2;
}

.avatar-layer-hair {
  z-index: 3;
}

.avatar-layer-eyes {
  z-index: 4;
}

.avatar-layer-eyebrows,
.avatar-layer-eyelashes,
.avatar-layer-mouth {
  z-index: 5;
}

.avatar-layer-pipe {
  z-index: 6;
}

.avatar-layer-lupe {
  z-index: 7;
}

.avatar-accessory-image {
  z-index: 8;
}

.avatar-accessory-full-frame {
  inset: 0;
}

.avatar-accessory-top-hat {
  top: 6%;
  left: 50%;
  width: 43%;
  height: auto;
  transform: translateX(-50%);
}

.avatar-accessory-detective-hat {
  inset: 0;
  top: 3%;
}

.avatar-accessory-pirate-hat {
  inset: 0;
  top: -6%;
}

.avatar-accessory-medal {
  inset: auto;
  top: 39%;
  left: 50%;
  width: 19%;
  height: auto;
  transform: translateX(-50%);
  z-index: 5;
}
</style>