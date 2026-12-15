import React, { useEffect, useState } from 'react';
import { Plus, Trash2, Upload } from 'lucide-react';
import { candidateApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { CandidateProfile, EmploymentType, SkillProficiency, WorkMode } from '../../types/api';
import { LoadingSpinner } from '../../components/ui/UiPrimitives';

export const CandidateProfilePage: React.FC = () => {
  const { showToast } = useToast();
  const [profile, setProfile] = useState<CandidateProfile | null>(null);
  const [loading, setLoading] = useState(true);

  const [fullName, setFullName] = useState('');
  const [phone, setPhone] = useState('');
  const [headline, setHeadline] = useState('');
  const [summary, setSummary] = useState('');
  const [location, setLocation] = useState('');
  const [yoe, setYoe] = useState(0);
  const [workMode, setWorkMode] = useState<WorkMode | ''>('');
  const [empType, setEmpType] = useState<EmploymentType | ''>('');
  const [expectedSalary, setExpectedSalary] = useState('');

  // Skill form
  const [skillName, setSkillName] = useState('');
  const [proficiency, setProficiency] = useState<SkillProficiency>('INTERMEDIATE');
  const [skillYoe, setSkillYoe] = useState(1);

  // Education form
  const [institution, setInstitution] = useState('');
  const [degree, setDegree] = useState('');
  const [fieldOfStudy, setFieldOfStudy] = useState('');
  const [eduStart, setEduStart] = useState('');
  const [eduEnd, setEduEnd] = useState('');
  const [grade, setGrade] = useState('');

  // Experience form
  const [expCompany, setExpCompany] = useState('');
  const [expTitle, setExpTitle] = useState('');
  const [expLocation, setExpLocation] = useState('');
  const [expStart, setExpStart] = useState('');
  const [expEnd, setExpEnd] = useState('');
  const [expCurrent, setExpCurrent] = useState(false);

  // Certification form
  const [certName, setCertName] = useState('');
  const [certOrg, setCertOrg] = useState('');
  const [certDate, setCertDate] = useState('');

  const load = async () => {
    setLoading(true);
    try {
      const p = await candidateApi.getProfile();
      setProfile(p);
      setFullName(p.fullName);
      setPhone(p.phone || '');
      setHeadline(p.headline || '');
      setSummary(p.summary || '');
      setLocation(p.location || '');
      setYoe(p.yearsOfExperience || 0);
      setWorkMode(p.preferredWorkMode || '');
      setEmpType(p.preferredEmploymentType || '');
      setExpectedSalary(p.expectedSalary != null ? String(p.expectedSalary) : '');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const saveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const updated = await candidateApi.updateProfile({
        fullName,
        phone: phone || undefined,
        headline: headline || undefined,
        summary: summary || undefined,
        location: location || undefined,
        yearsOfExperience: Number(yoe),
        preferredWorkMode: workMode || null,
        preferredEmploymentType: empType || null,
        expectedSalary: expectedSalary ? Number(expectedSalary) : null,
        openToWork: profile?.openToWork ?? true,
      });
      setProfile(updated);
      showToast('Profile saved.', 'success');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleAvatarUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    try {
      await candidateApi.uploadAvatar(file);
      showToast('Profile picture updated.', 'success');
      void load();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const addSkill = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await candidateApi.addSkill({ skillName, proficiencyLevel: proficiency, yearsOfExperience: Number(skillYoe) });
      setSkillName('');
      showToast('Skill added.', 'success');
      void load();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const addEducation = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await candidateApi.addEducation({
        institution,
        degree,
        fieldOfStudy: fieldOfStudy || undefined,
        startDate: eduStart,
        endDate: eduEnd || undefined,
        grade: grade || undefined,
      });
      setInstitution('');
      setDegree('');
      setFieldOfStudy('');
      setEduStart('');
      setEduEnd('');
      setGrade('');
      showToast('Education added.', 'success');
      void load();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const addExperience = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await candidateApi.addExperience({
        companyName: expCompany,
        jobTitle: expTitle,
        location: expLocation || undefined,
        startDate: expStart,
        endDate: expCurrent ? undefined : expEnd || undefined,
        current: expCurrent,
      });
      setExpCompany('');
      setExpTitle('');
      setExpLocation('');
      setExpStart('');
      setExpEnd('');
      setExpCurrent(false);
      showToast('Experience added.', 'success');
      void load();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const addCertification = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await candidateApi.addCertification({
        name: certName,
        issuingOrganization: certOrg,
        issueDate: certDate || undefined,
      });
      setCertName('');
      setCertOrg('');
      setCertDate('');
      showToast('Certification added.', 'success');
      void load();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  if (loading) return <LoadingSpinner label="Loading profile..." />;
  if (!profile) return null;

  return (
    <div className="space-y-8">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">My Professional Profile</h1>
          <p className="text-sm text-slate-500">Keep your skills, experience, and preferences current for better matches.</p>
        </div>
        <label className="btn-secondary cursor-pointer">
          <Upload className="h-4 w-4" /> Upload Photo
          <input type="file" accept="image/png,image/jpeg,image/webp" className="hidden" onChange={handleAvatarUpload} />
        </label>
      </div>

      {/* Core Info */}
      <form onSubmit={saveProfile} className="card p-6 space-y-4">
        <h2 className="text-base font-semibold text-slate-900">Basic Information &amp; Preferences</h2>
        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className="label-text">Full Name</label>
            <input required className="input-field" value={fullName} onChange={(e) => setFullName(e.target.value)} />
          </div>
          <div>
            <label className="label-text">Phone</label>
            <input className="input-field" value={phone} onChange={(e) => setPhone(e.target.value)} />
          </div>
          <div>
            <label className="label-text">Headline</label>
            <input className="input-field" placeholder="Full Stack Java & React Developer" value={headline} onChange={(e) => setHeadline(e.target.value)} />
          </div>
          <div>
            <label className="label-text">Location</label>
            <input className="input-field" placeholder="Bengaluru, India" value={location} onChange={(e) => setLocation(e.target.value)} />
          </div>
          <div>
            <label className="label-text">Years of Experience</label>
            <input type="number" min={0} max={60} className="input-field" value={yoe} onChange={(e) => setYoe(Number(e.target.value))} />
          </div>
          <div>
            <label className="label-text">Expected Annual Salary (USD)</label>
            <input type="number" min={0} className="input-field" value={expectedSalary} onChange={(e) => setExpectedSalary(e.target.value)} />
          </div>
          <div>
            <label className="label-text">Preferred Work Mode</label>
            <select className="input-field" value={workMode} onChange={(e) => setWorkMode(e.target.value as WorkMode | '')}>
              <option value="">Any</option>
              <option value="REMOTE">Remote</option>
              <option value="HYBRID">Hybrid</option>
              <option value="ONSITE">Onsite</option>
            </select>
          </div>
          <div>
            <label className="label-text">Preferred Employment Type</label>
            <select className="input-field" value={empType} onChange={(e) => setEmpType(e.target.value as EmploymentType | '')}>
              <option value="">Any</option>
              <option value="FULL_TIME">Full Time</option>
              <option value="PART_TIME">Part Time</option>
              <option value="CONTRACT">Contract</option>
              <option value="INTERNSHIP">Internship</option>
            </select>
          </div>
        </div>
        <div>
          <label className="label-text">Professional Summary</label>
          <textarea rows={3} className="input-field" value={summary} onChange={(e) => setSummary(e.target.value)} />
        </div>
        <div className="flex justify-end">
          <button type="submit" className="btn-primary">Save Profile</button>
        </div>
      </form>

      {/* Skills */}
      <div className="card p-6 space-y-4">
        <h2 className="text-base font-semibold text-slate-900">Skills</h2>
        <div className="flex flex-wrap gap-2">
          {profile.skills.map((s) => (
            <span key={s.id} className="inline-flex items-center gap-2 rounded-lg border border-slate-200 bg-slate-50 px-3 py-1.5 text-xs font-medium">
              {s.skillName} ({s.proficiencyLevel}, {s.yearsOfExperience}y)
              <button
                onClick={async () => {
                  await candidateApi.removeSkill(s.id);
                  void load();
                }}
                className="text-slate-400 hover:text-rose-600"
              >
                <Trash2 className="h-3.5 w-3.5" />
              </button>
            </span>
          ))}
        </div>
        <form onSubmit={addSkill} className="grid gap-3 sm:grid-cols-4 pt-2">
          <input required className="input-field" placeholder="Skill (e.g. Spring Boot)" value={skillName} onChange={(e) => setSkillName(e.target.value)} />
          <select className="input-field" value={proficiency} onChange={(e) => setProficiency(e.target.value as SkillProficiency)}>
            <option value="BEGINNER">Beginner</option>
            <option value="INTERMEDIATE">Intermediate</option>
            <option value="ADVANCED">Advanced</option>
            <option value="EXPERT">Expert</option>
          </select>
          <input type="number" min={0} max={50} className="input-field" value={skillYoe} onChange={(e) => setSkillYoe(Number(e.target.value))} />
          <button type="submit" className="btn-secondary"><Plus className="h-4 w-4" /> Add Skill</button>
        </form>
      </div>

      {/* Education */}
      <div className="card p-6 space-y-4">
        <h2 className="text-base font-semibold text-slate-900">Education</h2>
        {profile.educations.map((ed) => (
          <div key={ed.id} className="flex items-start justify-between border-b border-slate-100 pb-3 text-sm">
            <div>
              <div className="font-semibold text-slate-900">{ed.degree} {ed.fieldOfStudy ? `in ${ed.fieldOfStudy}` : ''}</div>
              <div className="text-slate-600">{ed.institution} {ed.grade ? `· ${ed.grade}` : ''}</div>
              <div className="text-xs text-slate-400">{ed.startDate} – {ed.endDate || 'Present'}</div>
            </div>
            <button onClick={async () => { await candidateApi.deleteEducation(ed.id); void load(); }} className="text-slate-400 hover:text-rose-600">
              <Trash2 className="h-4 w-4" />
            </button>
          </div>
        ))}
        <form onSubmit={addEducation} className="grid gap-3 sm:grid-cols-3 pt-2">
          <input required className="input-field" placeholder="Institution" value={institution} onChange={(e) => setInstitution(e.target.value)} />
          <input required className="input-field" placeholder="Degree (e.g. B.Tech)" value={degree} onChange={(e) => setDegree(e.target.value)} />
          <input className="input-field" placeholder="Field of Study" value={fieldOfStudy} onChange={(e) => setFieldOfStudy(e.target.value)} />
          <input required type="date" className="input-field" value={eduStart} onChange={(e) => setEduStart(e.target.value)} />
          <input type="date" className="input-field" value={eduEnd} onChange={(e) => setEduEnd(e.target.value)} />
          <input className="input-field" placeholder="GPA / Grade" value={grade} onChange={(e) => setGrade(e.target.value)} />
          <button type="submit" className="btn-secondary sm:col-span-3 justify-self-start"><Plus className="h-4 w-4" /> Add Education</button>
        </form>
      </div>

      {/* Experience */}
      <div className="card p-6 space-y-4">
        <h2 className="text-base font-semibold text-slate-900">Work Experience</h2>
        {profile.experiences.map((ex) => (
          <div key={ex.id} className="flex items-start justify-between border-b border-slate-100 pb-3 text-sm">
            <div>
              <div className="font-semibold text-slate-900">{ex.jobTitle} at {ex.companyName}</div>
              <div className="text-xs text-slate-400">{ex.startDate} – {ex.current ? 'Present' : ex.endDate}</div>
            </div>
            <button onClick={async () => { await candidateApi.deleteExperience(ex.id); void load(); }} className="text-slate-400 hover:text-rose-600">
              <Trash2 className="h-4 w-4" />
            </button>
          </div>
        ))}
        <form onSubmit={addExperience} className="grid gap-3 sm:grid-cols-3 pt-2">
          <input required className="input-field" placeholder="Company" value={expCompany} onChange={(e) => setExpCompany(e.target.value)} />
          <input required className="input-field" placeholder="Job Title" value={expTitle} onChange={(e) => setExpTitle(e.target.value)} />
          <input className="input-field" placeholder="Location" value={expLocation} onChange={(e) => setExpLocation(e.target.value)} />
          <input required type="date" className="input-field" value={expStart} onChange={(e) => setExpStart(e.target.value)} />
          <input type="date" disabled={expCurrent} className="input-field" value={expEnd} onChange={(e) => setExpEnd(e.target.value)} />
          <label className="flex items-center gap-2 text-sm text-slate-700">
            <input type="checkbox" checked={expCurrent} onChange={(e) => setExpCurrent(e.target.checked)} /> Currently working here
          </label>
          <button type="submit" className="btn-secondary sm:col-span-3 justify-self-start"><Plus className="h-4 w-4" /> Add Experience</button>
        </form>
      </div>

      {/* Certifications */}
      <div className="card p-6 space-y-4">
        <h2 className="text-base font-semibold text-slate-900">Certifications</h2>
        {profile.certifications.map((c) => (
          <div key={c.id} className="flex items-start justify-between border-b border-slate-100 pb-3 text-sm">
            <div>
              <div className="font-semibold text-slate-900">{c.name}</div>
              <div className="text-slate-600">{c.issuingOrganization}</div>
            </div>
            <button onClick={async () => { await candidateApi.deleteCertification(c.id); void load(); }} className="text-slate-400 hover:text-rose-600">
              <Trash2 className="h-4 w-4" />
            </button>
          </div>
        ))}
        <form onSubmit={addCertification} className="grid gap-3 sm:grid-cols-4 pt-2">
          <input required className="input-field" placeholder="Certification Name" value={certName} onChange={(e) => setCertName(e.target.value)} />
          <input required className="input-field" placeholder="Issuing Organization" value={certOrg} onChange={(e) => setCertOrg(e.target.value)} />
          <input type="date" className="input-field" value={certDate} onChange={(e) => setCertDate(e.target.value)} />
          <button type="submit" className="btn-secondary"><Plus className="h-4 w-4" /> Add Certification</button>
        </form>
      </div>
    </div>
  );
};
