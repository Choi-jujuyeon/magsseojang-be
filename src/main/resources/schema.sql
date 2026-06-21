-- 회원 테이블. 기동 시 spring.sql.init 으로 자동 실행됩니다.
-- IF NOT EXISTS 라서 이미 있으면 건너뜁니다(데이터 보존).
CREATE TABLE IF NOT EXISTS users (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    email      VARCHAR(100) NOT NULL,
    password   VARCHAR(255) NOT NULL,          -- BCrypt 해시(60자)지만 여유를 둠
    nickname   VARCHAR(50)  NOT NULL,
    role       VARCHAR(20)  NOT NULL DEFAULT 'ROLE_USER',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email)          -- 이메일 중복 가입 방지(DB 레벨 최종 방어선)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;


CREATE TABLE IF NOT EXISTS flows (
     id               BIGINT       NOT NULL AUTO_INCREMENT,
     user_id          BIGINT       NOT NULL,
     dump_text        TEXT         NOT NULL,
     title            VARCHAR(100) NULL,
    summary          TEXT         NULL,
    segments_json    JSON         NOT NULL,
    relations_json   JSON         NOT NULL,
    qa_json          JSON         NOT NULL,
    session_complete TINYINT(1)   NOT NULL DEFAULT 1,
    is_bookmarked    TINYINT(1)   NOT NULL DEFAULT 0,
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_flows_user FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE
    ) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;