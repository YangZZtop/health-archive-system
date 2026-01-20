<script setup>
/**
 * 儿童健康档案表单（体检）
 * 参照 PRD 5.3 儿童健康档案表单
 */
import { ref, defineProps, defineEmits } from 'vue'

const props = defineProps({
  resident: { type: Object, required: true },
  record: { type: Object, default: null }
})

const emit = defineEmits(['submit', 'cancel'])

const form = ref({
  checkupDate: props.record?.checkupDate || new Date().toISOString().split('T')[0],
  doctorName: props.record?.doctorName || '',
  // 体格测量
  height: props.record?.height || '',
  weight: props.record?.weight || '',
  headCircumference: props.record?.headCircumference || '',
  // 健康筛查
  hemoglobin: props.record?.hemoglobin || '',
  visionStatus: props.record?.visionStatus || '',
  teethStatus: props.record?.teethStatus || '',
  // 发育情况
  developmentStatus: props.record?.developmentStatus || '',
  // 医生指导
  guidance: props.record?.guidance || ''
})

const visionOptions = ['正常', '可疑', '异常']
const teethOptions = ['正常', '缺齿', '龋齿']
const developmentOptions = ['正常', '可疑', '异常']

const handleSubmit = () => {
  if (!form.value.doctorName || !form.value.height || !form.value.weight) {
    alert('请填写必填项')
    return
  }
  emit('submit', { ...form.value, residentId: props.resident.id, type: 'child' })
}
</script>

<template>
  <div class="space-y-6">
    <h3 class="text-lg font-semibold border-b pb-2">儿童健康档案（体检）</h3>
    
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

    <!-- 体格测量 -->
    <div class="space-y-2">
      <label class="text-sm font-medium">体格测量</label>
      <div class="grid grid-cols-3 gap-4">
        <div class="space-y-1">
          <span class="text-xs text-muted-foreground">身高(cm) *</span>
          <input v-model="form.height" type="number" class="input" placeholder="120" />
        </div>
        <div class="space-y-1">
          <span class="text-xs text-muted-foreground">体重(kg) *</span>
          <input v-model="form.weight" type="number" class="input" placeholder="25" />
        </div>
        <div class="space-y-1">
          <span class="text-xs text-muted-foreground">头围(cm)</span>
          <input v-model="form.headCircumference" type="number" class="input" placeholder="50" />
        </div>
      </div>
    </div>

    <!-- 健康筛查 -->
    <div class="grid grid-cols-3 gap-4">
      <div class="space-y-2">
        <label class="text-sm font-medium">血红蛋白(g/L)</label>
        <input v-model="form.hemoglobin" type="number" class="input" placeholder="120" />
      </div>
      <div class="space-y-2">
        <label class="text-sm font-medium">视力状况</label>
        <select v-model="form.visionStatus" class="select">
          <option value="">请选择</option>
          <option v-for="v in visionOptions" :key="v" :value="v">{{ v }}</option>
        </select>
      </div>
      <div class="space-y-2">
        <label class="text-sm font-medium">牙齿状况</label>
        <select v-model="form.teethStatus" class="select">
          <option value="">请选择</option>
          <option v-for="t in teethOptions" :key="t" :value="t">{{ t }}</option>
        </select>
      </div>
    </div>

    <!-- 发育情况 -->
    <div class="space-y-2">
      <label class="text-sm font-medium">发育评估</label>
      <select v-model="form.developmentStatus" class="select w-1/3">
        <option value="">请选择</option>
        <option v-for="d in developmentOptions" :key="d" :value="d">{{ d }}</option>
      </select>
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
