<script setup lang="ts">
import type { VNode } from 'vue';
import { computed, h, onMounted, reactive, ref } from 'vue';
import type { DataTableColumns } from 'naive-ui';
import { NButton, NPopconfirm, NSpace, NTag } from 'naive-ui';
import { fetchAuditComment, fetchCommentList, fetchDeleteComment } from '@/service/api';
import { commentStatusRecord, formatDateTime } from '@/utils/cms';

defineOptions({ name: 'CmsComment' });

const loading = ref(false);
const list = ref<Api.Cms.Comment[]>([]);
const total = ref(0);
const query = reactive({
  page: 1,
  size: 10,
  status: '',
  keyword: ''
});

const pagination = computed(() => ({
  page: query.page,
  pageSize: query.size,
  itemCount: total.value,
  showSizePicker: false,
  onChange: (page: number) => {
    query.page = page;
    load();
  }
}));

async function load() {
  loading.value = true;
  const { data, error } = await fetchCommentList({
    page: query.page,
    size: query.size,
    status: query.status || undefined,
    keyword: query.keyword || undefined
  });
  loading.value = false;
  if (error) return;
  list.value = data.records;
  total.value = data.total;
}

function search() {
  query.page = 1;
  load();
}

const columns: DataTableColumns<Api.Cms.Comment> = [
  {
    title: '评论者',
    key: 'author',
    width: 160,
    render(row) {
      return h('div', { class: 'flex flex-col' }, [
        h('span', { class: 'text-14px font-500' }, row.author),
        h('span', { class: 'text-12px text-gray-400' }, row.email || '-')
      ]);
    }
  },
  { title: '内容', key: 'content', minWidth: 240, ellipsis: { tooltip: true } },
  { title: '所属文章', key: 'postTitle', minWidth: 180, ellipsis: { tooltip: true } },
  {
    title: '状态',
    key: 'status',
    width: 90,
    render(row) {
      const record = commentStatusRecord[row.status] || { label: row.status, type: 'default' as const };
      return h(NTag, { type: record.type, size: 'small', bordered: false }, { default: () => record.label });
    }
  },
  { title: '时间', key: 'createdAt', width: 150, render: row => formatDateTime(row.createdAt) },
  {
    title: '操作',
    key: 'operate',
    width: 190,
    fixed: 'right',
    render(row) {
      const buttons: VNode[] = [];
      if (row.status !== 'approved') {
        buttons.push(
          h(NButton, { size: 'small', quaternary: true, type: 'success', onClick: () => audit(row.id, 'approved') }, () => '通过')
        );
      }
      if (row.status !== 'rejected') {
        buttons.push(
          h(NButton, { size: 'small', quaternary: true, type: 'warning', onClick: () => audit(row.id, 'rejected') }, () => '拒绝')
        );
      }
      buttons.push(
        h(
          NPopconfirm,
          { onPositiveClick: () => remove(row.id) },
          {
            trigger: () => h(NButton, { size: 'small', quaternary: true, type: 'error' }, () => '删除'),
            default: () => '确定删除这条评论？其下的回复也会被删除。'
          }
        )
      );
      return h(NSpace, { size: 4, wrap: false }, () => buttons);
    }
  }
];

async function audit(id: number, status: string) {
  const { error } = await fetchAuditComment(id, status);
  if (error) return;
  window.$message?.success(status === 'approved' ? '已通过' : '已拒绝');
  load();
}

async function remove(id: number) {
  const { error } = await fetchDeleteComment(id);
  if (error) return;
  window.$message?.success('已删除');
  load();
}

onMounted(load);
</script>

<template>
  <div class="h-full">
    <NCard :bordered="false" class="sm:card-wrapper" title="评论审核">
      <div class="mb-12px flex flex-wrap items-center gap-10px">
        <NRadioGroup v-model:value="query.status" @update:value="search">
          <NRadioButton value="">全部</NRadioButton>
          <NRadioButton value="pending">待审核</NRadioButton>
          <NRadioButton value="approved">已通过</NRadioButton>
          <NRadioButton value="rejected">已拒绝</NRadioButton>
        </NRadioGroup>
        <NInput v-model:value="query.keyword" placeholder="搜索昵称或内容" clearable style="width: 220px" @keyup.enter="search" />
        <NButton @click="search">查询</NButton>
      </div>

      <NDataTable
        remote
        :columns="columns"
        :data="list"
        :loading="loading"
        :pagination="pagination"
        :row-key="row => row.id"
        :scroll-x="1040"
      />
    </NCard>
  </div>
</template>
