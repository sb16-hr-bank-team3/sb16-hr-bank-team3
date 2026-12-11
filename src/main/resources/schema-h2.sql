-- 부서 이름을 대문자로 변환한 계산 컬럼
ALTER TABLE departments
    ADD COLUMN name_upper VARCHAR(300)
        GENERATED ALWAYS AS (UPPER(name));

-- 대소문자를 구분하지 않는 중복 저장 방지
CREATE UNIQUE INDEX uk_departments_name_ci
    ON departments (name_upper);
