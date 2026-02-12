import api from "./axiosConfig";

export const authApi = {
  login: (username: string, password: string, role: string) =>
    api.post("/auth/login", { username, password, role }),

  register: (userData: {
    username: string;
    email: string;
    password: string;
    firstName: string;
    lastName: string;
    displayName?: string;
    nickname?: string;
    website?: string;
    bio?: string;
  }) => api.post("/auth/register", userData),

  verifySuperAdmin: (username: string, password: string) =>
    api.post("/auth/verify-superadmin", { username, password }),

  createAdmin: (data: {
    superAdminUsername: string;
    superAdminPassword: string;
    username: string;
    email: string;
    tempPassword: string;
  }) => api.post("/auth/create-admin", data),

  changePassword: (newPassword: string) =>
    api.post("/auth/change-password", { newPassword }),

  getAllUsers: () => api.get("/auth/users"),
};
