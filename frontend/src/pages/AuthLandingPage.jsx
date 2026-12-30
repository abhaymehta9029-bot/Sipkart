import { useState } from "react";
import { useNavigate } from "react-router-dom";
import {
  CheckCircle2,
  KeyRound,
  Lock,
  Phone,
  ShieldCheck,
  Sparkles,
  Store,
  Truck,
  User,
} from "lucide-react";
import { sipkartApi } from "../api/client";
import { getPrimaryPortalPath, useAuth } from "../context/AuthContext";

const DEMO_ACCOUNTS = [
  { label: "Customer (Sim)", identifier: "9000000002", role: "ROLE_CUSTOMER", icon: User },
  { label: "Shop Owner (Sim)", identifier: "9000000003", role: "ROLE_SHOP_OWNER", icon: Store },
  { label: "Partner (Sim)", identifier: "9000000004", role: "ROLE_DELIVERY_PARTNER", icon: Truck },
  { label: "Admin (Sim)", identifier: "9000000001", role: "ROLE_ADMIN", icon: ShieldCheck },
];

const ROADMAP = [
  { phase: "Phase 1", title: "Project Setup", status: "COMPLETED", desc: "Spring Boot 3.5, React + Vite + Tailwind, PostgreSQL 18 config" },
  { phase: "Phase 2", title: "Database & Auth", status: "COMPLETED", desc: "37 Flyway tables, JWT + OTP auth, 4-role RBAC" },
  { phase: "Phase 3", title: "Location & Compliance", status: "NEXT", desc: "State/District/PIN rules, Dry days, Age & Permit check" },
  { phase: "Phase 4", title: "Shop & Inventory", status: "PLANNED", desc: "Excise licenses, catalog, stock & reservation locking" },
  { phase: "Phase 5", title: "Customer & Orders", status: "PLANNED", desc: "Option A / Option B automatic shop matching & checkout" },
  { phase: "Phase 6", title: "Delivery Routing", status: "PLANNED", desc: "Single partner multi-stop pickup sequence & OTP handover" },
  { phase: "Phase 7", title: "Admin & Settlements", status: "PLANNED", desc: "Payment sandbox, refunds, shop/partner settlements" },
  { phase: "Phase 8", title: "Testing & Deployment", status: "PLANNED", desc: "Security audit, integration suite & cloud rollout" },
];

export default function AuthLandingPage() {
  const { user, systemStatus, establishSession } = useAuth();
  const navigate = useNavigate();

  const [mode, setMode] = useState("login"); // "login" | "otp" | "register"
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [info, setInfo] = useState(null);

  // Password login state
  const [identifier, setIdentifier] = useState("");
  const [password, setPassword] = useState("");

  // OTP state
  const [otpMobile, setOtpMobile] = useState("");
  const [otpCode, setOtpCode] = useState("");
  const [otpRequested, setOtpRequested] = useState(false);
  const [simulatedOtpPreview, setSimulatedOtpPreview] = useState(null);

  // Register state
  const [regForm, setRegForm] = useState({
    fullName: "",
    mobile: "",
    email: "",
    password: "",
    role: "CUSTOMER",
    dateOfBirth: "1997-01-15",
  });

  const handlePasswordLogin = async (e) => {
    e.preventDefault();
    setError(null);
    setInfo(null);
    setLoading(true);
    try {
      const auth = await sipkartApi.login({ identifier, password });
      establishSession(auth);
      navigate(getPrimaryPortalPath(auth.user.roles));
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleDemoFill = (demoIdentifier) => {
    setMode("login");
    setIdentifier(demoIdentifier);
    setPassword("SipKart@2026");
    setError(null);
    setInfo("Demo simulation credentials filled. Click Sign In to authenticate against PostgreSQL.");
  };

  const handleRequestOtp = async () => {
    setError(null);
    setInfo(null);
    setLoading(true);
    try {
      const res = await sipkartApi.requestOtp({ mobile: otpMobile, purpose: "LOGIN" });
      setOtpRequested(true);
      setSimulatedOtpPreview(res.simulatedOtp || null);
      setInfo(res.notice);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleVerifyOtp = async (e) => {
    e.preventDefault();
    setError(null);
    setInfo(null);
    setLoading(true);
    try {
      const res = await sipkartApi.verifyOtp({
        mobile: otpMobile,
        purpose: "LOGIN",
        otp: otpCode,
      });
      if (res.auth) {
        establishSession(res.auth);
        navigate(getPrimaryPortalPath(res.auth.user.roles));
      } else {
        setInfo(res.message);
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    setError(null);
    setInfo(null);
    setLoading(true);
    try {
      const payload = {
        ...regForm,
        email: regForm.email.trim() || null,
        dateOfBirth: regForm.role === "CUSTOMER" && regForm.dateOfBirth ? regForm.dateOfBirth : null,
      };
      const auth = await sipkartApi.register(payload);
      establishSession(auth);
      navigate(getPrimaryPortalPath(auth.user.roles));
    } catch (err) {
      if (err.fieldErrors) {
        const joined = Object.entries(err.fieldErrors)
          .map(([k, v]) => `${k}: ${v}`)
          .join(" • ");
        setError(joined);
      } else {
        setError(err.message);
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 items-start">
      {/* Left column: Architecture, Compliance Gate & Roadmap */}
      <div className="lg:col-span-7 space-y-6">
        <div className="rounded-2xl border border-slate-800 bg-gradient-to-br from-slate-900 via-slate-900 to-amber-950/20 p-6 sm:p-8 space-y-4">
          <div className="inline-flex items-center gap-2 rounded-full bg-amber-500/10 border border-amber-500/30 px-3 py-1 text-xs font-medium text-amber-300">
            <Sparkles className="w-3.5 h-3.5" />
            Phase 1 & 2 Foundation • Centralized PostgreSQL + Spring Security JWT
          </div>
          <h1 className="text-3xl sm:text-4xl font-bold tracking-tight text-white">
            SipKart Smart Liquor Ordering & Multi-Shop Delivery
          </h1>
          <p className="text-sm sm:text-base text-slate-300 leading-relaxed">
            A multi-vendor platform connecting <strong>Customers</strong>,{" "}
            <strong>Licensed Shops</strong>, <strong>Delivery Partners</strong>, and{" "}
            <strong>Compliance Admins</strong> to one centralized PostgreSQL database and Spring
            Boot API — supporting single-shop (Option A) and single-partner multi-shop pickup
            routes (Option B).
          </p>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-3 pt-2">
            <div className="rounded-xl border border-slate-800 bg-slate-950/60 p-3.5">
              <div className="text-xs text-slate-400">PostgreSQL Schema</div>
              <div className="text-lg font-bold text-white mt-0.5">
                {systemStatus?.databaseTableCount ?? 37} Tables
              </div>
              <div className="text-[11px] text-emerald-400">Flyway V1–V5 managed</div>
            </div>
            <div className="rounded-xl border border-slate-800 bg-slate-950/60 p-3.5">
              <div className="text-xs text-slate-400">Legal Guardrail</div>
              <div className="text-lg font-bold text-amber-300 mt-0.5">Simulation Only</div>
              <div className="text-[11px] text-slate-400">Real sales & payments locked</div>
            </div>
            <div className="rounded-xl border border-slate-800 bg-slate-950/60 p-3.5">
              <div className="text-xs text-slate-400">Role Portals</div>
              <div className="text-lg font-bold text-white mt-0.5">4 Unified Apps</div>
              <div className="text-[11px] text-slate-400">JWT + Method RBAC</div>
            </div>
          </div>
        </div>

        {/* Roadmap Progress */}
        <div className="rounded-2xl border border-slate-800 bg-slate-900/60 p-6 space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-base font-semibold text-white">8-Phase Delivery Roadmap</h2>
            <span className="text-xs text-amber-300 font-medium">2 of 8 Phases Active</span>
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            {ROADMAP.map((item) => (
              <div
                key={item.phase}
                className={`rounded-xl border p-3.5 ${
                  item.status === "COMPLETED"
                    ? "border-emerald-500/30 bg-emerald-950/20"
                    : item.status === "NEXT"
                    ? "border-amber-500/30 bg-amber-950/20"
                    : "border-slate-800 bg-slate-950/40"
                }`}
              >
                <div className="flex items-center justify-between gap-2">
                  <span className="text-xs font-semibold text-slate-200">
                    {item.phase}: {item.title}
                  </span>
                  {item.status === "COMPLETED" ? (
                    <span className="inline-flex items-center gap-1 text-[10px] font-semibold text-emerald-300 bg-emerald-500/10 px-2 py-0.5 rounded-full">
                      <CheckCircle2 className="w-3 h-3" /> Ready
                    </span>
                  ) : (
                    <span className="text-[10px] font-medium text-slate-400 bg-slate-800 px-2 py-0.5 rounded-full">
                      {item.status}
                    </span>
                  )}
                </div>
                <p className="text-xs text-slate-400 mt-1.5">{item.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Right column: Auth / Active Session Card */}
      <div className="lg:col-span-5">
        <div className="rounded-2xl border border-slate-800 bg-slate-900/80 p-6 shadow-xl space-y-5">
          {user ? (
            <div className="space-y-4">
              <div className="flex items-center gap-3">
                <div className="w-11 h-11 rounded-xl bg-emerald-500/15 border border-emerald-500/30 text-emerald-400 flex items-center justify-center">
                  <CheckCircle2 className="w-6 h-6" />
                </div>
                <div>
                  <h2 className="text-lg font-semibold text-white">Signed In as {user.fullName}</h2>
                  <p className="text-xs text-slate-400">
                    {user.mobile} {user.email ? `• ${user.email}` : ""}
                  </p>
                </div>
              </div>
              <div className="rounded-xl border border-slate-800 bg-slate-950/60 p-4 text-xs space-y-1.5">
                <div className="flex justify-between">
                  <span className="text-slate-400">Assigned Role</span>
                  <span className="text-amber-300 font-mono">{user.roles?.join(", ")}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-400">Account Status</span>
                  <span className="text-emerald-300">{user.accountStatus}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-400">Mobile Verified</span>
                  <span>{user.mobileVerified ? "Yes" : "Pending OTP"}</span>
                </div>
              </div>
              <button
                onClick={() => navigate(getPrimaryPortalPath(user.roles))}
                className="w-full rounded-xl bg-amber-500 py-2.5 text-sm font-semibold text-slate-950 hover:bg-amber-400 transition cursor-pointer"
              >
                Open My Portal
              </button>
            </div>
          ) : (
            <>
              <div className="grid grid-cols-3 gap-1 rounded-xl bg-slate-950 p-1 border border-slate-800">
                {[
                  { id: "login", label: "Password", icon: KeyRound },
                  { id: "otp", label: "Mobile OTP", icon: Phone },
                  { id: "register", label: "Register", icon: User },
                ].map(({ id, label, icon: Icon }) => (
                  <button
                    key={id}
                    type="button"
                    onClick={() => {
                      setMode(id);
                      setError(null);
                      setInfo(null);
                    }}
                    className={`flex items-center justify-center gap-1.5 py-2 rounded-lg text-xs font-medium transition cursor-pointer ${
                      mode === id
                        ? "bg-amber-500 text-slate-950 font-semibold"
                        : "text-slate-400 hover:text-white"
                    }`}
                  >
                    <Icon className="w-3.5 h-3.5" />
                    {label}
                  </button>
                ))}
              </div>

              {error && (
                <div className="rounded-xl border border-rose-500/40 bg-rose-950/40 px-3.5 py-2.5 text-xs text-rose-200">
                  {error}
                </div>
              )}

              {info && (
                <div className="rounded-xl border border-emerald-500/40 bg-emerald-950/30 px-3.5 py-2.5 text-xs text-emerald-200">
                  {info}
                </div>
              )}

              {mode === "login" && (
                <form onSubmit={handlePasswordLogin} className="space-y-4">
                  <div>
                    <label className="block text-xs font-medium text-slate-300 mb-1.5">
                      Mobile Number or Email
                    </label>
                    <input
                      type="text"
                      required
                      value={identifier}
                      onChange={(e) => setIdentifier(e.target.value)}
                      placeholder="9000000002 or customer@sipkart.local"
                      className="w-full rounded-xl border border-slate-700 bg-slate-950 px-3.5 py-2.5 text-sm text-white placeholder-slate-500 focus:border-amber-500 focus:outline-none"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-medium text-slate-300 mb-1.5">
                      Password
                    </label>
                    <input
                      type="password"
                      required
                      value={password}
                      onChange={(e) => setPassword(e.target.value)}
                      placeholder="••••••••"
                      className="w-full rounded-xl border border-slate-700 bg-slate-950 px-3.5 py-2.5 text-sm text-white placeholder-slate-500 focus:border-amber-500 focus:outline-none"
                    />
                  </div>
                  <button
                    type="submit"
                    disabled={loading}
                    className="w-full rounded-xl bg-amber-500 py-2.5 text-sm font-semibold text-slate-950 hover:bg-amber-400 disabled:opacity-50 transition cursor-pointer"
                  >
                    {loading ? "Authenticating..." : "Sign In"}
                  </button>

                  <div className="pt-3 border-t border-slate-800 space-y-2">
                    <div className="text-[11px] font-medium text-slate-400">
                      Simulation Demo Accounts (password: <code className="text-amber-300">SipKart@2026</code>)
                    </div>
                    <div className="grid grid-cols-2 gap-2">
                      {DEMO_ACCOUNTS.map(({ label, identifier: id, icon: Icon }) => (
                        <button
                          key={id}
                          type="button"
                          onClick={() => handleDemoFill(id)}
                          className="flex items-center gap-1.5 rounded-lg border border-slate-700/80 bg-slate-950/70 px-2.5 py-2 text-xs text-slate-300 hover:border-amber-500/50 hover:text-white transition cursor-pointer"
                        >
                          <Icon className="w-3.5 h-3.5 text-amber-400 shrink-0" />
                          <span className="truncate">{label}</span>
                        </button>
                      ))}
                    </div>
                  </div>
                </form>
              )}

              {mode === "otp" && (
                <form onSubmit={handleVerifyOtp} className="space-y-4">
                  <div>
                    <label className="block text-xs font-medium text-slate-300 mb-1.5">
                      Registered Mobile Number
                    </label>
                    <div className="flex gap-2">
                      <input
                        type="text"
                        required
                        value={otpMobile}
                        onChange={(e) => setOtpMobile(e.target.value)}
                        placeholder="9000000002"
                        className="flex-1 rounded-xl border border-slate-700 bg-slate-950 px-3.5 py-2.5 text-sm text-white placeholder-slate-500 focus:border-amber-500 focus:outline-none"
                      />
                      <button
                        type="button"
                        disabled={loading || !otpMobile}
                        onClick={handleRequestOtp}
                        className="rounded-xl border border-amber-500/40 bg-amber-500/15 px-3.5 py-2.5 text-xs font-semibold text-amber-300 hover:bg-amber-500/25 disabled:opacity-50 transition cursor-pointer"
                      >
                        Request OTP
                      </button>
                    </div>
                  </div>

                  {simulatedOtpPreview && (
                    <div className="rounded-xl border border-amber-500/40 bg-amber-950/30 p-3 text-xs text-amber-200 flex items-center justify-between">
                      <span>Simulated OTP (dev test):</span>
                      <button
                        type="button"
                        onClick={() => setOtpCode(simulatedOtpPreview)}
                        className="font-mono text-sm font-bold text-amber-300 underline cursor-pointer"
                      >
                        {simulatedOtpPreview} (Auto-fill)
                      </button>
                    </div>
                  )}

                  {otpRequested && (
                    <>
                      <div>
                        <label className="block text-xs font-medium text-slate-300 mb-1.5">
                          6-Digit OTP
                        </label>
                        <input
                          type="text"
                          required
                          maxLength={6}
                          value={otpCode}
                          onChange={(e) => setOtpCode(e.target.value)}
                          placeholder="123456"
                          className="w-full rounded-xl border border-slate-700 bg-slate-950 px-3.5 py-2.5 text-sm font-mono text-white placeholder-slate-500 focus:border-amber-500 focus:outline-none"
                        />
                      </div>
                      <button
                        type="submit"
                        disabled={loading}
                        className="w-full rounded-xl bg-amber-500 py-2.5 text-sm font-semibold text-slate-950 hover:bg-amber-400 disabled:opacity-50 transition cursor-pointer"
                      >
                        {loading ? "Verifying..." : "Verify OTP & Sign In"}
                      </button>
                    </>
                  )}
                </form>
              )}

              {mode === "register" && (
                <form onSubmit={handleRegister} className="space-y-3.5">
                  <div>
                    <label className="block text-xs font-medium text-slate-300 mb-1">
                      Account Role
                    </label>
                    <select
                      value={regForm.role}
                      onChange={(e) => setRegForm({ ...regForm, role: e.target.value })}
                      className="w-full rounded-xl border border-slate-700 bg-slate-950 px-3.5 py-2.5 text-sm text-white focus:border-amber-500 focus:outline-none"
                    >
                      <option value="CUSTOMER">Customer</option>
                      <option value="SHOP_OWNER">Shop Owner</option>
                      <option value="DELIVERY_PARTNER">Delivery Partner</option>
                    </select>
                    <p className="text-[11px] text-slate-500 mt-1 inline-flex items-center gap-1">
                      <Lock className="w-3 h-3" /> Admin roles cannot be self-registered.
                    </p>
                  </div>

                  <div>
                    <label className="block text-xs font-medium text-slate-300 mb-1">
                      Full Name
                    </label>
                    <input
                      type="text"
                      required
                      value={regForm.fullName}
                      onChange={(e) => setRegForm({ ...regForm, fullName: e.target.value })}
                      placeholder="Riya Sharma"
                      className="w-full rounded-xl border border-slate-700 bg-slate-950 px-3.5 py-2 text-sm text-white focus:border-amber-500 focus:outline-none"
                    />
                  </div>

                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                    <div>
                      <label className="block text-xs font-medium text-slate-300 mb-1">
                        Mobile (10-15 digits)
                      </label>
                      <input
                        type="text"
                        required
                        value={regForm.mobile}
                        onChange={(e) => setRegForm({ ...regForm, mobile: e.target.value })}
                        placeholder="9876543210"
                        className="w-full rounded-xl border border-slate-700 bg-slate-950 px-3.5 py-2 text-sm text-white focus:border-amber-500 focus:outline-none"
                      />
                    </div>
                    <div>
                      <label className="block text-xs font-medium text-slate-300 mb-1">
                        Email (Optional)
                      </label>
                      <input
                        type="email"
                        value={regForm.email}
                        onChange={(e) => setRegForm({ ...regForm, email: e.target.value })}
                        placeholder="riya@example.com"
                        className="w-full rounded-xl border border-slate-700 bg-slate-950 px-3.5 py-2 text-sm text-white focus:border-amber-500 focus:outline-none"
                      />
                    </div>
                  </div>

                  {regForm.role === "CUSTOMER" && (
                    <div>
                      <label className="block text-xs font-medium text-slate-300 mb-1">
                        Date of Birth (Age Eligibility Check)
                      </label>
                      <input
                        type="date"
                        value={regForm.dateOfBirth}
                        onChange={(e) => setRegForm({ ...regForm, dateOfBirth: e.target.value })}
                        className="w-full rounded-xl border border-slate-700 bg-slate-950 px-3.5 py-2 text-sm text-white focus:border-amber-500 focus:outline-none"
                      />
                    </div>
                  )}

                  <div>
                    <label className="block text-xs font-medium text-slate-300 mb-1">
                      Password (min 8 chars)
                    </label>
                    <input
                      type="password"
                      required
                      minLength={8}
                      value={regForm.password}
                      onChange={(e) => setRegForm({ ...regForm, password: e.target.value })}
                      placeholder="Strong password"
                      className="w-full rounded-xl border border-slate-700 bg-slate-950 px-3.5 py-2 text-sm text-white focus:border-amber-500 focus:outline-none"
                    />
                  </div>

                  <button
                    type="submit"
                    disabled={loading}
                    className="w-full rounded-xl bg-amber-500 py-2.5 text-sm font-semibold text-slate-950 hover:bg-amber-400 disabled:opacity-50 transition cursor-pointer"
                  >
                    {loading ? "Creating Account..." : "Create SipKart Account"}
                  </button>
                </form>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
}
