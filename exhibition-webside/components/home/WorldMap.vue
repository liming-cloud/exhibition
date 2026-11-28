<template>
  <div ref="chartContainer" class="w-full h-[260px] sm:h-[360px] lg:h-[440px]"></div>
</template>

<script setup lang="ts">
import type { EChartsType } from 'echarts/core'
import type { CountryStat } from '~/types/exhibition'

// 有展会的国家及数量由首页传入（与下方展会项目板块共用），点击国家通知父组件筛选
const props = defineProps<{ countries: CountryStat[]; selected: number | null }>()
const emit = defineEmits<{ select: [countryId: number] }>()

const chartContainer = ref<HTMLElement | null>(null)
let chart: EChartsType | null = null
// 地图数据加载后才有：按国家取经纬度
const locate = shallowRef<((country: CountryStat) => [number, number] | undefined) | null>(null)

// 主色取自 CSS 变量，保证地图与页面同色
const themeColor = (shade: number) => {
  const value = getComputedStyle(document.documentElement).getPropertyValue(
    `--color-primary-${shade}`
  )
  return `rgb(${value.trim().split(/\s+/).join(',')})`
}

const scatterData = computed(() => {
  const at = locate.value
  if (!at) return []
  return props.countries.flatMap(c => {
    const point = at(c)
    return point
      ? [{ name: c.countryName, countryId: c.id, value: [...point, c.exhibitionCount] }]
      : []
  })
})

// 颜色每次渲染时从当前配色读取；选中的国家用深色加粗边框
const render = () => {
  chart?.setOption({
    series: [
      {
        itemStyle: { color: themeColor(500) },
        data: scatterData.value.map(item =>
          item.countryId === props.selected
            ? { ...item, itemStyle: { color: themeColor(700), borderWidth: 3 } }
            : item
        )
      }
    ]
  })
}

let observer: IntersectionObserver | undefined
let unmounted = false

// echarts 和地图数据在地图快进入视口时才下载
const start = async () => {
  let map
  try {
    map = await import('~/utils/worldMap').then(m => m.loadWorldMap())
  } catch (error) {
    console.error('Failed to load world map:', error)
    return
  }
  if (unmounted || !chartContainer.value) return
  chart = map.init(chartContainer.value)
  chart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: (p: any) => (p.data ? `${p.name}：${p.data.value[2]} 场展会<br/>点击查看` : '')
    },
    geo: {
      map: 'world',
      roam: false,
      zoom: 1.15,
      center: [15, 22],
      silent: true,
      itemStyle: { areaColor: '#e5e7eb', borderColor: '#ffffff', borderWidth: 0.6 },
      regions: [{ name: 'Antarctica', itemStyle: { opacity: 0 } }]
    },
    series: [
      {
        type: 'scatter',
        coordinateSystem: 'geo',
        symbolSize: (val: number[]) => Math.min(14 + val[2] * 4, 34),
        itemStyle: { borderColor: '#fff', borderWidth: 1.5 },
        label: {
          show: true,
          formatter: (p: any) => p.data.value[2],
          color: '#fff',
          fontSize: 11,
          fontWeight: 'bold'
        },
        emphasis: { scale: 1.2 },
        data: []
      }
    ]
  })
  chart.on('click', (p: any) => {
    if (typeof p.data?.countryId === 'number') emit('select', p.data.countryId)
  })
  locate.value = map.locate
  render()
  const missing = props.countries
    .filter(c => !map.locate(c))
    .map(c => `${c.countryName}(${c.countryCode})`)
  if (missing.length) console.warn('以下国家找不到地图位置，未在地图上显示：', missing.join('、'))
}

const onResize = () => chart?.resize()
onMounted(() => {
  if (!chartContainer.value) return
  observer = new IntersectionObserver(
    entries => {
      if (!entries.some(e => e.isIntersecting)) return
      observer?.disconnect()
      start()
    },
    { rootMargin: '200px' }
  )
  observer.observe(chartContainer.value)
  window.addEventListener('resize', onResize)
})
onUnmounted(() => {
  unmounted = true
  observer?.disconnect()
  window.removeEventListener('resize', onResize)
  chart?.dispose()
  chart = null
})

watch([scatterData, () => props.selected], render)
</script>
