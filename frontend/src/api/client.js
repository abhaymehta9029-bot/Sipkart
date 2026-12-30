const TOKEN_STORAGE_KEY = "sipkart_access_token";

export function getStoredToken() {
  return localStorage.getItem(TOKEN_STORAGE_KEY);
}

export function setStoredToken(token) {
  if (token) {
    localStorage.setItem(TOKEN_STORAGE_KEY, token);
  } else {
    localStorage.removeItem(TOKEN_STORAGE_KEY);
  }
}

export async function apiRequest(path, options = {}) {
  const token = getStoredToken();
  const headers = {
    "Content-Type": "application/json",
    ...(options.headers || {}),
  };

  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const response = await fetch(path, {
    ...options,
    headers,
  });

  let payload = null;
  const contentType = response.headers.get("content-type") || "";
  if (contentType.includes("application/json")) {
    payload = await response.json();
  }

  if (!response.ok || (payload && payload.success === false)) {
    const errorMessage =
      payload?.message ||
      `Request failed with HTTP ${response.status}`;
    const err = new Error(errorMessage);
    err.status = response.status;
    err.fieldErrors = payload?.errors || null;
    throw err;
  }

  return payload?.data ?? payload;
}

export const sipkartApi = {
  getSystemStatus: () => apiRequest("/api/system/status"),
  register: (body) =>
    apiRequest("/api/auth/register", { method: "POST", body: JSON.stringify(body) }),
  login: (body) =>
    apiRequest("/api/auth/login", { method: "POST", body: JSON.stringify(body) }),
  requestOtp: (body) =>
    apiRequest("/api/auth/otp/request", { method: "POST", body: JSON.stringify(body) }),
  verifyOtp: (body) =>
    apiRequest("/api/auth/otp/verify", { method: "POST", body: JSON.stringify(body) }),
  me: () => apiRequest("/api/auth/me"),

  getCustomerProfile: () => apiRequest("/api/customer/profile"),
  updateCustomerProfile: (body) =>
    apiRequest("/api/customer/profile", { method: "PUT", body: JSON.stringify(body) }),

  getShopOverview: () => apiRequest("/api/shop/overview"),

  getPartnerOverview: () => apiRequest("/api/partner/overview"),
  updatePartnerProfile: (body) =>
    apiRequest("/api/partner/profile", { method: "PUT", body: JSON.stringify(body) }),

  getAdminOverview: () => apiRequest("/api/admin/overview"),
  getAdminUsers: () => apiRequest("/api/admin/users"),
  updateUserStatus: (userId, accountStatus) =>
    apiRequest(`/api/admin/users/${userId}/status`, {
      method: "PATCH",
      body: JSON.stringify({ accountStatus }),
    }),
};
