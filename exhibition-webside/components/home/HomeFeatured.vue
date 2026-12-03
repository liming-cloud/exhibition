<template>
  <!-- 重点及热门展会：后台勾选「主推」的展会（含已结束，未结束的在前），方块卡片，最多 10 个（#71） -->
  <div v-if="items.length" class="grid grid-cols-2 gap-3 sm:grid-cols-3 md:gap-4 lg:grid-cols-5">
    <NuxtLink
      v-for="e in items"
      :key="e.id"
      :to="`/exhibitions/${e.id}`"
      class="group block overflow-hidden rounded-lg border border-neutral-200 bg-white hover:border-primary-300 hover:shadow-sm transition"
    >
      <!-- 正方形：项目启用了 @tailwindcss/aspect-ratio，aspect-square 不生效，用 padding 撑高 -->
      <div class="relative pb-[100%] overflow-hidden bg-primary-50">
        <img
          v-if="e.coverUrl"
          :src="fileUrl(e.coverUrl)"
          :alt="e.name"
          loading="lazy"
          class="absolute inset-0 h-full w-full object-cover transition-transform duration-300 group-hover:scale-105"
        />
        <!-- 没有封面和图集：浅主色底 + 国家名占位（线上多数展会还没有图，避免整排大色块） -->
        <div
          v-else
          class="absolute inset-0 flex flex-col items-center justify-center gap-2 bg-gradient-to-br from-primary-50 to-primary-100 text-primary-700"
        >
          <i class="fas fa-globe-asia text-3xl opacity-60"></i>
          <span class="text-sm font-medium">{{ e.countryName }}</span>
        </div>
        <span
          v-if="isUpcoming(e)"
          class="absolute left-2 top-2 rounded bg-accent-600 px-1.5 py-0.5 text-[11px] leading-none text-white"
          >即将开始</span
        >
      </div>
      <div class="p-3">
        <p
          class="text-sm font-medium text-neutral-900 line-clamp-2 min-h-[2.5rem] group-hover:text-primary-700"
        >
          {{ e.name }}
        </p>
        <p class="mt-1 text-xs text-neutral-500 truncate">
          {{ e.countryName }} · {{ e.startDate.slice(0, 7).replace('-', '.') }}
        </p>
      </div>
    </NuxtLink>
  </div>
  <div
    v-else
    class="rounded-lg border border-dashed border-neutral-300 bg-white py-10 text-center text-neutral-500"
  >
    重点展会整理中，
    <NuxtLink to="/exhibitions" class="text-primary-600 hover:underline">查看全部展会</NuxtLink>
  </div>
</template>

<script setup lang="ts">
import type { Exhibition } from '~/types/exhibition'

defineProps<{ items: Exhibition[] }>()
</script>
