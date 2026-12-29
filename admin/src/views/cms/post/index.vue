<script setup lang="ts">
import { computed, h, onMounted, reactive, ref } from 'vue';
import type { DataTableColumns, FormInst, FormRules } from 'naive-ui';
import { NButton, NPopconfirm, NSpace, NTag } from 'naive-ui';
import {
  fetchCategoryList,
  fetchCreatePost,
  fetchDeletePost,
  fetchPostDetail,
  fetchPostList,
  fetchTagList,
  fetchUpdatePost,
  fetchUpdatePostStatus
} from '@/service/api';
import { formatDateTime, postStatusRecord } from '@/utils/cms';

defineOptions({ name: 'CmsPost' });

const loading = ref(false);
const list = ref<Api.Cms.Post[]>([]);
const total = ref(0);
const query = reactive({
  page: 1,
  size: 10,
  keyword: '',
  status: null as string | null,
  categoryId: null as number | null
});
const categories = ref<Api.Cms.Category[]>([]);
const tags = ref<Api.Cms.Category[]>([]);

const statusOptions = [
  { label: '草稿', value: 'draft' },
  { label: '已发布', value: 'publish' }
];
const categoryOptions = computed(() => categories.value.map(item => ({ label: item.name, value: item.id })));
const tagOptions = computed(() => tags.value.map(item => ({ label: item.name, value: item.id })));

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
  const { data, error } = await fetchPostList({
    page: query.page,
    size: query.size,
    keyword: query.keyword || undefined,
    status: query.status || undefined,
    categoryId: query.categoryId || undefined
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

function resetQuery() {
  query.keyword = '';
  query.status = null;
  query.categoryId = null;
  query.page = 1;
  load();
}

const columns: DataTableColumns<Api.Cms.Post> = [
  {
    title: '文章',
    key: 'title',
    minWidth: 240,
    render(row) {
      return h('div', { class: 'flex flex-col' }, [
        h('span', { class: 'text-14px font-500' }, row.title),
        h('span', { class: 'text-12px text-gray-400' }, `/${row.slug}`)
      ]);
    }
  },
  {
    title: '分类',
    key: 'categoryName',
    width: 110,
    render: row => row.categoryName || '-'
  },
  {
    title: '状态',
    key: 'status',
    width: 90,
    render(row) {
      const record = postStatusRecord[row.status] || { label: row.status, type: 'default' as const };
      return h(NTag, { type: record.type, size: 'small', bordered: false }, { default: () => record.label });
    }
  },
  { title: '浏览', key: 'viewCount', width: 76 },
  { title: '评论', key: 'commentCount', width: 76 },
  {
    title: '发布时间',
    key: 'publishedAt',
    width: 150,
    render: row => formatDateTime(row.publishedAt || row.createdAt)
  },
  {
    title: '操作',
    key: 'operate',
    width: 200,
    fixed: 'right',
    render: row =>
      h(NSpace, { size: 4, wrap: false }, () => [
        h(NButton, { size: 'small', quaternary: true, type: 'primary', onClick: () => openEdit(row.id) }, () => '编辑'),
        h(
          NButton,
          { size: 'small', quaternary: true, onClick: () => toggleStatus(row) },
          () => (row.status === 'publish' ? '转草稿' : '发布')
        ),
        h(
          NPopconfirm,
          { onPositiveClick: () => remove(row.id) },
          {
            trigger: () =>
              h(NButton, { size: 'small', quaternary: true, type: 'error' }, () => '删除'),
            default: () => '确定删除这篇文章？它的评论也会一并删除。'
          }
        )
      ])
  }
];

async function toggleStatus(row: Api.Cms.Post) {
  const target = row.status === 'publish' ? 'draft' : 'publish';
  const { error } = await fetchUpdatePostStatus(row.id, target);
  if (error) return;
  window.$message?.success(target === 'publish' ? '已发布' : '已转为草稿');
  load();
}

async function remove(id: number) {
  const { error } = await fetchDeletePost(id);
  if (error) return;
  window.$message?.success('已删除');
  load();
}

// ==================== 编辑弹窗 ====================
const showModal = ref(false);
const saving = ref(false);
const formRef = ref<FormInst | null>(null);
const form = reactive({
  id: null as number | null,
  title: '',
  slug: '',
  summary: '',
  content: '',
  cover: '',
  categoryId: null as number | null,
  tagIds: [] as number[],
  status: 'draft',
  isTop: false
});
const rules: FormRules = {
  title: [{ required: true, message: '请输入标题', trigger: ['blur', 'input'] }]
};

function resetForm() {
  form.id = null;
  form.title = '';
  form.slug = '';
  form.summary = '';
  form.content = '';
  form.cover = '';
  form.categoryId = null;
  form.tagIds = [];
  form.status = 'draft';
  form.isTop = false;
}

function openCreate() {
  resetForm();
  showModal.value = true;
}

async function openEdit(id: number) {
  const { data, error } = await fetchPostDetail(id);
  if (error) return;
  form.id = data.id;
  form.title = data.title;
  form.slug = data.slug;
  form.summary = data.summary || '';
  form.content = data.content || '';
  form.cover = data.cover || '';
  form.categoryId = data.categoryId || null;
  form.tagIds = (data.tags || []).map(tag => tag.id);
  form.status = data.status;
  form.isTop = data.isTop === 1;
  showModal.value = true;
}

async function save() {
  try {
    await formRef.value?.validate();
  } catch {
    return;
  }
  saving.value = true;
  const payload: Api.Cms.PostSave = {
    title: form.title,
    slug: form.slug || undefined,
    summary: form.summary,
    content: form.content,
    cover: form.cover,
    categoryId: form.categoryId ?? 0,
    tagIds: form.tagIds,
    status: form.status,
    isTop: form.isTop ? 1 : 0
  };
  const { error } = form.id ? await fetchUpdatePost(form.id, payload) : await fetchCreatePost(payload);
  saving.value = false;
  if (error) return;
  window.$message?.success('保存成功');
  showModal.value = false;
  load();
}

onMounted(async () => {
  load();
  const [categoryRes, tagRes] = await Promise.all([fetchCategoryList(), fetchTagList()]);
  if (!categoryRes.error) categories.value = categoryRes.data;
  if (!tagRes.error) tags.value = tagRes.data;
});
</script>

<template>
  <div class="h-full">
    <NCard :bordered="false" class="sm:card-wrapper" title="文章管理">
      <template #header-extra>
        <NButton type="primary" @click="openCreate">新建文章</NButton>
      </template>

      <div class="mb-12px flex flex-wrap items-center gap-8px">
        <NInput v-model:value="query.keyword" placeholder="搜索标题或摘要" clearable style="width: 220px" @keyup.enter="search" />
        <NSelect v-model:value="query.status" :options="statusOptions" placeholder="状态" clearable style="width: 130px" />
        <NSelect v-model:value="query.categoryId" :options="categoryOptions" placeholder="分类" clearable style="width: 140px" />
        <NButton @click="search">查询</NButton>
        <NButton quaternary @click="resetQuery">重置</NButton>
      </div>

      <NDataTable
        remote
        :columns="columns"
        :data="list"
        :loading="loading"
        :pagination="pagination"
        :row-key="row => row.id"
        :scroll-x="980"
      />
    </NCard>

    <NModal
      v-model:show="showModal"
      preset="card"
      :title="form.id ? '编辑文章' : '新建文章'"
      class="w-820px max-w-92vw"
      :mask-closable="false"
    >
      <NForm ref="formRef" :model="form" :rules="rules" label-placement="left" :label-width="64">
        <NFormItem label="标题" path="title">
          <NInput v-model:value="form.title" maxlength="200" show-count placeholder="文章标题" />
        </NFormItem>
        <NFormItem label="别名" path="slug">
          <NInput v-model:value="form.slug" placeholder="URL 别名，留空自动生成；只能包含字母、数字、中划线" />
        </NFormItem>
        <NFormItem label="分类" path="categoryId">
          <NSelect v-model:value="form.categoryId" :options="categoryOptions" placeholder="选择分类" clearable />
        </NFormItem>
        <NFormItem label="标签" path="tagIds">
          <NSelect v-model:value="form.tagIds" :options="tagOptions" multiple placeholder="选择标签（可多选）" clearable />
        </NFormItem>
        <NFormItem label="摘要" path="summary">
          <NInput v-model:value="form.summary" type="textarea" :rows="2" placeholder="留空会自动截取正文前 120 字" />
        </NFormItem>
        <NFormItem label="封面" path="cover">
          <NInput v-model:value="form.cover" placeholder="封面图地址，可在媒体库上传后复制链接" />
        </NFormItem>
        <NFormItem label="正文" path="content">
          <NInput
            v-model:value="form.content"
            type="textarea"
            :rows="11"
            placeholder="支持 HTML 片段，例如段落、标题、列表、代码块"
          />
        </NFormItem>
        <NFormItem label="状态">
          <NRadioGroup v-model:value="form.status">
            <NRadioButton value="draft">草稿</NRadioButton>
            <NRadioButton value="publish">发布</NRadioButton>
          </NRadioGroup>
        </NFormItem>
        <NFormItem label="置顶">
          <NSwitch v-model:value="form.isTop" />
        </NFormItem>
      </NForm>

      <template #footer>
        <div class="flex justify-end gap-12px">
          <NButton @click="showModal = false">取消</NButton>
          <NButton type="primary" :loading="saving" @click="save">保存</NButton>
        </div>
      </template>
    </NModal>
  </div>
</template>
