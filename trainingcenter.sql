-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Hôte : 127.0.0.1
-- Généré le : mer. 21 jan. 2026 à 20:00
-- Version du serveur : 10.4.32-MariaDB
-- Version de PHP : 8.0.30

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `trainingcenter`
--

-- --------------------------------------------------------

--
-- Structure de la table `app_users`
--

CREATE TABLE `app_users` (
  `id` bigint(20) NOT NULL,
  `email` varchar(255) NOT NULL,
  `first_name` varchar(255) DEFAULT NULL,
  `last_name` varchar(255) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('ADMIN','TRAINER','STUDENT') DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `app_users`
--

INSERT INTO `app_users` (`id`, `email`, `first_name`, `last_name`, `password`, `role`) VALUES
(58, 'admin@test.com', 'Admin', 'System', '$2a$10$uqET7PCRXtlD/6bKq8R4PuzP6fcTwEYByoHr6YhGwtPnTLKu2mV6G', 'ADMIN'),
(59, 'trainer@test.com', 'Sami', 'Trainer', '$2a$10$sd3.CTepcxRFvWS20.R8H.5ikdwTFXLpTvCee6h/aRPWCaQDMSCfa', 'TRAINER'),
(60, 'student@test.com', 'Ali', 'Student', '$2a$10$OlDRTsYDGz3Ynk4gC28t8O5YcUea25fnm3/7HL1hKpYhPteN/cX1u', 'STUDENT'),
(61, 'ahmed@test.com', 'ahmed', 'trainer', '$2a$10$avujC9f132WemBhMGUZgOu3YAw1NG8TBqLu/p/kkuQQ2DsjFfcNsy', 'TRAINER'),
(62, 's@test.com', 'salah', 's', '$2a$10$xlKgHZ6xrFXCU8eun8xdYOv86VVltNe3LidjlQUA7MuHJYT/0liaC', 'STUDENT'),
(63, 'fedi@test.com', 'fedi', 'trainer', '$2a$10$h.I0Sukg0lDk7N9GeaCxd.KQNRprlzUkph34y90SZZsbacPbHDjgC', 'TRAINER'),
(65, 'Med@test.com', 'Mohamed ', 'trainer', '$2a$10$DjdLGR9gcLr2T5IKqGNUW.YRxqJg7PgDAVxGJWMcUlHQONheEsfce', 'TRAINER'),
(66, 'basma@test.com', 'Basma', 'student', '$2a$10$TC82vB2PDAQ4qFN7IQQDke.S2E1O8Futvxuzw0Eli2dhISlJW5pYS', 'STUDENT');

-- --------------------------------------------------------

--
-- Structure de la table `classrooms`
--

CREATE TABLE `classrooms` (
  `id` bigint(20) NOT NULL,
  `capacity` int(11) DEFAULT NULL,
  `equipments` varchar(255) DEFAULT NULL,
  `name` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `classrooms`
--

INSERT INTO `classrooms` (`id`, `capacity`, `equipments`, `name`) VALUES
(19, 25, NULL, 'Salle Labo 1'),
(20, 30, NULL, 'salle Labo2');

-- --------------------------------------------------------

--
-- Structure de la table `courses`
--

CREATE TABLE `courses` (
  `id` bigint(20) NOT NULL,
  `credits` int(11) DEFAULT NULL,
  `title` varchar(255) NOT NULL,
  `session_id` bigint(20) DEFAULT NULL,
  `specialty_id` bigint(20) DEFAULT NULL,
  `trainer_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `courses`
--

INSERT INTO `courses` (`id`, `credits`, `title`, `session_id`, `specialty_id`, `trainer_id`) VALUES
(23, 10, 'Spring Boot & React', NULL, NULL, 19),
(24, NULL, 'flutter', NULL, NULL, 20),
(25, NULL, 'react-native', NULL, NULL, 20),
(26, NULL, 'devopscours', NULL, NULL, 21),
(27, NULL, 'Cours bi', NULL, NULL, 22);

-- --------------------------------------------------------

--
-- Structure de la table `course_materials`
--

CREATE TABLE `course_materials` (
  `id` bigint(20) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `type` varchar(255) DEFAULT NULL,
  `url` varchar(255) DEFAULT NULL,
  `course_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `course_specialties`
--

CREATE TABLE `course_specialties` (
  `course_id` bigint(20) NOT NULL,
  `specialty_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `course_specialties`
--

INSERT INTO `course_specialties` (`course_id`, `specialty_id`) VALUES
(23, 19),
(24, 21),
(25, 21),
(26, 22),
(27, 23);

-- --------------------------------------------------------

--
-- Structure de la table `enrollments`
--

CREATE TABLE `enrollments` (
  `id` bigint(20) NOT NULL,
  `status` enum('PENDING','APPROVED','REJECTED') DEFAULT NULL,
  `course_id` bigint(20) DEFAULT NULL,
  `grade_id` bigint(20) DEFAULT NULL,
  `student_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `enrollments`
--

INSERT INTO `enrollments` (`id`, `status`, `course_id`, `grade_id`, `student_id`) VALUES
(16, 'APPROVED', 23, 14, 22),
(17, 'APPROVED', 24, 15, 23),
(18, 'APPROVED', 25, 16, 23);

-- --------------------------------------------------------

--
-- Structure de la table `grades`
--

CREATE TABLE `grades` (
  `id` bigint(20) NOT NULL,
  `remark` varchar(255) DEFAULT NULL,
  `value` double DEFAULT NULL,
  `grade_value` double DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `grades`
--

INSERT INTO `grades` (`id`, `remark`, `value`, `grade_value`) VALUES
(14, 'Excellent work', NULL, 15.5),
(15, 'bien', NULL, 15),
(16, 'assez bien', NULL, 10);

-- --------------------------------------------------------

--
-- Structure de la table `group_courses`
--

CREATE TABLE `group_courses` (
  `group_id` bigint(20) NOT NULL,
  `course_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `group_courses`
--

INSERT INTO `group_courses` (`group_id`, `course_id`) VALUES
(18, 23),
(19, 24),
(19, 25);

-- --------------------------------------------------------

--
-- Structure de la table `schedules`
--

CREATE TABLE `schedules` (
  `id` bigint(20) NOT NULL,
  `day_of_week` enum('MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY') DEFAULT NULL,
  `end_time` time(6) NOT NULL,
  `start_time` time(6) NOT NULL,
  `classroom_id` bigint(20) DEFAULT NULL,
  `course_id` bigint(20) DEFAULT NULL,
  `group_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `schedules`
--

INSERT INTO `schedules` (`id`, `day_of_week`, `end_time`, `start_time`, `classroom_id`, `course_id`, `group_id`) VALUES
(18, 'MONDAY', '12:00:00.000000', '09:00:00.000000', 19, 23, 18),
(19, 'TUESDAY', '10:00:00.000000', '08:00:00.000000', 19, 24, 19),
(20, 'WEDNESDAY', '10:00:00.000000', '08:00:00.000000', 19, 26, 20),
(21, 'THURSDAY', '10:00:00.000000', '08:00:00.000000', 20, 27, 21);

-- --------------------------------------------------------

--
-- Structure de la table `sessions`
--

CREATE TABLE `sessions` (
  `session_type` varchar(31) NOT NULL,
  `id` bigint(20) NOT NULL,
  `end_date` date DEFAULT NULL,
  `name` varchar(255) NOT NULL,
  `start_date` date DEFAULT NULL,
  `academic_year_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `sessions`
--

INSERT INTO `sessions` (`session_type`, `id`, `end_date`, `name`, `start_date`, `academic_year_id`) VALUES
('YEAR', 16, '2026-06-30', '2025-2026', '2025-09-01', NULL);

-- --------------------------------------------------------

--
-- Structure de la table `specialties`
--

CREATE TABLE `specialties` (
  `id` bigint(20) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `name` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `specialties`
--

INSERT INTO `specialties` (`id`, `description`, `name`) VALUES
(19, 'Formation Fullstack', 'Développement Web'),
(21, 'Formation Fullstack', 'developpement mobile'),
(22, 'devops', 'devops'),
(23, 'business intelligence', 'BI');

-- --------------------------------------------------------

--
-- Structure de la table `students`
--

CREATE TABLE `students` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `matricule` varchar(255) DEFAULT NULL,
  `group_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `students`
--

INSERT INTO `students` (`id`, `user_id`, `matricule`, `group_id`) VALUES
(22, 60, 'STU-0001', 18),
(23, 62, 'STU-0002', 19),
(25, 66, 'STU-0003', 21);

-- --------------------------------------------------------

--
-- Structure de la table `student_groups`
--

CREATE TABLE `student_groups` (
  `student_id` bigint(20) NOT NULL,
  `group_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `trainers`
--

CREATE TABLE `trainers` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `specialty_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `trainers`
--

INSERT INTO `trainers` (`id`, `user_id`, `specialty_id`) VALUES
(19, 59, 19),
(20, 61, 21),
(21, 63, 22),
(22, 65, 23);

-- --------------------------------------------------------

--
-- Structure de la table `training_groups`
--

CREATE TABLE `training_groups` (
  `id` bigint(20) NOT NULL,
  `name` varchar(255) NOT NULL,
  `academic_year_id` bigint(20) DEFAULT NULL,
  `specialty_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `training_groups`
--

INSERT INTO `training_groups` (`id`, `name`, `academic_year_id`, `specialty_id`) VALUES
(18, 'Groupe Dev-1', 16, 19),
(19, 'Groupe-mobile1', 16, 21),
(20, 'groupe devops', 16, 22),
(21, 'Groupe BI', 16, 23);

-- --------------------------------------------------------

--
-- Structure de la table `users`
--

CREATE TABLE `users` (
  `id` bigint(20) NOT NULL,
  `email` varchar(255) NOT NULL,
  `first_name` varchar(255) DEFAULT NULL,
  `last_name` varchar(255) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('ADMIN','TRAINER','STUDENT') DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `users`
--

INSERT INTO `users` (`id`, `email`, `first_name`, `last_name`, `password`, `role`) VALUES
(1, 'admin@test.com', 'Admin', 'User', '$2a$10$nt5R8WfypYgrr0GraFSe.usLh.hJotfH9MRoGPtqom22ep3oBD67e', 'ADMIN');

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `app_users`
--
ALTER TABLE `app_users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK_4vj92ux8a2eehds1mdvmks473` (`email`);

--
-- Index pour la table `classrooms`
--
ALTER TABLE `classrooms`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK_7yey8vi13fi8vuxrarkj0ortc` (`name`);

--
-- Index pour la table `courses`
--
ALTER TABLE `courses`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKge4fejk9girwswopww5bkbq5c` (`session_id`),
  ADD KEY `FKntf3os4cq1sepf03scsi50y8t` (`specialty_id`),
  ADD KEY `FKq2m4qvc0t2ukx6gw2y8ogwfao` (`trainer_id`);

--
-- Index pour la table `course_materials`
--
ALTER TABLE `course_materials`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKjobqk7m872wjsw0y29tle6wek` (`course_id`);

--
-- Index pour la table `course_specialties`
--
ALTER TABLE `course_specialties`
  ADD KEY `FKssq3993s9mt5jl6c1mcpb9mav` (`specialty_id`),
  ADD KEY `FKeo3nt2emuklj71if941immocj` (`course_id`);

--
-- Index pour la table `enrollments`
--
ALTER TABLE `enrollments`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK_gkiw9pcj7x5fbrevfc144ecnw` (`grade_id`),
  ADD KEY `FKho8mcicp4196ebpltdn9wl6co` (`course_id`),
  ADD KEY `FK8kf1u1857xgo56xbfmnif2c51` (`student_id`);

--
-- Index pour la table `grades`
--
ALTER TABLE `grades`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `group_courses`
--
ALTER TABLE `group_courses`
  ADD KEY `FK485xot4f93vxt0tdnwh8m9834` (`course_id`),
  ADD KEY `FK9rl98512fbd0j0fgbathu18fv` (`group_id`);

--
-- Index pour la table `schedules`
--
ALTER TABLE `schedules`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKetjivfiadf6tro4vbyxhn52cg` (`classroom_id`),
  ADD KEY `FK8lk7tc6810l6pgy077cavr8uq` (`course_id`),
  ADD KEY `FKq30br4u5k0lo9o6ymqem4s20k` (`group_id`);

--
-- Index pour la table `sessions`
--
ALTER TABLE `sessions`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK5h6lm63wmdfx5j6i30hx2wyhg` (`academic_year_id`);

--
-- Index pour la table `specialties`
--
ALTER TABLE `specialties`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK_bhb8s9o5hv30lkbidtod9cixc` (`name`);

--
-- Index pour la table `students`
--
ALTER TABLE `students`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK_g4fwvutq09fjdlb4bb0byp7t` (`user_id`),
  ADD UNIQUE KEY `UK_1psraxut9bwn2why6ex4xf1en` (`matricule`),
  ADD KEY `FK2prmfs48j2beo9emg3ud3b5wv` (`group_id`);

--
-- Index pour la table `student_groups`
--
ALTER TABLE `student_groups`
  ADD KEY `FKasej2l3e74m64b7diai0cqhin` (`group_id`),
  ADD KEY `FK2lrixbmu6gchpunl625qiqmc3` (`student_id`);

--
-- Index pour la table `trainers`
--
ALTER TABLE `trainers`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK_se8qmhomor3guutjui5wfmrk3` (`user_id`),
  ADD KEY `FKjj0xwpfdnfhmcu74ot9n89t7q` (`specialty_id`);

--
-- Index pour la table `training_groups`
--
ALTER TABLE `training_groups`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKrxlcytwr6037qieu95ncwvkal` (`academic_year_id`),
  ADD KEY `FKdyctcur25feasdpvas5o5at2n` (`specialty_id`);

--
-- Index pour la table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK_6dotkott2kjsp8vw4d0m25fb7` (`email`);

--
-- AUTO_INCREMENT pour les tables déchargées
--

--
-- AUTO_INCREMENT pour la table `app_users`
--
ALTER TABLE `app_users`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=67;

--
-- AUTO_INCREMENT pour la table `classrooms`
--
ALTER TABLE `classrooms`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=21;

--
-- AUTO_INCREMENT pour la table `courses`
--
ALTER TABLE `courses`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=28;

--
-- AUTO_INCREMENT pour la table `course_materials`
--
ALTER TABLE `course_materials`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT pour la table `enrollments`
--
ALTER TABLE `enrollments`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=19;

--
-- AUTO_INCREMENT pour la table `grades`
--
ALTER TABLE `grades`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=17;

--
-- AUTO_INCREMENT pour la table `schedules`
--
ALTER TABLE `schedules`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=22;

--
-- AUTO_INCREMENT pour la table `sessions`
--
ALTER TABLE `sessions`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=17;

--
-- AUTO_INCREMENT pour la table `specialties`
--
ALTER TABLE `specialties`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=24;

--
-- AUTO_INCREMENT pour la table `students`
--
ALTER TABLE `students`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=26;

--
-- AUTO_INCREMENT pour la table `trainers`
--
ALTER TABLE `trainers`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=23;

--
-- AUTO_INCREMENT pour la table `training_groups`
--
ALTER TABLE `training_groups`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=22;

--
-- AUTO_INCREMENT pour la table `users`
--
ALTER TABLE `users`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `courses`
--
ALTER TABLE `courses`
  ADD CONSTRAINT `FKge4fejk9girwswopww5bkbq5c` FOREIGN KEY (`session_id`) REFERENCES `sessions` (`id`),
  ADD CONSTRAINT `FKntf3os4cq1sepf03scsi50y8t` FOREIGN KEY (`specialty_id`) REFERENCES `specialties` (`id`),
  ADD CONSTRAINT `FKq2m4qvc0t2ukx6gw2y8ogwfao` FOREIGN KEY (`trainer_id`) REFERENCES `trainers` (`id`);

--
-- Contraintes pour la table `course_materials`
--
ALTER TABLE `course_materials`
  ADD CONSTRAINT `FKjobqk7m872wjsw0y29tle6wek` FOREIGN KEY (`course_id`) REFERENCES `courses` (`id`);

--
-- Contraintes pour la table `course_specialties`
--
ALTER TABLE `course_specialties`
  ADD CONSTRAINT `FKeo3nt2emuklj71if941immocj` FOREIGN KEY (`course_id`) REFERENCES `courses` (`id`),
  ADD CONSTRAINT `FKssq3993s9mt5jl6c1mcpb9mav` FOREIGN KEY (`specialty_id`) REFERENCES `specialties` (`id`);

--
-- Contraintes pour la table `enrollments`
--
ALTER TABLE `enrollments`
  ADD CONSTRAINT `FK8kf1u1857xgo56xbfmnif2c51` FOREIGN KEY (`student_id`) REFERENCES `students` (`id`),
  ADD CONSTRAINT `FKho8mcicp4196ebpltdn9wl6co` FOREIGN KEY (`course_id`) REFERENCES `courses` (`id`),
  ADD CONSTRAINT `FKube0t8hvfshln29fsjjhvs0v` FOREIGN KEY (`grade_id`) REFERENCES `grades` (`id`);

--
-- Contraintes pour la table `group_courses`
--
ALTER TABLE `group_courses`
  ADD CONSTRAINT `FK485xot4f93vxt0tdnwh8m9834` FOREIGN KEY (`course_id`) REFERENCES `courses` (`id`),
  ADD CONSTRAINT `FK9rl98512fbd0j0fgbathu18fv` FOREIGN KEY (`group_id`) REFERENCES `training_groups` (`id`);

--
-- Contraintes pour la table `schedules`
--
ALTER TABLE `schedules`
  ADD CONSTRAINT `FK8lk7tc6810l6pgy077cavr8uq` FOREIGN KEY (`course_id`) REFERENCES `courses` (`id`),
  ADD CONSTRAINT `FKetjivfiadf6tro4vbyxhn52cg` FOREIGN KEY (`classroom_id`) REFERENCES `classrooms` (`id`),
  ADD CONSTRAINT `FKq30br4u5k0lo9o6ymqem4s20k` FOREIGN KEY (`group_id`) REFERENCES `training_groups` (`id`);

--
-- Contraintes pour la table `sessions`
--
ALTER TABLE `sessions`
  ADD CONSTRAINT `FK5h6lm63wmdfx5j6i30hx2wyhg` FOREIGN KEY (`academic_year_id`) REFERENCES `sessions` (`id`);

--
-- Contraintes pour la table `students`
--
ALTER TABLE `students`
  ADD CONSTRAINT `FK2prmfs48j2beo9emg3ud3b5wv` FOREIGN KEY (`group_id`) REFERENCES `training_groups` (`id`),
  ADD CONSTRAINT `FKaxlph8dqkilnnhhxdvqthd18b` FOREIGN KEY (`user_id`) REFERENCES `app_users` (`id`);

--
-- Contraintes pour la table `student_groups`
--
ALTER TABLE `student_groups`
  ADD CONSTRAINT `FK2lrixbmu6gchpunl625qiqmc3` FOREIGN KEY (`student_id`) REFERENCES `students` (`id`),
  ADD CONSTRAINT `FKasej2l3e74m64b7diai0cqhin` FOREIGN KEY (`group_id`) REFERENCES `training_groups` (`id`);

--
-- Contraintes pour la table `trainers`
--
ALTER TABLE `trainers`
  ADD CONSTRAINT `FK1ai0s2usl63xrvbu3eiyfvahx` FOREIGN KEY (`user_id`) REFERENCES `app_users` (`id`),
  ADD CONSTRAINT `FKjj0xwpfdnfhmcu74ot9n89t7q` FOREIGN KEY (`specialty_id`) REFERENCES `specialties` (`id`);

--
-- Contraintes pour la table `training_groups`
--
ALTER TABLE `training_groups`
  ADD CONSTRAINT `FKdyctcur25feasdpvas5o5at2n` FOREIGN KEY (`specialty_id`) REFERENCES `specialties` (`id`),
  ADD CONSTRAINT `FKrxlcytwr6037qieu95ncwvkal` FOREIGN KEY (`academic_year_id`) REFERENCES `sessions` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
