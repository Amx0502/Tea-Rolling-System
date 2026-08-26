<template>
  <div class="query-page">
    <!-- 页面横幅 -->
    <div class="page-header">
      <div class="header-text">
        <h1>
          <el-icon size="28" color="#fff"><Search /></el-icon>
          标准工艺查询推荐
        </h1>
        <p>Tea Rolling Process Query & Recommendation</p>
      </div>
      <div class="header-desc">
        根据茶类、品种、设备、产地、叶龄等条件，<br>
        检索最匹配的揉捻工艺参数方案。
      </div>
    </div>

    <!-- 查询条件 -->
    <el-card class="tea-card" style="margin-bottom:20px">
      <template #header>
        <div style="display:flex;align-items:center;gap:8px">
          <el-icon size="18" color="#2e7d32"><Filter /></el-icon>
          <span style="font-weight:600;color:#1b5e20">查询条件</span>
        </div>
      </template>
      <el-form :inline="true" :model="query" label-width="80px">
        <el-form-item label="茶类">
          <el-select v-model="query.categoryId" placeholder="请选择" clearable style="width:140px" @change="query.varietyId = null">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id">
              <span style="display:inline-block;width:10px;height:10px;border-radius:50%;background:var(--c);margin-right:6px" :style="{'--c': getCatColor(c.id)}"></span>
              {{ c.name }}
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="品种">
          <el-select v-model="query.varietyId" placeholder="请选择" clearable style="width:140px" :disabled="!query.categoryId">
            <el-option v-for="v in filterVarieties" :key="v.id" :label="v.name" :value="v.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备">
          <el-select v-model="query.equipmentId" placeholder="请选择" clearable style="width:140px">
            <el-option v-for="e in equipments" :key="e.id" :label="e.model" :value="e.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="产地">
          <el-select v-model="query.originId" placeholder="请选择" clearable style="width:140px">
            <el-option v-for="o in origins" :key="o.id" :label="o.name" :value="o.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="叶龄">
          <el-select v-model="query.leafAge" placeholder="请选择" clearable style="width:140px">
            <el-option label="嫩叶" value="嫩叶" />
            <el-option label="中老叶" value="中老叶" />
            <el-option label="老叶" value="老叶" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
            v-model="query.processDate"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            style="width:160px"
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="tea-btn-primary" @click="handleQuery">
            <el-icon><Search /></el-icon> 查询推荐
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 查询结果 -->
    <div v-if="results.length > 0" class="result-section">
      <div class="section-bar">
        <el-icon size="20" color="#2e7d32"><List /></el-icon>
        <h2>查询结果</h2>
        <span class="section-tip">按匹配度排序，共 {{ results.length }} 条</span>
      </div>

      <div class="result-grid">
        <div v-for="(item, idx) in pagedResults" :key="item.id" class="result-card">
          <div class="result-card-header">
            <div class="result-title-block">
              <div class="match-badge">#{{ (currentPage - 1) * pageSize + idx + 1 }}</div>
              <div class="score-badge">匹配得分 {{ item.matchScore }}</div>
              <div class="cat-badge-big">
                <img :src="getCatImage(item.categoryId)" class="cat-icon-img" />
                <span>{{ item.categoryName }}</span>
              </div>
              <div class="variety-line">
                <span class="variety-label">品种</span>
                <span class="variety-name">{{ item.varietyName }}</span>
                <el-tag size="small" :type="item.leafAge === '老叶' ? 'warning' : item.leafAge === '嫩叶' ? 'success' : 'info'" style="margin-left:6px">{{ item.leafAge }}</el-tag>
              </div>
            </div>
          </div>

          <div class="result-meta">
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
              <span>{{ item.teaWeight }}kg</span>
            </div>
            <div class="meta-item">
              <el-icon size="14" color="#81c784"><Drizzling /></el-icon>
              <span>{{ item.moistureContent }}%</span>
            </div>
            <div class="meta-item">
              <el-icon size="14" color="#81c784"><Timer /></el-icon>
              <span>{{ item.stageCount }}阶段 / {{ item.totalDuration }}min</span>
            </div>
          </div>

          <div class="match-reasons" v-if="item.matchReasons?.length">
            <el-tag v-for="reason in item.matchReasons" :key="reason" size="small" effect="plain">
              {{ reason }}
            </el-tag>
          </div>

          <div class="stage-section">
            <div class="stage-title">揉捻阶段参数</div>
            <el-table :data="item.stages" size="small" border class="stage-table" style="width:100%">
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

          <div v-if="item.remark" class="result-remark">
            <el-icon size="12" color="#e6a23c"><InfoFilled /></el-icon>
            <span>{{ item.remark }}</span>
          </div>
        </div>
      </div>

      <div class="pagination-bar">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="results.length"
          layout="prev, pager, next"
          background
        />
      </div>
    </div>

    <div v-else-if="hasQueried" class="empty-state">
      <el-icon size="56" color="#c8e6c9"><Box /></el-icon>
      <p>未找到匹配的工艺参数</p>
      <span style="color:#90a4ae;font-size:13px">请尝试放宽查询条件</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { recommendApi, categoryApi, equipmentApi, originApi } from '../api/api'

const categories = ref([])
const allVarieties = ref([])
const equipments = ref([])
const origins = ref([])
const query = ref({ categoryId: null, varietyId: null, equipmentId: null, originId: null, leafAge: null, processDate: null })
const results = ref([])
const hasQueried = ref(false)
const currentPage = ref(1)
const pageSize = 4

const teaColors = ['#4caf50', '#d32f2f', '#8d6e63', '#3e2723', '#fbc02d', '#00796b']
const teaIcons = ['Sunny', 'PartlyCloudy', 'Sunrise', 'Moon', 'Sunset', 'Cloudy']
const teaImages = { 1: '/icon/GreenTea.png', 2: '/icon/WhiteTea.png', 3: '/icon/YellowTea.png', 4: '/icon/OolongTea.png', 5: '/icon/BlackTea.png', 6: '/icon/DarkTea.png' }

const filterVarieties = computed(() => {
  if (!query.value.categoryId) return allVarieties.value
  return allVarieties.value.filter(v => v.categoryId === query.value.categoryId)
})

const pagedResults = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return results.value.slice(start, start + pageSize)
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

async function handleQuery() {
  hasQueried.value = true
  currentPage.value = 1
  const res = await recommendApi.query(query.value)
  results.value = res.data.map(result => ({
    ...result.parameter,
    matchScore: result.totalScore,
    matchReasons: result.matchReasons,
    dimensionScores: result.dimensionScores,
    dateDistanceDays: result.dateDistanceDays
  }))
}

onMounted(async () => {
  const [catRes, varRes, eqRes, orRes] = await Promise.all([categoryApi.list(), categoryApi.allVarieties(), equipmentApi.list(), originApi.list()])
  categories.value = catRes.data
  allVarieties.value = varRes.data
  equipments.value = eqRes.data
  origins.value = orRes.data
})
</script>

<style scoped>
.query-page { padding-bottom: 40px; }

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
  font-size: 14px; line-height: 1.8; opacity: 0.9; max-width: 380px; text-align: right;
}

.section-bar {
  display: flex; align-items: center; gap: 10px;
  margin: 24px 0 16px;
}
.section-bar h2 { font-size: 18px; color: #1b5e20; font-weight: 600; }
.section-tip { font-size: 12px; color: #81c784; margin-left: 8px; }

.result-grid {
  display: grid; grid-template-columns: repeat(2, 1fr); gap: 20px;
}
.pagination-bar {
  display: flex; justify-content: center; margin-top: 24px;
}
.pagination-bar :deep(.el-pagination.is-background .el-pager li:not(.is-disabled).is-active) {
  background: linear-gradient(135deg, #2e7d32, #4caf50) !important;
  color: #fff !important; font-weight: 600;
  box-shadow: 0 2px 8px rgba(46,125,50,0.35);
}
.pagination-bar :deep(.el-pagination.is-background .el-pager li:not(.is-disabled):hover) {
  color: #2e7d32 !important;
}
.pagination-bar :deep(.el-pagination.is-background .btn-prev),
.pagination-bar :deep(.el-pagination.is-background .btn-next) {
  background: #f1f8e9 !important; border-radius: 6px !important;
}
.pagination-bar :deep(.el-pagination.is-background .btn-prev:hover),
.pagination-bar :deep(.el-pagination.is-background .btn-next:hover) {
  color: #2e7d32 !important; background: #e8f5e9 !important;
}
.pagination-bar :deep(.el-pagination.is-background .el-pager li) {
  background: #f1f8e9 !important; border-radius: 6px !important; color: #5a7d5a;
}
.result-card {
  background: white; border-radius: 16px; padding: 20px;
  border: 1px solid #e8f5e9;
  box-shadow: 0 4px 16px rgba(0,0,0,0.06);
  transition: all 0.3s ease;
}
.result-card:hover { transform: translateY(-2px); box-shadow: 0 10px 28px rgba(0,0,0,0.1); border-color: #c8e6c9; }

.result-card-header {
  display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 10px;
}
.result-title-block {
  display: flex; align-items: center; gap: 10px; flex-wrap: wrap;
}
.match-badge {
  background: #e8f5e9; color: #2e7d32; font-size: 12px; font-weight: 700;
  padding: 4px 10px; border-radius: 10px;
}
.score-badge {
  background: #1b5e20; color: #fff; font-size: 12px; font-weight: 700;
  padding: 4px 10px; border-radius: 10px;
}
.match-reasons {
  display: flex; flex-wrap: wrap; gap: 6px; margin: 2px 0 12px;
  padding: 10px; border-radius: 10px; background: #f7fbf4;
}
.cat-badge-big {
  display: inline-flex; align-items: center; gap: 6px;
  padding: 5px 12px; border-radius: 10px;
  background: #f1f8e9; color: #2c3e2c; font-weight: 600; font-size: 14px;
}
.cat-icon-img {
  width: 22px;
  height: 22px;
  object-fit: contain;
}
.variety-line {
  display: flex; align-items: center; gap: 6px;
}
.variety-label {
  font-size: 12px; color: #90a4ae; background: #f1f8e9;
  padding: 2px 8px; border-radius: 4px;
}
.variety-name {
  font-size: 14px; color: #2c3e2c; font-weight: 600;
}

.result-meta {
  display: flex; gap: 14px; flex-wrap: wrap; margin-bottom: 12px;
  padding-bottom: 10px; border-bottom: 1px solid #f1f8e9;
}
.meta-item {
  display: flex; align-items: center; gap: 4px;
  font-size: 13px; color: #5a7d5a;
}

.stage-section { margin-top: 4px; }
.stage-title {
  font-size: 14px; color: #1b5e20; font-weight: 600; margin-bottom: 8px;
}
.stage-table :deep(.el-table__header-wrapper th) { background: #f1f8e9; color: #1b5e20; font-weight: 600; }
.stage-table :deep(.el-table__body-wrapper td) { padding: 10px 0; }

.result-remark {
  margin-top: 10px; padding: 8px 10px; background: #fff8e1; border-radius: 8px;
  display: flex; align-items: center; gap: 6px; font-size: 12px; color: #e6a23c;
}

.empty-state {
  background: white; border-radius: 16px; padding: 60px;
  text-align: center; border: 1px dashed #c8e6c9;
}
.empty-state p { color: #90a4ae; margin: 12px 0 4px; }

@media (max-width: 1100px) {
  .result-grid { grid-template-columns: 1fr; }
}
@media (max-width: 900px) {
  .page-header { flex-direction: column; align-items: flex-start; gap: 16px; }
  .header-desc { text-align: left; max-width: 100%; }
}
</style>
