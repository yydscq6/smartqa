<template>
  <div class="knowledge-container">
    <!-- Header -->
    <div class="page-header">
      <h2>知识库管理</h2>
      <el-button type="primary" @click="showCreateDialog">
        <el-icon><Plus /></el-icon>
        创建知识库
      </el-button>
    </div>
    
    <!-- Knowledge Base List -->
    <div class="kb-grid">
      <el-card
        v-for="kb in knowledgeBases"
        :key="kb.id"
        class="kb-card"
        shadow="hover"
        @click="goToDetail(kb.id)"
      >
        <template #header>
          <div class="card-header">
            <div class="kb-info">
              <el-icon :size="24" color="#409eff"><Collection /></el-icon>
              <span class="kb-name">{{ kb.name }}</span>
            </div>
            <el-dropdown @command="(cmd) => handleCommand(cmd, kb)">
              <el-button icon="More" text />
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="edit">编辑</el-dropdown-item>
                  <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </template>
        
        <div class="kb-desc">{{ kb.description || '暂无描述' }}</div>
        
        <div class="kb-stats">
          <div class="stat-item">
            <el-icon><Document /></el-icon>
            <span>{{ kb.docCount }} 个文档</span>
          </div>
          <div class="stat-item">
            <el-icon><Clock /></el-icon>
            <span>{{ formatDate(kb.createdAt) }}</span>
          </div>
        </div>
      </el-card>
      
      <!-- Empty State -->
      <el-empty v-if="knowledgeBases.length === 0" description="暂无知识库">
        <el-button type="primary" @click="showCreateDialog">创建知识库</el-button>
      </el-empty>
    </div>
    
    <!-- Create/Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑知识库' : '创建知识库'"
      width="500px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入知识库名称" />
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入知识库描述（选填）"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="handleSubmit">
          {{ isEdit ? '保存' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const knowledgeBases = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const loading = ref(false)
const formRef = ref(null)
const editingId = ref(null)

const form = reactive({
  name: '',
  description: ''
})

const rules = {
  name: [
    { required: true, message: '请输入知识库名称', trigger: 'blur' },
    { max: 100, message: '名称不能超过 100 个字符', trigger: 'blur' }
  ],
  description: [
    { max: 500, message: '描述不能超过 500 个字符', trigger: 'blur' }
  ]
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

async function loadKnowledgeBases() {
  try {
    const res = await request.get('/kb')
    knowledgeBases.value = res.data
  } catch (error) {
    console.error('Failed to load knowledge bases:', error)
  }
}

function showCreateDialog() {
  isEdit.value = false
  editingId.value = null
  form.name = ''
  form.description = ''
  dialogVisible.value = true
}

function showEditDialog(kb) {
  isEdit.value = true
  editingId.value = kb.id
  form.name = kb.name
  form.description = kb.description
  dialogVisible.value = true
}

async function handleSubmit() {
  try {
    await formRef.value.validate()
    loading.value = true
    
    if (isEdit.value) {
      await request.put(`/kb/${editingId.value}`, form)
      ElMessage.success('更新成功')
    } else {
      await request.post('/kb', form)
      ElMessage.success('创建成功')
    }
    
    dialogVisible.value = false
    await loadKnowledgeBases()
  } catch (error) {
    if (error !== false) {
      ElMessage.error(error.message || '操作失败')
    }
  } finally {
    loading.value = false
  }
}

async function handleDelete(kb) {
  try {
    await ElMessageBox.confirm(
      `确定要删除知识库 "${kb.name}" 吗？这将同时删除所有相关文档。`,
      '警告',
      { type: 'warning' }
    )
    
    await request.delete(`/kb/${kb.id}`)
    ElMessage.success('删除成功')
    await loadKnowledgeBases()
  } catch {
    // Cancelled
  }
}

function handleCommand(command, kb) {
  switch (command) {
    case 'edit':
      showEditDialog(kb)
      break
    case 'delete':
      handleDelete(kb)
      break
  }
}

function goToDetail(id) {
  router.push(`/knowledge/${id}`)
}

onMounted(() => {
  loadKnowledgeBases()
})
</script>

<style lang="scss" scoped>
.knowledge-container {
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
  
  h2 {
    margin: 0;
    font-size: 20px;
    color: #333;
  }
}

.kb-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.kb-card {
  cursor: pointer;
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-4px);
  }
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.kb-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.kb-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.kb-desc {
  color: #666;
  font-size: 14px;
  line-height: 1.5;
  margin-bottom: 16px;
  min-height: 42px;
}

.kb-stats {
  display: flex;
  gap: 20px;
  color: #999;
  font-size: 13px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>