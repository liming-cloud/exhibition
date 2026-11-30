<!-- 案例列表 -->
<template>
  <ArticleList label="案例" edit-path="/content/cases/edit" :list="listCases" :remove="deleteCases" />
</template>

<script setup lang="ts">
  import ArticleList from '@/components/business/article-list/index.vue'
  import { deleteCases, listCases } from '@/api/cases'

  defineOptions({ name: 'Cases' })
</script>
