<script setup>
/**
 * 区域管理端 - 社区管理
 * 管理社区、小区、医生账号 - 已接入真实 API
 */
import { ref, onMounted } from 'vue'
import { communityApi } from '@/services/api'

const loading = ref(false)
const communities = ref([])

// 加载社区列表
const loadCommunities = async () => {
  loading.value = true
  try {
    const res = await communityApi.list()
    if (res.code === 200) {
      communities.value = res.data || []
    }
  } catch (e) {
    console.error('加载社区失败', e)
  } finally {
    loading.value = false
  }
}

const expandedCommunity = ref(null)
const toggleExpand = (id) => {
  expandedCommunity.value = expandedCommunity.value === id ? null : id
}

// 新增社区
const showAddCommunityModal = ref(false)
const newCommunity = ref({ name: '' })
const addCommunityLoading = ref(false)

const handleAddCommunity = async () => {
  if (!newCommunity.value.name) {
    alert('请输入社区名称')
    return
  }
  addCommunityLoading.value = true
  try {
    const res = await communityApi.create(newCommunity.value)
    if (res.code === 200) {
      showAddCommunityModal.value = false
      newCommunity.value = { name: '' }
      loadCommunities()
    } else {
      alert(res.message || '新增失败')
    }
  } catch (e) {
    alert(e.response?.data?.message || '新增失败')
  } finally {
    addCommunityLoading.value = false
  }
}

// 删除社区
const handleDeleteCommunity = async (community) => {
  if (!confirm(`确定删除社区 ${community.name} 吗？此操作将同时删除该社区下的所有小区和医生账号。`)) return
  try {
    const res = await communityApi.delete(community.id)
    if (res.code === 200) {
      loadCommunities()
    } else {
      alert(res.message || '删除失败')
    }
  } catch (e) {
    alert(e.response?.data?.message || '删除失败')
  }
}

// 新增小区
const showAddDistrictModal = ref(false)
const selectedCommunityId = ref(null)
const newDistrict = ref({ name: '' })
const addDistrictLoading = ref(false)

const openAddDistrict = (communityId) => {
  selectedCommunityId.value = communityId
  newDistrict.value = { name: '' }
  showAddDistrictModal.value = true
}

const handleAddDistrict = async () => {
  if (!newDistrict.value.name) {
    alert('请输入小区名称')
    return
  }
  addDistrictLoading.value = true
  try {
    const res = await communityApi.createDistrict(selectedCommunityId.value, newDistrict.value)
    if (res.code === 200) {
      showAddDistrictModal.value = false
      newDistrict.value = { name: '' }
      loadCommunities()
    } else {
      alert(res.message || '新增失败')
    }
  } catch (e) {
    alert(e.response?.data?.message || '新增失败')
  } finally {
    addDistrictLoading.value = false
  }
}

// 删除小区
const handleDeleteDistrict = async (district) => {
  if (!confirm(`确定删除小区 ${district.name} 吗？`)) return
  try {
    const res = await communityApi.deleteDistrict(district.id)
    if (res.code === 200) {
      loadCommunities()
    } else {
      alert(res.message || '删除失败')
    }
  } catch (e) {
    alert(e.response?.data?.message || '删除失败')
  }
}

// 新增医生账号
const showAddDoctorModal = ref(false)
const newDoctor = ref({ username: '', name: '', phone: '', password: '', districtIds: [] })
const addDoctorLoading = ref(false)
const selectedCommunityForDoctor = ref(null)

const openAddDoctor = (community) => {
  selectedCommunityId.value = community.id
  selectedCommunityForDoctor.value = community
  newDoctor.value = { username: '', name: '', phone: '', password: '', districtIds: [] }
  showAddDoctorModal.value = true
}

const handleAddDoctor = async () => {
  if (!newDoctor.value.username || !newDoctor.value.name || !newDoctor.value.password) {
    alert('请填写必填项（用户名、姓名、密码）')
    return
  }
  addDoctorLoading.value = true
  try {
    const res = await communityApi.createDoctor(selectedCommunityId.value, newDoctor.value)
    if (res.code === 200) {
      showAddDoctorModal.value = false
      newDoctor.value = { username: '', name: '', phone: '', password: '', districtIds: [] }
      loadCommunities()
    } else {
      alert(res.message || '新增失败')
    }
  } catch (e) {
    alert(e.response?.data?.message || '新增失败')
  } finally {
    addDoctorLoading.value = false
  }
}

// 删除医生
const handleDeleteDoctor = async (doctor) => {
  if (!confirm(`确定删除医生账号 ${doctor.name} 吗？`)) return
  try {
    const res = await communityApi.deleteDoctor(doctor.id)
    if (res.code === 200) {
      loadCommunities()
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
})
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h1 class="text-xl font-semibold">社区管理</h1>
      <button @click="showAddCommunityModal = true" class="btn-primary">
        <i class="mgc_add_line mr-1"></i> 新增社区
      </button>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="p-8 text-center text-muted-foreground">加载中...</div>

    <!-- 社区列表 -->
    <div v-else class="space-y-4">
      <div v-for="community in communities" :key="community.id" class="card">
        <div class="p-4 flex items-center justify-between cursor-pointer" @click="toggleExpand(community.id)">
          <div class="flex items-center gap-3">
            <i class="mgc_building_1_line text-xl text-primary"></i>
            <div>
              <div class="font-medium">{{ community.name }}</div>
              <div class="text-sm text-muted-foreground">
                {{ community.districts?.length || 0 }} 个小区 · {{ community.doctors?.length || 0 }} 名医生
              </div>
            </div>
          </div>
          <div class="flex items-center gap-2">
            <button @click.stop="handleDeleteCommunity(community)" class="btn-ghost btn-sm text-destructive">
              <i class="mgc_delete_2_line"></i>
            </button>
            <i :class="['mgc_right_line transition-transform', expandedCommunity === community.id ? 'rotate-90' : '']"></i>
          </div>
        </div>
        
        <!-- 展开详情 -->
        <div v-if="expandedCommunity === community.id" class="border-t p-4 space-y-4">
          <!-- 小区管理 -->
          <div>
            <div class="flex items-center justify-between mb-2">
              <h3 class="text-sm font-medium flex items-center gap-2">
                <i class="mgc_home_4_line text-muted-foreground"></i> 小区列表
              </h3>
              <button @click.stop="openAddDistrict(community.id)" class="btn-ghost btn-sm">
                <i class="mgc_add_line mr-1"></i> 添加小区
              </button>
            </div>
            <div class="flex flex-wrap gap-2">
              <span v-for="d in community.districts" :key="d.id" class="badge-primary flex items-center gap-1">
                {{ d.name }}
                <button @click.stop="handleDeleteDistrict(d)" class="hover:text-destructive">
                  <i class="mgc_close_line text-xs"></i>
                </button>
              </span>
              <span v-if="!community.districts?.length" class="text-sm text-muted-foreground">暂无小区</span>
            </div>
          </div>
          
          <!-- 医生账号 -->
          <div>
            <div class="flex items-center justify-between mb-2">
              <h3 class="text-sm font-medium flex items-center gap-2">
                <i class="mgc_user_3_line text-muted-foreground"></i> 医生账号
              </h3>
              <button @click.stop="openAddDoctor(community)" class="btn-ghost btn-sm">
                <i class="mgc_add_line mr-1"></i> 添加医生
              </button>
            </div>
            <table v-if="community.doctors?.length" class="table">
              <thead>
                <tr>
                  <th>用户名</th>
                  <th>姓名</th>
                  <th>电话</th>
                  <th>管辖小区</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="doc in community.doctors" :key="doc.id">
                  <td>{{ doc.username }}</td>
                  <td>{{ doc.name }}</td>
                  <td>{{ doc.phone || '-' }}</td>
                  <td>
                    <span v-for="d in doc.districts" :key="d.id" class="badge-primary mr-1">{{ d.name }}</span>
                    <span v-if="!doc.districts?.length" class="text-muted-foreground">-</span>
                  </td>
                  <td>
                    <button class="btn-ghost btn-sm"><i class="mgc_edit_line"></i> 编辑</button>
                    <button @click.stop="handleDeleteDoctor(doc)" class="btn-ghost btn-sm text-destructive">
                      <i class="mgc_delete_2_line"></i> 删除
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
            <div v-else class="text-sm text-muted-foreground">暂无医生账号</div>
          </div>
        </div>
      </div>

      <div v-if="!communities.length" class="card p-8 text-center text-muted-foreground">
        暂无社区数据，点击上方按钮新增
      </div>
    </div>

    <!-- 新增社区弹窗 -->
    <div v-if="showAddCommunityModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
      <div class="card w-[400px]">
        <div class="card-header">
          <h2 class="card-title flex items-center gap-2">
            <i class="mgc_building_1_line text-primary"></i> 新增社区
          </h2>
        </div>
        <div class="card-content space-y-4">
          <div class="space-y-2">
            <label class="text-sm font-medium">社区名称 *</label>
            <input v-model="newCommunity.name" class="input" placeholder="如：西桃园社区" />
          </div>
          <div class="flex justify-end gap-2 pt-4">
            <button @click="showAddCommunityModal = false" class="btn-secondary" :disabled="addCommunityLoading">取消</button>
            <button @click="handleAddCommunity" class="btn-primary" :disabled="addCommunityLoading">
              {{ addCommunityLoading ? '提交中...' : '确认' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 新增小区弹窗 -->
    <div v-if="showAddDistrictModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
      <div class="card w-[400px]">
        <div class="card-header">
          <h2 class="card-title flex items-center gap-2">
            <i class="mgc_home_4_line text-primary"></i> 新增小区
          </h2>
        </div>
        <div class="card-content space-y-4">
          <div class="space-y-2">
            <label class="text-sm font-medium">小区名称 *</label>
            <input v-model="newDistrict.name" class="input" placeholder="如：桃园小区" />
          </div>
          <div class="flex justify-end gap-2 pt-4">
            <button @click="showAddDistrictModal = false" class="btn-secondary" :disabled="addDistrictLoading">取消</button>
            <button @click="handleAddDistrict" class="btn-primary" :disabled="addDistrictLoading">
              {{ addDistrictLoading ? '提交中...' : '确认' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 新增医生弹窗 -->
    <div v-if="showAddDoctorModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
      <div class="card w-[500px]">
        <div class="card-header">
          <h2 class="card-title flex items-center gap-2">
            <i class="mgc_user_3_line text-primary"></i> 新增医生账号
          </h2>
        </div>
        <div class="card-content space-y-4">
          <div class="grid grid-cols-2 gap-4">
            <div class="space-y-2">
              <label class="text-sm font-medium">用户名 *</label>
              <input v-model="newDoctor.username" class="input" placeholder="登录账号" />
            </div>
            <div class="space-y-2">
              <label class="text-sm font-medium">姓名 *</label>
              <input v-model="newDoctor.name" class="input" placeholder="医生姓名" />
            </div>
            <div class="space-y-2">
              <label class="text-sm font-medium">联系电话</label>
              <input v-model="newDoctor.phone" class="input" placeholder="手机号" />
            </div>
            <div class="space-y-2">
              <label class="text-sm font-medium">初始密码 *</label>
              <input v-model="newDoctor.password" type="password" class="input" placeholder="登录密码" />
            </div>
          </div>
          <div class="space-y-2">
            <label class="text-sm font-medium">管辖小区</label>
            <div class="flex flex-wrap gap-2">
              <label v-for="d in selectedCommunityForDoctor?.districts || []" :key="d.id" class="flex items-center gap-1">
                <input type="checkbox" :value="d.id" v-model="newDoctor.districtIds" class="rounded" />
                <span class="text-sm">{{ d.name }}</span>
              </label>
              <span v-if="!selectedCommunityForDoctor?.districts?.length" class="text-sm text-muted-foreground">
                该社区暂无小区，请先添加小区
              </span>
            </div>
          </div>
          <div class="flex justify-end gap-2 pt-4">
            <button @click="showAddDoctorModal = false" class="btn-secondary" :disabled="addDoctorLoading">取消</button>
            <button @click="handleAddDoctor" class="btn-primary" :disabled="addDoctorLoading">
              {{ addDoctorLoading ? '提交中...' : '确认' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
