-- ==========================================
-- SmartQA Database Initialization
-- ==========================================

CREATE DATABASE IF NOT EXISTS `smartqa` DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `smartqa`;

-- 1. User table
CREATE TABLE IF NOT EXISTS `user` (
    `id`         BIGINT       PRIMARY KEY AUTO_INCREMENT,
    `username`   VARCHAR(50)  NOT NULL UNIQUE COMMENT 'username',
    `password`   VARCHAR(255) NOT NULL COMMENT 'password (BCrypt)',
    `nickname`   VARCHAR(100) DEFAULT '' COMMENT 'nickname',
    `email`      VARCHAR(100) DEFAULT '' COMMENT 'email',
    `avatar`     VARCHAR(500) DEFAULT '' COMMENT 'avatar URL',
    `role`       VARCHAR(20)  DEFAULT 'USER' COMMENT 'role: USER/VIP/ADMIN',
    `status`     TINYINT      DEFAULT 1 COMMENT 'status: 0=disabled 1=normal',
    `deleted`    TINYINT      DEFAULT 0 COMMENT 'soft delete: 0=no 1=yes',
    `created_at` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='User table';

-- 2. Conversation table
CREATE TABLE IF NOT EXISTS `conversation` (
    `id`         BIGINT       PRIMARY KEY AUTO_INCREMENT,
    `user_id`    BIGINT       NOT NULL COMMENT 'user ID',
    `title`      VARCHAR(200) DEFAULT 'New Chat' COMMENT 'conversation title',
    `model_name` VARCHAR(50)  DEFAULT 'deepseek-chat' COMMENT 'AI model name',
    `kb_id`      BIGINT       DEFAULT NULL COMMENT 'knowledge base ID (nullable)',
    `deleted`    TINYINT      DEFAULT 0,
    `created_at` DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Conversation table';

-- 3. Message table
CREATE TABLE IF NOT EXISTS `message` (
    `id`              BIGINT  PRIMARY KEY AUTO_INCREMENT,
    `conversation_id` BIGINT  NOT NULL COMMENT 'conversation ID',
    `role`            VARCHAR(20) NOT NULL COMMENT 'system/user/assistant',
    `content`         TEXT    NOT NULL COMMENT 'message content',
    `token_count`     INT     DEFAULT 0 COMMENT 'token consumption',
    `deleted`         TINYINT DEFAULT 0,
    `created_at`      DATETIME DEFAULT CURRENT_TIMESTAMP,
    `updated_at`      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_conv_id` (`conversation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Message table';

-- 4. Knowledge Base table
CREATE TABLE IF NOT EXISTS `knowledge_base` (
    `id`          BIGINT       PRIMARY KEY AUTO_INCREMENT,
    `user_id`     BIGINT       NOT NULL COMMENT 'user ID',
    `name`        VARCHAR(100) NOT NULL COMMENT 'knowledge base name',
    `description` VARCHAR(500) DEFAULT '' COMMENT 'description',
    `doc_count`   INT          DEFAULT 0 COMMENT 'document count',
    `status`      TINYINT      DEFAULT 1 COMMENT 'status: 0=disabled 1=active',
    `deleted`     TINYINT      DEFAULT 0,
    `created_at`  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Knowledge base table';

-- 5. Document table
CREATE TABLE IF NOT EXISTS `document` (
    `id`           BIGINT       PRIMARY KEY AUTO_INCREMENT,
    `kb_id`        BIGINT       NOT NULL COMMENT 'knowledge base ID',
    `file_name`    VARCHAR(200) NOT NULL COMMENT 'original file name',
    `file_type`    VARCHAR(20)  DEFAULT '' COMMENT 'file type: pdf/docx/txt',
    `file_size`    BIGINT       DEFAULT 0 COMMENT 'file size in bytes',
    `file_path`    VARCHAR(500) DEFAULT '' COMMENT 'stored file path',
    `content`      LONGTEXT     COMMENT 'extracted text content',
    `chunk_count`  INT          DEFAULT 0 COMMENT 'chunk count',
    `status`       TINYINT      DEFAULT 0 COMMENT 'status: 0=pending 1=indexed 2=failed',
    `deleted`      TINYINT      DEFAULT 0,
    `created_at`   DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_kb_id` (`kb_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Document table';

-- 6. Document Chunk table (for RAG)
CREATE TABLE IF NOT EXISTS `document_chunk` (
    `id`           BIGINT       PRIMARY KEY AUTO_INCREMENT,
    `doc_id`       BIGINT       NOT NULL COMMENT 'document ID',
    `kb_id`        BIGINT       NOT NULL COMMENT 'knowledge base ID',
    `chunk_index`  INT          NOT NULL COMMENT 'chunk index within document',
    `content`      TEXT         NOT NULL COMMENT 'chunk text content',
    `char_length`  INT          DEFAULT 0 COMMENT 'chunk character length',
    `deleted`      TINYINT      DEFAULT 0,
    `created_at`   DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_doc_id` (`doc_id`),
    INDEX `idx_kb_id` (`kb_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Document chunk table for RAG';

-- 7. Prompt Template table
CREATE TABLE IF NOT EXISTS `prompt_template` (
    `id`          BIGINT       PRIMARY KEY AUTO_INCREMENT,
    `user_id`     BIGINT       NOT NULL COMMENT 'user ID',
    `name`        VARCHAR(100) NOT NULL COMMENT 'template name',
    `content`     TEXT         NOT NULL COMMENT 'template content with placeholders',
    `category`    VARCHAR(50)  DEFAULT 'general' COMMENT 'category: general/translate/code/creative/analysis',
    `description` VARCHAR(500) DEFAULT '' COMMENT 'description',
    `use_count`   BIGINT       DEFAULT 0 COMMENT 'usage count',
    `status`      TINYINT      DEFAULT 1 COMMENT 'status: 0=disabled 1=active',
    `deleted`     TINYINT      DEFAULT 0,
    `created_at`  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Prompt template table';

-- 8. AI Model Configuration table
CREATE TABLE IF NOT EXISTS `ai_model_config` (
    `id`           BIGINT       PRIMARY KEY AUTO_INCREMENT,
    `user_id`      BIGINT       NOT NULL COMMENT 'user ID',
    `model_name`   VARCHAR(50)  NOT NULL COMMENT 'model identifier (e.g., MiMo-v2.5-pro)',
    `display_name` VARCHAR(100) DEFAULT '' COMMENT 'display name',
    `base_url`     VARCHAR(200) NOT NULL COMMENT 'API base URL',
    `api_key`      VARCHAR(200) NOT NULL COMMENT 'API key',
    `max_tokens`   INT          DEFAULT 4096 COMMENT 'max tokens',
    `temperature`  DOUBLE       DEFAULT 0.7 COMMENT 'temperature',
    `is_default`   TINYINT      DEFAULT 0 COMMENT 'is default model: 0=no 1=yes',
    `status`       TINYINT      DEFAULT 1 COMMENT 'status: 0=disabled 1=active',
    `deleted`      TINYINT      DEFAULT 0,
    `created_at`   DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`),
    UNIQUE KEY `uk_user_model` (`user_id`, `model_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI model configuration table';

-- 9. System Configuration table
CREATE TABLE IF NOT EXISTS `system_config` (
    `id`           BIGINT       PRIMARY KEY AUTO_INCREMENT,
    `user_id`      BIGINT       NOT NULL COMMENT 'user ID',
    `config_key`   VARCHAR(100) NOT NULL COMMENT 'config key',
    `config_value` TEXT         NOT NULL COMMENT 'config value',
    `config_type`  VARCHAR(20)  DEFAULT 'string' COMMENT 'type: string/number/boolean/json',
    `description`  VARCHAR(500) DEFAULT '' COMMENT 'description',
    `config_group` VARCHAR(50)  DEFAULT 'general' COMMENT 'group: general/ai/chat/ui',
    `deleted`      TINYINT      DEFAULT 0,
    `created_at`   DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`),
    UNIQUE KEY `uk_user_key` (`user_id`, `config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='System configuration table';

-- 10. Chunk Vector table (for vector search)
CREATE TABLE IF NOT EXISTS `chunk_vector` (
    `id`           BIGINT       PRIMARY KEY AUTO_INCREMENT,
    `chunk_id`     BIGINT       NOT NULL COMMENT 'document chunk ID',
    `doc_id`       BIGINT       NOT NULL COMMENT 'document ID',
    `kb_id`        BIGINT       NOT NULL COMMENT 'knowledge base ID',
    `vector_data`  TEXT         NOT NULL COMMENT 'vector data as JSON array',
    `dimensions`   INT          DEFAULT 128 COMMENT 'vector dimensions',
    `deleted`      TINYINT      DEFAULT 0,
    `created_at`   DATETIME     DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_chunk_id` (`chunk_id`),
    INDEX `idx_doc_id` (`doc_id`),
    INDEX `idx_kb_id` (`kb_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Chunk vector table for vector search';
