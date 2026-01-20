<script setup>
/**
 * 成人健康档案表单（体检）
 * 参照 PRD 5.2 成人健康档案表单
 */
import { ref, defineProps, defineEmits } from 'vue'

const props = defineProps({
  resident: { type: Object, required: true },
  record: { type: Object, default: null } // 编辑时传入
})

const emit = defineEmits(['submit', 'cancel'])

const form = ref({
  checkupDate: props.record?.checkupDate || new Date().toISOString().split('T')[0],
  doctorName: props.record?.doctorName || '',
  // 症状
  symptoms: props.record?.symptoms || [],
  otherSymptom: props.record?.otherSymptom || '',
  // 体格测量
  height: props.record?.height || '',
  weight: props.record?.weight || '',
  systolicBP: props.record?.systolicBP || '',
  diastolicBP: props.record?.diastolicBP || '',
  fastingGlucose: props.record?.fastingGlucose || '',
  // 尿常规
  urineSugar: props.record?.urineSugar || '',
  urineProtein: props.record?.urineProtein || '',
  // 口腔
  oralStatus: props.record?.oralStatus || [],
  // 听力
  hearing: props.record?.hearing || '',
  // 视力
  leftVision: props.record?.leftVision || '',
  rightVision: props.record?.rightVision || '',
  // 心电图
  ecgResult: props.record?.ecgResult || '',
  ecgAbnormal: props.record?.ecgAbnormal || '',
  // 医生指导
  guidance: props.record?.guidance || ''
})

const symptomOptions = ['无症状', '头晕', '头疼', '心悸', '恶心', '呼吸困难', '多饮', '多尿', '体重下降', '其他']
const oralOptions = ['正常', '缺齿', '龋齿', '义齿']
const hearingOptions = ['听见', '听不清或无法听见']
const ecgOptions = ['正常', '异常']

const handleSubmit = () => {
  if (!form.value.doctorName || !form.value.height || !form.value.weight) {
    alert('请填写必填项')
    return
  }
  emit('submit', { ...form.value, residentId: props.resident.id, type: 'adult' })
}
</script>

<template>
  <div class="space-y-6">
    <h3 class="text-lg font-semibold border-b pb-2">成人健康档案（体检）</h3>
    
    <!-- 基本信息 -->
    <div class="grid grid-cols-3 gap-4 p-4 bg-muted/30 rounded-lg">
      <div><span class="text-muted-foreground text-sm">姓名</span><div class="font-medium">{{ resident.name }}</div></div>
      <div><span class="text-muted-foreground text-sm">年龄</span><div class="font-medium">{{ resident.age }}岁</div></div>
      <div><span class="text-muted-foreground text-sm">家庭编号</span><div class="font-medium">{{ resident.familyCode }}</div></div>
    </div>

    <!-- 体检日期和责任医生 -->
    <div class="grid grid-cols-2 gap-4">
      <div class="space-y-2">
        <label class="text-sm font-medium">体检日期 *</label>
        <input v-model="form.checkupDate" type="date" class="input" />
      </div>
      <div class="space-y-2">
        <label class="text-sm font-medium">责任医生 *</label>
        <input v-model="form.doctorName" class="input" placeholder="请输入医生姓名" />
      </div>
    </div>

    <!-- 症状 -->
    <div class="space-y-2">
      <label class="text-sm font-medium">症状选择</label>
      <div class="flex flex-wrap gap-2">
        <label v-for="s in symptomOptions" :key="s" class="flex items-center gap-1">
          <input type="checkbox" :value="s" v-model="form.symptoms" class="rounded" />
          <span class="text-sm">{{ s }}</span>
        </label>
      </div>
      <input v-if="form.symptoms.includes('其他')" v-model="form.otherSymptom" class="input mt-2" placeholder="其他症状描述" />
    </div>

    <!-- 体格测量 -->
    <div class="space-y-2">
      <label class="text-sm font-medium">体格测量</label>
      <div class="grid grid-cols-3 gap-4">
        <div class="space-y-1">
          <span class="text-xs text-muted-foreground">身高(cm) *</span>
          <input v-model="form.height" type="number" class="input" placeholder="170" />
        </div>
        <div class="space-y-1">
          <span class="text-xs text-muted-foreground">体重(kg) *</span>
          <input v-model="form.weight" type="number" class="input" placeholder="65" />
        </div>
        <div class="space-y-1">
          <span class="text-xs text-muted-foreground">空腹血糖(mmol/L)</span>
          <input v-model="form.fastingGlucose" type="number" step="0.1" class="input" placeholder="5.6" />
        </div>
        <div class="space-y-1">
          <span class="text-xs text-muted-foreground">收缩压(mmHg) *</span>
          <input v-model="form.systolicBP" type="number" class="input" placeholder="120" />
        </div>
        <div class="space-y-1">
          <span class="text-xs text-muted-foreground">舒张压(mmHg) *</span>
          <input v-model="form.diastolicBP" type="number" class="input" placeholder="80" />
        </div>
      </div>
    </div>

    <!-- 尿常规 -->
    <div class="grid grid-cols-2 gap-4">
      <div class="space-y-2">
        <label class="text-sm font-medium">尿糖</label>
        <input v-model="form.urineSugar" class="input" placeholder="阴性/+/++/+++" />
      </div>
      <div class="space-y-2">
        <label class="text-sm font-medium">尿蛋白</label>
        <input v-model="form.urineProtein" class="input" placeholder="阴性/+/++/+++" />
      </div>
    </div>

    <!-- 口腔/听力/视力 -->
    <div class="grid grid-cols-3 gap-4">
      <div class="space-y-2">
        <label class="text-sm font-medium">口腔状况</label>
        <div class="flex flex-wrap gap-2">
          <label v-for="o in oralOptions" :key="o" class="flex items-center gap-1">
            <input type="checkbox" :value="o" v-model="form.oralStatus" class="rounded" />
            <span class="text-xs">{{ o }}</span>
          </label>
        </div>
      </div>
      <div class="space-y-2">
        <label class="text-sm font-medium">听力状况</label>
        <select v-model="form.hearing" class="select">
          <option value="">请选择</option>
          <option v-for="h in hearingOptions" :key="h" :value="h">{{ h }}</option>
        </select>
      </div>
      <div class="space-y-2">
        <label class="text-sm font-medium">视力</label>
        <div class="flex gap-2">
          <input v-model="form.leftVision" class="input" placeholder="左眼" />
          <input v-model="form.rightVision" class="input" placeholder="右眼" />
        </div>
      </div>
    </div>

    <!-- 心电图 -->
    <div class="grid grid-cols-2 gap-4">
      <div class="space-y-2">
        <label class="text-sm font-medium">心电图结果</label>
        <select v-model="form.ecgResult" class="select">
          <option value="">请选择</option>
          <option v-for="e in ecgOptions" :key="e" :value="e">{{ e }}</option>
        </select>
      </div>
      <div v-if="form.ecgResult === '异常'" class="space-y-2">
        <label class="text-sm font-medium">异常描述</label>
        <input v-model="form.ecgAbnormal" class="input" placeholder="请描述异常情况" />
      </div>
    </div>

    <!-- 医生指导 -->
    <div class="space-y-2">
      <label class="text-sm font-medium">指导意见</label>
      <textarea v-model="form.guidance" class="input min-h-[80px]" placeholder="请输入医生指导意见"></textarea>
    </div>

    <!-- 操作按钮 -->
    <div class="flex justify-end gap-2 pt-4 border-t">
      <button @click="emit('cancel')" class="btn-secondary">取消</button>
      <button @click="handleSubmit" class="btn-primary">保存</button>
    </div>
  </div>
</template>
