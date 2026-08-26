<template>
  <div class="optimize-page">
    <!-- 页面横幅 -->
    <div class="page-header">
      <div class="header-text">
        <h1>
          <el-icon size="28" color="#fff"><Cpu /></el-icon>
          工艺决策优化
        </h1>
        <p>Intelligent Process Optimization</p>
      </div>
      <div class="header-desc">
        根据茶叶品种、产地海拔、设备型号、<br>
        投茶量与含水率，智能计算最优揉捻工艺参数。
      </div>
    </div>

    <!-- 输入条件 -->
    <el-card class="tea-card" style="margin-bottom:20px">
      <template #header>
        <div style="display:flex;align-items:center;gap:8px">
          <el-icon size="18" color="#2e7d32"><EditPen /></el-icon>
          <span style="font-weight:600;color:#1b5e20">参数输入</span>
          <span style="margin-left:auto;font-size:12px;color:#90a4ae">
            <el-icon size="12"><Clock /></el-icon>
            当前时间：{{ currentTime }}
          </span>
        </div>
      </template>
      <el-form :model="form" label-width="110px">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="茶类" required>
              <el-select v-model="form.categoryId" placeholder="请选择" style="width:100%" @change="form.varietyId = null">
                <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id">
                  <span style="display:inline-block;width:10px;height:10px;border-radius:50%;background:var(--c);margin-right:6px" :style="{'--c': getCatColor(c.id)}"></span>
                  {{ c.name }}
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="品种" required>
              <el-select v-model="form.varietyId" placeholder="请选择" style="width:100%" :disabled="!form.categoryId">
                <el-option v-for="v in filterVarieties" :key="v.id" :label="v.name" :value="v.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="叶龄" required>
              <el-select v-model="form.leafAge" placeholder="请选择" style="width:100%">
                <el-option label="嫩叶" value="嫩叶" />
                <el-option label="中老叶" value="中老叶" />
                <el-option label="老叶" value="老叶" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="设备" required>
              <el-select v-model="form.equipmentId" placeholder="请选择" style="width:100%">
                <el-option v-for="e in equipments" :key="e.id" :label="e.model" :value="e.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="产地" required>
              <el-select v-model="form.originId" placeholder="请选择" style="width:100%" @change="onOriginChange">
                <el-option v-for="o in origins" :key="o.id" :label="o.name" :value="o.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="海拔高度" required>
              <el-input-number v-model="form.altitude" :min="0" :max="5000" style="width:100%">
                <template #suffix>m</template>
              </el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="投茶量(kg)" required>
              <el-input-number v-model="form.teaWeight" :min="1" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="含水率(%)" required>
              <el-input-number v-model="form.moistureContent" :min="0" :max="100" :precision="2" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item>
              <el-button type="primary" class="tea-btn-primary" @click="handleOptimize" style="width:100%">
                <el-icon><MagicStick /></el-icon> 生成优化工艺
              </el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <!-- 优化结果 -->
    <template v-if="result">
      <!-- 摘要指标 -->
      <el-card class="tea-card" style="margin-bottom:20px">
        <template #header>
          <div style="display:flex;align-items:center;gap:8px">
            <el-icon size="18" color="#2e7d32"><Checked /></el-icon>
            <span style="font-weight:600;color:#1b5e20">优化结果</span>
            <el-tag type="success" size="small" style="margin-left:auto">
              {{ result.formulaVersion }} / 海拔系数：{{ round(result.altitudeFactor) }} / 含水率系数：{{ round(result.moistureFactor) }}
            </el-tag>
          </div>
        </template>

        <div class="result-summary">
          <div class="summary-item" :style="{borderColor: getCatColor(result.optimized.categoryId)}">
            <div class="summary-label">茶类 / 品种</div>
            <div class="summary-value" :style="{color: getCatColor(result.optimized.categoryId)}">
              <img :src="getCatImage(result.optimized.categoryId)" class="cat-icon-img" />
              {{ result.optimized.categoryName }} / {{ result.optimized.varietyName }}
            </div>
          </div>
          <div class="summary-item">
            <div class="summary-label">设备型号</div>
            <div class="summary-value">{{ result.optimized.equipmentModel }}</div>
          </div>
          <div class="summary-item">
            <div class="summary-label">产地 / 海拔</div>
            <div class="summary-value">{{ result.optimized.originName }} / {{ form.altitude }}m</div>
          </div>
          <div class="summary-item">
            <div class="summary-label">叶龄</div>
            <div class="summary-value">{{ result.optimized.leafAge }}</div>
          </div>
          <div class="summary-item">
            <div class="summary-label">投茶量</div>
            <div class="summary-value">{{ result.optimized.teaWeight }} kg</div>
          </div>
          <div class="summary-item">
            <div class="summary-label">含水率</div>
            <div class="summary-value">{{ result.optimized.moistureContent }}%</div>
          </div>
          <div class="summary-item">
            <div class="summary-label">总阶段数</div>
            <div class="summary-value">{{ result.optimized.stageCount }} 阶段</div>
          </div>
          <div class="summary-item">
            <div class="summary-label">总时长</div>
            <div class="summary-value">{{ result.optimized.totalDuration }} min</div>
          </div>
        </div>
        <div class="formula-trace">
          <span>基准工艺 #{{ result.baseParameterId }}</span>
          <span>推荐得分 {{ result.recommendationScore }}</span>
          <span>基准/输入海拔 {{ result.baseAltitude }}m → {{ result.inputAltitude }}m</span>
          <span>基准/输入含水率 {{ result.baseMoistureContent }}% → {{ result.inputMoistureContent }}%</span>
        </div>
      </el-card>

      <!-- 左右对比 -->
      <el-card class="tea-card" style="margin-bottom:20px">
        <template #header>
          <div style="display:flex;align-items:center;gap:8px">
            <el-icon size="18" color="#2e7d32"><Switch /></el-icon>
            <span style="font-weight:600;color:#1b5e20">参数对比</span>
            <span style="margin-left:auto;font-size:12px;color:#90a4ae">左侧：原始标准工艺 &nbsp;|&nbsp; 右侧：智能优化后工艺</span>
          </div>
        </template>

        <div class="compare-grid">
          <!-- 左侧：原始参数 -->
          <div class="compare-panel original-panel">
            <div class="compare-title">
              <el-icon><Document /></el-icon>
              调整前（原始标准工艺）
            </div>
            <el-table :data="result.original.stages" size="small" border class="compare-table">
              <el-table-column prop="stageNo" label="序号" width="50" align="center" />
              <el-table-column prop="stageName" label="阶段" min-width="100" />
              <el-table-column label="转速(r/min)" min-width="110">
                <template #default="scope">
                  {{ scope.row.speedMin }}<span v-if="scope.row.speedMax && scope.row.speedMax !== scope.row.speedMin">-{{ scope.row.speedMax }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="duration" label="时长(min)" min-width="90" />
              <el-table-column prop="pressure" label="压力(N)" min-width="90" />
            </el-table>
            <div class="compare-footer">
              总时长：{{ result.original.totalDuration }} min
            </div>
          </div>

          <!-- 中间箭头 -->
          <div class="compare-arrow">
            <div class="arrow-box">
              <el-icon size="24" color="#4caf50"><Right /></el-icon>
            </div>
          </div>

          <!-- 右侧：优化参数 -->
          <div class="compare-panel optimized-panel">
            <div class="compare-title">
              <el-icon><CircleCheck /></el-icon>
              调整后（智能优化工艺）
            </div>
            <el-table :data="result.optimized.stages" size="small" border class="compare-table optimized-table">
              <el-table-column prop="stageNo" label="序号" width="50" align="center" />
              <el-table-column prop="stageName" label="阶段" min-width="100" />
              <el-table-column label="转速(r/min)" min-width="110">
                <template #default="scope">
                  <span :class="getChangeClass(scope.row.speedMin, getOriginalStage(scope.row.stageNo)?.speedMin)">
                    {{ scope.row.speedMin }}<span v-if="scope.row.speedMax && scope.row.speedMax !== scope.row.speedMin">-{{ scope.row.speedMax }}</span>
                    <span class="change-tag" v-if="getOriginalStage(scope.row.stageNo)?.speedMin !== scope.row.speedMin">
                      {{ formatChange(scope.row.speedMin, getOriginalStage(scope.row.stageNo)?.speedMin) }}
                    </span>
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="时长(min)" min-width="90">
                <template #default="scope">
                  <span :class="getChangeClass(scope.row.duration, getOriginalStage(scope.row.stageNo)?.duration)">
                    {{ scope.row.duration }}
                    <span class="change-tag" v-if="getOriginalStage(scope.row.stageNo)?.duration !== scope.row.duration">
                      {{ formatChange(scope.row.duration, getOriginalStage(scope.row.stageNo)?.duration) }}
                    </span>
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="压力(N)" min-width="90">
                <template #default="scope">
                  <span :class="getChangeClass(scope.row.pressure, getOriginalStage(scope.row.stageNo)?.pressure)">
                    {{ scope.row.pressure }}
                    <span class="change-tag" v-if="getOriginalStage(scope.row.stageNo)?.pressure !== scope.row.pressure">
                      {{ formatChange(scope.row.pressure, getOriginalStage(scope.row.stageNo)?.pressure) }}
                    </span>
                  </span>
                </template>
              </el-table-column>
            </el-table>
            <div class="compare-footer" style="color:#2e7d32;font-weight:600">
              总时长：{{ result.optimized.totalDuration }} min
              <span v-if="result.optimized.totalDuration !== result.original.totalDuration" class="change-tag">
                {{ formatChange(result.optimized.totalDuration, result.original.totalDuration) }}
              </span>
            </div>
          </div>
        </div>

        <div style="display:flex;justify-content:flex-end;margin-top:16px;gap:10px">
          <el-button type="success" class="tea-btn-primary" @click="saveRecord">
            <el-icon><DocumentChecked /></el-icon> 保存为生产记录
          </el-button>
        </div>
      </el-card>
    </template>

    <!-- 历史记录 -->
    <el-card class="tea-card" v-if="history.length > 0">
      <template #header>
        <div style="display:flex;align-items:center;gap:8px">
          <el-icon size="18" color="#2e7d32"><Clock /></el-icon>
          <span style="font-weight:600;color:#1b5e20">优化历史记录</span>
        </div>
      </template>
      <el-table :data="history" size="small" border style="width:100%">
        <el-table-column prop="processDate" label="日期" width="110" />
        <el-table-column prop="categoryName" label="茶类" width="90" />
        <el-table-column prop="varietyName" label="品种" width="100" />
        <el-table-column prop="equipmentModel" label="设备" width="110" />
        <el-table-column prop="originName" label="产地" width="120" />
        <el-table-column prop="teaWeight" label="投茶量" width="90">
          <template #default="scope">{{ scope.row.teaWeight }}kg</template>
        </el-table-column>
        <el-table-column prop="moistureContent" label="含水率" width="90">
          <template #default="scope">{{ scope.row.moistureContent }}%</template>
        </el-table-column>
        <el-table-column prop="operator" label="操作人" width="100" />
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column label="操作" width="80" align="center">
          <template #default="scope">
            <el-button text type="danger" size="small" @click="deleteHistory(scope.row.id)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { recommendApi, categoryApi, equipmentApi, originApi, processRecordApi } from '../api/api'
import { useUserStore } from '../store'

const userStore = useUserStore()
const categories = ref([])
const allVarieties = ref([])
const equipments = ref([])
const origins = ref([])
const history = ref([])

const form = ref({ categoryId: null, varietyId: null, equipmentId: null, originId: null, leafAge: null, teaWeight: 10, moistureContent: 70, altitude: 500 })
const result = ref(null)
const currentTime = ref(new Date().toLocaleString())

let timer = null
onMounted(() => {
  timer = setInterval(() => { currentTime.value = new Date().toLocaleString() }, 1000)
})
onBeforeUnmount(() => clearInterval(timer))

const teaColors = ['#4caf50', '#d32f2f', '#8d6e63', '#3e2723', '#fbc02d', '#00796b']
const teaImages = { 1: '/icon/GreenTea.png', 2: '/icon/WhiteTea.png', 3: '/icon/YellowTea.png', 4: '/icon/OolongTea.png', 5: '/icon/BlackTea.png', 6: '/icon/DarkTea.png' }

const filterVarieties = computed(() => {
  if (!form.value.categoryId) return []
  return allVarieties.value.filter(v => v.categoryId === form.value.categoryId)
})

function getCatColor(id) {
  return teaColors[(id - 1) % teaColors.length] || '#2e7d32'
}
function getCatImage(id) {
  return teaImages[id] || ''
}

function onOriginChange() {
  const o = origins.value.find(x => x.id === form.value.originId)
  if (o && o.altitude) {
    form.value.altitude = o.altitude
  }
}

function round(num) {
  return typeof num === 'number' ? num.toFixed(3) : num
}

// 根据阶段序号获取原始参数
function getOriginalStage(stageNo) {
  if (!result.value || !result.value.original || !result.value.original.stages) return null
  return result.value.original.stages.find(s => s.stageNo === stageNo)
}

// 判断变化方向：increase / decrease / same
function getChangeClass(newVal, oldVal) {
  if (oldVal === undefined || oldVal === null || newVal === oldVal) return ''
  return newVal > oldVal ? 'value-increase' : 'value-decrease'
}

// 格式化变化量：(+5, +12%)
function formatChange(newVal, oldVal) {
  if (oldVal === undefined || oldVal === null || oldVal === 0) return ''
  const diff = newVal - oldVal
  const pct = ((diff / oldVal) * 100).toFixed(1)
  const sign = diff >= 0 ? '+' : ''
  return `${sign}${diff} (${sign}${pct}%)`
}

async function handleOptimize() {
  if (!form.value.categoryId || !form.value.varietyId || !form.value.equipmentId || !form.value.originId) {
    ElMessage.warning('请填写完整的输入条件')
    return
  }
  const res = await recommendApi.optimize(form.value)
  result.value = res.data
}

async function saveRecord() {
  if (!result.value) return
  const opt = result.value.optimized
  const record = {
    categoryId: opt.categoryId, varietyId: opt.varietyId, equipmentId: opt.equipmentId, originId: opt.originId,
    teaGrade: opt.teaGrade, leafAge: opt.leafAge, teaWeight: opt.teaWeight, moistureContent: opt.moistureContent,
    processDate: opt.processDate, operator: userStore.userInfo?.realName || userStore.userInfo?.username || '未知',
    actualStages: JSON.stringify(opt.stages),
    baseParameterId: result.value.baseParameterId,
    baseAltitude: result.value.baseAltitude,
    inputAltitude: result.value.inputAltitude,
    baseMoistureContent: result.value.baseMoistureContent,
    inputMoistureContent: result.value.inputMoistureContent,
    altitudeFactor: result.value.altitudeFactor,
    moistureFactor: result.value.moistureFactor,
    formulaVersion: result.value.formulaVersion,
    remark: opt.remark
  }
  await processRecordApi.save(record)
  ElMessage.success('已保存为生产记录')
  loadHistory()
}

async function loadHistory() {
  const res = await processRecordApi.list()
  history.value = res.data
}

async function deleteHistory(id) {
  await ElMessageBox.confirm('确认删除该记录？', '提示', { type: 'warning' })
  await processRecordApi.delete(id)
  ElMessage.success('删除成功')
  loadHistory()
}

onMounted(async () => {
  const [catRes, varRes, eqRes, orRes] = await Promise.all([categoryApi.list(), categoryApi.allVarieties(), equipmentApi.list(), originApi.list()])
  categories.value = catRes.data
  allVarieties.value = varRes.data
  equipments.value = eqRes.data
  origins.value = orRes.data
  loadHistory()
})
</script>

<style scoped>
.optimize-page { padding-bottom: 40px; }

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

.tea-card { border-radius: 16px !important; border: 1px solid #e8f5e9 !important; box-shadow: 0 4px 16px rgba(46,125,50,0.06) !important; }
.tea-btn-primary { background: linear-gradient(135deg, #2e7d32, #4caf50) !important; border: none !important; border-radius: 8px !important; color: white !important; }
.tea-btn-primary:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(46,125,50,0.4) !important; }

.result-summary {
  display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; margin-bottom: 0;
}
.summary-item {
  background: #f8faf8; border-radius: 12px; padding: 14px 16px;
  border-left: 4px solid #4caf50;
}
.summary-label { font-size: 12px; color: #90a4ae; margin-bottom: 4px; }
.summary-value { font-size: 15px; color: #1b5e20; font-weight: 600; }
.formula-trace {
  display: flex; flex-wrap: wrap; gap: 8px 16px; margin-top: 14px;
  padding: 10px 12px; border-radius: 10px; background: #f1f8e9;
  color: #4b6f4e; font-size: 12px;
}
.cat-icon-img {
  width: 22px;
  height: 22px;
  object-fit: contain;
  vertical-align: middle;
  margin-right: 4px;
}

/* 对比布局 */
.compare-grid {
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  gap: 16px;
  align-items: stretch;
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
.compare-footer {
  padding: 10px 16px;
  font-size: 13px;
  color: #757575;
  background: rgba(255,255,255,0.5);
  border-top: 1px solid rgba(0,0,0,0.05);
}

.compare-arrow {
  display: flex;
  align-items: center;
  justify-content: center;
}
.arrow-box {
  width: 40px; height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #2e7d32, #4caf50);
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 2px 8px rgba(46,125,50,0.3);
}

/* 表格样式 */
.compare-table :deep(.el-table__header-wrapper th) {
  background: #f1f8e9; color: #1b5e20; font-weight: 600;
}
.original-panel .compare-table :deep(.el-table__header-wrapper th) {
  background: #f5f5f5; color: #424242;
}
.compare-table :deep(.el-table__body-wrapper td) {
  padding: 10px 0;
}

/* 变化高亮 */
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
.value-decrease + .change-tag,
.value-decrease .change-tag {
  background: rgba(211,47,47,0.1);
  color: #d32f2f;
}

@media (max-width: 1100px) {
  .result-summary { grid-template-columns: repeat(2, 1fr); }
  .compare-grid { grid-template-columns: 1fr; }
  .compare-arrow { display: none; }
  .page-header { flex-direction: column; align-items: flex-start; gap: 16px; }
  .header-desc { text-align: left; max-width: 100%; }
}
@media (max-width: 600px) {
  .result-summary { grid-template-columns: 1fr; }
}
</style>
