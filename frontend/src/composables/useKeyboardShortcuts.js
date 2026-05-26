import { ref, onMounted, onUnmounted } from 'vue'

export function useKeyboardShortcuts() {
  const shortcuts = ref([
    { key: 'ctrl+n', action: 'newChat', description: 'shortcuts.newChat' },
    { key: 'ctrl+enter', action: 'send', description: 'shortcuts.send' },
    { key: 'ctrl+shift+d', action: 'toggleTheme', description: 'shortcuts.toggleTheme' },
    { key: 'ctrl+k', action: 'search', description: 'shortcuts.search' },
    { key: 'ctrl+b', action: 'toggleSidebar', description: 'shortcuts.toggleSidebar' },
    { key: 'ctrl+i', action: 'focusInput', description: 'shortcuts.focusInput' },
    { key: 'ctrl+/', action: 'showHelp', description: 'shortcuts.showHelp' }
  ])

  const showHelpDialog = ref(false)
  const shortcutHandlers = {}

  function registerShortcut(action, handler) {
    shortcutHandlers[action] = handler
  }

  function handleKeydown(event) {
    const isCtrl = event.ctrlKey || event.metaKey
    const isShift = event.shiftKey
    const key = event.key.toLowerCase()

    // Build key combination string
    let combo = []
    if (isCtrl) combo.push('ctrl')
    if (isShift) combo.push('shift')
    combo.push(key)
    const keyCombo = combo.join('+')

    // Find matching shortcut
    const shortcut = shortcuts.value.find(s => s.key === keyCombo)
    if (shortcut && shortcutHandlers[shortcut.action]) {
      event.preventDefault()
      shortcutHandlers[shortcut.action]()
    }
  }

  onMounted(() => {
    document.addEventListener('keydown', handleKeydown)
  })

  onUnmounted(() => {
    document.removeEventListener('keydown', handleKeydown)
  })

  return {
    shortcuts,
    showHelpDialog,
    registerShortcut
  }
}
