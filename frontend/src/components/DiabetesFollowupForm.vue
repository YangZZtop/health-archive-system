<script setup>
/**
 * 糖尿病随访表单
 * 参照 PRD 5.5 糖尿病随访表单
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
  // 血压
  systolicBP: props.record?.systolicBP || '',
  diastolicBP: props.record?.diastolicBP || '',
  // 血糖
  fastingGlucose: props.record?.fastingGlucose || '',
  // 足背动脉搏
  dorsalisPedis: props.record?.dorsalisPedis || '',
  weakenedSide: props.record?.weakenedSide || [],
  absentSide: props.record?.absentSide || [],
  // 生活方式
  smoking: props.record?.smoking || '',
  drinking: props.record?.drinking || '',
  // 服药情况
  medicationCompliance: props.record?.medicationCompliance || '',
  medicine1Name: props.record?.medicine1Name || '',
  medicine1Usage: props.record?.medicine1Usage || '',
  medicine2Name: props.record?.medicine2Name || '',
  medicine2Usage: props.record?.medicine2Usage || '',
  // 控制评价
  controlEvaluation: props.record?.controlEvaluation || '',
  guidance: props.record?.guidance || '',
  nextFollowupDate: props.record?.nextFollowupDate || '',
  doctorSignature: props.record?.doctorSignature || ''
})

const methodOptions = ['门诊', '家庭', '电话']
const symptomOptions = ['无症状', '多饮', '多食', '多尿', '其他']
const dorsalisOptions = ['触及正常', '减弱', '消失']
const sideOptions = ['双侧', '左侧', '右侧']
const complianceOptions = ['规律', '间断', '不服药']
const evaluationOptions = ['满意', '不满意']

const handleSubmit = () => {
  if (!form.value.doctorName || !form.value.fastingGlucose) {
    alert('请填写必填项（责任医生、空腹血糖）')
    return
  }
  emit('submit', { ...form.value, residentId: props.resident.id, type: 'diabetes' })
}
</script>

<template>
  <div class="space-y-6">
    <h3 class="text-lg font-semibold border-b pb-2">糖尿病随访记录</h3>
    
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

    <div class="grid grid-cols-3 gap-4">
      <div class="space-y-2">
        <label class="text-sm font-medium">空腹血糖(mmol/L) *</label>
        <input v-model="form.fastingGlucose" type="number" step="0.1" class="input" placeholder="5.6" />
      </div>
      <div class="space-y-2">
        <label class="text-sm font-medium">收缩压(mmHg)</label>
        <input v-model="form.systolicBP" type="number" class="input" placeholder="120" />
      </div>
      <div class="space-y-2">
        <label class="text-sm font-medium">舒张压(mmHg)</label>
        <input v-model="form.diastolicBP" type="number" class="input" placeholder="80" />
      </div>
    </div>

    <!-- 足背动脉搏 -->
    <div class="space-y-2">
      <label class="text-sm font-medium">足背动脉搏动</label>
      <select v-model="form.dorsalisPedis" class="select w-1/3">
        <option value="">请选择</option>
        <option v-for="d in dorsalisOptions" :key="d" :value="d">{{ d }}</option>
      </select>
      <div v-if="form.dorsalisPedis === '减弱'" class="flex gap-2 mt-2">
        <span class="text-sm text-muted-foreground">减弱部位：</span>
        <label v-for="s in sideOptions" :key="s" class="flex items-center gap-1">
          <input type="checkbox" :value="s" v-model="form.weakenedSide" class="rounded" />
          <span class="text-sm">{{ s }}</span>
        </label>
      </div>
      <div v-if="form.dorsalisPedis === '消失'" class="flex gap-2 mt-2">
        <span class="text-sm text-muted-foreground">消失部位：</span>
        <label v-for="s in sideOptions" :key="s" class="flex items-center gap-1">
          <input type="checkbox" :value="s" v-model="form.absentSide" class="rounded" />
          <span class="text-sm">{{ s }}</span>
        </label>
      </div>
    </div>

    <div class="grid grid-cols-2 gap-4">
      <div class="space-y-2">
        <label class="text-sm font-medium">吸烟(支/天)</label>
        <input v-model="form.smoking" type="number" class="input" placeholder="0" />
      </div>
      <div class="space-y-2">
        <label class="text-sm font-medium">饮酒(两/天)</label>
        <input v-model="form.drinking" type="number" class="input" placeholder="0" />
      </div>
    </div>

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
      <label class="text-sm font-medium">控制评价</label>
      <div class="flex gap-4">
        <label v-for="e in evaluationOptions" :key="e" class="flex items-center gap-1">
          <input type="radio" :value="e" v-model="form.controlEvaluation" />
          <span class="text-sm">{{ e }}</span>
        </label>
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
