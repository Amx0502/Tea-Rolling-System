<template>
  <div class="record-page">
    <!-- 页面横幅 -->
    <div class="page-header">
      <div class="header-text">
        <h1>
          <el-icon size="28" color="#fff"><Document /></el-icon>
          生产记录
        </h1>
        <p>Tea Production Process Records</p>
      </div>
      <div class="header-desc">
        查看和管理茶叶揉捻生产的历史记录，<br>
        支持详情查看与参数对比分析。
      </div>
    </div>

    <!-- 搜索条件 -->
    <el-card class="tea-card" style="margin-bottom:20px">
      <template #header>
        <div style="display:flex;align-items:center;gap:8px">
          <el-icon size="18" color="#2e7d32"><Search /></el-icon>
          <span style="font-weight:600;color:#1b5e20">条件筛选</span>
        </div>
      </template>
      <el-form :model="query" label-width="80px">
        <el-row :gutter="16">
          <el-col :span="6">
            <el-form-item label="茶类">
              <el-select v-model="query.categoryId" placeholder="全部" clearable style="width:100%" @change="query.varietyId = null">
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="品种">
              <el-select v-model="query.varietyId" placeholder="全部" clearable style="width:100%" :disabled="!query.categoryId">
                <el-option v-for="v in filterVarieties" :key="v.id" :label="v.name" :value="v.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="设备">
              <el-select v-model="query.equipmentId" placeholder="全部" clearable style="width:100%">
                <el-option v-for="e in equipments" :key="e.id" :label="e.model" :value="e.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="产地">
              <el-select v-model="query.originId" placeholder="全部" clearable style="width:100%">
                <el-option v-for="o in origins" :key="o.id" :label="o.name" :value="o.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="6">
            <el-form-item label="叶龄">
              <el-select v-model="query.leafAge" placeholder="全部" clearable style="width:100%">
                <el-option label="嫩叶" value="嫩叶" />
                <el-option label="中老叶" value="中老叶" />
                <el-option label="老叶" value="老叶" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="日期">
              <el-date-picker v-model="query.processDate" type="date" placeholder="全部" clearable style="width:100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item>
              <el-button type="primary" class="tea-btn-primary" @click="handleQuery">
                <el-icon><Search /></el-icon> 查询
              </el-button>
              <el-button @click="resetQuery">重置</el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- 生产记录卡片 -->
    <el-card class="tea-card">
      <template #header>
        <div style="display:flex;align-items:center;gap:8px">
          <el-icon size="18" color="#2e7d32"><Clock /></el-icon>
          <span style="font-weight:600;color:#1b5e20">历史生产记录</span>
          <el-button
            v-if="selectedRecords.length === 2"
            type="primary"
            size="small"
            class="tea-btn-primary"
            style="margin-left:auto"
            @click="openCompare"
          >
            <el-icon><Switch /></el-icon> 对比选中记录
          </el-button>
          <span v-else style="margin-left:auto;font-size:12px;color:#90a4ae">
            勾选两行记录可进行参数对比
          </span>
        </div>
      </template>
      <el-table
        :data="list"
        border
        class="data-table"
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="45" align="center" :selectable="selectable" />
        <el-table-column prop="id" label="ID" width="55" align="center" />
        <el-table-column prop="categoryName" label="茶类" width="80" />
        <el-table-column prop="varietyName" label="品种" width="90" />
        <el-table-column prop="equipmentModel" label="设备" width="95" />
        <el-table-column prop="originName" label="产地" width="95" />
        <el-table-column prop="leafAge" label="叶龄" width="75" />
        <el-table-column prop="teaWeight" label="投茶量" width="85" align="center">
          <template #default="scope">{{ scope.row.teaWeight }}kg</template>
        </el-table-column>
        <el-table-column prop="moistureContent" label="含水率" width="80" align="center">
          <template #default="scope">{{ scope.row.moistureContent }}%</template>
        </el-table-column>
        <el-table-column prop="processDate" label="日期" width="110" />
        <el-table-column prop="operator" label="操作员" width="90" />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="scope">
            <div style="display:flex;justify-content:center;align-items:center;gap:4px;white-space:nowrap">
              <el-button text size="small" type="primary" @click="openDetail(scope.row.id)">
                <el-icon><View /></el-icon> 详情
              </el-button>
              <el-button text size="small" type="danger" @click="handleDelete(scope.row.id)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="生产记录详情" width="680px" class="tea-dialog">
      <div v-if="detail" class="detail-body">
        <div class="detail-header">
          <div class="detail-tag">
            <img :src="getCatImage(detail.categoryId)" class="cat-icon-img" />
            {{ detail.categoryName }}
          </div>
          <div class="detail-info">
            <span><b>品种：</b>{{ detail.varietyName }}</span>
            <span><b>叶龄：</b>{{ detail.leafAge }}</span>
            <span><b>设备：</b>{{ detail.equipmentModel }}</span>
            <span><b>产地：</b>{{ detail.originName }}</span>
            <span><b>投茶量：</b>{{ detail.teaWeight }}kg</span>
            <span><b>含水率：</b>{{ detail.moistureContent }}%</span>
            <span><b>日期：</b>{{ detail.processDate }}</span>
            <span><b>操作员：</b>{{ detail.operator }}</span>
          </div>
        </div>
        <div v-if="detail.formulaVersion" class="traceability-card">
          <div class="detail-subtitle">优化依据与追溯信息</div>
          <div class="traceability-grid">
            <span><b>公式版本：</b>{{ detail.formulaVersion }}</span>
            <span><b>基准参数：</b>#{{ detail.baseParameterId || '-' }}</span>
            <span><b>海拔基准/输入：</b>{{ detail.baseAltitude ?? '-' }}m / {{ detail.inputAltitude ?? '-' }}m</span>
            <span><b>含水率基准/输入：</b>{{ detail.baseMoisture ?? '-' }}% / {{ detail.inputMoisture ?? '-' }}%</span>
            <span><b>海拔修正系数：</b>{{ formatFactor(detail.altitudeFactor) }}</span>
            <span><b>含水率修正系数：</b>{{ formatFactor(detail.moistureFactor) }}</span>
          </div>
        </div>
        <div class="detail-stages">
          <div class="detail-subtitle">各阶段工艺参数</div>
          <el-table :data="detail.stages" size="small" border style="width:100%">
            <el-table-column prop="stageNo" label="序号" width="55" align="center" />
            <el-table-column prop="stageName" label="阶段" min-width="100" />
            <el-table-column label="转速(r/min)" min-width="110">
              <template #default="s">
                {{ s.row.speedMin }}<span v-if="s.row.speedMax && s.row.speedMax !== s.row.speedMin">-{{ s.row.speedMax }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="duration" label="时长(min)" min-width="90" />
            <el-table-column prop="pressure" label="压力(N)" min-width="90" />
          </el-table>
        </div>
        <div v-if="detail.remark" class="detail-remark">
          <el-icon color="#ff9800"><Warning /></el-icon> {{ detail.remark }}
        </div>
      </div>
    </el-dialog>

    <!-- 对比弹窗 -->
    <el-dialog v-model="compareVisible" title="生产记录参数对比" width="90vw" class="tea-dialog">
      <div v-if="compareRecords.length === 2" class="compare-body">
        <div class="compare-grid">
          <!-- 左侧 -->
          <div class="compare-panel original-panel">
            <div class="compare-title">
              <el-icon><Document /></el-icon>
              记录 #{{ compareRecords[0].id }}
            </div>
            <div class="compare-meta">
              <div><img :src="getCatImage(compareRecords[0].categoryId)" class="cat-icon-img" /> {{ compareRecords[0].categoryName }} / {{ compareRecords[0].varietyName }} / {{ compareRecords[0].leafAge }}</div>
              <div>{{ compareRecords[0].equipmentModel }} | {{ compareRecords[0].originName }}</div>
              <div>{{ compareRecords[0].processDate }} | 含水率 {{ compareRecords[0].moistureContent }}%</div>
            </div>
            <el-table :data="compareRecords[0].stages || []" size="small" border class="compare-table">
              <el-table-column prop="stageNo" label="序号" width="50" align="center" />
              <el-table-column prop="stageName" label="阶段" min-width="110" show-overflow-tooltip />
              <el-table-column label="转速(r/min)" min-width="130">
                <template #default="s">
                  {{ s.row.speedMin }}<span v-if="s.row.speedMax && s.row.speedMax !== s.row.speedMin">-{{ s.row.speedMax }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="duration" label="时长(min)" width="90" />
              <el-table-column prop="pressure" label="压力(N)" width="90" />
            </el-table>
          </div>

          <!-- 中间箭头 -->
          <div class="compare-arrow">
            <div class="arrow-box">
              <el-icon size="24" color="#4caf50"><Switch /></el-icon>
            </div>
          </div>

          <!-- 右侧 -->
          <div class="compare-panel optimized-panel">
            <div class="compare-title">
              <el-icon><CircleCheck /></el-icon>
              记录 #{{ compareRecords[1].id }}
            </div>
            <div class="compare-meta">
              <div><img :src="getCatImage(compareRecords[1].categoryId)" class="cat-icon-img" /> {{ compareRecords[1].categoryName }} / {{ compareRecords[1].varietyName }} / {{ compareRecords[1].leafAge }}</div>
              <div>{{ compareRecords[1].equipmentModel }} | {{ compareRecords[1].originName }}</div>
              <div>{{ compareRecords[1].processDate }} | 含水率 {{ compareRecords[1].moistureContent }}%</div>
            </div>
            <el-table :data="compareRecords[1].stages || []" size="small" border class="compare-table">
              <el-table-column prop="stageNo" label="序号" width="50" align="center" />
              <el-table-column prop="stageName" label="阶段" min-width="110" show-overflow-tooltip />
              <el-table-column label="转速(r/min)" min-width="180">
                <template #default="s">
                  <span :class="getChangeClass(s.row.speedMin, getStage(compareRecords[0], s.row.stageNo)?.speedMin)">
                    {{ s.row.speedMin }}<span v-if="s.row.speedMax && s.row.speedMax !== s.row.speedMin">-{{ s.row.speedMax }}</span>
                    <el-tooltip v-if="getStage(compareRecords[0], s.row.stageNo)?.speedMin !== s.row.speedMin" :content="formatChange(s.row.speedMin, getStage(compareRecords[0], s.row.stageNo)?.speedMin)" placement="top">
                      <span class="change-tag">{{ formatChange(s.row.speedMin, getStage(compareRecords[0], s.row.stageNo)?.speedMin) }}</span>
                    </el-tooltip>
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="时长(min)" width="130">
                <template #default="s">
                  <span :class="getChangeClass(s.row.duration, getStage(compareRecords[0], s.row.stageNo)?.duration)">
                    {{ s.row.duration }}
                    <el-tooltip v-if="getStage(compareRecords[0], s.row.stageNo)?.duration !== s.row.duration" :content="formatChange(s.row.duration, getStage(compareRecords[0], s.row.stageNo)?.duration)" placement="top">
                      <span class="change-tag">{{ formatChange(s.row.duration, getStage(compareRecords[0], s.row.stageNo)?.duration) }}</span>
                    </el-tooltip>
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="压力(N)" width="130">
                <template #default="s">
                  <span :class="getChangeClass(s.row.pressure, getStage(compareRecords[0], s.row.stageNo)?.pressure)">
                    {{ s.row.pressure }}
                    <el-tooltip v-if="getStage(compareRecords[0], s.row.stageNo)?.pressure !== s.row.pressure" :content="formatChange(s.row.pressure, getStage(compareRecords[0], s.row.stageNo)?.pressure)" placement="top">
                      <span class="change-tag">{{ formatChange(s.row.pressure, getStage(compareRecords[0], s.row.stageNo)?.pressure) }}</span>
                    </el-tooltip>
                  </span>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { processRecordApi, categoryApi, equipmentApi, originApi } from '../api/api'

const list = ref([])
const selectedRecords = ref([])
const detailVisible = ref(false)
const detail = ref(null)
const compareVisible = ref(false)
const compareRecords = ref([])

// 基础数据
const categories = ref([])
const allVarieties = ref([])
const equipments = ref([])
const origins = ref([])

// 查询条件
const query = ref({ categoryId: null, varietyId: null, equipmentId: null, originId: null, leafAge: null, processDate: null })

const teaColors = ['#4caf50', '#d32f2f', '#8d6e63', '#3e2723', '#fbc02d', '#00796b']
const teaImages = { 1: '/icon/GreenTea.png', 2: '/icon/WhiteTea.png', 3: '/icon/YellowTea.png', 4: '/icon/OolongTea.png', 5: '/icon/BlackTea.png', 6: '/icon/DarkTea.png' }

function getCatColor(id) {
  return teaColors[(id - 1) % teaColors.length] || '#2e7d32'
}
function getCatImage(id) {
  return teaImages[id] || ''
}

function formatFactor(value) {
  if (value === null || value === undefined || value === '') return '-'
  const number = Number(value)
  return Number.isFinite(number) ? number.toFixed(4) : value
}

const filterVarieties = computed(() => {
  if (!query.value.categoryId) return []
  return allVarieties.value.filter(v => v.categoryId === query.value.categoryId)
})

async function loadData() {
  const res = await processRecordApi.list()
  list.value = res.data
}

async function handleQuery() {
  const condition = {}
  if (query.value.categoryId) condition.categoryId = query.value.categoryId
  if (query.value.varietyId) condition.varietyId = query.value.varietyId
  if (query.value.equipmentId) condition.equipmentId = query.value.equipmentId
  if (query.value.originId) condition.originId = query.value.originId
  if (query.value.leafAge) condition.leafAge = query.value.leafAge
  if (query.value.processDate) condition.processDate = query.value.processDate
  const res = await processRecordApi.query(condition)
  list.value = res.data
  selectedRecords.value = []
}

function resetQuery() {
  query.value = { categoryId: null, varietyId: null, equipmentId: null, originId: null, leafAge: null, processDate: null }
  loadData()
}

function handleSelectionChange(selection) {
  selectedRecords.value = selection
}

function selectable(row) {
  if (selectedRecords.value.length >= 2) {
    return selectedRecords.value.some(r => r.id === row.id)
  }
  return true
}

async function openDetail(id) {
  const res = await processRecordApi.getById(id)
  detail.value = res.data
  detailVisible.value = true
}

async function openCompare() {
  if (selectedRecords.value.length !== 2) {
    ElMessage.warning('请勾选两行记录进行对比')
    return
  }
  const [res1, res2] = await Promise.all([
    processRecordApi.getById(selectedRecords.value[0].id),
    processRecordApi.getById(selectedRecords.value[1].id)
  ])
  compareRecords.value = [res1.data, res2.data]
  compareVisible.value = true
}

function getStage(record, stageNo) {
  if (!record || !record.stages) return null
  return record.stages.find(s => s.stageNo === stageNo)
}

function getChangeClass(newVal, oldVal) {
  if (oldVal === undefined || oldVal === null || newVal === oldVal) return ''
  return newVal > oldVal ? 'value-increase' : 'value-decrease'
}

function formatChange(newVal, oldVal) {
  if (oldVal === undefined || oldVal === null || oldVal === 0) return ''
  const diff = newVal - oldVal
  const pct = ((diff / oldVal) * 100).toFixed(1)
  const sign = diff >= 0 ? '+' : ''
  return `${sign}${diff} (${sign}${pct}%)`
}

async function handleDelete(id) {
  await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
  await processRecordApi.delete(id)
  ElMessage.success('删除成功')
  loadData()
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
.record-page { padding-bottom: 40px; }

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

.data-table :deep(.el-table__header-wrapper th) { background: #f1f8e9; color: #1b5e20; font-weight: 600; }
.data-table :deep(.el-table__body-wrapper td) { padding: 10px 0; }

/* 详情弹窗 */
.detail-body { padding: 8px 0; }
.detail-header { margin-bottom: 16px; }
.detail-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  border-radius: 8px;
  background: #f1f8e9;
  color: #2c3e2c;
  font-weight: 600;
  font-size: 14px;
  margin-bottom: 10px;
}
.cat-icon-img {
  width: 22px;
  height: 22px;
  object-fit: contain;
  vertical-align: middle;
}
.detail-info {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 6px 20px;
  font-size: 13px;
  color: #424242;
}
.detail-subtitle {
  font-size: 14px; font-weight: 600; color: #1b5e20;
  margin-bottom: 8px;
}
.traceability-card {
  margin: 0 0 16px;
  padding: 12px 14px;
  border: 1px solid #c8e6c9;
  border-radius: 10px;
  background: #f6fbf3;
}
.traceability-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 6px 20px;
  font-size: 13px;
  color: #424242;
}
.detail-remark {
  margin-top: 12px;
  padding: 10px 14px;
  background: #fff8e1;
  border-radius: 8px;
  font-size: 13px;
  color: #f57c00;
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 对比布局 */
.compare-body { padding: 8px 0; }
.compare-grid {
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  gap: 16px;
  align-items: start;
}
.compare-panel {
  border-radius: 12px;
  overflow: hidden;
}
.original-panel {
  background: #fafafa;
  border: 1px solid #e0e0e0;
}
.optimized-panel {
  background: #f1f8e9;
  border: 1px solid #c8e6c9;
}
.compare-title {
  padding: 12px 16px;
  font-size: 14px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 6px;
}
.original-panel .compare-title {
  background: #f5f5f5;
  color: #616161;
  border-bottom: 1px solid #e0e0e0;
}
.optimized-panel .compare-title {
  background: #e8f5e9;
  color: #2e7d32;
  border-bottom: 1px solid #c8e6c9;
}
.compare-meta {
  padding: 10px 16px;
  font-size: 12px;
  color: #616161;
  line-height: 1.8;
  background: rgba(255,255,255,0.6);
}
.compare-arrow {
  display: flex;
  align-items: center;
  justify-content: center;
  padding-top: 60px;
}
.arrow-box {
  width: 40px; height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #2e7d32, #4caf50);
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 2px 8px rgba(46,125,50,0.3);
}

.compare-table :deep(.el-table__header-wrapper th) {
  background: #f1f8e9; color: #1b5e20; font-weight: 600;
}
.original-panel .compare-table :deep(.el-table__header-wrapper th) {
  background: #f5f5f5; color: #424242;
}
.compare-table :deep(.el-table__body-wrapper td) {
  padding: 8px 0;
}

.value-increase {
  color: #2e7d32;
  font-weight: 600;
}
.value-decrease {
  color: #d32f2f;
  font-weight: 600;
}
.change-tag {
  font-size: 11px;
  margin-left: 4px;
  padding: 1px 5px;
  border-radius: 4px;
  background: rgba(46,125,50,0.1);
  color: #2e7d32;
  white-space: nowrap;
}
.value-decrease .change-tag {
  background: rgba(211,47,47,0.1);
  color: #d32f2f;
}

@media (max-width: 900px) {
  .page-header { flex-direction: column; align-items: flex-start; gap: 16px; }
  .header-desc { text-align: left; max-width: 100%; }
  .compare-grid { grid-template-columns: 1fr; }
  .compare-arrow { display: none; }
}
</style>
