-- V1__init.sql
-- Инициализация расширений, типов, функций, таблиц, триггеров, индексов и минимальных данных
-- (Под Postgres >= 12)

-- 0) Расширения
CREATE EXTENSION IF NOT EXISTS "pgcrypto";   -- gen_random_uuid()
CREATE EXTENSION IF NOT EXISTS "citext";     -- case-insensitive text type
CREATE EXTENSION IF NOT EXISTS "pg_trgm";    -- trigram (опционально для поиска)

-- 1) ENUM / TYPES
CREATE TYPE task_status AS ENUM (
  'BACKLOG', 'TODO', 'IN_PROGRESS', 'REVIEW', 'DONE', 'CLOSED'
);

CREATE TYPE task_priority AS ENUM ('LOW','MEDIUM','HIGH','CRITICAL');

CREATE TYPE project_status AS ENUM ('PLANNED','ACTIVE','ON_HOLD','COMPLETED','ARCHIVED');

CREATE TYPE notification_type AS ENUM ('TASK_ASSIGNED','COMMENT','PROJECT_INVITE','SYSTEM');

-- 2) Вспомогательные функции для триггеров
CREATE OR REPLACE FUNCTION trg_set_timestamp()
RETURNS TRIGGER LANGUAGE plpgsql AS $$
BEGIN
  NEW.updated_at = now();
  RETURN NEW;
END;
$$;

-- Функция для обновления tsvector для задач (полнотекстовый поиск)
CREATE OR REPLACE FUNCTION tasks_tsvector_update() RETURNS trigger AS $$
BEGIN
  NEW.search_text :=
    setweight(to_tsvector('russian', coalesce(NEW.title,'')), 'A') ||
    setweight(to_tsvector('russian', coalesce(NEW.description,'')), 'B');
  RETURN NEW;
END
$$ LANGUAGE plpgsql;

-- 3) Таблицы

-- ROLES
CREATE TABLE roles (
  id           BIGSERIAL PRIMARY KEY,
  name         VARCHAR(50) NOT NULL UNIQUE,  -- e.g. ROLE_USER
  description  TEXT,
  created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- USERS
CREATE TABLE users (
  id             BIGSERIAL PRIMARY KEY,
  uuid           UUID NOT NULL DEFAULT gen_random_uuid(),
  email          CITEXT NOT NULL UNIQUE,
  password_hash  TEXT NOT NULL,
  first_name     VARCHAR(100),
  last_name      VARCHAR(100),
  display_name   VARCHAR(150),
  bio            TEXT,
  active         BOOLEAN NOT NULL DEFAULT TRUE,
  email_verified BOOLEAN NOT NULL DEFAULT FALSE,
  last_login     TIMESTAMPTZ,
  settings       JSONB DEFAULT '{}'::jsonb,
  created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at     TIMESTAMPTZ
);

-- user_roles (many-to-many)
CREATE TABLE user_roles (
  user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
  PRIMARY KEY (user_id, role_id)
);

-- PROJECTS
CREATE TABLE projects (
  id          BIGSERIAL PRIMARY KEY,
  uuid        UUID NOT NULL DEFAULT gen_random_uuid(),
  project_key VARCHAR(30) NOT NULL UNIQUE,
  name        VARCHAR(255) NOT NULL,
  description TEXT,
  lead_id     BIGINT REFERENCES users(id),
  status      project_status NOT NULL DEFAULT 'PLANNED',
  visibility  VARCHAR(20) NOT NULL DEFAULT 'PRIVATE',
  start_date  DATE,
  end_date    DATE,
  metadata    JSONB DEFAULT '{}'::jsonb,
  created_by  BIGINT REFERENCES users(id),
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at  TIMESTAMPTZ
);

-- project_members
CREATE TABLE project_members (
  project_id BIGINT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
  user_id    BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  role       VARCHAR(50) DEFAULT 'MEMBER',
  joined_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  PRIMARY KEY (project_id, user_id)
);

-- TAGS
CREATE TABLE tags (
  id         BIGSERIAL PRIMARY KEY,
  name       VARCHAR(100) NOT NULL,
  slug       VARCHAR(120) NOT NULL,
  color_hex  VARCHAR(7),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (slug)
);

-- TASKS
CREATE TABLE tasks (
  id                 BIGSERIAL PRIMARY KEY,
  uuid               UUID NOT NULL DEFAULT gen_random_uuid(),
  project_id         BIGINT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
  key                VARCHAR(40) NOT NULL,
  title              VARCHAR(255) NOT NULL,
  description        TEXT,
  reporter_id        BIGINT REFERENCES users(id),
  assignee_id        BIGINT REFERENCES users(id),
  status             task_status NOT NULL DEFAULT 'BACKLOG',
  priority           task_priority NOT NULL DEFAULT 'MEDIUM',
  estimate_minutes   INT,
  time_spent_minutes INT DEFAULT 0,
  progress_percent   SMALLINT CHECK (progress_percent BETWEEN 0 AND 100) DEFAULT 0,
  due_date           DATE,
  created_by         BIGINT REFERENCES users(id),
  created_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at         TIMESTAMPTZ,
  metadata           JSONB DEFAULT '{}'::jsonb,
  search_text        tsvector
);

ALTER TABLE tasks ADD CONSTRAINT tasks_unique_key_per_project UNIQUE(project_id, key);

-- task_tags (many-to-many)
CREATE TABLE task_tags (
  task_id BIGINT NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
  tag_id  BIGINT NOT NULL REFERENCES tags(id) ON DELETE CASCADE,
  PRIMARY KEY (task_id, tag_id)
);

-- COMMENTS
CREATE TABLE comments (
  id         BIGSERIAL PRIMARY KEY,
  task_id    BIGINT NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
  author_id  BIGINT REFERENCES users(id),
  body       TEXT NOT NULL,
  edited_at  TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  deleted_at TIMESTAMPTZ
);

-- ATTACHMENTS
CREATE TABLE attachments (
  id           BIGSERIAL PRIMARY KEY,
  task_id      BIGINT REFERENCES tasks(id) ON DELETE SET NULL,
  uploaded_by  BIGINT REFERENCES users(id),
  filename     TEXT NOT NULL,
  content_type VARCHAR(120),
  size_bytes   BIGINT,
  storage_path TEXT NOT NULL,
  checksum     VARCHAR(128),
  created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- TASK HISTORY
CREATE TABLE task_history (
  id            BIGSERIAL PRIMARY KEY,
  task_id       BIGINT NOT NULL REFERENCES tasks(id) ON DELETE CASCADE,
  changed_by    BIGINT REFERENCES users(id),
  change_type   VARCHAR(50) NOT NULL,
  old_value     JSONB,
  new_value     JSONB,
  comment       TEXT,
  created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- AUDIT LOGS
CREATE TABLE audit_logs (
  id          BIGSERIAL PRIMARY KEY,
  actor_id    BIGINT REFERENCES users(id),
  action      VARCHAR(100) NOT NULL,
  object_type VARCHAR(50),
  object_id   UUID,
  payload     JSONB,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- NOTIFICATIONS
CREATE TABLE notifications (
  id          BIGSERIAL PRIMARY KEY,
  user_id     BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  type        notification_type NOT NULL,
  payload     JSONB,
  read_at     TIMESTAMPTZ,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- 4) Триггеры
-- Обновление updated_at
CREATE TRIGGER trg_users_updated_at
BEFORE UPDATE ON users
FOR EACH ROW EXECUTE FUNCTION trg_set_timestamp();

CREATE TRIGGER trg_projects_updated_at
BEFORE UPDATE ON projects
FOR EACH ROW EXECUTE FUNCTION trg_set_timestamp();

CREATE TRIGGER trg_tasks_updated_at
BEFORE UPDATE ON tasks
FOR EACH ROW EXECUTE FUNCTION trg_set_timestamp();

-- Обновление search_text для tasks
CREATE TRIGGER trg_tasks_searchtext
BEFORE INSERT OR UPDATE ON tasks
FOR EACH ROW EXECUTE FUNCTION tasks_tsvector_update();

-- 5) Индексы (рекомендуемые)
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_projects_lead ON projects(lead_id);
CREATE INDEX idx_projects_status ON projects(status);
CREATE INDEX idx_tasks_project ON tasks(project_id);
CREATE INDEX idx_tasks_assignee ON tasks(assignee_id);
CREATE INDEX idx_tasks_status ON tasks(status);
CREATE INDEX idx_tasks_priority ON tasks(priority);
CREATE INDEX idx_tasks_due_date ON tasks(due_date);
CREATE INDEX idx_tags_slug ON tags(slug);
CREATE INDEX idx_comments_task ON comments(task_id);
CREATE INDEX idx_attachments_task ON attachments(task_id);
CREATE INDEX idx_tasks_search_gin ON tasks USING GIN (search_text);
-- trigram index example for title/description searching (опционально)
-- CREATE INDEX idx_tasks_title_trgm ON tasks USING GIN (title gin_trgm_ops);

-- 6) Seed данные (минимум: роли и пример проекта/задачи)
INSERT INTO roles (name, description) VALUES
  ('ROLE_USER','Default user role'),
  ('ROLE_MANAGER','Project manager'),
  ('ROLE_ADMIN','Administrator')
ON CONFLICT DO NOTHING;

-- NOTE: замените PASSWORD_HASH_PLACEHOLDER на настоящий bcrypt хеш пароля,
-- либо создайте пользователя через приложение.
INSERT INTO users (email, password_hash, first_name, last_name, display_name, email_verified)
VALUES
    ('admin@example.com', crypt('admin123', gen_salt('bf')), 'Admin', 'User', 'Admin', true)
    ON CONFLICT DO NOTHING;

-- Пример проекта и задачи (если нет пользователей, пропустить)
-- Если пользователь с id=1 существует, добавим проект и таск
DO $$
BEGIN
  IF (SELECT COUNT(*) FROM users) > 0 THEN
    INSERT INTO projects (project_key, name, description, created_by)
      SELECT 'PHUB', 'ProjectHub', 'Demo project', id FROM users ORDER BY id LIMIT 1
    ON CONFLICT DO NOTHING;
  END IF;
END$$;

-- Добавим тестовую задачу если проект есть
DO $$
DECLARE proj_id bigint;
BEGIN
  SELECT id INTO proj_id FROM projects WHERE project_key = 'PHUB' LIMIT 1;
  IF proj_id IS NOT NULL THEN
    INSERT INTO tasks (project_id, key, title, description, reporter_id, assignee_id)
      SELECT proj_id, 'PHUB-1', 'Initial task', 'Create DB schema', u.id, u.id
      FROM users u ORDER BY u.id LIMIT 1
    ON CONFLICT DO NOTHING;
  END IF;
END$$;
