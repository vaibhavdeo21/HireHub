-- =============================================================================
-- HireFlow V2 Seed Reference Data (Job Categories, Common Skills, Settings)
-- =============================================================================

INSERT INTO job_categories (name, slug, active) VALUES
    ('Software Engineering', 'software-engineering', TRUE),
    ('Backend Development', 'backend-development', TRUE),
    ('Frontend Development', 'frontend-development', TRUE),
    ('Full Stack Development', 'full-stack-development', TRUE),
    ('Data Science & Analytics', 'data-science-analytics', TRUE),
    ('DevOps & Cloud', 'devops-cloud', TRUE),
    ('Product Management', 'product-management', TRUE),
    ('UI/UX Design', 'ui-ux-design', TRUE),
    ('Quality Assurance', 'quality-assurance', TRUE),
    ('Cybersecurity', 'cybersecurity', TRUE);

INSERT INTO skills (name, normalized_name) VALUES
    ('Java', 'java'),
    ('Spring Boot', 'spring boot'),
    ('PostgreSQL', 'postgresql'),
    ('React', 'react'),
    ('TypeScript', 'typescript'),
    ('JavaScript', 'javascript'),
    ('Docker', 'docker'),
    ('Kubernetes', 'kubernetes'),
    ('REST APIs', 'rest apis'),
    ('SQL', 'sql'),
    ('Python', 'python'),
    ('Git', 'git'),
    ('Tailwind CSS', 'tailwind css'),
    ('AWS', 'aws'),
    ('JUnit', 'junit'),
    ('Microservices', 'microservices');

INSERT INTO platform_settings (setting_key, setting_value, description) VALUES
    ('matching.weight.skills', '0.50', 'Weight for required and preferred skill overlap in smart job matching'),
    ('matching.weight.experience', '0.25', 'Weight for candidate years of experience compatibility'),
    ('matching.weight.location', '0.15', 'Weight for work mode and location compatibility'),
    ('matching.weight.employment_type', '0.10', 'Weight for employment type preference compatibility'),
    ('uploads.resume.max_bytes', '5242880', 'Maximum allowed PDF resume file size in bytes (5 MB)'),
    ('auth.rate_limit.max_attempts', '10', 'Maximum auth requests allowed per IP window');
