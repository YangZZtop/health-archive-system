<script setup>
/**
 * 严重精神障碍随访表单
 * 参照 PRD 5.6 严重精神障碍随访表单
 */
import { ref, defineProps, defineEmits } from 'vue'

const props = defineProps({
  resident: { type: Object, required: true },
  record: { type: Object, default: null }
})

const emit = defineEmits(['submit', 'cancel'])

const form = ref({
  followupDate: props.record?.followupDate || new Date().toISOString().split('T')[0],
  doctorName: props.record?.doctorName || '',
  followupMethod: props.record?.followupMethod || [],
  symptoms: props.record?.symptoms || [],
  otherSymptom: props.record?.otherSymptom || '',
  // 风险评估
  riskLevel: props.record?.riskLevel || '',
  // 日常生活
  dailyLiving: props.record?.dailyLiving || '',
  // 服药情况
  medicationCompliance: props.record?.medicationCompliance || '',
  medicine1Name: props.record?.medicine1Name || '',
  medicine1Usage: props.record?.medicine1Usage || '',
  medicine2Name: props.record?.medicine2Name || '',
  medicine2Usage: props.record?.medicine2Usage || '',
  // 医生指导
  guidance: props.record?.guidance || '',
  nextFollowupDate: props.record?.nextFollowupDate || '',
  doctorSignature: props.record?.doctorSignature || ''
})

const methodOptions = ['门诊', '家庭', '电话']
const symptomOptions = ['幻觉', '交流困难', '猜疑', '其他']
const riskOptions = ['安全', '需观察', '需警惕']
const dailyOptions = ['良好', '一般', '较差']
const complianceOptions = ['规律', '间断', '不服药']

const handleSubmit = () => {
  if (!form.value.doctorName || !form.value.riskLevel) {
    alert('请填写必填项（责任医生、风险等级）')
    return
  }
  emit('submit', { ...form.value, residentId: props.resident.id, type: 'mental_disorder' })
}
</script>

<template>
  <div class="space-y-6">
    <h3 class="text-lg font-semibold border-b pb-2">严重精神障碍随访记录</h3>
    
    <div class="grid grid-cols-3 gap-4 p-4 bg-muted/30 rounded-lg">
      <div><span class="text-muted-foreground text-sm">姓名</span><div class="font-medium">{{ resident.name }}</div></div>
      <div><span class="text-muted-foreground text-sm">年龄</span><div class="font-medium">{{ resident.age }}岁</div></div>
      <div><span class="text-muted-foreground text-sm">家庭编号</span><div class="font-medium">{{ resident.familyCode }}</div></div>
    </div>

    <div class="grid grid-cols-2 gap-4">
      <div class="space-y-2">
        <label class="text-sm font-medium">随访日期 *</label>
        <input v-model="form.followupDate" type="date" class="input" />
      </div>
      <div class="space-y-2">
        <label class="text-sm font-medium">责任医生 *</label>
        <input v-model="form.doctorName" class="input" placeholder="请输入医生姓名" />
      </div>
    </div>

    <div class="space-y-2">
      <label class="text-sm font-medium">随访方式 *</label>
      <div class="flex gap-4">
        <label v-for="m in methodOptions" :key="m" class="flex items-center gap-1">
          <input type="checkbox" :value="m" v-model="form.followupMethod" class="rounded" />
          <span class="text-sm">{{ m }}</span>
        </label>
      </div>
    </div>

    <div class="space-y-2">
      <label class="text-sm font-medium">症状</label>
      <div class="flex flex-wrap gap-3">
        <label v-for="s in symptomOptions" :key="s" class="flex items-center gap-1">
          <input type="checkbox" :value="s" v-model="form.symptoms" class="rounded" />
          <span class="text-sm">{{ s }}</span>
        </label>
      </div>
      <input v-if="form.symptoms.includes('其他')" v-model="form.otherSymptom" class="input mt-2" placeholder="其他症状描述" />
    </div>

    <!-- 风险评估 -->
    <div class="space-y-2">
      <label class="text-sm font-medium">风险等级 *</label>
      <div class="flex gap-4">
        <label v-for="r in riskOptions" :key="r" class="flex items-center gap-1">
          <input type="radio" :value="r" v-model="form.riskLevel" />
          <span :class="['text-sm', r === '需警惕' ? 'text-red-500 font-medium' : r === '需观察' ? 'text-yellow-600' : '']">{{ r }}</span>
        </label>
      </div>
    </div>

    <!-- 日常生活 -->
    <div class="space-y-2">
      <label class="text-sm font-medium">生活能力</label>
      <select v-model="form.dailyLiving" class="select w-1/3">
        <option value="">请选择</option>
        <option v-for="d in dailyOptions" :key="d" :value="d">{{ d }}</option>
      </select>
    </div>

    <!-- 服药情况 -->
    <div class="space-y-3">
      <label class="text-sm font-medium">服药情况</label>
      <select v-model="form.medicationCompliance" class="select w-1/3">
        <option value="">服药依从性</option>
        <option v-for="c in complianceOptions" :key="c" :value="c">{{ c }}</option>
      </select>
      <div class="grid grid-cols-2 gap-4">
        <div class="space-y-1">
          <input v-model="form.medicine1Name" class="input" placeholder="药品1名称" />
          <input v-model="form.medicine1Usage" class="input" placeholder="药品1用法用量" />
        </div>
        <div class="space-y-1">
          <input v-model="form.medicine2Name" class="input" placeholder="药品2名称" />
          <input v-model="form.medicine2Usage" class="input" placeholder="药品2用法用量" />
        </div>
      </div>
    </div>

    <div class="space-y-2">
      <label class="text-sm font-medium">指导意见</label>
      <textarea v-model="form.guidance" class="input min-h-[60px]" placeholder="请输入医生指导意见"></textarea>
    </div>

    <div class="grid grid-cols-2 gap-4">
      <div class="space-y-2">
        <label class="text-sm font-medium">下次随访日期</label>
        <input v-model="form.nextFollowupDate" type="date" class="input" />
      </div>
      <div class="space-y-2">
        <label class="text-sm font-medium">医生签字</label>
        <input v-model="form.doctorSignature" class="input" placeholder="打印后手写签名" />
      </div>
    </div>

    <div class="flex justify-end gap-2 pt-4 border-t">
      <button @click="emit('cancel')" class="btn-secondary">取消</button>
      <button @click="handleSubmit" class="btn-primary">保存</button>
    </div>
  </div>
</template>
