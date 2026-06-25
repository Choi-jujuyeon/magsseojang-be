-- 회원 테이블. 기동 시 spring.sql.init 으로 자동 실행됩니다.
-- IF NOT EXISTS 라서 이미 있으면 건너뜁니다(데이터 보존).
--
-- ⚠️ 커뮤니티 확장 컬럼(friend_code ~ last_active_at)은 아래 CREATE 문에 포함돼 있어
--    "새로 만드는 DB"에는 자동 반영됩니다.
--    하지만 로그인 기능을 먼저 띄워서 users 테이블이 "이미 존재"한다면
--    IF NOT EXISTS 때문에 새 컬럼이 추가되지 않습니다.
--    그 경우 파일 맨 아래 [기존 users 테이블 마이그레이션] 주석의 ALTER 문을 MySQL에서 1회 실행하세요.
--    (MySQL은 ADD COLUMN IF NOT EXISTS 를 지원하지 않아 매 기동 자동 실행에는 넣지 않았습니다.)
CREATE TABLE IF NOT EXISTS users (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    email          VARCHAR(100) NOT NULL,
    password       VARCHAR(255) NOT NULL,          -- BCrypt 해시(60자)지만 여유를 둠
    nickname       VARCHAR(50)  NOT NULL,
    role           VARCHAR(20)  NOT NULL DEFAULT 'ROLE_USER',
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    -- ↓↓↓ 커뮤니티(소셜 레이어) 확장 컬럼 ↓↓↓
    friend_code    VARCHAR(20)  NULL,              -- 고유 친구 코드(예: MSJ-AB12CD). 첫 조회 시 자동 발급
    theme_color    VARCHAR(20)  NOT NULL DEFAULT '#5B8DEF', -- 프로필 테마색(hex)
    accent_color   VARCHAR(20)  NOT NULL DEFAULT '#FFD166', -- 강조색(hex)
    status_message VARCHAR(100) NULL,              -- 한 줄 상태 메시지
    last_active_at DATETIME     NULL,              -- 마지막 활동 시각(폴링 판정용)
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email),             -- 이메일 중복 가입 방지(DB 레벨 최종 방어선)
    UNIQUE KEY uk_users_friend_code (friend_code)  -- 친구 코드 고유성 보장
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 친구 관계. 요청(PENDING) → 수락(ACCEPTED) / 거절(REJECTED) 흐름.
-- 친구 목록 = 내가 requester 또는 addressee 이면서 status = 'ACCEPTED' 인 모든 행.
CREATE TABLE IF NOT EXISTS friendships (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    requester_id BIGINT      NOT NULL,             -- 요청 보낸 유저
    addressee_id BIGINT      NOT NULL,             -- 요청 받은 유저
    status       VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING | ACCEPTED | REJECTED
    created_at   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    accepted_at  DATETIME    NULL,                 -- 수락 시각(수락 전엔 NULL)
    PRIMARY KEY (id),
    -- 같은 (보낸이, 받는이) 쌍은 한 행만. 재요청은 기존 행을 재활용한다.
    UNIQUE KEY uk_friendship_pair (requester_id, addressee_id),
    CONSTRAINT chk_friendship_not_self CHECK (requester_id <> addressee_id), -- 자기 자신에게 요청 금지
    CONSTRAINT fk_friendship_requester FOREIGN KEY (requester_id) REFERENCES users (id),
    CONSTRAINT fk_friendship_addressee FOREIGN KEY (addressee_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- 부적(응원). 친구가 "당일" 새로쓰기로 리포트를 완성하면 보내는 한 번의 응원.
-- message    : 받는 사람의 리포트에서 AI가 만든 응원 한 줄(lucky_message)을 발송 시점에 스냅샷.
--              ⚠️ 핵심 트리거 원문은 절대 담지 않는다(받는 사람만 자기 리포트에서 확인).
-- emotion_category : 받는 사람의 대표 감정 스냅샷. 부적 "용지 종류"를 이 값으로 고른다.
CREATE TABLE IF NOT EXISTS talismans (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    sender_id   BIGINT       NOT NULL,             -- 보낸 사람(= 나)
    receiver_id BIGINT       NOT NULL,             -- 받는 사람(= 친구)
    record_id   BIGINT       NOT NULL,             -- 받는 사람의 완성된 리포트 id (중복 방지 키)
    message     VARCHAR(500) NULL,                 -- 발송 시점 lucky_message 스냅샷(AI 응원 한 줄)
    emotion_category VARCHAR(30) NULL,             -- 발송 시점 받는 사람 대표 감정 스냅샷(부적 용지 결정용)
    theme_color VARCHAR(20)  NULL,                 -- 발송 시점 sender 테마색 스냅샷
    is_read     TINYINT(1)   NOT NULL DEFAULT 0,   -- 수령(읽음) 여부, 기본 false
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    -- 같은 리포트로 같은 사람이 두 번 보내지 못하게 막는다(여러 친구는 각자 1번씩 보낼 수 있음).
    UNIQUE KEY uk_talisman_sender_record (sender_id, record_id),
    CONSTRAINT fk_talisman_sender FOREIGN KEY (sender_id) REFERENCES users (id),
    CONSTRAINT fk_talisman_receiver FOREIGN KEY (receiver_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- [기존 talismans 테이블 마이그레이션] (이미 테이블이 있던 경우에만 1회 수동 실행)
-- ALTER TABLE talismans ADD COLUMN emotion_category VARCHAR(30) NULL AFTER message;

-- 리프레시 토큰. 로그인 시 발급해 저장하고, /auth/refresh 에서 회전(rotation)하며,
-- /auth/logout 또는 재사용 감지 시 행을 삭제해 서버에서 강제 무효화한다.
-- "DB에 행이 있다 = 아직 유효한 리프레시 토큰"이 진실의 원천이다.
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    user_id    BIGINT       NOT NULL,             -- 토큰 소유자
    token      VARCHAR(512) NOT NULL,             -- 발급된 리프레시 JWT 원문
    expires_at DATETIME     NOT NULL,             -- 만료 시각(정리/검증용)
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_refresh_token (token),          -- 같은 토큰 중복 저장 방지
    CONSTRAINT fk_refresh_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- =====================================================================
-- [기존 users 테이블 마이그레이션]  (이미 users 테이블이 있던 경우에만, 1회 수동 실행)
-- 위 CREATE 문은 IF NOT EXISTS 라 기존 테이블엔 새 컬럼을 추가하지 못합니다.
-- MySQL 콘솔에서 아래를 한 번만 실행해 컬럼을 추가하세요(이미 있으면 에러가 나니 그땐 무시).
--
-- ALTER TABLE users
--   ADD COLUMN friend_code    VARCHAR(20)  NULL,
--   ADD COLUMN theme_color    VARCHAR(20)  NOT NULL DEFAULT '#5B8DEF',
--   ADD COLUMN accent_color   VARCHAR(20)  NOT NULL DEFAULT '#FFD166',
--   ADD COLUMN status_message VARCHAR(100) NULL,
--   ADD COLUMN last_active_at DATETIME     NULL,
--   ADD UNIQUE KEY uk_users_friend_code (friend_code);
-- =====================================================================


-- 감정 흐름 분석 / 기록 저장 테이블
-- title, summary는 카드/리포트 표시용 메타데이터
-- emotion_category는 6대 감정 분류: anger | disgust | fear | joy | sadness | surprise
-- action_suggestion은 AI가 제안하는 "기억할 것" / 작은 행동 추천 문장
CREATE TABLE IF NOT EXISTS flows (
     id BIGINT NOT NULL AUTO_INCREMENT,
     user_id BIGINT NOT NULL,
     dump_text TEXT NOT NULL,

     title             VARCHAR(100) NULL,
     summary           TEXT         NULL,
     emotion_category  VARCHAR(30)  NULL,
     action_suggestion TEXT         NULL,

     segments_json     JSON         NOT NULL,
     relations_json    JSON         NOT NULL,
     qa_json           JSON         NOT NULL,

     session_complete  TINYINT(1)   NOT NULL DEFAULT 1,
     is_bookmarked     TINYINT(1)   NOT NULL DEFAULT 0,
     created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

     core_trigger TEXT NULL,
     core_trigger_ratio INT NULL,
     lucky_message TEXT NULL,
     one_line VARCHAR(200) NULL,

     PRIMARY KEY (id),
     CONSTRAINT fk_flows_user FOREIGN KEY (user_id) REFERENCES users(id)
         ON DELETE CASCADE

) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ALTER TABLE flows
-- ADD COLUMN emotion_category VARCHAR(30) NULL AFTER summary,
-- ADD COLUMN action_suggestion TEXT NULL AFTER emotion_category;
-- =====================================================================