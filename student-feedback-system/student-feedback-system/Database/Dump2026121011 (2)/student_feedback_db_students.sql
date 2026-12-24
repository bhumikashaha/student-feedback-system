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
-- Table structure for table `students`
--

DROP TABLE IF EXISTS `students`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `students` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `roll_no` varchar(30) NOT NULL,
  `semester` int NOT NULL,
  `section` varchar(10) NOT NULL,
  `department_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`),
  UNIQUE KEY `roll_no` (`roll_no`),
  KEY `fk_students_department` (`department_id`),
  CONSTRAINT `fk_students_department` FOREIGN KEY (`department_id`) REFERENCES `departments` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_students_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=37 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `students`
--

LOCK TABLES `students` WRITE;
/*!40000 ALTER TABLE `students` DISABLE KEYS */;
INSERT INTO `students` VALUES (1,3,'CS2026001',3,'A',1),(2,4,'CS2026002',3,'A',1),(3,5,'CS2026003',3,'A',1),(4,6,'CS2026004',3,'A',1),(5,7,'CS2026005',3,'A',1),(6,8,'CS2026006',5,'A',1),(7,9,'CS2026007',5,'A',1),(8,10,'CS2026008',5,'A',1),(9,11,'CS2026009',5,'A',1),(10,12,'CS2026010',5,'A',1),(11,14,'EC2026001',3,'A',2),(12,15,'EC2026002',3,'A',2),(13,16,'EC2026003',3,'A',2),(14,17,'EC2026004',3,'A',2),(15,18,'EC2026005',3,'A',2),(16,19,'EC2026006',5,'A',2),(17,20,'EC2026007',5,'A',2),(18,21,'EC2026008',5,'A',2),(19,22,'EC2026009',5,'A',2),(20,23,'EC2026010',5,'A',2),(21,25,'ME2026001',3,'A',3),(22,26,'ME2026002',3,'A',3),(23,27,'ME2026003',3,'A',3),(24,28,'ME2026004',3,'A',3),(25,29,'ME2026005',3,'A',3),(26,30,'ME2026006',5,'A',3),(27,31,'ME2026007',5,'A',3),(28,32,'ME2026008',5,'A',3),(29,33,'ME2026009',5,'A',3),(30,34,'ME2026010',5,'A',3),(31,37,'MC2026001',1,'A',4),(32,38,'MC2026002',1,'A',4),(33,43,'MC2026003',1,'A',4),(34,44,'MC2026004',1,'A',4),(35,45,'MC2026005',1,'A',4),(36,46,'MC2026006',1,'A',4);
/*!40000 ALTER TABLE `students` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-10 22:22:08
