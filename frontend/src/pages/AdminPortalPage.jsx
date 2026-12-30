import { useCallback, useEffect, useState } from "react";
import { Activity, Database, Lock, ShieldCheck, Users } from "lucide-react";
import { sipkartApi } from "../api/client";

export default function AdminPortalPage() {
  const [overview, setOverview] = useState(null);
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [updatingId, setUpdatingId] = useState(null);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [ov, userList] = await Promise.all([
        sipkartApi.getAdminOverview(),
        sipkartApi.getAdminUsers(),
      ]);
      setOverview(ov);
      setUsers(userList);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const handleStatusChange = async (userId, nextStatus) => {
    setUpdatingId(userId);
    setError(null);
    try {
      await sipkartApi.updateUserStatus(userId, nextStatus);
      await loadData();
    } catch (err) {
      setError(err.message);
    } finally {
      setUpdatingId(null);
    }
  };

  if (loading && !overview) {
    return <div className="text-sm text-slate-400">Loading Admin Control Panel...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white">Admin Compliance & Control Panel</h1>
          <p className="text-sm text-slate-400">
            Centralized user directory, PostgreSQL schema telemetry, and audit trail
          </p>
        </div>
        <span className="inline-flex items-center gap-1.5 rounded-full border border-amber-500/40 bg-amber-500/10 px-3 py-1 text-xs font-medium text-amber-300">
          <Lock className="w-3.5 h-3.5" />
          Real Commerce Locked Until Legally Verified
        </span>
      </div>

      {error && (
        <div className="rounded-xl border border-rose-500/40 bg-rose-950/30 p-3.5 text-xs text-rose-200">
          {error}
        </div>
      )}

      {overview && (
        <div className="grid grid-cols-2 lg:grid-cols-5 gap-3">
          {[
            { label: "Total Users", value: overview.totalUsers, icon: Users },
            { label: "Customers", value: overview.totalCustomers, icon: Users },
            { label: "Shop Owners", value: overview.totalShopOwners, icon: ShieldCheck },
            { label: "Partners", value: overview.totalPartners, icon: Activity },
            { label: "PostgreSQL Tables", value: overview.databaseTableCount, icon: Database },
          ].map(({ label, value, icon: Icon }) => (
            <div
              key={label}
              className="rounded-2xl border border-slate-800 bg-slate-900/70 p-4 space-y-1"
            >
              <div className="flex items-center justify-between text-xs text-slate-400">
                <span>{label}</span>
                <Icon className="w-4 h-4 text-amber-400" />
              </div>
              <div className="text-2xl font-bold text-white">{value}</div>
            </div>
          ))}
        </div>
      )}

      {/* Users Table */}
      <div className="rounded-2xl border border-slate-800 bg-slate-900/70 overflow-hidden">
        <div className="px-5 py-4 border-b border-slate-800 flex items-center justify-between">
          <h2 className="text-sm font-semibold text-white">Registered Users & RBAC Roles</h2>
          <span className="text-xs text-slate-400">{users.length} accounts</span>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="bg-slate-950/70 text-slate-400 uppercase text-[11px]">
              <tr>
                <th className="px-5 py-3">User</th>
                <th className="px-5 py-3">Mobile / Email</th>
                <th className="px-5 py-3">Roles</th>
                <th className="px-5 py-3">OTP Verified</th>
                <th className="px-5 py-3">Status</th>
                <th className="px-5 py-3">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800/80">
              {users.map((u) => (
                <tr key={u.userId} className="hover:bg-slate-800/30">
                  <td className="px-5 py-3.5 font-medium text-white">
                    #{u.userId} {u.fullName}
                  </td>
                  <td className="px-5 py-3.5 text-slate-300">
                    <div>{u.mobile}</div>
                    <div className="text-[11px] text-slate-500">{u.email || "—"}</div>
                  </td>
                  <td className="px-5 py-3.5">
                    {u.roles.map((r) => (
                      <span
                        key={r}
                        className="inline-block rounded-md bg-amber-500/10 border border-amber-500/30 px-2 py-0.5 text-[11px] font-mono text-amber-300 mr-1"
                      >
                        {r.replace("ROLE_", "")}
                      </span>
                    ))}
                  </td>
                  <td className="px-5 py-3.5">
                    <span
                      className={
                        u.mobileVerified ? "text-emerald-400 font-medium" : "text-slate-400"
                      }
                    >
                      {u.mobileVerified ? "Verified" : "Pending"}
                    </span>
                  </td>
                  <td className="px-5 py-3.5">
                    <span
                      className={`rounded-full px-2.5 py-0.5 text-[11px] font-medium ${
                        u.accountStatus === "ACTIVE"
                          ? "bg-emerald-500/15 text-emerald-300"
                          : "bg-rose-500/15 text-rose-300"
                      }`}
                    >
                      {u.accountStatus}
                    </span>
                  </td>
                  <td className="px-5 py-3.5">
                    <select
                      disabled={updatingId === u.userId}
                      value={u.accountStatus}
                      onChange={(e) => handleStatusChange(u.userId, e.target.value)}
                      className="rounded-lg border border-slate-700 bg-slate-950 px-2.5 py-1 text-xs text-white focus:border-amber-500 focus:outline-none"
                    >
                      <option value="ACTIVE">ACTIVE</option>
                      <option value="PENDING">PENDING</option>
                      <option value="SUSPENDED">SUSPENDED</option>
                      <option value="DISABLED">DISABLED</option>
                    </select>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Audit Log Stream */}
      {overview?.recentAuditLogs && (
        <div className="rounded-2xl border border-slate-800 bg-slate-900/70 p-5 space-y-3">
          <h2 className="text-sm font-semibold text-white">Recent Security & Audit Events</h2>
          {overview.recentAuditLogs.length === 0 ? (
            <div className="text-xs text-slate-400">No audit events recorded yet.</div>
          ) : (
            <div className="space-y-2">
              {overview.recentAuditLogs.map((log) => (
                <div
                  key={log.auditId}
                  className="flex flex-wrap items-center justify-between gap-2 rounded-xl border border-slate-800 bg-slate-950/60 px-3.5 py-2.5 text-xs"
                >
                  <div>
                    <span className="font-mono text-amber-300 mr-2">{log.action}</span>
                    <span className="text-slate-300">{log.details}</span>
                  </div>
                  <span className="text-[11px] text-slate-500">
                    Actor #{log.actorUserId ?? "system"} • {new Date(log.createdAt).toLocaleString()}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  );
}
