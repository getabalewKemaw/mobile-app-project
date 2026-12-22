import { useState, useEffect } from "react";
import { ref, onValue, update, remove } from "firebase/database";
import { database } from "@/lib/firebase";
import { UserProfile } from "@/types";

export function useUsers() {
  const [users, setUsers] = useState<UserProfile[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const usersRef = ref(database, "users");
    const unsubscribe = onValue(
      usersRef,
      (snapshot) => {
        if (snapshot.exists()) {
          const data = snapshot.val();
          const list: UserProfile[] = Object.keys(data).map((key) => ({
            ...data[key],
            uid: key,
          }));
          setUsers(list);
        } else {
          setUsers([]);
        }
        setLoading(false);
      },
      (err) => {
        console.error("Firebase users error:", err);
        setError("Failed to load user directory.");
        setLoading(false);
      }
    );

    return () => unsubscribe();
  }, []);

  const toggleUserActive = async (uid: string, nextActive: boolean) => {
    setError(null);
    try {
      await update(ref(database, `users/${uid}`), { isActive: nextActive });
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : "Failed to update user status";
      setError(msg);
      throw err;
    }
  };

  const deleteUser = async (uid: string) => {
    setError(null);
    try {
      await remove(ref(database, `users/${uid}`));
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : "Failed to delete user";
      setError(msg);
      throw err;
    }
  };

  const studentsCount = users.filter((u) => u.role === "student" || !u.role).length;
  const adminsCount = users.filter((u) => u.role === "admin").length;
  const activeFcmTokensCount = users.filter((u) => !!u.fcmToken).length;

  return {
    users,
    loading,
    error,
    studentsCount,
    adminsCount,
    activeFcmTokensCount,
    toggleUserActive,
    deleteUser,
  };
}
