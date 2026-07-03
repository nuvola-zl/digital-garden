export const NOTE_TYPES = {
  PERMANENT: 'permanent',
  FLEETING: 'fleeting',
  LITERATURE: 'literature',
  DAILY: 'daily',
}

export const GRAPH_NODE_TYPES = {
  NOTE: 'note',
  TAG: 'tag',
  CLUSTER: 'cluster',
}

export const REVIEW_INTERVALS = [1, 3, 7, 14, 30, 90]

export const WS_EVENTS = {
  NOTE_UPDATED: 'note.updated',
  GRAPH_UPDATED: 'graph.updated',
  AI_STREAM: 'ai.stream',
  REVIEW_DUE: 'review.due',
}

export const STORAGE_KEYS = {
  TOKEN: 'dg_token',
  THEME: 'dg_theme',
  SIDEBAR_COLLAPSED: 'dg_sidebar_collapsed',
  EDITOR_SETTINGS: 'dg_editor_settings',
}

export const DEFAULT_PAGE_SIZE = 20

export const BACKLINK_PATTERN = /\[\[([^\]]+)\]\]/g

export const ROUTES = {
  LOGIN: 'login',
  REGISTER: 'register',
  NOTES: 'notes',
  GRAPH: 'graph',
  REVIEW: 'review',
  SEARCH: 'search',
  SETTINGS: 'settings',
}
