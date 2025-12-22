-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:3306
-- Generation Time: Dec 22, 2025 at 06:05 AM
-- Server version: 8.3.0
-- PHP Version: 8.2.18

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `sentinel`
--

-- --------------------------------------------------------

--
-- Table structure for table `alerts`
--

DROP TABLE IF EXISTS `alerts`;
CREATE TABLE IF NOT EXISTS `alerts` (
  `alert_id` int NOT NULL AUTO_INCREMENT,
  `device_id` int NOT NULL,
  `sensor_type` varchar(50) DEFAULT NULL,
  `message` text,
  `severity` enum('info','warning','critical') DEFAULT 'info',
  `trigger_value` float DEFAULT NULL,
  `timestamp` datetime DEFAULT CURRENT_TIMESTAMP,
  `is_resolved` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`alert_id`),
  KEY `device_id` (`device_id`)
) ENGINE=MyISAM AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `alerts`
--

INSERT INTO `alerts` (`alert_id`, `device_id`, `sensor_type`, `message`, `severity`, `trigger_value`, `timestamp`, `is_resolved`) VALUES
(3, 8, 'pHSensor', 'Safe and healthy aquatic environment', 'info', 6.8, '2025-11-05 12:13:07', 0),
(4, 7, 'AirQualitySensor', 'Acceptable, but some pollutants slightly elevated.', 'warning', 65, '2025-11-05 12:16:35', 0),
(5, 6, 'AnemometerWindSpeed', 'Indicates calm and healthy air movement. \"10-22km/h\"', 'info', 12, '2025-11-05 12:30:20', 0),
(6, 5, 'AirPressureSensor', 'Rwanda air pressure is usually in range of 865–875 hPa.', 'info', 870, '2025-11-05 12:35:13', 0),
(7, 4, 'TemperatureSensor', 'Temperature is around 18-30 celsius degrees', 'info', 26, '2025-11-05 12:40:29', 0),
(8, 2, 'HumiditySensor', 'Ideal range, 40% – 60% relative humidity (RH)', 'info', 57, '2025-11-05 12:43:31', 0),
(9, 9, 'DissolvedOxygenSensor', 'In Rwanda, general range of DO in surface water is 5-8 mg/L.', 'info', 6.3, '2025-11-05 12:48:43', 0);

-- --------------------------------------------------------

--
-- Table structure for table `devices`
--

DROP TABLE IF EXISTS `devices`;
CREATE TABLE IF NOT EXISTS `devices` (
  `device_id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `type` varchar(50) NOT NULL,
  `status` enum('online','offline','error') DEFAULT 'offline',
  `created_by` int DEFAULT NULL,
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`device_id`),
  KEY `created_by` (`created_by`)
) ENGINE=MyISAM AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `devices`
--

INSERT INTO `devices` (`device_id`, `name`, `type`, `status`, `created_by`, `created_at`, `updated_at`) VALUES
(5, 'BME280', 'AirPressure', 'online', 1, '2025-11-04 13:13:52', '2025-11-04 13:13:52'),
(2, 'BME280', 'Humidity', 'online', 1, '2025-11-02 15:51:11', '2025-11-04 13:12:39'),
(4, 'BMP180', 'Temperature', 'online', 1, '2025-11-04 13:13:21', '2025-11-04 13:56:44'),
(6, 'Anemometer140', 'Anemometer', 'online', 1, '2025-11-04 13:17:09', '2025-11-04 14:06:42'),
(7, 'CCS811', 'AirQualitySensor', 'online', 1, '2025-11-04 13:21:54', '2025-11-04 14:10:01'),
(8, 'pH21', 'pHSensor', 'online', 1, '2025-11-04 13:31:42', '2025-11-04 13:31:42'),
(9, 'DO33', 'DissolvedOxygenSensor', 'online', 1, '2025-11-04 13:32:33', '2025-11-04 13:32:33');

-- --------------------------------------------------------

--
-- Table structure for table `sensorreadings`
--

DROP TABLE IF EXISTS `sensorreadings`;
CREATE TABLE IF NOT EXISTS `sensorreadings` (
  `reading_id` bigint NOT NULL AUTO_INCREMENT,
  `device_id` int NOT NULL,
  `sensor_type` varchar(50) NOT NULL,
  `value` float NOT NULL,
  `unit` varchar(20) DEFAULT NULL,
  `timestamp` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`reading_id`),
  KEY `device_id` (`device_id`)
) ENGINE=MyISAM AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `sensorreadings`
--

INSERT INTO `sensorreadings` (`reading_id`, `device_id`, `sensor_type`, `value`, `unit`, `timestamp`) VALUES
(3, 2, 'HumiditySensor', 58, '%RH', '2025-11-04 13:54:02'),
(4, 4, 'TemperatureSensor', 26, 'celsius degree', '2025-11-05 12:40:20'),
(5, 5, 'AirPressureSensor', 870, 'hPa', '2025-11-04 14:05:50'),
(6, 6, 'AnemometerWindSpeed', 12, 'km/h', '2025-11-04 14:09:19'),
(7, 7, 'AirQualitySensor', 65, 'AQI', '2025-11-04 14:15:57'),
(8, 8, 'pHSensor', 6.8, '-', '2025-11-04 14:20:37'),
(9, 9, 'DissolvedOxygenSensor', 6.3, 'mg/L', '2025-11-05 12:48:59');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
CREATE TABLE IF NOT EXISTS `users` (
  `user_id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `email` varchar(150) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('admin','viewer') DEFAULT 'viewer',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=MyISAM AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`user_id`, `name`, `email`, `password`, `role`, `created_at`, `updated_at`) VALUES
(1, 'System Admin', 'admin@sentinel.io', '$2b$12$Zx9GZ7KFp1gH7Bvh0TjF7uwvG5vHV5HuO7dzQZf9vYvLkZFxLQoUO', 'admin', '2025-10-29 11:30:38', '2025-10-29 11:30:38'),
(2, 'Safaris real estate', 'safarisestate123@gmail.com', 'safaris321', 'viewer', '2025-10-29 21:20:22', '2025-12-18 00:02:21'),
(3, 'Akimana Constructions ltd', 'akimanacons@gmail.com', '', 'viewer', '2025-10-29 21:27:13', '2025-10-29 21:31:01'),
(4, 'Didier cons ltd.', 'didiercons23@gmail.com', '', 'viewer', '2025-10-29 21:28:09', '2025-10-29 21:31:38'),
(5, 'Gikondo Apartment', 'gikondoapartment@gmail.com', 'gikondo123', 'viewer', '2025-10-29 21:32:43', '2025-10-29 21:32:43'),
(6, 'Nyarugenge Village ltd', 'nyarugengevillage@gmail.com', 'nyarugenge123', 'viewer', '2025-10-29 21:33:48', '2025-10-29 21:33:48');
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
