import api from "./axiosConfig";

export const periodApi = {
  getAll: () => api.get("/admin/periods"),
  getById: (id: number) => api.get(`/admin/periods/${id}`),
  create: (data: { name: string; startDate: string; endDate: string }) =>
    api.post("/admin/periods", data),
  update: (id: number, data: { name: string; startDate: string; endDate: string }) =>
    api.put(`/admin/periods/${id}`, data),
  delete: (id: number) => api.delete(`/admin/periods/${id}`),
};
