import { useEffect, useState } from "react";
import { CheckCircle2, Navigation, ShieldCheck, Truck } from "lucide-react";
import { sipkartApi } from "../api/client";

export default function PartnerPortalPage() {
  const [partner, setPartner] = useState(null);
  const [form, setForm] = useState({ vehicleType: "", vehicleNumber: "", licenseNumber: "" });
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    sipkartApi
      .getPartnerOverview()
      .then((data) => {
        setPartner(data);
        setForm({
          vehicleType: data.vehicleType || "",
          vehicleNumber: data.vehicleNumber || "",
          licenseNumber: data.licenseNumber || "",
        });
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
      const updated = await sipkartApi.updatePartnerProfile(form);
      setPartner(updated);
      setMessage("Partner vehicle & license metadata saved to PostgreSQL.");
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  if (loading) {
    return <div className="text-sm text-slate-400">Loading Delivery Partner Portal...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-white">Delivery Partner Portal</h1>
          <p className="text-sm text-slate-400">
            Single-partner multi-shop pickup routing & verification
          </p>
        </div>
        {partner && (
          <div className="flex items-center gap-2 text-xs">
            <span className="rounded-full border border-slate-700 bg-slate-900 px-3 py-1 text-slate-300">
              Verification: <strong className="text-amber-300">{partner.verificationStatus}</strong>
            </span>
            <span className="rounded-full border border-slate-700 bg-slate-900 px-3 py-1 text-slate-300">
              Availability: <strong className="text-slate-200">{partner.availabilityStatus}</strong>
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
          <div className="flex items-center gap-2 font-semibold text-white">
            <Truck className="w-5 h-5 text-amber-400" />
            Vehicle & Driver Credentials
          </div>

          <div>
            <label className="block text-xs font-medium text-slate-300 mb-1">Vehicle Type</label>
            <input
              type="text"
              value={form.vehicleType}
              onChange={(e) => setForm({ ...form, vehicleType: e.target.value })}
              placeholder="Two-Wheeler (Simulated)"
              className="w-full rounded-xl border border-slate-700 bg-slate-950 px-3.5 py-2.5 text-sm text-white focus:border-amber-500 focus:outline-none"
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">
                Vehicle Registration
              </label>
              <input
                type="text"
                value={form.vehicleNumber}
                onChange={(e) => setForm({ ...form, vehicleNumber: e.target.value })}
                placeholder="MH01SIM2026"
                className="w-full rounded-xl border border-slate-700 bg-slate-950 px-3.5 py-2.5 text-sm text-white uppercase focus:border-amber-500 focus:outline-none"
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">
                Driving License Number
              </label>
              <input
                type="text"
                value={form.licenseNumber}
                onChange={(e) => setForm({ ...form, licenseNumber: e.target.value })}
                placeholder="DL-SIM-2026001"
                className="w-full rounded-xl border border-slate-700 bg-slate-950 px-3.5 py-2.5 text-sm text-white uppercase focus:border-amber-500 focus:outline-none"
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={saving}
            className="rounded-xl bg-amber-500 px-5 py-2.5 text-sm font-semibold text-slate-950 hover:bg-amber-400 disabled:opacity-50 transition cursor-pointer"
          >
            {saving ? "Saving..." : "Save Partner Details"}
          </button>
        </form>

        <div className="lg:col-span-6 rounded-2xl border border-slate-800 bg-slate-900/70 p-6 space-y-4">
          <div className="flex items-center gap-2 font-semibold text-white">
            <Navigation className="w-5 h-5 text-amber-400" />
            Option B Multi-Stop Delivery Sequence (Phase 6)
          </div>
          <p className="text-xs text-slate-400 leading-relaxed">
            Schema tables <code className="text-amber-300">deliveries</code>,{" "}
            <code className="text-amber-300">delivery_stops</code> (linked directly to{" "}
            <code className="text-amber-300">shop_order_id</code> +{" "}
            <code className="text-amber-300">stop_type</code>), and{" "}
            <code className="text-amber-300">delivery_tracking</code> are ready in PostgreSQL:
          </p>
          <div className="space-y-2 text-xs">
            {[
              "1. Accept single delivery assignment (e.g., SK-D1001)",
              "2. Stop 1 (PICKUP): Shop A verification & pickup OTP",
              "3. Stop 2 (PICKUP): Shop B verification & pickup OTP",
              "4. Stop 3 (DESTINATION): Customer age/permit check & handover OTP",
            ].map((step) => (
              <div
                key={step}
                className="flex items-center gap-2 rounded-xl border border-slate-800 bg-slate-950/60 px-3.5 py-2.5 text-slate-300"
              >
                <ShieldCheck className="w-4 h-4 text-amber-400 shrink-0" />
                <span>{step}</span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
