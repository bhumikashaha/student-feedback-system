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
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `role` enum('PRINCIPAL','HOD','STUDENT') NOT NULL,
  `department_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`),
  KEY `fk_users_department` (`department_id`),
  CONSTRAINT `fk_users_department` FOREIGN KEY (`department_id`) REFERENCES `departments` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=47 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'principal','password123','Dr. Rajeshwar Kulkarni','principal@institute.edu','PRINCIPAL',NULL),(2,'hod_cse','password123','Prof. HOD CS','hod.cse@institute.edu','HOD',1),(3,'stu_cse1','password123','Ram Shinde','stu_cse1@institute.edu','STUDENT',1),(4,'stu_cse2','password123','Ravi Nangare','stu_cse2@institute.edu','STUDENT',1),(5,'stu_cse3','password123','Atharav Nalawade','stu_cse3@institute.edu','STUDENT',1),(6,'stu_cse4','password123','Amitabh Rokade','stu_cse4@institute.edu','STUDENT',1),(7,'stu_cse5','password123','Kartik Arya','stu_cse5@institute.edu','STUDENT',1),(8,'stu_cse6','password123','Vishal Satpute','stu_cse6@institute.edu','STUDENT',1),(9,'stu_cse7','password123','Vishwas Randhe','stu_cse7@institute.edu','STUDENT',1),(10,'stu_cse8','password123','Chaitra Patil','stu_cse8@institute.edu','STUDENT',1),(11,'stu_cse9','password123','Netra Chaudhari','stu_cse9@institute.edu','STUDENT',1),(12,'stu_cse10','password123','Radhika Motinge','stu_cse10@institute.edu','STUDENT',1),(13,'hod_entc','password123','Prof. HOD EC','hod.entc@institute.edu','HOD',2),(14,'stu_entc1','password123','EC Student 1','stu_entc1@institute.edu','STUDENT',2),(15,'stu_entc2','password123','EC Student 2','stu_entc2@institute.edu','STUDENT',2),(16,'stu_entc3','password123','EC Student 3','stu_entc3@institute.edu','STUDENT',2),(17,'stu_entc4','password123','EC Student 4','stu_entc4@institute.edu','STUDENT',2),(18,'stu_entc5','password123','EC Student 5','stu_entc5@institute.edu','STUDENT',2),(19,'stu_entc6','password123','EC Student 6','stu_entc6@institute.edu','STUDENT',2),(20,'stu_entc7','password123','EC Student 7','stu_entc7@institute.edu','STUDENT',2),(21,'stu_entc8','password123','EC Student 8','stu_entc8@institute.edu','STUDENT',2),(22,'stu_entc9','password123','EC Student 9','stu_entc9@institute.edu','STUDENT',2),(23,'stu_entc10','password123','EC Student 10','stu_entc10@institute.edu','STUDENT',2),(24,'hod_mech','password123','Prof. HOD ME','hod.mech@institute.edu','HOD',3),(25,'stu_mech1','password123','ME Student 1','stu_mech1@institute.edu','STUDENT',3),(26,'stu_mech2','password123','ME Student 2','stu_mech2@institute.edu','STUDENT',3),(27,'stu_mech3','password123','ME Student 3','stu_mech3@institute.edu','STUDENT',3),(28,'stu_mech4','password123','ME Student 4','stu_mech4@institute.edu','STUDENT',3),(29,'stu_mech5','password123','ME Student 5','stu_mech5@institute.edu','STUDENT',3),(30,'stu_mech6','password123','ME Student 6','stu_mech6@institute.edu','STUDENT',3),(31,'stu_mech7','password123','ME Student 7','stu_mech7@institute.edu','STUDENT',3),(32,'stu_mech8','password123','ME Student 8','stu_mech8@institute.edu','STUDENT',3),(33,'stu_mech9','password123','ME Student 9','stu_mech9@institute.edu','STUDENT',3),(34,'stu_mech10','password123','ME Student 10','stu_mech10@institute.edu','STUDENT',3),(36,'mca_hod','password123','Prof. A P Pawar','hod.mca57@gmail.com','HOD',4),(37,'mca_stu01','student123','Aarav Kulkarni','aarav.mca01@institute.edu','STUDENT',4),(38,'mca_stu02','<student123','Sneha Deshmukh','sneha.mca02@institute.edu','STUDENT',4),(43,'mca_stu03','student123','Aditya Kulkarni','aditya.mca01@institute.edu','STUDENT',4),(44,'mca_stu04','student123','Sumit Deshmukh','sumit.mca02@institute.edu','STUDENT',4),(45,'mca_stu05','student123','nuwan kale ','nuwan.mca01@institute.edu','STUDENT',4),(46,'mca_stu06','student123','rohan dirde','rohan.mca02@institute.edu','STUDENT',4);
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-10 22:22:09
