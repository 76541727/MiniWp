<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { NTag } from 'naive-ui';
import { fetchDashboardStats } from '@/service/api';
import { formatDateTime, postStatusRecord } from '@/utils/cms';

defineOptions({ name: 'Home' });

const loading = ref(false);
const stats = ref<Api.Cms.Stats | null>(null);

const cards = computed(() => {
  const s = stats.value;
  return [
    { label: '文章总数', value: s?.postCount ?? 0, color: '#2563eb' },
    { label: '已发布', value: s?.publishedCount ?? 0, color: '#0f766e' },
    { label: '草稿', value: s?.draftCount ?? 0, color: '#d97706' },
    { label: '待审评论', value: s?.pendingCommentCount ?? 0, color: '#dc2626' },
    { label: '总阅读量', value: s?.totalViews ?? 0, color: '#7c3aed' },
    { label: '评论总数', value: s?.commentCount ?? 0, color: '#0891b2' },
    { label: '媒体文件', value: s?.mediaCount ?? 0, color: '#4d7c0f' },
    { label: '后台用户', value: s?.userCount ?? 0, color: '#be185d' }
  ];
});

async function load() {
  loading.value = true;
  const { data, error } = await fetchDashboardStats();
  loading.value = false;
  if (error) return;
  stats.value = data;
}

onMounted(load);
</script>

<template>
  <NSpin :show="loading">
    <NSpace vertical :size="16">
      <NGrid :x-gap="16" :y-gap="16" cols="2 s:2 m:4" responsive="screen" item-responsive>
        <NGi v-for="item in cards" :key="item.label" span="1">
          <NCard :bordered="false" size="small" class="rounded-12px">
            <div class="text-13px text-gray-500">{{ item.label }}</div>
            <div class="mt-4px text-26px font-600" :style="{ color: item.color }">
              {{ item.value }}
            </div>
          </NCard>
        </NGi>
      </NGrid>

      <NGrid :x-gap="16" :y-gap="16" cols="1 m:2" responsive="screen" item-responsive>
        <NGi span="1">
          <NCard :bordered="false" title="最近文章" class="rounded-12px">
            <div v-if="!stats?.recentPosts?.length" class="py-24px text-center text-gray-400">暂无文章</div>
            <div
              v-for="post in stats?.recentPosts || []"
              :key="post.id"
              class="flex items-center justify-between gap-12px border-b border-gray-100 py-10px last:border-b-0"
            >
              <div class="min-w-0 flex-1">
                <div class="truncate text-14px font-500">{{ post.title }}</div>
                <div class="mt-2px text-12px text-gray-400">{{ formatDateTime(post.createdAt) }}</div>
              </div>
              <NTag :type="postStatusRecord[post.status]?.type || 'default'" size="small" :bordered="false">
                {{ postStatusRecord[post.status]?.label || post.status }}
              </NTag>
            </div>
          </NCard>
        </NGi>
        <NGi span="1">
          <NCard :bordered="false" title="最新评论" class="rounded-12px">
            <div v-if="!stats?.recentComments?.length" class="py-24px text-center text-gray-400">暂无评论</div>
            <div
              v-for="comment in stats?.recentComments || []"
              :key="comment.id"
              class="border-b border-gray-100 py-10px last:border-b-0"
            >
              <div class="flex items-center justify-between gap-12px">
                <span class="text-14px font-500">{{ comment.author }}</span>
                <span class="text-12px text-gray-400">{{ formatDateTime(comment.createdAt) }}</span>
              </div>
              <div class="mt-2px line-clamp-2 text-13px text-gray-500">{{ comment.content }}</div>
            </div>
          </NCard>
        </NGi>
      </NGrid>
    </NSpace>
  </NSpin>
</template>
