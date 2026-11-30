<!-- 独立编辑页框架：页头（返回、标题）、表单区、底部固定操作栏 -->
<template>
  <div class="edit-page">
    <div class="edit-head">
      <ElButton text @click="emit('back')">
        <ArtSvgIcon icon="ri:arrow-left-line" class="mr-1" />返回列表
      </ElButton>
      <h2>{{ title }}</h2>
      <ElTag v-if="dirty" type="warning" size="small" effect="plain">未保存</ElTag>
    </div>
    <ElCard v-loading="!!loading" class="edit-body" shadow="never">
      <slot />
    </ElCard>
    <div class="edit-actions">
      <ElButton @click="emit('back')">取消</ElButton>
      <ElButton type="primary" :loading="saving" @click="emit('save')">保存</ElButton>
    </div>
  </div>
</template>

<script setup lang="ts">
  defineOptions({ name: 'EditPage' })

  defineProps<{ title: string; loading?: boolean; saving?: boolean; dirty?: boolean }>()
  const emit = defineEmits<{ (e: 'back'): void; (e: 'save'): void }>()
</script>

<style scoped lang="scss">
  .edit-head {
    display: flex;
    gap: 12px;
    align-items: center;
    margin-bottom: 12px;

    h2 {
      font-size: 18px;
      font-weight: 600;
      color: var(--art-gray-900);
    }
  }

  .edit-body {
    :deep(.el-card__body) {
      padding: 24px 32px 8px;
    }

    :deep(.el-form) {
      max-width: 1100px;
    }
  }

  .edit-actions {
    position: sticky;
    bottom: 0;
    z-index: 10;
    display: flex;
    gap: 12px;
    justify-content: flex-end;
    padding: 12px 24px;
    margin-top: 12px;
    background: var(--default-box-color);
    border: 1px solid var(--art-card-border);
    border-radius: calc(var(--custom-radius) + 2px);
    box-shadow: 0 -4px 12px rgb(0 0 0 / 4%);
  }
</style>
