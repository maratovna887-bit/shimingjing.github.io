
CREATE TABLE IF NOT EXISTS users (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(12) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS questions (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  category VARCHAR(20) NOT NULL,
  question_text VARCHAR(500) NOT NULL,
  option_a VARCHAR(255) NOT NULL,
  option_b VARCHAR(255) NOT NULL,
  option_c VARCHAR(255) NOT NULL,
  option_d VARCHAR(255) NOT NULL,
  correct_answer VARCHAR(1) NOT NULL,
  seed_key VARCHAR(40) UNIQUE,
  INDEX idx_questions_category_id (category, id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS results (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  quiz_title VARCHAR(100) NOT NULL,
  score INT NOT NULL,
  total_questions INT NOT NULL,
  completed_at DATETIME(6) NOT NULL,
  CONSTRAINT fk_result_user FOREIGN KEY (user_id) REFERENCES users(id),
  INDEX idx_results_user_id (user_id, id)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS diver (
 id BIGINT PRIMARY KEY, revision BIGINT, step INT NOT NULL, xp INT NOT NULL,
 pearls INT NOT NULL, mistakes INT NOT NULL, streak INT NOT NULL,
 owned INT NOT NULL, placed INT NOT NULL, missed BIT NOT NULL, last_dive DATE,
 FOREIGN KEY(id) REFERENCES users(id)
);
CREATE TABLE IF NOT EXISTS learning_profile (
 id BIGINT PRIMARY KEY, revision BIGINT, lang VARCHAR(255), goal VARCHAR(255), course VARCHAR(255),
 target INT NOT NULL, basics INT NOT NULL, attempt BIGINT, practice_day DATE, practice_mask INT NOT NULL DEFAULT 0,
 FOREIGN KEY(id) REFERENCES users(id));
CREATE TABLE IF NOT EXISTS placement_attempt (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, revision BIGINT, learner BIGINT NOT NULL,
 answers VARCHAR(255), level VARCHAR(255), recommended VARCHAR(255), finished DATETIME(6), start_step INT NOT NULL,
 scores VARCHAR(255), FOREIGN KEY(learner) REFERENCES users(id));
CREATE TABLE IF NOT EXISTS lesson_report (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, learner BIGINT NOT NULL, position INT NOT NULL,
 errors INT NOT NULL,xp INT NOT NULL,pearls INT NOT NULL,started DATETIME(6),finished DATETIME(6),
 FOREIGN KEY(learner) REFERENCES users(id));
