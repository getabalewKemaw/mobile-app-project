"use client";

import React, { useState } from "react";
import DashboardLayout from "@/components/DashboardLayout";
import ConfirmModal from "@/components/ConfirmModal";
import { useNews } from "@/hooks/useNews";
import { useAuth } from "@/context/AuthContext";
import { RealtimeAlert, Comment } from "@/types";
import {
  Newspaper,
  ThumbsUp,
  ThumbsDown,
  MessageSquare,
  Trash2,
  Send,
  X,
  Loader2
} from "lucide-react";

export default function NewsModerationPage() {
  const { user, userProfile } = useAuth();
  const { newsList, loading, createNewsPost, deleteNewsPost, deleteComment, deleteReply } = useNews();

  const [title, setTitle] = useState("");
  const [message, setMessage] = useState("");
  const [isPosting, setIsPosting] = useState(false);
  const [activeCommentPostId, setActiveCommentPostId] = useState<string | null>(null);
  const [confirmModal, setConfirmModal] = useState<{
    title: string;
    message: string;
    onConfirm: () => Promise<void>;
  } | null>(null);

  const activeCommentPost = newsList.find((n) => n.id === activeCommentPostId) || null;

  const handlePostNews = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim() || !message.trim()) return;

    try {
      setIsPosting(true);
      await createNewsPost({
        title: title.trim(),
        message: message.trim(),
        createdBy: user?.uid || "admin",
        createdByName: userProfile?.name || "Admin",
      });
      setTitle("");
      setMessage("");
    } catch (err) {
      console.error("Error posting news:", err);
    } finally {
      setIsPosting(false);
    }
  };

  const handleDeleteNews = (id: string) => {
    setConfirmModal({
      title: "Delete News Post",
      message: "Are you sure you want to delete this news post and all its comments?",
      onConfirm: async () => {
        await deleteNewsPost(id);
      },
    });
  };

  const handleDeleteComment = (newsId: string, commentId: string) => {
    setConfirmModal({
      title: "Delete Comment",
      message: "Are you sure you want to delete this comment and any replies?",
      onConfirm: async () => {
        await deleteComment(newsId, commentId);
      },
    });
  };

  const handleDeleteReply = (newsId: string, commentId: string, replyId: string) => {
    setConfirmModal({
      title: "Delete Reply",
      message: "Are you sure you want to delete this reply?",
      onConfirm: async () => {
        await deleteReply(newsId, commentId, replyId);
      },
    });
  };

  return (
    <DashboardLayout
      pageTitle="Campus Discussions & News"
      pageSubtitle="Monitor student news interactions, post official news updates, and moderate discussion threads."
    >
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
        {/* Create News Post Form */}
        <div className="lg:col-span-4 bg-white border border-slate-200/80 rounded-2xl p-6 shadow-sm sticky top-24">
          <h2 className="text-base font-bold text-slate-900 mb-4 flex items-center gap-2">
            <Newspaper className="w-4 h-4 text-indigo-600" /> Post Campus News
          </h2>

          <form onSubmit={handlePostNews} className="space-y-4">
            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase tracking-wider mb-1.5">
                Headline
              </label>
              <input
                type="text"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder="Headline title..."
                required
                className="w-full px-3.5 py-2 bg-slate-50 border border-slate-200 rounded-xl text-sm text-slate-900 focus:outline-none focus:ring-2 focus:ring-indigo-600 focus:bg-white"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 uppercase tracking-wider mb-1.5">
                News Content
              </label>
              <textarea
                value={message}
                onChange={(e) => setMessage(e.target.value)}
                rows={4}
                placeholder="Write full news article or announcement..."
                required
                className="w-full px-3.5 py-2 bg-slate-50 border border-slate-200 rounded-xl text-sm text-slate-900 focus:outline-none focus:ring-2 focus:ring-indigo-600 focus:bg-white"
              />
            </div>

            <button
              type="submit"
              disabled={isPosting}
              className="w-full py-2.5 px-4 bg-indigo-600 text-white font-semibold text-sm rounded-xl hover:bg-indigo-700 transition flex items-center justify-center gap-2 disabled:opacity-50 shadow-sm"
            >
              {isPosting ? <Loader2 className="w-4 h-4 animate-spin" /> : <Send className="w-4 h-4" />}
              Publish News Update
            </button>
          </form>
        </div>

        {/* News Feed Stream */}
        <div className="lg:col-span-8 space-y-4">
          <h2 className="text-base font-bold text-slate-900">Campus Activity Stream ({newsList.length})</h2>

          {loading ? (
            <div className="py-12 flex justify-center">
              <Loader2 className="w-8 h-8 animate-spin text-indigo-600" />
            </div>
          ) : newsList.length === 0 ? (
            <div className="bg-white border-2 border-dashed border-slate-200 rounded-2xl p-12 text-center">
              <p className="text-sm font-medium text-slate-500">No news articles published yet.</p>
            </div>
          ) : (
            newsList.map((item) => {
              const likesCount = item.likes ? Object.keys(item.likes).length : 0;
              const dislikesCount = item.dislikes ? Object.keys(item.dislikes).length : 0;
              const commentsList: Comment[] = item.comments
                ? Object.keys(item.comments).map((k) => ({ ...item.comments![k], id: k }))
                : [];

              return (
                <div
                  key={item.id}
                  className="bg-white border border-slate-200/80 rounded-2xl p-6 shadow-sm space-y-4"
                >
                  <div className="flex items-start justify-between gap-4">
                    <div>
                      <span className="px-2.5 py-0.5 rounded-full text-[11px] font-bold bg-indigo-50 text-indigo-700 uppercase">
                        {item.category || "NEWS"}
                      </span>
                      <h3 className="text-lg font-bold text-slate-900 mt-2">{item.title}</h3>
                      <p className="text-xs text-slate-400 mt-0.5">
                        By {item.createdByName || item.author || "Admin"} • {new Date(item.timestamp).toLocaleString()}
                      </p>
                    </div>

                    <button
                      onClick={() => handleDeleteNews(item.id)}
                      className="p-2 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-xl transition"
                      title="Delete Post"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>

                  <p className="text-sm text-slate-700 whitespace-pre-line leading-relaxed">{item.message}</p>

                  {/* Reactions & Comments Footer */}
                  <div className="pt-3 border-t border-slate-100 flex items-center justify-between text-xs text-slate-500">
                    <div className="flex items-center gap-4">
                      <span className="flex items-center gap-1.5 font-medium text-slate-700">
                        <ThumbsUp className="w-4 h-4 text-indigo-600" /> {likesCount} Likes
                      </span>
                      <span className="flex items-center gap-1.5 font-medium text-slate-700">
                        <ThumbsDown className="w-4 h-4 text-rose-500" /> {dislikesCount} Dislikes
                      </span>
                    </div>

                    <button
                      onClick={() => setActiveCommentPostId(item.id)}
                      className="flex items-center gap-1.5 font-semibold text-indigo-600 hover:text-indigo-700 hover:underline"
                    >
                      <MessageSquare className="w-4 h-4" /> {commentsList.length} Comments
                    </button>
                  </div>
                </div>
              );
            })
          )}
        </div>
      </div>

      {/* Comments Moderation Modal */}
      {activeCommentPost && (
        <div className="fixed inset-0 z-50 bg-slate-900/40 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-white border border-slate-200 rounded-2xl max-w-lg w-full p-6 shadow-xl space-y-4 max-h-[80vh] flex flex-col">
            <div className="flex items-center justify-between pb-3 border-b border-slate-100">
              <div>
                <h3 className="font-bold text-slate-900 text-base">Comment Moderation</h3>
                <p className="text-xs text-slate-500 line-clamp-1">{activeCommentPost.title}</p>
              </div>
              <button
                onClick={() => setActiveCommentPostId(null)}
                className="p-1.5 text-slate-400 hover:text-slate-700 hover:bg-slate-100 rounded-lg transition"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="flex-1 overflow-y-auto space-y-3 pr-1">
              {!activeCommentPost.comments || Object.keys(activeCommentPost.comments).length === 0 ? (
                <p className="py-8 text-center text-xs text-slate-400">No comments on this post yet.</p>
              ) : (
                Object.keys(activeCommentPost.comments).map((commentKey) => {
                  const comment = activeCommentPost.comments![commentKey];
                  return (
                    <div
                      key={commentKey}
                      className="p-3 bg-slate-50 border border-slate-200/70 rounded-xl flex items-start justify-between gap-3 text-xs"
                    >
                      <div className="flex-1">
                        <div className="flex items-center gap-2">
                          <span className="font-bold text-slate-900">{comment.userName}</span>
                          <span className="text-[10px] text-slate-400">
                            {new Date(comment.timestamp).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                          </span>
                        </div>
                        <p className="text-slate-700 mt-1">{comment.text}</p>

                        {comment.replies && Object.keys(comment.replies).length > 0 && (
                          <div className="mt-2.5 pl-3 border-l-2 border-indigo-100 space-y-2">
                            {Object.keys(comment.replies).map((replyKey) => {
                              const reply = comment.replies![replyKey];
                              return (
                                <div key={replyKey} className="flex items-start justify-between gap-2 bg-white p-2 rounded-lg border border-slate-100">
                                  <div>
                                    <span className="font-semibold text-slate-800">{reply.userName}</span>
                                    <p className="text-slate-600 mt-0.5">{reply.text}</p>
                                  </div>
                                  <button
                                    onClick={() => handleDeleteReply(activeCommentPost.id, commentKey, replyKey)}
                                    className="p-1 text-slate-400 hover:text-rose-600 rounded transition shrink-0"
                                    title="Delete Reply"
                                  >
                                    <Trash2 className="w-3 h-3" />
                                  </button>
                                </div>
                              );
                            })}
                          </div>
                        )}
                      </div>

                      <button
                        onClick={() => handleDeleteComment(activeCommentPost.id, commentKey)}
                        className="p-1 text-slate-400 hover:text-rose-600 rounded transition shrink-0"
                        title="Delete Comment"
                      >
                        <Trash2 className="w-3.5 h-3.5" />
                      </button>
                    </div>
                  );
                })
              )}
            </div>
          </div>
        </div>
      )}

      {confirmModal && (
        <ConfirmModal
          title={confirmModal.title}
          message={confirmModal.message}
          onCancel={() => setConfirmModal(null)}
          onConfirm={async () => {
            const fn = confirmModal.onConfirm;
            setConfirmModal(null);
            await fn();
          }}
        />
      )}
    </DashboardLayout>
  );
}
