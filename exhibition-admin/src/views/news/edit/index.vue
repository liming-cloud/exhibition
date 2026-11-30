<!-- 新增 / 编辑市场资讯 -->
<template>
  <ArticleEdit
    label="资讯"
    list-path="/content/news"
    :load="getInformation"
    :add="addInformation"
    :update="updateInformation"
  />
</template>

<script setup lang="ts">
  import ArticleEdit from '@/components/business/article-edit/index.vue'
  import { addInformation, getInformation, updateInformation } from '@/api/information'

  defineOptions({ name: 'NewsEdit' })
</script>
