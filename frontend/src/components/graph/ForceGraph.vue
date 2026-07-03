<script setup>
import { ref, watch, onMounted, onUnmounted, computed } from 'vue'
import * as d3 from 'd3'
import { useGraphStore } from '@/stores/graphStore'
import { useGraphSimulation } from '@/composables/useGraphSimulation'

const props = defineProps({
  width: { type: Number, default: null },
  height: { type: Number, default: null },
  highlightPath: { type: Array, default: () => [] },
})

const emit = defineEmits(['node-click', 'node-dblclick'])

const graphStore = useGraphStore()
const containerRef = ref(null)
const svgRef = ref(null)

const { createSimulation, setupZoom, drag, highlightPath, fitToView, stop } =
  useGraphSimulation(containerRef)

let zoomBehavior = null
let gRoot = null

const dimensions = computed(() => ({
  width: props.width || containerRef.value?.clientWidth || 800,
  height: props.height || containerRef.value?.clientHeight || 600,
}))

function initGraph() {
  const svg = d3.select(svgRef.value)
  svg.selectAll('*').remove()

  const { width, height } = dimensions.value
  svg.attr('width', width).attr('height', height)

  gRoot = svg.append('g').attr('class', 'graph-root')

  zoomBehavior = setupZoom(svgRef.value, (transform) => {
    gRoot.attr('transform', transform)
  })

  render()
}

function render() {
  if (!gRoot || !graphStore.nodes.length) return

  const nodes = graphStore.nodes.map((n) => ({ ...n, id: String(n.id) }))
  const nodeById = new Map(nodes.map((n) => [n.id, n]))
  const links = graphStore.links
    .map((l) => ({
      ...l,
      source: nodeById.get(String(l.source)) || String(l.source),
      target: nodeById.get(String(l.target)) || String(l.target),
    }))
    .filter((l) => l.source && l.target && typeof l.source === 'object' && typeof l.target === 'object')

  if (props.highlightPath?.length) {
    highlightPath(props.highlightPath, nodes, links)
  }

  const sim = createSimulation(nodes, links)

  const link = gRoot
    .append('g')
    .attr('class', 'links')
    .selectAll('line')
    .data(links)
    .join('line')
    .attr('stroke', (d) => (d.highlighted ? '#10b981' : d.dimmed ? '#1e293b' : '#334155'))
    .attr('stroke-width', (d) => (d.highlighted ? 2.5 : 1))
    .attr('stroke-opacity', (d) => (d.dimmed ? 0.2 : 0.6))

  const node = gRoot
    .append('g')
    .attr('class', 'nodes')
    .selectAll('g')
    .data(nodes)
    .join('g')
    .attr('cursor', 'pointer')
    .call(drag())

  node
    .append('circle')
    .attr('r', (d) => d.radius || 10)
    .attr('fill', (d) =>
      d.highlighted ? '#10b981' : d.dimmed ? '#1e293b' : d.color || '#059669'
    )
    .attr('stroke', (d) => (d.highlighted ? '#34d399' : '#064e3b'))
    .attr('stroke-width', 2)
    .attr('opacity', (d) => (d.dimmed ? 0.3 : 1))

  node
    .append('text')
    .text((d) => d.label || d.title || d.id?.slice(0, 8))
    .attr('x', 14)
    .attr('y', 4)
    .attr('fill', '#94a3b8')
    .attr('font-size', '11px')
    .attr('pointer-events', 'none')

  node.on('click', (_, d) => {
    graphStore.selectNode(d)
    emit('node-click', d)
  })

  node.on('dblclick', (_, d) => emit('node-dblclick', d))

  sim.on('tick', () => {
    link
      .attr('x1', (d) => d.source.x)
      .attr('y1', (d) => d.source.y)
      .attr('x2', (d) => d.target.x)
      .attr('y2', (d) => d.target.y)

    node.attr('transform', (d) => `translate(${d.x},${d.y})`)
  })
}

watch(
  () => [graphStore.nodes, graphStore.links],
  () => {
    initGraph()
  },
  { deep: true }
)

watch(
  () => props.highlightPath,
  () => initGraph(),
  { deep: true }
)

onMounted(async () => {
  if (!graphStore.nodes.length) {
    await graphStore.fetchGraph()
  }
  initGraph()
})

onUnmounted(() => stop())

defineExpose({ fitToView: () => fitToView(svgRef.value, graphStore.nodes) })
</script>

<template>
  <div ref="containerRef" class="relative h-full w-full overflow-hidden rounded-xl bg-slate-950">
    <svg ref="svgRef" class="h-full w-full" />
    <div
      v-if="graphStore.loading"
      class="absolute inset-0 flex items-center justify-center bg-slate-950/60"
    >
      <span class="text-sm text-emerald-400">加载图谱…</span>
    </div>
  </div>
</template>
