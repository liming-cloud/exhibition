<!-- 富文本编辑器（WangEditor）：图片先压缩再带令牌上传；从 Word/WPS 粘贴时清洗格式 -->
<template>
  <div class="editor-wrapper">
    <Toolbar class="editor-toolbar" :editor="editorRef" mode="default" :defaultConfig="toolbarConfig" />
    <Editor
      :style="{ height, overflowY: 'hidden' }"
      v-model="modelValue"
      mode="default"
      :defaultConfig="editorConfig"
      @onCreated="onCreateEditor"
      @customPaste="handlePaste"
    />
  </div>
</template>

<script setup lang="ts">
  import '@wangeditor/editor/dist/css/style.css'
  import { onBeforeUnmount, shallowRef } from 'vue'
  import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
  import type { IDomEditor, IEditorConfig, IToolbarConfig } from '@wangeditor/editor'
  import { ElMessage } from 'element-plus'
  import { uploadFile } from '@/api/file'
  import { getImageUrl } from '@/utils/request'
  import { prepareImage } from '@/utils/image'
  import { cleanRichHtml } from '@/utils/richText'

  defineOptions({ name: 'ArtWangEditor' })

  type InsertFnType = (url: string, alt: string, href: string) => void

  const props = withDefaults(defineProps<{ height?: string; placeholder?: string }>(), {
    height: '520px',
    placeholder: '请输入内容，可直接从 Word 粘贴'
  })

  const modelValue = defineModel<string>({ required: true })

  // 编辑器实例，必须用 shallowRef
  const editorRef = shallowRef<IDomEditor>()

  // 字体由官网统一，不让选
  const toolbarConfig: Partial<IToolbarConfig> = { excludeKeys: ['fontFamily', 'group-video'] }

  const editorConfig: Partial<IEditorConfig> = {
    placeholder: props.placeholder,
    MENU_CONF: {
      uploadImage: {
        allowedFileTypes: ['image/*'],
        // 先压缩再上传（onBeforeUpload 不支持异步，所以自己上传）
        async customUpload(file: File, insertFn: InsertFnType) {
          const image = await prepareImage(file, 5)
          if (!image) return
          try {
            const res = await uploadFile(image)
            insertFn(getImageUrl(res.data), '', '')
          } catch (err) {
            ElMessage.error('上传图片失败')
            console.error('上传图片失败:', err)
          }
        }
      }
    }
  }

  const onCreateEditor = (editor: IDomEditor) => {
    editorRef.value = editor
  }

  // 从 Word/WPS 粘贴：先去掉字体字号、本机图片、脚本等再插入；纯文本、截图走默认粘贴
  const handlePaste = (
    editor: IDomEditor,
    event: ClipboardEvent,
    callback: (allow: boolean) => void
  ) => {
    const html = event.clipboardData?.getData('text/html')
    if (!html) return callback(true)
    editor.dangerouslyInsertHtml(cleanRichHtml(html))
    event.preventDefault()
    callback(false)
  }

  onBeforeUnmount(() => {
    editorRef.value?.destroy()
  })
</script>

<style lang="scss">
  @use './style';
</style>
