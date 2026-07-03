import { computed } from 'vue'
import { BACKLINK_PATTERN } from '@/utils/constants'

export function useBacklinkParser(contentRef) {
  const backlinks = computed(() => {
    const content = typeof contentRef === 'function' ? contentRef() : contentRef?.value ?? contentRef ?? ''
    if (!content) return []

    const matches = [...content.matchAll(BACKLINK_PATTERN)]
    const seen = new Set()
    const result = []

    for (const match of matches) {
      const title = match[1]?.trim()
      if (!title || seen.has(title.toLowerCase())) continue
      seen.add(title.toLowerCase())
      result.push({
        title,
        raw: match[0],
        index: match.index,
      })
    }

    return result
  })

  function insertBacklink(title) {
    return `[[${title}]]`
  }

  function replaceBacklink(content, oldTitle, newTitle) {
    const pattern = new RegExp(`\\[\\[${escapeRegex(oldTitle)}\\]\\]`, 'g')
    return content.replace(pattern, `[[${newTitle}]]`)
  }

  function wrapSelection(selectedText) {
    if (!selectedText) return '[[]]'
    return `[[${selectedText}]]`
  }

  return {
    backlinks,
    insertBacklink,
    replaceBacklink,
    wrapSelection,
  }
}

function escapeRegex(str) {
  return str.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
}
