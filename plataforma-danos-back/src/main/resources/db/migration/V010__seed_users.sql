-- V010__seed_users.sql
-- Usuarios iniciales del sistema. Passwords: Admin1234! (BCrypt strength=12)
-- NUNCA cambiar hashes aquí — rotar passwords vía herramienta de admin.

INSERT INTO users (id, email, password, role, active, created_at, updated_at)
VALUES (
  '00000000-0000-0000-0000-000000000001',
  'ejecutivo@ohs.com',
  '$2b$12$0U44IiAx9F9qaOqfWrZjk.f4jQmtMGz3P0nU/LEHY7sGwOe4l/Pui',
  'EJECUTIVO_CUENTA',
  true,
  now(),
  now()
),
(
  '00000000-0000-0000-0000-000000000002',
  'admin@ohs.com',
  '$2b$12$22EofrtbN2e7H.RoEU1I6u0KeAwS1xTEFgJXr03y9agJp6tRVaDWO',
  'ADMINISTRADOR',
  true,
  now(),
  now()
)
ON CONFLICT (email) DO NOTHING;
