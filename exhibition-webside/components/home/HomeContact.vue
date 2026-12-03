<template>
  <!-- 首页联系方式（#71）：复用后台维护的联系信息，没填的项不显示 -->
  <div
    class="grid gap-6 rounded-lg border border-neutral-200 bg-white p-6 md:grid-cols-[1fr_auto] md:p-8"
  >
    <div>
      <ul class="grid gap-4 sm:grid-cols-2">
        <li v-for="item in items" :key="item.label" class="flex gap-3">
          <span
            class="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-primary-50 text-primary-600"
          >
            <i class="fas" :class="item.icon"></i>
          </span>
          <div class="min-w-0">
            <p class="text-xs text-neutral-500">{{ item.label }}</p>
            <a
              v-if="item.href"
              :href="item.href"
              class="mt-0.5 block font-medium text-neutral-900 break-all hover:text-primary-700"
              >{{ item.value }}</a
            >
            <p v-else class="mt-0.5 font-medium text-neutral-900">{{ item.value }}</p>
          </div>
        </li>
      </ul>
      <NuxtLink to="/contact" class="btn btn-primary btn-lg mt-6">
        联系顾问<i class="fas fa-arrow-right text-xs"></i>
      </NuxtLink>
    </div>
    <div v-if="contact.qrcode" class="flex flex-col items-center justify-center">
      <img
        :src="contact.qrcode"
        alt="微信二维码"
        class="h-32 w-32 rounded border border-neutral-200 p-1.5"
        loading="lazy"
      />
      <p class="mt-2 text-xs text-neutral-500">扫码添加微信咨询</p>
    </div>
  </div>
</template>

<script setup lang="ts">
const contact = useSiteContact()

const items = computed(() => {
  const { hotline, mobile, email, address } = contact.value
  return [
    { label: '服务热线', icon: 'fa-phone-alt', value: hotline, href: hotline && telHref(hotline) },
    { label: '手机 / 微信同号', icon: 'fa-mobile-alt', value: mobile, href: mobile && telHref(mobile) },
    { label: '邮箱', icon: 'fa-envelope', value: email, href: email && `mailto:${email}` },
    { label: '地址', icon: 'fa-map-marker-alt', value: address, href: '' }
  ].filter(item => item.value)
})
</script>
