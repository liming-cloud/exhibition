<!-- 单张图片上传：先压缩再带令牌上传，值为上传接口返回的相对路径 -->
<template>
  <div class="image-upload">
    <ElUpload
      :show-file-list="false"
      :accept="accept"
      :http-request="upload"
      :disabled="uploading"
      class="uploader"
      :style="{ width, height }"
    >
      <div v-loading="uploading" class="box">
        <img v-if="modelValue" :src="getImageUrl(modelValue)" alt="" />
        <div v-else class="placeholder">
          <ArtSvgIcon icon="ri:image-add-line" class="text-2xl" />
          <span>点击上传</span>
        </div>
      </div>
    </ElUpload>
    <div class="side">
      <p v-if="tip" class="tip">{{ tip }}</p>
      <ElButton v-if="modelValue && removable" link type="danger" @click="modelValue = null">移除图片</ElButton>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { ElMessage, type UploadRequestOptions } from 'element-plus'
  import { uploadFile } from '@/api/file'
  import { getImageUrl } from '@/utils/request'
  import { prepareImage } from '@/utils/image'

  defineOptions({ name: 'ImageUpload' })

  const props = withDefaults(
    defineProps<{
      /** 压缩后的大小上限（MB） */
      maxMb?: number
      width?: string
      height?: string
      tip?: string
      /** 选填时可移除 */
      removable?: boolean
      /** 允许的图片类型，如 'image/png,image/jpeg'；默认任意图片 */
      accept?: string
    }>(),
    { maxMb: 5, width: '240px', height: '135px', tip: '', removable: true, accept: 'image/*' }
  )

  const modelValue = defineModel<string | null>()
  const uploading = ref(false)

  const upload = async ({ file }: UploadRequestOptions) => {
    if (props.accept !== 'image/*' && !props.accept.split(',').includes(file.type)) {
      ElMessage.error('图片格式不支持，请换一张')
      return
    }
    const image = await prepareImage(file, props.maxMb)
    if (!image) return
    uploading.value = true
    try {
      const res = await uploadFile(image)
      modelValue.value = res.data
    } finally {
      uploading.value = false
    }
  }
</script>

<style scoped lang="scss">
  .image-upload {
    display: flex;
    gap: 16px;
    align-items: flex-end;
  }

  .uploader :deep(.el-upload) {
    width: 100%;
    height: 100%;
  }

  .box {
    width: 100%;
    height: 100%;
    overflow: hidden;
    cursor: pointer;
    border: 1px dashed var(--el-border-color);
    border-radius: 8px;
    transition: border-color 0.2s;

    &:hover {
      border-color: var(--el-color-primary);
    }

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }

  .placeholder {
    display: flex;
    flex-direction: column;
    gap: 6px;
    align-items: center;
    justify-content: center;
    height: 100%;
    font-size: 13px;
    color: var(--art-gray-500);
  }

  .side {
    display: flex;
    flex-direction: column;
    gap: 6px;
    align-items: flex-start;

    .tip {
      font-size: 12px;
      line-height: 1.6;
      color: var(--art-gray-500);
    }
  }
</style>
