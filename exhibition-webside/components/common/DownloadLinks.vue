<template>
  <!-- 资料下载链接（后台「资料下载」启用的文件）：没有文件时不渲染；文字可换行，手机上不溢出 -->
  <a
    v-for="file in downloads"
    :key="file.id"
    :href="file.href"
    :download="file.fileName"
    class="text-primary-700 hover:underline"
  >
    <i class="fas mr-1.5" :class="file.icon"></i>下载{{ file.name
    }}<span class="text-sm text-neutral-500">（{{ file.meta }}）</span>
  </a>
</template>

<script setup lang="ts">
const downloads = useDownloadFiles()
</script>
