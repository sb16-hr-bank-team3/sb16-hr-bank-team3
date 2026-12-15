# HR Bank

코드잇 스프린트 스프링 백엔드 16기 3팀의 인사 관리 서비스입니다.
부서와 직원 정보를 관리하고, 직원 정보가 바뀔 때마다 변경 이력을 남기며, 직원 데이터를 주기적으로 백업합니다.
대시보드에서 직원 수, 부서·직함별 분포, 입사 추이를 한눈에 확인할 수 있습니다.

## 링크

- 서비스: https://sb16-hr-bank-team3-production.up.railway.app
- API 문서 (Swagger): https://sb16-hr-bank-team3-production.up.railway.app/swagger-ui/index.html
- 팀 노션: https://app.notion.com/p/42fb839202a381b6be2cc581650cc2e0?source=copy_link

배포 환경은 Railway(Spring Boot + PostgreSQL)이며, `develop` 브랜치에 머지되면 자동으로 다시 배포됩니다.

## 주요 기능

| 도메인 | 기능 |
| --- | --- |
| 부서 | 등록, 수정, 삭제, 검색·정렬·커서 페이지네이션, 부서별 직원 수 |
| 직원 | 등록, 수정, 삭제, 프로필 이미지, 검색 필터, 대시보드 통계(직원 수, 분포, 추이) |
| 변경 이력 | 직원 등록·수정·삭제 시 이력 기록(변경 항목별 이전·이후 값, 요청 IP), 검색(사번·메모·IP·유형·기간)·정렬(시각·IP)·커서 페이지네이션, 상세 조회, 기간별 이력 건수(대시보드) |
| 파일 | 프로필 이미지·백업 파일 저장, 다운로드, 삭제 |
| 백업 | 수동·자동(1시간 주기) 백업, 변경 없으면 건너뜀, 백업 파일 다운로드 |

## 팀 구성 및 역할

| 이름 | 구분 | 담당 도메인 | 컨벤션 초안 | 그 외 역할 |
| --- | --- | --- | --- | --- |
| 정윤수 | 팀장 | 백업 (backup) | 커밋 | 전체 QA, 코드 전체 컨벤션 적용 검토, 발표 |
| 신지섭 | 팀원 | 변경 이력 (changelog) | 코드, 이슈 | <details><summary>공통 응답·예외 처리, PostgreSQL 스키마, 발표 PPT 작성 (펼치기)</summary>· 변경 이력: 엔티티·Repository 설계, 직원 등록·수정·삭제 시 이력 등록, 상세 조회(변경 항목별 이전·이후 값)<br>· 목록 조회: 사번·메모·IP·유형·기간 검색, 시각·IP 정렬, 커서 페이지네이션<br>· 대시보드: 기간별 이력 건수 API<br>· 공통: 커서 페이지 공통 응답 DTO(CursorPageResponse), 공통 예외 응답 보완(500 → 400/409)<br>· DB: PostgreSQL 스키마 정의<br>· QA: 변경 이력 QA 및 목록 커서 버그 수정 (#177)<br>· 발표: 발표 PPT 작성</details> |
| 박리하 | 팀원 | 파일 (file) | - | 회의록 및 문서 정리 (요구사항 정의서 등) |
| 최현민 | 팀원 | 부서 (department) | 브랜치 | <details><summary>ERD 검토 및 수정, 발표 자료 준비 (펼치기)</summary>· 부서: 등록·수정·목록 조회·상세 조회<br>· 부서 삭제 Repository 및 Service 구현<br>· 동적 검색, 정렬 및 커서 기반 페이지네이션<br>· 부서 관리 기능 QA 및 버그 수정<br>· ERD 검토 및 수정<br>· 팀 프로젝트 최종 발표자료 초안 제작 (#179)</details> |
| 우효록 | 팀원 | 직원 (employee), 대시보드 통계 | PR | <details><summary>Railway 배포, 환경 설정, README 작성 (펼치기)</summary>· 직원: 등록·수정·삭제, 프로필 이미지 등록·교체·삭제, 검색·정렬·커서 페이지네이션<br>· 대시보드 통계: 직원 수, 부서·직함별 분포, 입사 추이 API<br>· 환경 설정: local/dev 프로필 분리, H2 콘솔, 업로드 용량 제한<br>· 공통: 클라이언트 IP 추출 유틸, 프론트엔드 정적 리소스 적용<br>· 배포: Railway 배포 및 운영 설정, 배포 DB QA 데이터 투입<br>· 문서: README 작성</details> |

컨벤션은 각자 초안을 작성한 뒤 팀 협의로 확정했으며, 상세 내용은 팀 노션에 정리되어 있습니다.

## ERD

![HR Bank ERD](docs/erd.png)

| 구분 | 값 / 규칙 |
| --- | --- |
| 직원 상태 | `ACTIVE`, `ON_LEAVE`, `RESIGNED` |
| 이력 유형 | `CREATED`, `UPDATED`, `DELETED` |
| 백업 상태 | `IN_PROGRESS`, `COMPLETED`, `SKIPPED`, `FAILED` |
| 부서 삭제 | 소속 직원이 남아 있으면 삭제할 수 없습니다. |
| 직원 삭제 | 변경 이력의 직원 참조만 NULL로 바꾸고 이력은 남깁니다. 사번은 이력에 따로 저장하고, 삭제 직전 값(이름·이메일·부서·직함·입사일·상태)은 변경 상세에 보존합니다. |
| 변경 상세 | `change_log_id` + `property_name` 조합으로 한 이력에 같은 속성은 한 번만 기록합니다. |

## 기술 스택

| 구분 | 사용 기술 |
| --- | --- |
| Language | Java 17 |
| Framework | Spring Boot 4.2, Spring Data JPA, Spring Validation |
| Database | PostgreSQL (배포), H2 (로컬) |
| Library | MapStruct, Lombok, springdoc-openapi (Swagger) |
| Build | Gradle |
| Deploy | Railway |

## 테스트

| 방식 | 내용 |
| --- | --- |
| H2 (로컬) | `local` 프로필의 H2 메모리 DB로 기능 개발 및 동작 확인 |
| PostgreSQL | 배포 환경과 같은 DB에서 스키마·쿼리 호환성 및 데이터 유지 확인 |
| Swagger | API별 요청·응답, 검증 에러, 상태 코드 확인 |
| 프로토타입 비교 | 제공된 프로토타입과 화면 동작, 응답 결과, 시간 표시 등을 비교 |

## 로컬 실행

```bash
./gradlew bootRun
```

기본 프로필은 `local`이며 H2 메모리 DB를 사용합니다. 실행 후 http://localhost:8080 에서 확인할 수 있습니다.

## AI 활용

개발 과정에서 AI 도구(Claude 등)를 보조적으로 활용했으며, 결과물은 팀원이 직접 검토·수정한 뒤 반영했습니다.
