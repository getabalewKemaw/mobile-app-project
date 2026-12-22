"use client";

import React, { useState } from "react";
import DashboardLayout from "@/components/DashboardLayout";
import { useUsers } from "@/hooks/useUsers";
import { Search, ShieldCheck, CheckCircle2, XCircle, Loader2 } from "lucide-react";

export default function StudentDirectoryPage() {
  const { users, loading } = useUsers();
  const [searchQuery, setSearchQuery] = useState("");
  const [selectedRole, setSelectedRole] = useState("ALL");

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

  return (
    <DashboardLayout
      pageTitle="Student & User Directory"
      pageSubtitle="Directory of registered mobile app accounts, department assignments, and FCM token status."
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
                  <th className="px-6 py-3.5">FCM Push Token</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {filteredUsers.length === 0 ? (
                  <tr>
                    <td colSpan={4} className="px-6 py-12 text-center text-slate-400 font-medium">
                      No registered users match the selected filters.
                    </td>
                  </tr>
                ) : (
                  filteredUsers.map((u) => (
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
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </DashboardLayout>
  );
}
