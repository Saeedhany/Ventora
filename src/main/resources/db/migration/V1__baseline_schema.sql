-- Ventora schema baseline extracted from ventora_schema.sql (MySQL 8.4.10, 2026-11-29).

-- This migration creates the current schema only; it intentionally contains no DROP statements or application data.

-- Existing databases must be baselined at version 1 and must match this schema before this migration is skipped.

SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE `about_pages` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `hero_description` varchar(3000) DEFAULT NULL,
  `hero_title` varchar(200) NOT NULL,
  `hero_value_four` varchar(100) DEFAULT NULL,
  `hero_value_one` varchar(100) DEFAULT NULL,
  `hero_value_three` varchar(100) DEFAULT NULL,
  `hero_value_two` varchar(100) DEFAULT NULL,
  `mission_description` varchar(3000) DEFAULT NULL,
  `mission_title` varchar(200) DEFAULT NULL,
  `published` bit(1) NOT NULL,
  `story_description` varchar(4000) DEFAULT NULL,
  `story_title` varchar(200) DEFAULT NULL,
  `story_video_duration` varchar(20) DEFAULT NULL,
  `story_video_url` varchar(500) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `vision_description` varchar(3000) DEFAULT NULL,
  `vision_title` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `about_statistics` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `display_order` int NOT NULL,
  `label` varchar(100) NOT NULL,
  `value` varchar(40) NOT NULL,
  `about_page_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKllp6w808wgh36yh1j5f679kv` (`about_page_id`),
  CONSTRAINT `FKllp6w808wgh36yh1j5f679kv` FOREIGN KEY (`about_page_id`) REFERENCES `about_pages` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `about_team_members` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `display_order` int NOT NULL,
  `linked_in_url` varchar(500) DEFAULT NULL,
  `name` varchar(150) NOT NULL,
  `photo_url` varchar(500) DEFAULT NULL,
  `role` varchar(120) NOT NULL,
  `about_page_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK4uevf2e6ws1dydpm4pmgmn2em` (`about_page_id`),
  CONSTRAINT `FK4uevf2e6ws1dydpm4pmgmn2em` FOREIGN KEY (`about_page_id`) REFERENCES `about_pages` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `about_values` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `description` varchar(1000) DEFAULT NULL,
  `display_order` int NOT NULL,
  `title` varchar(120) NOT NULL,
  `about_page_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK46q3it16eoij6y9us4bd6bmay` (`about_page_id`),
  CONSTRAINT `FK46q3it16eoij6y9us4bd6bmay` FOREIGN KEY (`about_page_id`) REFERENCES `about_pages` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `blog_categories` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `display_order` int NOT NULL,
  `name` varchar(100) NOT NULL,
  `slug` varchar(120) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKh31sqw6uih12w9ef074k6mxfw` (`name`),
  UNIQUE KEY `UK90f22w2fqsbqkn1fbhqrysqb7` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `blog_page_content` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `blog_description` text,
  `blog_title` varchar(250) DEFAULT NULL,
  `bottom_cta_description` text,
  `bottom_cta_title` varchar(250) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `hero_description` text,
  `hero_title` varchar(250) DEFAULT NULL,
  `newsletter_description` text,
  `newsletter_title` varchar(250) DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `blog_posts` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `author_image_url` varchar(1000) DEFAULT NULL,
  `author_name` varchar(150) NOT NULL,
  `content` json NOT NULL,
  `cover_image_url` varchar(1000) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `excerpt` text,
  `featured` bit(1) NOT NULL,
  `published_at` datetime(6) DEFAULT NULL,
  `reading_time` int NOT NULL,
  `slug` varchar(280) NOT NULL,
  `status` enum('DRAFT','PUBLISHED') NOT NULL,
  `title` varchar(250) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `category_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKfmrqlsu8hgt4xyp3ewt66h287` (`slug`),
  KEY `idx_blog_status_published` (`status`,`published_at`),
  KEY `idx_blog_featured` (`featured`),
  KEY `FKob98yyhofb2qn7x1pk9nmo6aa` (`category_id`),
  CONSTRAINT `FKob98yyhofb2qn7x1pk9nmo6aa` FOREIGN KEY (`category_id`) REFERENCES `blog_categories` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `business_settings` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `business_description` varchar(5000) DEFAULT NULL,
  `company_id` bigint NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `date_format` varchar(20) DEFAULT NULL,
  `default_report_language` varchar(10) DEFAULT NULL,
  `enable_advanced_reporting` bit(1) NOT NULL,
  `enable_budgeting` bit(1) NOT NULL,
  `enable_multi_currency` bit(1) NOT NULL,
  `enable_notifications` bit(1) NOT NULL,
  `first_day_of_week` enum('FRIDAY','MONDAY','SATURDAY','SUNDAY','THURSDAY','TUESDAY','WEDNESDAY') DEFAULT NULL,
  `fiscal_year_start` varchar(5) DEFAULT NULL,
  `number_format` varchar(20) DEFAULT NULL,
  `primary_currency` varchar(3) DEFAULT NULL,
  `time_zone` varchar(100) DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  `working_days` json DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_business_settings_company` (`company_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `business_units` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `company_id` bigint DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `head_manager` varchar(150) DEFAULT NULL,
  `location` varchar(150) DEFAULT NULL,
  `name` varchar(150) NOT NULL,
  `parent_unit_id` bigint DEFAULT NULL,
  `scope` varchar(1000) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `companies` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `business_description` varchar(5000) DEFAULT NULL,
  `company_logo_url` varchar(500) DEFAULT NULL,
  `company_name` varchar(150) DEFAULT NULL,
  `company_size` varchar(50) DEFAULT NULL,
  `country_of_incorporation` varchar(100) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `founded_year` int DEFAULT NULL,
  `headquarters_city` varchar(100) DEFAULT NULL,
  `headquarters_country` varchar(100) DEFAULT NULL,
  `industry` varchar(100) DEFAULT NULL,
  `legal_entity_type` varchar(100) DEFAULT NULL,
  `legal_name` varchar(200) DEFAULT NULL,
  `main_business_domain` varchar(150) DEFAULT NULL,
  `primary_business_model` varchar(150) DEFAULT NULL,
  `profile_status` enum('DRAFT','READY_FOR_REVIEW') NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `website` varchar(255) DEFAULT NULL,
  `organization_model` enum('COMPANY_WITH_SUBSIDIARIES','CORPORATE_GROUP','MULTI_BRANCH','MULTI_DEPARTMENT','SINGLE_COMPANY') DEFAULT NULL,
  `linked_in_url` varchar(500) DEFAULT NULL,
  `twitter_url` varchar(500) DEFAULT NULL,
  `you_tube_url` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `company_branches` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `address_line` varchar(255) NOT NULL,
  `city` varchar(100) DEFAULT NULL,
  `company_id` bigint NOT NULL,
  `contact_name` varchar(150) DEFAULT NULL,
  `contact_title` varchar(150) DEFAULT NULL,
  `country` varchar(100) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `email` varchar(255) DEFAULT NULL,
  `headquarters` bit(1) NOT NULL,
  `name` varchar(150) NOT NULL,
  `phone_number` varchar(30) DEFAULT NULL,
  `postal_code` varchar(30) DEFAULT NULL,
  `state_or_region` varchar(100) DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `company_contact_info` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `company_id` bigint NOT NULL,
  `contact_person` varchar(150) DEFAULT NULL,
  `contact_title` varchar(150) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `fax_number` varchar(30) DEFAULT NULL,
  `official_email` varchar(255) NOT NULL,
  `phone_number` varchar(30) NOT NULL,
  `preferred_channel` enum('EMAIL','PHONE') DEFAULT NULL,
  `secondary_email` varchar(255) DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKqxdx82xbf83cy414ubihal56v` (`company_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `contact_messages` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `email` varchar(150) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `message` varchar(2000) NOT NULL,
  `subject` varchar(100) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `departments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `business_unit_id` bigint NOT NULL,
  `company_id` bigint NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `manager` varchar(150) DEFAULT NULL,
  `name` varchar(150) NOT NULL,
  `team_count` int NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `documentation_categories` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `display_order` int NOT NULL,
  `name` varchar(120) NOT NULL,
  `slug` varchar(140) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK54fhxnwda1n29yt3qdaoavsso` (`name`),
  UNIQUE KEY `UK76bet2ln0t5aucycpvwwkkyt3` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `documentation_page_content` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `get_started_label` varchar(100) DEFAULT NULL,
  `get_started_url` varchar(500) DEFAULT NULL,
  `hero_description` varchar(1000) DEFAULT NULL,
  `hero_title` varchar(300) DEFAULT NULL,
  `need_help_description` varchar(1000) DEFAULT NULL,
  `need_help_title` varchar(300) DEFAULT NULL,
  `search_placeholder` varchar(200) DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `documentation_versions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `is_latest` bit(1) NOT NULL,
  `name` varchar(100) NOT NULL,
  `slug` varchar(120) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKru0kns3ynulvyoaj918uyyfnu` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `features` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `cta_label` varchar(100) DEFAULT NULL,
  `cta_url` varchar(500) DEFAULT NULL,
  `description` text NOT NULL,
  `display_order` int NOT NULL,
  `image_url` varchar(500) DEFAULT NULL,
  `name` varchar(120) NOT NULL,
  `section_label` varchar(150) NOT NULL,
  `slug` varchar(150) NOT NULL,
  `title` varchar(250) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKb6qhwd2ah4bi6b4dlaflberpm` (`name`),
  UNIQUE KEY `UKtawb4bj2rjbliad2tq4a9avwf` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `help_categories` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `display_order` int NOT NULL,
  `name` varchar(100) NOT NULL,
  `slug` varchar(120) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKax51xg1xfsmb603682noa4iks` (`name`),
  UNIQUE KEY `UK3ljd53k06hc17bxy76jui6i29` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `help_center_page_content` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `browse_resources_label` varchar(250) DEFAULT NULL,
  `contact_support_label` varchar(250) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `faq_description` text,
  `faq_title` varchar(250) DEFAULT NULL,
  `hero_description` text,
  `hero_title` varchar(250) DEFAULT NULL,
  `more_resources_description` text,
  `more_resources_title` varchar(250) DEFAULT NULL,
  `other_support_ways` json DEFAULT NULL,
  `quick_access_cards` json DEFAULT NULL,
  `quick_access_description` text,
  `quick_access_title` varchar(250) DEFAULT NULL,
  `search_placeholder` varchar(500) DEFAULT NULL,
  `still_need_help_description` text,
  `still_need_help_title` varchar(250) DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `help_faqs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `answer` text NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `display_order` int NOT NULL,
  `featured` bit(1) NOT NULL,
  `question` varchar(500) NOT NULL,
  `status` enum('DRAFT','PUBLISHED') NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `category_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_help_faq_status_order` (`status`,`display_order`),
  KEY `idx_help_faq_category` (`category_id`),
  CONSTRAINT `FKb26jj8nakv44v5ee4ngibx3cq` FOREIGN KEY (`category_id`) REFERENCES `help_categories` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `home_page_contents` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `locale` enum('AR','EN') NOT NULL,
  `published_at` datetime(6) DEFAULT NULL,
  `seo_description` varchar(500) DEFAULT NULL,
  `seo_title` varchar(200) DEFAULT NULL,
  `status` enum('ARCHIVED','DRAFT','PUBLISHED') NOT NULL,
  `version` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_home_page_locale_status` (`locale`,`status`),
  KEY `idx_home_page_locale_version` (`locale`,`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `home_page_sections` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `display_order` int NOT NULL,
  `section_type` enum('BUILT_FOR_TEAMS','FOOTER','GET_STARTED','HERO','STATISTICS','TESTIMONIALS','WHY_VENTORA') NOT NULL,
  `visible` bit(1) NOT NULL,
  `home_page_content_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_home_section_page_order` (`home_page_content_id`,`display_order`),
  CONSTRAINT `FK9fi964lpcrdbd4lofgkbkg8fm` FOREIGN KEY (`home_page_content_id`) REFERENCES `home_page_contents` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `home_page_statistics_sections` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `description` text,
  `title` varchar(200) DEFAULT NULL,
  `section_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK1q0q7b47iesstj5hknt2teuc2` (`section_id`),
  CONSTRAINT `FKeyv67eaiqjnjn8v0aedudqvro` FOREIGN KEY (`section_id`) REFERENCES `home_page_sections` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `home_page_testimonials_sections` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(200) DEFAULT NULL,
  `section_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKok5qdthuai9yssakv56a9nk4n` (`section_id`),
  CONSTRAINT `FK4bd4ibgdn03jdrjqvcsy6pnoc` FOREIGN KEY (`section_id`) REFERENCES `home_page_sections` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `home_page_version_history` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `action` enum('PUBLISHED','RESTORED') NOT NULL,
  `actor` varchar(150) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `release_note` varchar(500) DEFAULT NULL,
  `home_page_content_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_home_history_created_at` (`created_at`),
  KEY `FKll89yd7dv4ofsvtje1kj9mn2e` (`home_page_content_id`),
  CONSTRAINT `FKll89yd7dv4ofsvtje1kj9mn2e` FOREIGN KEY (`home_page_content_id`) REFERENCES `home_page_contents` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `home_page_why_ventora` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `description` text,
  `title` varchar(200) DEFAULT NULL,
  `section_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK3kx2if0m6vk5by7owdw57lgu3` (`section_id`),
  CONSTRAINT `FK6na3xqqsmv086m0xgrvy1pdhe` FOREIGN KEY (`section_id`) REFERENCES `home_page_sections` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `integration_category` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` text,
  `display_order` int NOT NULL,
  `icon_url` varchar(500) DEFAULT NULL,
  `name` varchar(100) NOT NULL,
  `slug` varchar(120) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK19mgp7vhs2fegio7gojjbb87o` (`name`),
  UNIQUE KEY `UKagmk5bdfqea0olt56r9aulihq` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `integration_page_content` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `bottom_cta_button_label` varchar(120) DEFAULT NULL,
  `bottom_cta_button_url` varchar(500) DEFAULT NULL,
  `bottom_cta_description` text,
  `bottom_cta_title` varchar(250) DEFAULT NULL,
  `categories_description` text,
  `categories_title` varchar(250) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `easy_setup_button_label` varchar(120) DEFAULT NULL,
  `easy_setup_button_url` varchar(500) DEFAULT NULL,
  `easy_setup_description` text,
  `easy_setup_points` json DEFAULT NULL,
  `easy_setup_title` varchar(250) DEFAULT NULL,
  `hero_button_label` varchar(120) DEFAULT NULL,
  `hero_button_url` varchar(500) DEFAULT NULL,
  `hero_description` text,
  `hero_image_url` varchar(500) DEFAULT NULL,
  `hero_title` varchar(250) DEFAULT NULL,
  `popular_description` text,
  `popular_title` varchar(250) DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `integrations` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` text,
  `display_order` int NOT NULL,
  `logo_url` varchar(500) DEFAULT NULL,
  `name` varchar(120) NOT NULL,
  `slug` varchar(150) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `website_url` varchar(500) DEFAULT NULL,
  `is_new` bit(1) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6mjvn9d0iko607hunjwa3dcxi` (`name`),
  UNIQUE KEY `UK98wf0qg3yhwkko4ki6jt5r81f` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `management_team_members` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `company_id` bigint NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `department` varchar(150) DEFAULT NULL,
  `member_type` enum('BOARD_MEMBER','DEPARTMENT_MANAGER','EXECUTIVE_LEADERSHIP','OWNER_SHAREHOLDER') NOT NULL,
  `name` varchar(150) NOT NULL,
  `operational_involvement` varchar(50) DEFAULT NULL,
  `ownership_share` decimal(5,2) DEFAULT NULL,
  `position` varchar(150) DEFAULT NULL,
  `responsibilities` varchar(1000) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `pricing_contents` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `published_at` datetime(6) DEFAULT NULL,
  `status` enum('ARCHIVED','DRAFT','PUBLISHED') NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `pricing_plans` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `annual_price` decimal(10,2) DEFAULT NULL,
  `currency` varchar(3) NOT NULL,
  `description` varchar(1000) DEFAULT NULL,
  `display_order` int NOT NULL,
  `featured` bit(1) NOT NULL,
  `monthly_price` decimal(10,2) NOT NULL,
  `name` varchar(50) NOT NULL,
  `pricing_content_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK1j9s0kbah983qdsq8vgstmu2f` (`name`),
  KEY `FK28n0u7l50saybypp2q4vhx2qi` (`pricing_content_id`),
  CONSTRAINT `FK28n0u7l50saybypp2q4vhx2qi` FOREIGN KEY (`pricing_content_id`) REFERENCES `pricing_contents` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `documentation_articles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(1000) DEFAULT NULL,
  `display_order` int NOT NULL,
  `published_at` datetime(6) DEFAULT NULL,
  `slug` varchar(180) NOT NULL,
  `status` enum('DRAFT','PUBLISHED') NOT NULL,
  `title` varchar(250) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `category_id` bigint NOT NULL,
  `version_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_doc_article_version_status` (`version_id`,`status`),
  KEY `idx_doc_article_category` (`category_id`),
  CONSTRAINT `FK9260lr2x5e2eyok46jfagxu8i` FOREIGN KEY (`category_id`) REFERENCES `documentation_categories` (`id`),
  CONSTRAINT `FKn4g9i48891ar2i2sc422pm2qy` FOREIGN KEY (`version_id`) REFERENCES `documentation_versions` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `documentation_content_blocks` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `content` json NOT NULL,
  `display_order` int NOT NULL,
  `type` enum('CALLOUT','CODE','HEADING','IMAGE','LIST','PARAGRAPH','STEPS') NOT NULL,
  `article_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_doc_block_article_order` (`article_id`,`display_order`),
  CONSTRAINT `FKhfb5m2rj09ca6eom5aufa0rdd` FOREIGN KEY (`article_id`) REFERENCES `documentation_articles` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `documentation_related_articles` (
  `article_id` bigint NOT NULL,
  `related_article_id` bigint NOT NULL,
  PRIMARY KEY (`article_id`,`related_article_id`),
  KEY `FKdvibb9dn9efsxaaxa14iu2j40` (`related_article_id`),
  CONSTRAINT `FKdvibb9dn9efsxaaxa14iu2j40` FOREIGN KEY (`related_article_id`) REFERENCES `documentation_articles` (`id`),
  CONSTRAINT `FKmuf9g7blo78b9f9qdwg6pfia8` FOREIGN KEY (`article_id`) REFERENCES `documentation_articles` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `feature_integrations` (
  `integration_id` bigint NOT NULL,
  `feature_id` bigint NOT NULL,
  PRIMARY KEY (`integration_id`,`feature_id`),
  KEY `FK2ri3vl4hmxjniq71diribkfji` (`feature_id`),
  CONSTRAINT `FK2ri3vl4hmxjniq71diribkfji` FOREIGN KEY (`feature_id`) REFERENCES `features` (`id`),
  CONSTRAINT `FKd68vmbchf4fxdd9xauqfyet7m` FOREIGN KEY (`integration_id`) REFERENCES `integrations` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `feature_points` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `content` varchar(300) NOT NULL,
  `display_order` int NOT NULL,
  `feature_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKhwxestytyrlfbrtmjeaq1skt5` (`feature_id`),
  CONSTRAINT `FKhwxestytyrlfbrtmjeaq1skt5` FOREIGN KEY (`feature_id`) REFERENCES `features` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `feature_sections` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `button_label` varchar(120) DEFAULT NULL,
  `button_url` varchar(500) DEFAULT NULL,
  `content` json DEFAULT NULL,
  `description` text,
  `display_order` int NOT NULL,
  `image_url` varchar(500) DEFAULT NULL,
  `subtitle` varchar(250) DEFAULT NULL,
  `title` varchar(200) DEFAULT NULL,
  `type` varchar(60) NOT NULL,
  `feature_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKg8lss0rbilq3l4st6clcd7951` (`feature_id`),
  CONSTRAINT `FKg8lss0rbilq3l4st6clcd7951` FOREIGN KEY (`feature_id`) REFERENCES `features` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `home_page_built_for_teams` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `description` text,
  `title` varchar(200) DEFAULT NULL,
  `section_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKf92ml7tgkrd6a8lk1irkec24k` (`section_id`),
  CONSTRAINT `FKrq732orf2cfgeoqf1rh78j5p8` FOREIGN KEY (`section_id`) REFERENCES `home_page_sections` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `home_page_features` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `description` text,
  `display_order` int NOT NULL,
  `icon` varchar(100) DEFAULT NULL,
  `title` varchar(150) NOT NULL,
  `why_ventora_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK7c0nivg66h0yn68aie8qmljnu` (`why_ventora_id`),
  CONSTRAINT `FK7c0nivg66h0yn68aie8qmljnu` FOREIGN KEY (`why_ventora_id`) REFERENCES `home_page_why_ventora` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `home_page_footers` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `copyright_text` varchar(500) DEFAULT NULL,
  `newsletter_button_label` varchar(150) DEFAULT NULL,
  `newsletter_description` varchar(250) DEFAULT NULL,
  `newsletter_title` varchar(250) DEFAULT NULL,
  `tagline` varchar(250) DEFAULT NULL,
  `section_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK7out7stgrmj0o5qvw2k4kna6j` (`section_id`),
  CONSTRAINT `FKn7ehbp8y69wonm6u539nf3e5t` FOREIGN KEY (`section_id`) REFERENCES `home_page_sections` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `home_page_get_started` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `description` text,
  `primary_cta_label` varchar(100) DEFAULT NULL,
  `primary_cta_url` varchar(500) DEFAULT NULL,
  `secondary_cta_label` varchar(100) DEFAULT NULL,
  `secondary_cta_url` varchar(500) DEFAULT NULL,
  `title` varchar(250) DEFAULT NULL,
  `section_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKsrhgou0sxdygd64alenetlyrr` (`section_id`),
  CONSTRAINT `FKrjss5qgy82fcfjekm2vcsmtn2` FOREIGN KEY (`section_id`) REFERENCES `home_page_sections` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `home_page_heroes` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `body` text,
  `image_alt_text` varchar(250) DEFAULT NULL,
  `image_url` varchar(1000) DEFAULT NULL,
  `primary_cta_label` varchar(100) DEFAULT NULL,
  `primary_cta_url` varchar(500) DEFAULT NULL,
  `secondary_cta_label` varchar(100) DEFAULT NULL,
  `secondary_cta_url` varchar(500) DEFAULT NULL,
  `title` varchar(250) NOT NULL,
  `section_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK5kpatnimdpgskr12hsbko0t83` (`section_id`),
  CONSTRAINT `FKap34lkc01dnme95e7te1vm5ol` FOREIGN KEY (`section_id`) REFERENCES `home_page_sections` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `home_page_standalone_statistics` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `display_order` int NOT NULL,
  `label` varchar(150) NOT NULL,
  `value` varchar(80) NOT NULL,
  `statistics_section_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK6jfmbi0snmjxsbqbuls5rrok0` (`statistics_section_id`),
  CONSTRAINT `FK6jfmbi0snmjxsbqbuls5rrok0` FOREIGN KEY (`statistics_section_id`) REFERENCES `home_page_statistics_sections` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `home_page_statistics` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `display_order` int NOT NULL,
  `label` varchar(150) NOT NULL,
  `value` varchar(80) NOT NULL,
  `why_ventora_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKfpfbbqxha7ca967q0o32y61xh` (`why_ventora_id`),
  CONSTRAINT `FKfpfbbqxha7ca967q0o32y61xh` FOREIGN KEY (`why_ventora_id`) REFERENCES `home_page_why_ventora` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `home_page_team_benefits` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `description` text,
  `display_order` int NOT NULL,
  `icon` varchar(100) DEFAULT NULL,
  `title` varchar(150) NOT NULL,
  `built_for_teams_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK3m67nyk1ktyfrru4qjqa79nbk` (`built_for_teams_id`),
  CONSTRAINT `FK3m67nyk1ktyfrru4qjqa79nbk` FOREIGN KEY (`built_for_teams_id`) REFERENCES `home_page_built_for_teams` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `home_page_testimonials` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `display_order` int NOT NULL,
  `person_name` varchar(150) NOT NULL,
  `photo_url` varchar(1000) DEFAULT NULL,
  `quote` text NOT NULL,
  `role_or_company` varchar(150) DEFAULT NULL,
  `testimonials_section_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKijvc1aevlmdrlbwsscns1el26` (`testimonials_section_id`),
  CONSTRAINT `FKijvc1aevlmdrlbwsscns1el26` FOREIGN KEY (`testimonials_section_id`) REFERENCES `home_page_testimonials_sections` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `integration_categories` (
  `integration_id` bigint NOT NULL,
  `category_id` bigint NOT NULL,
  PRIMARY KEY (`integration_id`,`category_id`),
  KEY `FK3lxy0s2n1to7piigwojpevk5l` (`category_id`),
  CONSTRAINT `FK3lxy0s2n1to7piigwojpevk5l` FOREIGN KEY (`category_id`) REFERENCES `integration_category` (`id`),
  CONSTRAINT `FK6jt95twcok1hpfdcumsep4sta` FOREIGN KEY (`integration_id`) REFERENCES `integrations` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `plan_features` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `display_order` int NOT NULL,
  `name` varchar(150) NOT NULL,
  `value` varchar(500) NOT NULL,
  `plan_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKh6c16hnwr818sv2qlyo4r29ka` (`plan_id`),
  CONSTRAINT `FKh6c16hnwr818sv2qlyo4r29ka` FOREIGN KEY (`plan_id`) REFERENCES `pricing_plans` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `home_page_footer_links` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `display_order` int NOT NULL,
  `group_name` varchar(100) DEFAULT NULL,
  `label` varchar(120) NOT NULL,
  `url` varchar(500) NOT NULL,
  `footer_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKat3hmcosuq2oj5b6m2inr6npl` (`footer_id`),
  CONSTRAINT `FKat3hmcosuq2oj5b6m2inr6npl` FOREIGN KEY (`footer_id`) REFERENCES `home_page_footers` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

SET FOREIGN_KEY_CHECKS = 1;

