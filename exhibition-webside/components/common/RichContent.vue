<template>
  <!-- 详情页正文统一渲染：清洗后台 HTML，图片懒加载并限宽，表格在自身容器内横向滚动 -->
  <div class="rich-content prose prose-neutral max-w-none break-words" v-html="content"></div>
</template>

<script setup lang="ts">
const props = defineProps<{ html?: string }>()

const content = computed(() =>
  cleanRichHtml(props.html)
    .replace(/<img(?![^>]*\bloading=)/gi, '<img loading="lazy"')
    .replace(/<table\b/gi, '<div class="rich-table"><table')
    .replace(/<\/table\s*>/gi, '</table></div>')
)
</script>

<style scoped>
/* Word 粘贴常带固定宽高，统一不超过容器宽 */
.rich-content :deep(*) {
  max-width: 100%;
}
.rich-content :deep(img) {
  height: auto !important;
}
.rich-content :deep(.rich-table) {
  overflow-x: auto;
}
.rich-content :deep(table) {
  max-width: none;
}
</style>
