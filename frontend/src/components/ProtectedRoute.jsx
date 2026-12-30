import { Link } from "react-router-dom";
import { ShieldAlert, Lock } from "lucide-react";
import { getPrimaryPortalPath, useAuth } from "../context/AuthContext";

export default function ProtectedRoute({ requiredRole, children }) {
  const { user, initializing } = useAuth();

  if (initializing) {
    return (
      <div className="rounded-2xl border border-slate-800 bg-slate-900/60 p-10 text-center text-sm text-slate-400">
        Verifying your SipKart session...
      </div>
    );
  }

  if (!user) {
    return (
      <div className="max-w-lg mx-auto rounded-2xl border border-slate-800 bg-slate-900/70 p-8 text-center space-y-4">
        <div className="w-12 h-12 rounded-xl bg-amber-500/15 border border-amber-500/30 text-amber-400 flex items-center justify-center mx-auto">
          <Lock className="w-6 h-6" />
        </div>
        <h2 className="text-xl font-semibold text-white">Authentication Required</h2>
        <p className="text-sm text-slate-400">
          Please sign in on the Hub to access the{" "}
          <span className="text-amber-300 font-medium">
            {requiredRole.replace("ROLE_", "").replace("_", " ")}
          </span>{" "}
          portal.
        </p>
        <Link
          to="/"
          className="inline-flex items-center justify-center rounded-xl bg-amber-500 px-5 py-2.5 text-sm font-semibold text-slate-950 hover:bg-amber-400 transition"
        >
          Go to Sign In
        </Link>
      </div>
    );
  }

  if (requiredRole && !user.roles?.includes(requiredRole)) {
    return (
      <div className="max-w-lg mx-auto rounded-2xl border border-rose-500/30 bg-rose-950/20 p-8 text-center space-y-4">
        <div className="w-12 h-12 rounded-xl bg-rose-500/15 border border-rose-500/30 text-rose-400 flex items-center justify-center mx-auto">
          <ShieldAlert className="w-6 h-6" />
        </div>
        <h2 className="text-xl font-semibold text-white">Role Access Restricted</h2>
        <p className="text-sm text-slate-300">
          Your account holds{" "}
          <span className="font-mono text-amber-300">{user.roles?.join(", ")}</span>, which does
          not grant access to <span className="font-mono text-rose-300">{requiredRole}</span>.
        </p>
        <Link
          to={getPrimaryPortalPath(user.roles)}
          className="inline-flex items-center justify-center rounded-xl bg-slate-800 border border-slate-700 px-5 py-2.5 text-sm font-medium text-white hover:bg-slate-700 transition"
        >
          Return to Your Portal
        </Link>
      </div>
    );
  }

  return children;
}
