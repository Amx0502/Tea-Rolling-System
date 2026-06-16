<template>
  <div class="category-page">
    <!-- 页面标题区 -->
    <div class="page-header">
      <div class="header-text">
        <h1>
          <el-icon size="28" color="#fff"><Collection /></el-icon>
          茶叶种类管理
        </h1>
        <p>Tea Category & Variety Management</p>
      </div>
      <div class="header-stats">
        <div class="h-stat">
          <span class="h-num">{{ categories.length }}</span>
          <span class="h-label">一级茶类</span>
        </div>
        <div class="h-stat">
          <span class="h-num">{{ varieties.length }}</span>
          <span class="h-label">细分品种</span>
        </div>
      </div>
    </div>

    <!-- 六大茶类卡片 -->
    <div class="section-bar">
      <el-icon size="20" color="#2e7d32"><Grid /></el-icon>
      <h2>六大基础茶类</h2>
      <span class="section-tip">点击卡片查看并管理下属品种</span>
    </div>

    <div class="category-grid">
      <div
        v-for="cat in categories"
        :key="cat.id"
        class="cat-card"
        :class="{ active: selectedCat?.id === cat.id }"
        :style="{ borderColor: getCatColor(cat.id) }"
        @click="selectCategory(cat)"
      >
        <div class="cat-card-header" :style="{ background: getCatColor(cat.id) + '18' }">
          <div class="cat-icon">
            <img :src="getCatImage(cat.id)" class="cat-icon-img" />
          </div>
          <div class="cat-title">
            <h3>{{ cat.name }}</h3>
            <span class="cat-en">{{ cat.enName }}</span>
          </div>
          <el-tag size="small" :color="getCatColor(cat.id) + '20'" :style="{ color: getCatColor(cat.id), borderColor: getCatColor(cat.id) + '40' }">
            {{ getVarietyCount(cat.id) }} 个品种
          </el-tag>
        </div>
        <div class="cat-card-body">
          <p class="cat-desc">{{ cat.description || '暂无描述' }}</p>
          <div class="cat-features">
            <span class="f-item"><strong>特点：</strong>{{ cat.features || '-' }}</span>
            <span class="f-item"><strong>代表：</strong>{{ cat.representatives || '-' }}</span>
            <span class="f-item"><strong>汤色：</strong>{{ cat.liquorColor || '-' }}</span>
            <span class="f-item"><strong>口感：</strong>{{ cat.taste || '-' }}</span>
          </div>
        </div>
        <div class="cat-card-footer">
          <el-button text size="small" :style="{ color: getCatColor(cat.id) }" @click.stop="editCategory(cat)">
            <el-icon><Edit /></el-icon> 编辑信息
          </el-button>
          <el-button text size="small" type="success" @click.stop="quickAddVariety(cat)">
            <el-icon><Plus /></el-icon> 添加品种
          </el-button>
        </div>
      </div>
    </div>

    <!-- 选中茶类的品种管理区 -->
    <transition name="fade">
      <div v-if="selectedCat" class="variety-section">
        <div class="section-bar">
          <div class="section-left">
            <el-icon size="20" :color="getCatColor(selectedCat.id)"><List /></el-icon>
            <h2>
              <span :style="{ color: getCatColor(selectedCat.id) }">{{ selectedCat.name }}</span>
              的细分品种
            </h2>
          </div>
          <el-button type="primary" class="tea-btn-primary" @click="openVarietyDialog()">
            <el-icon><Plus /></el-icon> 新增品种
          </el-button>
        </div>

        <div v-if="filteredVarieties.length === 0" class="empty-state">
          <el-icon size="48" color="#c8e6c9"><Box /></el-icon>
          <p>暂无品种数据</p>
          <el-button type="primary" class="tea-btn-primary" @click="openVarietyDialog()">添加第一个品种</el-button>
        </div>

        <div v-else class="variety-grid">
          <div v-for="v in filteredVarieties" :key="v.id" class="variety-card">
            <div class="v-header">
              <div class="v-icon">
                <img :src="getCatImage(selectedCat.id)" class="v-icon-img" />
              </div>
              <div class="v-title">
                <h4>{{ v.name }}</h4>
                <el-tag size="small" :type="v.leafType === '老叶' ? 'warning' : v.leafType === '嫩叶' ? 'success' : 'info'">
                  {{ v.leafType || '未知叶型' }}
                </el-tag>
              </div>
            </div>
            <p class="v-desc">{{ v.description || '暂无描述' }}</p>
            <div class="v-actions">
              <el-button text size="small" type="primary" @click="editVariety(v)">
                <el-icon><Edit /></el-icon> 编辑
              </el-button>
              <el-button text size="small" type="danger" @click="deleteVariety(v.id)">
                <el-icon><Delete /></el-icon> 删除
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </transition>

    <!-- 编辑茶类对话框 -->
    <el-dialog v-model="catDialogVisible" title="编辑茶类信息" width="560px" class="tea-dialog">
      <el-form :model="catForm" label-width="100px">
        <el-form-item label="茶类名称">
          <el-input v-model="catForm.name" disabled />
        </el-form-item>
        <el-form-item label="英文名称">
          <el-input v-model="catForm.enName" placeholder="如：Green Tea" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="catForm.description" type="textarea" :rows="3" placeholder="简要描述该类茶的特点" />
        </el-form-item>
        <el-form-item label="特点">
          <el-input v-model="catForm.features" placeholder="如：不发酵茶，保持鲜绿" />
        </el-form-item>
        <el-form-item label="代表品种">
          <el-input v-model="catForm.representatives" placeholder="如：西湖龙井、碧螺春" />
        </el-form-item>
        <el-form-item label="汤色">
          <el-input v-model="catForm.liquorColor" placeholder="如：绿黄清澈" />
        </el-form-item>
        <el-form-item label="口感">
          <el-input v-model="catForm.taste" placeholder="如：清新爽口，收敛性强" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="catDialogVisible = false">取消</el-button>
        <el-button type="primary" class="tea-btn-primary" @click="saveCategory">保存</el-button>
      </template>
    </el-dialog>

    <!-- 品种编辑对话框 -->
    <el-dialog v-model="varietyDialogVisible" :title="varietyForm.id ? '编辑品种' : '新增品种'" width="520px" class="tea-dialog">
      <el-form :model="varietyForm" label-width="100px">
        <el-form-item label="所属茶类">
          <el-select v-model="varietyForm.categoryId" placeholder="请选择" style="width: 100%" :disabled="!!varietyForm.id">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="品种名称">
          <el-input v-model="varietyForm.name" placeholder="如：水仙、肉桂、福鼎大白茶" />
        </el-form-item>
        <el-form-item label="叶片类型">
          <el-select v-model="varietyForm.leafType" placeholder="请选择" style="width: 100%">
            <el-option label="嫩叶" value="嫩叶" />
            <el-option label="中老叶" value="中老叶" />
            <el-option label="老叶" value="老叶" />
            <el-option label="大叶种" value="大叶种" />
            <el-option label="小叶种" value="小叶种" />
          </el-select>
        </el-form-item>
        <el-form-item label="品种描述">
          <el-input v-model="varietyForm.description" type="textarea" :rows="4" placeholder="描述该品种的特征、适制性等信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="varietyDialogVisible = false">取消</el-button>
        <el-button type="primary" class="tea-btn-primary" @click="saveVariety">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { categoryApi } from '../api/api'

const categories = ref([])
const varieties = ref([])
const selectedCat = ref(null)

const catDialogVisible = ref(false)
const catForm = ref({ id: null, name: '', enName: '', description: '', features: '', representatives: '', liquorColor: '', taste: '' })

const varietyDialogVisible = ref(false)
const varietyForm = ref({ id: null, categoryId: '', name: '', leafType: '', description: '' })

const teaColors = ['#4caf50', '#8d6e63', '#fbc02d', '#00796b', '#d32f2f', '#3e2723']
const teaImages = ['GreenTea.png', 'WhiteTea.png', 'YellowTea.png', 'OolongTea.png', 'BlackTea.png', 'DarkTea.png']
const teaEnNames = ['Green Tea', 'White Tea', 'Yellow Tea', 'Oolong Tea', 'Black Tea', 'Dark Tea']

const filteredVarieties = computed(() => {
  if (!selectedCat.value) return []
  return varieties.value.filter(v => v.categoryId === selectedCat.value.id)
})

function getCatColor(id) {
  return teaColors[(id - 1) % teaColors.length] || '#2e7d32'
}
function getCatImage(id) {
  return '/icon/' + (teaImages[(id - 1) % teaImages.length] || 'GreenTea.png')
}
function getCatEnName(id) {
  return teaEnNames[(id - 1) % teaEnNames.length] || ''
}
function getVarietyCount(categoryId) {
  return varieties.value.filter(v => v.categoryId === categoryId).length
}

async function loadData() {
  const catRes = await categoryApi.list()
  categories.value = catRes.data.map((c, i) => ({
    ...c,
    enName: c.name === '绿茶' ? 'Green Tea' :
            c.name === '红茶' ? 'Black Tea' :
            c.name === '白茶' ? 'White Tea' :
            c.name === '黑茶' ? 'Dark Tea' :
            c.name === '黄茶' ? 'Yellow Tea' :
            c.name === '乌龙茶' ? 'Oolong Tea' : getCatEnName(i + 1)
  }))
  const varRes = await categoryApi.allVarieties()
  varieties.value = varRes.data
}

function selectCategory(cat) {
  selectedCat.value = cat
}

function editCategory(cat) {
  catForm.value = { ...cat }
  catDialogVisible.value = true
}

async function saveCategory() {
  await categoryApi.save(catForm.value)
  ElMessage.success('保存成功')
  catDialogVisible.value = false
  loadData()
}

function quickAddVariety(cat) {
  varietyForm.value = { id: null, categoryId: cat.id, name: '', leafType: '', description: '' }
  selectedCat.value = cat
  varietyDialogVisible.value = true
}

function openVarietyDialog() {
  const cid = selectedCat.value ? selectedCat.value.id : (categories.value[0]?.id || '')
  varietyForm.value = { id: null, categoryId: cid, name: '', leafType: '', description: '' }
  varietyDialogVisible.value = true
}

function editVariety(row) {
  varietyForm.value = { ...row }
  varietyDialogVisible.value = true
}

async function saveVariety() {
  if (!varietyForm.value.name) {
    ElMessage.warning('请输入品种名称')
    return
  }
  if (!varietyForm.value.categoryId) {
    ElMessage.warning('请选择所属茶类')
    return
  }
  await categoryApi.saveVariety(varietyForm.value)
  ElMessage.success('保存成功')
  varietyDialogVisible.value = false
  loadData()
}

async function deleteVariety(id) {
  await ElMessageBox.confirm('确认删除该品种？相关工艺参数可能受到影响。', '提示', { type: 'warning' })
  await categoryApi.deleteVariety(id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.category-page { padding-bottom: 40px; }

/* 页面头部 */
.page-header {
  background: linear-gradient(135deg, #1b5e20 0%, #2e7d32 50%, #388e3c 100%);
  border-radius: 20px;
  padding: 36px 40px;
  margin-bottom: 28px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: white;
  position: relative;
  overflow: hidden;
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

.header-stats {
  display: flex; gap: 24px;
  position: relative; z-index: 1;
}
.h-stat {
  background: rgba(255,255,255,0.15);
  padding: 16px 28px; border-radius: 14px;
  backdrop-filter: blur(8px); border: 1px solid rgba(255,255,255,0.2);
  text-align: center; min-width: 90px;
}
.h-num { font-size: 28px; font-weight: 700; display: block; }
.h-label { font-size: 12px; opacity: 0.85; }

/* 分区标题 */
.section-bar {
  display: flex; align-items: center; gap: 10px;
  margin: 28px 0 18px;
}
.section-bar h2 { font-size: 18px; color: #1b5e20; font-weight: 600; }
.section-tip { font-size: 12px; color: #81c784; margin-left: 8px; }
.section-left { display: flex; align-items: center; gap: 10px; flex: 1; }

/* 六大茶类网格 */
.category-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}
.cat-card {
  background: white; border-radius: 16px; overflow: hidden;
  border: 2px solid transparent;
  box-shadow: 0 4px 16px rgba(0,0,0,0.06);
  transition: all 0.3s ease;
  cursor: pointer;
}
.cat-card:hover { transform: translateY(-4px); box-shadow: 0 12px 32px rgba(0,0,0,0.12); }
.cat-card.active {
  border-width: 2px;
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(0,0,0,0.14);
}

.cat-card-header {
  padding: 18px 20px;
  display: flex; align-items: center; gap: 12px;
  border-bottom: 1px solid #f1f8e9;
}
.cat-icon {
  width: 46px; height: 46px;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}
.cat-icon-img {
  width: 40px; height: 40px;
  object-fit: contain;
}
.cat-title { flex: 1; }
.cat-title h3 { font-size: 17px; color: #2c3e2c; font-weight: 600; }
.cat-en { font-size: 11px; color: #81c784; letter-spacing: 1px; }

.cat-card-body { padding: 16px 20px; }
.cat-desc {
  font-size: 13px; color: #5a7d5a; line-height: 1.7;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.cat-features { display: flex; flex-direction: column; gap: 4px; }
.f-item {
  font-size: 12px; color: #78909c;
}
.f-item strong { color: #455a64; font-weight: 500; }

.cat-card-footer {
  padding: 10px 20px 14px;
  display: flex; justify-content: space-between;
  border-top: 1px solid #f1f8e9;
}

/* 品种区域 */
.variety-section { margin-top: 8px; }

.empty-state {
  background: white; border-radius: 16px; padding: 48px;
  text-align: center; border: 1px dashed #c8e6c9;
}
.empty-state p { color: #90a4ae; margin: 12px 0 16px; }

.variety-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.variety-card {
  background: white; border-radius: 14px; padding: 18px;
  border: 1px solid #e8f5e9;
  box-shadow: 0 2px 10px rgba(0,0,0,0.04);
  transition: all 0.3s ease;
}
.variety-card:hover { transform: translateY(-3px); box-shadow: 0 8px 24px rgba(0,0,0,0.1); border-color: #c8e6c9; }

.v-header {
  display: flex; align-items: center; gap: 10px; margin-bottom: 10px;
}
.v-icon {
  width: 36px; height: 36px;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}
.v-icon-img {
  width: 28px; height: 28px;
  object-fit: contain;
}
.v-title { flex: 1; }
.v-title h4 { font-size: 15px; color: #2c3e2c; font-weight: 600; margin-bottom: 2px; }
.v-desc {
  font-size: 12px; color: #78909c; line-height: 1.6;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 58px;
}
.v-actions {
  display: flex; gap: 8px;
  justify-content: flex-end;
}

/* 动画 */
.fade-enter-active, .fade-leave-active { transition: opacity 0.4s ease, transform 0.4s ease; }
.fade-enter-from, .fade-leave-to { opacity: 0; transform: translateY(12px); }

/* 响应式 */
@media (max-width: 1100px) {
  .variety-grid { grid-template-columns: repeat(3, 1fr); }
}
@media (max-width: 900px) {
  .category-grid { grid-template-columns: repeat(2, 1fr); }
  .variety-grid { grid-template-columns: repeat(2, 1fr); }
  .page-header { flex-direction: column; align-items: flex-start; gap: 20px; }
}
@media (max-width: 600px) {
  .category-grid { grid-template-columns: 1fr; }
  .variety-grid { grid-template-columns: 1fr; }
  .page-header { padding: 24px; }
  .header-text h1 { font-size: 20px; }
}
</style>
