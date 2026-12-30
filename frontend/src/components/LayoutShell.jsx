import { Link, NavLink, useNavigate } from "react-router-dom";
import {
  Database,
  Lock,
  LogOut,
  ShieldAlert,
  ShieldCheck,
  Store,
  Truck,
  User,
  Wine,
} from "lucide-react";
import { useAuth } from "../context/AuthContext";

const PORTAL_LINKS = [
  { to: "/", label: "Hub & Auth", icon: Wine, role: null },
  { to: "/customer", label: "Customer", icon: User, role: "ROLE_CUSTOMER" },
  { to: "/shop", label: "Shop Owner", icon: Store, role: "ROLE_SHOP_OWNER" },
  { to: "/partner", label: "Delivery Partner", icon: Truck, role: "ROLE_DELIVERY_PARTNER" },
  { to: "/admin", label: "Admin", icon: ShieldCheck, role: "ROLE_ADMIN" },
];

export default function LayoutShell({ children }) {
  const { user, systemStatus, systemError, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/");
  };

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 flex flex-col">
      {/* Compliance & Simulation Guard Banner */}
      <div className="bg-amber-950/60 border-b border-amber-500/30 px-4 py-2 text-xs text-amber-200">
        <div className="max-w-7xl mx-auto flex flex-wrap items-center justify-between gap-2">
          <div className="flex items-center gap-2">
            <ShieldAlert className="w-4 h-4 text-amber-400 shrink-0" />
            <span>
              <strong>SIMULATION MODE ACTIVE</strong> — Real-world alcohol sales, live payments,
              and live deliveries are locked until state, district, shop, product, permit, and
              delivery permissions are legally verified.
            </span>
          </div>
          <div className="flex items-center gap-3 text-[11px] font-medium">
            <span className="inline-flex items-center gap-1 rounded-full bg-slate-900/90 border border-amber-500/30 px-2.5 py-0.5 text-amber-300">
              <Lock className="w-3 h-3" />
              Real Commerce: {systemStatus?.realCommerceEnabled ? "ENABLED" : "DISABLED"}
            </span>
            <span
              className={`inline-flex items-center gap-1 rounded-full px-2.5 py-0.5 border ${
                systemStatus?.databaseConnected
                  ? "bg-emerald-950/70 border-emerald-500/30 text-emerald-300"
                  : "bg-rose-950/70 border-rose-500/30 text-rose-300"
              }`}
            >
              <Database className="w-3 h-3" />
              {systemStatus?.databaseConnected
                ? `PostgreSQL Connected (${systemStatus.databaseTableCount} tables)`
                : systemError
                ? "API Offline"
                : "PostgreSQL Pending"}
            </span>
          </div>
        </div>
      </div>

      {/* Header */}
      <header className="border-b border-slate-800/80 bg-slate-900/70 backdrop-blur sticky top-0 z-30">
        <div className="max-w-7xl mx-auto px-4 py-3 flex flex-wrap items-center justify-between gap-4">
          <Link to="/" className="flex items-center gap-2.5">
            <div className="w-9 h-9 rounded-xl bg-gradient-to-br from-amber-400 to-amber-600 flex items-center justify-center text-slate-950 font-bold shadow-lg shadow-amber-500/20">
              <Wine className="w-5 h-5" />
            </div>
            <div>
              <div className="font-bold tracking-tight text-lg leading-none text-white">
                SipKart
              </div>
              <div className="text-[11px] text-slate-400 mt-0.5">
                {systemStatus?.currentPhase || "Phase 1 & 2 • Foundation & Auth"}
              </div>
            </div>
          </Link>

          <nav className="flex flex-wrap items-center gap-1.5">
            {PORTAL_LINKS.map(({ to, label, icon: Icon, role }) => {
              const hasAccess = !role || user?.roles?.includes(role);
              return (
                <NavLink
                  key={to}
                  to={to}
                  end={to === "/"}
                  className={({ isActive }) =>
                    `inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-medium transition ${
                      isActive
                        ? "bg-amber-500 text-slate-950 shadow"
                        : hasAccess
                        ? "text-slate-300 hover:text-white hover:bg-slate-800"
                        : "text-slate-500 hover:text-slate-300 hover:bg-slate-900"
                    }`
                  }
                >
                  <Icon className="w-3.5 h-3.5" />
                  {label}
                </NavLink>
              );
            })}
          </nav>

          <div className="flex items-center gap-3">
            {user ? (
              <div className="flex items-center gap-2.5">
                <div className="text-right hidden sm:block">
                  <div className="text-xs font-semibold text-white">{user.fullName}</div>
                  <div className="text-[11px] text-amber-400">
                    {user.roles?.join(", ").replaceAll("ROLE_", "")}
                  </div>
                </div>
                <button
                  onClick={handleLogout}
                  className="inline-flex items-center gap-1.5 rounded-lg border border-slate-700 bg-slate-800/80 px-3 py-1.5 text-xs font-medium text-slate-200 hover:bg-slate-700 transition cursor-pointer"
                >
                  <LogOut className="w-3.5 h-3.5" />
                  Sign out
                </button>
              </div>
            ) : (
              <span className="text-xs text-slate-400 bg-slate-800/70 border border-slate-700 rounded-lg px-3 py-1.5">
                Not signed in
              </span>
            )}
          </div>
        </div>
      </header>

      <main className="flex-1 max-w-7xl w-full mx-auto px-4 py-8">{children}</main>

      <footer className="border-t border-slate-800/70 py-4 px-4 text-xs text-slate-500">
        <div className="max-w-7xl mx-auto flex flex-wrap justify-between gap-2">
          <span>SipKart • Multi-Vendor Smart Liquor Ordering & Delivery Management System</span>
          <span>Spring Boot 3.5 + PostgreSQL 18 (Flyway) + React 18</span>
        </div>
      </footer>
    </div>
  );
}
