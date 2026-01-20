<script setup>
/**
 * 区域管理端 - 居民详情页
 * 包含基本信息、体检档案、随访档案 - 已接入真实API
 * 支持查看详情和打印功能
 */
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { residentApi, checkupApi, followupApi } from '@/services/api'
import AdultCheckupForm from '@/components/AdultCheckupForm.vue'
import ChildCheckupForm from '@/components/ChildCheckupForm.vue'
import HypertensionFollowupForm from '@/components/HypertensionFollowupForm.vue'
import DiabetesFollowupForm from '@/components/DiabetesFollowupForm.vue'
import MentalDisorderFollowupForm from '@/components/MentalDisorderFollowupForm.vue'

const route = useRoute()
const router = useRouter()
const residentId = computed(() => route.params.id)

const loading = ref(false)
const activeTab = ref('info')
const tabs = [
  { key: 'info', name: '基本信息' },
  { key: 'checkup', name: '体检档案' },
  { key: 'followup', name: '随访档案' },
]

const resident = ref(null)
const familyMembers = ref([])
const checkupType = ref('adult')
const checkupRecords = ref([])
const followupRecords = ref([])

// 查看详情弹窗
const showDetailModal = ref(false)
const detailType = ref('')
const detailRecord = ref(null)

const tagMapReverse = { 'hypertension': '高血压', 'diabetes': '糖尿病', 'child': '儿童', 'mental_disorder': '精神障碍' }

const getDisplayTags = (r) => {
  if (!r) return []
  const tags = []
  if (r.diseaseTags) r.diseaseTags.split(',').forEach(t => { if (tagMapReverse[t]) tags.push(tagMapReverse[t]) })
  if (r.populationTag && tagMapReverse[r.populationTag]) tags.push(tagMapReverse[r.populationTag])
  return tags
}

const loadResident = async () => {
  loading.value = true
  try {
    const res = await residentApi.get(residentId.value)
    if (res.code === 200) { resident.value = res.data; if (res.data.familyMembers) familyMembers.value = res.data.familyMembers }
  } catch (e) { console.error('加载居民详情失败', e) } finally { loading.value = false }
}

const loadCheckups = async () => {
  try { const res = await checkupApi.list(residentId.value); if (res.code === 200) checkupRecords.value = res.data || [] } catch (e) { console.error('加载体检档案失败', e) }
}

const loadFollowups = async () => {
  try { const res = await followupApi.list(residentId.value); if (res.code === 200) followupRecords.value = res.data || [] } catch (e) { console.error('加载随访档案失败', e) }
}

const showCheckupModal = ref(false)
const showFollowupModal = ref(false)
const currentFormType = ref('')

const openCheckupForm = (type) => { currentFormType.value = type; showCheckupModal.value = true }
const openFollowupForm = (type) => { currentFormType.value = type; showFollowupModal.value = true }
const viewCheckupDetail = (record) => { detailType.value = 'checkup'; detailRecord.value = record; showDetailModal.value = true }
const viewFollowupDetail = (record) => { detailType.value = 'followup'; detailRecord.value = record; showDetailModal.value = true }
const printReport = () => { window.print() }

const handleCheckupSubmit = async (data) => {
  try {
    const res = await checkupApi.create({ residentId: residentId.value, type: data.type, checkupDate: data.checkupDate, doctorName: data.doctorName, data: data })
    if (res.code === 200) { showCheckupModal.value = false; loadCheckups() } else { alert(res.message || '保存失败') }
  } catch (e) { alert(e.response?.data?.message || '保存失败') }
}

const handleFollowupSubmit = async (data) => {
  try {
    const res = await followupApi.create({ residentId: residentId.value, type: data.type, followupDate: data.followupDate, doctorName: data.doctorName, doctorSignature: data.doctorSignature, nextFollowupDate: data.nextFollowupDate, data: data })
    if (res.code === 200) { showFollowupModal.value = false; loadFollowups() } else { alert(res.message || '保存失败') }
  } catch (e) { alert(e.response?.data?.message || '保存失败') }
}

const handleDeleteCheckup = async (id) => { if (!confirm('确定删除此体检记录？')) return; try { const res = await checkupApi.delete(id); if (res.code === 200) loadCheckups() } catch (e) { alert('删除失败') } }
const handleDeleteFollowup = async (id) => { if (!confirm('确定删除此随访记录？')) return; try { const res = await followupApi.delete(id); if (res.code === 200) loadFollowups() } catch (e) { alert('删除失败') } }
const getFollowupTypeName = (type) => { const map = { hypertension: '高血压', diabetes: '糖尿病', mental_disorder: '精神障碍' }; return map[type] || type }
const parseDetailData = (record) => { if (!record) return {}; try { if (typeof record.data === 'string') return JSON.parse(record.data); return record.data || {} } catch { return {} } }

// 字段名中文映射
const fieldNameMap = {
  height: '身高(cm)', weight: '体重(kg)', bmi: 'BMI', waistline: '腰围(cm)',
  systolicBP: '收缩压(mmHg)', diastolicBP: '舒张压(mmHg)', heartRate: '心率(次/分)',
  fastingGlucose: '空腹血糖(mmol/L)', hemoglobin: '血红蛋白(g/L)', whiteBloodCell: '白细胞(×10⁹/L)',
  platelet: '血小板(×10⁹/L)', urineProtein: '尿蛋白', urineSugar: '尿糖', urineKetone: '尿酮体',
  alanineAminotransferase: '谷丙转氨酶(U/L)', aspartateAminotransferase: '谷草转氨酶(U/L)',
  totalBilirubin: '总胆红素(μmol/L)', albumin: '白蛋白(g/L)', creatinine: '肌酐(μmol/L)',
  bloodUreaNitrogen: '尿素氮(mmol/L)', totalCholesterol: '总胆固醇(mmol/L)',
  triglyceride: '甘油三酯(mmol/L)', ldlCholesterol: '低密度脂蛋白(mmol/L)', hdlCholesterol: '高密度脂蛋白(mmol/L)',
  ecgResult: '心电图', ecgAbnormal: '心电图异常描述', chestXray: '胸部X光', chestXrayAbnormal: '胸部X光异常描述',
  bUltrasound: 'B超', bUltrasoundAbnormal: 'B超异常描述',
  leftVision: '左眼视力', rightVision: '右眼视力', hearing: '听力', oralStatus: '口腔状况',
  symptoms: '症状', otherSymptom: '其他症状', followupMethod: '随访方式',
  smoking: '吸烟(支/天)', drinking: '饮酒(两/天)', saltIntake: '摄盐情况',
  medicationCompliance: '服药依从性', medicine1Name: '药品1名称', medicine1Usage: '药品1用法',
  medicine2Name: '药品2名称', medicine2Usage: '药品2用法', controlEvaluation: '控制评价',
  guidance: '指导意见', riskLevel: '风险等级', dailyLiving: '生活能力',
  dorsalisPedis: '足背动脉搏动', weakenedSide: '减弱部位', absentSide: '消失部位'
}
const getFieldName = (key) => fieldNameMap[key] || key

onMounted(() => { loadResident(); loadCheckups(); loadFollowups() })
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center gap-4">
      <button @click="router.back()" class="btn-ghost btn-sm"><i class="mgc_arrow_left_line mr-1"></i> 返回</button>
      <h1 class="text-xl font-semibold">居民详情 - {{ resident?.name || '加载中...' }}</h1>
      <div class="flex gap-1 ml-auto"><span v-for="tag in getDisplayTags(resident)" :key="tag" class="badge badge-warning">{{ tag }}</span></div>
    </div>

    <div v-if="loading" class="p-8 text-center text-muted-foreground">加载中...</div>

    <template v-else-if="resident">
      <div class="border-b"><div class="flex gap-6"><button v-for="tab in tabs" :key="tab.key" @click="activeTab = tab.key" :class="['pb-3 text-sm font-medium border-b-2 transition-colors', activeTab === tab.key ? 'border-primary text-primary' : 'border-transparent text-muted-foreground hover:text-foreground']">{{ tab.name }}</button></div></div>

      <div v-if="activeTab === 'info'" class="grid grid-cols-2 gap-4">
        <div class="card p-4 space-y-3"><h3 class="font-medium flex items-center gap-2"><i class="mgc_user_3_line text-primary"></i> 个人信息</h3><div class="grid grid-cols-2 gap-y-2 text-sm"><span class="text-muted-foreground">姓名</span><span>{{ resident.name }}</span><span class="text-muted-foreground">身份证号</span><span>{{ resident.idCard }}</span><span class="text-muted-foreground">性别</span><span>{{ resident.gender === 'M' ? '男' : '女' }}</span><span class="text-muted-foreground">年龄</span><span>{{ resident.age }}岁</span><span class="text-muted-foreground">联系电话</span><span>{{ resident.phone || '-' }}</span><span class="text-muted-foreground">住址</span><span>{{ resident.address || '-' }}</span></div></div>
        <div class="card p-4 space-y-3"><h3 class="font-medium flex items-center gap-2"><i class="mgc_home_4_line text-primary"></i> 归属信息</h3><div class="grid grid-cols-2 gap-y-2 text-sm"><span class="text-muted-foreground">家庭编码</span><span class="badge-primary">{{ resident.familyCode }}</span><span class="text-muted-foreground">是否户主</span><span>{{ resident.isHouseholder ? '是' : '否' }}</span><span class="text-muted-foreground">所属社区</span><span>{{ resident.communityName || '-' }}</span><span class="text-muted-foreground">所属小区</span><span>{{ resident.districtName || '-' }}</span><span class="text-muted-foreground">责任医生</span><span>{{ resident.registerDoctor || '-' }}</span><span class="text-muted-foreground">建档时间</span><span>{{ resident.createdAt?.split(' ')[0] || '-' }}</span></div></div>
        <div v-if="familyMembers.length" class="card p-4 col-span-2"><h3 class="font-medium mb-3 flex items-center gap-2"><i class="mgc_group_line text-primary"></i> 家庭成员</h3><div class="flex gap-4 flex-wrap"><div v-for="m in familyMembers" :key="m.id" class="flex items-center gap-2 px-3 py-2 bg-muted rounded-md"><span class="w-8 h-8 rounded-full bg-primary/10 flex items-center justify-center text-primary text-sm">{{ m.name?.charAt(0) }}</span><div><div class="text-sm font-medium">{{ m.name }}</div><div class="text-xs text-muted-foreground">{{ m.age }}岁</div></div></div></div></div>
      </div>

      <div v-if="activeTab === 'checkup'" class="space-y-4">
        <div class="flex gap-4"><button @click="checkupType = 'adult'" :class="['btn-sm', checkupType === 'adult' ? 'btn-primary' : 'btn-secondary']">成人体检</button><button @click="checkupType = 'child'" :class="['btn-sm', checkupType === 'child' ? 'btn-primary' : 'btn-secondary']">儿童体检</button><button @click="openCheckupForm(checkupType)" class="btn-primary btn-sm ml-auto"><i class="mgc_add_line mr-1"></i> 添加{{ checkupType === 'adult' ? '成人' : '儿童' }}体检档案</button></div>
        <div class="card"><table class="table"><thead><tr><th>日期</th><th>类型</th><th>登记医生</th><th>操作</th></tr></thead><tbody><tr v-for="r in checkupRecords.filter(c => c.type === checkupType)" :key="r.id"><td>{{ r.checkupDate }}</td><td>{{ r.type === 'adult' ? '成人体检' : '儿童体检' }}</td><td>{{ r.doctorName }}</td><td><button @click="viewCheckupDetail(r)" class="btn-ghost btn-sm"><i class="mgc_eye_line"></i> 查看</button><button @click="handleDeleteCheckup(r.id)" class="btn-ghost btn-sm text-destructive"><i class="mgc_delete_2_line"></i> 删除</button></td></tr></tbody></table><div v-if="!checkupRecords.filter(c => c.type === checkupType).length" class="p-8 text-center text-muted-foreground">暂无{{ checkupType === 'adult' ? '成人' : '儿童' }}体检记录</div></div>
      </div>

      <div v-if="activeTab === 'followup'" class="space-y-4">
        <div class="flex gap-4"><button @click="openFollowupForm('hypertension')" class="btn-primary btn-sm"><i class="mgc_add_line mr-1"></i> 高血压随访</button><button @click="openFollowupForm('diabetes')" class="btn-primary btn-sm"><i class="mgc_add_line mr-1"></i> 糖尿病随访</button><button v-if="getDisplayTags(resident).includes('精神障碍')" @click="openFollowupForm('mental_disorder')" class="btn-primary btn-sm"><i class="mgc_add_line mr-1"></i> 精神障碍随访</button></div>
        <div class="card"><table v-if="followupRecords.length" class="table"><thead><tr><th>日期</th><th>类型</th><th>登记医生</th><th>下次随访</th><th>操作</th></tr></thead><tbody><tr v-for="r in followupRecords" :key="r.id"><td>{{ r.followupDate }}</td><td>{{ getFollowupTypeName(r.type) }}随访</td><td>{{ r.doctorName }}</td><td>{{ r.nextFollowupDate || '-' }}</td><td><button @click="viewFollowupDetail(r)" class="btn-ghost btn-sm"><i class="mgc_eye_line"></i> 查看</button><button @click="handleDeleteFollowup(r.id)" class="btn-ghost btn-sm text-destructive"><i class="mgc_delete_2_line"></i> 删除</button></td></tr></tbody></table><div v-else class="p-8 text-center text-muted-foreground">暂无随访记录</div></div>
      </div>
    </template>

    <div v-if="showCheckupModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 overflow-auto py-8"><div class="card w-[700px] max-h-[90vh] overflow-auto"><div class="p-6"><AdultCheckupForm v-if="currentFormType === 'adult'" :resident="resident" @submit="handleCheckupSubmit" @cancel="showCheckupModal = false" /><ChildCheckupForm v-else-if="currentFormType === 'child'" :resident="resident" @submit="handleCheckupSubmit" @cancel="showCheckupModal = false" /></div></div></div>
    <div v-if="showFollowupModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 overflow-auto py-8"><div class="card w-[700px] max-h-[90vh] overflow-auto"><div class="p-6"><HypertensionFollowupForm v-if="currentFormType === 'hypertension'" :resident="resident" @submit="handleFollowupSubmit" @cancel="showFollowupModal = false" /><DiabetesFollowupForm v-else-if="currentFormType === 'diabetes'" :resident="resident" @submit="handleFollowupSubmit" @cancel="showFollowupModal = false" /><MentalDisorderFollowupForm v-else-if="currentFormType === 'mental_disorder'" :resident="resident" @submit="handleFollowupSubmit" @cancel="showFollowupModal = false" /></div></div></div>

    <!-- 查看详情弹窗 -->
    <div v-if="showDetailModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 overflow-auto py-8 print:bg-white print:static print:p-0" @click.self="showDetailModal = false">
      <div class="card w-[700px] max-h-[90vh] overflow-auto print:max-h-none print:w-full print:shadow-none">
        <div class="p-6" id="print-content">
          <div class="flex items-center justify-between mb-6 print:mb-4">
            <h2 class="text-lg font-semibold flex items-center gap-2"><i :class="detailType === 'checkup' ? 'mgc_file_check_line' : 'mgc_stethoscope_line'" class="text-primary print:hidden"></i>{{ detailType === 'checkup' ? (detailRecord?.type === 'adult' ? '成人体检报告' : '儿童体检报告') : getFollowupTypeName(detailRecord?.type) + '随访记录' }}</h2>
            <div class="flex gap-2 print:hidden"><button @click="printReport" class="btn-secondary btn-sm"><i class="mgc_print_line mr-1"></i> 打印</button><button @click="showDetailModal = false" class="btn-ghost btn-sm text-lg">×</button></div>
          </div>
          <div class="mb-4 p-4 bg-muted/50 rounded-lg print:bg-gray-100"><div class="grid grid-cols-4 gap-4 text-sm"><div><span class="text-muted-foreground">姓名：</span>{{ resident?.name }}</div><div><span class="text-muted-foreground">性别：</span>{{ resident?.gender === 'M' ? '男' : '女' }}</div><div><span class="text-muted-foreground">年龄：</span>{{ resident?.age }}岁</div><div><span class="text-muted-foreground">身份证：</span>{{ resident?.idCard }}</div></div></div>
          <template v-if="detailType === 'checkup'"><div class="space-y-4"><div class="grid grid-cols-2 gap-4 text-sm"><div><span class="text-muted-foreground">体检日期：</span>{{ detailRecord?.checkupDate }}</div><div><span class="text-muted-foreground">登记医生：</span>{{ detailRecord?.doctorName }}</div></div><div class="border-t pt-4"><h3 class="font-medium mb-3">体检数据</h3><div class="grid grid-cols-2 gap-3 text-sm"><template v-for="(value, key) in parseDetailData(detailRecord)" :key="key"><div v-if="!['type', 'checkupDate', 'doctorName', 'residentId'].includes(key)" class="flex justify-between py-2 border-b border-dashed"><span class="text-muted-foreground">{{ getFieldName(key) }}</span><span>{{ Array.isArray(value) ? value.join('、') : (value || '-') }}</span></div></template></div></div></div></template>
          <template v-if="detailType === 'followup'"><div class="space-y-4"><div class="grid grid-cols-2 gap-4 text-sm"><div><span class="text-muted-foreground">随访日期：</span>{{ detailRecord?.followupDate }}</div><div><span class="text-muted-foreground">登记医生：</span>{{ detailRecord?.doctorName }}</div><div><span class="text-muted-foreground">下次随访：</span>{{ detailRecord?.nextFollowupDate || '-' }}</div><div><span class="text-muted-foreground">医生签名：</span>{{ detailRecord?.doctorSignature || '-' }}</div></div><div class="border-t pt-4"><h3 class="font-medium mb-3">随访数据</h3><div class="grid grid-cols-2 gap-3 text-sm"><template v-for="(value, key) in parseDetailData(detailRecord)" :key="key"><div v-if="!['type', 'followupDate', 'doctorName', 'doctorSignature', 'nextFollowupDate', 'residentId'].includes(key)" class="flex justify-between py-2 border-b border-dashed"><span class="text-muted-foreground">{{ getFieldName(key) }}</span><span>{{ Array.isArray(value) ? value.join('、') : (value || '-') }}</span></div></template></div></div></div></template>
          <div class="hidden print:block mt-8 pt-4 border-t text-sm text-muted-foreground"><div class="flex justify-between"><span>打印时间：{{ new Date().toLocaleString() }}</span><span>社区健康档案管理系统</span></div></div>
        </div>
      </div>
    </div>
  </div>
</template>

<style>
@media print { body * { visibility: hidden; } #print-content, #print-content * { visibility: visible; } #print-content { position: absolute; left: 0; top: 0; width: 100%; } }
</style>
