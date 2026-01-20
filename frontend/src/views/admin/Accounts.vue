<script setup>
/**
 * 区域管理端 - 区域账号管理
 * 管理本区域的管理员账号 - 已接入真实 API
 */
import { ref, onMounted } from 'vue'
import { accountApi } from '@/services/api'

const loading = ref(false)
const accounts = ref([])

// 加载账号列表
const loadAccounts = async () => {
  loading.value = true
  try {
    const res = await accountApi.list()
    if (res.code === 200) {
      accounts.value = res.data || []
    }
  } catch (e) {
    console.error('加载账号失败', e)
  } finally {
    loading.value = false
  }
}

// 新增账号
const showAddModal = ref(false)
const newAccount = ref({ username: '', name: '', phone: '', password: '' })
const addLoading = ref(false)

const handleAdd = async () => {
  if (!newAccount.value.username || !newAccount.value.name || !newAccount.value.password) {
    alert('请填写必填项（用户名、姓名、密码）')
    return
  }
  addLoading.value = true
  try {
    const res = await accountApi.create(newAccount.value)
    if (res.code === 200) {
      showAddModal.value = false
      newAccount.value = { username: '', name: '', phone: '', password: '' }
      loadAccounts()
    } else {
      alert(res.message || '新增失败')
    }
  } catch (e) {
    alert(e.response?.data?.message || '新增失败')
  } finally {
    addLoading.value = false
  }
}

// 切换状态
const toggleStatus = async (account) => {
  try {
    const res = await accountApi.toggleStatus(account.id)
    if (res.code === 200) {
      loadAccounts()
    } else {
      alert(res.message || '操作失败')
    }
  } catch (e) {
    alert(e.response?.data?.message || '操作失败')
  }
}

// 删除账号
const handleDelete = async (account) => {
  if (!confirm(`确定删除账号 ${account.name} 吗？`)) return
  try {
    const res = await accountApi.delete(account.id)
    if (res.code === 200) {
      loadAccounts()
    } else {
      alert(res.message || '删除失败')
    }
  } catch (e) {
    alert(e.response?.data?.message || '删除失败')
  }
}

// 编辑账号
const showEditModal = ref(false)
const editAccount = ref(null)
const editLoading = ref(false)

const openEdit = (account) => {
  editAccount.value = { ...account, password: '' }
  showEditModal.value = true
}

const handleEdit = async () => {
  if (!editAccount.value.name) {
    alert('请填写姓名')
    return
  }
  editLoading.value = true
  try {
    const data = { name: editAccount.value.name, phone: editAccount.value.phone }
    if (editAccount.value.password) data.password = editAccount.value.password
    const res = await accountApi.update(editAccount.value.id, data)
    if (res.code === 200) {
      showEditModal.value = false
      editAccount.value = null
      loadAccounts()
    } else {
      alert(res.message || '更新失败')
    }
  } catch (e) {
    alert(e.response?.data?.message || '更新失败')
  } finally {
    editLoading.value = false
  }
}

onMounted(() => { loadAccounts() })
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center justify-between">
      <h1 class="text-xl font-semibold">区域账号管理</h1>
      <button @click="showAddModal = true" class="btn-primary">
        <i class="mgc_add_line mr-1"></i> 新增管理员
      </button>
    </div>

    <div class="card">
      <div v-if="loading" class="p-8 text-center text-muted-foreground">加载中...</div>
      <table v-else class="table">
        <thead><tr><th>用户名</th><th>姓名</th><th>联系电话</th><th>角色</th><th>状态</th><th>创建时间</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="a in accounts" :key="a.id">
            <td class="font-medium">{{ a.username }}</td>
            <td>{{ a.name }}</td>
            <td>{{ a.phone || '-' }}</td>
            <td><span class="badge-primary">区域管理员</span></td>
            <td><span :class="['badge', a.status === 'active' ? 'badge-success' : 'badge-destructive']">{{ a.status === 'active' ? '正常' : '禁用' }}</span></td>
            <td>{{ a.createdAt?.split(' ')[0] || '-' }}</td>
            <td>
              <button @click="openEdit(a)" class="btn-ghost btn-sm"><i class="mgc_edit_line"></i> 编辑</button>
              <button @click="toggleStatus(a)" class="btn-ghost btn-sm">{{ a.status === 'active' ? '禁用' : '启用' }}</button>
              <button @click="handleDelete(a)" class="btn-ghost btn-sm text-destructive"><i class="mgc_delete_2_line"></i> 删除</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="!loading && !accounts.length" class="p-8 text-center text-muted-foreground">暂无账号数据</div>
    </div>

    <!-- 新增弹窗 -->
    <div v-if="showAddModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
      <div class="card w-[400px]">
        <div class="card-header"><h2 class="card-title"><i class="mgc_user_add_line text-primary mr-2"></i>新增管理员账号</h2></div>
        <div class="card-content space-y-4">
          <div class="space-y-2"><label class="text-sm font-medium">用户名 *</label><input v-model="newAccount.username" class="input" /></div>
          <div class="space-y-2"><label class="text-sm font-medium">姓名 *</label><input v-model="newAccount.name" class="input" /></div>
          <div class="space-y-2"><label class="text-sm font-medium">联系电话</label><input v-model="newAccount.phone" class="input" /></div>
          <div class="space-y-2"><label class="text-sm font-medium">初始密码 *</label><input v-model="newAccount.password" type="password" class="input" /></div>
          <div class="flex justify-end gap-2 pt-4">
            <button @click="showAddModal = false" class="btn-secondary" :disabled="addLoading">取消</button>
            <button @click="handleAdd" class="btn-primary" :disabled="addLoading">{{ addLoading ? '提交中...' : '确认' }}</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 编辑弹窗 -->
    <div v-if="showEditModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
      <div class="card w-[400px]">
        <div class="card-header"><h2 class="card-title"><i class="mgc_edit_line text-primary mr-2"></i>编辑管理员账号</h2></div>
        <div class="card-content space-y-4">
          <div class="space-y-2"><label class="text-sm font-medium">用户名</label><input :value="editAccount?.username" class="input bg-muted" disabled /></div>
          <div class="space-y-2"><label class="text-sm font-medium">姓名 *</label><input v-model="editAccount.name" class="input" /></div>
          <div class="space-y-2"><label class="text-sm font-medium">联系电话</label><input v-model="editAccount.phone" class="input" /></div>
          <div class="space-y-2"><label class="text-sm font-medium">新密码</label><input v-model="editAccount.password" type="password" class="input" placeholder="留空则不修改" /></div>
          <div class="flex justify-end gap-2 pt-4">
            <button @click="showEditModal = false" class="btn-secondary" :disabled="editLoading">取消</button>
            <button @click="handleEdit" class="btn-primary" :disabled="editLoading">{{ editLoading ? '提交中...' : '确认' }}</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
