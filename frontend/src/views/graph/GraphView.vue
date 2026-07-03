<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import ForceGraph from '@/components/graph/ForceGraph.vue'
import GraphNodeCard from '@/components/graph/GraphNodeCard.vue'
import PathFinder from '@/components/graph/PathFinder.vue'
import { useGraphStore } from '@/stores/graphStore'

const router = useRouter()
const graphStore = useGraphStore()

const highlightPathIds = ref([])

const selectedNode = computed(() => graphStore.selectedNode)

function handleNodeClick(node) {
  graphStore.selectNode(node)
}

function handleNodeDblclick(node) {
  if (node.id) {
    router.push({ name: 'note-editor', params: { id: node.id } })
  }
}

function handlePathFound(pathIds) {
  highlightPathIds.value = pathIds || []
}

function handleOpenNote(node) {
  if (node?.id) {
    router.push({ name: 'note-editor', params: { id: node.id } })
  }
}

function closeCard() {
  graphStore.selectNode(null)
}
</script>

<template>
  <main class="flex h-screen flex-col bg-slate-950">
    <header class="flex items-center justify-between border-b border-slate-800 px-4 py-3">
      <nav class="flex items-center gap-4">
        <router-link to="/notes" class="text-emerald-400 hover:text-emerald-300">🌿 Garden</router-link>
        <span class="text-sm font-medium text-slate-300">知识图谱</span>
      </nav>
      <router-link :to="{ name: 'notes' }" class="btn-secondary text-xs">返回笔记</router-link>
    </header>

    <div class="relative flex flex-1 overflow-hidden">
      <section class="flex-1 p-4">
        <ForceGraph
          :highlight-path="highlightPathIds"
          @node-click="handleNodeClick"
          @node-dblclick="handleNodeDblclick"
        />
      </section>

      <aside class="flex w-80 flex-col gap-4 overflow-y-auto border-l border-slate-800 bg-slate-900/50 p-4">
        <PathFinder @path-found="handlePathFound" />
        <GraphNodeCard
          v-if="selectedNode"
          :node="selectedNode"
          @open="handleOpenNote"
          @close="closeCard"
        />
      </aside>
    </div>
  </main>
</template>
