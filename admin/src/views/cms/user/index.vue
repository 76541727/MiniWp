<script setup lang="ts">
import { computed, h, onMounted, reactive, ref } from 'vue';
import type { DataTableColumns, FormInst, FormRules } from 'naive-ui';
import { NButton, NPopconfirm, NSpace, NTag } from 'naive-ui';
import { fetchCreateUser, fetchDeleteUser, fetchUpdateUser, fetchUserList } from '@/service/api';
import { formatDateTime, roleRecord } from '@/utils/cms';

defineOptions({ name: 'CmsUser' });

const loading = ref(false);
const list = ref<Api.Cms.User[]>([]);
const total = ref(0);
const query = reactive({ page: 1, size: 10, keyword: '' });

const roleOptions = [
  { label: '管理员', value: 'ADMIN' },
  { label: '编辑', value: 'EDITOR' },
  { label: '作者', value: 'AUTHOR' }
];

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
  const { data, error } = await fetchUserList({ page: query.page, size: query.size, keyword: query.keyword || undefined });
  loading.value = false;
  if (error) return;
  list.value = data.records;
  total.value = data.total;
}

function search() {
  query.page = 1;
  load();
}

const columns: DataTableColumns<Api.Cms.User> = [
  { title: 'ID', key: 'id', width: 64 },
  { title: '登录名', key: 'username', minWidth: 110 },
  { title: '昵称', key: 'nickname', minWidth: 110 },
  { title: '邮箱', key: 'email', minWidth: 180, ellipsis: { tooltip: true } },
  {
    title: '角色',
    key: 'role',
    width: 100,
    render(row) {
      const record = roleRecord[row.role] || { label: row.role, type: 'default' as const };
      return h(NTag, { type: record.type, size: 'small', bordered: false }, { default: () => record.label });
    }
  },
  {
    title: '状态',
    key: 'status',
    width: 84,
    render: row =>
      h(
        NTag,
        { type: row.status === 1 ? 'success' : 'default', size: 'small', bordered: false },
        { default: () => (row.status === 1 ? '启用' : '禁用') }
      )
  },
  { title: '最后登录', key: 'lastLoginAt', width: 150, render: row => formatDateTime(row.lastLoginAt) },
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
            default: () => '确定删除该用户？'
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
  username: '',
  password: '',
  nickname: '',
  email: '',
  role: 'AUTHOR',
  status: 1
});

const rules = computed<FormRules>(() => ({
  username: [{ required: true, message: '请输入登录名', trigger: ['blur', 'input'] }],
  password: [
    {
      required: form.id === null,
      message: '请输入初始密码',
      trigger: ['blur', 'input']
    },
    {
      validator: (_rule, value: string) => {
        if (!value) return true;
        return value.length >= 6;
      },
      message: '密码至少 6 位',
      trigger: ['blur', 'input']
    }
  ]
}));

function openCreate() {
  form.id = null;
  form.username = '';
  form.password = '';
  form.nickname = '';
  form.email = '';
  form.role = 'AUTHOR';
  form.status = 1;
  showModal.value = true;
}

function openEdit(row: Api.Cms.User) {
  form.id = row.id;
  form.username = row.username;
  form.password = '';
  form.nickname = row.nickname;
  form.email = row.email;
  form.role = row.role;
  form.status = row.status;
  showModal.value = true;
}

async function save() {
  try {
    await formRef.value?.validate();
  } catch {
    return;
  }
  saving.value = true;
  const payload: Api.Cms.UserSave = {
    username: form.username,
    password: form.password || undefined,
    nickname: form.nickname,
    email: form.email,
    role: form.role,
    status: form.status
  };
  const { error } = form.id ? await fetchUpdateUser(form.id, payload) : await fetchCreateUser(payload);
  saving.value = false;
  if (error) return;
  window.$message?.success('保存成功');
  showModal.value = false;
  load();
}

async function remove(id: number) {
  const { error } = await fetchDeleteUser(id);
  if (error) return;
  window.$message?.success('已删除');
  load();
}

onMounted(load);
</script>

<template>
  <div class="h-full">
    <NCard :bordered="false" class="sm:card-wrapper" title="用户管理">
      <template #header-extra>
        <NButton type="primary" @click="openCreate">新建用户</NButton>
      </template>

      <div class="mb-12px flex flex-wrap items-center gap-8px">
        <NInput v-model:value="query.keyword" placeholder="搜索登录名或昵称" clearable style="width: 220px" @keyup.enter="search" />
        <NButton @click="search">查询</NButton>
      </div>

      <NDataTable
        remote
        :columns="columns"
        :data="list"
        :loading="loading"
        :pagination="pagination"
        :row-key="row => row.id"
        :scroll-x="920"
      />
    </NCard>

    <NModal v-model:show="showModal" preset="card" :title="form.id ? '编辑用户' : '新建用户'" class="w-480px max-w-92vw" :mask-closable="false">
      <NForm ref="formRef" :model="form" :rules="rules" label-placement="left" :label-width="76">
        <NFormItem label="登录名" path="username">
          <NInput v-model:value="form.username" :disabled="form.id !== null" placeholder="3~50 个字符" />
        </NFormItem>
        <NFormItem label="密码" path="password">
          <NInput
            v-model:value="form.password"
            type="password"
            show-password-on="click"
            :placeholder="form.id ? '留空表示不修改密码' : '至少 6 位'"
          />
        </NFormItem>
        <NFormItem label="昵称" path="nickname">
          <NInput v-model:value="form.nickname" placeholder="展示在文章署名处" />
        </NFormItem>
        <NFormItem label="邮箱" path="email">
          <NInput v-model:value="form.email" placeholder="选填" />
        </NFormItem>
        <NFormItem label="角色" path="role">
          <NSelect v-model:value="form.role" :options="roleOptions" />
        </NFormItem>
        <NFormItem label="状态" path="status">
          <NSwitch v-model:value="form.status" :checked-value="1" :unchecked-value="0">
            <template #checked>启用</template>
            <template #unchecked>禁用</template>
          </NSwitch>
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
