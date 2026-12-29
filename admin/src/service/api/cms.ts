import { request } from '../request';

// ==================== 概览 ====================
export function fetchDashboardStats() {
  return request<Api.Cms.Stats>({ url: '/admin/dashboard/stats', method: 'get' });
}

// ==================== 文章 ====================
export function fetchPostList(params: Api.Cms.PostQuery) {
  return request<Api.Cms.Page<Api.Cms.Post>>({ url: '/admin/posts', method: 'get', params });
}

export function fetchPostDetail(id: number) {
  return request<Api.Cms.Post>({ url: `/admin/posts/${id}`, method: 'get' });
}

export function fetchCreatePost(data: Api.Cms.PostSave) {
  return request<number>({ url: '/admin/posts', method: 'post', data });
}

export function fetchUpdatePost(id: number, data: Api.Cms.PostSave) {
  return request<number>({ url: `/admin/posts/${id}`, method: 'put', data });
}

export function fetchUpdatePostStatus(id: number, status: string) {
  return request<null>({ url: `/admin/posts/${id}/status`, method: 'put', data: { status } });
}

export function fetchDeletePost(id: number) {
  return request<null>({ url: `/admin/posts/${id}`, method: 'delete' });
}

// ==================== 分类 ====================
export function fetchCategoryList() {
  return request<Api.Cms.Category[]>({ url: '/admin/categories', method: 'get' });
}

export function fetchCreateCategory(data: Partial<Api.Cms.Category>) {
  return request<number>({ url: '/admin/categories', method: 'post', data });
}

export function fetchUpdateCategory(id: number, data: Partial<Api.Cms.Category>) {
  return request<null>({ url: `/admin/categories/${id}`, method: 'put', data });
}

export function fetchDeleteCategory(id: number) {
  return request<null>({ url: `/admin/categories/${id}`, method: 'delete' });
}

// ==================== 标签 ====================
export function fetchTagList() {
  return request<Api.Cms.Category[]>({ url: '/admin/tags', method: 'get' });
}

export function fetchCreateTag(data: Partial<Api.Cms.Tag>) {
  return request<number>({ url: '/admin/tags', method: 'post', data });
}

export function fetchUpdateTag(id: number, data: Partial<Api.Cms.Tag>) {
  return request<null>({ url: `/admin/tags/${id}`, method: 'put', data });
}

export function fetchDeleteTag(id: number) {
  return request<null>({ url: `/admin/tags/${id}`, method: 'delete' });
}

// ==================== 评论 ====================
export function fetchCommentList(params: Api.Cms.CommentQuery) {
  return request<Api.Cms.Page<Api.Cms.Comment>>({ url: '/admin/comments', method: 'get', params });
}

export function fetchAuditComment(id: number, status: string) {
  return request<null>({ url: `/admin/comments/${id}/status`, method: 'put', data: { status } });
}

export function fetchDeleteComment(id: number) {
  return request<null>({ url: `/admin/comments/${id}`, method: 'delete' });
}

// ==================== 媒体 ====================
export function fetchMediaList(params: { page?: number; size?: number }) {
  return request<Api.Cms.Page<Api.Cms.Media>>({ url: '/admin/media', method: 'get', params });
}

export function fetchUploadMedia(file: File) {
  const formData = new FormData();
  formData.append('file', file);

  return request<Api.Cms.Media>({
    url: '/admin/media/upload',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  });
}

export function fetchDeleteMedia(id: number) {
  return request<null>({ url: `/admin/media/${id}`, method: 'delete' });
}

// ==================== 用户 ====================
export function fetchUserList(params: { page?: number; size?: number; keyword?: string }) {
  return request<Api.Cms.Page<Api.Cms.User>>({ url: '/admin/users', method: 'get', params });
}

export function fetchCreateUser(data: Api.Cms.UserSave) {
  return request<number>({ url: '/admin/users', method: 'post', data });
}

export function fetchUpdateUser(id: number, data: Api.Cms.UserSave) {
  return request<null>({ url: `/admin/users/${id}`, method: 'put', data });
}

export function fetchDeleteUser(id: number) {
  return request<null>({ url: `/admin/users/${id}`, method: 'delete' });
}

// ==================== 站点设置 ====================
export function fetchSettings() {
  return request<Record<string, string>>({ url: '/admin/settings', method: 'get' });
}

export function fetchSaveSettings(data: Record<string, string>) {
  return request<Record<string, string>>({ url: '/admin/settings', method: 'put', data });
}

// ==================== 导航菜单 ====================
export function fetchMenuList() {
  return request<Api.Cms.Menu[]>({ url: '/admin/menus', method: 'get' });
}

export function fetchCreateMenu(data: Api.Cms.MenuSave) {
  return request<number>({ url: '/admin/menus', method: 'post', data });
}

export function fetchUpdateMenu(id: number, data: Api.Cms.MenuSave) {
  return request<null>({ url: `/admin/menus/${id}`, method: 'put', data });
}

export function fetchDeleteMenu(id: number) {
  return request<null>({ url: `/admin/menus/${id}`, method: 'delete' });
}
