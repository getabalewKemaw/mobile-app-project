import { useState, useEffect } from "react";
import { ref, push, set, onValue, remove } from "firebase/database";
import { database } from "@/lib/firebase";
import { RealtimeAlert } from "@/types";

export interface CreateAnnouncementInput {
  title: string;
  message: string;
  category: string;
  priority: string;
  targetDepartment: string;
  attachmentUrl?: string;
  eventTime?: number;
  createdBy: string;
  createdByName: string;
}

export function useAnnouncements() {
  const [announcements, setAnnouncements] = useState<RealtimeAlert[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const announcementsRef = ref(database, "announcements");
    const unsubscribe = onValue(
      announcementsRef,
      (snapshot) => {
        if (snapshot.exists()) {
          const data = snapshot.val();
          const list: RealtimeAlert[] = Object.keys(data).map((key) => ({
            ...data[key],
            id: key,
          }));
          setAnnouncements(list.sort((a, b) => b.timestamp - a.timestamp));
        } else {
          setAnnouncements([]);
        }
        setLoading(false);
      },
      (err) => {
        console.error("Firebase announcements error:", err);
        setError("Failed to load announcements.");
        setLoading(false);
      }
    );

    return () => unsubscribe();
  }, []);

  const createAnnouncement = async (input: CreateAnnouncementInput) => {
    setError(null);
    try {
      const newRef = push(ref(database, "announcements"));
      const noticeId = newRef.key;
      if (!noticeId) throw new Error("Could not generate notice ID");

      const alertPayload: RealtimeAlert = {
        id: noticeId,
        title: input.title.trim(),
        message: input.message.trim(),
        category: input.category,
        type: input.category,
        priority: input.priority,
        timestamp: Date.now(),
        author: "Admin",
        createdBy: input.createdBy,
        createdByName: input.createdByName,
        targetDepartment: input.targetDepartment,
        targetAudience: input.targetDepartment,
        attachmentUrl: input.attachmentUrl?.trim() || "",
        ...(input.eventTime ? { eventTime: input.eventTime } : {})
      };

      await set(newRef, alertPayload);

      // Trigger global broadcast record with targetDepartment
      const globalNotifRef = push(ref(database, "global_notifications"));
      await set(globalNotifRef, {
        id: globalNotifRef.key,
        type: input.category,
        title: input.title.trim(),
        message: input.message.trim(),
        timestamp: Date.now(),
        isRead: false,
        relatedId: noticeId,
        targetDepartment: input.targetDepartment || "ALL"
      });

      return noticeId;
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : "Failed to publish announcement";
      setError(msg);
      throw err;
    }
  };

  const deleteAnnouncement = async (id: string) => {
    setError(null);
    try {
      await remove(ref(database, `announcements/${id}`));
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : "Failed to delete announcement";
      setError(msg);
      throw err;
    }
  };

  return {
    announcements,
    loading,
    error,
    createAnnouncement,
    deleteAnnouncement,
  };
}
