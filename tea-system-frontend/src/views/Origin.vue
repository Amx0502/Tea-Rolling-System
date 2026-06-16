<template>
  <div class="origin-page">
    <!-- 页面横幅 -->
    <div class="page-header">
      <div class="header-text">
        <h1>
          <el-icon size="28" color="#fff"><MapLocation /></el-icon>
          产地信息管理
        </h1>
        <p>Tea Origin Information Management</p>
      </div>
      <div class="header-desc">
        维护茶叶产地的基本信息，<br>
        包括产地编号、所属区域、海拔高度及详细描述。
      </div>
    </div>

    <!-- 操作栏 -->
    <div style="display:flex;justify-content:flex-start;gap:10px;margin-bottom:20px">
      <el-button type="primary" class="tea-btn-primary" @click="openDialog()">
        <el-icon><Plus /></el-icon> 新增产地
      </el-button>
    </div>

    <!-- 产地列表卡片 -->
    <el-card class="tea-card">
      <template #header>
        <div style="display:flex;align-items:center;gap:8px">
          <el-icon size="18" color="#2e7d32"><List /></el-icon>
          <span style="font-weight:600;color:#1b5e20">产地列表</span>
        </div>
      </template>
      <el-table :data="list" border class="data-table" style="width: 100%">
        <el-table-column prop="id" label="ID" width="60" align="center" />
        <el-table-column prop="originId" label="产地编号" width="100" />
        <el-table-column prop="name" label="产地名称" width="120" />
        <el-table-column prop="region" label="所属区域" width="150" />
        <el-table-column prop="altitude" label="海拔(m)" width="100" align="center" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="操作" width="150" align="center">
          <template #default="scope">
            <el-button text size="small" type="primary" @click="openDialog(scope.row)">
              <el-icon><Edit /></el-icon>
            </el-button>
            <el-button text size="small" type="danger" @click="handleDelete(scope.row.id)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑产地' : '新增产地'" width="500px" class="tea-dialog">
      <el-form :model="form" label-width="100px">
        <el-form-item label="产地编号">
          <el-input v-model="form.originId" />
        </el-form-item>
        <el-form-item label="产地名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="所属区域">
          <el-input v-model="form.region" />
        </el-form-item>
        <el-form-item label="海拔(m)">
          <el-input-number v-model="form.altitude" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" class="tea-btn-primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { originApi } from '../api/api'

const list = ref([])
const dialogVisible = ref(false)
const form = ref({ id: null, originId: '', name: '', region: '', altitude: 0, description: '' })

async function loadData() {
  const res = await originApi.list()
  list.value = res.data
}

function openDialog(row = null) {
  form.value = row ? { ...row } : { id: null, originId: '', name: '', region: '', altitude: 0, description: '' }
  dialogVisible.value = true
}

async function handleSave() {
  await originApi.save(form.value)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确认删除该产地？', '提示', { type: 'warning' })
  await originApi.delete(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.origin-page { padding-bottom: 40px; }

.page-header {
  background: linear-gradient(135deg, #1b5e20 0%, #2e7d32 50%, #388e3c 100%);
  border-radius: 20px;
  padding: 36px 40px;
  margin-bottom: 24px;
  color: white;
  position: relative;
  overflow: hidden;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.page-header::before {
  content: '';
  position: absolute; top: -40%; right: -10%; width: 50%; height: 140%;
  background: radial-gradient(circle, rgba(255,255,255,0.12) 0%, transparent 60%);
  pointer-events: none;
}
.header-text { position: relative; z-index: 1; }
.header-text h1 {
  font-size: 26px; font-weight: 700; letter-spacing: 2px;
  display: flex; align-items: center; gap: 10px; margin-bottom: 6px;
}
.header-text p { font-size: 13px; opacity: 0.85; letter-spacing: 1px; }
.header-desc {
  position: relative; z-index: 1;
  font-size: 14px; line-height: 1.8; opacity: 0.9; max-width: 400px; text-align: right;
}

.tea-card { border-radius: 16px !important; border: 1px solid #e8f5e9 !important; box-shadow: 0 4px 16px rgba(46,125,50,0.06) !important; }
.tea-btn-primary { background: linear-gradient(135deg, #2e7d32, #4caf50) !important; border: none !important; border-radius: 8px !important; color: white !important; }
.tea-btn-primary:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(46,125,50,0.4) !important; }

.data-table :deep(.el-table__header-wrapper th) { background: #f1f8e9; color: #1b5e20; font-weight: 600; }
.data-table :deep(.el-table__body-wrapper td) { padding: 10px 0; }

@media (max-width: 900px) {
  .page-header { flex-direction: column; align-items: flex-start; gap: 16px; }
  .header-desc { text-align: left; max-width: 100%; }
}
</style>
