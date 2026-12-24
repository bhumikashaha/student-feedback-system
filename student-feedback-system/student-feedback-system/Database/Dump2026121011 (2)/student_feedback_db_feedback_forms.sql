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
-- Table structure for table `feedback_forms`
--

DROP TABLE IF EXISTS `feedback_forms`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `feedback_forms` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `allocation_id` bigint NOT NULL,
  `title` varchar(150) NOT NULL,
  `open_date` date NOT NULL,
  `close_date` date NOT NULL,
  `status` enum('DRAFT','PUBLISHED','CLOSED') NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_forms_allocation` (`allocation_id`),
  CONSTRAINT `fk_forms_allocation` FOREIGN KEY (`allocation_id`) REFERENCES `subject_allocations` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `feedback_forms`
--

LOCK TABLES `feedback_forms` WRITE;
/*!40000 ALTER TABLE `feedback_forms` DISABLE KEYS */;
INSERT INTO `feedback_forms` VALUES (1,1,'Mid-Sem Feedback: Data Structures & Algorithms (CS301)','2026-11-30','2026-12-20','PUBLISHED'),(2,2,'Mid-Sem Feedback: Operating Systems (CS302)','2026-11-30','2026-12-20','PUBLISHED'),(3,3,'Mid-Sem Feedback: Database Management Systems (CS303)','2026-11-30','2026-12-20','PUBLISHED'),(4,4,'Mid-Sem Feedback: Computer Networks (CS304)','2026-11-30','2026-12-20','PUBLISHED'),(5,5,'Mid-Sem Feedback: Software Engineering (CS305)','2026-11-30','2026-12-20','PUBLISHED'),(6,6,'Mid-Sem Feedback: Digital Signal Processing (EC301)','2026-11-30','2026-12-20','PUBLISHED'),(7,7,'Mid-Sem Feedback: Microcontrollers & Embedded Systems (EC302)','2026-11-30','2026-12-20','PUBLISHED'),(8,8,'Mid-Sem Feedback: Analog Communication (EC303)','2026-11-30','2026-12-20','PUBLISHED'),(9,9,'Mid-Sem Feedback: VLSI Design (EC304)','2026-11-30','2026-12-20','PUBLISHED'),(10,10,'Mid-Sem Feedback: Control Systems (EC305)','2026-11-30','2026-12-20','PUBLISHED'),(11,11,'Mid-Sem Feedback: Thermodynamics (ME301)','2026-11-30','2026-12-20','PUBLISHED'),(12,12,'Mid-Sem Feedback: Fluid Mechanics (ME302)','2026-11-30','2026-12-20','PUBLISHED'),(13,13,'Mid-Sem Feedback: Strength of Materials (ME303)','2026-11-30','2026-12-20','PUBLISHED'),(14,14,'Mid-Sem Feedback: Machine Design (ME304)','2026-11-30','2026-12-20','PUBLISHED'),(15,15,'Mid-Sem Feedback: Manufacturing Processes (ME305)','2026-11-30','2026-12-20','PUBLISHED'),(16,16,'Mid-Sem Feedback: C++','2026-12-16','2026-12-23','CLOSED'),(17,16,'Mid-Sem Feedback:C++','2026-12-05','2026-12-30','PUBLISHED'),(19,17,'End-sem-feedback form','2026-12-10','2026-12-12','PUBLISHED');
/*!40000 ALTER TABLE `feedback_forms` ENABLE KEYS */;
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
