import React, { createContext, useContext, useState, useCallback, useEffect } from "react";
import { ExamType, ExamPeriod, Subject, Exam, Result, Notification } from "@/types";
import { examTypeApi } from "@/api/examTypeApi";
import { subjectApi } from "@/api/subjectApi";
import { periodApi } from "@/api/periodApi";
import { examApi } from "@/api/examApi";

interface DataContextType {
  examTypes: ExamType[];
  periods: ExamPeriod[];
  subjects: Subject[];
  exams: Exam[];
  results: Result[];
  notifications: Notification[];
  loading: boolean;
  addExamType: (data: Omit<ExamType, "id">) => Promise<void>;
  updateExamType: (et: ExamType) => Promise<void>;
  deleteExamType: (id: number) => Promise<void>;
  addPeriod: (data: Omit<ExamPeriod, "id">) => Promise<void>;
  updatePeriod: (p: ExamPeriod) => Promise<void>;
  deletePeriod: (id: number) => Promise<void>;
  addSubject: (data: Omit<Subject, "id">) => Promise<void>;
  updateSubject: (s: Subject) => Promise<void>;
  deleteSubject: (id: number) => Promise<void>;
  addExam: (data: Omit<Exam, "id">) => Promise<void>;
  updateExam: (e: Exam) => Promise<void>;
  deleteExam: (id: number) => Promise<void>;
  generateResults: (examId: number) => Promise<void>;
  addNotification: (n: Notification) => void;
  deleteNotification: (id: number) => void;
  markNotificationRead: (id: number) => void;
  fetchAllData: () => Promise<void>;
}

const DataContext = createContext<DataContextType | undefined>(undefined);

export function DataProvider({ children }: { children: React.ReactNode }) {
  const [examTypes, setExamTypes] = useState<ExamType[]>([]);
  const [periods, setPeriods] = useState<ExamPeriod[]>([]);
  const [subjects, setSubjects] = useState<Subject[]>([]);
  const [exams, setExams] = useState<Exam[]>([]);
  const [results, setResults] = useState<Result[]>([]);
  const [notifications, setNotifications] = useState<Notification[]>([]);
  const [loading, setLoading] = useState(false);

  const fetchAllData = useCallback(async () => {
    setLoading(true);
    try {
      const [etRes, subRes, perRes, examRes] = await Promise.all([
        examTypeApi.getAll().catch(() => ({ data: { data: [] } })),
        subjectApi.getAll().catch(() => ({ data: { data: [] } })),
        periodApi.getAll().catch(() => ({ data: { data: [] } })),
        examApi.getAll().catch(() => ({ data: { data: [] } })),
      ]);
      setExamTypes(etRes.data.data || []);
      setSubjects(subRes.data.data || []);
      setPeriods(perRes.data.data || []);
      setExams((examRes.data.data || []).map((e: Record<string, unknown>) => ({
        ...e,
        examTypeId: e.examTypeId,
        subjectId: e.subjectId,
        periodId: e.periodId,
      })));
    } catch {
      // silently fail — user may not be logged in yet
    } finally {
      setLoading(false);
    }
  }, []);

  // Fetch data on mount
  useEffect(() => {
    const stored = localStorage.getItem("exam_auth");
    if (stored) {
      try {
        const auth = JSON.parse(stored);
        if (auth.isAuthenticated && auth.token) {
          fetchAllData();
        }
      } catch { /* ignore */ }
    }
  }, [fetchAllData]);

  // ---- Exam Types ----
  const addExamType = useCallback(async (data: Omit<ExamType, "id">) => {
    const res = await examTypeApi.create({ name: data.name, description: data.description });
    setExamTypes(prev => [...prev, res.data.data]);
  }, []);

  const updateExamType = useCallback(async (et: ExamType) => {
    const res = await examTypeApi.update(et.id, { name: et.name, description: et.description });
    setExamTypes(prev => prev.map(x => x.id === et.id ? res.data.data : x));
  }, []);

  const deleteExamType = useCallback(async (id: number) => {
    await examTypeApi.delete(id);
    setExamTypes(prev => prev.filter(x => x.id !== id));
  }, []);

  // ---- Subjects ----
  const addSubject = useCallback(async (data: Omit<Subject, "id">) => {
    const res = await subjectApi.create({ name: data.name, code: data.code, description: data.description });
    setSubjects(prev => [...prev, res.data.data]);
  }, []);

  const updateSubject = useCallback(async (s: Subject) => {
    const res = await subjectApi.update(s.id, { name: s.name, code: s.code, description: s.description });
    setSubjects(prev => prev.map(x => x.id === s.id ? res.data.data : x));
  }, []);

  const deleteSubject = useCallback(async (id: number) => {
    await subjectApi.delete(id);
    setSubjects(prev => prev.filter(x => x.id !== id));
  }, []);

  // ---- Periods ----
  const addPeriod = useCallback(async (data: Omit<ExamPeriod, "id">) => {
    const res = await periodApi.create({ name: data.name, startDate: data.startDate, endDate: data.endDate });
    setPeriods(prev => [...prev, res.data.data]);
  }, []);

  const updatePeriod = useCallback(async (p: ExamPeriod) => {
    const res = await periodApi.update(p.id, { name: p.name, startDate: p.startDate, endDate: p.endDate });
    setPeriods(prev => prev.map(x => x.id === p.id ? res.data.data : x));
  }, []);

  const deletePeriod = useCallback(async (id: number) => {
    await periodApi.delete(id);
    setPeriods(prev => prev.filter(x => x.id !== id));
  }, []);

  // ---- Exams ----
  const addExam = useCallback(async (data: Omit<Exam, "id">) => {
    const res = await examApi.create({
      title: data.title,
      examTypeId: data.examTypeId,
      subjectId: data.subjectId,
      periodId: data.periodId,
      date: data.date,
      time: data.time,
      duration: data.duration,
      totalMarks: data.totalMarks,
      passingMarks: data.passingMarks,
      instructions: data.instructions,
    });
    const exam = res.data.data;
    setExams(prev => [...prev, { ...exam, examTypeId: exam.examTypeId, subjectId: exam.subjectId, periodId: exam.periodId }]);
  }, []);

  const updateExam = useCallback(async (e: Exam) => {
    const res = await examApi.update(e.id, {
      title: e.title,
      examTypeId: e.examTypeId,
      subjectId: e.subjectId,
      periodId: e.periodId,
      date: e.date,
      time: e.time,
      duration: e.duration,
      totalMarks: e.totalMarks,
      passingMarks: e.passingMarks,
      instructions: e.instructions,
      status: e.status,
    });
    const exam = res.data.data;
    setExams(prev => prev.map(x => x.id === e.id ? { ...exam, examTypeId: exam.examTypeId, subjectId: exam.subjectId, periodId: exam.periodId } : x));
  }, []);

  const deleteExam = useCallback(async (id: number) => {
    await examApi.delete(id);
    setExams(prev => prev.filter(x => x.id !== id));
  }, []);

  // ---- Results (placeholder for future) ----
  const generateResults = useCallback(async (_examId: number) => {
    // Will be implemented in student module phase
  }, []);

  // ---- Notifications (local for now) ----
  const addNotification = useCallback((n: Notification) => setNotifications(p => [...p, n]), []);
  const deleteNotification = useCallback((id: number) => setNotifications(p => p.filter(x => x.id !== id)), []);
  const markNotificationRead = useCallback((id: number) => setNotifications(p => p.map(x => x.id === id ? { ...x, read: true } : x)), []);

  return (
    <DataContext.Provider value={{
      examTypes, periods, subjects, exams, results, notifications, loading,
      addExamType, updateExamType, deleteExamType,
      addPeriod, updatePeriod, deletePeriod,
      addSubject, updateSubject, deleteSubject,
      addExam, updateExam, deleteExam,
      generateResults,
      addNotification, deleteNotification, markNotificationRead,
      fetchAllData,
    }}>
      {children}
    </DataContext.Provider>
  );
}

export function useData() {
  const ctx = useContext(DataContext);
  if (!ctx) throw new Error("useData must be used within DataProvider");
  return ctx;
}
