"use client";

import React, { useState } from "react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { useAuth } from "@/context/AuthContext";
import AdminGuard from "@/components/AdminGuard";
import {
  LayoutDashboard,
  Bell,
  Newspaper,
  Users,
  LogOut,
  ShieldCheck,
  Menu,
  X,
  ChevronRight,
  UserCheck
} from "lucide-react";

interface DashboardLayoutProps {
  children: React.ReactNode;
  pageTitle: string;
  pageSubtitle?: string;
  headerAction?: React.ReactNode;
}

export default function DashboardLayout({
  children,
  pageTitle,
  pageSubtitle,
  headerAction,
}: DashboardLayoutProps) {
  const pathname = usePathname();
  const { userProfile, logout } = useAuth();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const navItems = [
    { name: "Overview", href: "/dashboard", icon: LayoutDashboard },
    { name: "Announcements", href: "/dashboard/announcements", icon: Bell },
    { name: "Campus Discussions", href: "/dashboard/news", icon: Newspaper },
    { name: "Student Directory", href: "/dashboard/users", icon: Users },
  ];

  return (
    <AdminGuard>
      <div className="min-h-screen bg-slate-50 flex flex-col md:flex-row antialiased">
        {/* Mobile Header Bar */}
        <div className="md:hidden sticky top-0 z-50 bg-white border-b border-slate-200 px-4 py-3 flex items-center justify-between">
          <div className="flex items-center gap-2.5">
            <div className="w-8 h-8 rounded-lg bg-indigo-600 text-white flex items-center justify-center font-bold text-sm shadow-sm">
              CA
            </div>
            <span className="font-bold text-slate-900 text-sm">College Alert Admin</span>
          </div>

          <button
            onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
            className="p-2 text-slate-600 hover:text-slate-900 hover:bg-slate-100 rounded-lg"
          >
            {mobileMenuOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}
          </button>
        </div>

        {/* Sidebar */}
        <aside
          className={`fixed inset-y-0 left-0 z-50 w-64 bg-white border-r border-slate-200 flex flex-col transition-transform duration-200 md:translate-x-0 ${
            mobileMenuOpen ? "translate-x-0" : "-translate-x-full"
          }`}
        >
          {/* Sidebar Top Brand */}
          <div className="p-6 border-b border-slate-100 flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-indigo-600 text-white flex items-center justify-center font-bold text-lg shadow-sm shrink-0">
              CA
            </div>
            <div>
              <span className="font-bold text-slate-900 text-base leading-tight block">
                College Alert
              </span>
              <span className="text-[11px] font-semibold text-indigo-600 uppercase tracking-wider flex items-center gap-1">
                <ShieldCheck className="w-3 h-3" /> Admin Portal
              </span>
            </div>
          </div>

          {/* Navigation Items */}
          <div className="flex-1 px-3 py-6 space-y-1.5 overflow-y-auto">
            <span className="px-3 text-[10px] font-bold text-slate-400 uppercase tracking-wider block mb-2">
              Management Menu
            </span>
            {navItems.map((item) => {
              const Icon = item.icon;
              const isActive = pathname === item.href;
              return (
                <Link
                  key={item.href}
                  href={item.href}
                  onClick={() => setMobileMenuOpen(false)}
                  className={`flex items-center justify-between px-3.5 py-2.5 rounded-xl text-xs font-semibold transition ${
                    isActive
                      ? "bg-slate-900 text-white shadow-sm"
                      : "text-slate-600 hover:text-slate-900 hover:bg-slate-100/70"
                  }`}
                >
                  <div className="flex items-center gap-3">
                    <Icon className={`w-4 h-4 ${isActive ? "text-indigo-400" : "text-slate-400"}`} />
                    <span>{item.name}</span>
                  </div>
                  {isActive && <ChevronRight className="w-3.5 h-3.5 text-slate-400" />}
                </Link>
              );
            })}
          </div>

          {/* Sidebar Bottom Profile Card */}
          <div className="p-4 border-t border-slate-100 bg-slate-50/50">
            <div className="flex items-center justify-between gap-3">
              <div className="flex items-center gap-2.5 overflow-hidden">
                <div className="w-8 h-8 rounded-full bg-indigo-100 text-indigo-700 flex items-center justify-center font-bold text-xs shrink-0">
                  <UserCheck className="w-4 h-4" />
                </div>
                <div className="truncate">
                  <p className="text-xs font-bold text-slate-900 truncate">
                    {userProfile?.name || "Administrator"}
                  </p>
                  <p className="text-[10px] text-slate-500 truncate">{userProfile?.email}</p>
                </div>
              </div>

              <button
                onClick={() => logout()}
                className="p-1.5 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-lg transition shrink-0"
                title="Sign Out"
              >
                <LogOut className="w-4 h-4" />
              </button>
            </div>
          </div>
        </aside>

        {/* Main Content Area */}
        <div className="flex-1 flex flex-col min-w-0 md:pl-64">
          {/* Top Page Header Bar */}
          <header className="hidden md:flex bg-white border-b border-slate-200 px-8 py-5 items-center justify-between sticky top-0 z-30">
            <div>
              <h1 className="text-xl font-bold text-slate-900 tracking-tight">{pageTitle}</h1>
              {pageSubtitle && <p className="text-xs text-slate-500 mt-0.5">{pageSubtitle}</p>}
            </div>
            {headerAction && <div>{headerAction}</div>}
          </header>

          {/* Page Body */}
          <div className="flex-1 p-4 sm:p-6 lg:p-8 max-w-7xl w-full mx-auto space-y-6">
            {children}
          </div>
        </div>
      </div>
    </AdminGuard>
  );
}
