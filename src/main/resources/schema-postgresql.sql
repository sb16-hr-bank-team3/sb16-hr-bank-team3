-- 부서 이름의 대소문자를 구분하지 않는 중복 저장 방지
CREATE UNIQUE INDEX IF NOT EXISTS uk_departments_name_ci
    ON departments (UPPER(name));
