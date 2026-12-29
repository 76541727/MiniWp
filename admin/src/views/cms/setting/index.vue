<script setup lang="ts">
import { h, onMounted, reactive, ref } from 'vue';
import type { DataTableColumns, FormInst, FormRules } from 'naive-ui';
import { NButton, NPopconfirm, NSpace, NSwitch, NTag } from 'naive-ui';
import {
  fetchCreateMenu,
  fetchDeleteMenu,
  fetchMenuList,
  fetchSaveSettings,
  fetchSettings,
  fetchUpdateMenu
} from '@/service/api';

defineOptions({ name: 'CmsSetting' });

const activeTab = ref('site');

// ==================== 站点设置 ====================
const loading = ref(false);
const saving = ref(false);
const form = reactive({
  site_title: '',
  site_subtitle: '',
  site_description: '',
  site_keywords: '',
  site_footer: '',
  icp: '',
  comment_moderation: true,
  posts_per_page: 6
});

async function loadSettings() {
  loading.value = true;
  const { data, error } = await fetchSettings();
  loading.value = false;
  if (error) return;
  form.site_title = data.site_title || '';
  form.site_subtitle = data.site_subtitle || '';
  form.site_description = data.site_description || '';
  form.site_keywords = data.site_keywords || '';
  form.site_footer = data.site_footer || '';
  form.icp = data.icp || '';
  form.comment_moderation = data.comment_moderation !== '0';
  form.posts_per_page = Number(data.posts_per_page) || 6;
}

async function saveSettings() {
  saving.value = true;
  const { error } = await fetchSaveSettings({
    site_title: form.site_title,
    site_subtitle: form.site_subtitle,
    site_description: form.site_description,
    site_keywords: form.site_keywords,
    site_footer: form.site_footer,
    icp: form.icp,
    comment_moderation: form.comment_moderation ? '1' : '0',
    posts_per_page: String(form.posts_per_page || 6)
  });
  saving.value = false;
  if (error) return;
  window.$message?.success('站点设置已保存');
}

// ==================== 导航菜单 ====================
const menuLoading = ref(false);
const menus = ref<Api.Cms.Menu[]>([]);

async function loadMenus() {
  menuLoading.value = true;
  const { data, error } = await fetchMenuList();
  menuLoading.value = false;
  if (error) return;
  menus.value = data;
}

const menuColumns: DataTableColumns<Api.Cms.Menu> = [
  { title: 'ID', key: 'id', width: 64 },
  { title: '名称', key: 'title', minWidth: 120 },
  { title: '链接', key: 'url', minWidth: 200, ellipsis: { tooltip: true } },
  { title: '打开方式', key: 'target', width: 100 },
  { title: '排序', key: 'sort', width: 80 },
  {
    title: '状态',
    key: 'status',
    width: 90,
    render: row =>
      h(
        NTag,
        { type: row.status === 1 ? 'success' : 'default', size: 'small', bordered: false },
        { default: () => (row.status === 1 ? '显示' : '隐藏') }
      )
  },
  {
    title: '操作',
    key: 'operate',
    width: 150,
    render: row =>
      h(NSpace, { size: 4, wrap: false }, () => [
        h(NButton, { size: 'small', quaternary: true, type: 'primary', onClick: () => openMenuEdit(row) }, () => '编辑'),
        h(
          NPopconfirm,
          { onPositiveClick: () => removeMenu(row.id) },
          {
            trigger: () => h(NButton, { size: 'small', quaternary: true, type: 'error' }, () => '删除'),
            default: () => '确定删除该菜单？'
          }
        )
      ])
  }
];

const showMenuModal = ref(false);
const menuSaving = ref(false);
const menuFormRef = ref<FormInst | null>(null);
const menuForm = reactive({
  id: null as number | null,
  title: '',
  url: '',
  target: '_self',
  sort: 0,
  status: 1
});
const menuRules: FormRules = {
  title: [{ required: true, message: '请输入菜单名称', trigger: ['blur', 'input'] }],
  url: [{ required: true, message: '请输入跳转地址', trigger: ['blur', 'input'] }]
};

function openMenuCreate() {
  menuForm.id = null;
  menuForm.title = '';
  menuForm.url = '';
  menuForm.target = '_self';
  menuForm.sort = menus.value.length + 1;
  menuForm.status = 1;
  showMenuModal.value = true;
}

function openMenuEdit(row: Api.Cms.Menu) {
  menuForm.id = row.id;
  menuForm.title = row.title;
  menuForm.url = row.url;
  menuForm.target = row.target || '_self';
  menuForm.sort = row.sort ?? 0;
  menuForm.status = row.status ?? 1;
  showMenuModal.value = true;
}

async function saveMenu() {
  try {
    await menuFormRef.value?.validate();
  } catch {
    return;
  }
  menuSaving.value = true;
  const payload = {
    title: menuForm.title,
    url: menuForm.url,
    target: menuForm.target,
    sort: menuForm.sort,
    status: menuForm.status
  };
  const { error } = menuForm.id
    ? await fetchUpdateMenu(menuForm.id, payload)
    : await fetchCreateMenu(payload);
  menuSaving.value = false;
  if (error) return;
  window.$message?.success('保存成功');
  showMenuModal.value = false;
  loadMenus();
}

async function removeMenu(id: number) {
  const { error } = await fetchDeleteMenu(id);
  if (error) return;
  window.$message?.success('已删除');
  loadMenus();
}

onMounted(() => {
  loadSettings();
  loadMenus();
});
</script>

<template>
  <div class="h-full">
    <NCard :bordered="false" class="sm:card-wrapper" title="站点设置">
      <NTabs v-model:value="activeTab" type="line">
        <NTabPane name="site" tab="站点设置">
          <NForm :model="form" label-placement="left" :label-width="110" class="max-w-720px pt-8px">
            <NFormItem label="站点标题">
              <NInput v-model:value="form.site_title" maxlength="60" placeholder="显示在浏览器标题和页头" />
            </NFormItem>
            <NFormItem label="副标题">
              <NInput v-model:value="form.site_subtitle" maxlength="100" placeholder="首页大图下方的一句话" />
            </NFormItem>
            <NFormItem label="站点描述">
              <NInput v-model:value="form.site_description" type="textarea" :rows="2" placeholder="用于 SEO description" />
            </NFormItem>
            <NFormItem label="关键词">
              <NInput v-model:value="form.site_keywords" placeholder="用英文逗号分隔，例如 SpringBoot,MySQL" />
            </NFormItem>
            <NFormItem label="页脚文案">
              <NInput v-model:value="form.site_footer" placeholder="例如：© 2026 MiniWp" />
            </NFormItem>
            <NFormItem label="备案号">
              <NInput v-model:value="form.icp" placeholder="留空则页脚不显示，例如：鄂ICP备XXXXXXXX号" />
            </NFormItem>
            <NFormItem label="评论先审后发">
              <NSwitch v-model:value="form.comment_moderation">
                <template #checked>开启</template>
                <template #unchecked>关闭</template>
              </NSwitch>
            </NFormItem>
            <NFormItem label="每页文章数">
              <NInputNumber v-model:value="form.posts_per_page" :min="1" :max="50" />
            </NFormItem>
            <NFormItem label=" ">
              <NButton type="primary" :loading="saving" @click="saveSettings">保存设置</NButton>
            </NFormItem>
          </NForm>
        </NTabPane>

        <NTabPane name="menu" tab="导航菜单">
          <div class="mb-12px flex justify-end">
            <NButton type="primary" @click="openMenuCreate">新建菜单</NButton>
          </div>
          <NDataTable
            :columns="menuColumns"
            :data="menus"
            :loading="menuLoading"
            :row-key="row => row.id"
            :scroll-x="820"
          />
        </NTabPane>
      </NTabs>
    </NCard>

    <NModal v-model:show="showMenuModal" preset="card" :title="menuForm.id ? '编辑菜单' : '新建菜单'" class="w-480px max-w-92vw" :mask-closable="false">
      <NForm ref="menuFormRef" :model="menuForm" :rules="menuRules" label-placement="left" :label-width="76">
        <NFormItem label="名称" path="title">
          <NInput v-model:value="menuForm.title" maxlength="50" placeholder="例如：技术笔记" />
        </NFormItem>
        <NFormItem label="链接" path="url">
          <NInput v-model:value="menuForm.url" placeholder="例如 index.html 或 index.html?category=tech" />
        </NFormItem>
        <NFormItem label="打开方式" path="target">
          <NSelect
            v-model:value="menuForm.target"
            :options="[
              { label: '当前窗口', value: '_self' },
              { label: '新窗口', value: '_blank' }
            ]"
          />
        </NFormItem>
        <NFormItem label="排序" path="sort">
          <NInputNumber v-model:value="menuForm.sort" :min="0" class="w-full" />
        </NFormItem>
        <NFormItem label="状态" path="status">
          <NSwitch v-model:value="menuForm.status" :checked-value="1" :unchecked-value="0">
            <template #checked>显示</template>
            <template #unchecked>隐藏</template>
          </NSwitch>
        </NFormItem>
      </NForm>
      <template #footer>
        <div class="flex justify-end gap-12px">
          <NButton @click="showMenuModal = false">取消</NButton>
          <NButton type="primary" :loading="menuSaving" @click="saveMenu">保存</NButton>
        </div>
      </template>
    </NModal>
  </div>
</template>
