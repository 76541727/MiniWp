declare namespace Api {
  /** MiniWp 内容管理相关接口类型 */
  namespace Cms {
    interface Page<T> {
      records: T[];
      total: number;
      size: number;
      current: number;
      pages?: number;
    }

    interface Tag {
      id: number;
      name: string;
      slug: string;
    }

    interface Category {
      id: number;
      name: string;
      slug: string;
      description: string;
      parentId: number;
      sort: number;
      postCount?: number;
    }

    interface Post {
      id: number;
      title: string;
      slug: string;
      summary: string;
      content: string;
      cover: string;
      categoryId: number;
      categoryName?: string;
      categorySlug?: string;
      authorId: number;
      authorName?: string;
      status: string;
      isTop: number;
      viewCount: number;
      commentCount: number;
      publishedAt: string | null;
      createdAt: string;
      updatedAt: string;
      tags: Tag[];
    }

    interface PostSave {
      title: string;
      slug?: string;
      summary?: string;
      content?: string;
      cover?: string;
      categoryId?: number;
      tagIds?: number[];
      status?: string;
      isTop?: number;
    }

    interface PostQuery {
      page?: number;
      size?: number;
      keyword?: string;
      status?: string;
      categoryId?: number;
    }

    interface Comment {
      id: number;
      postId: number;
      parentId: number;
      author: string;
      email: string;
      content: string;
      status: string;
      postTitle?: string;
      createdAt: string;
      children?: Comment[];
    }

    interface CommentQuery {
      page?: number;
      size?: number;
      status?: string;
      keyword?: string;
    }

    interface Media {
      id: number;
      fileName: string;
      originalName: string;
      url: string;
      mime: string;
      size: number;
      width: number;
      height: number;
      uploadedBy: number;
      createdAt: string;
    }

    interface User {
      id: number;
      username: string;
      nickname: string;
      email: string;
      avatar: string;
      role: string;
      status: number;
      lastLoginAt: string | null;
      createdAt: string;
      updatedAt: string;
    }

    interface UserSave {
      username: string;
      password?: string;
      nickname?: string;
      email?: string;
      role?: string;
      status?: number;
    }

    interface Menu {
      id: number;
      title: string;
      url: string;
      target: string;
      sort: number;
      status: number;
      createdAt?: string;
    }

    interface MenuSave {
      title: string;
      url: string;
      target?: string;
      sort?: number;
      status?: number;
    }

    interface Stats {
      postCount: number;
      publishedCount: number;
      draftCount: number;
      commentCount: number;
      pendingCommentCount: number;
      mediaCount: number;
      userCount: number;
      totalViews: number;
      recentPosts: Post[];
      recentComments: Comment[];
    }
  }
}
