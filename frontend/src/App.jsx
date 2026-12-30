import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import LayoutShell from "./components/LayoutShell";
import ProtectedRoute from "./components/ProtectedRoute";
import { AuthProvider } from "./context/AuthContext";
import AdminPortalPage from "./pages/AdminPortalPage";
import AuthLandingPage from "./pages/AuthLandingPage";
import CustomerPortalPage from "./pages/CustomerPortalPage";
import PartnerPortalPage from "./pages/PartnerPortalPage";
import ShopPortalPage from "./pages/ShopPortalPage";

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <LayoutShell>
          <Routes>
            <Route path="/" element={<AuthLandingPage />} />
            <Route
              path="/customer"
              element={
                <ProtectedRoute requiredRole="ROLE_CUSTOMER">
                  <CustomerPortalPage />
                </ProtectedRoute>
              }
            />
            <Route
              path="/shop"
              element={
                <ProtectedRoute requiredRole="ROLE_SHOP_OWNER">
                  <ShopPortalPage />
                </ProtectedRoute>
              }
            />
            <Route
              path="/partner"
              element={
                <ProtectedRoute requiredRole="ROLE_DELIVERY_PARTNER">
                  <PartnerPortalPage />
                </ProtectedRoute>
              }
            />
            <Route
              path="/admin"
              element={
                <ProtectedRoute requiredRole="ROLE_ADMIN">
                  <AdminPortalPage />
                </ProtectedRoute>
              }
            />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </LayoutShell>
      </AuthProvider>
    </BrowserRouter>
  );
}
