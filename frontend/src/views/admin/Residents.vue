<script setup>
/**
 * 区域管理端 - 居民管理列表
 * 支持搜索、筛选、分页、统计 - 已接入真实API
 */
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { residentApi, communityApi } from '@/services/api'
import Pagination from '@/components/Pagination.vue'

const router = useRouter()

// 加载状态
const loading = ref(false)
const statsLoading = ref(false)

// 搜索和筛选
const searchKeyword = ref('')
const filterCommunity = ref('')
const filterDistrict = ref('')
const filterTag = ref('')
const filterGender = ref('')
const ageMin = ref('')
const ageMax = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 数据
const residents = ref([])
const stats = ref({ total: 0, hypertension: 0, diabetes: 0, children: 0, mentalDisorder: 0 })
const communities = ref([])
const tags = ['高血压', '糖尿病', '儿童', '精神障碍']

// 标签映射
const tagMap = {
  '高血压': 'hypertension',
  '糖尿病': 'diabetes',
  '儿童': 'child',
  '精神障碍': 'mental_disorder'
}
const tagMapReverse = {
  'hypertension': '高血压',
  'diabetes': '糖尿病',
  'child': '儿童',
  'mental_disorder': '精神障碍'
}

// 联动小区
const availableDistricts = computed(() => {
  const comm = communities.value.find(c => c.id === filterCommunity.value)
  return comm?.districts || []
})

// 加载社区列表
const loadCommunities = async () => {
  try {
    const res = await communityApi.list()
    if (res.code === 200) {
      communities.value = res.data || []
    }
  } catch (e) {
    console.error('加载社区失败', e)
  }
}

// 加载统计数据
const loadStats = async () => {
  statsLoading.value = true
  try {
    const res = await residentApi.stats()
    if (res.code === 200) {
      stats.value = res.data
    }
  } catch (e) {
    console.error('加载统计失败', e)
  } finally {
    statsLoading.value = false
  }
}

// 加载居民列表
const loadResidents = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    if (searchKeyword.value) params.keyword = searchKeyword.value
    if (filterCommunity.value) params.communityId = filterCommunity.value
    if (filterDistrict.value) params.districtId = filterDistrict.value
    if (filterGender.value) params.gender = filterGender.value === '男' ? 'M' : 'F'
    if (filterTag.value) {
      const tag = tagMap[filterTag.value]
      if (tag === 'child' || tag === 'mental_disorder') {
        params.populationTag = tag
      } else {
        params.diseaseTag = tag
      }
    }
    if (ageMin.value) params.ageMin = Number(ageMin.value)
    if (ageMax.value) params.ageMax = Number(ageMax.value)
    
    const res = await residentApi.list(params)
    if (res.code === 200) {
      residents.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载居民失败', e)
  } finally {
    loading.value = false
  }
}

// 监听筛选变化
watch([searchKeyword, filterCommunity, filterDistrict, filterTag, filterGender, ageMin, ageMax], () => {
  currentPage.value = 1
  loadResidents()
}, { debounce: 300 })

watch([currentPage, pageSize], loadResidents)

// 重置筛选
const resetFilters = () => {
  searchKeyword.value = ''
  filterCommunity.value = ''
  filterDistrict.value = ''
  filterTag.value = ''
  filterGender.value = ''
  ageMin.value = ''
  ageMax.value = ''
  currentPage.value = 1
}

const viewDetail = (id) => router.push(`/admin/resident/${id}`)

// 解析标签显示
const getDisplayTags = (resident) => {
  const tags = []
  if (resident.diseaseTags) {
    resident.diseaseTags.split(',').forEach(t => {
      if (tagMapReverse[t]) tags.push(tagMapReverse[t])
    })
  }
  if (resident.populationTag && tagMapReverse[resident.populationTag]) {
    tags.push(tagMapReverse[resident.populationTag])
  }
  return tags
}

// 新增居民弹窗
const showAddModal = ref(false)
const newResident = ref({
  name: '', idCard: '', gender: 'M', phone: '', birthDate: '',
  districtId: '', familyCode: '', address: '', isHouseholder: true
})
const addLoading = ref(false)

const handleAdd = async () => {
  if (!newResident.value.name || !newResident.value.idCard || !newResident.value.districtId) {
    alert('请填写必填项（姓名、身份证号、小区）')
    return
  }
  addLoading.value = true
  try {
    const res = await residentApi.create(newResident.value)
    if (res.code === 200) {
      showAddModal.value = false
      newResident.value = { name: '', idCard: '', gender: 'M', phone: '', birthDate: '', districtId: '', familyCode: '', address: '', isHouseholder: true }
      loadResidents()
      loadStats()
    } else {
      alert(res.message || '新增失败')
    }
  } catch (e) {
    alert(e.response?.data?.message || '新增失败')
  } finally {
    addLoading.value = false
  }
}

// 标记人群弹窗
const showTagModal = ref(false)
const selectedResident = ref(null)
const selectedTag = ref('')

const openTagModal = (resident) => {
  selectedResident.value = resident
  showTagModal.value = true
}

const handleAddTag = async () => {
  if (!selectedTag.value || !selectedResident.value) return
  
  const tag = tagMap[selectedTag.value]
  const updateData = {}
  
  if (tag === 'child' || tag === 'mental_disorder') {
    updateData.populationTag = tag
  } else {
    const currentTags = selectedResident.value.diseaseTags || ''
    const tagsArr = currentTags ? currentTags.split(',') : []
    if (!tagsArr.includes(tag)) {
      tagsArr.push(tag)
      updateData.diseaseTags = tagsArr.join(',')
    }
  }
  
  try {
    const res = await residentApi.update(selectedResident.value.id, updateData)
    if (res.code === 200) {
      loadResidents()
      loadStats()
    } else {
      alert(res.message || '标记失败')
    }
  } catch (e) {
    alert(e.response?.data?.message || '标记失败')
  }
  
  showTagModal.value = false
  selectedTag.value = ''
}

// 删除居民
const handleDelete = async (resident) => {
  if (!confirm(`确定删除居民 ${resident.name} 吗？`)) return
  
  try {
    const res = await residentApi.delete(resident.id)
    if (res.code === 200) {
      loadResidents()
      loadStats()
    } else {
      alert(res.message || '删除失败')
    }
  } catch (e) {
    alert(e.response?.data?.message || '删除失败')
  }
}

// 初始化
onMounted(() => {
  loadCommunities()
  loadStats()
  loadResidents()
})
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h1 class="text-xl font-semibold">居民管理</h1>
      <button @click="showAddModal = true" class="btn-primary">+ 新增居民</button>
    </div>

    <!-- 统计卡片 -->
    <div class="grid grid-cols-5 gap-4">
      <div class="card p-4 text-center">
        <div class="text-2xl font-bold text-primary">{{ stats.total }}</div>
        <div class="text-sm text-muted-foreground">总人数</div>
      </div>
      <div class="card p-4 text-center">
        <div class="text-2xl font-bold text-orange-500">{{ stats.hypertension }}</div>
        <div class="text-sm text-muted-foreground">高血压</div>
      </div>
      <div class="card p-4 text-center">
        <div class="text-2xl font-bold text-red-500">{{ stats.diabetes }}</div>
        <div class="text-sm text-muted-foreground">糖尿病</div>
      </div>
      <div class="card p-4 text-center">
        <div class="text-2xl font-bold text-green-500">{{ stats.children }}</div>
        <div class="text-sm text-muted-foreground">儿童</div>
      </div>
      <div class="card p-4 text-center">
        <div class="text-2xl font-bold text-purple-500">{{ stats.mentalDisorder }}</div>
        <div class="text-sm text-muted-foreground">精神障碍</div>
      </div>
    </div>

    <!-- 搜索筛选 -->
    <div class="card p-4">
      <div class="flex flex-wrap gap-4 items-end">
        <div class="space-y-1">
          <label class="text-xs text-muted-foreground">搜索</label>
          <input v-model="searchKeyword" type="text" class="input w-48" placeholder="姓名/家庭编码..." />
        </div>
        <div class="space-y-1">
          <label class="text-xs text-muted-foreground">社区</label>
          <select v-model="filterCommunity" class="select w-36">
            <option value="">全部社区</option>
            <option v-for="c in communities" :key="c.id" :value="c.id">{{ c.name }}</option>
          </select>
        </div>
        <div class="space-y-1">
          <label class="text-xs text-muted-foreground">小区</label>
          <select v-model="filterDistrict" class="select w-36" :disabled="!filterCommunity">
            <option value="">全部小区</option>
            <option v-for="d in availableDistricts" :key="d.id" :value="d.id">{{ d.name }}</option>
          </select>
        </div>
        <div class="space-y-1">
          <label class="text-xs text-muted-foreground">人群标签</label>
          <select v-model="filterTag" class="select w-32">
            <option value="">全部</option>
            <option v-for="t in tags" :key="t" :value="t">{{ t }}</option>
          </select>
        </div>
        <div class="space-y-1">
          <label class="text-xs text-muted-foreground">性别</label>
          <select v-model="filterGender" class="select w-24">
            <option value="">全部</option>
            <option value="男">男</option>
            <option value="女">女</option>
          </select>
        </div>
        <div class="space-y-1">
          <label class="text-xs text-muted-foreground">年龄范围</label>
          <div class="flex items-center gap-1">
            <input v-model="ageMin" type="number" class="input w-16" placeholder="最小" />
            <span class="text-muted-foreground">-</span>
            <input v-model="ageMax" type="number" class="input w-16" placeholder="最大" />
          </div>
        </div>
        <button @click="resetFilters" class="btn-secondary h-9">重置</button>
      </div>
    </div>

    <!-- 列表 -->
    <div class="card">
      <div v-if="loading" class="p-8 text-center text-muted-foreground">加载中...</div>
      <table v-else class="table">
        <thead>
          <tr>
            <th>姓名</th>
            <th>身份证号</th>
            <th>性别</th>
            <th>年龄</th>
            <th>家庭编码</th>
            <th>社区/小区</th>
            <th>责任医生</th>
            <th>人群标签</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="r in residents" :key="r.id">
            <td class="font-medium">{{ r.name }}</td>
            <td class="text-muted-foreground text-sm">{{ r.idCard }}</td>
            <td>{{ r.gender === 'M' ? '男' : '女' }}</td>
            <td>{{ r.age }}</td>
            <td><span class="badge-primary">{{ r.familyCode }}</span></td>
            <td class="text-sm">{{ r.communityName }} / {{ r.districtName }}</td>
            <td>{{ r.registerDoctor || '-' }}</td>
            <td>
              <div class="flex flex-wrap gap-1">
                <span v-for="tag in getDisplayTags(r)" :key="tag" :class="[
                  'badge',
                  tag === '高血压' ? 'badge-warning' : '',
                  tag === '糖尿病' ? 'badge-destructive' : '',
                  tag === '儿童' ? 'badge-success' : '',
                  tag === '精神障碍' ? 'bg-purple-100 text-purple-600' : ''
                ]">{{ tag }}</span>
                <span v-if="!getDisplayTags(r).length" class="text-muted-foreground text-xs">-</span>
              </div>
            </td>
            <td>
              <div class="flex gap-1">
                <button @click="viewDetail(r.id)" class="btn-ghost btn-sm">查看</button>
                <button @click="openTagModal(r)" class="btn-ghost btn-sm">标记</button>
                <button @click="handleDelete(r)" class="btn-ghost btn-sm text-destructive">删除</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="!loading && !residents.length" class="p-8 text-center text-muted-foreground">暂无数据</div>
      <Pagination
        v-if="total > 0"
        :total="total"
        v-model:currentPage="currentPage"
        v-model:pageSize="pageSize"
      />
    </div>

    <!-- 新增居民弹窗 -->
    <div v-if="showAddModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
      <div class="card w-[600px]">
        <div class="card-header">
          <h2 class="card-title">新增居民</h2>
        </div>
        <div class="card-content space-y-4">
          <div class="grid grid-cols-2 gap-4">
            <div class="space-y-2">
              <label class="text-sm font-medium">姓名 *</label>
              <input v-model="newResident.name" class="input" />
            </div>
            <div class="space-y-2">
              <label class="text-sm font-medium">身份证号 *</label>
              <input v-model="newResident.idCard" class="input" maxlength="18" />
            </div>
            <div class="space-y-2">
              <label class="text-sm font-medium">出生日期</label>
              <input v-model="newResident.birthDate" type="date" class="input" />
            </div>
            <div class="space-y-2">
              <label class="text-sm font-medium">性别</label>
              <select v-model="newResident.gender" class="select">
                <option value="M">男</option>
                <option value="F">女</option>
              </select>
            </div>
            <div class="space-y-2">
              <label class="text-sm font-medium">联系电话</label>
              <input v-model="newResident.phone" class="input" />
            </div>
            <div class="space-y-2">
              <label class="text-sm font-medium">所属小区 *</label>
              <select v-model="newResident.districtId" class="select">
                <option value="">请选择</option>
                <template v-for="c in communities" :key="c.id">
                  <option v-for="d in c.districts" :key="d.id" :value="d.id">{{ c.name }} - {{ d.name }}</option>
                </template>
              </select>
            </div>
            <div class="space-y-2">
              <label class="text-sm font-medium">家庭编码</label>
              <input v-model="newResident.familyCode" class="input" placeholder="留空自动生成" />
            </div>
            <div class="space-y-2">
              <label class="text-sm font-medium">详细地址</label>
              <input v-model="newResident.address" class="input" />
            </div>
          </div>
          <div class="flex items-center gap-2">
            <input type="checkbox" v-model="newResident.isHouseholder" id="householder" />
            <label for="householder" class="text-sm">设为户主</label>
          </div>
          <div class="flex justify-end gap-2 pt-4">
            <button @click="showAddModal = false" class="btn-secondary" :disabled="addLoading">取消</button>
            <button @click="handleAdd" class="btn-primary" :disabled="addLoading">
              {{ addLoading ? '提交中...' : '确认' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 标记人群弹窗 -->
    <div v-if="showTagModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
      <div class="card w-[400px]">
        <div class="card-header">
          <h2 class="card-title">标记人群 - {{ selectedResident?.name }}</h2>
        </div>
        <div class="card-content space-y-4">
          <div class="space-y-2">
            <label class="text-sm font-medium">当前标签</label>
            <div class="flex flex-wrap gap-1">
              <span v-for="tag in getDisplayTags(selectedResident)" :key="tag" class="badge">{{ tag }}</span>
              <span v-if="!getDisplayTags(selectedResident).length" class="text-muted-foreground text-sm">无</span>
            </div>
          </div>
          <div class="space-y-2">
            <label class="text-sm font-medium">添加标签</label>
            <select v-model="selectedTag" class="select">
              <option value="">请选择</option>
              <option v-for="t in tags" :key="t" :value="t">{{ t }}</option>
            </select>
          </div>
          <p class="text-xs text-muted-foreground">区域管理员可添加所有标签，包括精神障碍</p>
          <div class="flex justify-end gap-2 pt-4">
            <button @click="showTagModal = false" class="btn-secondary">取消</button>
            <button @click="handleAddTag" class="btn-primary">确认</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
