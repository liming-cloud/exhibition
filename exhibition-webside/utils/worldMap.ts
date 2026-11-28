// 首页世界地图用的 echarts 与地图数据。只由 components/home/WorldMap.vue 动态 import，其他页面不会下载
import { init, registerMap, use } from 'echarts/core'
import { ScatterChart } from 'echarts/charts'
import { GeoComponent, TooltipComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { countryCoordinates } from '~/constants/countryCoordinates'

use([ScatterChart, GeoComponent, TooltipComponent, CanvasRenderer])

type Point = [number, number]
type Geometry = { type: 'Polygon' | 'MultiPolygon'; coordinates: any }

// 面积最大的一块多边形的外环质心：多岛、带海外领地的国家取本土
const centerOf = (geometry: Geometry): Point => {
  const polygons: number[][][][] =
    geometry.type === 'Polygon' ? [geometry.coordinates] : geometry.coordinates
  let best: Point = [0, 0]
  let max = 0
  for (const [ring] of polygons) {
    let area = 0
    let x = 0
    let y = 0
    for (let i = 0, j = ring.length - 1; i < ring.length; j = i++) {
      const k = ring[j][0] * ring[i][1] - ring[i][0] * ring[j][1]
      area += k
      x += (ring[j][0] + ring[i][0]) * k
      y += (ring[j][1] + ring[i][1]) * k
    }
    if (Math.abs(area) > max) {
      max = Math.abs(area)
      best = [x / (3 * area), y / (3 * area)]
    }
  }
  return best
}

const load = async () => {
  const { default: world } = await import('~/public/json/world.json')
  registerMap('world', world as any)
  const byCode = new Map<string, Point>()
  for (const feature of world.features) {
    const code = feature.properties.iso_a2
    if (code && code !== '-99') byCode.set(code, centerOf(feature.geometry))
  }
  // 手写坐标表里有的国家用表里校准过的位置（如中国取北京），其余按 countryCode 取国土中心
  const locate = (country: { countryName: string; countryCode: string }): Point | undefined =>
    countryCoordinates[country.countryName]?.coordinates ??
    byCode.get(country.countryCode?.toUpperCase())
  return { init, locate }
}

let loaded: ReturnType<typeof load> | undefined
export const loadWorldMap = () => (loaded ??= load())
