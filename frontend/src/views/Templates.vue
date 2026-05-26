<template>
  <div class="templates-container">
    <!-- Header -->
    <div class="page-header">
      <h2>提示词模板</h2>
      <el-button type="primary" @click="showCreateDialog">
        <el-icon><Plus /></el-icon>
        创建模板
      </el-button>
    </div>
    
    <!-- Category Filter -->
    <div class="category-filter">
      <el-radio-group v-model="selectedCategory" @change="loadTemplates">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="general">通用</el-radio-button>
        <el-radio-button label="translate">翻译</el-radio-button>
        <el-radio-button label="code">代码</el-radio-button>
        <el-radio-button label="creative">创意</el-radio-button>
        <el-radio-button label="analysis">分析</el-radio-button>
      </el-radio-group>
    </div>
    
    <!-- Template Grid -->
    <div class="template-grid">
      <el-card
        v-for="template in templates"
        :key="template.id"
        class="template-card"
        shadow="hover"
      >
        <template #header>
          <div class="card-header">
            <div class="template-info">
              <el-tag :type="getCategoryType(template.category)" size="small">
                {{ getCategoryName(template.category) }}
              </el-tag>
              <span class="template-name">{{ template.name }}</span>
            </div>
            <el-dropdown @command="(cmd) => handleCommand(cmd, template)">
              <el-button icon="More" text />
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="use">使用</el-dropdown-item>
                  <el-dropdown-item command="edit">编辑</el-dropdown-item>
                  <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </template>
        
        <div class="template-desc">{{ template.description || '暂无描述' }}</div>
        
        <div class="template-preview">
          <pre>{{ truncateContent(template.content) }}</pre>
        </div>
        
        <div class="template-footer">
          <div class="template-stats">
            <el-icon><Document /></el-icon>
            <span>使用 {{ template.useCount }} 次</span>
          </div>
          <el-button type="primary" text size="small" @click="useTemplate(template)">
            使用模板
          </el-button>
        </div>
      </el-card>
      
      <el-empty v-if="templates.length === 0" description="暂无模板">
        <el-button type="primary" @click="showCreateDialog">创建模板</el-button>
      </el-empty>
    </div>
    
    <!-- Create/Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑模板' : '创建模板'"
      width="600px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入模板名称" />
        </el-form-item>
        
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类">
            <el-option label="通用" value="general" />
            <el-option label="翻译" value="translate" />
            <el-option label="代码" value="code" />
            <el-option label="创意" value="creative" />
            <el-option label="分析" value="analysis" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" placeholder="请输入模板描述（选填）" />
        </el-form-item>
        
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="8"
            placeholder="请输入模板内容，使用 {变量名} 作为占位符"
          />
          <div class="form-tip">
            提示：使用 {变量名} 格式定义变量，例如 {question}、{content}
          </div>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="handleSubmit">
          {{ isEdit ? '保存' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
    
    <!-- Use Template Dialog -->
    <el-dialog v-model="useDialogVisible" title="使用模板" width="600px">
      <div class="use-template-form">
        <div class="template-preview-full">
          <h4>模板内容：</h4>
          <pre>{{ currentTemplate?.content }}</pre>
        </div>
        
        <div v-if="templateVariables.length > 0" class="variables-form">
          <h4>填写变量：</h4>
          <el-form-item
            v-for="variable in templateVariables"
            :key="variable"
            :label="variable"
          >
            <el-input
              v-model="templateVars[variable]"
              :placeholder="`请输入 ${variable}`"
            />
          </el-form-item>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="useDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="applyingTemplate" @click="applyTemplate">
          应用并复制
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const templates = ref([])
const selectedCategory = ref('')
const dialogVisible = ref(false)
const useDialogVisible = ref(false)
const isEdit = ref(false)
const loading = ref(false)
const applyingTemplate = ref(false)
const formRef = ref(null)
const editingId = ref(null)
const currentTemplate = ref(null)
const templateVars = reactive({})

const form = reactive({
  name: '',
  content: '',
  category: 'general',
  description: ''
})

const rules = {
  name: [
    { required: true, message: '请输入模板名称', trigger: 'blur' },
    { max: 100, message: '名称不能超过 100 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入模板内容', trigger: 'blur' },
    { max: 5000, message: '内容不能超过 5000 个字符', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ]
}

const templateVariables = computed(() => {
  if (!currentTemplate.value?.content) return []
  const matches = currentTemplate.value.content.match(/\{(\w+)\}/g)
  if (!matches) return []
  return [...new Set(matches.map(m => m.replace(/[{}]/g, '')))]
})

function getCategoryType(category) {
  const types = {
    general: '',
    translate: 'success',
    code: 'warning',
    creative: 'danger',
    analysis: 'info'
  }
  return types[category] || ''
}

function getCategoryName(category) {
  const names = {
    general: '通用',
    translate: '翻译',
    code: '代码',
    creative: '创意',
    analysis: '分析'
  }
  return names[category] || category
}

function truncateContent(content, maxLen = 150) {
  if (!content) return ''
  return content.length > maxLen ? content.substring(0, maxLen) + '...' : content
}

async function loadTemplates() {
  try {
    const url = selectedCategory.value
      ? `/templates?category=${selectedCategory.value}`
      : '/templates'
    const res = await request.get(url)
    templates.value = res.data
  } catch (error) {
    console.error('Failed to load templates:', error)
  }
}

function showCreateDialog() {
  isEdit.value = false
  editingId.value = null
  form.name = ''
  form.content = ''
  form.category = 'general'
  form.description = ''
  dialogVisible.value = true
}

function showEditDialog(template) {
  isEdit.value = true
  editingId.value = template.id
  form.name = template.name
  form.content = template.content
  form.category = template.category
  form.description = template.description
  dialogVisible.value = true
}

async function handleSubmit() {
  try {
    await formRef.value.validate()
    loading.value = true
    
    if (isEdit.value) {
      await request.put(`/templates/${editingId.value}`, form)
      ElMessage.success('更新成功')
    } else {
      await request.post('/templates', form)
      ElMessage.success('创建成功')
    }
    
    dialogVisible.value = false
    await loadTemplates()
  } catch (error) {
    if (error !== false) {
      ElMessage.error(error.message || '操作失败')
    }
  } finally {
    loading.value = false
  }
}

async function handleDelete(template) {
  try {
    await ElMessageBox.confirm(
      `确定要删除模板 "${template.name}" 吗？`,
      '警告',
      { type: 'warning' }
    )
    
    await request.delete(`/templates/${template.id}`)
    ElMessage.success('删除成功')
    await loadTemplates()
  } catch {
    // Cancelled
  }
}

function handleCommand(command, template) {
  switch (command) {
    case 'use':
      useTemplate(template)
      break
    case 'edit':
      showEditDialog(template)
      break
    case 'delete':
      handleDelete(template)
      break
  }
}

function useTemplate(template) {
  currentTemplate.value = template
  // Initialize variables
  templateVariables.value.forEach(variable => {
    templateVars[variable] = ''
  })
  useDialogVisible.value = true
}

async function applyTemplate() {
  applyingTemplate.value = true
  try {
    const res = await request.post(`/templates/${currentTemplate.value.id}/apply`, templateVars)
    
    // Copy to clipboard
    await navigator.clipboard.writeText(res.data)
    ElMessage.success('已复制到剪贴板')
    useDialogVisible.value = false
    
    // Optionally redirect to chat with the prompt
    // router.push({ path: '/', query: { prompt: res.data } })
  } catch (error) {
    ElMessage.error('应用模板失败')
  } finally {
    applyingTemplate.value = false
  }
}

onMounted(() => {
  loadTemplates()
})
</script>

<style lang="scss" scoped>
.templates-container {
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  
  h2 {
    margin: 0;
    font-size: 20px;
  }
}

.category-filter {
  margin-bottom: 20px;
}

.template-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.template-card {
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

.template-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.template-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.template-desc {
  color: #666;
  font-size: 14px;
  margin-bottom: 12px;
  min-height: 21px;
}

.template-preview {
  background: #f5f7fa;
  padding: 12px;
  border-radius: 6px;
  margin-bottom: 12px;
  
  pre {
    margin: 0;
    font-family: 'Consolas', 'Monaco', monospace;
    font-size: 12px;
    line-height: 1.5;
    color: #333;
    white-space: pre-wrap;
    word-break: break-all;
  }
}

.template-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.template-stats {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #999;
  font-size: 13px;
}

.use-template-form {
  max-height: 500px;
  overflow-y: auto;
}

.template-preview-full {
  margin-bottom: 20px;
  
  h4 {
    margin: 0 0 8px;
    font-size: 14px;
    color: #333;
  }
  
  pre {
    background: #f5f7fa;
    padding: 12px;
    border-radius: 6px;
    font-size: 13px;
    line-height: 1.5;
    white-space: pre-wrap;
    word-break: break-all;
  }
}

.variables-form {
  h4 {
    margin: 0 0 12px;
    font-size: 14px;
    color: #333;
  }
}

.form-tip {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}
</style>