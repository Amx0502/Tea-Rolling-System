<template>
  <div class="equipment-page">
    <!-- 页面横幅 -->
    <div class="page-header">
      <div class="header-text">
        <h1>
          <el-icon size="28" color="#fff"><Monitor /></el-icon>
          生产设备管理
        </h1>
        <p>Tea Production Equipment Management</p>
      </div>
      <div class="header-desc">
        管理茶叶生产过程中的各类设备信息，<br>
        包括设备型号、规格参数、运行状态及购置日期。
      </div>
    </div>

    <!-- 操作栏 -->
    <div style="display:flex;justify-content:flex-start;gap:10px;margin-bottom:20px">
      <el-button type="primary" class="tea-btn-primary" @click="openDialog()">
        <el-icon><Plus /></el-icon> 新增设备
      </el-button>
    </div>

    <!-- 设备列表卡片 -->
    <el-card class="tea-card">
      <template #header>
        <div style="display:flex;align-items:center;gap:8px">
          <el-icon size="18" color="#2e7d32"><List /></el-icon>
          <span style="font-weight:600;color:#1b5e20">设备列表</span>
        </div>
      </template>
      <el-table :data="list" border class="data-table" style="width: 100%">
        <el-table-column prop="id" label="ID" width="60" align="center" />
        <el-table-column label="设备图片" width="90" align="center">
          <template #default="scope">
            <img v-if="getFacilityImage(scope.row.model)" :src="getFacilityImage(scope.row.model)" class="facility-img" alt="设备图片" />
            <span v-else style="color:#999">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="equipmentId" label="设备编号" width="100" />
        <el-table-column prop="model" label="型号" width="130" />
        <el-table-column prop="name" label="设备名称" width="150" />
        <el-table-column prop="specification" label="规格参数" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'NORMAL' ? 'success' : 'warning'">
              {{ scope.row.status === 'NORMAL' ? '正常' : '维护中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="purchaseDate" label="购置日期" width="120" />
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
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑设备' : '新增设备'" width="520px" class="tea-dialog">
      <el-form :model="form" label-width="100px">
        <el-form-item label="设备预览" v-if="getFacilityImage(form.model)">
          <img :src="getFacilityImage(form.model)" class="facility-preview" alt="设备预览" />
        </el-form-item>
        <el-form-item label="设备编号">
          <el-input v-model="form.equipmentId" />
        </el-form-item>
        <el-form-item label="型号">
          <el-input v-model="form.model" placeholder="如：YX-6CRT-35B" />
        </el-form-item>
        <el-form-item label="设备名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="规格参数">
          <el-input v-model="form.specification" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width:100%">
            <el-option label="正常" value="NORMAL" />
            <el-option label="维护中" value="MAINTENANCE" />
          </el-select>
        </el-form-item>
        <el-form-item label="购置日期">
          <el-date-picker v-model="form.purchaseDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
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
import { equipmentApi } from '../api/api'

const list = ref([])
const dialogVisible = ref(false)
const form = ref({ id: null, equipmentId: '', model: '', name: '', specification: '', status: 'NORMAL', purchaseDate: '' })

const facilityImages = {
  'YX-6CRT-25B': '/facility/YX-6CRT-25B.png',
  'YX-6CRT-35B': '/facility/YX-6CRT-35B.png',
  'YX-6CRT-40B': '/facility/YX-6CRT-40B.png',
  'YX-6CRT-45B': '/facility/YX-6CRT-45B.png',
  'YX-6CRT-55B': '/facility/YX-6CRT-55B.png',
  'YX-6CRT-65B': '/facility/YX-6CRT-65B.png',
  'YX-6CRT-75B': '/facility/YX-6CRT-75B.png',
}

function getFacilityImage(model) {
  if (!model) return ''
  // 直接匹配
  if (facilityImages[model]) return facilityImages[model]
  // 尝试提取数字部分进行模糊匹配（如 YX-6CRT-35B 等）
  const numMatch = model.match(/(\d{2,3})\s*[Bb]?/)
  if (numMatch) {
    const num = numMatch[1]
    for (const key of Object.keys(facilityImages)) {
      if (key.endsWith(num) || key.includes(num)) {
        return facilityImages[key]
      }
    }
  }
  return ''
}

async function loadData() {
  const res = await equipmentApi.list()
  list.value = res.data
}

function openDialog(row = null) {
  form.value = row ? { ...row } : { id: null, equipmentId: '', model: '', name: '', specification: '', status: 'NORMAL', purchaseDate: '' }
  dialogVisible.value = true
}

async function handleSave() {
  await equipmentApi.save(form.value)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确认删除该设备？', '提示', { type: 'warning' })
  await equipmentApi.delete(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.equipment-page { padding-bottom: 40px; }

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

.facility-img { width: 60px; height: 60px; object-fit: contain; border-radius: 8px; border: 1px solid #e0e0e0; background: #fff; }
.facility-preview { width: 160px; height: 160px; object-fit: contain; border-radius: 10px; border: 1px solid #e0e0e0; background: #fff; padding: 4px; }

@media (max-width: 900px) {
  .page-header { flex-direction: column; align-items: flex-start; gap: 16px; }
  .header-desc { text-align: left; max-width: 100%; }
}
</style>
