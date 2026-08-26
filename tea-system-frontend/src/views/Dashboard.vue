<template>
  <div class="dashboard">
    <!-- 顶部横幅 -->
    <div class="hero-banner">
      <div class="hero-content">
        <div class="hero-text">
          <h1>茶揉智策工艺参数优化与追溯系统</h1>
          <p class="hero-sub">Tea Rolling Optimization &amp; Traceability System</p>
          <div class="hero-tags">
            <span class="tag" v-for="tag in heroTags" :key="tag">{{ tag }}</span>
          </div>
          <p class="hero-desc">揉捻是茶叶外形塑造的关键工序。本系统基于安溪永兴机械有限公司三十余年制茶设备经验，
            结合福建理工大学科研成果，实现六大茶类揉捻工艺参数的数字化管理与智能优化。</p>
        </div>
        <div class="hero-stats">
          <div class="stat-box" v-for="s in stats" :key="s.label">
            <div class="stat-num" :style="{ color: s.color }">{{ s.num }}</div>
            <div class="stat-label">{{ s.label }}</div>
          </div>
        </div>
      </div>
      <div class="hero-wave">
        <svg viewBox="0 0 1440 200" preserveAspectRatio="none">
          <path fill="rgba(255,255,255,0.15)" d="M0,100L48,112C96,124,192,148,288,154.7C384,161,480,151,576,133.3C672,116,768,92,864,90.7C960,89,1056,111,1152,122.7C1248,133,1344,133,1392,133.3L1440,134L1440,200L1392,200C1344,200,1248,200,1152,200C1056,200,960,200,864,200C768,200,672,200,576,200C480,200,384,200,288,200C192,200,96,200,48,200L0,200Z"></path>
        </svg>
      </div>
    </div>

    <!-- 六大茶类对比 -->
    <div class="section-title">
      <el-icon size="22" color="#2e7d32"><Collection /></el-icon>
      <h2>六大茶类揉捻特性对比</h2>
      <span class="section-sub">Six Major Tea Categories Comparison</span>
    </div>
    <div class="tea-grid">
      <div
        v-for="cat in categories"
        :key="cat.id"
        class="tea-card-item"
        :class="{ active: selectedTea === cat.id }"
        @click="selectTea(cat)"
        :style="{ borderColor: cat.themeColor }"
      >
        <div class="tea-header" :style="{ background: cat.themeColor + '15' }">
          <div class="tea-icon">
            <img :src="cat.image" class="tea-icon-img" />
          </div>
          <div class="tea-title">
            <h3>{{ cat.name }}</h3>
            <p>{{ cat.enName }}</p>
          </div>
        </div>
        <div class="tea-body">
          <p class="tea-desc">{{ cat.shortDesc }}</p>
          <div class="tea-info">
            <span class="info-tag" :style="{ color: cat.themeColor, background: cat.themeColor + '15' }">
              发酵度: {{ cat.fermentation }}
            </span>
            <span class="info-tag" :style="{ color: cat.themeColor, background: cat.themeColor + '15' }">
              揉捻: {{ cat.rolling }}
            </span>
          </div>
          <div class="tea-rep">
            <small>代表: {{ cat.representatives }}</small>
          </div>
        </div>
      </div>
    </div>

    <!-- 揉捻工艺流程 -->
    <div class="section-title">
      <el-icon size="22" color="#2e7d32"><SetUp /></el-icon>
      <h2>揉捻工艺流程</h2>
      <span class="section-sub">Rolling Process Flow</span>
    </div>
    <div class="process-flow-card">
      <div class="flow-steps">
        <div class="flow-step" v-for="(step, idx) in rollingSteps" :key="idx">
          <div class="step-circle" :style="{ animationDelay: idx * 0.3 + 's' }">
            <el-icon size="22" color="#fff"><component :is="step.icon" /></el-icon>
          </div>
          <div class="step-content">
            <h4>{{ step.title }}</h4>
            <p>{{ step.desc }}</p>
          </div>
          <div v-if="idx < rollingSteps.length - 1" class="step-arrow">
            <el-icon size="16" color="#a5d6a7"><ArrowRight /></el-icon>
          </div>
        </div>
      </div>
      <div class="flow-note">
        <el-icon size="16" color="#e6a23c"><Warning /></el-icon>
        <span>不同茶类揉捻阶段数不同：白茶 1 阶段，黑茶 2 阶段，乌龙茶可达 5 阶段</span>
      </div>
    </div>

    <!-- 茶叶对比分析 -->
    <div class="section-title">
      <el-icon size="22" color="#2e7d32"><DataLine /></el-icon>
      <h2>揉捻参数对比分析</h2>
      <span class="section-sub">Rolling Parameter Comparison</span>
    </div>
    <div class="compare-card">
      <div class="compare-selectors">
        <div class="selector">
          <label>选择茶类 A</label>
          <el-select v-model="compareA" placeholder="请选择" size="large" style="width: 200px">
            <el-option v-for="c in compareCategories" :key="c.id" :label="c.name" :value="c.id">
              <img :src="c.image" style="width:18px;height:18px;object-fit:contain;vertical-align:middle;margin-right:6px" />
              {{ c.name }}
            </el-option>
          </el-select>
        </div>
        <div class="vs-divider">VS</div>
        <div class="selector">
          <label>选择茶类 B</label>
          <el-select v-model="compareB" placeholder="请选择" size="large" style="width: 200px">
            <el-option v-for="c in compareCategories" :key="c.id" :label="c.name" :value="c.id">
              <img :src="c.image" style="width:18px;height:18px;object-fit:contain;vertical-align:middle;margin-right:6px" />
              {{ c.name }}
            </el-option>
          </el-select>
        </div>
      </div>
      <div v-if="compareA && compareB" class="compare-result">
        <el-table :data="compareData" border style="margin-top: 20px">
          <el-table-column prop="item" label="对比项" width="150" />
          <el-table-column :label="compareAName" width="200">
            <template #default="scope">
              <span :style="{ color: compareAData.themeColor, fontWeight: 600 }">{{ scope.row.a }}</span>
            </template>
          </el-table-column>
          <el-table-column :label="compareBName" width="200">
            <template #default="scope">
              <span :style="{ color: compareBData.themeColor, fontWeight: 600 }">{{ scope.row.b }}</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 底部信息 -->
    <div class="footer-bar">
      <p>安溪永兴机械有限公司 · 福建理工大学 · 茶揉智策工艺参数优化与追溯系统 V1.0</p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { categoryApi, equipmentApi, originApi, processParamApi } from '../api/api'

const stats = ref([
  { label: '茶类', num: 0, color: '#4caf50' },
  { label: '品种', num: 0, color: '#66bb6a' },
  { label: '设备', num: 0, color: '#81c784' },
  { label: '工艺参数', num: 0, color: '#2e7d32' }
])
const heroTags = ['智能推荐', '工艺优化', '参数对比', '数据管理']

const categories = ref([])
const selectedTea = ref(null)

const rollingSteps = [
  { title: '萎凋', desc: '降低鲜叶水分，使叶质柔软', icon: 'Sunny' },
  { title: '杀青', desc: '高温破坏酶活性，固定品质', icon: 'HotWater' },
  { title: '揉捻', desc: '卷曲成条，破碎细胞溢出茶汁', icon: 'Refresh' },
  { title: '解块', desc: '打散结团，散热均匀', icon: 'Expand' },
  { title: '干燥', desc: '去除水分，固定外形', icon: 'WindPower' }
]

const compareA = ref(null)
const compareB = ref(null)

const compareCategories = computed(() => categories.value)
const compareAData = computed(() => categories.value.find(c => c.id === compareA.value) || {})
const compareBData = computed(() => categories.value.find(c => c.id === compareB.value) || {})
const compareAName = computed(() => compareAData.value.name || '-')
const compareBName = computed(() => compareBData.value.name || '-')

const compareData = computed(() => {
  const a = compareAData.value
  const b = compareBData.value
  if (!a.id || !b.id) return []
  return [
    { item: '发酵程度', a: a.fermentation, b: b.fermentation },
    { item: '揉捻强度', a: a.rolling, b: b.rolling },
    { item: '典型阶段', a: a.stages, b: b.stages },
    { item: '转速范围', a: a.speed, b: b.speed },
    { item: '压力范围', a: a.pressure, b: b.pressure },
    { item: '代表品种', a: a.representatives, b: b.representatives }
  ]
})

function selectTea(cat) {
  selectedTea.value = cat.id
}

onMounted(async () => {
  const catRes = await categoryApi.list()
  const teaColors = ['#4caf50', '#8d6e63', '#fbc02d', '#00796b', '#d32f2f', '#3e2723']
  const teaImages = ['/icon/GreenTea.png', '/icon/WhiteTea.png', '/icon/YellowTea.png', '/icon/OolongTea.png', '/icon/BlackTea.png', '/icon/DarkTea.png']
  const teaData = [
    { fermentation: '不发酵', rolling: '轻揉', stages: '1-3 阶段', speed: '22-45 r/min', pressure: '0-300 N', shortDesc: '保持鲜绿，清新爽口', enName: 'Green Tea' },
    { fermentation: '5-10%', rolling: '不揉/轻揉', stages: '1 阶段', speed: '22-25 r/min', pressure: '40-60 N', shortDesc: '形态完整，清香淡雅', enName: 'White Tea' },
    { fermentation: '10-20%', rolling: '轻揉', stages: '1-3 阶段', speed: '25-40 r/min', pressure: '40-100 N', shortDesc: '黄汤黄叶，醇厚甘爽', enName: 'Yellow Tea' },
    { fermentation: '15-70%', rolling: '重揉', stages: '3-5 阶段', speed: '28-45 r/min', pressure: '0-260 N', shortDesc: '绿叶红镶边，花果香浓', enName: 'Oolong Tea' },
    { fermentation: '全发酵', rolling: '中揉', stages: '2-4 阶段', speed: '30-50 r/min', pressure: '60-200 N', shortDesc: '红汤红叶，醇厚甘甜', enName: 'Black Tea' },
    { fermentation: '后发酵', rolling: '重压', stages: '2 阶段', speed: '30-40 r/min', pressure: '40-300 N', shortDesc: '越陈越香，醇厚顺滑', enName: 'Dark Tea' }
  ]

  categories.value = catRes.data.map((c, i) => ({
    ...c,
    themeColor: teaColors[i % teaColors.length],
    image: teaImages[i % teaImages.length],
    ...teaData[i]
  }))

  stats.value[0].num = catRes.data.length
  const varRes = await categoryApi.allVarieties()
  stats.value[1].num = varRes.data.length
  const eqRes = await equipmentApi.list()
  stats.value[2].num = eqRes.data.length
  const ppRes = await processParamApi.list({})
  stats.value[3].num = ppRes.data.length
})
</script>

<style scoped>
.dashboard { padding-bottom: 40px; }

.hero-banner {
  background: linear-gradient(135deg, #1b5e20 0%, #2e7d32 40%, #388e3c 80%, #66bb6a 100%);
  border-radius: 20px;
  padding: 48px 40px;
  margin-bottom: 32px;
  position: relative;
  overflow: hidden;
  color: white;
}
.hero-banner::before {
  content: '';
  position: absolute; top: -50%; right: -20%; width: 60%; height: 150%;
  background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 60%);
  pointer-events: none;
}
.hero-banner::after {
  content: '';
  position: absolute; bottom: 0; left: 0; right: 0; height: 200px;
  background: linear-gradient(to top, rgba(27,94,32,0.3), transparent);
  pointer-events: none;
}

.hero-content {
  position: relative; z-index: 1;
  display: flex; justify-content: space-between; align-items: flex-start; gap: 40px;
}
.hero-text { flex: 1; max-width: 700px; }
.hero-text h1 {
  font-size: 32px; font-weight: 700; letter-spacing: 3px; margin-bottom: 8px;
}
.hero-sub { font-size: 14px; opacity: 0.85; letter-spacing: 2px; margin-bottom: 16px; }
.hero-tags { display: flex; gap: 10px; margin-bottom: 20px; flex-wrap: wrap; }
.tag {
  background: rgba(255,255,255,0.2); padding: 6px 14px; border-radius: 20px;
  font-size: 13px; backdrop-filter: blur(4px); border: 1px solid rgba(255,255,255,0.3);
}
.hero-desc { font-size: 15px; line-height: 1.8; opacity: 0.9; max-width: 600px; }

.hero-stats {
  display: flex; gap: 20px; flex-wrap: wrap; justify-content: flex-end;
}
.stat-box {
  background: rgba(255,255,255,0.15); padding: 20px 28px; border-radius: 16px;
  backdrop-filter: blur(10px); border: 1px solid rgba(255,255,255,0.2);
  text-align: center; min-width: 100px;
}
.stat-num { font-size: 32px; font-weight: 700; margin-bottom: 4px; }
.stat-label { font-size: 13px; opacity: 0.85; }

.hero-wave {
  position: absolute; bottom: 0; left: 0; width: 100%; height: 100px;
  pointer-events: none; z-index: 0;
}
.hero-wave svg { width: 100%; height: 100%; }

.section-title {
  display: flex; align-items: center; gap: 10px;
  margin: 32px 0 20px; padding: 0 4px;
}
.section-title h2 { font-size: 20px; color: #1b5e20; font-weight: 600; }
.section-sub { font-size: 12px; color: #81c784; margin-left: 8px; letter-spacing: 1px; }

.tea-grid {
  display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px;
}
.tea-card-item {
  background: white; border-radius: 16px; overflow: hidden;
  border: 2px solid transparent; cursor: pointer;
  box-shadow: 0 4px 16px rgba(0,0,0,0.06);
  transition: all 0.3s ease;
}
.tea-card-item:hover { transform: translateY(-4px); box-shadow: 0 12px 32px rgba(0,0,0,0.12); }
.tea-card-item.active { border-width: 2px; transform: translateY(-4px); }

.tea-header {
  padding: 20px; display: flex; align-items: center; gap: 14px;
}
.tea-icon {
  width: 48px; height: 48px;
  display: flex; align-items: center; justify-content: center;
}
.tea-icon-img {
  width: 40px; height: 40px;
  object-fit: contain;
}
.tea-title h3 { font-size: 18px; color: #2c3e2c; font-weight: 600; }
.tea-title p { font-size: 11px; color: #81c784; margin-top: 2px; letter-spacing: 1px; }

.tea-body { padding: 0 20px 20px; }
.tea-desc { font-size: 13px; color: #5a7d5a; line-height: 1.6; margin-bottom: 12px; }
.tea-info { display: flex; gap: 8px; flex-wrap: wrap; margin-bottom: 10px; }
.info-tag {
  font-size: 12px; padding: 4px 10px; border-radius: 8px; font-weight: 500;
}
.tea-rep small { font-size: 11px; color: #90a4ae; }

.process-flow-card {
  background: white; border-radius: 16px; padding: 32px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.06); border: 1px solid #e8f5e9;
}
.flow-steps {
  display: flex; justify-content: space-between; align-items: flex-start; gap: 16px;
  flex-wrap: wrap;
}
.flow-step {
  flex: 1; min-width: 140px; text-align: center; position: relative;
}
.step-circle {
  width: 56px; height: 56px; border-radius: 50%;
  background: linear-gradient(135deg, #2e7d32, #4caf50);
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 12px; box-shadow: 0 4px 16px rgba(46,125,50,0.3);
  animation: float 3s ease-in-out infinite;
}
@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-6px); }
}
.step-content h4 { font-size: 15px; color: #1b5e20; margin-bottom: 4px; }
.step-content p { font-size: 12px; color: #90a4ae; }
.step-arrow {
  position: absolute; top: 20px; right: -12px;
}

.flow-note {
  margin-top: 24px; padding: 12px 16px; background: #fff8e1; border-radius: 10px;
  display: flex; align-items: center; gap: 8px; font-size: 13px; color: #e6a23c;
}

.compare-card {
  background: white; border-radius: 16px; padding: 32px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.06); border: 1px solid #e8f5e9;
}
.compare-selectors {
  display: flex; align-items: center; gap: 24px; flex-wrap: wrap;
}
.selector label {
  display: block; font-size: 13px; color: #5a7d5a; margin-bottom: 8px; font-weight: 500;
}
.vs-divider {
  width: 48px; height: 48px; border-radius: 50%;
  background: linear-gradient(135deg, #2e7d32, #4caf50);
  color: white; display: flex; align-items: center; justify-content: center;
  font-weight: 700; font-size: 14px; margin-top: 18px;
  box-shadow: 0 4px 12px rgba(46,125,50,0.3);
}

.footer-bar {
  margin-top: 40px; text-align: center; padding: 20px;
  color: #90a4ae; font-size: 12px; letter-spacing: 1px;
}

@media (max-width: 900px) {
  .hero-content { flex-direction: column; }
  .hero-stats { justify-content: flex-start; }
  .tea-grid { grid-template-columns: repeat(2, 1fr); }
  .flow-steps { gap: 24px; }
  .step-arrow { display: none; }
}
@media (max-width: 600px) {
  .tea-grid { grid-template-columns: 1fr; }
  .hero-banner { padding: 32px 24px; }
  .hero-text h1 { font-size: 22px; }
}
</style>
