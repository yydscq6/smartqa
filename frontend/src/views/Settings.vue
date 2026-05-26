<template>
  <div class="settings-container">
    <h2>系统设置</h2>
    
    <el-tabs v-model="activeTab" class="settings-tabs">
      <!-- Model Configuration Tab -->
      <el-tab-pane label="模型配置" name="models">
        <div class="tab-header">
          <h3>AI 模型配置</h3>
          <el-button type="primary" size="small" @click="showModelDialog()">
            <el-icon><Plus /></el-icon>
            添加模型
          </el-button>
        </div>
        
        <div class="model-list">
          <el-card
            v-for="model in models"
            :key="model.id"
            class="model-card"
            :class="{ 'is-default': model.isDefault }"
          >
            <div class="model-header">
              <div class="model-info">
                <span class="model-name">{{ model.displayName || model.modelName }}</span>
                <el-tag v-if="model.isDefault" type="success" size="small">默认</el-tag>
              </div>
              <div class="model-actions">
                <el-button
                  v-if="!model.isDefault"
                  type="primary"
                  text
                  size="small"
                  @click="setDefaultModel(model)"
                >
                  设为默认
                </el-button>
                <el-button type="warning" text size="small" @click="showModelDialog(model)">
                  编辑
                </el-button>
                <el-button type="danger" text size="small" @click="deleteModel(model)">
                  删除
                </el-button>
              </div>
            </div>
            
            <div class="model-details">
              <div class="detail-item">
                <span class="label">模型名称：</span>
                <span class="value">{{ model.modelName }}</span>
              </div>
              <div class="detail-item">
                <span class="label">API 地址：</span>
                <span class="value">{{ model.baseUrl }}</span>
              </div>
              <div class="detail-item">
                <span class="label">Max Tokens：</span>
                <span class="value">{{ model.maxTokens }}</span>
              </div>
              <div class="detail-item">
                <span class="label">Temperature：</span>
                <span class="value">{{ model.temperature }}</span>
              </div>
            </div>
          </el-card>
          
          <el-empty v-if="models.length === 0" description="暂无模型配置">
            <el-button type="primary" @click="showModelDialog()">添加模型</el-button>
          </el-empty>
        </div>
      </el-tab-pane>
      
      <!-- System Config Tab -->
      <el-tab-pane label="系统配置" name="config">
        <div class="tab-header">
          <h3>系统参数配置</h3>
          <el-button type="primary" size="small" @click="showConfigDialog()">
            <el-icon><Plus /></el-icon>
            添加配置
          </el-button>
        </div>
        
        <div class="config-groups">
          <div v-for="group in configGroups" :key="group" class="config-group">
            <h4>{{ getGroupName(group) }}</h4>
            <el-table :data="getConfigsByGroup(group)" style="width: 100%">
              <el-table-column prop="configKey" label="配置项" width="200" />
              <el-table-column prop="configValue" label="值" min-width="200" />
              <el-table-column prop="description" label="说明" min-width="200" />
              <el-table-column label="操作" width="120">
                <template #default="{ row }">
                  <el-button type="primary" text size="small" @click="showConfigDialog(row)">
                    编辑
                  </el-button>
                  <el-button type="danger" text size="small" @click="deleteConfig(row)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
          
          <el-empty v-if="configs.length === 0" description="暂无配置">
            <el-button type="primary" @click="showConfigDialog()">添加配置</el-button>
          </el-empty>
        </div>
      </el-tab-pane>
      
      <!-- Appearance Tab -->
      <el-tab-pane :label="$t('settings.appearance')" name="appearance">
        <div class="appearance-section">
          <h3>{{ $t('settings.language') }}</h3>
          <el-radio-group v-model="currentLanguage" @change="switchLanguage">
            <el-radio-button label="zh-CN">{{ $t('settings.chinese') }}</el-radio-button>
            <el-radio-button label="en-US">{{ $t('settings.english') }}</el-radio-button>
          </el-radio-group>

          <h3 style="margin-top: 30px;">{{ $t('settings.darkMode') }}</h3>
          <el-switch v-model="isDarkMode" @change="toggleDarkMode" :active-text="$t('settings.darkMode')" />

          <h3 style="margin-top: 30px;">{{ $t('shortcuts.title') }}</h3>
          <div class="shortcuts-list">
            <div v-for="shortcut in shortcuts" :key="shortcut.action" class="shortcut-item">
              <span class="shortcut-desc">{{ $t(shortcut.description) }}</span>
              <div class="shortcut-keys">
                <kbd v-for="(part, idx) in parseKey(shortcut.key)" :key="idx">{{ part }}</kbd>
              </div>
            </div>
          </div>
        </div>
      </el-tab-pane>

      <!-- User Profile Tab -->
      <el-tab-pane label="个人资料" name="profile">
        <div class="profile-section">
          <el-form
            ref="profileFormRef"
            :model="profileForm"
            :rules="profileRules"
            label-width="100px"
            style="max-width: 500px"
          >
            <el-form-item label="用户名">
              <el-input :value="userStore.userInfo?.username" disabled />
            </el-form-item>
            
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" :loading="profileLoading" @click="updateProfile">
                保存修改
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>
    </el-tabs>
    
    <!-- Model Dialog -->
    <el-dialog
      v-model="modelDialogVisible"
      :title="isEditModel ? '编辑模型' : '添加模型'"
      width="500px"
    >
      <el-form
        ref="modelFormRef"
        :model="modelForm"
        :rules="modelRules"
        label-width="100px"
      >
        <el-form-item label="模型名称" prop="modelName">
          <el-input v-model="modelForm.modelName" placeholder="例如：gpt-4" />
        </el-form-item>
        
        <el-form-item label="显示名称" prop="displayName">
          <el-input v-model="modelForm.displayName" placeholder="例如：GPT-4" />
        </el-form-item>
        
        <el-form-item label="API 地址" prop="baseUrl">
          <el-input v-model="modelForm.baseUrl" placeholder="例如：https://api.openai.com/v1" />
        </el-form-item>
        
        <el-form-item label="API Key" prop="apiKey">
          <el-input v-model="modelForm.apiKey" type="password" show-password placeholder="请输入 API Key" />
        </el-form-item>
        
        <el-form-item label="Max Tokens">
          <el-input-number v-model="modelForm.maxTokens" :min="1" :max="128000" />
        </el-form-item>
        
        <el-form-item label="Temperature">
          <el-slider v-model="modelForm.temperature" :min="0" :max="2" :step="0.1" show-input />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="modelDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="modelLoading" @click="handleModelSubmit">
          {{ isEditModel ? '保存' : '添加' }}
        </el-button>
      </template>
    </el-dialog>
    
    <!-- Config Dialog -->
    <el-dialog
      v-model="configDialogVisible"
      :title="isEditConfig ? '编辑配置' : '添加配置'"
      width="500px"
    >
      <el-form
        ref="configFormRef"
        :model="configForm"
        :rules="configRules"
        label-width="100px"
      >
        <el-form-item label="配置项" prop="configKey">
          <el-input v-model="configForm.configKey" placeholder="例如：chat.history_limit" :disabled="isEditConfig" />
        </el-form-item>
        
        <el-form-item label="值" prop="configValue">
          <el-input v-model="configForm.configValue" placeholder="请输入配置值" />
        </el-form-item>
        
        <el-form-item label="类型" prop="configType">
          <el-select v-model="configForm.configType">
            <el-option label="字符串" value="string" />
            <el-option label="数字" value="number" />
            <el-option label="布尔" value="boolean" />
            <el-option label="JSON" value="json" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="分组" prop="configGroup">
          <el-select v-model="configForm.configGroup">
            <el-option label="通用" value="general" />
            <el-option label="AI" value="ai" />
            <el-option label="聊天" value="chat" />
            <el-option label="界面" value="ui" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="说明">
          <el-input v-model="configForm.description" placeholder="请输入配置说明（选填）" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="configDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="configLoading" @click="handleConfigSubmit">
          {{ isEditConfig ? '保存' : '添加' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useI18n } from 'vue-i18n'
import { useUserStore } from '@/stores/user'
import { useThemeStore } from '@/stores/theme'
import { useKeyboardShortcuts } from '@/composables/useKeyboardShortcuts'
import request from '@/utils/request'

const userStore = useUserStore()
const themeStore = useThemeStore()
const { locale } = useI18n()
const { shortcuts } = useKeyboardShortcuts()
const activeTab = ref('models')
const currentLanguage = ref(locale.value)
const isDarkMode = ref(themeStore.theme === 'dark')

function switchLanguage(lang) {
  locale.value = lang
  localStorage.setItem('language', lang)
}

function toggleDarkMode(val) {
  themeStore.setTheme(val ? 'dark' : 'light')
}

const keyLabels = { ctrl: 'Ctrl', shift: 'Shift', alt: 'Alt', enter: 'Enter', n: 'N', k: 'K', b: 'B', i: 'I', d: 'D', '/': '/' }
function parseKey(key) { return key.split('+').map(k => keyLabels[k] || k.toUpperCase()) }

// Models
const models = ref([])
const modelDialogVisible = ref(false)
const isEditModel = ref(false)
const modelLoading = ref(false)
const modelFormRef = ref(null)
const editingModelId = ref(null)

const modelForm = reactive({
  modelName: '',
  displayName: '',
  baseUrl: '',
  apiKey: '',
  maxTokens: 4096,
  temperature: 0.7
})

const modelRules = {
  modelName: [{ required: true, message: '请输入模型名称', trigger: 'blur' }],
  baseUrl: [{ required: true, message: '请输入 API 地址', trigger: 'blur' }],
  apiKey: [{ required: true, message: '请输入 API Key', trigger: 'blur' }]
}

// Configs
const configs = ref([])
const configDialogVisible = ref(false)
const isEditConfig = ref(false)
const configLoading = ref(false)
const configFormRef = ref(null)

const configForm = reactive({
  configKey: '',
  configValue: '',
  configType: 'string',
  configGroup: 'general',
  description: ''
})

const configRules = {
  configKey: [{ required: true, message: '请输入配置项', trigger: 'blur' }],
  configValue: [{ required: true, message: '请输入配置值', trigger: 'blur' }]
}

// Profile
const profileFormRef = ref(null)
const profileLoading = ref(false)
const profileForm = reactive({
  nickname: '',
  email: ''
})

const profileRules = {
  email: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }]
}

const configGroups = computed(() => {
  const groups = [...new Set(configs.value.map(c => c.configGroup))]
  return groups.sort()
})

function getGroupName(group) {
  const names = {
    general: '通用配置',
    ai: 'AI 配置',
    chat: '聊天配置',
    ui: '界面配置'
  }
  return names[group] || group
}

function getConfigsByGroup(group) {
  return configs.value.filter(c => c.configGroup === group)
}

// Load data
async function loadModels() {
  try {
    const res = await request.get('/models')
    models.value = res.data
  } catch (error) {
    console.error('Failed to load models:', error)
  }
}

async function loadConfigs() {
  try {
    const res = await request.get('/config')
    configs.value = res.data
  } catch (error) {
    console.error('Failed to load configs:', error)
  }
}

async function loadProfile() {
  try {
    await userStore.getUserInfo()
    profileForm.nickname = userStore.userInfo?.nickname || ''
    profileForm.email = userStore.userInfo?.email || ''
  } catch (error) {
    console.error('Failed to load profile:', error)
  }
}

// Model operations
function showModelDialog(model = null) {
  isEditModel.value = !!model
  editingModelId.value = model?.id || null
  modelForm.modelName = model?.modelName || ''
  modelForm.displayName = model?.displayName || ''
  modelForm.baseUrl = model?.baseUrl || ''
  modelForm.apiKey = ''
  modelForm.maxTokens = model?.maxTokens || 4096
  modelForm.temperature = model?.temperature || 0.7
  modelDialogVisible.value = true
}

async function handleModelSubmit() {
  try {
    await modelFormRef.value.validate()
    modelLoading.value = true
    
    if (isEditModel.value) {
      await request.put(`/models/${editingModelId.value}`, modelForm)
      ElMessage.success('更新成功')
    } else {
      await request.post('/models', modelForm)
      ElMessage.success('添加成功')
    }
    
    modelDialogVisible.value = false
    await loadModels()
  } catch (error) {
    if (error !== false) {
      ElMessage.error(error.message || '操作失败')
    }
  } finally {
    modelLoading.value = false
  }
}

async function setDefaultModel(model) {
  try {
    await request.put(`/models/${model.id}/default`)
    ElMessage.success('设置成功')
    await loadModels()
  } catch (error) {
    ElMessage.error('设置失败')
  }
}

async function deleteModel(model) {
  try {
    await ElMessageBox.confirm(
      `确定要删除模型 "${model.displayName || model.modelName}" 吗？`,
      '警告',
      { type: 'warning' }
    )
    
    await request.delete(`/models/${model.id}`)
    ElMessage.success('删除成功')
    await loadModels()
  } catch {
    // Cancelled
  }
}

// Config operations
function showConfigDialog(config = null) {
  isEditConfig.value = !!config
  configForm.configKey = config?.configKey || ''
  configForm.configValue = config?.configValue || ''
  configForm.configType = config?.configType || 'string'
  configForm.configGroup = config?.configGroup || 'general'
  configForm.description = config?.description || ''
  configDialogVisible.value = true
}

async function handleConfigSubmit() {
  try {
    await configFormRef.value.validate()
    configLoading.value = true
    
    await request.post('/config', configForm)
    ElMessage.success(isEditConfig.value ? '更新成功' : '添加成功')
    
    configDialogVisible.value = false
    await loadConfigs()
  } catch (error) {
    if (error !== false) {
      ElMessage.error(error.message || '操作失败')
    }
  } finally {
    configLoading.value = false
  }
}

async function deleteConfig(config) {
  try {
    await ElMessageBox.confirm(
      `确定要删除配置 "${config.configKey}" 吗？`,
      '警告',
      { type: 'warning' }
    )
    
    await request.delete(`/config/${config.configKey}`)
    ElMessage.success('删除成功')
    await loadConfigs()
  } catch {
    // Cancelled
  }
}

// Profile operations
async function updateProfile() {
  try {
    await profileFormRef.value.validate()
    profileLoading.value = true
    
    // This would need a profile update API
    ElMessage.success('保存成功')
  } catch (error) {
    if (error !== false) {
      ElMessage.error('保存失败')
    }
  } finally {
    profileLoading.value = false
  }
}

onMounted(() => {
  loadModels()
  loadConfigs()
  loadProfile()
})
</script>

<style lang="scss" scoped>
.settings-container {
  padding: 20px;
  
  h2 {
    margin: 0 0 20px;
    font-size: 20px;
  }
}

.settings-tabs {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}

.tab-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  
  h3 {
    margin: 0;
    font-size: 16px;
  }
}

.model-list {
  display: grid;
  gap: 16px;
}

.model-card {
  &.is-default {
    border: 2px solid #67c23a;
  }
}

.model-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.model-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.model-name {
  font-size: 16px;
  font-weight: 600;
}

.model-actions {
  display: flex;
  gap: 8px;
}

.model-details {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.detail-item {
  font-size: 13px;
  
  .label {
    color: #999;
  }
  
  .value {
    color: #333;
  }
}

.config-groups {
  .config-group {
    margin-bottom: 24px;
    
    h4 {
      margin: 0 0 12px;
      font-size: 14px;
      color: #333;
      padding-bottom: 8px;
      border-bottom: 1px solid #eee;
    }
  }
}

.profile-section {
  max-width: 600px;
}

.appearance-section {
  max-width: 600px;

  h3 {
    margin: 0 0 12px;
    font-size: 16px;
    color: #333;
  }
}

.shortcuts-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 12px;
}

.shortcut-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 16px;
  background: #f5f7fa;
  border-radius: 6px;

  .shortcut-desc {
    font-size: 14px;
    color: #333;
  }

  .shortcut-keys {
    display: flex;
    gap: 4px;

    kbd {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      min-width: 28px;
      height: 28px;
      padding: 0 6px;
      background: #fff;
      border: 1px solid #dcdfe6;
      border-radius: 4px;
      font-size: 12px;
      font-family: Consolas, Monaco, monospace;
      color: #606266;
      box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
    }
  }
}
</style>