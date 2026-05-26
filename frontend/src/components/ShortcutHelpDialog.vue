<template>
  <el-dialog
    v-model="visible"
    :title="$t('shortcuts.title')"
    width="480px"
    @close="visible = false"
  >
    <div class="shortcuts-list">
      <div v-for="shortcut in shortcuts" :key="shortcut.action" class="shortcut-item">
        <span class="shortcut-desc">{{ $t(shortcut.description) }}</span>
        <div class="shortcut-keys">
          <kbd v-for="(part, idx) in parseKey(shortcut.key)" :key="idx">
            {{ part }}
          </kbd>
        </div>
      </div>
    </div>
    <template #footer>
      <el-button @click="visible = false">{{ $t('common.close') }}</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  modelValue: Boolean,
  shortcuts: { type: Array, default: () => [] }
})

const emit = defineEmits(['update:modelValue'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const keyLabels = {
  ctrl: 'Ctrl',
  shift: 'Shift',
  alt: 'Alt',
  enter: 'Enter',
  n: 'N',
  k: 'K',
  b: 'B',
  i: 'I',
  d: 'D',
  '/': '/'
}

function parseKey(key) {
  return key.split('+').map(k => keyLabels[k] || k.toUpperCase())
}
</script>

<style lang="scss" scoped>
.shortcuts-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.shortcut-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 6px;
}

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
    font-family: 'Consolas', 'Monaco', monospace;
    color: #606266;
    box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
  }
}
</style>
