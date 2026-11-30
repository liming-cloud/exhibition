<!-- 国家选择：按大洲分组，可输入搜索；值为国家 ID -->
<template>
  <ElSelect
    v-model="modelValue"
    filterable
    clearable
    :placeholder="placeholder"
    :loading="loading"
    @change="onChange"
  >
    <ElOptionGroup v-for="group in groups" :key="group.code" :label="group.name">
      <ElOption v-for="area in group.countries" :key="area.id" :label="area.countryName" :value="area.id" />
    </ElOptionGroup>
  </ElSelect>
</template>

<script setup lang="ts">
  import { useGlobalAreas } from '@/hooks/business/useGlobalAreas'
  import type { GlobalArea } from '@/types/model/exhibition'

  defineOptions({ name: 'CountrySelect' })

  withDefaults(defineProps<{ placeholder?: string }>(), { placeholder: '选择国家，可输入搜索' })
  const emit = defineEmits<{ (e: 'select', area: GlobalArea | undefined): void }>()
  const modelValue = defineModel<number | undefined>()

  const { areas, loading } = useGlobalAreas()

  const groups = computed(() => {
    const map = new Map<string, { code: string; name: string; countries: GlobalArea[] }>()
    for (const area of areas.value) {
      if (!map.has(area.continentCode)) {
        map.set(area.continentCode, { code: area.continentCode, name: area.continentName, countries: [] })
      }
      map.get(area.continentCode)!.countries.push(area)
    }
    return [...map.values()]
  })

  const onChange = (id?: number) => emit('select', areas.value.find((a) => a.id === id))
</script>
