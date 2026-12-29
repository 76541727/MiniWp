<script setup lang="ts">
import { h, onMounted, reactive, ref } from 'vue';
import type { DataTableColumns, FormInst, FormRules } from 'naive-ui';
import { NButton, NPopconfirm, NSpace } from 'naive-ui';
import { fetchCreateTag, fetchDeleteTag, fetchTagList, fetchUpdateTag } from '@/service/api';

defineOptions({ name: 'CmsTag' });

const loading = ref(false);
const list = ref<Api.Cms.Category[]>([]);

async function load() {
  loading.value = true;
  const { data, error } = await fetchTagList();
  loading.value = false;
  if (error) return;
  list.value = data;
}

const columns: DataTableColumns<Api.Cms.Category> = [
  { title: 'ID', key: 'id', width: 70 },
  { title: '标签名', key: 'name', minWidth: 140 },
  { title: '别名', key: 'slug', minWidth: 140 },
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
            default: () => '确定删除该标签？'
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
  slug: ''
});
const rules: FormRules = {
  name: [{ required: true, message: '请输入标签名', trigger: ['blur', 'input'] }]
};

function openCreate() {
  form.id = null;
  form.name = '';
  form.slug = '';
  showModal.value = true;
}

function openEdit(row: Api.Cms.Category) {
  form.id = row.id;
  form.name = row.name;
  form.slug = row.slug;
  showModal.value = true;
}

async function save() {
  try {
    await formRef.value?.validate();
  } catch {
    return;
  }
  saving.value = true;
  const payload = { name: form.name, slug: form.slug || undefined };
  const { error } = form.id ? await fetchUpdateTag(form.id, payload) : await fetchCreateTag(payload);
  saving.value = false;
  if (error) return;
  window.$message?.success('保存成功');
  showModal.value = false;
  load();
}

async function remove(id: number) {
  const { error } = await fetchDeleteTag(id);
  if (error) return;
  window.$message?.success('已删除');
  load();
}

onMounted(load);
</script>

<template>
  <div class="h-full">
    <NCard :bordered="false" class="sm:card-wrapper" title="标签管理">
      <template #header-extra>
        <NButton type="primary" @click="openCreate">新建标签</NButton>
      </template>

      <NDataTable :columns="columns" :data="list" :loading="loading" :row-key="row => row.id" :scroll-x="640" />
    </NCard>

    <NModal v-model:show="showModal" preset="card" :title="form.id ? '编辑标签' : '新建标签'" class="w-440px max-w-92vw" :mask-closable="false">
      <NForm ref="formRef" :model="form" :rules="rules" label-placement="left" :label-width="64">
        <NFormItem label="标签名" path="name">
          <NInput v-model:value="form.name" maxlength="50" placeholder="例如：SpringBoot" />
        </NFormItem>
        <NFormItem label="别名" path="slug">
          <NInput v-model:value="form.slug" placeholder="URL 别名，留空自动生成" />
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
