import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { extractErrorMessage } from '../../api/client';

const registerSchema = z.object({
  fullName: z.string().min(2, 'Full name must be at least 2 characters'),
  email: z.string().email('Enter a valid email address'),
  password: z
    .string()
    .min(8, 'Password must be at least 8 characters')
    .regex(/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).+$/, 'Include uppercase, lowercase, and a digit'),
  phone: z.string().optional(),
  role: z.enum(['CANDIDATE', 'RECRUITER']),
  companyName: z.string().optional(),
  jobTitle: z.string().optional(),
});

type RegisterForm = z.infer<typeof registerSchema>;

export const RegisterPage: React.FC = () => {
  const { register: registerAccount } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const [serverError, setServerError] = useState<string | null>(null);

  const {
    register,
    watch,
    setValue,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<RegisterForm>({
    resolver: zodResolver(registerSchema),
    defaultValues: { role: 'CANDIDATE' },
  });

  const selectedRole = watch('role');

  const onSubmit = async (data: RegisterForm) => {
    setServerError(null);
    try {
      const user = await registerAccount(data);
      showToast('Account created successfully!', 'success');
      navigate(user.role === 'CANDIDATE' ? '/candidate/dashboard' : '/recruiter/dashboard');
    } catch (err) {
      setServerError(extractErrorMessage(err, 'Registration failed.'));
    }
  };

  return (
    <div className="mx-auto max-w-lg px-4 py-14">
      <div className="card p-8">
        <h1 className="text-2xl font-bold text-slate-900">Create your HireFlow account</h1>
        <p className="mt-1 text-sm text-slate-500">Choose whether you are applying for jobs or hiring talent.</p>

        <div className="mt-5 grid grid-cols-2 gap-3">
          {(['CANDIDATE', 'RECRUITER'] as const).map((r) => (
            <button
              type="button"
              key={r}
              onClick={() => setValue('role', r)}
              className={`rounded-lg border px-4 py-2.5 text-sm font-semibold transition ${
                selectedRole === r
                  ? 'border-brand-600 bg-brand-50 text-brand-700'
                  : 'border-slate-200 bg-white text-slate-600 hover:bg-slate-50'
              }`}
            >
              {r === 'CANDIDATE' ? 'Job Seeker' : 'Recruiter / Employer'}
            </button>
          ))}
        </div>

        {serverError && (
          <div role="alert" className="mt-4 rounded-lg border border-rose-200 bg-rose-50 px-3 py-2 text-sm text-rose-800">
            {serverError}
          </div>
        )}

        <form onSubmit={handleSubmit(onSubmit)} className="mt-6 space-y-4">
          <div>
            <label className="label-text">Full Name</label>
            <input className="input-field" placeholder="Jane Doe" {...register('fullName')} />
            {errors.fullName && <p className="mt-1 text-xs text-rose-600">{errors.fullName.message}</p>}
          </div>
          <div>
            <label className="label-text">Email</label>
            <input type="email" className="input-field" placeholder="jane@example.com" {...register('email')} />
            {errors.email && <p className="mt-1 text-xs text-rose-600">{errors.email.message}</p>}
          </div>
          <div>
            <label className="label-text">Password</label>
            <input type="password" className="input-field" placeholder="Min 8 chars, upper/lower/digit" {...register('password')} />
            {errors.password && <p className="mt-1 text-xs text-rose-600">{errors.password.message}</p>}
          </div>
          <div>
            <label className="label-text">Phone (optional)</label>
            <input className="input-field" placeholder="+1 555 0100" {...register('phone')} />
          </div>

          {selectedRole === 'RECRUITER' && (
            <div className="grid gap-4 sm:grid-cols-2 rounded-lg bg-slate-50 p-4 border border-slate-200">
              <div>
                <label className="label-text">Company Name</label>
                <input className="input-field" placeholder="Acme Corp" {...register('companyName')} />
              </div>
              <div>
                <label className="label-text">Your Job Title</label>
                <input className="input-field" placeholder="Talent Lead" {...register('jobTitle')} />
              </div>
            </div>
          )}

          <button type="submit" disabled={isSubmitting} className="btn-primary w-full py-2.5">
            {isSubmitting ? 'Creating account...' : 'Create Account'}
          </button>
        </form>

        <p className="mt-6 text-center text-sm text-slate-600">
          Already registered?{' '}
          <Link to="/login" className="font-semibold text-brand-600 hover:underline">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
};
