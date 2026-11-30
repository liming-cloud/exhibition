<!-- TOPEXPO Logo：full 显示完整字标，否则只显示左侧的「T」图形（方形，用于菜单收起等窄处） -->
<template>
  <div class="art-logo flex-cc shrink-0 overflow-hidden" :style="boxStyle">
    <img src="@imgs/common/logo.png" alt="TOPEXPO" :style="imgStyle" />
  </div>
</template>

<script setup lang="ts">
  defineOptions({ name: 'ArtLogo' })

  interface Props {
    /** 高度（px） */
    size?: number | string
    /** 显示完整字标 */
    full?: boolean
  }

  const props = withDefaults(defineProps<Props>(), {
    size: 32,
    full: false
  })

  // logo.png 为 600×103，左侧 0~106px 是「T」图形
  const height = computed(() => Number(props.size))
  const boxStyle = computed(() => ({
    height: `${height.value}px`,
    width: props.full ? 'auto' : `${Math.round((height.value * 106) / 103)}px`,
    justifyContent: 'flex-start'
  }))
  const imgStyle = computed(() => ({ height: `${height.value}px`, maxWidth: 'none' }))
</script>
