"use client";

import React, { useState } from "react";
import Link from "next/link";
import DashboardLayout from "@/components/DashboardLayout";
import { useAnnouncements } from "@/hooks/useAnnouncements";
import { useUsers } from "@/hooks/useUsers";
import {
  Bell,
  Users,
  AlertTriangle,
  Building2,
  Plus,
  Trash2,
  ExternalLink,
  Search,
  Loader2
} from "lucide-react";

export default function DashboardOverviewPage() {
  const { announcements, loading: announcementsLoading, deleteAnnouncement } = useAnnouncements();
  const { studentsCount, loading: usersLoading } = useUsers();

  const [searchQuery, setSearchQuery] = useState("");
  const [selectedCategory, setSelectedCategory] = useState("ALL");

  const urgentCount = announcements.filter(
    (a) => a.priority === "HIGH" || a.type === "URGENT" || a.category === "URGENT"
  ).length;

  const filteredAnnouncements = announcements.filter((notice) => {
    const matchesQuery =
      notice.title.toLowerCase().includes(searchQuery.toLowerCase()) ||
      notice.message.toLowerCase().includes(searchQuery.toLowerCase());
    const matchesCategory =
      selectedCategory === "ALL" ||
      notice.type === selectedCategory ||
      notice.category === selectedCategory;
    return matchesQuery && matchesCategory;
  });

  const handleDelete = async (id: string) => {
    if (confirm("Are you sure you want to delete this announcement?")) {
      await deleteAnnouncement(id);
    }
  };

  return (
    <DashboardLayout
      pageTitle="System Overview"
      pageSubtitle="Real-time control panel for Debre Berhan University College Alert."
      headerAction={
        <Link
          href="/dashboard/announcements"
          className="inline-flex items-center gap-2 px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold text-xs rounded-xl transition shadow-sm"
        >
          <Plus className="w-4 h-4" />
          Publish Notice
        </Link>
      }
    >
      {/* Metrics Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 sm:gap-6">
        <div className="bg-white border border-slate-200/80 rounded-2xl p-5 shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-500">Total Notices</span>
            <div className="w-9 h-9 rounded-xl bg-indigo-50 text-indigo-600 flex items-center justify-center">
              <Bell className="w-4 h-4" />
            </div>
          </div>
          <p className="text-3xl font-bold text-slate-900 mt-3">
            {announcementsLoading ? <Loader2 className="w-6 h-6 animate-spin text-slate-400" /> : announcements.length}
          </p>
        </div>

        <div className="bg-white border border-slate-200/80 rounded-2xl p-5 shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-500">Registered Students</span>
            <div className="w-9 h-9 rounded-xl bg-emerald-50 text-emerald-600 flex items-center justify-center">
              <Users className="w-4 h-4" />
            </div>
          </div>
          <p className="text-3xl font-bold text-slate-900 mt-3">
            {usersLoading ? <Loader2 className="w-6 h-6 animate-spin text-slate-400" /> : studentsCount}
          </p>
        </div>

        <div className="bg-white border border-slate-200/80 rounded-2xl p-5 shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-500">Urgent Alerts</span>
            <div className="w-9 h-9 rounded-xl bg-rose-50 text-rose-600 flex items-center justify-center">
              <AlertTriangle className="w-4 h-4" />
            </div>
          </div>
          <p className="text-3xl font-bold text-slate-900 mt-3">{urgentCount}</p>
        </div>

        <div className="bg-white border border-slate-200/80 rounded-2xl p-5 shadow-sm">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-500">Active Departments</span>
            <div className="w-9 h-9 rounded-xl bg-purple-50 text-purple-600 flex items-center justify-center">
              <Building2 className="w-4 h-4" />
            </div>
          </div>
          <p className="text-3xl font-bold text-slate-900 mt-3">6</p>
        </div>
      </div>

      {/* Announcements Stream */}
      <div className="bg-white border border-slate-200/80 rounded-2xl p-6 shadow-sm space-y-6">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div>
            <h2 className="text-base font-bold text-slate-900">Recent Campus Announcements</h2>
            <p className="text-xs text-slate-500">Live feed synchronized with student mobile devices</p>
          </div>

          <div className="flex items-center gap-3">
            <div className="relative">
              <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Search notices..."
                className="pl-9 pr-3 py-1.5 bg-slate-50 border border-slate-200 rounded-xl text-xs text-slate-900 focus:outline-none focus:ring-2 focus:ring-indigo-600"
              />
            </div>

            <select
              value={selectedCategory}
              onChange={(e) => setSelectedCategory(e.target.value)}
              className="py-1.5 px-3 bg-slate-50 border border-slate-200 rounded-xl text-xs font-medium text-slate-700 focus:outline-none focus:ring-2 focus:ring-indigo-600"
            >
              <option value="ALL">All Categories</option>
              <option value="EXAM">📝 Exam</option>
              <option value="SEMINAR">🎯 Seminar</option>
              <option value="HOLIDAY">🏖️ Holiday</option>
              <option value="NOTICE">📢 Notice</option>
              <option value="URGENT">🚨 Urgent</option>
            </select>
          </div>
        </div>

        {announcementsLoading ? (
          <div className="py-12 flex justify-center">
            <Loader2 className="w-8 h-8 animate-spin text-indigo-600" />
          </div>
        ) : filteredAnnouncements.length === 0 ? (
          <div className="py-12 text-center border-2 border-dashed border-slate-200 rounded-xl">
            <p className="text-sm font-medium text-slate-500">No announcements found matching criteria.</p>
          </div>
        ) : (
          <div className="space-y-3">
            {filteredAnnouncements.map((notice) => (
              <div
                key={notice.id}
                className="p-4 rounded-xl border border-slate-200/70 bg-slate-50/50 flex flex-col sm:flex-row sm:items-center justify-between gap-4 hover:bg-slate-50 transition"
              >
                <div className="space-y-1.5 max-w-3xl">
                  <div className="flex items-center flex-wrap gap-2">
                    <span
                      className={`px-2.5 py-0.5 rounded-full text-[10px] font-bold ${
                        notice.priority === "HIGH"
                          ? "bg-rose-100 text-rose-700"
                          : notice.priority === "MEDIUM"
                          ? "bg-amber-100 text-amber-700"
                          : "bg-slate-100 text-slate-700"
                      }`}
                    >
                      {notice.priority || "NORMAL"}
                    </span>
                    <span className="px-2.5 py-0.5 rounded-full text-[10px] font-semibold bg-indigo-50 text-indigo-700">
                      {notice.type || notice.category || "GENERAL"}
                    </span>
                    <span className="text-xs text-slate-500 font-medium">
                      Target: <span className="font-semibold text-slate-700">{notice.targetDepartment || "ALL"}</span>
                    </span>
                  </div>

                  <h3 className="text-sm font-bold text-slate-900 leading-snug">{notice.title}</h3>
                  <p className="text-xs text-slate-600 line-clamp-2">{notice.message}</p>

                  <p className="text-[10px] text-slate-400">
                    Posted by {notice.createdByName || notice.author || "Admin"} • {new Date(notice.timestamp).toLocaleString()}
                  </p>
                </div>

                <div className="flex items-center gap-2 shrink-0">
                  {notice.attachmentUrl && (
                    <a
                      href={notice.attachmentUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="p-2 text-indigo-600 hover:bg-indigo-50 rounded-lg transition"
                      title="View Attachment"
                    >
                      <ExternalLink className="w-4 h-4" />
                    </a>
                  )}
                  <button
                    onClick={() => handleDelete(notice.id)}
                    className="p-2 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-lg transition"
                    title="Delete Notice"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </DashboardLayout>
  );
}
