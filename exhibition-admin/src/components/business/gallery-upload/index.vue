<!-- 多图上传：拖动排序、删除；每张先压缩再上传，值为上传接口返回的相对路径数组 -->
<template>
  <div class="gallery-upload">
    <div class="grid">
      <VueDraggable v-model="list" class="grid" :animation="150" handle=".thumb">
        <div v-for="(path, i) in list" :key="path" class="item">
          <ElImage
            :src="getImageUrl(path)"
            :preview-src-list="list.map(getImageUrl)"
            :initial-index="i"
            fit="cover"
            preview-teleported
            class="thumb"
          />
          <button type="button" class="remove" title="删除" @click="remove(i)">
            <ArtSvgIcon icon="ri:close-line" />
          </button>
        </div>
      </VueDraggable>
      <ElUpload
        v-if="list.length < max"
        :show-file-list="false"
        accept="image/*"
        multiple
        :http-request="upload"
        class="uploader"
      >
        <div v-loading="uploading > 0" class="placeholder">
          <ArtSvgIcon icon="ri:image-add-line" class="text-2xl" />
          <span>{{ list.length }} / {{ max }}</span>
        </div>
      </ElUpload>
    </div>
    <p v-if="tip" class="form-tip">{{ tip }}</p>
  </div>
</template>

<script setup lang="ts">
  import { ElMessage, type UploadRequestOptions } from 'element-plus'
  import { VueDraggable } from 'vue-draggable-plus'
  import { uploadFile } from '@/api/file'
  import { getImageUrl } from '@/utils/request'
  import { prepareImage } from '@/utils/image'

  defineOptions({ name: 'GalleryUpload' })

  const props = withDefaults(defineProps<{ max?: number; maxMb?: number; tip?: string }>(), {
    max: 12,
    maxMb: 5,
    tip: ''
  })

  // 旧展会为 null，按空列表处理，不改动表单值
  const model = defineModel<string[] | null>()
  const list = computed({
    get: () => model.value ?? [],
    set: (val: string[]) => {
      model.value = val
    }
  })
  const uploading = ref(0)

  const remove = (i: number) => {
    list.value = list.value.filter((_, j) => j !== i)
  }

  // 多选时每张各走一次；超过上限的跳过
  const upload = async ({ file }: UploadRequestOptions) => {
    if (list.value.length + uploading.value >= props.max) {
      ElMessage.warning(`最多 ${props.max} 张，多出的没有上传`)
      return
    }
    uploading.value++
    try {
      const image = await prepareImage(file, props.maxMb)
      if (!image) return
      const res = await uploadFile(image)
      list.value = [...list.value, res.data]
    } finally {
      uploading.value--
    }
  }
</script>

<style scoped lang="scss">
  .grid {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
  }

  .item,
  .uploader :deep(.el-upload) {
    position: relative;
    width: 128px;
    height: 96px;
  }

  .thumb {
    width: 100%;
    height: 100%;
    cursor: move;
    border-radius: 8px;
  }

  .remove {
    position: absolute;
    top: 4px;
    right: 4px;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 22px;
    height: 22px;
    color: #fff;
    cursor: pointer;
    background: rgb(0 0 0 / 55%);
    border-radius: 50%;
  }

  .placeholder {
    display: flex;
    flex-direction: column;
    gap: 6px;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 100%;
    font-size: 13px;
    color: var(--art-gray-500);
    cursor: pointer;
    border: 1px dashed var(--el-border-color);
    border-radius: 8px;

    &:hover {
      border-color: var(--el-color-primary);
    }
  }
</style>
