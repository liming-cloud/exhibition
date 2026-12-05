<template>
  <!-- 展会列表行最前面的方块（#73）：Logo 完整显示；没有 Logo 用封面裁切；都没有显示国家名占位 -->
  <div
    class="h-16 w-16 sm:h-20 sm:w-20 shrink-0 overflow-hidden rounded-md border border-neutral-200 bg-white"
  >
    <img
      v-if="exhibition.logoUrl"
      :src="fileUrl(exhibition.logoUrl)"
      :alt="`${exhibition.name} Logo`"
      loading="lazy"
      class="h-full w-full object-contain p-1"
    />
    <img
      v-else-if="exhibition.coverUrl"
      :src="fileUrl(exhibition.coverUrl)"
      :alt="exhibition.name"
      loading="lazy"
      class="h-full w-full object-cover"
    />
    <div
      v-else
      class="h-full w-full flex flex-col items-center justify-center gap-1 bg-primary-50 text-primary-700"
    >
      <i class="fas fa-globe-asia opacity-60"></i>
      <span class="px-1 text-xs leading-tight text-center line-clamp-2">{{ exhibition.countryName }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { Exhibition } from '~/types/exhibition'

defineProps<{ exhibition: Exhibition }>()
</script>
