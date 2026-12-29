<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { fetchDeleteMedia, fetchMediaList, fetchUploadMedia } from '@/service/api';
import { formatDateTime, formatFileSize } from '@/utils/cms';

defineOptions({ name: 'CmsMedia' });

const loading = ref(false);
const uploading = ref(false);
const list = ref<Api.Cms.Media[]>([]);
const total = ref(0);
const page = ref(1);
const pageSize = 12;
const fileInput = ref<HTMLInputElement | null>(null);

const pagination = computed(() => ({
  page: page.value,
  pageSize,
  itemCount: total.value,
  onChange: (next: number) => {
    page.value = next;
    load();
  }
}));

async function load() {
  loading.value = true;
  const { data, error } = await fetchMediaList({ page: page.value, size: pageSize });
  loading.value = false;
  if (error) return;
  list.value = data.records;
  total.value = data.total;
}

function pickFile() {
  fileInput.value?.click();
}

async function onFileChange(event: Event) {
  const input = event.target as HTMLInputElement;
  const file = input.files && input.files[0];
  if (!file) return;
  uploading.value = true;
  const { error } = await fetchUploadMedia(file);
  uploading.value = false;
  input.value = '';
  if (error) return;
  window.$message?.success('上传成功');
  page.value = 1;
  load();
}

const API_BASE = (import.meta.env.VITE_SERVICE_BASE_URL || '').replace(/\/$/, '');

/** 后端返回的 /uploads/xx 是相对地址，后台页面与接口不同源，需要补全后才能预览 */
function fileUrl(url: string) {
  if (/^(https?:)?\/\//.test(url)) {
    return url;
  }
  return API_BASE + url;
}

async function copyUrl(url: string) {
  try {
    await navigator.clipboard.writeText(url);
    window.$message?.success('链接已复制');
  } catch {
    window.$message?.warning(`复制失败，请手动复制：${url}`);
  }
}

async function remove(item: Api.Cms.Media) {
  window.$dialog?.warning({
    title: '删除图片',
    content: `确定删除「${item.originalName}」？删除后已引用该地址的文章将无法显示图片。`,
    positiveText: '删除',
    negativeText: '取消',
    onPositiveClick: async () => {
      const { error } = await fetchDeleteMedia(item.id);
      if (error) return;
      window.$message?.success('已删除');
      load();
    }
  });
}

onMounted(load);
</script>

<template>
  <div class="h-full">
    <NCard :bordered="false" class="sm:card-wrapper" title="媒体库">
      <template #header-extra>
        <NButton type="primary" :loading="uploading" @click="pickFile">上传图片</NButton>
      </template>

      <input ref="fileInput" type="file" accept="image/*" class="hidden" @change="onFileChange" />

      <div class="mb-12px text-13px text-gray-400">
        支持 jpg / png / gif / webp / bmp，单张不超过 5MB。上传后可复制链接，填到文章封面或正文中。
      </div>

      <NSpin :show="loading">
        <div v-if="!list.length" class="py-48px text-center text-gray-400">还没有图片，点右上角上传第一张。</div>
        <NGrid v-else :x-gap="16" :y-gap="16" cols="2 s:2 m:3 l:4" responsive="screen" item-responsive>
          <NGi v-for="item in list" :key="item.id" span="1">
            <NCard :bordered="true" size="small" class="rounded-10px">
              <div class="h-140px w-full overflow-hidden rounded-6px bg-gray-100">
                <img :src="fileUrl(item.url)" :alt="item.originalName" class="h-full w-full object-cover">
              </div>
              <div class="mt-8px truncate text-13px font-500" :title="item.originalName">{{ item.originalName }}</div>
              <div class="mt-2px text-12px text-gray-400">
                {{ formatFileSize(item.size) }}<span v-if="item.width"> · {{ item.width }}×{{ item.height }}</span>
              </div>
              <div class="mt-2px text-12px text-gray-400">{{ formatDateTime(item.createdAt) }}</div>
              <div class="mt-8px flex gap-6px">
                <NButton size="tiny" quaternary type="primary" @click="copyUrl(item.url)">复制链接</NButton>
                <NButton size="tiny" quaternary type="error" @click="remove(item)">删除</NButton>
              </div>
            </NCard>
          </NGi>
        </NGrid>
      </NSpin>

      <div class="mt-16px flex justify-center">
        <NPagination
          v-if="total > pageSize"
          :page="page"
          :page-size="pageSize"
          :item-count="total"
          @update:page="(next: number) => { page = next; load(); }"
        />
      </div>
    </NCard>
  </div>
</template>
