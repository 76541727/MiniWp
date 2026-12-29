<script setup lang="ts">
import { h, onMounted, reactive, ref } from 'vue';
import type { DataTableColumns, FormInst, FormRules } from 'naive-ui';
import { NButton, NPopconfirm, NSpace } from 'naive-ui';
import { fetchCategoryList, fetchCreateCategory, fetchDeleteCategory, fetchUpdateCategory } from '@/service/api';

defineOptions({ name: 'CmsCategory' });

const loading = ref(false);
const list = ref<Api.Cms.Category[]>([]);

async function load() {
  loading.value = true;
  const { data, error } = await fetchCategoryList();
  loading.value = false;
  if (error) return;
  list.value = data;
}

const columns: DataTableColumns<Api.Cms.Category> = [
  { title: 'ID', key: 'id', width: 70 },
  { title: '分类名', key: 'name', minWidth: 130 },
  { title: '别名', key: 'slug', minWidth: 130 },
  { title: '描述', key: 'description', minWidth: 200, ellipsis: { tooltip: true } },
  { title: '排序', key: 'sort', width: 80 },
  { title: '已发布文章', key: 'postCount', width: 110 },
  {
    title: '操作',
    key: 'operate',
    width: 150,
    render: row =>
      h(NSpace, { size: 4, wrap: false }, () => [
        h(NButton, { size: 'small', quaternary: true, type: 'primary', onClick: () => openEdit(row) }, () => '编辑'),
        h(
          NPopconfirm,
          { onPositiveClick: () => remove(row.id) },
          {
            trigger: () => h(NButton, { size: 'small', quaternary: true, type: 'error' }, () => '删除'),
            default: () => '确定删除该分类？'
          }
        )
      ])
  }
];

const showModal = ref(false);
const saving = ref(false);
const formRef = ref<FormInst | null>(null);
const form = reactive({
  id: null as number | null,
  name: '',
  slug: '',
  description: '',
  sort: 0
});
const rules: FormRules = {
  name: [{ required: true, message: '请输入分类名', trigger: ['blur', 'input'] }]
};

function openCreate() {
  form.id = null;
  form.name = '';
  form.slug = '';
  form.description = '';
  form.sort = 0;
  showModal.value = true;
}

function openEdit(row: Api.Cms.Category) {
  form.id = row.id;
  form.name = row.name;
  form.slug = row.slug;
  form.description = row.description || '';
  form.sort = row.sort ?? 0;
  showModal.value = true;
}

async function save() {
  try {
    await formRef.value?.validate();
  } catch {
    return;
  }
  saving.value = true;
  const payload = {
    name: form.name,
    slug: form.slug || undefined,
    description: form.description,
    sort: form.sort
  };
  const { error } = form.id
    ? await fetchUpdateCategory(form.id, payload)
    : await fetchCreateCategory(payload);
  saving.value = false;
  if (error) return;
  window.$message?.success('保存成功');
  showModal.value = false;
  load();
}

async function remove(id: number) {
  const { error } = await fetchDeleteCategory(id);
  if (error) return;
  window.$message?.success('已删除');
  load();
}

onMounted(load);
</script>

<template>
  <div class="h-full">
    <NCard :bordered="false" class="sm:card-wrapper" title="分类管理">
      <template #header-extra>
        <NButton type="primary" @click="openCreate">新建分类</NButton>
      </template>

      <NDataTable :columns="columns" :data="list" :loading="loading" :row-key="row => row.id" :scroll-x="760" />
    </NCard>

    <NModal v-model:show="showModal" preset="card" :title="form.id ? '编辑分类' : '新建分类'" class="w-520px max-w-92vw" :mask-closable="false">
      <NForm ref="formRef" :model="form" :rules="rules" label-placement="left" :label-width="64">
        <NFormItem label="分类名" path="name">
          <NInput v-model:value="form.name" maxlength="50" placeholder="例如：技术笔记" />
        </NFormItem>
        <NFormItem label="别名" path="slug">
          <NInput v-model:value="form.slug" placeholder="URL 别名，留空自动生成" />
        </NFormItem>
        <NFormItem label="描述" path="description">
          <NInput v-model:value="form.description" type="textarea" :rows="2" placeholder="分类简介，选填" />
        </NFormItem>
        <NFormItem label="排序" path="sort">
          <NInputNumber v-model:value="form.sort" :min="0" class="w-full" />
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
