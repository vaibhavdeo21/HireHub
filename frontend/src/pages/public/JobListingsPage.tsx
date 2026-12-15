import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Briefcase, MapPin, Search, ShieldCheck } from 'lucide-react';
import { jobsApi } from '../../api/endpoints';
import { EmploymentType, ExperienceLevel, JobCategory, JobSummary, WorkMode } from '../../types/api';
import { EmptyState, LoadingSpinner, Pagination } from '../../components/ui/UiPrimitives';
import { formatDate, formatEnum, formatSalary } from '../../utils/formatters';

export const JobListingsPage: React.FC = () => {
  const [jobs, setJobs] = useState<JobSummary[]>([]);
  const [categories, setCategories] = useState<JobCategory[]>([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  const [keyword, setKeyword] = useState('');
  const [location, setLocation] = useState('');
  const [workMode, setWorkMode] = useState<WorkMode | ''>('');
  const [employmentType, setEmploymentType] = useState<EmploymentType | ''>('');
  const [experienceLevel, setExperienceLevel] = useState<ExperienceLevel | ''>('');
  const [categoryId, setCategoryId] = useState('');
  const [skill, setSkill] = useState('');
  const [minSalary, setMinSalary] = useState('');

  useEffect(() => {
    jobsApi.categories().then(setCategories).catch(() => {});
  }, []);

  const fetchJobs = async (targetPage = page) => {
    setLoading(true);
    try {
      const res = await jobsApi.search({
        keyword: keyword || undefined,
        location: location || undefined,
        workMode: workMode || undefined,
        employmentType: employmentType || undefined,
        experienceLevel: experienceLevel || undefined,
        categoryId: categoryId ? Number(categoryId) : undefined,
        skill: skill || undefined,
        minSalary: minSalary ? Number(minSalary) : undefined,
        page: targetPage,
        size: 10,
      });
      setJobs(res.content);
      setTotalPages(res.totalPages);
      setTotalElements(res.totalElements);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void fetchJobs(page);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page]);

  const handleFilterSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setPage(0);
    void fetchJobs(0);
  };

  const resetFilters = () => {
    setKeyword('');
    setLocation('');
    setWorkMode('');
    setEmploymentType('');
    setExperienceLevel('');
    setCategoryId('');
    setSkill('');
    setMinSalary('');
    setPage(0);
    setTimeout(() => void fetchJobs(0), 0);
  };

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold text-slate-900">Open Opportunities</h1>
          <p className="mt-1 text-sm text-slate-600">{totalElements} active roles available</p>
        </div>
      </div>

      <form onSubmit={handleFilterSubmit} className="card mt-6 p-5">
        <div className="grid gap-3 md:grid-cols-4">
          <div className="relative md:col-span-2">
            <Search className="absolute left-3 top-2.5 h-4 w-4 text-slate-400" />
            <input
              className="input-field pl-9"
              placeholder="Search title, company, or skill..."
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
            />
          </div>
          <input
            className="input-field"
            placeholder="Location (e.g. Remote, Bengaluru)"
            value={location}
            onChange={(e) => setLocation(e.target.value)}
          />
          <input
            className="input-field"
            placeholder="Filter by skill (e.g. Java)"
            value={skill}
            onChange={(e) => setSkill(e.target.value)}
          />
        </div>

        <div className="mt-3 grid gap-3 sm:grid-cols-2 md:grid-cols-5">
          <select className="input-field" value={workMode} onChange={(e) => setWorkMode(e.target.value as WorkMode | '')}>
            <option value="">All Work Modes</option>
            <option value="REMOTE">Remote</option>
            <option value="HYBRID">Hybrid</option>
            <option value="ONSITE">Onsite</option>
          </select>
          <select
            className="input-field"
            value={employmentType}
            onChange={(e) => setEmploymentType(e.target.value as EmploymentType | '')}
          >
            <option value="">All Employment Types</option>
            <option value="FULL_TIME">Full Time</option>
            <option value="PART_TIME">Part Time</option>
            <option value="CONTRACT">Contract</option>
            <option value="INTERNSHIP">Internship</option>
          </select>
          <select
            className="input-field"
            value={experienceLevel}
            onChange={(e) => setExperienceLevel(e.target.value as ExperienceLevel | '')}
          >
            <option value="">All Experience Levels</option>
            <option value="ENTRY">Entry</option>
            <option value="MID">Mid</option>
            <option value="SENIOR">Senior</option>
            <option value="LEAD">Lead</option>
          </select>
          <select className="input-field" value={categoryId} onChange={(e) => setCategoryId(e.target.value)}>
            <option value="">All Categories</option>
            {categories.map((c) => (
              <option key={c.id} value={c.id}>{c.name}</option>
            ))}
          </select>
          <input
            type="number"
            className="input-field"
            placeholder="Min salary"
            value={minSalary}
            onChange={(e) => setMinSalary(e.target.value)}
          />
        </div>

        <div className="mt-4 flex justify-end gap-2">
          <button type="button" onClick={resetFilters} className="btn-secondary">
            Reset
          </button>
          <button type="submit" className="btn-primary">
            Apply Filters
          </button>
        </div>
      </form>

      <div className="mt-6">
        {loading ? (
          <LoadingSpinner label="Searching jobs..." />
        ) : jobs.length === 0 ? (
          <EmptyState
            title="No matching jobs found"
            description="Try adjusting your search keywords, location, or salary filters."
            action={<button onClick={resetFilters} className="btn-secondary">Clear Filters</button>}
          />
        ) : (
          <div className="grid gap-4">
            {jobs.map((job) => (
              <Link
                key={job.id}
                to={`/jobs/${job.id}`}
                className="card block p-5 transition hover:border-brand-300 hover:shadow-md"
              >
                <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-4">
                  <div>
                    <div className="flex items-center gap-2">
                      <h2 className="text-lg font-semibold text-slate-900">{job.title}</h2>
                      {job.companyVerified && (
                        <span className="inline-flex items-center gap-1 rounded-full bg-emerald-50 px-2 py-0.5 text-xs font-medium text-emerald-700">
                          <ShieldCheck className="h-3.5 w-3.5" /> Verified
                        </span>
                      )}
                    </div>
                    <p className="mt-1 text-sm font-medium text-slate-700">{job.companyName}</p>
                    <div className="mt-2 flex flex-wrap items-center gap-3 text-xs text-slate-500">
                      <span className="inline-flex items-center gap-1"><MapPin className="h-3.5 w-3.5" /> {job.location}</span>
                      <span className="inline-flex items-center gap-1"><Briefcase className="h-3.5 w-3.5" /> {formatEnum(job.workMode)} · {formatEnum(job.employmentType)}</span>
                      <span>{formatEnum(job.experienceLevel)}</span>
                      <span>{formatSalary(job.salaryMin, job.salaryMax, job.currency)}</span>
                    </div>
                  </div>
                  <div className="text-right text-xs text-slate-500 shrink-0">
                    <div>Posted {formatDate(job.createdAt)}</div>
                    {job.closingDate && <div className="mt-1">Closes {formatDate(job.closingDate)}</div>}
                  </div>
                </div>
                {job.skills.length > 0 && (
                  <div className="mt-3 flex flex-wrap gap-1.5">
                    {job.skills.map((s) => (
                      <span
                        key={s.skillId}
                        className={`rounded-md px-2 py-0.5 text-xs font-medium ${
                          s.required ? 'bg-brand-50 text-brand-700' : 'bg-slate-100 text-slate-600'
                        }`}
                      >
                        {s.skillName}
                      </span>
                    ))}
                  </div>
                )}
              </Link>
            ))}
          </div>
        )}
        <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
      </div>
    </div>
  );
};
