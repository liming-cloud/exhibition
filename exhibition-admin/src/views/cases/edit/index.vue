<!-- 新增 / 编辑案例 -->
<template>
  <ArticleEdit label="案例" list-path="/content/cases" :load="getCases" :add="addCases" :update="updateCases" />
</template>

<script setup lang="ts">
  import ArticleEdit from '@/components/business/article-edit/index.vue'
  import { addCases, getCases, updateCases } from '@/api/cases'

  defineOptions({ name: 'CasesEdit' })
</script>
