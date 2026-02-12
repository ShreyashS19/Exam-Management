import api from "./axiosConfig";

export const subjectApi = {
  getAll: () => api.get("/admin/subjects"),
  getById: (id: number) => api.get(`/admin/subjects/${id}`),
  create: (data: { name: string; code: string; description: string }) =>
    api.post("/admin/subjects", data),
  update: (id: number, data: { name: string; code: string; description: string }) =>
    api.put(`/admin/subjects/${id}`, data),
  delete: (id: number) => api.delete(`/admin/subjects/${id}`),
};
