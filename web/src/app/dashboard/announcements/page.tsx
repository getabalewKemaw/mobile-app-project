"use client";

import React, { useState } from "react";
import DashboardLayout from "@/components/DashboardLayout";
import { useAnnouncements } from "@/hooks/useAnnouncements";
import { useAuth } from "@/context/AuthContext";
import {
  Send,
  Trash2,
  ExternalLink,
  Paperclip,
  Search,
  CheckCircle2,
  AlertCircle,
  Loader2
} from "lucide-react";

export default function AnnouncementsManagementPage() {
  const { user, userProfile } = useAuth();
  const { announcements, loading, createAnnouncement, deleteAnnouncement } = useAnnouncements();

  // Form states
  const [title, setTitle] = useState("");
  const [message, setMessage] = useState("");
  const [category, setCategory] = useState("GENERAL");
  const [priority, setPriority] = useState("NORMAL");
  const [targetDept, setTargetDept] = useState("ALL");
  const [attachmentUrl, setAttachmentUrl] = useState("");
  const [eventDateTime, setEventDateTime] = useState("");

  const [isPublishing, setIsPublishing] = useState(false);
  const [statusMessage, setStatusMessage] = useState<{ type: "success" | "error"; text: string } | null>(null);
  const [searchQuery, setSearchQuery] = useState("");

  const handlePublish = async (e: React.FormEvent) => {
    e.preventDefault();
    setStatusMessage(null);

    if (!title.trim() || !message.trim()) {
      setStatusMessage({ type: "error", text: "Please enter both announcement title and message body." });
      return;
    }

    try {
      setIsPublishing(true);

      await createAnnouncement({
        title: title.trim(),
        message: message.trim(),
        category,
        priority,
        targetDepartment: targetDept,
        attachmentUrl: attachmentUrl.trim(),
        eventTime: eventDateTime ? new Date(eventDateTime).getTime() : undefined,
        createdBy: user?.uid || "admin",
        createdByName: userProfile?.name || "Admin",
      });

      setStatusMessage({ type: "success", text: "✅ Announcement published successfully and broadcasted to students!" });
      setTitle("");
      setMessage("");
      setAttachmentUrl("");
      setEventDateTime("");
      setCategory("GENERAL");
      setPriority("NORMAL");
      setTargetDept("ALL");
    } catch (err: unknown) {
      console.error(err);
      setStatusMessage({ type: "error", text: "Failed to publish announcement. Please try again." });
    } finally {
      setIsPublishing(false);
    }
  };

  const handleDelete = async (id: string) => {
    if (confirm("Delete this announcement permanently?")) {
      await deleteAnnouncement(id);
    }
  };

  const filteredAnnouncements = announcements.filter(
    (a) =>
      a.title.toLowerCase().includes(searchQuery.toLowerCase()) ||
      a.message.toLowerCase().includes(searchQuery.toLowerCase())
  );

  return (
    <DashboardLayout
      pageTitle="Announcement Management"
      pageSubtitle="Publish official campus notices, target specific departments, and manage live notice feeds."
    >
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
        {/* Publisher Form Column */}
        <div className="lg:col-span-5 bg-white border border-slate-200/80 rounded-2xl p-6 shadow-sm sticky top-24">
          <h2 className="text-base font-bold text-slate-900 mb-4 flex items-center gap-2">
            <Send className="w-4 h-4 text-indigo-600" /> Create Campus Notice
          </h2>

          {statusMessage && (
            <div
              className={`mb-5 p-3.5 rounded-xl text-xs font-medium flex items-start gap-2.5 ${
                statusMessage.type === "success"
                  ? "bg-emerald-50 border border-emerald-200 text-emerald-800"
                  : "bg-rose-50 border border-rose-200 text-rose-800"
              }`}
            >
              {statusMessage.type === "success" ? (
                <CheckCircle2 className="w-4 h-4 text-emerald-600 shrink-0 mt-0.5" />
              ) : (
                <AlertCircle className="w-4 h-4 text-rose-600 shrink-0 mt-0.5" />
              )}
              <span>{statusMessage.text}</span>
            </div>
          )}

          <form onSubmit={handlePublish} className="space-y-4">
            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase tracking-wider mb-1.5">
                Notice Title
              </label>
              <input
                type="text"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder="e.g. Mid-term Exam Schedule Published"
                required
                className="w-full px-3.5 py-2 bg-slate-50 border border-slate-200 rounded-xl text-sm text-slate-900 placeholder:text-slate-400 focus:outline-none focus:ring-2 focus:ring-indigo-600 focus:bg-white"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase tracking-wider mb-1.5">
                Message Body
              </label>
              <textarea
                value={message}
                onChange={(e) => setMessage(e.target.value)}
                rows={4}
                placeholder="Provide full details of the announcement..."
                required
                className="w-full px-3.5 py-2 bg-slate-50 border border-slate-200 rounded-xl text-sm text-slate-900 placeholder:text-slate-400 focus:outline-none focus:ring-2 focus:ring-indigo-600 focus:bg-white"
              />
            </div>

            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="block text-xs font-semibold text-slate-700 uppercase tracking-wider mb-1.5">
                  Category
                </label>
                <select
                  value={category}
                  onChange={(e) => setCategory(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-medium text-slate-800 focus:outline-none focus:ring-2 focus:ring-indigo-600"
                >
                  <option value="GENERAL">📢 General</option>
                  <option value="EXAM">📝 Exam</option>
                  <option value="SEMINAR">🎯 Seminar</option>
                  <option value="HOLIDAY">🏖️ Holiday</option>
                  <option value="NOTICE">📌 Notice</option>
                  <option value="URGENT">🚨 Urgent</option>
                </select>
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-700 uppercase tracking-wider mb-1.5">
                  Priority Level
                </label>
                <select
                  value={priority}
                  onChange={(e) => setPriority(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-medium text-slate-800 focus:outline-none focus:ring-2 focus:ring-indigo-600"
                >
                  <option value="NORMAL">Normal Priority</option>
                  <option value="HIGH">🔴 High Priority</option>
                  <option value="MEDIUM">🟡 Medium Priority</option>
                  <option value="LOW">🟢 Low Priority</option>
                </select>
              </div>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase tracking-wider mb-1.5">
                Target Department
              </label>
              <select
                value={targetDept}
                onChange={(e) => setTargetDept(e.target.value)}
                className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs font-medium text-slate-800 focus:outline-none focus:ring-2 focus:ring-indigo-600"
              >
                <option value="ALL">Entire Campus (ALL)</option>
                <option value="Software Engineering">Software Engineering</option>
                <option value="Computer Science">Computer Science</option>
                <option value="Data Science">Data Science</option>
                <option value="Information Technology">Information Technology</option>
                <option value="Information Science">Information Science</option>
              </select>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase tracking-wider mb-1.5">
                Event / Exam Date & Time (Optional)
              </label>
              <input
                type="datetime-local"
                value={eventDateTime}
                onChange={(e) => setEventDateTime(e.target.value)}
                className="w-full px-3.5 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs text-slate-900 focus:outline-none focus:ring-2 focus:ring-indigo-600 focus:bg-white"
              />
              <p className="text-[11px] text-slate-400 mt-1">
                If set, students also receive a reminder 2 minutes before this time.
              </p>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase tracking-wider mb-1.5">
                Attachment / Document Link (Optional)
              </label>
              <div className="relative">
                <Paperclip className="w-4 h-4 text-slate-400 absolute left-3.5 top-3" />
                <input
                  type="url"
                  value={attachmentUrl}
                  onChange={(e) => setAttachmentUrl(e.target.value)}
                  placeholder="https://example.com/timetable.pdf"
                  className="w-full pl-10 pr-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs text-slate-900 placeholder:text-slate-400 focus:outline-none focus:ring-2 focus:ring-indigo-600 focus:bg-white"
                />
              </div>
            </div>

            <button
              type="submit"
              disabled={isPublishing}
              className="w-full py-2.5 px-4 bg-indigo-600 text-white font-semibold text-sm rounded-xl hover:bg-indigo-700 transition flex items-center justify-center gap-2 disabled:opacity-50 shadow-sm"
            >
              {isPublishing ? (
                <>
                  <Loader2 className="w-4 h-4 animate-spin" /> Publishing...
                </>
              ) : (
                <>
                  <Send className="w-4 h-4" /> Broadcast Announcement
                </>
              )}
            </button>
          </form>
        </div>

        {/* Live Announcements List Column */}
        <div className="lg:col-span-7 bg-white border border-slate-200/80 rounded-2xl p-6 shadow-sm space-y-6">
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
            <div>
              <h2 className="text-base font-bold text-slate-900">Published Notices ({announcements.length})</h2>
              <p className="text-xs text-slate-500">Live feed managed in Realtime Database</p>
            </div>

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
          </div>

          {loading ? (
            <div className="py-12 flex justify-center">
              <Loader2 className="w-8 h-8 animate-spin text-indigo-600" />
            </div>
          ) : filteredAnnouncements.length === 0 ? (
            <div className="py-12 text-center border-2 border-dashed border-slate-200 rounded-xl">
              <p className="text-sm font-medium text-slate-500">No published announcements found.</p>
            </div>
          ) : (
            <div className="space-y-3">
              {filteredAnnouncements.map((notice) => (
                <div
                  key={notice.id}
                  className="p-4 rounded-xl border border-slate-200/70 bg-slate-50/50 flex flex-col sm:flex-row sm:items-center justify-between gap-4"
                >
                  <div className="space-y-1.5 max-w-xl">
                    <div className="flex items-center flex-wrap gap-2">
                      <span
                        className={`px-2 py-0.5 rounded-full text-[10px] font-bold ${
                          notice.priority === "HIGH"
                            ? "bg-rose-100 text-rose-700"
                            : notice.priority === "MEDIUM"
                            ? "bg-amber-100 text-amber-700"
                            : "bg-slate-100 text-slate-700"
                        }`}
                      >
                        {notice.priority || "NORMAL"}
                      </span>
                      <span className="px-2 py-0.5 rounded-full text-[10px] font-semibold bg-indigo-50 text-indigo-700">
                        {notice.type || notice.category || "GENERAL"}
                      </span>
                      <span className="text-[11px] text-slate-500 font-medium">
                        Target: <span className="font-semibold text-slate-700">{notice.targetDepartment || "ALL"}</span>
                      </span>
                    </div>

                    <h3 className="text-sm font-bold text-slate-900 leading-snug">{notice.title}</h3>
                    <p className="text-xs text-slate-600 line-clamp-3">{notice.message}</p>

                    <p className="text-[10px] text-slate-400">
                      {new Date(notice.timestamp).toLocaleString()}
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
      </div>
    </DashboardLayout>
  );
}
