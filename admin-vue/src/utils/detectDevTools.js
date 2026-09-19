const detectDevTools = () => {
  const handleDevToolsOpen = () => {
    try {
      if (window.close) {
        window.close()
      }
    } catch (e) {}
    window.location.href = 'about:blank'
  }

  const disableRightClick = () => {
    document.addEventListener('contextmenu', (e) => {
      e.preventDefault()
      e.stopPropagation()
      e.stopImmediatePropagation()
      return false
    }, true)
  }

  const disableShortcuts = () => {
    const handleKeyDown = (e) => {
      const key = e.key.toLowerCase()
      const ctrl = e.ctrlKey || e.metaKey
      const shift = e.shiftKey
      const alt = e.altKey

      const shortcuts = [
        key === 'f12',
        ctrl && shift && key === 'i',
        ctrl && shift && key === 'j',
        ctrl && shift && key === 'c',
        ctrl && key === 'u',
        ctrl && alt && key === 'i',
        shift && key === 'f12',
        ctrl && alt && key === 'j',
        alt && key === 'f12',
      ]

      if (shortcuts.some(Boolean)) {
        e.preventDefault()
        e.stopPropagation()
        e.stopImmediatePropagation()
        handleDevToolsOpen()
        return false
      }
    }

    document.addEventListener('keydown', handleKeyDown, true)
    window.addEventListener('keydown', handleKeyDown, true)
  }

  const disableSelectAndCopy = () => {
    const handleSelect = (e) => {
      e.preventDefault()
      e.stopPropagation()
      return false
    }
    document.addEventListener('selectstart', handleSelect, true)
    document.addEventListener('copy', handleSelect, true)
    document.addEventListener('cut', handleSelect, true)
    document.addEventListener('paste', handleSelect, true)
  }

  const detectByWindowSize = () => {
    let lastWidth = window.outerWidth
    let lastHeight = window.outerHeight

    const check = () => {
      const widthDiff = Math.abs(window.outerWidth - window.innerWidth)
      const heightDiff = Math.abs(window.outerHeight - window.innerHeight)

      if (widthDiff > 100 || heightDiff > 100) {
        handleDevToolsOpen()
        return
      }

      const widthChanged = Math.abs(window.outerWidth - lastWidth) > 50
      const heightChanged = Math.abs(window.outerHeight - lastHeight) > 50

      if (widthChanged || heightChanged) {
        handleDevToolsOpen()
        return
      }

      lastWidth = window.outerWidth
      lastHeight = window.outerHeight
    }

    window.addEventListener('resize', check, true)
    setInterval(check, 100)
  }

  const detectByConsole = () => {
    const check = () => {
      const devtools = /./
      devtools.toString = function() {
        handleDevToolsOpen()
        return ''
      }
      console.log('%c', devtools)
    }
    setInterval(check, 300)
  }

  const detectByDebugger = () => {
    const check = () => {
      const start = performance.now()
      debugger
      const end = performance.now()
      if (end - start > 50) {
        handleDevToolsOpen()
      }
    }
    setInterval(check, 100)
  }

  const addAntiDebugStyles = () => {
    const style = document.createElement('style')
    style.textContent = `
      * {
        -webkit-user-select: none !important;
        -moz-user-select: none !important;
        -ms-user-select: none !important;
        user-select: none !important;
      }
      ::selection {
        background: transparent !important;
      }
      body {
        -webkit-touch-callout: none !important;
        -webkit-user-select: none !important;
      }
    `
    document.head.appendChild(style)
  }

  const startProtection = () => {
    disableRightClick()
    disableShortcuts()
    disableSelectAndCopy()
    detectByWindowSize()
    detectByConsole()
    detectByDebugger()
    addAntiDebugStyles()
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', startProtection)
  } else {
    startProtection()
  }
}

export default detectDevTools
