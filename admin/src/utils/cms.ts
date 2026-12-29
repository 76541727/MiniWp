export function formatDateTime(value?: string | null) {
  if (!value) {
    return '-';
  }
  return String(value).slice(0, 16);
}

export function formatFileSize(bytes?: number) {
  if (!bytes) {
    return '0 B';
  }
  if (bytes < 1024) {
    return `${bytes} B`;
  }
  if (bytes < 1024 * 1024) {
    return `${(bytes / 1024).toFixed(1)} KB`;
  }
  return `${(bytes / 1024 / 1024).toFixed(2)} MB`;
}

export const postStatusRecord: Record<string, { label: string; type: 'default' | 'success' | 'warning' | 'error' | 'info' }> = {
  draft: { label: '草稿', type: 'warning' },
  publish: { label: '已发布', type: 'success' }
};

export const commentStatusRecord: Record<string, { label: string; type: 'default' | 'success' | 'warning' | 'error' | 'info' }> = {
  pending: { label: '待审核', type: 'warning' },
  approved: { label: '已通过', type: 'success' },
  rejected: { label: '已拒绝', type: 'error' }
};

export const roleRecord: Record<string, { label: string; type: 'default' | 'success' | 'warning' | 'error' | 'info' }> = {
  ADMIN: { label: '管理员', type: 'error' },
  EDITOR: { label: '编辑', type: 'info' },
  AUTHOR: { label: '作者', type: 'default' }
};
