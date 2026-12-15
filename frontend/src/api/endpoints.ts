import { apiClient } from './client';
import {
  AdminDashboardStats,
  ApiResponse,
  ApplicationDetail,
  ApplicationStatus,
  ApplicationSummary,
  AuditLogItem,
  AuthResponse,
  CandidateDashboard,
  CandidateProfile,
  CandidateSkill,
  Certification,
  Company,
  Education,
  Experience,
  InterviewItem,
  InterviewStatus,
  InterviewType,
  JobCategory,
  JobDetail,
  JobMatch,
  JobReportItem,
  JobStatus,
  JobSummary,
  NotificationItem,
  PagedResponse,
  PlatformSettingItem,
  RecruiterAnalytics,
  RecruiterNote,
  RecruiterProfile,
  ReportStatus,
  Resume,
  Role,
  SkillProficiency,
  UserStatus,
  UserSummary,
  VerificationStatus,
} from '../types/api';

export const authApi = {
  register: (payload: {
    email: string;
    password: string;
    fullName: string;
    phone?: string;
    role: Role;
    companyName?: string;
    jobTitle?: string;
  }) => apiClient.post<ApiResponse<AuthResponse>>('/auth/register', payload).then((r) => r.data.data),

  login: (payload: { email: string; password: string }) =>
    apiClient.post<ApiResponse<AuthResponse>>('/auth/login', payload).then((r) => r.data.data),

  logout: (refreshToken?: string) =>
    apiClient.post<ApiResponse<void>>('/auth/logout', { refreshToken }).then((r) => r.data),

  me: () => apiClient.get<ApiResponse<UserSummary>>('/auth/me').then((r) => r.data.data),
};

export const jobsApi = {
  search: (params: Record<string, string | number | undefined>) =>
    apiClient.get<ApiResponse<PagedResponse<JobSummary>>>('/jobs/search', { params }).then((r) => r.data.data),

  getById: (id: number) => apiClient.get<ApiResponse<JobDetail>>(`/jobs/${id}`).then((r) => r.data.data),

  getMatch: (id: number) => apiClient.get<ApiResponse<JobMatch>>(`/jobs/${id}/match`).then((r) => r.data.data),

  report: (id: number, payload: { reason: string; details?: string }) =>
    apiClient.post<ApiResponse<void>>(`/jobs/${id}/report`, payload).then((r) => r.data),

  categories: () => apiClient.get<ApiResponse<JobCategory[]>>('/categories').then((r) => r.data.data),

  companies: (page = 0) =>
    apiClient.get<ApiResponse<PagedResponse<Company>>>('/companies', { params: { page, size: 20 } }).then((r) => r.data.data),
};

export const candidateApi = {
  dashboard: () => apiClient.get<ApiResponse<CandidateDashboard>>('/candidates/me/dashboard').then((r) => r.data.data),

  getProfile: () => apiClient.get<ApiResponse<CandidateProfile>>('/candidates/me').then((r) => r.data.data),

  updateProfile: (payload: {
    fullName: string;
    phone?: string;
    headline?: string;
    summary?: string;
    location?: string;
    yearsOfExperience?: number;
    preferredWorkMode?: string | null;
    preferredEmploymentType?: string | null;
    expectedSalary?: number | null;
    openToWork?: boolean;
  }) => apiClient.put<ApiResponse<CandidateProfile>>('/candidates/me', payload).then((r) => r.data.data),

  uploadAvatar: (file: File) => {
    const form = new FormData();
    form.append('file', file);
    return apiClient
      .post<ApiResponse<UserSummary>>('/candidates/me/avatar', form, {
        headers: { 'Content-Type': 'multipart/form-data' },
      })
      .then((r) => r.data.data);
  },

  addEducation: (payload: Omit<Education, 'id'>) =>
    apiClient.post<ApiResponse<Education>>('/candidates/me/educations', payload).then((r) => r.data.data),
  deleteEducation: (id: number) => apiClient.delete(`/candidates/me/educations/${id}`),

  addExperience: (payload: Omit<Experience, 'id'>) =>
    apiClient.post<ApiResponse<Experience>>('/candidates/me/experiences', payload).then((r) => r.data.data),
  deleteExperience: (id: number) => apiClient.delete(`/candidates/me/experiences/${id}`),

  addCertification: (payload: Omit<Certification, 'id'>) =>
    apiClient.post<ApiResponse<Certification>>('/candidates/me/certifications', payload).then((r) => r.data.data),
  deleteCertification: (id: number) => apiClient.delete(`/candidates/me/certifications/${id}`),

  addSkill: (payload: { skillName: string; proficiencyLevel: SkillProficiency; yearsOfExperience: number }) =>
    apiClient.post<ApiResponse<CandidateSkill>>('/candidates/me/skills', payload).then((r) => r.data.data),
  removeSkill: (id: number) => apiClient.delete(`/candidates/me/skills/${id}`),

  listResumes: () => apiClient.get<ApiResponse<Resume[]>>('/candidates/me/resumes').then((r) => r.data.data),
  uploadResume: (file: File, makeDefault = false) => {
    const form = new FormData();
    form.append('file', file);
    form.append('makeDefault', String(makeDefault));
    return apiClient
      .post<ApiResponse<Resume>>('/candidates/me/resumes', form, {
        headers: { 'Content-Type': 'multipart/form-data' },
      })
      .then((r) => r.data.data);
  },
  setDefaultResume: (id: number) =>
    apiClient.patch<ApiResponse<Resume>>(`/candidates/me/resumes/${id}/default`).then((r) => r.data.data),
  deleteResume: (id: number) => apiClient.delete(`/candidates/me/resumes/${id}`),

  downloadResumeBlob: (id: number) => apiClient.get(`/resumes/${id}/download`, { responseType: 'blob' }),

  listSavedJobs: (page = 0) =>
    apiClient.get<ApiResponse<PagedResponse<JobSummary>>>('/candidates/me/saved-jobs', { params: { page, size: 12 } }).then((r) => r.data.data),
  saveJob: (jobId: number) => apiClient.post(`/candidates/me/saved-jobs/${jobId}`),
  unsaveJob: (jobId: number) => apiClient.delete(`/candidates/me/saved-jobs/${jobId}`),

  recommendations: (limit = 20) =>
    apiClient.get<ApiResponse<JobMatch[]>>('/candidates/me/recommendations', { params: { limit } }).then((r) => r.data.data),

  apply: (jobId: number, payload: { resumeId?: number; coverLetter?: string }) =>
    apiClient.post<ApiResponse<ApplicationDetail>>(`/jobs/${jobId}/applications`, payload).then((r) => r.data.data),

  myApplications: (page = 0) =>
    apiClient.get<ApiResponse<PagedResponse<ApplicationSummary>>>('/candidates/me/applications', { params: { page, size: 15 } }).then((r) => r.data.data),

  getApplication: (id: number) =>
    apiClient.get<ApiResponse<ApplicationDetail>>(`/applications/${id}`).then((r) => r.data.data),

  withdrawApplication: (id: number) =>
    apiClient.patch<ApiResponse<ApplicationDetail>>(`/applications/${id}/withdraw`).then((r) => r.data.data),
};

export const recruiterApi = {
  analytics: () => apiClient.get<ApiResponse<RecruiterAnalytics>>('/recruiters/analytics').then((r) => r.data.data),

  getProfile: () => apiClient.get<ApiResponse<RecruiterProfile>>('/recruiters/me').then((r) => r.data.data),

  getCompany: () => apiClient.get<ApiResponse<Company>>('/recruiters/company').then((r) => r.data.data),
  saveCompany: (payload: {
    name: string;
    description?: string;
    website?: string;
    industry?: string;
    companySize?: string;
    location?: string;
  }) => apiClient.put<ApiResponse<Company>>('/recruiters/company', payload).then((r) => r.data.data),

  uploadCompanyLogo: (file: File) => {
    const form = new FormData();
    form.append('file', file);
    return apiClient
      .post<ApiResponse<Company>>('/recruiters/company/logo', form, {
        headers: { 'Content-Type': 'multipart/form-data' },
      })
      .then((r) => r.data.data);
  },

  listJobs: (page = 0) =>
    apiClient.get<ApiResponse<PagedResponse<JobSummary>>>('/recruiters/jobs', { params: { page, size: 20 } }).then((r) => r.data.data),

  createJob: (payload: Record<string, unknown>) =>
    apiClient.post<ApiResponse<JobDetail>>('/recruiters/jobs', payload).then((r) => r.data.data),

  updateJob: (id: number, payload: Record<string, unknown>) =>
    apiClient.put<ApiResponse<JobDetail>>(`/recruiters/jobs/${id}`, payload).then((r) => r.data.data),

  updateJobStatus: (id: number, status: JobStatus) =>
    apiClient.patch<ApiResponse<JobDetail>>(`/recruiters/jobs/${id}/status`, { status }).then((r) => r.data.data),

  closeJob: (id: number) => apiClient.delete(`/recruiters/jobs/${id}`),

  listApplications: (params: { jobId?: number; status?: ApplicationStatus; keyword?: string; page?: number }) =>
    apiClient.get<ApiResponse<PagedResponse<ApplicationSummary>>>('/recruiters/applications', { params }).then((r) => r.data.data),

  updateApplicationStatus: (id: number, status: ApplicationStatus, comment?: string) =>
    apiClient.patch<ApiResponse<ApplicationDetail>>(`/applications/${id}/status`, { status, comment }).then((r) => r.data.data),

  addNote: (applicationId: number, noteText: string) =>
    apiClient.post<ApiResponse<RecruiterNote>>(`/applications/${applicationId}/notes`, { noteText }).then((r) => r.data.data),

  viewCandidateProfile: (candidateProfileId: number) =>
    apiClient.get<ApiResponse<CandidateProfile>>(`/recruiters/candidates/${candidateProfileId}`).then((r) => r.data.data),

  scheduleInterview: (payload: {
    applicationId: number;
    scheduledStart: string;
    scheduledEnd: string;
    interviewType: InterviewType;
    meetingLinkOrLocation: string;
    notes?: string;
  }) => apiClient.post<ApiResponse<InterviewItem>>('/interviews', payload).then((r) => r.data.data),

  updateInterview: (
    id: number,
    payload: {
      scheduledStart: string;
      scheduledEnd: string;
      interviewType: InterviewType;
      meetingLinkOrLocation: string;
      status?: InterviewStatus;
      notes?: string;
    }
  ) => apiClient.put<ApiResponse<InterviewItem>>(`/interviews/${id}`, payload).then((r) => r.data.data),

  cancelInterview: (id: number) => apiClient.delete(`/interviews/${id}`),
};

export const sharedApi = {
  myInterviews: (page = 0) =>
    apiClient.get<ApiResponse<PagedResponse<InterviewItem>>>('/interviews/me', { params: { page, size: 20 } }).then((r) => r.data.data),

  notifications: (page = 0) =>
    apiClient.get<ApiResponse<PagedResponse<NotificationItem>>>('/notifications', { params: { page, size: 20 } }).then((r) => r.data.data),

  unreadCount: () =>
    apiClient.get<ApiResponse<{ unreadCount: number }>>('/notifications/unread-count').then((r) => r.data.data.unreadCount),

  markNotificationRead: (id: number) =>
    apiClient.patch<ApiResponse<NotificationItem>>(`/notifications/${id}/read`).then((r) => r.data.data),

  markAllNotificationsRead: () => apiClient.patch('/notifications/read-all'),
};

export const adminApi = {
  dashboard: () => apiClient.get<ApiResponse<AdminDashboardStats>>('/admin/dashboard').then((r) => r.data.data),

  users: (params: { role?: Role; status?: UserStatus; page?: number }) =>
    apiClient.get<ApiResponse<PagedResponse<UserSummary>>>('/admin/users', { params }).then((r) => r.data.data),

  updateUserStatus: (id: number, status: UserStatus) =>
    apiClient.patch<ApiResponse<UserSummary>>(`/admin/users/${id}/status`, { status }).then((r) => r.data.data),

  companies: (params: { status?: VerificationStatus; page?: number }) =>
    apiClient.get<ApiResponse<PagedResponse<Company>>>('/admin/companies', { params }).then((r) => r.data.data),

  verifyCompany: (id: number, verificationStatus: VerificationStatus) =>
    apiClient.patch<ApiResponse<Company>>(`/admin/companies/${id}/verification`, { verificationStatus }).then((r) => r.data.data),

  jobs: (page = 0) =>
    apiClient.get<ApiResponse<PagedResponse<JobSummary>>>('/admin/jobs', { params: { page, size: 20 } }).then((r) => r.data.data),

  removeJob: (id: number) => apiClient.patch(`/admin/jobs/${id}/remove`),

  reports: (params: { status?: ReportStatus; page?: number }) =>
    apiClient.get<ApiResponse<PagedResponse<JobReportItem>>>('/admin/reports', { params }).then((r) => r.data.data),

  resolveReport: (id: number, status: ReportStatus, resolutionNote?: string) =>
    apiClient.patch<ApiResponse<JobReportItem>>(`/admin/reports/${id}/resolve`, { status, resolutionNote }).then((r) => r.data.data),

  categories: () => apiClient.get<ApiResponse<JobCategory[]>>('/admin/categories').then((r) => r.data.data),
  createCategory: (name: string) =>
    apiClient.post<ApiResponse<JobCategory>>('/admin/categories', { name }).then((r) => r.data.data),
  toggleCategory: (id: number) =>
    apiClient.patch<ApiResponse<JobCategory>>(`/admin/categories/${id}/toggle`).then((r) => r.data.data),

  auditLogs: (params: { action?: string; page?: number }) =>
    apiClient.get<ApiResponse<PagedResponse<AuditLogItem>>>('/admin/audit-logs', { params }).then((r) => r.data.data),

  settings: () => apiClient.get<ApiResponse<PlatformSettingItem[]>>('/admin/settings').then((r) => r.data.data),
  updateSetting: (key: string, value: string) =>
    apiClient.put<ApiResponse<PlatformSettingItem>>(`/admin/settings/${key}`, { value }).then((r) => r.data.data),
};
