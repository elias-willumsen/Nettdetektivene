import type { AvatarGender } from '@/api/avatarService'
import detectiveHatAccessory from '@/assets/images/avatar/accessories/detective_hat.svg'
import glassesAccessory from '@/assets/images/avatar/accessories/glasses.svg'
import medalAccessory from '@/assets/images/avatar/accessories/medal.svg'
import pirateHatAccessory from '@/assets/images/avatar/accessories/pirate_hat.svg'
import topHatAccessory from '@/assets/images/avatar/accessories/top_hat.svg'
import detectiveManClothes from '@/assets/images/avatar/man/detective_man_clothes.svg'
import detectiveManEye from '@/assets/images/avatar/man/detective_man_eye.svg'
import detectiveManHair from '@/assets/images/avatar/man/detective_man_hair 1.svg'
import detectiveManLupe from '@/assets/images/avatar/man/detective_man_lupe 1.svg'
import detectiveManMouth from '@/assets/images/avatar/man/detective_man_mouth 1.svg'
import detectiveManPipe from '@/assets/images/avatar/man/detective_man_pipe 1.svg'
import detectiveManSkin from '@/assets/images/avatar/man/detective_man_skin.svg'
import detectiveWomanClothes from '@/assets/images/avatar/woman/detective_woman_clothes.svg'
import detectiveWomanEye from '@/assets/images/avatar/woman/detective_woman_eye.svg'
import detectiveWomanEyebrows from '@/assets/images/avatar/woman/detective_woman_eyebrows 1.svg'
import detectiveWomanEyelashes from '@/assets/images/avatar/woman/detective_woman_eyelashes 1.svg'
import detectiveWomanHair from '@/assets/images/avatar/woman/detective_woman_hair 1.svg'
import detectiveWomanLupe from '@/assets/images/avatar/woman/detective_woman_lupe 1.svg'
import detectiveWomanMouth from '@/assets/images/avatar/woman/detective_woman_mouth 1.svg'
import detectiveWomanPipe from '@/assets/images/avatar/woman/detective_woman_pipe 1.svg'
import detectiveWomanSkin from '@/assets/images/avatar/woman/detective_woman_skin.svg'

export type AvatarCategory = 'Hudfarge' | 'Hår' | 'Øyne' | 'Klær' | 'Tilbehør'
export type ColorCategory = Exclude<AvatarCategory, 'Tilbehør'>
export type AccessoryId = string
export type AvatarColors = Record<ColorCategory, string>

export type MaskLayerDefinition = {
  key: string
  kind: 'mask'
  image: string
  colorCategory: ColorCategory
  className: string
}

export type ImageLayerDefinition = {
  key: string
  kind: 'image'
  image: string
  className: string
}

export type AvatarLayerDefinition = MaskLayerDefinition | ImageLayerDefinition

export type AccessoryDefinition = {
  key: AccessoryId
  name: string
  image: string
  previewClass: string
  availableForTesting: boolean
}

export const colorOptionMap: Record<ColorCategory, string[]> = {
  Hudfarge: ['#eadb9c', '#f6d347', '#d7aa4e', '#d9cdb5', '#7e652b', '#523804'],
  Hår: ['#000000', '#3d2900', '#795d25', '#d09011', '#edcc8a'],
  Øyne: ['#000000', '#29c4dc', '#1d6a28', '#2a2103'],
  Klær: ['#343434', '#5d55d2', '#c7692f', '#5a7c48', '#c24a66', '#85734a'],
}

export const defaultColors: AvatarColors = {
  Hudfarge: colorOptionMap.Hudfarge[0]!,
  Hår: colorOptionMap.Hår[0]!,
  Øyne: colorOptionMap.Øyne[0]!,
  Klær: colorOptionMap.Klær[0]!,
}

export const accessoryCatalog: AccessoryDefinition[] = [
  {
    key: 'hatt',
    name: 'Hatt',
    image: topHatAccessory,
    previewClass: 'avatar-accessory-top-hat',
    availableForTesting: false,
  },
  {
    key: 'glasses',
    name: 'Briller',
    image: glassesAccessory,
    previewClass: 'avatar-accessory-full-frame',
    availableForTesting: false,
  },
  {
    key: 'medal',
    name: 'Medalje',
    image: medalAccessory,
    previewClass: 'avatar-accessory-medal',
    availableForTesting: false,
  },
  {
    key: 'detective_hat',
    name: 'Detektivhatt',
    image: detectiveHatAccessory,
    previewClass: 'avatar-accessory-detective-hat',
    availableForTesting: true,
  },
  {
    key: 'pirate_hat',
    name: 'Pirathatt',
    image: pirateHatAccessory,
    previewClass: 'avatar-accessory-pirate-hat',
    availableForTesting: false,
  },
]

const avatarLayersByGender: Record<AvatarGender, AvatarLayerDefinition[]> = {
  Jente: [
    {
      key: 'woman-skin',
      kind: 'mask',
      image: detectiveWomanSkin,
      colorCategory: 'Hudfarge',
      className: 'avatar-layer-skin',
    },
    {
      key: 'woman-clothes',
      kind: 'mask',
      image: detectiveWomanClothes,
      colorCategory: 'Klær',
      className: 'avatar-layer-clothes',
    },
    {
      key: 'woman-hair',
      kind: 'mask',
      image: detectiveWomanHair,
      colorCategory: 'Hår',
      className: 'avatar-layer-hair',
    },
    {
      key: 'woman-eye',
      kind: 'mask',
      image: detectiveWomanEye,
      colorCategory: 'Øyne',
      className: 'avatar-layer-eyes',
    },
    {
      key: 'woman-eyebrows',
      kind: 'image',
      image: detectiveWomanEyebrows,
      className: 'avatar-layer-eyebrows',
    },
    {
      key: 'woman-eyelashes',
      kind: 'image',
      image: detectiveWomanEyelashes,
      className: 'avatar-layer-eyelashes',
    },
    {
      key: 'woman-mouth',
      kind: 'image',
      image: detectiveWomanMouth,
      className: 'avatar-layer-mouth',
    },
    {
      key: 'woman-pipe',
      kind: 'image',
      image: detectiveWomanPipe,
      className: 'avatar-layer-pipe',
    },
    {
      key: 'woman-lupe',
      kind: 'image',
      image: detectiveWomanLupe,
      className: 'avatar-layer-lupe',
    },
  ],
  Gutt: [
    {
      key: 'man-skin',
      kind: 'mask',
      image: detectiveManSkin,
      colorCategory: 'Hudfarge',
      className: 'avatar-layer-skin',
    },
    {
      key: 'man-clothes',
      kind: 'mask',
      image: detectiveManClothes,
      colorCategory: 'Klær',
      className: 'avatar-layer-clothes',
    },
    {
      key: 'man-hair',
      kind: 'mask',
      image: detectiveManHair,
      colorCategory: 'Hår',
      className: 'avatar-layer-hair',
    },
    {
      key: 'man-eye',
      kind: 'mask',
      image: detectiveManEye,
      colorCategory: 'Øyne',
      className: 'avatar-layer-eyes',
    },
    {
      key: 'man-mouth',
      kind: 'image',
      image: detectiveManMouth,
      className: 'avatar-layer-mouth',
    },
    {
      key: 'man-pipe',
      kind: 'image',
      image: detectiveManPipe,
      className: 'avatar-layer-pipe',
    },
    {
      key: 'man-lupe',
      kind: 'image',
      image: detectiveManLupe,
      className: 'avatar-layer-lupe',
    },
  ],
}

export function getAvatarLayers(gender: AvatarGender) {
  return avatarLayersByGender[gender]
}

export function getAccessoryDefinition(accessoryKey: string | null | undefined) {
  if (!accessoryKey) {
    return null
  }

  return accessoryCatalog.find((option) => option.key === accessoryKey) || null
}

export function isMaskLayer(layer: AvatarLayerDefinition): layer is MaskLayerDefinition {
  return layer.kind === 'mask'
}