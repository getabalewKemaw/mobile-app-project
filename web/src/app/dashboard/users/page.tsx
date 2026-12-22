"use client";

import React, { useState } from "react";
import DashboardLayout from "@/components/DashboardLayout";
import ConfirmModal from "@/components/ConfirmModal";
import { useUsers } from "@/hooks/useUsers";
import { useAuth } from "@/context/AuthContext";
import { UserProfile } from "@/types";
import { Search, ShieldCheck, CheckCircle2, XCircle, Loader2, Trash2, UserCheck, UserX } from "lucide-react";

export default function StudentDirectoryPage() {
  const { user: currentUser } = useAuth();
  const { users, loading, toggleUserActive, deleteUser } = useUsers();
  const [searchQuery, setSearchQuery] = useState("");
  const [selectedRole, setSelectedRole] = useState("ALL");
  const [confirmAction, setConfirmAction] = useState<{
    title: string;
    message: string;
    confirmLabel: string;
    danger: boolean;
    onConfirm: () => Promise<void>;
  } | null>(null);

  const filteredUsers = users.filter((u) => {
    const q = searchQuery.toLowerCase();
    const nameStr = (u.name || "").toLowerCase();
    const emailStr = (u.email || "").toLowerCase();
    const deptStr = (u.department || "").toLowerCase();

    const matchesSearch = nameStr.includes(q) || emailStr.includes(q) || deptStr.includes(q);

    const matchesRole =
      selectedRole === "ALL" ||
      (selectedRole === "admin" && u.role === "admin") ||
      (selectedRole === "student" && (u.role === "student" || !u.role));

    return matchesSearch && matchesRole;
  });

  const handleToggleActive = (target: UserProfile) => {
    const currentlyActive = target.isActive !== false;
    setConfirmAction({
      title: currentlyActive ? "Deactivate User" : "Activate User",
      message: currentlyActive
        ? `Deactivate ${target.name || target.email}? They will be signed out immediately and blocked from signing in.`
        : `Re-activate ${target.name || target.email} so they can sign in again?`,
      confirmLabel: currentlyActive ? "Deactivate" : "Activate",
      danger: currentlyActive,
      onConfirm: async () => {
        await toggleUserActive(target.uid, !currentlyActive);
      },
    });
  };

  const handleDeleteUser = (target: UserProfile) => {
    setConfirmAction({
      title: "Delete User Profile",
      message: `Remove ${target.name || target.email} from the student directory? This deletes their profile, notifications, and read history.`,
      confirmLabel: "Delete User",
      danger: true,
      onConfirm: async () => {
        await deleteUser(target.uid);
      },
    });
  };

  return (
    <DashboardLayout
      pageTitle="Student & User Directory"
      pageSubtitle="Manage registered mobile app accounts, department assignments, status, and FCM token status."
      headerAction={
        <div className="flex items-center gap-3">
          <div className="relative">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Search students..."
              className="pl-9 pr-3 py-1.5 bg-white border border-slate-200 rounded-xl text-xs text-slate-900 focus:outline-none focus:ring-2 focus:ring-indigo-600 shadow-sm"
            />
          </div>

          <select
            value={selectedRole}
            onChange={(e) => setSelectedRole(e.target.value)}
            className="py-1.5 px-3 bg-white border border-slate-200 rounded-xl text-xs font-medium text-slate-700 focus:outline-none focus:ring-2 focus:ring-indigo-600 shadow-sm"
          >
            <option value="ALL">All Roles</option>
            <option value="student">Students</option>
            <option value="admin">Administrators</option>
          </select>
        </div>
      }
    >
      <div className="bg-white border border-slate-200/80 rounded-2xl shadow-sm overflow-hidden">
        {loading ? (
          <div className="py-16 flex justify-center">
            <Loader2 className="w-8 h-8 animate-spin text-indigo-600" />
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs text-slate-600">
              <thead className="bg-slate-50 border-b border-slate-200 uppercase tracking-wider font-semibold text-slate-500 text-[11px]">
                <tr>
                  <th className="px-6 py-3.5">User Profile</th>
                  <th className="px-6 py-3.5">Department</th>
                  <th className="px-6 py-3.5">Role</th>
                  <th className="px-6 py-3.5">Status</th>
                  <th className="px-6 py-3.5">FCM Push Token</th>
                  <th className="px-6 py-3.5 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {filteredUsers.length === 0 ? (
                  <tr>
                    <td colSpan={6} className="px-6 py-12 text-center text-slate-400 font-medium">
                      No registered users match the selected filters.
                    </td>
                  </tr>
                ) : (
                  filteredUsers.map((u) => {
                    const isActive = u.isActive !== false;
                    const isSelf = currentUser?.uid === u.uid;
                    return (
                      <tr key={u.uid} className="hover:bg-slate-50/60 transition">
                        <td className="px-6 py-4">
                          <div className="font-bold text-slate-900 text-sm">{u.name || "Student"}</div>
                          <div className="text-slate-500 text-xs">{u.email}</div>
                        </td>
                        <td className="px-6 py-4 font-semibold text-slate-700">
                          {u.department || "ALL"}
                        </td>
                        <td className="px-6 py-4">
                          <span
                            className={`inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[10px] font-bold ${
                              u.role === "admin"
                                ? "bg-indigo-100 text-indigo-800"
                                : "bg-slate-100 text-slate-700"
                            }`}
                          >
                            {u.role === "admin" && <ShieldCheck className="w-3 h-3 text-indigo-600" />}
                            {u.role === "admin" ? "ADMIN" : "STUDENT"}
                          </span>
                        </td>
                        <td className="px-6 py-4">
                          <span
                            className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-[10px] font-bold ${
                              isActive
                                ? "bg-emerald-50 text-emerald-700"
                                : "bg-rose-50 text-rose-700"
                            }`}
                          >
                            {isActive ? "ACTIVE" : "DEACTIVATED"}
                          </span>
                        </td>
                        <td className="px-6 py-4">
                          {u.fcmToken ? (
                            <span className="inline-flex items-center gap-1 text-emerald-700 bg-emerald-50 px-2.5 py-0.5 rounded-full text-[10px] font-bold">
                              <CheckCircle2 className="w-3 h-3 text-emerald-600" /> Token Active
                            </span>
                          ) : (
                            <span className="inline-flex items-center gap-1 text-slate-400 bg-slate-100 px-2.5 py-0.5 rounded-full text-[10px] font-medium">
                              <XCircle className="w-3 h-3 text-slate-400" /> No Token
                            </span>
                          )}
                        </td>
                        <td className="px-6 py-4 text-right">
                          {!isSelf && (
                            <div className="inline-flex items-center gap-2">
                              <button
                                onClick={() => handleToggleActive(u)}
                                className={`inline-flex items-center gap-1 px-2.5 py-1.5 rounded-lg text-[11px] font-semibold transition ${
                                  isActive
                                    ? "bg-amber-50 text-amber-700 hover:bg-amber-100"
                                    : "bg-emerald-50 text-emerald-700 hover:bg-emerald-100"
                                }`}
                              >
                                {isActive ? <UserX className="w-3.5 h-3.5" /> : <UserCheck className="w-3.5 h-3.5" />}
                                {isActive ? "Deactivate" : "Activate"}
                              </button>
                              <button
                                onClick={() => handleDeleteUser(u)}
                                className="p-1.5 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-lg transition"
                                title="Delete User"
                              >
                                <Trash2 className="w-4 h-4" />
                              </button>
                            </div>
                          )}
                        </td>
                      </tr>
                    );
                  })
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {confirmAction && (
        <ConfirmModal
          title={confirmAction.title}
          message={confirmAction.message}
          confirmLabel={confirmAction.confirmLabel}
          danger={confirmAction.danger}
          onCancel={() => setConfirmAction(null)}
          onConfirm={async () => {
            const fn = confirmAction.onConfirm;
            setConfirmAction(null);
            await fn();
          }}
        />
      )}
    </DashboardLayout>
  );
}
