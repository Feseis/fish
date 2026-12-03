-- V6__session_absolute_expire.sql
-- 会话绝对上限 30 天：refresh 可以顺延，但任何续期都不得越过 login_at + 30 天。

-- 1. 先以可空列上线，便于存量行回填
ALTER TABLE auth_session
  ADD COLUMN absolute_expire_at DATETIME NULL COMMENT '会话绝对过期时间=login_at+30天，续期不得越过'
  AFTER expire_at;

-- 2. 存量会话回填：login_at + 30 天
UPDATE auth_session
SET absolute_expire_at = DATE_ADD(login_at, INTERVAL 30 DAY)
WHERE absolute_expire_at IS NULL;

-- 3. 存量 refresh 过期时间兜底，不得超过绝对上限
UPDATE auth_session
SET expire_at = absolute_expire_at
WHERE expire_at > absolute_expire_at;

-- 4. 收紧为 NOT NULL
ALTER TABLE auth_session
  MODIFY COLUMN absolute_expire_at DATETIME NOT NULL COMMENT '会话绝对过期时间=login_at+30天，续期不得越过';
