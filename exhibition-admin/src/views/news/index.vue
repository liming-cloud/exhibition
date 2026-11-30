<!-- 市场资讯列表 -->
<template>
  <ArticleList label="资讯" edit-path="/content/news/edit" :list="listInformation" :remove="deleteInformation" />
</template>

<script setup lang="ts">
  import ArticleList from '@/components/business/article-list/index.vue'
  import { deleteInformation, listInformation } from '@/api/information'

  defineOptions({ name: 'News' })
</script>
