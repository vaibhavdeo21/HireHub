import React, { useEffect, useState } from 'react';
import { Upload } from 'lucide-react';
import { recruiterApi } from '../../api/endpoints';
import { extractErrorMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { Company } from '../../types/api';
import { LoadingSpinner, StatusBadge } from '../../components/ui/UiPrimitives';

export const RecruiterCompanyPage: React.FC = () => {
  const { showToast } = useToast();
  const [company, setCompany] = useState<Company | null>(null);
  const [loading, setLoading] = useState(true);

  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [website, setWebsite] = useState('');
  const [industry, setIndustry] = useState('');
  const [companySize, setCompanySize] = useState('');
  const [location, setLocation] = useState('');

  useEffect(() => {
    recruiterApi
      .getCompany()
      .then((c) => {
        setCompany(c);
        setName(c.name);
        setDescription(c.description || '');
        setWebsite(c.website || '');
        setIndustry(c.industry || '');
        setCompanySize(c.companySize || '');
        setLocation(c.location || '');
      })
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const saved = await recruiterApi.saveCompany({
        name,
        description: description || undefined,
        website: website || undefined,
        industry: industry || undefined,
        companySize: companySize || undefined,
        location: location || undefined,
      });
      setCompany(saved);
      showToast('Company profile saved.', 'success');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleLogoUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    try {
      const updated = await recruiterApi.uploadCompanyLogo(file);
      setCompany(updated);
      showToast('Company logo updated.', 'success');
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  if (loading) return <LoadingSpinner label="Loading company profile..." />;

  return (
    <div className="max-w-3xl space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-3">
            <h1 className="text-2xl font-bold text-slate-900">Company Profile</h1>
            {company && <StatusBadge status={company.verificationStatus} />}
          </div>
          <p className="text-sm text-slate-500">Manage your employer brand visible to candidates.</p>
        </div>
        {company && (
          <label className="btn-secondary cursor-pointer">
            <Upload className="h-4 w-4" /> Upload Logo
            <input type="file" accept="image/png,image/jpeg,image/webp" className="hidden" onChange={handleLogoUpload} />
          </label>
        )}
      </div>

      <form onSubmit={handleSubmit} className="card p-6 space-y-4">
        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className="label-text">Company Name</label>
            <input required className="input-field" value={name} onChange={(e) => setName(e.target.value)} />
          </div>
          <div>
            <label className="label-text">Website</label>
            <input className="input-field" placeholder="https://company.com" value={website} onChange={(e) => setWebsite(e.target.value)} />
          </div>
          <div>
            <label className="label-text">Industry</label>
            <input className="input-field" placeholder="Cloud Infrastructure" value={industry} onChange={(e) => setIndustry(e.target.value)} />
          </div>
          <div>
            <label className="label-text">Company Size</label>
            <input className="input-field" placeholder="50-200 employees" value={companySize} onChange={(e) => setCompanySize(e.target.value)} />
          </div>
          <div className="sm:col-span-2">
            <label className="label-text">Headquarters Location</label>
            <input className="input-field" placeholder="Bengaluru / Remote" value={location} onChange={(e) => setLocation(e.target.value)} />
          </div>
        </div>
        <div>
          <label className="label-text">About Company</label>
          <textarea rows={4} className="input-field" value={description} onChange={(e) => setDescription(e.target.value)} />
        </div>
        <div className="flex justify-end">
          <button type="submit" className="btn-primary">Save Company Profile</button>
        </div>
      </form>
    </div>
  );
};
