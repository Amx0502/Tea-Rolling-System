<template>
  <div class="process-page">
    <!-- 页面横幅 -->
    <div class="page-header">
      <div class="header-text">
        <h1>
          <el-icon size="28" color="#fff"><SetUp /></el-icon>
          揉捻工艺参数库
        </h1>
        <p>Tea Rolling Process Parameter Library</p>
      </div>
      <div class="header-desc">
        存储不同茶叶种类、品种、设备型号等的标准揉捻工艺参数。<br>
        支持最多5个揉捻阶段，涵盖转速、时长、压力等关键维度。
      </div>
    </div>

    <!-- 操作栏 -->
    <div style="display:flex;justify-content:flex-start;gap:10px;margin-bottom:20px">
      <el-button type="success" class="tea-btn-primary" @click="openCompareDialog">
        <el-icon><DataLine /></el-icon> 参数对比
      </el-button>
      <el-button type="primary" class="tea-btn-primary" @click="openDialog()">
        <el-icon><Plus /></el-icon> 新增参数
      </el-button>
    </div>

    <!-- 参数卡片列表 -->
    <div v-if="list.length === 0" class="empty-state">
      <el-icon size="56" color="#c8e6c9"><Box /></el-icon>
      <p>暂无工艺参数数据</p>
      <el-button type="primary" class="tea-btn-primary" @click="openDialog()">添加第一条参数</el-button>
    </div>

    <div v-else class="param-grid">
      <div v-for="item in groupedList" :key="item.groupKey" class="param-card">
        <div class="param-card-header">
          <div class="param-title-block">
            <div class="cat-badge-big">
              <img :src="getCatImage(item.categoryId)" class="cat-icon-img" />
              <span class="cat-badge-text">{{ item.categoryName }}</span>
            </div>
            <div class="variety-line">
              <span class="variety-label">品种</span>
              <span class="variety-name">{{ item.varietyName }}</span>
            </div>
          </div>
          <div class="param-actions">
            <el-button text size="small" type="primary" @click="openDialog(item.records[0])">
              <el-icon><Edit /></el-icon>
            </el-button>
            <el-button text size="small" type="danger" @click="handleDelete(item.records[0].id)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>

        <div class="param-meta">
          <div class="meta-item">
            <el-icon size="14" color="#81c784"><Calendar /></el-icon>
            <span>{{ getSelectedRecord(item).processDate }}</span>
          </div>
          <div class="meta-item">
            <el-icon size="14" color="#81c784"><Monitor /></el-icon>
            <span>{{ item.equipmentModel }}</span>
          </div>
          <div class="meta-item">
            <el-icon size="14" color="#81c784"><MapLocation /></el-icon>
            <span>{{ item.originName }}</span>
          </div>
          <div class="meta-item">
            <el-icon size="14" color="#81c784"><ScaleToOriginal /></el-icon>
            <span>{{ getSelectedRecord(item).teaWeight }}kg</span>
          </div>
          <div class="meta-item">
            <el-icon size="14" color="#81c784"><Drizzling /></el-icon>
            <span>{{ getSelectedRecord(item).moistureContent }}%</span>
          </div>
          <div class="meta-item">
            <el-icon size="14" color="#81c784"><Timer /></el-icon>
            <span>{{ getSelectedRecord(item).stageCount }}阶段 / {{ getSelectedRecord(item).totalDuration }}min</span>
          </div>
        </div>

        <!-- 阶段表格 -->
        <div class="stage-section">
          <div class="stage-header-bar">
            <div class="stage-title">揉捻阶段参数</div>
            <div v-if="item.records.length > 1" class="leaf-age-tabs">
              <div
                v-for="rec in item.records"
                :key="rec.leafAge"
                class="leaf-tab"
                :class="{ active: item.selectedLeafAge === rec.leafAge }"
                :style="item.selectedLeafAge === rec.leafAge ? { background: getCatColor(item.categoryId), color: '#fff', borderColor: getCatColor(item.categoryId) } : {}"
                @click="item.selectedLeafAge = rec.leafAge"
              >
                {{ rec.leafAge }}
              </div>
            </div>
          </div>
          <el-table :data="getSelectedRecord(item).stages" size="small" border class="stage-table" style="width:100%">
            <el-table-column prop="stageNo" label="序号" min-width="60" align="center" />
            <el-table-column prop="stageName" label="阶段" min-width="110" />
            <el-table-column label="转速(r/min)" min-width="140">
              <template #default="scope">
                {{ scope.row.speedMin }}<span v-if="scope.row.speedMax && scope.row.speedMax !== scope.row.speedMin"> - {{ scope.row.speedMax }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="duration" label="时长(min)" min-width="120" />
            <el-table-column prop="pressure" label="压力(N)" min-width="120" />
          </el-table>
        </div>

        <div v-if="getSelectedRecord(item).remark" class="param-remark">
          <el-icon size="12" color="#e6a23c"><InfoFilled /></el-icon>
          <span>{{ getSelectedRecord(item).remark }}</span>
        </div>
      </div>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑工艺参数' : '新增工艺参数'" width="780px" top="4vh" class="tea-dialog">
      <el-form :model="form" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="茶类" required>
              <el-select v-model="form.categoryId" placeholder="请选择" style="width:100%" @change="form.varietyId=''">
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品种" required>
              <el-select v-model="form.varietyId" placeholder="请选择" style="width:100%" :disabled="!form.categoryId">
                <el-option v-for="v in formCategoryVarieties" :key="v.id" :label="v.name" :value="v.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="设备" required>
              <el-select v-model="form.equipmentId" placeholder="请选择" style="width:100%">
                <el-option v-for="e in equipments" :key="e.id" :label="e.model" :value="e.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产地">
              <el-select v-model="form.originId" placeholder="请选择" style="width:100%" clearable>
                <el-option v-for="o in origins" :key="o.id" :label="o.name" :value="o.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="茶叶等级">
              <el-input v-model="form.teaGrade" placeholder="如：特级、一级" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="叶龄">
              <el-select v-model="form.leafAge" placeholder="请选择" style="width:100%">
                <el-option label="嫩叶" value="嫩叶" />
                <el-option label="中老叶" value="中老叶" />
                <el-option label="老叶" value="老叶" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="工艺日期">
              <el-date-picker v-model="form.processDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="投茶量(kg)">
              <el-input-number v-model="form.teaWeight" :min="1" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="含水率(%)">
              <el-input-number v-model="form.moistureContent" :min="0" :max="100" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>

        <el-divider>
          <span style="color:#1b5e20;font-weight:600">揉捻阶段参数（最多5阶段）</span>
        </el-divider>

        <div v-for="(stage, idx) in form.stages" :key="idx" class="stage-form-row">
          <div class="stage-index">阶段 {{ idx + 1 }}</div>
          <el-row :gutter="8">
            <el-col :span="5">
              <el-input v-model="stage.stageName" placeholder="阶段名称（如：轻揉起形）" />
            </el-col>
            <el-col :span="4">
              <el-input-number v-model="stage.speedMin" placeholder="转速min" style="width:100%" :min="0" />
            </el-col>
            <el-col :span="4">
              <el-input-number v-model="stage.speedMax" placeholder="转速max" style="width:100%" :min="0" />
            </el-col>
            <el-col :span="4">
              <el-input-number v-model="stage.duration" placeholder="时长(min)" style="width:100%" :min="0" />
            </el-col>
            <el-col :span="4">
              <el-input-number v-model="stage.pressure" placeholder="压力(N)" style="width:100%" :min="0" />
            </el-col>
            <el-col :span="3">
              <el-button type="danger" size="small" circle @click="removeStage(idx)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </el-col>
          </el-row>
        </div>

        <div style="text-align:center;margin-top:12px">
          <el-button type="primary" plain @click="addStage" :disabled="form.stages.length >= 5">
            <el-icon><Plus /></el-icon> 添加阶段
          </el-button>
          <span v-if="form.stages.length >= 5" style="color:#999;font-size:12px;margin-left:10px">已达最大阶段数</span>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" class="tea-btn-primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 参数对比对话框 -->
    <el-dialog v-model="compareVisible" title="工艺参数对比分析" width="900px" class="tea-dialog">
      <div class="compare-selectors">
        <div class="compare-item">
          <label>参数 A</label>
          <el-select v-model="compareA" placeholder="选择参数A" size="large" style="width:260px">
            <el-option-group v-for="cat in categories" :key="cat.id" :label="cat.name">
              <el-option v-for="p in list.filter(x=>x.categoryId===cat.id)" :key="p.id" :label="`${p.varietyName} | ${p.leafAge} | ${p.equipmentModel}`" :value="p.id" />
            </el-option-group>
          </el-select>
        </div>
        <div class="vs-badge">VS</div>
        <div class="compare-item">
          <label>参数 B</label>
          <el-select v-model="compareB" placeholder="选择参数B" size="large" style="width:260px">
            <el-option-group v-for="cat in categories" :key="cat.id" :label="cat.name">
              <el-option v-for="p in list.filter(x=>x.categoryId===cat.id)" :key="p.id" :label="`${p.varietyName} | ${p.leafAge} | ${p.equipmentModel}`" :value="p.id" />
            </el-option-group>
          </el-select>
        </div>
      </div>

      <div v-if="compareA && compareB" class="compare-content">
        <div class="compare-summary">
          <div class="summary-card" :style="{borderColor: getCatColor(compareAData.categoryId)}">
            <h4 :style="{color: getCatColor(compareAData.categoryId)}">{{ compareAData.varietyName }} {{ compareAData.leafAge }}</h4>
            <p>{{ compareAData.categoryName }} | {{ compareAData.equipmentModel }}</p>
            <p>阶段数: {{ compareAData.stageCount }} | 总时长: {{ compareAData.totalDuration }}min</p>
          </div>
          <div class="summary-card" :style="{borderColor: getCatColor(compareBData.categoryId)}">
            <h4 :style="{color: getCatColor(compareBData.categoryId)}">{{ compareBData.varietyName }} {{ compareBData.leafAge }}</h4>
            <p>{{ compareBData.categoryName }} | {{ compareBData.equipmentModel }}</p>
            <p>阶段数: {{ compareBData.stageCount }} | 总时长: {{ compareBData.totalDuration }}min</p>
          </div>
        </div>

        <el-table :data="compareStageData" border style="margin-top:16px">
          <el-table-column prop="stageName" label="阶段" width="120" />
          <el-table-column :label="compareAData.varietyName + ' ' + compareAData.leafAge">
            <template #default="scope">
              <span :style="{color: getCatColor(compareAData.categoryId), fontWeight:600}">
                {{ scope.row.aSpeed }}r/min | {{ scope.row.aDuration }}min | {{ scope.row.aPressure }}N
              </span>
            </template>
          </el-table-column>
          <el-table-column :label="compareBData.varietyName + ' ' + compareBData.leafAge">
            <template #default="scope">
              <span :style="{color: getCatColor(compareBData.categoryId), fontWeight:600}">
                {{ scope.row.bSpeed }}r/min | {{ scope.row.bDuration }}min | {{ scope.row.bPressure }}N
              </span>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div v-else style="text-align:center;color:#999;padding:40px">
        请选择两个参数进行对比
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { processParamApi, categoryApi, equipmentApi, originApi } from '../api/api'

const list = ref([])
const groupedList = ref([])
const categories = ref([])
const allVarieties = ref([])
const equipments = ref([])
const origins = ref([])

const dialogVisible = ref(false)
const form = ref({ id: null, categoryId: '', varietyId: '', equipmentId: '', originId: '', teaGrade: '', leafAge: '', teaWeight: 10, moistureContent: 70, processDate: '', remark: '', stages: [] })

const compareVisible = ref(false)
const compareA = ref(null)
const compareB = ref(null)

const teaColors = ['#4caf50', '#d32f2f', '#8d6e63', '#3e2723', '#fbc02d', '#00796b']
const teaIcons = ['Sunny', 'PartlyCloudy', 'Sunrise', 'Moon', 'Sunset', 'Cloudy']
const teaImages = { 1: '/icon/GreenTea.png', 2: '/icon/WhiteTea.png', 3: '/icon/YellowTea.png', 4: '/icon/OolongTea.png', 5: '/icon/BlackTea.png', 6: '/icon/DarkTea.png' }

const formCategoryVarieties = computed(() => {
  if (!form.value.categoryId) return []
  return allVarieties.value.filter(v => v.categoryId === form.value.categoryId)
})

const compareAData = computed(() => list.value.find(p => p.id === compareA.value) || {})
const compareBData = computed(() => list.value.find(p => p.id === compareB.value) || {})

const compareStageData = computed(() => {
  const a = compareAData.value
  const b = compareBData.value
  if (!a.stages || !b.stages) return []
  const maxLen = Math.max(a.stages.length, b.stages.length)
  const result = []
  for (let i = 0; i < maxLen; i++) {
    const as = a.stages[i] || {}
    const bs = b.stages[i] || {}
    result.push({
      stageName: as.stageName || bs.stageName || `阶段${i+1}`,
      aSpeed: as.speedMin ? (as.speedMax && as.speedMax !== as.speedMin ? `${as.speedMin}-${as.speedMax}` : as.speedMin) : '-',
      aDuration: as.duration || '-',
      aPressure: as.pressure || '-',
      bSpeed: bs.speedMin ? (bs.speedMax && bs.speedMax !== bs.speedMin ? `${bs.speedMin}-${bs.speedMax}` : bs.speedMin) : '-',
      bDuration: bs.duration || '-',
      bPressure: bs.pressure || '-',
    })
  }
  return result
})

function getCatColor(id) {
  return teaColors[(id - 1) % teaColors.length] || '#2e7d32'
}
function getCatIcon(id) {
  return teaIcons[(id - 1) % teaIcons.length] || 'Sunny'
}
function getCatImage(id) {
  return teaImages[id] || ''
}

function getSelectedRecord(item) {
  return item.records.find(r => r.leafAge === item.selectedLeafAge) || item.records[0]
}

async function loadData() {
  const res = await processParamApi.list({})
  list.value = res.data
  // 按 品种+设备+产地 分组聚合
  const map = new Map()
  for (const item of res.data) {
    const key = `${item.categoryId}-${item.varietyId}-${item.equipmentId}-${item.originId}`
    if (!map.has(key)) {
      map.set(key, {
        groupKey: key,
        categoryId: item.categoryId,
        categoryName: item.categoryName,
        varietyId: item.varietyId,
        varietyName: item.varietyName,
        equipmentId: item.equipmentId,
        equipmentModel: item.equipmentModel,
        originId: item.originId,
        originName: item.originName,
        records: [],
        selectedLeafAge: null
      })
    }
    map.get(key).records.push(item)
  }
  // 每个分组默认选中第一个叶龄，叶龄排序：嫩叶 > 中老叶 > 老叶
  const ageOrder = { '嫩叶': 1, '中老叶': 2, '老叶': 3 }
  for (const g of map.values()) {
    g.records.sort((a, b) => (ageOrder[a.leafAge] || 99) - (ageOrder[b.leafAge] || 99))
    g.selectedLeafAge = g.records[0].leafAge
  }
  groupedList.value = Array.from(map.values())
}

function openDialog(row = null) {
  if (row) {
    form.value = {
      id: row.id, categoryId: row.categoryId, varietyId: row.varietyId,
      equipmentId: row.equipmentId, originId: row.originId,
      teaGrade: row.teaGrade, leafAge: row.leafAge,
      teaWeight: row.teaWeight, moistureContent: row.moistureContent,
      processDate: row.processDate, remark: row.remark,
      stages: row.stages ? row.stages.map(s => ({ ...s })) : []
    }
  } else {
    form.value = { id: null, categoryId: '', varietyId: '', equipmentId: '', originId: '', teaGrade: '', leafAge: '', teaWeight: 10, moistureContent: 70, processDate: '', remark: '', stages: [] }
  }
  dialogVisible.value = true
}

function addStage() {
  if (form.value.stages.length >= 5) return
  form.value.stages.push({ stageNo: form.value.stages.length + 1, stageName: '', speedMin: null, speedMax: null, duration: null, pressure: null })
}
function removeStage(idx) { form.value.stages.splice(idx, 1) }

async function handleSave() {
  if (!form.value.categoryId) { ElMessage.warning('请选择茶类'); return }
  if (!form.value.varietyId) { ElMessage.warning('请选择品种'); return }
  if (!form.value.equipmentId) { ElMessage.warning('请选择设备'); return }
  await processParamApi.save(form.value)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确认删除该工艺参数？', '提示', { type: 'warning' })
  await processParamApi.delete(id)
  ElMessage.success('删除成功')
  loadData()
}

function openCompareDialog() {
  compareA.value = null
  compareB.value = null
  compareVisible.value = true
}

onMounted(async () => {
  const [catRes, varRes, eqRes, orRes] = await Promise.all([
    categoryApi.list(), categoryApi.allVarieties(), equipmentApi.list(), originApi.list()
  ])
  categories.value = catRes.data
  allVarieties.value = varRes.data
  equipments.value = eqRes.data
  origins.value = orRes.data
  loadData()
})
</script>

<style scoped>
.process-page { padding-bottom: 40px; }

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

.empty-state {
  background: white; border-radius: 16px; padding: 60px;
  text-align: center; border: 1px dashed #c8e6c9;
}
.empty-state p { color: #90a4ae; margin: 16px 0; }

/* 参数卡片网格 */
.param-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}
.param-card {
  background: white; border-radius: 16px; padding: 20px;
  border: 1px solid #e8f5e9;
  box-shadow: 0 4px 16px rgba(0,0,0,0.06);
  transition: all 0.3s ease;
}
.param-card:hover { transform: translateY(-3px); box-shadow: 0 10px 28px rgba(0,0,0,0.1); border-color: #c8e6c9; }

.param-card-header {
  display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 12px;
}
.param-title-block { display: flex; flex-direction: column; gap: 6px; }
.cat-badge-big {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 6px 14px; border-radius: 10px;
  background: #f1f8e9; color: #2c3e2c; font-weight: 600; font-size: 15px;
  width: fit-content;
}
.cat-icon-img {
  width: 22px;
  height: 22px;
  object-fit: contain;
}
.variety-line {
  display: flex; align-items: center; gap: 6px; margin-top: 2px;
}
.variety-label {
  font-size: 12px; color: #90a4ae; background: #f1f8e9;
  padding: 2px 8px; border-radius: 4px;
}
.variety-name {
  font-size: 14px; color: #2c3e2c; font-weight: 600;
}
.param-actions { display: flex; gap: 4px; }

.param-meta {
  display: flex; gap: 14px; flex-wrap: wrap; margin-bottom: 14px;
  padding-bottom: 12px; border-bottom: 1px solid #f1f8e9;
}
.meta-item {
  display: flex; align-items: center; gap: 4px;
  font-size: 13px; color: #5a7d5a;
}

.stage-section { margin-top: 4px; }
.stage-table { width: 100%; }
.stage-table :deep(.el-table__header-wrapper th) { background: #f1f8e9; color: #1b5e20; font-weight: 600; }
.stage-table :deep(.el-table__body-wrapper td) { padding: 10px 0; }
.stage-header-bar {
  display: flex; align-items: center; justify-content: space-between;
  margin-bottom: 8px; flex-wrap: wrap; gap: 8px;
}
.stage-title {
  font-size: 14px; color: #1b5e20; font-weight: 600;
}
.leaf-age-tabs {
  display: flex; gap: 6px;
}
.leaf-tab {
  padding: 4px 14px; border-radius: 16px; font-size: 12px;
  background: #f1f8e9; color: #5a7d5a; border: 1px solid #e8f5e9;
  cursor: pointer; transition: all 0.25s ease; user-select: none;
}
.leaf-tab:hover {
  background: #e8f5e9; border-color: #c8e6c9;
}
.leaf-tab.active {
  font-weight: 600; box-shadow: 0 2px 8px rgba(0,0,0,0.12);
}

.param-remark {
  margin-top: 10px; padding: 8px 10px; background: #fff8e1; border-radius: 8px;
  display: flex; align-items: center; gap: 6px; font-size: 12px; color: #e6a23c;
}

/* 阶段表单 */
.stage-form-row {
  background: #f8faf8; border-radius: 10px; padding: 12px; margin-bottom: 10px;
}
.stage-index {
  font-size: 12px; color: #1b5e20; font-weight: 600; margin-bottom: 8px;
}

/* 对比 */
.compare-selectors {
  display: flex; align-items: center; gap: 20px; justify-content: center; margin-bottom: 20px;
}
.compare-item { text-align: center; }
.compare-item label { display: block; font-size: 12px; color: #5a7d5a; margin-bottom: 6px; }
.vs-badge {
  width: 40px; height: 40px; border-radius: 50%;
  background: linear-gradient(135deg, #2e7d32, #4caf50);
  color: white; display: flex; align-items: center; justify-content: center;
  font-weight: 700; font-size: 12px; margin-top: 14px;
  box-shadow: 0 4px 12px rgba(46,125,50,0.3);
}
.compare-content { margin-top: 10px; }
.compare-summary {
  display: flex; gap: 16px; justify-content: center;
}
.summary-card {
  flex: 1; max-width: 300px; background: white; border-radius: 12px; padding: 16px;
  border: 2px solid; text-align: center;
}
.summary-card h4 { font-size: 16px; margin-bottom: 6px; }
.summary-card p { font-size: 12px; color: #78909c; margin: 2px 0; }

@media (max-width: 1100px) {
  .param-grid { grid-template-columns: 1fr; }
  .page-header { flex-direction: column; align-items: flex-start; gap: 16px; }
  .header-desc { text-align: left; max-width: 100%; }
}
@media (max-width: 600px) {
  .param-meta { gap: 8px; }
  .compare-selectors { flex-direction: column; }
  .vs-badge { margin-top: 0; }
  .compare-summary { flex-direction: column; align-items: center; }
}
</style>
