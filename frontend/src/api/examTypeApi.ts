import api from "./axiosConfig";

export const examTypeApi = {
  getAll: () => api.get("/admin/exam-types"),
  getById: (id: number) => api.get(`/admin/exam-types/${id}`),
  create: (data: { name: string; description: string }) =>
    api.post("/admin/exam-types", data),
  update: (id: number, data: { name: string; description: string }) =>
    api.put(`/admin/exam-types/${id}`, data),
  delete: (id: number) => api.delete(`/admin/exam-types/${id}`),
};
