# p-21-ms-260224

## ✨ 추가 기능 구현

### 1. 답변 페이징과 정렬

질문 상세 페이지에서 답변을 최신순 / 추천순으로 정렬하고 페이징할 수 있다.

- `AnswerRepository`에 `findByQuestion(Question, Pageable)` 추가
- `AnswerService`의 `getList`에서 `sort` 파라미터에 따라 `Pageable` 생성
- `QuestionController`의 `detail`에서 `page`, `sort` 파라미터를 받아 모델에 전달
- 페이징 링크에 `sort`를 함께 전달해 페이지 이동 시 정렬 기준 유지

---

### 2. 댓글 기능

질문과 답변에 댓글을 작성, 수정, 삭제할 수 있다.

- `Comment` 엔티티에 `question`, `answer` 필드를 모두 두고, 질문 댓글이면 `answer = null`, 답변 댓글이면 `question = null`으로 구분
- `CommentService`의 `create`를 `createForQuestion`, `createForAnswer`로 분리해 null 전달 없이 명확하게 호출
- 수정/삭제 후 리다이렉트 시 `comment.getQuestion() != null`으로 질문/답변 댓글 여부를 판단해 올바른 페이지로 이동
- `Question`, `Answer` 엔티티에 `cascade = CascadeType.REMOVE` 적용해 질문/답변 삭제 시 댓글도 함께 삭제

> 🐛 **트러블슈팅**
> - **원인:** 답변 댓글 목록을 `th:each` 루프 밖에 위치시켜 `answer`가 null로 평가됨
> - **해결:** 답변 댓글 UI를 답변 카드 `<div>` 닫는 태그 안으로 이동

---

### 3. 카테고리

질문을 카테고리별로 분류하고 네비게이션 바에서 카테고리를 선택해 필터링할 수 있다.

- `Category` 엔티티 생성 후 `Question` 엔티티에 `@ManyToOne`으로 연결
- `DataLoader`로 앱 시작 시 기본 카테고리(질문답변, 강좌, 자유게시판) 자동 생성 (`count() == 0` 조건으로 중복 생성 방지)
- `findAllByKeyword`에 `and q.category.id = :categoryId` 조건 추가해 카테고리별 필터링
- 질문 등록 폼에 카테고리 선택 드롭다운 추가, `QuestionForm`에 `categoryId` 필드 추가

---

### 4. 비밀번호 찾기와 변경

**비밀번호 찾기** - 가입 시 등록한 이메일로 임시 비밀번호를 발송한다.

- `spring-boot-starter-mail` 의존성 추가, Gmail SMTP 설정
- `UserService`의 `sendTempPassword`에서 임시 비밀번호 생성 후 DB 저장 및 이메일 발송
- `UserRepository`에 `findByEmail` 메서드 추가

**비밀번호 변경** - 로그인 후 현재 비밀번호와 새 비밀번호를 입력해 변경한다.

- `passwordEncoder.matches`로 현재 비밀번호 일치 여부 검증
- 변경 후 `SecurityContextLogoutHandler`로 세션 무효화 및 강제 로그아웃 처리

---

### 5. 프로필 화면

로그인한 사용자 본인의 기본 정보와 작성한 질문, 답변, 댓글 목록을 확인할 수 있다.

- `QuestionRepository`, `AnswerRepository`, `CommentRepository`에 `findByAuthor` 메서드 추가
- `UserService`의 `getProfile`에서 작성한 질문, 답변, 댓글을 한 번에 조회해 `Map`으로 반환
- `UserController`에서 `model.addAllAttributes`로 한 번에 모델에 추가

---

### 6. 최근 답변과 최근 댓글 순으로 노출

질문 목록을 최신순 / 최근 답변순 / 최근 댓글순으로 정렬할 수 있다.

- `QuestionRepository`에 최근 답변순, 최근 댓글순 쿼리 메서드 추가
- `searchForm`에 `category`, `sort` hidden 필드를 추가해 정렬/카테고리 상태 유지

> 🐛 **트러블슈팅**
> - **원인:** `distinct`와 `order by` 함께 사용 시 H2에서 정렬 기준 컬럼이 `select` 절에 없으면 오류 발생
> - **해결:** 서브쿼리로 `max(createDate)` 기준 정렬로 변경

---

### 7. 조회수 표시

질문 목록에서 각 질문의 조회수를 확인할 수 있다.

- `Question` 엔티티에 `viewCount` 필드 추가 (기본값 0)
- `getQuestion` 호출 시 조회수를 1 증가시켜 저장
- `question_list.html` 테이블에 조회수 컬럼 추가

> 🐛 **트러블슈팅**
> - **원인:** `ddl-auto: update` 상태에서 새 컬럼 추가 시 기존 데이터의 `viewCount`가 null이 되어 오류 발생
> - **해결:** `ddl-auto: create-drop`으로 변경해 테이블을 새로 생성한 후 다시 `update`로 되돌림

---

### 8. 구글 소셜 로그인

구글 계정으로 로그인하면 자동으로 회원가입 후 로그인된다.

- `spring-boot-starter-oauth2-client` 의존성 추가, Google Cloud Console에서 OAuth2 클라이언트 ID 발급
- `OAuth2UserService`에서 구글 로그인 시 이메일로 기존 회원 여부 확인 후 없으면 자동 회원가입 처리
- `SecurityConfig`에 `oauth2Login` 설정 추가
- `PasswordEncoder` 빈을 `SecurityConfig`에서 `PasswordEncoderConfig`로 분리해 순환 참조 문제 해결

> 🐛 **트러블슈팅**
> - **원인:** `principal.getName()`이 구글 고유 ID(`sub`)를 반환하는데, `username`을 이메일로 저장해 조회 실패
> - **해결:** `username`을 `sub`로 저장하도록 수정

---

### 9. 마크다운 에디터 적용 (SimpleMDE)

질문 등록/수정 폼에 SimpleMDE 마크다운 에디터를 적용했다.

- `layout.html`에 `layout:fragment="head"` 추가
- `question_form.html`에 SimpleMDE CDN 추가 및 에디터 초기화

> 🐛 **트러블슈팅**
> - **원인:** 구글 로그인 사용자는 `DefaultOAuth2User` 타입이라 `#authentication.getPrincipal().getUsername()`이 동작하지 않아 500 오류 발생
> - **해결:** `#authentication.getName()`으로 수정해 일반 로그인과 구글 로그인 모두 호환