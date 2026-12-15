import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { AuthProvider } from '../context/AuthContext';
import { ToastProvider } from '../context/ToastContext';
import { AppRoutes } from '../App';
import { jobsApi, authApi } from '../api/endpoints';

vi.mock('../api/endpoints', async () => {
  const actual = await vi.importActual<typeof import('../api/endpoints')>('../api/endpoints');
  return {
    ...actual,
    authApi: {
      register: vi.fn(),
      login: vi.fn(),
      logout: vi.fn(),
      me: vi.fn(),
    },
    jobsApi: {
      search: vi.fn(),
      getById: vi.fn(),
      getMatch: vi.fn(),
      report: vi.fn(),
      categories: vi.fn(),
      companies: vi.fn(),
    },
  };
});

function renderAt(path: string) {
  return render(
    <MemoryRouter initialEntries={[path]}>
      <ToastProvider>
        <AuthProvider>
          <AppRoutes />
        </AuthProvider>
      </ToastProvider>
    </MemoryRouter>
  );
}

describe('HireFlow Frontend', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    vi.mocked(jobsApi.categories).mockResolvedValue([]);
    vi.mocked(jobsApi.search).mockResolvedValue({
      content: [
        {
          id: 1,
          title: 'Java Spring Boot Engineer',
          companyId: 10,
          companyName: 'Acme Tech',
          companyVerified: true,
          location: 'Remote',
          workMode: 'REMOTE',
          employmentType: 'FULL_TIME',
          experienceLevel: 'MID',
          minExperienceYears: 2,
          currency: 'USD',
          status: 'OPEN',
          createdAt: new Date().toISOString(),
          skills: [{ skillId: 1, skillName: 'Java', required: true }],
        },
      ],
      page: 0,
      size: 10,
      totalElements: 1,
      totalPages: 1,
      first: true,
      last: true,
    });
  });

  it('renders landing page hero and calls to action', () => {
    renderAt('/');
    expect(screen.getByText(/Hire faster with transparent talent matching/i)).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /Explore Open Jobs/i })).toBeInTheDocument();
  });

  it('validates login form and authenticates valid user', async () => {
    const user = userEvent.setup();
    vi.mocked(authApi.login).mockResolvedValue({
      accessToken: 'jwt-token',
      refreshToken: 'refresh-token',
      tokenType: 'Bearer',
      expiresInSeconds: 900,
      user: {
        id: 1,
        email: 'jane@hireflow.dev',
        fullName: 'Jane Candidate',
        role: 'CANDIDATE',
        status: 'ACTIVE',
        createdAt: new Date().toISOString(),
      },
    });

    renderAt('/login');
    await user.click(screen.getByRole('button', { name: /Sign in/i }));
    expect(await screen.findByText(/Enter a valid email address/i)).toBeInTheDocument();

    await user.type(screen.getByLabelText(/Email/i), 'jane@hireflow.dev');
    await user.type(screen.getByLabelText(/Password/i), 'SecurePass1');
    await user.click(screen.getByRole('button', { name: /Sign in/i }));

    await waitFor(() => {
      expect(authApi.login).toHaveBeenCalledWith({
        email: 'jane@hireflow.dev',
        password: 'SecurePass1',
      });
    });
  });

  it('reveals recruiter company fields when switching role on register page', async () => {
    const user = userEvent.setup();
    renderAt('/register');
    expect(screen.queryByPlaceholderText(/Acme Corp/i)).not.toBeInTheDocument();

    await user.click(screen.getByRole('button', { name: /Recruiter \/ Employer/i }));
    expect(screen.getByPlaceholderText(/Acme Corp/i)).toBeInTheDocument();
  });

  it('renders job listings fetched from REST API', async () => {
    renderAt('/jobs');
    expect(await screen.findByText('Java Spring Boot Engineer')).toBeInTheDocument();
    expect(screen.getByText('Acme Tech')).toBeInTheDocument();
  });

  it('redirects unauthenticated access on protected route to login', async () => {
    renderAt('/candidate/dashboard');
    expect(await screen.findByText(/Sign in to HireFlow/i)).toBeInTheDocument();
  });
});
