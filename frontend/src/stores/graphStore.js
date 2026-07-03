import { defineStore } from 'pinia'
import { ref } from 'vue'
import { graphApi } from '@/api/graph'

export const useGraphStore = defineStore('graph', () => {
  const nodes = ref([])
  const links = ref([])
  const selectedNode = ref(null)
  const pathResult = ref(null)
  const loading = ref(false)
  const stats = ref({ totalNotes: 0, totalLinks: 0 })

  async function fetchGraph() {
    loading.value = true
    try {
      const [nodeList, relationList, statsData] = await Promise.all([
        graphApi.getNodes(),
        graphApi.getRelations(),
        graphApi.getStats(),
      ])
      nodes.value = nodeList || []
      links.value = (relationList || []).map((r) => ({
        source: r.source,
        target: r.target,
        linkType: r.linkType,
      }))
      stats.value = statsData || { totalNotes: 0, totalLinks: 0 }
    } finally {
      loading.value = false
    }
  }

  async function findPath(from, to) {
    loading.value = true
    try {
      pathResult.value = await graphApi.getPath(from, to)
      return pathResult.value
    } finally {
      loading.value = false
    }
  }

  function selectNode(node) {
    selectedNode.value = node
  }

  return {
    nodes,
    links,
    selectedNode,
    pathResult,
    loading,
    stats,
    fetchGraph,
    findPath,
    selectNode,
  }
})
