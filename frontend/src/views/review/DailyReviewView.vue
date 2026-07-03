<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { reviewApi } from '@/api/review'

const router = useRouter()
const reviews = ref([])
const stats = ref({ total: 0, reviewed: 0, completionRate: 0 })

async function fetchData() {
  const [today, s] = await Promise.all([reviewApi.getToday(), reviewApi.getStats()])
  reviews.value = (today || []).map((r) => ({ ...r, answer: '' }))
  stats.value = s || { total: 0, reviewed: 0, completionRate: 0 }
}

async function generate() {
  await reviewApi.generate()
  await fetchData()
}

async function complete(item) {
  await reviewApi.complete(item.reviewId, item.answer)
  await fetchData()
}

async function skip(reviewId) {
  await reviewApi.skip(reviewId)
  await fetchData()
}

onMounted(fetchData)
</script>

<template>
  <main class="min-h-screen bg-slate-950 p-8 text-slate-200">
    <div class="mx-auto max-w-3xl">
      <div class="mb-8 flex justify-between">
        <div>
          <h1 class="text-2xl font-bold text-emerald-400">每日回顾</h1>
          <p class="text-slate-400">基于知识关联的智能复习</p>
        </div>
        <div class="flex gap-2">
          <button class="rounded-lg bg-emerald-600 px-4 py-2 text-sm text-white" @click="generate">生成今日回顾</button>
          <router-link to="/notes" class="rounded-lg bg-slate-800 px-4 py-2 text-sm text-slate-300">返回</router-link>
        </div>
      </div>
      <div class="mb-8 grid grid-cols-3 gap-4">
        <div class="rounded-xl border border-slate-800 p-4"><div class="text-2xl font-bold">{{ stats.total }}</div><div class="text-xs text-slate-500">总次数</div></div>
        <div class="rounded-xl border border-slate-800 p-4"><div class="text-2xl font-bold text-emerald-400">{{ stats.reviewed }}</div><div class="text-xs text-slate-500">已完成</div></div>
        <div class="rounded-xl border border-slate-800 p-4"><div class="text-2xl font-bold text-amber-400">{{ stats.completionRate }}%</div><div class="text-xs text-slate-500">完成率</div></div>
      </div>
      <p v-if="!reviews.length" class="py-16 text-center text-slate-600">今日暂无复习，点击上方按钮生成</p>
      <div v-else class="space-y-4">
        <article v-for="item in reviews" :key="item.reviewId" class="rounded-xl border border-slate-800 p-6" :class="{ 'opacity-50': item.status !== 'PENDING' }">
          <h3 class="mb-2 cursor-pointer text-lg font-semibold hover:text-emerald-400" @click="router.push({ name: 'note-editor', params: { id: item.noteId } })">{{ item.noteTitle }}</h3>
          <p class="mb-4 rounded-lg bg-slate-800/50 p-3 text-sm text-slate-300">{{ item.aiQuestion }}</p>
          <div v-if="item.status === 'PENDING'" class="flex gap-3">
            <textarea v-model="item.answer" class="flex-1 rounded-lg border border-slate-700 bg-slate-800 p-3 text-sm" placeholder="可选：写下你的回答" />
            <div class="flex flex-col gap-2">
              <button class="rounded-lg bg-emerald-600 px-4 py-2 text-sm text-white" @click="complete(item)">完成</button>
              <button class="rounded-lg bg-slate-700 px-4 py-2 text-sm" @click="skip(item.reviewId)">跳过</button>
            </div>
          </div>
          <p v-else class="text-sm text-emerald-400">{{ item.status === 'REVIEWED' ? '已完成' : '已跳过' }}</p>
        </article>
      </div>
    </div>
  </main>
</template>
