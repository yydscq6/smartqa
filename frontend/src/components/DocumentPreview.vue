<template>
  <el-dialog
    v-model="visible"
    :title="$t('knowledge.previewTitle')"
    width="80%"
    top="5vh"
    @close="handleClose"
  >
    <div class="preview-container">
      <div v-if="loading" class="preview-loading">
        <el-icon :size="48" class="is-loading"><Loading /></el-icon>
        <p>{{ $t('knowledge.loadingContent') }}</p>
      </div>
      <div v-else-if="isPdf" class="pdf-preview">
        <div class="pdf-controls">
          <el-button :disabled="currentPage <= 1" @click="currentPage--">
            <el-icon><ArrowLeft /></el-icon>
          </el-button>
          <span>{{ currentPage }} / {{ totalPages }}</span>
          <el-button :disabled="currentPage >= totalPages" @click="currentPage++">
            <el-icon><ArrowRight /></el-icon>
          </el-button>
          <el-button @click="zoomIn"><el-icon><ZoomIn /></el-icon></el-button>
          <el-button @click="zoomOut"><el-icon><ZoomOut /></el-icon></el-button>
          <span>{{ Math.round(scale * 100) }}%</span>
        </div>
        <div class="pdf-viewer"><canvas ref="pdfCanvasRef"></canvas></div>
      </div>
      <div v-else-if="isText" class="text-preview">
        <div class="text-content" v-html="renderedContent"></div>
      </div>
      <div v-else-if="isWord" class="word-preview">
        <div class="word-content" v-html="wordContent"></div>
      </div>
      <div v-else class="empty-preview">
        <el-icon :size="64"><Document /></el-icon>
        <p>{{ $t('knowledge.noContent') }}</p>
      </div>
    </div>
    <template #footer>
      <el-button @click="handleClose">{{ $t('common.close') }}</el-button>
      <el-button v-if="document" type="primary" @click="downloadDocument">
        <el-icon><Download /></el-icon>
        {{ $t('knowledge.download') }}
      </el-button>
    </template>
  </el-dialog>
</template>
<script setup>
import { ref, computed, watch, nextTick } from 'vue'
import { marked } from 'marked'
import request from '@/utils/request'
const props = defineProps({ modelValue: Boolean, document: Object })
const emit = defineEmits(['update:modelValue'])
const visible = computed({ get: () => props.modelValue, set: (val) => emit('update:modelValue', val) })
const loading = ref(false)
const content = ref('')
const wordContent = ref('')
const currentPage = ref(1)
const totalPages = ref(1)
const scale = ref(1.0)
const pdfCanvasRef = ref(null)
const pdfViewerRef = ref(null)
let pdfDoc = null
const isPdf = computed(() => props.document?.fileType?.toLowerCase() === 'pdf')
const isText = computed(() => { const t = props.document?.fileType?.toLowerCase(); return ['txt','md','markdown','html'].includes(t) })
const isWord = computed(() => { const t = props.document?.fileType?.toLowerCase(); return ['doc','docx'].includes(t) })
const renderedContent = computed(() => {
  if (!content.value) return ''
  const t = props.document?.fileType?.toLowerCase()
  if (t === 'md' || t === 'markdown') return marked(content.value)
  if (t === 'html') return content.value
  return '<pre style="white-space:pre-wrap;word-break:break-word;">' + escapeHtml(content.value) + '</pre>'
})
function escapeHtml(text) { const d = document.createElement('div'); d.textContent = text; return d.innerHTML }
watch(() => props.modelValue, async (val) => { if (val && props.document) await loadDocument() })
async function loadDocument() {
  loading.value = true
  try {
    const res = await request.get('/kb/documents/' + props.document.id + '/content')
    const data = res.data
    if (isPdf.value) await loadPdf(data.content || data.filePath)
    else if (isWord.value) wordContent.value = data.content || '<p>Cannot parse document</p>'
    else content.value = data.content || ''
  } catch (error) {
    if (props.document.content) content.value = props.document.content
  } finally { loading.value = false }
}
async function loadPdf(urlOrBase64) {
  try {
    const pdfjsLib = await import('pdfjs-dist')
    pdfjsLib.GlobalWorkerOptions.workerSrc = '//cdnjs.cloudflare.com/ajax/libs/pdf.js/' + pdfjsLib.version + '/pdf.worker.min.js'
    let loadingTask
    if (urlOrBase64.startsWith('data:') || urlOrBase64.startsWith('http')) loadingTask = pdfjsLib.getDocument(urlOrBase64)
    else { const raw = atob(urlOrBase64); const arr = new Uint8Array(raw.length); for (let i=0;i<raw.length;i++) arr[i]=raw.charCodeAt(i); loadingTask = pdfjsLib.getDocument({data:arr}) }
    pdfDoc = await loadingTask.promise; totalPages.value = pdfDoc.numPages; currentPage.value = 1; await renderPage(1)
  } catch(e) { content.value = 'PDF load failed' }
}
async function renderPage(pageNum) {
  if (!pdfDoc || !pdfCanvasRef.value) return
  const page = await pdfDoc.getPage(pageNum)
  const viewport = page.getViewport({ scale: scale.value })
  const canvas = pdfCanvasRef.value
  const ctx = canvas.getContext('2d')
  canvas.height = viewport.height; canvas.width = viewport.width
  await page.render({ canvasContext: ctx, viewport }).promise
}
function zoomIn() { scale.value = Math.min(scale.value + 0.2, 3.0); nextTick(() => renderPage(currentPage.value)) }
function zoomOut() { scale.value = Math.max(scale.value - 0.2, 0.5); nextTick(() => renderPage(currentPage.value)) }
watch(currentPage, (p) => { if (p >= 1 && p <= totalPages.value) nextTick(() => renderPage(p)) })
function downloadDocument() { if (props.document) window.open('/api/kb/documents/' + props.document.id + '/download', '_blank') }
function handleClose() { visible.value = false; content.value = ''; wordContent.value = ''; pdfDoc = null; currentPage.value = 1; totalPages.value = 1; scale.value = 1.0 }
</script>
<style lang="scss" scoped>
.preview-container { min-height: 400px; max-height: 70vh; overflow: auto; }
.preview-loading { display: flex; flex-direction: column; align-items: center; justify-content: center; height: 400px; color: #909399; p { margin-top: 16px; } }
.pdf-preview { .pdf-controls { display: flex; align-items: center; gap: 12px; padding: 12px; background: #f5f7fa; border-radius: 6px; margin-bottom: 12px; span { min-width: 80px; text-align: center; font-size: 14px; } } .pdf-viewer { display: flex; justify-content: center; overflow: auto; padding: 16px; background: #e8e8e8; border-radius: 6px; canvas { box-shadow: 0 2px 12px rgba(0,0,0,0.2); } } }
.text-preview .text-content { padding: 16px; line-height: 1.8; font-size: 14px; color: #333; word-break: break-word; :deep(pre) { background: #f5f7fa; padding: 16px; border-radius: 6px; overflow-x: auto; } :deep(code) { font-family: 'Consolas', 'Monaco', monospace; } }
.word-preview .word-content { padding: 16px; line-height: 1.8; font-size: 14px; color: #333; :deep(table) { border-collapse: collapse; width: 100%; margin: 12px 0; td, th { border: 1px solid #ddd; padding: 8px; } } :deep(img) { max-width: 100%; } }
.empty-preview { display: flex; flex-direction: column; align-items: center; justify-content: center; height: 400px; color: #909399; p { margin-top: 16px; } }
</style>
