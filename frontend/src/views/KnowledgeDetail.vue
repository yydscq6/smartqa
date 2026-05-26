<template>
  <div class="knowledge-detail">
    <!-- Header -->
    <div class="page-header">
      <div class="header-left">
        <el-button icon="ArrowLeft" text @click="router.push('/knowledge')">返回</el-button>
        <h2>{{ knowledgeBase.name }}</h2>
        <el-tag type="info">{{ documents.length }} 个文档</el-tag>
      </div>
      <el-button type="primary" @click="showUploadDialog">
        <el-icon><Upload /></el-icon>
        上传文档
      </el-button>
    </div>
    
    <!-- Description -->
    <div v-if="knowledgeBase.description" class="kb-description">
      {{ knowledgeBase.description }}
    </div>
    
    <!-- Document List -->
    <div class="document-list">
      <el-table :data="documents" style="width: 100%">
        <el-table-column prop="fileName" label="文件名" min-width="200">
          <template #default="{ row }">
            <div class="file-info">
              <el-icon :size="20" :color="getFileColor(row.fileType)">
                <Document />
              </el-icon>
              <span class="file-name">{{ row.fileName }}</span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="fileType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.fileType?.toUpperCase() }}</el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="fileSize" label="大小" width="120">
          <template #default="{ row }">
            {{ formatSize(row.fileSize) }}
          </template>
        </el-table-column>
        
        <el-table-column prop="chunkCount" label="分块数" width="100" />
        
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="createdAt" label="上传时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" text size="small" @click="previewDocument(row)">
              {{ $t('knowledge.preview') }}
            </el-button>
            <el-button type="danger" text size="small" @click="deleteDocument(row)">
              {{ $t('common.delete') }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-if="documents.length === 0" description="暂无文档">
        <el-button type="primary" @click="showUploadDialog">上传文档</el-button>
      </el-empty>
    </div>
    
    <!-- RAG Query Section -->
    <div class="rag-section">
      <h3>RAG 知识检索</h3>
      <div class="rag-input">
        <el-input
          v-model="ragQuery"
          placeholder="输入问题，从知识库中检索相关内容..."
          @keyup.enter="performRagQuery"
        >
          <template #append>
            <el-button :loading="ragLoading" @click="performRagQuery">
              <el-icon><Search /></el-icon>
              检索
            </el-button>
          </template>
        </el-input>
      </div>
      
      <div v-if="ragResults.length > 0" class="rag-results">
        <h4>检索结果 ({{ ragResults.length }} 条)</h4>
        <div v-for="(chunk, index) in ragResults" :key="index" class="rag-item">
          <div class="rag-header">
            <el-tag size="small">相关度 #{{ index + 1 }}</el-tag>
            <span class="rag-meta">文档 ID: {{ chunk.docId }} | 分块 {{ chunk.chunkIndex }}</span>
          </div>
          <div class="rag-content">{{ chunk.content }}</div>
        </div>
      </div>
    </div>
    
    <!-- Document Preview Dialog -->
    <DocumentPreview v-model="previewVisible" :document="previewDoc" />

    <!-- Upload Dialog -->
    <el-dialog v-model="uploadDialogVisible" title="上传文档" width="500px">
      <el-upload
        ref="uploadRef"
        drag
        :auto-upload="false"
        :limit="5"
        :on-change="handleFileChange"
        :on-exceed="handleExceed"
        accept=".pdf,.doc,.docx,.txt,.md,.html"
      >
        <el-icon :size="48"><UploadFilled /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持 PDF、Word、TXT、Markdown、HTML 格式，单个文件不超过 10MB
          </div>
        </template>
      </el-upload>
      
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="handleUpload">
          上传
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import DocumentPreview from '@/components/DocumentPreview.vue'

const route = useRoute()
const router = useRouter()
const kbId = route.params.id

const knowledgeBase = ref({})
const documents = ref([])
const uploadDialogVisible = ref(false)
const uploading = ref(false)
const uploadRef = ref(null)
const selectedFiles = ref([])

const ragQuery = ref('')
const ragLoading = ref(false)
const ragResults = ref([])
const previewVisible = ref(false)
const previewDoc = ref(null)

function previewDocument(doc) {
  previewDoc.value = doc
  previewVisible.value = true
}

function getFileColor(fileType) {
  const colors = {
    pdf: '#f56c6c',
    doc: '#409eff',
    docx: '#409eff',
    txt: '#67c23a',
    md: '#e6a23c',
    html: '#909399'
  }
  return colors[fileType] || '#909399'
}

function formatSize(bytes) {
  if (!bytes) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB']
  let index = 0
  let size = bytes
  while (size >= 1024 && index < units.length - 1) {
    size /= 1024
    index++
  }
  return `${size.toFixed(1)} ${units[index]}`
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN')
}

function getStatusType(status) {
  const types = { 0: 'warning', 1: 'success', 2: 'danger' }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = { 0: '处理中', 1: '已索引', 2: '失败' }
  return texts[status] || '未知'
}

async function loadKnowledgeBase() {
  try {
    const res = await request.get('/kb')
    knowledgeBase.value = res.data.find(kb => kb.id === parseInt(kbId)) || {}
  } catch (error) {
    console.error('Failed to load knowledge base:', error)
  }
}

async function loadDocuments() {
  try {
    const res = await request.get(`/kb/${kbId}/documents`)
    documents.value = res.data
  } catch (error) {
    console.error('Failed to load documents:', error)
  }
}

function showUploadDialog() {
  selectedFiles.value = []
  uploadDialogVisible.value = true
}

function handleFileChange(file) {
  selectedFiles.value.push(file.raw)
}

function handleExceed() {
  ElMessage.warning('最多只能上传 5 个文件')
}

async function handleUpload() {
  if (selectedFiles.value.length === 0) {
    ElMessage.warning('请选择要上传的文件')
    return
  }
  
  uploading.value = true
  let successCount = 0
  
  for (const file of selectedFiles.value) {
    try {
      const formData = new FormData()
      formData.append('file', file)
      
      await request.post(`/kb/${kbId}/documents`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })
      successCount++
    } catch (error) {
      ElMessage.error(`上传失败: ${file.name}`)
    }
  }
  
  uploading.value = false
  uploadDialogVisible.value = false
  
  if (successCount > 0) {
    ElMessage.success(`成功上传 ${successCount} 个文档`)
    await loadDocuments()
    await loadKnowledgeBase()
  }
}

async function deleteDocument(doc) {
  try {
    await ElMessageBox.confirm(
      `确定要删除文档 "${doc.fileName}" 吗？`,
      '警告',
      { type: 'warning' }
    )
    
    await request.delete(`/kb/documents/${doc.id}`)
    ElMessage.success('删除成功')
    await loadDocuments()
    await loadKnowledgeBase()
  } catch {
    // Cancelled
  }
}

async function performRagQuery() {
  if (!ragQuery.value.trim()) {
    ElMessage.warning('请输入查询问题')
    return
  }
  
  ragLoading.value = true
  try {
    const res = await request.post('/kb/rag/query', {
      kbId: parseInt(kbId),
      question: ragQuery.value,
      topK: 5
    })
    ragResults.value = res.data
    if (ragResults.value.length === 0) {
      ElMessage.info('未找到相关内容')
    }
  } catch (error) {
    ElMessage.error('检索失败')
  } finally {
    ragLoading.value = false
  }
}

onMounted(() => {
  loadKnowledgeBase()
  loadDocuments()
})
</script>

<style lang="scss" scoped>
.knowledge-detail {
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  
  .header-left {
    display: flex;
    align-items: center;
    gap: 12px;
    
    h2 {
      margin: 0;
      font-size: 20px;
    }
  }
}

.kb-description {
  color: #666;
  font-size: 14px;
  margin-bottom: 20px;
  padding: 12px 16px;
  background: #f5f7fa;
  border-radius: 6px;
}

.document-list {
  margin-bottom: 30px;
}

.file-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.file-name {
  font-weight: 500;
}

.rag-section {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  
  h3 {
    margin: 0 0 16px;
    font-size: 16px;
    color: #333;
  }
}

.rag-input {
  margin-bottom: 20px;
}

.rag-results {
  h4 {
    margin: 0 0 12px;
    font-size: 14px;
    color: #666;
  }
}

.rag-item {
  padding: 12px;
  margin-bottom: 12px;
  background: #f5f7fa;
  border-radius: 6px;
  border-left: 3px solid #409eff;
}

.rag-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.rag-meta {
  font-size: 12px;
  color: #999;
}

.rag-content {
  font-size: 14px;
  line-height: 1.6;
  color: #333;
}
</style>