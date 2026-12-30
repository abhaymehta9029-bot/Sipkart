import { useEffect, useState } from "react";
import { Calendar, CheckCircle2, Lock, MapPin, ShoppingBag, UserCheck } from "lucide-react";
import { sipkartApi } from "../api/client";

export default function CustomerPortalPage() {
  const [profile, setProfile] = useState(null);
  const [fullName, setFullName] = useState("");
  const [dateOfBirth, setDateOfBirth] = useState("");
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    sipkartApi
      .getCustomerProfile()
      .then((data) => {
        setProfile(data);
        setFullName(data.fullName || "");
        setDateOfBirth(data.dateOfBirth || "");
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError(null);
    setMessage(null);
    try {
      const updated = await sipkartApi.updateCustomerProfile({
        fullName,
        dateOfBirth: dateOfBirth || null,
      });
      setProfile(updated);
      setMessage("Customer profile and simulated age eligibility updated in PostgreSQL.");
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  if (loading) {
    return <div className="text-sm text-slate-400">Loading Customer Portal...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white">Customer Portal</h1>
          <p className="text-sm text-slate-400">
            Identity, age eligibility, and simulated ordering readiness
          </p>
        </div>
        {profile && (
          <div className="flex items-center gap-2 text-xs">
            <span className="rounded-full border border-slate-700 bg-slate-900 px-3 py-1 text-slate-300">
              ID Verification: <strong className="text-amber-300">{profile.verificationStatus}</strong>
            </span>
            <span className="rounded-full border border-emerald-500/30 bg-emerald-950/30 px-3 py-1 text-emerald-300">
              Eligibility: <strong>{profile.eligibilityStatus}</strong>
            </span>
          </div>
        )}
      </div>

      {error && (
        <div className="rounded-xl border border-rose-500/40 bg-rose-950/30 p-3.5 text-xs text-rose-200">
          {error}
        </div>
      )}
      {message && (
        <div className="rounded-xl border border-emerald-500/40 bg-emerald-950/30 p-3.5 text-xs text-emerald-200 flex items-center gap-2">
          <CheckCircle2 className="w-4 h-4" />
          {message}
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        <form
          onSubmit={handleSave}
          className="lg:col-span-6 rounded-2xl border border-slate-800 bg-slate-900/70 p-6 space-y-4"
        >
          <div className="flex items-center gap-2 text-white font-semibold">
            <UserCheck className="w-5 h-5 text-amber-400" />
            Profile & Simulated Age Check
          </div>

          <div>
            <label className="block text-xs font-medium text-slate-300 mb-1">Full Name</label>
            <input
              type="text"
              required
              value={fullName}
              onChange={(e) => setFullName(e.target.value)}
              className="w-full rounded-xl border border-slate-700 bg-slate-950 px-3.5 py-2.5 text-sm text-white focus:border-amber-500 focus:outline-none"
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Mobile</label>
              <input
                type="text"
                disabled
                value={profile?.mobile || ""}
                className="w-full rounded-xl border border-slate-800 bg-slate-950/50 px-3.5 py-2.5 text-sm text-slate-400"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">
                Date of Birth
              </label>
              <div className="relative">
                <input
                  type="date"
                  value={dateOfBirth}
                  onChange={(e) => setDateOfBirth(e.target.value)}
                  className="w-full rounded-xl border border-slate-700 bg-slate-950 px-3.5 py-2.5 text-sm text-white focus:border-amber-500 focus:outline-none"
                />
              </div>
            </div>
          </div>

          <button
            type="submit"
            disabled={saving}
            className="rounded-xl bg-amber-500 px-5 py-2.5 text-sm font-semibold text-slate-950 hover:bg-amber-400 disabled:opacity-50 transition cursor-pointer"
          >
            {saving ? "Saving..." : "Update Profile & Recheck Age"}
          </button>
        </form>

        <div className="lg:col-span-6 space-y-4">
          <div className="rounded-2xl border border-slate-800 bg-slate-900/70 p-6 space-y-3">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2 font-semibold text-white">
                <MapPin className="w-5 h-5 text-amber-400" />
                Location & Permit Compliance (Phase 3)
              </div>
              <span className="inline-flex items-center gap-1 text-[11px] rounded-full bg-slate-800 px-2.5 py-0.5 text-slate-300">
                <Lock className="w-3 h-3" /> Queued
              </span>
            </div>
            <p className="text-xs text-slate-400 leading-relaxed">
              PostgreSQL tables <code className="text-amber-300">addresses</code>,{" "}
              <code className="text-amber-300">service_areas</code>,{" "}
              <code className="text-amber-300">age_verifications</code>, and{" "}
              <code className="text-amber-300">permits</code> are already migrated. Phase 3 adds
              PIN-code serviceability, dry-day validation, and permit upload APIs.
            </p>
          </div>

          <div className="rounded-2xl border border-slate-800 bg-slate-900/70 p-6 space-y-3">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2 font-semibold text-white">
                <ShoppingBag className="w-5 h-5 text-amber-400" />
                Option A vs Option B Fulfilment Engine (Phase 5)
              </div>
              <span className="inline-flex items-center gap-1 text-[11px] rounded-full bg-slate-800 px-2.5 py-0.5 text-slate-300">
                <Calendar className="w-3 h-3" /> Simulated
              </span>
            </div>
            <p className="text-xs text-slate-400 leading-relaxed">
              Your database schema already enforces traceability from{" "}
              <code className="text-amber-300">order_items</code> to{" "}
              <code className="text-amber-300">shop_order_items</code> and{" "}
              <code className="text-amber-300">inventory_reservations</code>. Real-world checkout
              stays locked until legal approvals are verified.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
