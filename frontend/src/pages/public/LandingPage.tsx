import React from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, Briefcase, CheckCircle2, ShieldCheck, Sparkles, TrendingUp } from 'lucide-react';

export const LandingPage: React.FC = () => (
  <div>
    {/* Hero */}
    <section className="relative overflow-hidden bg-gradient-to-b from-white to-slate-50 border-b border-slate-200">
      <div className="mx-auto max-w-7xl px-4 py-20 sm:px-6 lg:px-8 lg:py-28">
        <div className="max-w-3xl">
          <span className="inline-flex items-center gap-1.5 rounded-full border border-brand-200 bg-brand-50 px-3 py-1 text-xs font-semibold text-brand-700">
            <Sparkles className="h-3.5 w-3.5" /> Smart Recruitment &amp; Pipeline Platform
          </span>
          <h1 className="mt-6 text-4xl font-bold tracking-tight text-navy-900 sm:text-5xl lg:text-6xl">
            Hire faster with transparent talent matching.
          </h1>
          <p className="mt-6 text-lg leading-relaxed text-slate-600">
            HireFlow connects software engineers, product builders, and verified employers in one unified
            workspace—featuring weighted skill compatibility, structured application tracking, and
            conflict-free interview scheduling.
          </p>
          <div className="mt-8 flex flex-wrap gap-3">
            <Link to="/jobs" className="btn-primary px-6 py-3 text-base">
              Explore Open Jobs <ArrowRight className="h-4 w-4" />
            </Link>
            <Link to="/register" className="btn-secondary px-6 py-3 text-base">
              Create Free Account
            </Link>
          </div>
        </div>
      </div>
    </section>

    {/* Value Props */}
    <section className="mx-auto max-w-7xl px-4 py-16 sm:px-6 lg:px-8">
      <div className="grid gap-6 md:grid-cols-3">
        <div className="card p-6">
          <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-brand-50 text-brand-600">
            <Sparkles className="h-5 w-5" />
          </div>
          <h3 className="mt-4 text-base font-semibold text-slate-900">Weighted Job Matching</h3>
          <p className="mt-2 text-sm text-slate-600">
            Every role displays a transparent match breakdown across skills, years of experience,
            work mode, and location—showing both matched and missing skills.
          </p>
        </div>
        <div className="card p-6">
          <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-emerald-50 text-emerald-600">
            <TrendingUp className="h-5 w-5" />
          </div>
          <h3 className="mt-4 text-base font-semibold text-slate-900">Full Pipeline Traceability</h3>
          <p className="mt-2 text-sm text-slate-600">
            Candidates follow every transition from Applied to Selected with timestamps and notes,
            while recruiters manage structured hiring stages and private evaluations.
          </p>
        </div>
        <div className="card p-6">
          <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-slate-100 text-navy-900">
            <ShieldCheck className="h-5 w-5" />
          </div>
          <h3 className="mt-4 text-base font-semibold text-slate-900">Enterprise-Grade Security</h3>
          <p className="mt-2 text-sm text-slate-600">
            Stateless JWT authentication, rotating refresh tokens, BCrypt hashing, verified PDF
            resume storage, company isolation, and immutable admin audit logs.
          </p>
        </div>
      </div>

      {/* Role Workflows */}
      <div className="mt-16 grid gap-8 md:grid-cols-2">
        <div className="card p-8">
          <div className="flex items-center gap-2 text-brand-600 text-xs font-semibold uppercase tracking-wider">
            <Briefcase className="h-4 w-4" /> For Candidates
          </div>
          <h2 className="mt-2 text-2xl font-bold text-slate-900">Stand out with structured profiles</h2>
          <ul className="mt-4 space-y-2.5 text-sm text-slate-600">
            <li className="flex items-center gap-2"><CheckCircle2 className="h-4 w-4 text-emerald-600" /> Manage education, experience, certifications &amp; skills</li>
            <li className="flex items-center gap-2"><CheckCircle2 className="h-4 w-4 text-emerald-600" /> Upload &amp; manage multiple verified PDF resumes</li>
            <li className="flex items-center gap-2"><CheckCircle2 className="h-4 w-4 text-emerald-600" /> Track interview schedules &amp; real-time notifications</li>
          </ul>
          <Link to="/register" className="btn-primary mt-6">Join as Candidate</Link>
        </div>
        <div className="card p-8">
          <div className="flex items-center gap-2 text-navy-800 text-xs font-semibold uppercase tracking-wider">
            <ShieldCheck className="h-4 w-4" /> For Recruiters
          </div>
          <h2 className="mt-2 text-2xl font-bold text-slate-900">Hire with data-driven clarity</h2>
          <ul className="mt-4 space-y-2.5 text-sm text-slate-600">
            <li className="flex items-center gap-2"><CheckCircle2 className="h-4 w-4 text-emerald-600" /> Publish roles with required &amp; preferred skill tags</li>
            <li className="flex items-center gap-2"><CheckCircle2 className="h-4 w-4 text-emerald-600" /> Schedule conflict-checked interviews with candidates</li>
            <li className="flex items-center gap-2"><CheckCircle2 className="h-4 w-4 text-emerald-600" /> Monitor funnel conversion &amp; selection analytics</li>
          </ul>
          <Link to="/register" className="btn-secondary mt-6">Join as Recruiter</Link>
        </div>
      </div>
    </section>
  </div>
);
