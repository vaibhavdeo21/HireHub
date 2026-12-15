export type Role = 'CANDIDATE' | 'RECRUITER' | 'ADMIN';
export type UserStatus = 'ACTIVE' | 'SUSPENDED' | 'PENDING';
export type WorkMode = 'REMOTE' | 'HYBRID' | 'ONSITE';
export type EmploymentType = 'FULL_TIME' | 'PART_TIME' | 'CONTRACT' | 'INTERNSHIP';
export type ExperienceLevel = 'ENTRY' | 'MID' | 'SENIOR' | 'LEAD';
export type JobStatus = 'DRAFT' | 'OPEN' | 'PAUSED' | 'CLOSED' | 'REMOVED';
export type VerificationStatus = 'PENDING' | 'VERIFIED' | 'REJECTED';
export type SkillProficiency = 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED' | 'EXPERT';
export type ApplicationStatus =
  | 'APPLIED'
  | 'UNDER_REVIEW'
  | 'SHORTLISTED'
  | 'INTERVIEW_SCHEDULED'
  | 'SELECTED'
  | 'REJECTED'
  | 'WITHDRAWN';
export type InterviewType = 'VIDEO' | 'PHONE' | 'ONSITE' | 'TECHNICAL' | 'HR';
export type InterviewStatus = 'SCHEDULED' | 'RESCHEDULED' | 'COMPLETED' | 'CANCELLED';
export type ReportStatus = 'PENDING' | 'RESOLVED_REMOVED' | 'DISMISSED';

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface UserSummary {
  id: number;
  email: string;
  fullName: string;
  phone?: string;
  profilePictureUrl?: string;
  role: Role;
  status: UserStatus;
  lastLoginAt?: string;
  createdAt: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresInSeconds: number;
  user: UserSummary;
}

export interface Company {
  id: number;
  name: string;
  slug: string;
  description?: string;
  logoUrl?: string;
  website?: string;
  industry?: string;
  companySize?: string;
  location?: string;
  verificationStatus: VerificationStatus;
  verifiedAt?: string;
  createdAt: string;
}

export interface JobCategory {
  id: number;
  name: string;
  slug: string;
  active: boolean;
}

export interface JobSkill {
  skillId: number;
  skillName: string;
  required: boolean;
}

export interface JobSummary {
  id: number;
  title: string;
  companyId: number;
  companyName: string;
  companyLogoUrl?: string;
  companyVerified: boolean;
  categoryId?: number;
  categoryName?: string;
  location: string;
  workMode: WorkMode;
  employmentType: EmploymentType;
  experienceLevel: ExperienceLevel;
  minExperienceYears: number;
  maxExperienceYears?: number;
  salaryMin?: number;
  salaryMax?: number;
  currency: string;
  status: JobStatus;
  closingDate?: string;
  createdAt: string;
  skills: JobSkill[];
}

export interface JobDetail extends Omit<JobSummary, 'companyId' | 'companyName' | 'companyLogoUrl' | 'companyVerified' | 'categoryId' | 'categoryName'> {
  description: string;
  requirements?: string;
  updatedAt: string;
  company: Company;
  category?: JobCategory;
  savedByCurrentCandidate: boolean;
  appliedByCurrentCandidate: boolean;
}

export interface Education {
  id: number;
  institution: string;
  degree: string;
  fieldOfStudy?: string;
  startDate: string;
  endDate?: string;
  grade?: string;
  description?: string;
}

export interface Experience {
  id: number;
  companyName: string;
  jobTitle: string;
  location?: string;
  startDate: string;
  endDate?: string;
  current: boolean;
  description?: string;
}

export interface Certification {
  id: number;
  name: string;
  issuingOrganization: string;
  issueDate?: string;
  expiryDate?: string;
  credentialId?: string;
  credentialUrl?: string;
}

export interface CandidateSkill {
  id: number;
  skillId: number;
  skillName: string;
  proficiencyLevel: SkillProficiency;
  yearsOfExperience: number;
}

export interface Resume {
  id: number;
  originalFilename: string;
  contentType: string;
  fileSize: number;
  isDefault: boolean;
  uploadedAt: string;
}

export interface CandidateProfile {
  id: number;
  userId: number;
  email: string;
  fullName: string;
  phone?: string;
  profilePictureUrl?: string;
  headline?: string;
  summary?: string;
  location?: string;
  yearsOfExperience: number;
  preferredWorkMode?: WorkMode;
  preferredEmploymentType?: EmploymentType;
  expectedSalary?: number;
  openToWork: boolean;
  updatedAt: string;
  educations: Education[];
  experiences: Experience[];
  certifications: Certification[];
  skills: CandidateSkill[];
  resumes: Resume[];
}

export interface RecruiterProfile {
  id: number;
  userId: number;
  email: string;
  fullName: string;
  phone?: string;
  jobTitle?: string;
  department?: string;
  companyAdmin: boolean;
  company?: Company;
}

export interface JobMatch {
  job: JobSummary;
  overallMatchPercentage: number;
  matchingSkills: string[];
  missingSkills: string[];
  experienceCompatibility: string;
  locationCompatibility: string;
  skillsScore: number;
  experienceScore: number;
  locationScore: number;
  employmentTypeScore: number;
}

export interface ApplicationSummary {
  id: number;
  jobId: number;
  jobTitle: string;
  companyId: number;
  companyName: string;
  candidateId: number;
  candidateName: string;
  candidateEmail: string;
  candidateHeadline?: string;
  resumeId?: number;
  resumeFilename?: string;
  status: ApplicationStatus;
  matchScoreSnapshot?: number;
  appliedAt: string;
  updatedAt: string;
}

export interface StatusHistoryItem {
  id: number;
  previousStatus?: ApplicationStatus;
  newStatus: ApplicationStatus;
  changedByName: string;
  comment?: string;
  changedAt: string;
}

export interface RecruiterNote {
  id: number;
  recruiterId: number;
  recruiterName: string;
  noteText: string;
  createdAt: string;
}

export interface ApplicationDetail extends ApplicationSummary {
  coverLetter?: string;
  history: StatusHistoryItem[];
  recruiterNotes: RecruiterNote[];
}

export interface InterviewItem {
  id: number;
  applicationId: number;
  jobId: number;
  jobTitle: string;
  companyName: string;
  candidateId: number;
  candidateName: string;
  recruiterId: number;
  recruiterName: string;
  scheduledStart: string;
  scheduledEnd: string;
  interviewType: InterviewType;
  meetingLinkOrLocation: string;
  status: InterviewStatus;
  notes?: string;
  createdAt: string;
}

export interface NotificationItem {
  id: number;
  type: string;
  title: string;
  message: string;
  referenceType?: string;
  referenceId?: number;
  read: boolean;
  readAt?: string;
  createdAt: string;
}

export interface CandidateDashboard {
  totalApplications: number;
  shortlistedApplications: number;
  upcomingInterviews: number;
  savedJobsCount: number;
  unreadNotifications: number;
  topRecommendations: JobMatch[];
}

export interface RecruiterAnalytics {
  totalJobs: number;
  openJobs: number;
  totalApplications: number;
  upcomingInterviews: number;
  pipelineBreakdown: Record<ApplicationStatus, number>;
  selectionRatePercentage: number;
}

export interface AdminDashboardStats {
  totalUsers: number;
  totalCandidates: number;
  totalRecruiters: number;
  suspendedUsers: number;
  totalCompanies: number;
  pendingCompanyVerifications: number;
  openJobs: number;
  totalApplications: number;
  pendingReports: number;
}

export interface JobReportItem {
  id: number;
  jobId: number;
  jobTitle: string;
  companyName: string;
  reportedByUserId: number;
  reportedByEmail: string;
  reason: string;
  details?: string;
  status: ReportStatus;
  resolutionNote?: string;
  createdAt: string;
  reviewedAt?: string;
}

export interface AuditLogItem {
  id: number;
  actorUserId?: number;
  actorEmail?: string;
  action: string;
  entityType: string;
  entityId?: number;
  ipAddress?: string;
  detailsJson?: string;
  createdAt: string;
}

export interface PlatformSettingItem {
  key: string;
  value: string;
  description?: string;
  updatedAt: string;
}
