import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { Plus, X } from 'lucide-react';
import { jobsApi, recruiterApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { EmploymentType, ExperienceLevel, JobCategory, JobStatus, WorkMode } from '../../types/api';
import { LoadingSpinner } from '../../components/ui/UiPrimitives';

interface SkillRow {
  skillName: string;
  required: boolean;
}

export const RecruiterJobFormPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const isEdit = Boolean(id);
  const navigate = useNavigate();
  const { showToast } = useToast();

  const [categories, setCategories] = useState<JobCategory[]>([]);
  const [loading, setLoading] = useState(isEdit);
  const [submitting, setSubmitting] = useState(false);

  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [requirements, setRequirements] = useState('');
  const [location, setLocation] = useState('');
  const [workMode, setWorkMode] = useState<WorkMode>('REMOTE');
  const [employmentType, setEmploymentType] = useState<EmploymentType>('FULL_TIME');
  const [experienceLevel, setExperienceLevel] = useState<ExperienceLevel>('MID');
  const [minExp, setMinExp] = useState(0);
  const [maxExp, setMaxExp] = useState('');
  const [salaryMin, setSalaryMin] = useState('');
  const [salaryMax, setSalaryMax] = useState('');
  const [currency, setCurrency] = useState('USD');
  const [categoryId, setCategoryId] = useState('');
  const [closingDate, setClosingDate] = useState('');
  const [status, setStatus] = useState<JobStatus>('OPEN');

  const [skills, setSkills] = useState<SkillRow[]>([]);
  const [newSkill, setNewSkill] = useState('');
  const [newSkillReq, setNewSkillReq] = useState(true);

  useEffect(() => {
    jobsApi.categories().then(setCategories).catch(() => {});
    if (isEdit && id) {
      jobsApi
        .getById(Number(id))
        .then((job) => {
          setTitle(job.title);
          setDescription(job.description);
          setRequirements(job.requirements || '');
          setLocation(job.location);
          setWorkMode(job.workMode);
          setEmploymentType(job.employmentType);
          setExperienceLevel(job.experienceLevel);
          setMinExp(job.minExperienceYears);
          setMaxExp(job.maxExperienceYears != null ? String(job.maxExperienceYears) : '');
          setSalaryMin(job.salaryMin != null ? String(job.salaryMin) : '');
          setSalaryMax(job.salaryMax != null ? String(job.salaryMax) : '');
          setCurrency(job.currency);
          setCategoryId(job.category?.id != null ? String(job.category.id) : '');
          setClosingDate(job.closingDate || '');
          setStatus(job.status);
          setSkills(job.skills.map((s) => ({ skillName: s.skillName, required: s.required })));
        })
        .catch((err) => showToast(extractErrorMessage(err), 'error'))
        .finally(() => setLoading(false));
    }
  }, [id, isEdit, showToast]);

  const addSkillTag = () => {
    const clean = newSkill.trim();
    if (!clean) return;
    if (!skills.some((s) => s.skillName.toLowerCase() === clean.toLowerCase())) {
      setSkills([...skills, { skillName: clean, required: newSkillReq }]);
    }
    setNewSkill('');
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    const payload = {
      title,
      description,
      requirements: requirements || null,
      location,
      workMode,
      employmentType,
      experienceLevel,
      minExperienceYears: Number(minExp),
      maxExperienceYears: maxExp ? Number(maxExp) : null,
      salaryMin: salaryMin ? Number(salaryMin) : null,
      salaryMax: salaryMax ? Number(salaryMax) : null,
      currency,
      categoryId: categoryId ? Number(categoryId) : null,
      closingDate: closingDate || null,
      status,
      skills,
    };

    try {
      if (isEdit && id) {
        await recruiterApi.updateJob(Number(id), payload);
        showToast('Job updated.', 'success');
      } else {
        await recruiterApi.createJob(payload);
        showToast('Job published!', 'success');
      }
      navigate('/recruiter/jobs');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <LoadingSpinner label="Loading job..." />;

  return (
    <div className="max-w-3xl space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">{isEdit ? 'Edit Job Posting' : 'Post a New Job'}</h1>

      <form onSubmit={handleSubmit} className="card p-6 space-y-5">
        <div className="grid gap-4 sm:grid-cols-2">
          <div className="sm:col-span-2">
            <label className="label-text">Job Title</label>
            <input required minLength={3} className="input-field" placeholder="Senior Backend Engineer (Java 21)" value={title} onChange={(e) => setTitle(e.target.value)} />
          </div>
          <div>
            <label className="label-text">Category</label>
            <select className="input-field" value={categoryId} onChange={(e) => setCategoryId(e.target.value)}>
              <option value="">Select Category</option>
              {categories.map((c) => (
                <option key={c.id} value={c.id}>{c.name}</option>
              ))}
            </select>
          </div>
          <div>
            <label className="label-text">Location</label>
            <input required className="input-field" placeholder="Bengaluru / Remote" value={location} onChange={(e) => setLocation(e.target.value)} />
          </div>
          <div>
            <label className="label-text">Work Mode</label>
            <select className="input-field" value={workMode} onChange={(e) => setWorkMode(e.target.value as WorkMode)}>
              <option value="REMOTE">Remote</option>
              <option value="HYBRID">Hybrid</option>
              <option value="ONSITE">Onsite</option>
            </select>
          </div>
          <div>
            <label className="label-text">Employment Type</label>
            <select className="input-field" value={employmentType} onChange={(e) => setEmploymentType(e.target.value as EmploymentType)}>
              <option value="FULL_TIME">Full Time</option>
              <option value="PART_TIME">Part Time</option>
              <option value="CONTRACT">Contract</option>
              <option value="INTERNSHIP">Internship</option>
            </select>
          </div>
          <div>
            <label className="label-text">Experience Level</label>
            <select className="input-field" value={experienceLevel} onChange={(e) => setExperienceLevel(e.target.value as ExperienceLevel)}>
              <option value="ENTRY">Entry</option>
              <option value="MID">Mid</option>
              <option value="SENIOR">Senior</option>
              <option value="LEAD">Lead</option>
            </select>
          </div>
          <div>
            <label className="label-text">Status</label>
            <select className="input-field" value={status} onChange={(e) => setStatus(e.target.value as JobStatus)}>
              <option value="OPEN">Open</option>
              <option value="DRAFT">Draft</option>
              <option value="PAUSED">Paused</option>
              <option value="CLOSED">Closed</option>
            </select>
          </div>
          <div>
            <label className="label-text">Min Years Experience</label>
            <input type="number" min={0} max={50} className="input-field" value={minExp} onChange={(e) => setMinExp(Number(e.target.value))} />
          </div>
          <div>
            <label className="label-text">Max Years Experience</label>
            <input type="number" min={0} max={60} className="input-field" value={maxExp} onChange={(e) => setMaxExp(e.target.value)} />
          </div>
          <div>
            <label className="label-text">Salary Min</label>
            <input type="number" min={0} className="input-field" value={salaryMin} onChange={(e) => setSalaryMin(e.target.value)} />
          </div>
          <div>
            <label className="label-text">Salary Max</label>
            <input type="number" min={0} className="input-field" value={salaryMax} onChange={(e) => setSalaryMax(e.target.value)} />
          </div>
          <div>
            <label className="label-text">Currency</label>
            <input className="input-field" maxLength={10} value={currency} onChange={(e) => setCurrency(e.target.value)} />
          </div>
          <div>
            <label className="label-text">Closing Date</label>
            <input type="date" className="input-field" value={closingDate} onChange={(e) => setClosingDate(e.target.value)} />
          </div>
        </div>

        <div>
          <label className="label-text">Role Description (min 20 chars)</label>
          <textarea required minLength={20} rows={5} className="input-field" value={description} onChange={(e) => setDescription(e.target.value)} />
        </div>

        <div>
          <label className="label-text">Requirements</label>
          <textarea rows={3} className="input-field" value={requirements} onChange={(e) => setRequirements(e.target.value)} />
        </div>

        {/* Skills Builder */}
        <div className="border-t border-slate-200 pt-4 space-y-3">
          <label className="label-text">Skills (used for Smart Job Matching)</label>
          <div className="flex flex-wrap gap-2">
            {skills.map((s, idx) => (
              <span
                key={s.skillName}
                className={`inline-flex items-center gap-1.5 rounded-lg px-2.5 py-1 text-xs font-medium ${
                  s.required ? 'bg-brand-50 text-brand-700' : 'bg-slate-100 text-slate-700'
                }`}
              >
                {s.skillName} ({s.required ? 'Required' : 'Preferred'})
                <button type="button" onClick={() => setSkills(skills.filter((_, i) => i !== idx))}>
                  <X className="h-3.5 w-3.5" />
                </button>
              </span>
            ))}
          </div>
          <div className="flex flex-wrap gap-2">
            <input
              className="input-field flex-1 min-w-[180px]"
              placeholder="Add skill (e.g. PostgreSQL)"
              value={newSkill}
              onChange={(e) => setNewSkill(e.target.value)}
            />
            <label className="flex items-center gap-1.5 text-xs text-slate-700 px-2">
              <input type="checkbox" checked={newSkillReq} onChange={(e) => setNewSkillReq(e.target.checked)} /> Required
            </label>
            <button type="button" onClick={addSkillTag} className="btn-secondary">
              <Plus className="h-4 w-4" /> Add
            </button>
          </div>
        </div>

        <div className="flex justify-end gap-2 pt-2">
          <button type="button" onClick={() => navigate('/recruiter/jobs')} className="btn-secondary">
            Cancel
          </button>
          <button type="submit" disabled={submitting} className="btn-primary">
            {submitting ? 'Saving...' : isEdit ? 'Update Job' : 'Publish Job'}
          </button>
        </div>
      </form>
    </div>
  );
};
