import type { FormInstance } from 'element-plus'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { ApiResponse } from '@/types/model/common'
import { useWorktabStore } from '@/store/modules/worktab'

interface Options<T extends object, F> {
  /** 列表页路径，保存或返回后回到这里 */
  listPath: string
  /** 名称，如「展会」，用于标题和提示 */
  label: string
  /** 表单（reactive） */
  form: T
  load: (id: number) => Promise<ApiResponse<Partial<T>>>
  /** 提交前整理字段 */
  toSubmit: (form: T) => F
  add: (data: F) => Promise<unknown>
  update: (id: number, data: F) => Promise<unknown>
}

/**
 * 独立编辑页：加载详情、保存后回列表并关闭本标签、有未保存的修改时离开前确认
 */
export function useEditPage<T extends object, F>(options: Options<T, F>) {
  const route = useRoute()
  const router = useRouter()
  const worktab = useWorktabStore()

  const id = computed(() => (route.params.id ? Number(route.params.id) : undefined))
  const title = computed(() => `${id.value ? '编辑' : '新增'}${options.label}`)
  const formRef = ref<FormInstance>()
  const loading = ref(false)
  const saving = ref(false)

  // 未保存检测：和加载完成时的快照比较；富文本编辑器创建时会规范化 HTML，等它稳定后再拍快照
  const snapshot = ref('')
  const serialize = () => JSON.stringify(options.form)
  const dirty = computed(() => snapshot.value !== '' && snapshot.value !== serialize())
  const markClean = () => {
    snapshot.value = ''
    setTimeout(() => (snapshot.value = serialize()), 400)
  }

  const load = async () => {
    if (id.value) {
      loading.value = true
      try {
        const res = await options.load(id.value)
        Object.assign(options.form, res.data)
      } finally {
        loading.value = false
      }
    }
    worktab.updateTabTitle(route.path, title.value)
    markClean()
  }

  const backToList = () => {
    const current = route.path
    // 离开被取消（选了「继续编辑」）时不关标签
    router.push(options.listPath).then((failure) => {
      if (!failure) worktab.removeTab(current)
    })
  }

  const save = async () => {
    if (!(await formRef.value?.validate().catch(() => false))) {
      ElMessage.warning('请检查标红的必填项')
      return
    }
    saving.value = true
    try {
      const data = options.toSubmit(options.form)
      await (id.value ? options.update(id.value, data) : options.add(data))
      snapshot.value = serialize()
      ElMessage.success('保存成功')
      backToList()
    } finally {
      saving.value = false
    }
  }

  onBeforeRouteLeave(async () => {
    if (!dirty.value) return true
    return ElMessageBox.confirm('有未保存的修改，离开后会丢失。确定离开吗？', '提示', {
      confirmButtonText: '离开',
      cancelButtonText: '继续编辑',
      type: 'warning'
    })
      .then(() => true)
      .catch(() => false)
  })

  // 关闭或刷新浏览器标签时提醒
  const beforeUnload = (e: BeforeUnloadEvent) => {
    if (dirty.value) e.preventDefault()
  }
  onMounted(() => window.addEventListener('beforeunload', beforeUnload))
  onBeforeUnmount(() => window.removeEventListener('beforeunload', beforeUnload))

  onMounted(load)

  return { id, title, formRef, loading, saving, dirty, save, backToList }
}
