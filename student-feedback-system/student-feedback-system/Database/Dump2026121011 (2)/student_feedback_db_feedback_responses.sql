-- MySQL dump 10.13  Distrib 8.0.38, for Win64 (x86_64)
--
-- Host: localhost    Database: student_feedback_db
-- ------------------------------------------------------
-- Server version	8.0.38

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `feedback_responses`
--

DROP TABLE IF EXISTS `feedback_responses`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `feedback_responses` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `form_id` bigint NOT NULL,
  `student_id` bigint NOT NULL,
  `comment` text,
  `submitted_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_form_student` (`form_id`,`student_id`),
  KEY `fk_resp_student` (`student_id`),
  CONSTRAINT `fk_resp_form` FOREIGN KEY (`form_id`) REFERENCES `feedback_forms` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_resp_student` FOREIGN KEY (`student_id`) REFERENCES `students` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=48 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `feedback_responses`
--

LOCK TABLES `feedback_responses` WRITE;
/*!40000 ALTER TABLE `feedback_responses` DISABLE KEYS */;
INSERT INTO `feedback_responses` VALUES (1,1,1,'Clear explanations and well-paced sessions for CS301.','2026-12-04 13:16:22'),(2,1,2,'Clear explanations and well-paced sessions for CS301.','2026-12-04 13:16:22'),(3,1,3,'Clear explanations and well-paced sessions for CS301.','2026-12-04 13:16:22'),(4,2,1,'Clear explanations and well-paced sessions for CS302.','2026-12-04 13:16:22'),(5,2,2,'Clear explanations and well-paced sessions for CS302.','2026-12-04 13:16:22'),(6,2,3,'Clear explanations and well-paced sessions for CS302.','2026-12-04 13:16:22'),(7,3,1,'Clear explanations and well-paced sessions for CS303.','2026-12-04 13:16:22'),(8,3,2,'Clear explanations and well-paced sessions for CS303.','2026-12-04 13:16:22'),(9,3,3,'Clear explanations and well-paced sessions for CS303.','2026-12-04 13:16:22'),(10,4,6,'Clear explanations and well-paced sessions for CS304.','2026-12-04 13:16:22'),(11,4,7,'Clear explanations and well-paced sessions for CS304.','2026-12-04 13:16:22'),(12,4,8,'Clear explanations and well-paced sessions for CS304.','2026-12-04 13:16:22'),(13,5,6,'Clear explanations and well-paced sessions for CS305.','2026-12-04 13:16:22'),(14,5,7,'Clear explanations and well-paced sessions for CS305.','2026-12-04 13:16:22'),(15,5,8,'Clear explanations and well-paced sessions for CS305.','2026-12-04 13:16:22'),(16,6,11,'Clear explanations and well-paced sessions for EC301.','2026-12-04 13:16:24'),(17,6,12,'Clear explanations and well-paced sessions for EC301.','2026-12-04 13:16:24'),(18,6,13,'Clear explanations and well-paced sessions for EC301.','2026-12-04 13:16:24'),(19,7,11,'Clear explanations and well-paced sessions for EC302.','2026-12-04 13:16:24'),(20,7,12,'Clear explanations and well-paced sessions for EC302.','2026-12-04 13:16:24'),(21,7,13,'Clear explanations and well-paced sessions for EC302.','2026-12-04 13:16:24'),(22,8,11,'Clear explanations and well-paced sessions for EC303.','2026-12-04 13:16:24'),(23,8,12,'Clear explanations and well-paced sessions for EC303.','2026-12-04 13:16:24'),(24,8,13,'Clear explanations and well-paced sessions for EC303.','2026-12-04 13:16:24'),(25,9,16,'Clear explanations and well-paced sessions for EC304.','2026-12-04 13:16:24'),(26,9,17,'Clear explanations and well-paced sessions for EC304.','2026-12-04 13:16:24'),(27,9,18,'Clear explanations and well-paced sessions for EC304.','2026-12-04 13:16:24'),(28,10,16,'Clear explanations and well-paced sessions for EC305.','2026-12-04 13:16:24'),(29,10,17,'Clear explanations and well-paced sessions for EC305.','2026-12-04 13:16:24'),(30,10,18,'Clear explanations and well-paced sessions for EC305.','2026-12-04 13:16:24'),(31,11,21,'Clear explanations and well-paced sessions for ME301.','2026-12-04 13:16:25'),(32,11,22,'Clear explanations and well-paced sessions for ME301.','2026-12-04 13:16:25'),(33,11,23,'Clear explanations and well-paced sessions for ME301.','2026-12-04 13:16:25'),(34,12,21,'Clear explanations and well-paced sessions for ME302.','2026-12-04 13:16:25'),(35,12,22,'Clear explanations and well-paced sessions for ME302.','2026-12-04 13:16:25'),(36,12,23,'Clear explanations and well-paced sessions for ME302.','2026-12-04 13:16:26'),(37,13,21,'Clear explanations and well-paced sessions for ME303.','2026-12-04 13:16:26'),(38,13,22,'Clear explanations and well-paced sessions for ME303.','2026-12-04 13:16:26'),(39,13,23,'Clear explanations and well-paced sessions for ME303.','2026-12-04 13:16:26'),(40,14,26,'Clear explanations and well-paced sessions for ME304.','2026-12-04 13:16:26'),(41,14,27,'Clear explanations and well-paced sessions for ME304.','2026-12-04 13:16:26'),(42,14,28,'Clear explanations and well-paced sessions for ME304.','2026-12-04 13:16:26'),(43,15,26,'Clear explanations and well-paced sessions for ME305.','2026-12-04 13:16:26'),(44,15,27,'Clear explanations and well-paced sessions for ME305.','2026-12-04 13:16:26'),(45,15,28,'Clear explanations and well-paced sessions for ME305.','2026-12-04 13:16:26'),(46,17,1,'Nothing','2026-12-05 13:46:16');
/*!40000 ALTER TABLE `feedback_responses` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-10 22:22:07
