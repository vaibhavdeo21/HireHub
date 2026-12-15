import React from 'react';

export const AboutPage: React.FC = () => (
  <div className="mx-auto max-w-4xl px-4 py-14 sm:px-6 lg:px-8 space-y-8">
    <div>
      <h1 className="text-3xl font-bold text-slate-900">About HireFlow</h1>
      <p className="mt-3 text-base text-slate-600 leading-relaxed">
        HireFlow is a full-stack Smart Job Application &amp; Recruitment Management System engineered with
        Java 21, Spring Boot 3, PostgreSQL, Flyway, React, TypeScript, and Tailwind CSS.
      </p>
    </div>
    <div className="grid gap-6 sm:grid-cols-2">
      <div className="card p-6">
        <h2 className="text-base font-semibold text-slate-900">Weighted Matching Algorithm</h2>
        <p className="mt-2 text-sm text-slate-600">
          Evaluates required/preferred skill overlap (50%), experience compatibility (25%), location &amp;
          work mode fit (15%), and employment type preference (10%) without using protected attributes.
        </p>
      </div>
      <div className="card p-6">
        <h2 className="text-base font-semibold text-slate-900">Security &amp; Isolation</h2>
        <p className="mt-2 text-sm text-slate-600">
          Stateless JWT access tokens, rotating refresh tokens with reuse detection, BCrypt hashing,
          role-based route guards, and company-scoped recruiter access controls.
        </p>
      </div>
    </div>
  </div>
);
