import { useState, useEffect } from "react";
import { ref, push, set, onValue, remove } from "firebase/database";
import { database } from "@/lib/firebase";
import { RealtimeAlert } from "@/types";

export interface CreateNewsInput {
  title: string;
  message: string;
  createdBy: string;
  createdByName: string;
}

export function useNews() {
  const [newsList, setNewsList] = useState<RealtimeAlert[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const newsRef = ref(database, "news");
    const unsubscribe = onValue(
      newsRef,
      (snapshot) => {
        if (snapshot.exists()) {
          const data = snapshot.val();
          const list: RealtimeAlert[] = Object.keys(data).map((key) => ({
            ...data[key],
            id: key,
          }));
          setNewsList(list.sort((a, b) => b.timestamp - a.timestamp));
        } else {
          setNewsList([]);
        }
        setLoading(false);
      },
      (err) => {
        console.error("Firebase news error:", err);
        setError("Failed to load news feed.");
        setLoading(false);
      }
    );

    return () => unsubscribe();
  }, []);

  const createNewsPost = async (input: CreateNewsInput) => {
    setError(null);
    try {
      const newRef = push(ref(database, "news"));
      const newsId = newRef.key;
      if (!newsId) throw new Error("Could not generate news ID");

      const newsPayload: RealtimeAlert = {
        id: newsId,
        title: input.title.trim(),
        message: input.message.trim(),
        category: "NEWS",
        type: "NEWS",
        priority: "NORMAL",
        timestamp: Date.now(),
        author: "Admin",
        createdBy: input.createdBy,
        createdByName: input.createdByName,
        targetDepartment: "ALL",
        targetAudience: "ALL"
      };

      await set(newRef, newsPayload);
      return newsId;
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : "Failed to post news";
      setError(msg);
      throw err;
    }
  };

  const deleteNewsPost = async (id: string) => {
    setError(null);
    try {
      await remove(ref(database, `news/${id}`));
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : "Failed to delete news post";
      setError(msg);
      throw err;
    }
  };

  const deleteComment = async (newsId: string, commentId: string) => {
    setError(null);
    try {
      await remove(ref(database, `news/${newsId}/comments/${commentId}`));
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : "Failed to delete comment";
      setError(msg);
      throw err;
    }
  };

  const deleteReply = async (newsId: string, commentId: string, replyId: string) => {
    setError(null);
    try {
      await remove(ref(database, `news/${newsId}/comments/${commentId}/replies/${replyId}`));
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : "Failed to delete reply";
      setError(msg);
      throw err;
    }
  };

  return {
    newsList,
    loading,
    error,
    createNewsPost,
    deleteNewsPost,
    deleteComment,
    deleteReply,
  };
}
