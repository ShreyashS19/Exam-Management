import api from "./axiosConfig";

export interface ExamData {
  title: string;
  examTypeId: number;
  subjectId: number;
  periodId: number;
  date: string;
  time: string;
  duration: number;
  totalMarks: number;
  passingMarks: number;
  instructions: string;
  status?: string;
}

export const examApi = {
  getAll: () => api.get("/admin/exams"),
  getById: (id: number) => api.get(`/admin/exams/${id}`),
  create: (data: ExamData) => api.post("/admin/exams", data),
  update: (id: number, data: ExamData) => api.put(`/admin/exams/${id}`, data),
  delete: (id: number) => api.delete(`/admin/exams/${id}`),
};
