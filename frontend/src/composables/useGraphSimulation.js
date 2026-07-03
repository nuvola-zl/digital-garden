import { ref, onUnmounted, watch } from 'vue'
import * as d3 from 'd3'

export function useGraphSimulation(containerRef, options = {}) {
  const simulation = ref(null)
  const zoomTransform = ref(d3.zoomIdentity)

  const defaults = {
    linkDistance: 80,
    chargeStrength: -300,
    centerStrength: 0.05,
    ...options,
  }

  function createSimulation(nodes, links) {
    stop()

    const sim = d3
      .forceSimulation(nodes)
      .force(
        'link',
        d3
          .forceLink(links)
          .id((d) => d.id)
          .distance(defaults.linkDistance)
      )
      .force('charge', d3.forceManyBody().strength(defaults.chargeStrength))
      .force('center', d3.forceCenter(0, 0).strength(defaults.centerStrength))
      .force('collision', d3.forceCollide().radius((d) => (d.radius || 12) + 4))

    simulation.value = sim
    return sim
  }

  function setupZoom(svgEl, onZoom) {
    if (!svgEl) return null

    const zoom = d3
      .zoom()
      .scaleExtent([0.2, 4])
      .on('zoom', (event) => {
        zoomTransform.value = event.transform
        onZoom?.(event.transform)
      })

    d3.select(svgEl).call(zoom)
    return zoom
  }

  function drag(node) {
    function dragstarted(event) {
      if (!event.active) simulation.value?.alphaTarget(0.3).restart()
      event.subject.fx = event.subject.x
      event.subject.fy = event.subject.y
    }

    function dragged(event) {
      event.subject.fx = event.x
      event.subject.fy = event.y
    }

    function dragended(event) {
      if (!event.active) simulation.value?.alphaTarget(0)
      event.subject.fx = null
      event.subject.fy = null
    }

    return d3.drag().on('start', dragstarted).on('drag', dragged).on('end', dragended)
  }

  function highlightPath(pathNodeIds, allNodes, allLinks) {
    const idSet = new Set(pathNodeIds || [])
    allNodes.forEach((n) => {
      n.highlighted = idSet.has(n.id)
      n.dimmed = pathNodeIds?.length > 0 && !idSet.has(n.id)
    })
    allLinks.forEach((l) => {
      const sourceId = typeof l.source === 'object' ? l.source.id : l.source
      const targetId = typeof l.target === 'object' ? l.target.id : l.target
      l.highlighted =
        idSet.has(sourceId) && idSet.has(targetId) && pathNodeIds?.length > 1
      l.dimmed = pathNodeIds?.length > 0 && !l.highlighted
    })
  }

  function fitToView(svgEl, nodes, padding = 40) {
    if (!svgEl || !nodes?.length) return

    const xs = nodes.map((n) => n.x).filter((x) => x != null)
    const ys = nodes.map((n) => n.y).filter((y) => y != null)
    if (!xs.length) return

    const minX = Math.min(...xs) - padding
    const maxX = Math.max(...xs) + padding
    const minY = Math.min(...ys) - padding
    const maxY = Math.max(...ys) + padding

    const width = svgEl.clientWidth || 800
    const height = svgEl.clientHeight || 600
    const graphWidth = maxX - minX || 1
    const graphHeight = maxY - minY || 1
    const scale = Math.min(width / graphWidth, height / graphHeight, 2) * 0.9
    const tx = width / 2 - ((minX + maxX) / 2) * scale
    const ty = height / 2 - ((minY + maxY) / 2) * scale

    const transform = d3.zoomIdentity.translate(tx, ty).scale(scale)
    zoomTransform.value = transform
    return transform
  }

  function stop() {
    simulation.value?.stop()
    simulation.value = null
  }

  function restart(alpha = 1) {
    simulation.value?.alpha(alpha).restart()
  }

  onUnmounted(stop)

  return {
    simulation,
    zoomTransform,
    createSimulation,
    setupZoom,
    drag,
    highlightPath,
    fitToView,
    stop,
    restart,
  }
}

export function useGraphResize(containerRef, callback) {
  watch(
    containerRef,
    (el) => {
      if (!el) return undefined
      const observer = new ResizeObserver(() => callback?.())
      observer.observe(el)
      return () => observer.disconnect()
    },
    { immediate: true }
  )
}
