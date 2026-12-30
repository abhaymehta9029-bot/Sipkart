import { useEffect, useState } from "react";
import { CheckCircle2, FileCheck2, Lock, PackageCheck, Store } from "lucide-react";
import { sipkartApi } from "../api/client";

export default function ShopPortalPage() {
  const [overview, setOverview] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    sipkartApi
      .getShopOverview()
      .then(setOverview)
      .catch((err) => setError(err.message));
  }, []);

  if (error) {
    return (
      <div className="rounded-xl border border-rose-500/40 bg-rose-950/30 p-4 text-xs text-rose-200">
        {error}
      </div>
    );
  }

  if (!overview) {
    return <div className="text-sm text-slate-400">Loading Shop Owner Dashboard...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white">Shop Owner Dashboard</h1>
          <p className="text-sm text-slate-400">
            Welcome, {overview.ownerName} ({overview.mobile})
          </p>
        </div>
        <span className="inline-flex items-center gap-1.5 rounded-full border border-amber-500/40 bg-amber-500/10 px-3 py-1 text-xs font-medium text-amber-300">
          <Lock className="w-3.5 h-3.5" />
          Stage: {overview.onboardingStage}
        </span>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="rounded-2xl border border-slate-800 bg-slate-900/70 p-5 space-y-2">
          <Store className="w-5 h-5 text-amber-400" />
          <div className="text-sm font-semibold text-white">Shop Registration</div>
          <p className="text-xs text-slate-400">
            PostgreSQL table <code className="text-amber-300">shops</code> stores coordinates,
            operating hours, and approval status. API wiring arrives in Phase 4.
          </p>
        </div>
        <div className="rounded-2xl border border-slate-800 bg-slate-900/70 p-5 space-y-2">
          <FileCheck2 className="w-5 h-5 text-amber-400" />
          <div className="text-sm font-semibold text-white">Excise License Verification</div>
          <p className="text-xs text-slate-400">
            Shops cannot receive real or simulated production orders until{" "}
            <code className="text-amber-300">shop_licenses</code> and operating status pass legal
            validation.
          </p>
        </div>
        <div className="rounded-2xl border border-slate-800 bg-slate-900/70 p-5 space-y-2">
          <PackageCheck className="w-5 h-5 text-amber-400" />
          <div className="text-sm font-semibold text-white">Stock & Reservation Locking</div>
          <p className="text-xs text-slate-400">
            <code className="text-amber-300">shop_inventory</code> includes optimistic{" "}
            <code className="text-amber-300">version</code> locking and non-negative quantity
            constraints.
          </p>
        </div>
      </div>

      <div className="rounded-2xl border border-slate-800 bg-slate-900/70 p-6 space-y-3">
        <h2 className="text-sm font-semibold text-white">Shop Onboarding Milestones</h2>
        <ul className="space-y-2">
          {overview.milestones.map((item) => (
            <li key={item} className="flex items-start gap-2 text-xs text-slate-300">
              <CheckCircle2 className="w-4 h-4 text-emerald-400 shrink-0 mt-0.5" />
              <span>{item}</span>
            </li>
          ))}
        </ul>
      </div>
    </div>
  );
}
