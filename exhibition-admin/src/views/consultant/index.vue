<template>
  <div class="consultant-container">
    <el-card class="box-card">
      <el-row :gutter="10" class="mb8" align="middle">
        <el-col :span="1.5">
          <el-button type="primary" icon="Plus" @click="handleAdd">新增</el-button>
        </el-col>
        <el-col :span="18">
          <span class="tip">显示在官网「联系我们」「关于我们」和展会详情页，排序小的在前；一个都没有时官网不显示顾问区</span>
        </el-col>
      </el-row>

      <el-table v-loading="loading" :data="consultantList" style="width: 100%" border>
        <template #empty>暂无顾问，点「新增」添加</template>
        <el-table-column prop="name" label="姓名" width="140" />
        <el-table-column prop="title" label="负责区域" show-overflow-tooltip />
        <el-table-column prop="phone" label="电话" width="160" />
        <el-table-column prop="wechat" label="微信号" width="160" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column label="操作" width="160" align="center">
          <template #default="scope: { row: Consultant }">
            <el-button type="primary" link icon="Edit" @click="handleUpdate(scope.row)">修改</el-button>
            <el-button type="danger" link icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-dialog :title="title" v-model="open" width="520px" append-to-body>
        <el-form ref="consultantRef" :model="form" :rules="rules" label-width="90px">
          <el-form-item label="姓名" prop="name">
            <el-input v-model="form.name" maxlength="50" placeholder="如：王经理" />
          </el-form-item>
          <el-form-item label="负责区域" prop="title">
            <el-input v-model="form.title" maxlength="50" placeholder="如：欧洲展会顾问" />
          </el-form-item>
          <el-form-item label="电话" prop="phone">
            <el-input v-model="form.phone" maxlength="30" placeholder="手机或座机" />
          </el-form-item>
          <el-form-item label="微信号" prop="wechat">
            <el-input v-model="form.wechat" maxlength="50" placeholder="选填" />
          </el-form-item>
          <el-form-item label="排序" prop="sort">
            <el-input-number v-model="form.sort" :min="0" :max="999" controls-position="right" />
          </el-form-item>
        </el-form>
        <template #footer>
          <div class="dialog-footer">
            <el-button type="primary" :loading="submitting" @click="submitForm">确 定</el-button>
            <el-button @click="open = false">取 消</el-button>
          </div>
        </template>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import {onMounted, reactive, ref} from 'vue'
import {ElMessage, ElMessageBox, type FormInstance} from 'element-plus'
import {addConsultant, delConsultant, listConsultant, updateConsultant} from '@/api/consultant'
import type {Consultant} from '@/types/consultant'

const loading = ref(false)
const submitting = ref(false)
const open = ref(false)
const title = ref('')
const consultantList = ref<Consultant[]>([])
const consultantRef = ref<FormInstance>()

const form = reactive<Consultant>({ id: undefined, name: '', title: '', phone: '', wechat: null, sort: 0 })

const rules = reactive({
  name: [{ required: true, message: '姓名不能为空', trigger: 'blur' }],
  title: [{ required: true, message: '负责区域不能为空', trigger: 'blur' }],
  phone: [{ required: true, message: '电话不能为空', trigger: 'blur' }],
  sort: [{ required: true, message: '排序不能为空', trigger: 'blur' }]
})

const getList = async () => {
  loading.value = true
  try {
    const res = await listConsultant()
    consultantList.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const reset = (row?: Consultant) => {
  consultantRef.value?.resetFields()
  Object.assign(form, { id: undefined, name: '', title: '', phone: '', wechat: null, sort: 0 }, row)
}

const handleAdd = () => {
  // 新顾问默认排在最后
  reset({ sort: Math.min(999, Math.max(0, ...consultantList.value.map(c => c.sort)) + 1) } as Consultant)
  title.value = '添加顾问'
  open.value = true
}

const handleUpdate = (row: Consultant) => {
  reset(row)
  title.value = '修改顾问'
  open.value = true
}

const submitForm = () => {
  consultantRef.value?.validate(async valid => {
    if (!valid) return
    submitting.value = true
    try {
      const { id, name, title, phone, wechat, sort } = form
      const data = { name, title, phone, wechat: wechat?.trim() || null, sort }
      await (id ? updateConsultant(id, data) : addConsultant(data))
      ElMessage.success('保存成功')
      open.value = false
      getList()
    } catch (error) {
      console.error(error)
    } finally {
      submitting.value = false
    }
  })
}

const handleDelete = async (row: Consultant) => {
  try {
    await ElMessageBox.confirm(`确认删除顾问「${row.name}」？删除后官网不再显示。`, '提示', { type: 'warning' })
    await delConsultant(row.id!)
    ElMessage.success('删除成功')
    getList()
  } catch (error) {
    console.error(error)
  }
}

onMounted(getList)
</script>

<style scoped>
.consultant-container {
  padding: 20px;
  background: white;
  border-radius: 4px;
}

.mb8 {
  margin-bottom: 8px;
}

.tip {
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>
