import React, { useState } from 'react';
import { Outlet, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  Search, Bookmark, LayoutDashboard, LogOut,
  ChevronLeft, ChevronRight, Compass, Shield
} from 'lucide-react';

export default function Layout() {
  const { user, logout, isAdmin } = useAuth();
  const navigate = useNavigate();
  const [collapsed, setCollapsed] = useState(false);

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  const navItems = [
    { to: '/search',    label: 'Search',    icon: Search },
    { to: '/bookmarks', label: 'Bookmarks', icon: Bookmark },
    ...(isAdmin() ? [{ to: '/admin', label: 'Admin', icon: Shield }] : []),
  ];

  return (
    <div className="flex h-screen bg-dark-900 text-gray-100 overflow-hidden">
      {/* Sidebar */}
      <aside className={`
        flex flex-col bg-dark-800 border-r border-dark-600 transition-all duration-300
        ${collapsed ? 'w-16' : 'w-60'}
      `}>
        {/* Logo */}
        <div className="flex items-center gap-3 px-4 py-5 border-b border-dark-600">
          <div className="w-8 h-8 rounded-lg bg-brand-500 flex items-center justify-center flex-shrink-0">
            <Compass className="w-4 h-4 text-white" />
          </div>
          {!collapsed && (
            <span className="font-bold text-lg tracking-tight text-white">
              Trek <span className="text-brand-500">V2</span>
            </span>
          )}
        </div>

        {/* Nav links */}
        <nav className="flex-1 px-2 py-4 space-y-1">
          {navItems.map(({ to, label, icon: Icon }) => (
            <NavLink
              key={to}
              to={to}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-colors
                 ${isActive
                   ? 'bg-brand-500/10 text-brand-400 border border-brand-500/20'
                   : 'text-gray-400 hover:text-gray-100 hover:bg-dark-700'}`
              }
            >
              <Icon className="w-4 h-4 flex-shrink-0" />
              {!collapsed && label}
            </NavLink>
          ))}
        </nav>

        {/* User + Logout */}
        <div className="px-2 py-4 border-t border-dark-600 space-y-1">
          {!collapsed && (
            <div className="px-3 py-2 text-xs text-gray-500 truncate">
              <div className="text-gray-300 font-medium truncate">{user?.username}</div>
              <div className="truncate">{user?.email}</div>
            </div>
          )}
          <button
            onClick={handleLogout}
            className="w-full flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm
                       text-gray-400 hover:text-red-400 hover:bg-red-500/10 transition-colors"
          >
            <LogOut className="w-4 h-4 flex-shrink-0" />
            {!collapsed && 'Log out'}
          </button>
        </div>

        {/* Collapse toggle */}
        <button
          onClick={() => setCollapsed(!collapsed)}
          className="absolute bottom-24 -right-3 w-6 h-6 bg-dark-600 border border-dark-500
                     rounded-full flex items-center justify-center hover:bg-dark-500 transition-colors"
          style={{ marginLeft: collapsed ? '52px' : '228px' }}
        >
          {collapsed
            ? <ChevronRight className="w-3 h-3 text-gray-400" />
            : <ChevronLeft  className="w-3 h-3 text-gray-400" />}
        </button>
      </aside>

      {/* Main content */}
      <main className="flex-1 overflow-auto">
        <Outlet />
      </main>
    </div>
  );
}
