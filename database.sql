-- =====================================================
-- Bug Tracker - DATABASE (schema + seed) - FILE DUY NHẤT
-- Thay thế cho: new_ui.sql, reset_db.sql, seed_only.sql
-- Chạy lại file này là reset sạch toàn bộ DB về trạng thái mẫu.
--
-- Quy ước vai trò (role):
--   * users.role           : vai trò HỆ THỐNG  -> 'ADMIN' | 'USER'
--   * workspace_users.role : vai trò TRONG WORKSPACE -> 'Manager' | 'Developer' | 'Tester'
--
-- Tài khoản mẫu (mật khẩu tất cả: secret123, BCrypt $2a$12$):
--   admin@test.com    -> ADMIN  (quản trị toàn hệ thống)
--   manager@test.com  -> USER   (Manager của workspace 1)
--   dev@test.com      -> USER   (Developer của workspace 1)
--   tester@test.com   -> USER   (Tester của workspace 1)
-- =====================================================

CREATE DATABASE IF NOT EXISTS `new_ui`
  CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `new_ui`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `activity_logs`;
DROP TABLE IF EXISTS `bug_labels`;
DROP TABLE IF EXISTS `bug_histories`;
DROP TABLE IF EXISTS `attachments`;
DROP TABLE IF EXISTS `comments`;
DROP TABLE IF EXISTS `bugs`;
DROP TABLE IF EXISTS `labels`;
DROP TABLE IF EXISTS `workspace_users`;
DROP TABLE IF EXISTS `workspaces`;
DROP TABLE IF EXISTS `members`;
DROP TABLE IF EXISTS `users`;

SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================
-- USERS (tài khoản đăng nhập + vai trò hệ thống)
-- =====================================================
CREATE TABLE `users` (
  `id`         INT(11)      NOT NULL AUTO_INCREMENT,
  `email`      VARCHAR(100) NOT NULL,
  `password`   VARCHAR(255) NOT NULL,
  `role`       ENUM('ADMIN','USER') NOT NULL DEFAULT 'USER',
  `created_at` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_users_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =====================================================
-- MEMBERS (hồ sơ/profile của user - KHÔNG còn cột role)
-- =====================================================
CREATE TABLE `members` (
  `id`        INT(11)      NOT NULL AUTO_INCREMENT,
  `user_id`   INT(11)      NOT NULL,
  `full_name` VARCHAR(100) NOT NULL,
  `avatar`    VARCHAR(255) DEFAULT NULL,
  `phone`     VARCHAR(20)  DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_members_user` (`user_id`),
  CONSTRAINT `fk_members_user` FOREIGN KEY (`user_id`)
      REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =====================================================
-- WORKSPACES
-- =====================================================
CREATE TABLE `workspaces` (
  `id`          INT(11)      NOT NULL AUTO_INCREMENT,
  `name`        VARCHAR(100) NOT NULL,
  `description` TEXT         DEFAULT NULL,
  `created_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =====================================================
-- WORKSPACE_USERS (vai trò trong từng workspace)
-- =====================================================
CREATE TABLE `workspace_users` (
  `workspace_id` INT(11) NOT NULL,
  `user_id`      INT(11) NOT NULL,
  `role`         ENUM('Manager','Developer','Tester') NOT NULL,
  PRIMARY KEY (`workspace_id`,`user_id`),
  KEY `idx_wu_user` (`user_id`),
  CONSTRAINT `fk_wu_workspace` FOREIGN KEY (`workspace_id`)
      REFERENCES `workspaces` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_wu_user` FOREIGN KEY (`user_id`)
      REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =====================================================
-- LABELS (nhãn - tính năng mới triển khai)
-- =====================================================
CREATE TABLE `labels` (
  `id`    INT(11)     NOT NULL AUTO_INCREMENT,
  `name`  VARCHAR(50) NOT NULL,
  `color` VARCHAR(7)  DEFAULT '#6c757d',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_labels_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =====================================================
-- BUGS
-- =====================================================
CREATE TABLE `bugs` (
  `id`          INT(11)      NOT NULL AUTO_INCREMENT,
  `workspace_id` INT(11)     NOT NULL,
  `title`       VARCHAR(255) NOT NULL,
  `description` TEXT         DEFAULT NULL,
  `priority`    ENUM('Low','Medium','High','Critical') DEFAULT 'Medium',
  `status`      ENUM('Open','In Progress','Resolved','Closed') DEFAULT 'Open',
  `reporter_id` INT(11)      NOT NULL,
  `assignee_id` INT(11)      DEFAULT NULL,
  `created_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_bugs_workspace` (`workspace_id`),
  KEY `idx_bugs_reporter` (`reporter_id`),
  KEY `idx_bugs_assignee` (`assignee_id`),
  CONSTRAINT `fk_bugs_workspace` FOREIGN KEY (`workspace_id`)
      REFERENCES `workspaces` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_bugs_reporter` FOREIGN KEY (`reporter_id`)
      REFERENCES `users` (`id`),
  CONSTRAINT `fk_bugs_assignee` FOREIGN KEY (`assignee_id`)
      REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =====================================================
-- COMMENTS
-- =====================================================
CREATE TABLE `comments` (
  `id`         INT(11)   NOT NULL AUTO_INCREMENT,
  `bug_id`     INT(11)   NOT NULL,
  `user_id`    INT(11)   NOT NULL,
  `text`       TEXT      NOT NULL,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_comments_bug` (`bug_id`),
  KEY `idx_comments_user` (`user_id`),
  CONSTRAINT `fk_comments_bug` FOREIGN KEY (`bug_id`)
      REFERENCES `bugs` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_comments_user` FOREIGN KEY (`user_id`)
      REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =====================================================
-- ATTACHMENTS
-- =====================================================
CREATE TABLE `attachments` (
  `id`          INT(11)      NOT NULL AUTO_INCREMENT,
  `bug_id`      INT(11)      NOT NULL,
  `file_name`   VARCHAR(255) NOT NULL,
  `file_size`   BIGINT(20)   DEFAULT NULL,
  `uploaded_at` TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_attachments_bug` (`bug_id`),
  CONSTRAINT `fk_attachments_bug` FOREIGN KEY (`bug_id`)
      REFERENCES `bugs` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =====================================================
-- BUG_HISTORIES (lịch sử thay đổi bug)
-- =====================================================
CREATE TABLE `bug_histories` (
  `id`         INT(11)     NOT NULL AUTO_INCREMENT,
  `bug_id`     INT(11)     NOT NULL,
  `updated_by` INT(11)     NOT NULL,
  `old_status` VARCHAR(50) DEFAULT NULL,
  `new_status` VARCHAR(50) DEFAULT NULL,
  `change_log` TEXT        DEFAULT NULL,
  `created_at` TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_bh_bug` (`bug_id`),
  KEY `idx_bh_user` (`updated_by`),
  CONSTRAINT `fk_bh_bug` FOREIGN KEY (`bug_id`)
      REFERENCES `bugs` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_bh_user` FOREIGN KEY (`updated_by`)
      REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =====================================================
-- BUG_LABELS (gắn nhãn cho bug - tính năng mới)
-- =====================================================
CREATE TABLE `bug_labels` (
  `bug_id`   INT(11) NOT NULL,
  `label_id` INT(11) NOT NULL,
  PRIMARY KEY (`bug_id`,`label_id`),
  KEY `idx_bl_label` (`label_id`),
  CONSTRAINT `fk_bl_bug` FOREIGN KEY (`bug_id`)
      REFERENCES `bugs` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_bl_label` FOREIGN KEY (`label_id`)
      REFERENCES `labels` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =====================================================
-- ACTIVITY_LOGS (nhật ký hoạt động - tính năng mới)
-- Ghi lại hành động của user, có thể gắn với 1 workspace.
-- =====================================================
CREATE TABLE `activity_logs` (
  `id`           INT(11)      NOT NULL AUTO_INCREMENT,
  `user_id`      INT(11)      NOT NULL,
  `workspace_id` INT(11)      DEFAULT NULL,
  `action`       VARCHAR(255) NOT NULL,
  `created_at`   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_al_user` (`user_id`),
  KEY `idx_al_workspace` (`workspace_id`),
  CONSTRAINT `fk_al_user` FOREIGN KEY (`user_id`)
      REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_al_workspace` FOREIGN KEY (`workspace_id`)
      REFERENCES `workspaces` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =====================================================
-- SEED DATA
-- BCrypt hash dưới đây tương ứng mật khẩu "secret123" ($2a$12$)
-- =====================================================
INSERT INTO `users` (`id`, `email`, `password`, `role`) VALUES
(1, 'admin@test.com',   '$2a$12$CeSXYXvTQIc1P.IWfACuDeXNDnv/lQqr.6FRG.GCLLQR.xk61U3wi', 'ADMIN'),
(2, 'manager@test.com', '$2a$12$CeSXYXvTQIc1P.IWfACuDeXNDnv/lQqr.6FRG.GCLLQR.xk61U3wi', 'USER'),
(3, 'dev@test.com',     '$2a$12$CeSXYXvTQIc1P.IWfACuDeXNDnv/lQqr.6FRG.GCLLQR.xk61U3wi', 'USER'),
(4, 'tester@test.com',  '$2a$12$CeSXYXvTQIc1P.IWfACuDeXNDnv/lQqr.6FRG.GCLLQR.xk61U3wi', 'USER');

INSERT INTO `members` (`user_id`, `full_name`, `avatar`, `phone`) VALUES
(1, 'System Admin', NULL, '0900000001'),
(2, 'Manager Tran', NULL, '0987654321'),
(3, 'Dev Nguyen',   NULL, '0912345678'),
(4, 'Tester Pham',  NULL, '0900000000');

INSERT INTO `workspaces` (`id`, `name`, `description`) VALUES
(1, 'Project CRM NextGen', 'Dự án trọng điểm quý 4: Quản lý khách hàng');

INSERT INTO `workspace_users` (`workspace_id`, `user_id`, `role`) VALUES
(1, 2, 'Manager'),
(1, 3, 'Developer'),
(1, 4, 'Tester');

INSERT INTO `labels` (`id`, `name`, `color`) VALUES
(1, 'Bug',         '#ff4444'),
(2, 'UI/UX',       '#22c55e'),
(3, 'Urgent',      '#a855f7'),
(4, 'Enhancement', '#3b82f6');

INSERT INTO `bugs` (`id`, `workspace_id`, `title`, `description`, `priority`, `status`, `reporter_id`, `assignee_id`) VALUES
(1, 1, 'Gãy layout màn hình Login', 'Khi xem trên điện thoại, nút Đăng nhập bị méo', 'High',   'Open',        4, 3),
(2, 1, 'Không xuất được báo cáo PDF', 'Bấm xuất PDF bị màn hình trắng',               'Medium', 'In Progress', 4, 3);

INSERT INTO `bug_labels` (`bug_id`, `label_id`) VALUES
(1, 1), (1, 2),
(2, 1), (2, 3);

INSERT INTO `bug_histories` (`bug_id`, `updated_by`, `old_status`, `new_status`, `change_log`) VALUES
(2, 4, 'Open', 'In Progress', 'Status changed from Open to In Progress');

INSERT INTO `comments` (`bug_id`, `user_id`, `text`) VALUES
(1, 2, 'Lỗi này có vẻ gấp, Dev Nguyen ưu tiên sửa nhé!'),
(1, 3, 'Vâng sếp, em xử lý ngay đây ạ.');

INSERT INTO `activity_logs` (`user_id`, `workspace_id`, `action`) VALUES
(2, 1, 'Tạo workspace "Project CRM NextGen"'),
(4, 1, 'Tạo bug "Gãy layout màn hình Login"'),
(4, 1, 'Đổi trạng thái bug #2: Open -> In Progress');