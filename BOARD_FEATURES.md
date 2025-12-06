# 게시판 기능 구현 문서

## 개요
Spring Boot 2.7.8, JPA, QueryDSL을 사용한 게시판 CRUD 기능 구현

## 최근 업데이트 (2025-12-01)

### 에러 처리 및 사용자 경험 개선
1. **회원 검증 기능**: 게시글 작성 시 등록된 회원 이메일 확인
2. **에러 페이지**: 등록되지 않은 이메일 입력 시 사용자 친화적 에러 페이지 표시
3. **성공 메시지**: 게시글 등록 성공 시 알림 팝업 표시
4. **UI 한글화**: 모든 화면의 레이블 및 버튼을 한글로 변경
5. **JPA Auditing 활성화**: regDate, modDate 자동 처리 기능 추가

---

## 추가된 기능

### 1. 목록 조회 (`/board/list` - GET)
**위치**: `src/main/java/org/zerock/board/controller/BoardController.java:33-40`

**기능**:
- PageRequestDTO를 통해 페이징 처리된 게시글 목록을 조회
- 페이지당 10개의 게시글을 기본으로 표시
- 검색 조건(type, keyword)을 지원

**파라미터**:
- `page`: 페이지 번호 (기본값: 1)
- `size`: 페이지당 게시글 수 (기본값: 10)
- `type`: 검색 타입 (옵션)
- `keyword`: 검색 키워드 (옵션)

**응답**:
- Model에 `result` 속성으로 PageResultDTO 전달
  - 게시글 목록 (dtoList)
  - 페이징 정보 (page, totalPage, start, end, prev, next)
  - 페이지 번호 리스트 (pageList)

**코드**:
```java
@GetMapping("/list")
public void list(PageRequestDTO pageRequestDTO, Model model){
    log.info("list............." + pageRequestDTO);
    model.addAttribute("result", boardService.getList(pageRequestDTO));
}
```

---

### 2. 상세 조회 (`/board/read` - GET)
**위치**: `src/main/java/org/zerock/board/controller/BoardController.java:61-72`

**기능**:
- 게시글 번호(bno)로 특정 게시글의 상세 정보를 조회
- 작성자 정보와 함께 조회 (Member 엔티티 조인)
- 페이징 정보를 유지하여 목록으로 돌아갈 때 사용

**파라미터**:
- `bno`: 게시글 번호 (필수)
- `page`, `type`, `keyword`: 페이징 및 검색 조건 유지

**응답**:
- Model에 `dto` 속성으로 BoardDTO 전달
  - 게시글 정보 (제목, 내용, 작성일, 수정일)
  - 작성자 정보 (이메일, 이름)
- Model에 `requestDTO` 속성으로 PageRequestDTO 전달

**코드**:
```java
@GetMapping({"/read", "/modify"})
public void read(@ModelAttribute("requestDTO") PageRequestDTO pageRequestDTO, Long bno, Model model){
    log.info("bno: " + bno);
    BoardDTO boardDTO = boardService.get(bno);
    log.info(boardDTO);
    model.addAttribute("dto", boardDTO);
}
```

---

### 3. 수정 화면 (`/board/modify` - GET)
**위치**: `src/main/java/org/zerock/board/controller/BoardController.java:61-72`

**기능**:
- 상세 조회와 동일한 핸들러 메서드 사용
- URL 매핑에 따라 다른 뷰 템플릿으로 렌더링
  - `/read` → `board/read.html`
  - `/modify` → `board/modify.html`

**파라미터**:
- 상세 조회와 동일

**응답**:
- 상세 조회와 동일

---

### 4. 게시글 수정 (`/board/modify` - POST)
**위치**: `src/main/java/org/zerock/board/controller/BoardController.java:87-105`

**기능**:
- BoardDTO를 받아서 게시글의 제목과 내용을 수정
- 수정 후 상세 화면으로 리다이렉트
- 페이징 및 검색 조건을 유지

**파라미터**:
- `dto`: 수정할 게시글 정보 (bno, title, content)
- `requestDTO`: 페이징 및 검색 조건

**응답**:
- `redirect:/board/read`로 리다이렉트
- URL 파라미터로 페이징 정보 전달 (page, type, keyword, bno)

**코드**:
```java
@PostMapping("/modify")
public String modify(BoardDTO dto,
        @ModelAttribute("requestDTO") PageRequestDTO requestDTO,
        RedirectAttributes redirectAttributes){

    log.info("post modify.........................................");
    log.info("dto: " + dto);

    boardService.modify(dto);

    redirectAttributes.addAttribute("page",requestDTO.getPage());
    redirectAttributes.addAttribute("type",requestDTO.getType());
    redirectAttributes.addAttribute("keyword",requestDTO.getKeyword());
    redirectAttributes.addAttribute("bno",dto.getBno());

    return "redirect:/board/read";
}
```

---

### 5. 게시글 삭제 (`/board/remove` - POST)
**위치**: `src/main/java/org/zerock/board/controller/BoardController.java:74-85`

**기능**:
- 게시글 번호(bno)로 게시글 삭제
- 삭제 후 목록 화면으로 리다이렉트
- Flash 속성으로 삭제된 게시글 번호 전달

**파라미터**:
- `bno`: 삭제할 게시글 번호 (필수)

**응답**:
- `redirect:/board/list`로 리다이렉트
- Flash 속성으로 `msg` 전달 (삭제된 게시글 번호)

**코드**:
```java
@PostMapping("/remove")
public String remove(long bno, RedirectAttributes redirectAttributes){
    log.info("bno: " + bno);
    boardService.removeWithReplies(bno);
    redirectAttributes.addFlashAttribute("msg", bno);
    return "redirect:/board/list";
}
```

---

## 생성된 파일

### 1. PageRequestDTO
**경로**: `src/main/java/org/zerock/board/dto/PageRequestDTO.java`

**목적**: 페이징 및 검색 조건을 담는 DTO

**주요 필드**:
- `page`: 현재 페이지 번호 (기본값: 1)
- `size`: 페이지당 항목 수 (기본값: 10)
- `type`: 검색 타입
- `keyword`: 검색 키워드

**주요 메서드**:
- `getPageable(Sort sort)`: Spring Data JPA Pageable 객체로 변환
  - 페이지는 0부터 시작하므로 page - 1로 변환

**코드**:
```java
@Builder
@AllArgsConstructor
@Data
public class PageRequestDTO {

    private int page;
    private int size;
    private String type;
    private String keyword;

    public PageRequestDTO() {
        this.page = 1;
        this.size = 10;
    }

    public Pageable getPageable(Sort sort) {
        return PageRequest.of(page - 1, size, sort);
    }
}
```

---

### 2. PageResultDTO
**경로**: `src/main/java/org/zerock/board/dto/PageResultDTO.java`

**목적**: 페이징 처리된 결과를 담는 제네릭 DTO

**주요 필드**:
- `dtoList`: DTO 목록
- `totalPage`: 전체 페이지 수
- `page`: 현재 페이지 번호
- `size`: 페이지당 항목 수
- `start`, `end`: 페이지 번호 시작/끝
- `prev`, `next`: 이전/다음 페이지 존재 여부
- `pageList`: 화면에 표시할 페이지 번호 리스트

**주요 메서드**:
- `PageResultDTO(Page<EN> result, Function<EN, DTO> fn)`: 생성자
  - JPA Page 객체를 DTO로 변환
  - Function을 사용하여 엔티티를 DTO로 변환
- `makePageList(Pageable pageable)`: 페이지 번호 리스트 생성
  - 10개 단위로 페이지 번호 생성 (1-10, 11-20, ...)

**코드**:
```java
@Data
public class PageResultDTO<DTO, EN> {

    private List<DTO> dtoList;
    private int totalPage;
    private int page;
    private int size;
    private int start, end;
    private boolean prev, next;
    private List<Integer> pageList;

    public PageResultDTO(Page<EN> result, Function<EN, DTO> fn) {
        dtoList = result.stream().map(fn).collect(Collectors.toList());
        totalPage = result.getTotalPages();
        makePageList(result.getPageable());
    }

    private void makePageList(Pageable pageable) {
        this.page = pageable.getPageNumber() + 1;
        this.size = pageable.getPageSize();

        int tempEnd = (int) (Math.ceil(page / 10.0)) * 10;
        start = tempEnd - 9;
        prev = start > 1;
        end = totalPage > tempEnd ? tempEnd : totalPage;
        next = totalPage > tempEnd;

        pageList = IntStream.rangeClosed(start, end).boxed().collect(Collectors.toList());
    }
}
```

---

## 수정된 파일

### 1. BoardService (인터페이스)
**경로**: `src/main/java/org/zerock/board/service/BoardService.java`

**추가된 메서드**:
```java
// 페이징 처리된 게시글 목록 조회
PageResultDTO<BoardDTO, Object[]> getList(PageRequestDTO pageRequestDTO);

// 게시글 상세 조회
BoardDTO get(Long bno);

// 게시글 삭제 (댓글 포함)
void removeWithReplies(Long bno);

// 게시글 수정
void modify(BoardDTO boardDTO);
```

**기존 default 메서드**:
- `dtoToEntity(BoardDTO dto)`: DTO를 엔티티로 변환
- `entityToDTO(Board board, Member member, Long replyCount)`: 엔티티를 DTO로 변환

---

### 2. BoardServiceImpl (구현 클래스)
**경로**: `src/main/java/org/zerock/board/service/BoardServiceImpl.java`

**추가된 import**:
```java
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.zerock.board.dto.PageRequestDTO;
import org.zerock.board.dto.PageResultDTO;
import javax.transaction.Transactional;
import java.util.function.Function;
```

**구현된 메서드**:

#### getList(PageRequestDTO pageRequestDTO)
```java
@Override
public PageResultDTO<BoardDTO, Object[]> getList(PageRequestDTO pageRequestDTO) {
    log.info(pageRequestDTO);

    Function<Object[], BoardDTO> fn = (en -> entityToDTO((Board)en[0], (Member)en[1], 0L));

    Page<Object[]> result = repository.getBoardWithReplyCount(
            pageRequestDTO.getPageable(Sort.by("bno").descending()));

    return new PageResultDTO<>(result, fn);
}
```
- Object[] 배열: [Board, Member] 형태
- bno 기준 내림차순 정렬

#### get(Long bno)
```java
@Override
public BoardDTO get(Long bno) {
    Object result = repository.getBoardByBno(bno);
    Object[] arr = (Object[]) result;
    return entityToDTO((Board)arr[0], (Member)arr[1], 0L);
}
```

#### removeWithReplies(Long bno)
```java
@Transactional
@Override
public void removeWithReplies(Long bno) {
    repository.deleteById(bno);
}
```
- `@Transactional`: 트랜잭션 내에서 실행

#### modify(BoardDTO boardDTO)
```java
@Transactional
@Override
public void modify(BoardDTO boardDTO) {
    Board board = repository.getOne(boardDTO.getBno());

    if(board != null) {
        board.changeTitle(boardDTO.getTitle());
        board.changeContent(boardDTO.getContent());
        repository.save(board);
    }
}
```
- 더티 체킹(Dirty Checking)을 통한 변경 감지
- Board 엔티티의 `changeTitle()`, `changeContent()` 메서드 사용

---

### 3. BoardRepository
**경로**: `src/main/java/org/zerock/board/repository/BoardRepository.java`

**추가된 인터페이스 상속**:
```java
public interface BoardRepository extends JpaRepository<Board, Long>, QuerydslPredicateExecutor<Board>
```
- `QuerydslPredicateExecutor<Board>`: QueryDSL 동적 쿼리 지원

**추가된 쿼리 메서드**:

#### getBoardWithReplyCount(Pageable pageable)
```java
@Query("SELECT b, w " +
       "FROM Board b " +
       "LEFT JOIN b.writer w " +
       "GROUP BY b")
Page<Object[]> getBoardWithReplyCount(Pageable pageable);
```
- 게시글과 작성자 정보를 함께 조회 (페이징 처리)
- Object[] 형태로 반환: [Board, Member]
- LEFT JOIN으로 작성자 정보 포함

#### getBoardByBno(@Param("bno") Long bno)
```java
@Query("SELECT b, w " +
       "FROM Board b " +
       "LEFT JOIN b.writer w " +
       "WHERE b.bno = :bno")
Object getBoardByBno(@Param("bno") Long bno);
```
- 특정 게시글과 작성자 정보를 함께 조회
- Object[] 형태로 반환: [Board, Member]

---

### 4. BoardController
**경로**: `src/main/java/org/zerock/board/controller/BoardController.java`

**추가된 import**:
```java
import org.zerock.board.dto.PageRequestDTO;
```

**추가된 핸들러 메서드**: 위의 "추가된 기능" 섹션 참조

---

## 엔티티 관계

### Board 엔티티
```java
@ManyToOne(fetch = FetchType.LAZY)
private Member writer;

public void changeTitle(String title) {
    this.title = title;
}

public void changeContent(String content) {
    this.content = content;
}
```
- Member와 ManyToOne 관계
- LAZY 로딩으로 N+1 문제 방지
- 수정을 위한 변경 메서드 제공

### Member 엔티티
- Board의 작성자 정보 제공
- email이 PK로 사용됨

---

## 페이징 처리 알고리즘

### 페이지 번호 계산 로직
```java
int tempEnd = (int) (Math.ceil(page / 10.0)) * 10;
start = tempEnd - 9;
end = totalPage > tempEnd ? tempEnd : totalPage;
```

**예시**:
- 현재 페이지가 1일 때: start=1, end=10
- 현재 페이지가 11일 때: start=11, end=20
- 전체 페이지가 15일 때 (page=11): start=11, end=15

### 이전/다음 버튼 표시
```java
prev = start > 1;           // 1페이지가 아닌 블록에서 true
next = totalPage > tempEnd; // 더 많은 페이지가 있을 때 true
```

---

## 트랜잭션 처리

### @Transactional 사용
```java
@Transactional
public void modify(BoardDTO boardDTO) { ... }

@Transactional
public void removeWithReplies(Long bno) { ... }
```

**목적**:
- 데이터 일관성 보장
- 롤백 처리 자동화
- 더티 체킹(Dirty Checking) 활성화

---

## 사용 예시

### 목록 조회
```
GET /board/list?page=1&size=10
GET /board/list?page=2&type=title&keyword=검색어
```

### 상세 조회
```
GET /board/read?bno=1&page=1
```

### 수정 화면
```
GET /board/modify?bno=1&page=1
```

### 수정 처리
```
POST /board/modify
Body: bno=1&title=수정된제목&content=수정된내용&page=1
```

### 삭제 처리
```
POST /board/remove
Body: bno=1
```

---

## 주의사항

1. **LAZY 로딩**: Board.writer는 LAZY 로딩이므로 트랜잭션 외부에서 접근 시 LazyInitializationException 발생 가능
2. **페이지 번호**: 사용자에게는 1부터, JPA에는 0부터 시작하는 번호 사용
3. **검색 기능**: 현재 type과 keyword 파라미터만 정의되어 있으며, 실제 검색 로직은 별도 구현 필요
4. **댓글 기능**: removeWithReplies 메서드명에 "Replies"가 있지만, 현재는 Reply 엔티티가 없어 게시글만 삭제됨

---

## 향후 확장 가능 사항

1. **검색 기능 구현**: QueryDSL을 활용한 동적 검색 쿼리
2. **댓글 기능**: Reply 엔티티 추가 및 연관 관계 설정
3. **파일 첨부**: MultipartFile을 통한 파일 업로드
4. **권한 관리**: Spring Security를 통한 작성자 검증
5. **조회수**: 게시글 조회수 카운팅 기능

---

## 2025-12-01 업데이트 상세

### 1. 회원 검증 및 예외 처리

#### MemberNotFoundException 예외 클래스
**경로**: `src/main/java/org/zerock/board/exception/MemberNotFoundException.java`

등록되지 않은 회원 이메일로 게시글 작성 시도 시 발생하는 커스텀 예외

```java
public class MemberNotFoundException extends RuntimeException {
    private String email;

    public MemberNotFoundException(String email) {
        super("등록된 회원이 아닙니다: " + email);
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
```

#### BoardServiceImpl 수정
**경로**: `src/main/java/org/zerock/board/service/BoardServiceImpl.java:38-40`

MemberRepository를 주입받아 실제 데이터베이스에서 회원 조회:

```java
@Override
public Long register(BoardDTO dto) {
    log.info(dto);

    // Member를 데이터베이스에서 조회
    Member member = memberRepository.findById(dto.getWriterEmail())
            .orElseThrow(() -> new MemberNotFoundException(dto.getWriterEmail()));

    Board board = Board.builder()
            .bno(dto.getBno())
            .title(dto.getTitle())
            .content(dto.getContent())
            .writer(member)
            .build();

    repository.save(board);
    return board.getBno();
}
```

**변경 사항**:
- 기존: `Member.builder().email(dto.getWriterEmail()).build()` - 새 Member 객체 생성
- 수정: `memberRepository.findById()` - 실제 DB에서 조회
- 예외 처리: 회원이 없으면 `MemberNotFoundException` 발생

---

### 2. 예외 핸들러

#### BoardController 예외 처리
**경로**: `src/main/java/org/zerock/board/controller/BoardController.java:109-115`

```java
@ExceptionHandler(MemberNotFoundException.class)
public String handleMemberNotFound(MemberNotFoundException ex, Model model) {
    log.error("Member not found: " + ex.getEmail());
    model.addAttribute("errorMessage", "등록된 회원이 아닙니다.");
    model.addAttribute("email", ex.getEmail());
    return "board/error";
}
```

**동작**:
- `MemberNotFoundException` 발생 시 자동으로 호출
- 에러 메시지와 입력한 이메일을 Model에 추가
- `board/error.html` 페이지로 이동

---

### 3. 에러 페이지

#### error.html
**경로**: `src/main/resources/templates/board/error.html`

**주요 기능**:
- ⚠️ 아이콘과 함께 에러 메시지 표시
- 입력한 이메일 주소 표시
- **뒤로 가기** 버튼: `javascript:history.back()` - 등록 화면으로 복귀
- **목록으로** 버튼: `/board/list` - 게시판 목록으로 이동

**디자인 특징**:
- 그라데이션 배경 (보라색 계열)
- 카드 형태의 에러 메시지 박스
- 버튼 호버 효과 및 애니메이션

```html
<div class="error-container">
    <div class="error-icon">⚠️</div>
    <h1>등록 실패</h1>
    <div class="error-message" th:text="${errorMessage}">등록된 회원이 아닙니다.</div>
    <div class="email-info" th:if="${email}">
        입력한 이메일: <strong th:text="${email}"></strong>
    </div>
    <p>올바른 회원 이메일을 입력해주세요.</p>
    <div>
        <a href="javascript:history.back()" class="btn btn-primary">뒤로 가기</a>
        <a href="/board/list" class="btn btn-secondary">목록으로</a>
    </div>
</div>
```

---

### 4. 성공 메시지 팝업

#### list.html 수정
**경로**: `src/main/resources/templates/board/list.html:154-161`

게시글 등록 성공 시 JavaScript alert로 메시지 표시:

```html
<script th:inline="javascript">
    // 등록 완료 메시지 처리
    var msg = [[${msg}]];

    if(msg) {
        alert('게시글 번호 ' + msg + '번이 등록되었습니다.');
    }
</script>
```

**동작 순서**:
1. 게시글 등록 성공
2. `BoardController.registerPost()`에서 `redirectAttributes.addFlashAttribute("msg", bno)`
3. `/board/list`로 리다이렉트
4. list.html에서 `msg` 값 확인
5. 값이 있으면 alert 팝업 표시
6. 확인 버튼 클릭 시 팝업 닫힘 → 목록 화면 표시

---

### 5. UI 한글화

모든 HTML 템플릿의 레이블, 버튼, 메시지를 한글로 변경:

#### register.html
**경로**: `src/main/resources/templates/board/register.html`

| 영어 | 한글 |
|------|------|
| Board Register Page | 게시글 등록 |
| Title | 제목 |
| Content | 내용 |
| Writer Email | 작성자 이메일 |
| Submit | 등록 |
| - | 목록 (추가) |

#### read.html
**경로**: `src/main/resources/templates/board/read.html`

| 영어 | 한글 |
|------|------|
| Board Read Page | 게시글 상세보기 |
| Bno | 번호 |
| Title | 제목 |
| Content | 내용 |
| Writer | 작성자 |
| RegDate | 등록일 |
| ModDate | 수정일 |
| Modify | 수정 |
| List | 목록 |
| Add Reply | 댓글 추가 |
| Reply Count | 댓글 수 |
| Remove | 삭제 |
| Save | 저장 |
| Close | 닫기 |

#### modify.html
**경로**: `src/main/resources/templates/board/modify.html`

| 영어 | 한글 |
|------|------|
| Board Modify Page | 게시글 수정 |
| Bno | 번호 |
| Title | 제목 |
| Content | 내용 |
| Writer | 작성자 |
| RegDate | 등록일 |
| ModDate | 수정일 |
| Modify | 수정 |
| List | 목록 |
| Remove | 삭제 |

---

### 6. JPA Auditing 활성화

#### Chap13Ex3Application 수정
**경로**: `src/main/java/org/zerock/board/Chap13Ex3Application.java:7`

```java
@EnableJpaAuditing
@SpringBootApplication
public class Chap13Ex3Application {
    public static void main(String[] args) {
        SpringApplication.run(Chap13Ex3Application.class, args);
    }
}
```

**효과**:
- BaseEntity의 `@CreatedDate`, `@LastModifiedDate` 어노테이션이 동작
- 엔티티 생성 시 regDate 자동 설정
- 엔티티 수정 시 modDate 자동 업데이트
- 수동으로 날짜를 설정할 필요 없음

**BaseEntity** (`src/main/java/org/zerock/board/entity/BaseEntity.java`):
```java
@MappedSuperclass
@EntityListeners(value = { AuditingEntityListener.class })
@Getter
abstract class BaseEntity {

    @CreatedDate
    @Column(name = "regdate", updatable = false)
    private LocalDateTime regDate;

    @LastModifiedDate
    @Column(name ="moddate")
    private LocalDateTime modDate;
}
```

---

## 사용자 시나리오

### 시나리오 1: 성공적인 게시글 등록
1. 사용자가 `/board/register` 접속
2. 제목, 내용, 작성자 이메일(예: `user1@zerock.org`) 입력
3. **등록** 버튼 클릭
4. Member 조회 성공
5. 게시글 저장 성공
6. `/board/list`로 리다이렉트
7. **"게시글 번호 X번이 등록되었습니다"** 팝업 표시
8. 확인 클릭 → 게시글 목록 표시

### 시나리오 2: 등록되지 않은 회원으로 시도
1. 사용자가 `/board/register` 접속
2. 제목, 내용, 존재하지 않는 이메일(예: `unknown@test.com`) 입력
3. **등록** 버튼 클릭
4. `MemberNotFoundException` 발생
5. `/board/error` 페이지로 이동
6. 에러 메시지 표시:
   - "등록된 회원이 아닙니다"
   - 입력한 이메일: `unknown@test.com`
7. 사용자 선택:
   - **뒤로 가기**: 등록 화면으로 복귀하여 올바른 이메일 입력
   - **목록으로**: 게시판 목록으로 이동

---

## 테스트 데이터 준비

게시판을 테스트하려면 먼저 Member 데이터가 필요합니다:

```sql
USE springex;

INSERT INTO tbl_member (email, pwd, name, regdate, moddate)
VALUES ('user1@zerock.org', 'password1', '사용자1', NOW(), NOW());

INSERT INTO tbl_member (email, pwd, name, regdate, moddate)
VALUES ('user2@zerock.org', 'password2', '사용자2', NOW(), NOW());

INSERT INTO tbl_member (email, pwd, name, regdate, moddate)
VALUES ('user3@zerock.org', 'password3', '사용자3', NOW(), NOW());
```

---

## 기술 스택 요약

| 항목 | 기술 |
|------|------|
| Framework | Spring Boot 2.7.8 |
| ORM | JPA (Hibernate) |
| 쿼리 빌더 | QueryDSL |
| 템플릿 엔진 | Thymeleaf |
| 데이터베이스 | MariaDB |
| 빌드 도구 | Gradle |
| Java 버전 | Java 11+ |
