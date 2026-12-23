export type CategoryType = "EXAM" | "SEMINAR" | "HOLIDAY" | "NOTICE" | "URGENT" | "GENERAL" | "NEWS";
export type PriorityType = "HIGH" | "MEDIUM" | "LOW" | "NORMAL";

export interface CommentReply {
  id: string;
  userId: string;
  userName: string;
  text: string;
  timestamp: number;
}

export interface Comment {
  id: string;
  userId: string;
  userName: string;
  text: string;
  timestamp: number;
  likes?: Record<string, boolean>;
  replies?: Record<string, CommentReply>;
}

export interface RealtimeAlert {
  id: string;
  title: string;
  message: string;
  category: string;
  type: string;
  priority: string;
  timestamp: number;
  author: string;
  createdBy: string;
  createdByName: string;
  targetDepartment: string;
  targetAudience: string;
  attachmentUrl?: string;
  eventTime?: number;
  likes?: Record<string, boolean>;
  dislikes?: Record<string, boolean>;
  comments?: Record<string, Comment>;
}

export interface UserProfile {
  uid: string;
  email: string;
  name: string;
  role: "admin" | "student";
  department?: string;
  fcmToken?: string;
  isActive?: boolean;
}

export interface AppNotification {
  id: string;
  type: string;
  title: string;
  message: string;
  timestamp: number;
  isRead: boolean;
  relatedId: string;
  targetDepartment?: string;
}
