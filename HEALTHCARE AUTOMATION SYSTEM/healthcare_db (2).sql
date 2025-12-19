-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:3306
-- Generation Time: Dec 17, 2025 at 09:42 AM
-- Server version: 9.1.0
-- PHP Version: 8.3.14

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `healthcare_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `allergy`
--

DROP TABLE IF EXISTS `allergy`;
CREATE TABLE IF NOT EXISTS `allergy` (
  `AllergyID` int NOT NULL AUTO_INCREMENT,
  `PatientID` int NOT NULL,
  `Allergen` varchar(100) NOT NULL,
  `Reaction` varchar(255) DEFAULT NULL,
  `Severity` enum('mild','moderate','severe') DEFAULT 'moderate',
  `NotedDate` date NOT NULL,
  PRIMARY KEY (`AllergyID`),
  KEY `idx_allergy_patient` (`PatientID`)
) ENGINE=MyISAM AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `allergy`
--

INSERT INTO `allergy` (`AllergyID`, `PatientID`, `Allergen`, `Reaction`, `Severity`, `NotedDate`) VALUES
(1, 1, 'Peanuts', 'Anaphylaxis', 'severe', '2020-01-01');

-- --------------------------------------------------------

--
-- Table structure for table `appointment`
--

DROP TABLE IF EXISTS `appointment`;
CREATE TABLE IF NOT EXISTS `appointment` (
  `AppointmentID` int NOT NULL AUTO_INCREMENT,
  `PatientID` int NOT NULL,
  `DoctorID` int NOT NULL,
  `OrderNumber` varchar(20) DEFAULT NULL,
  `Date` datetime NOT NULL,
  `Status` enum('scheduled','completed','cancelled','no-show') DEFAULT 'scheduled',
  `TotalAmount` decimal(10,2) DEFAULT '0.00',
  `PaymentMethod` enum('cash','card','insurance','online') DEFAULT NULL,
  `Notes` text,
  PRIMARY KEY (`AppointmentID`),
  UNIQUE KEY `OrderNumber` (`OrderNumber`),
  KEY `idx_appointment_patient` (`PatientID`),
  KEY `idx_appointment_doctor` (`DoctorID`)
) ENGINE=MyISAM AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `appointment`
--

INSERT INTO `appointment` (`AppointmentID`, `PatientID`, `DoctorID`, `OrderNumber`, `Date`, `Status`, `TotalAmount`, `PaymentMethod`, `Notes`) VALUES
(1, 1, 1, 'APPT001', '2025-11-15 10:00:00', 'scheduled', 100.00, 'cash', 'Routine checkup'),
(2, 1, 1, 'APPT1764181872142', '2025-11-26 09:00:00', 'scheduled', 100.00, NULL, 'one time in a month');

-- --------------------------------------------------------

--
-- Table structure for table `auditlog`
--

DROP TABLE IF EXISTS `auditlog`;
CREATE TABLE IF NOT EXISTS `auditlog` (
  `LogID` int NOT NULL AUTO_INCREMENT,
  `UserID` int NOT NULL,
  `ActionType` enum('create','update','delete','login','view') NOT NULL,
  `TableName` varchar(50) NOT NULL,
  `RecordID` int NOT NULL,
  `Details` text,
  `Timestamp` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`LogID`),
  KEY `idx_audit_user` (`UserID`)
) ENGINE=MyISAM AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `auditlog`
--

INSERT INTO `auditlog` (`LogID`, `UserID`, `ActionType`, `TableName`, `RecordID`, `Details`, `Timestamp`) VALUES
(1, 3, 'create', 'Appointment', 1, 'New appointment created', '2025-11-11 01:06:10'),
(2, 1, 'create', 'appointment', -1, 'Added new appointment', '2025-11-26 20:31:12'),
(3, 2, 'update', 'appointment', 2, 'Updated appointment ID: 2', '2025-11-26 20:46:40'),
(4, 2, 'create', 'appointment', -1, 'Added new appointment', '2025-11-26 20:47:04'),
(5, 2, 'delete', 'appointment', -1, 'Deleted appointment ID: 3', '2025-11-26 20:47:40');

-- --------------------------------------------------------

--
-- Table structure for table `billing`
--

DROP TABLE IF EXISTS `billing`;
CREATE TABLE IF NOT EXISTS `billing` (
  `BillingID` int NOT NULL AUTO_INCREMENT,
  `AppointmentID` int NOT NULL,
  `PatientID` int NOT NULL,
  `Amount` decimal(10,2) NOT NULL,
  `PaidAmount` decimal(10,2) DEFAULT '0.00',
  `Status` enum('pending','paid','overdue') DEFAULT 'pending',
  `BillingDate` date NOT NULL,
  `CreatedAt` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`BillingID`),
  KEY `AppointmentID` (`AppointmentID`),
  KEY `idx_billing_patient` (`PatientID`)
) ENGINE=MyISAM AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `billing`
--

INSERT INTO `billing` (`BillingID`, `AppointmentID`, `PatientID`, `Amount`, `PaidAmount`, `Status`, `BillingDate`, `CreatedAt`) VALUES
(1, 1, 1, 100.00, 100.00, 'paid', '2025-11-15', '2025-11-11 01:06:10'),
(2, 2, 1, 100.00, 20.00, 'pending', '2025-11-26', '2025-11-26 20:31:12');

-- --------------------------------------------------------

--
-- Table structure for table `doctor`
--

DROP TABLE IF EXISTS `doctor`;
CREATE TABLE IF NOT EXISTS `doctor` (
  `DoctorID` int NOT NULL AUTO_INCREMENT,
  `UserID` int NOT NULL,
  `Name` varchar(100) NOT NULL,
  `Identifier` varchar(50) NOT NULL,
  `Status` enum('active','inactive','suspended') DEFAULT 'active',
  `Location` varchar(100) DEFAULT NULL,
  `Contact` varchar(50) DEFAULT NULL,
  `Specialty` varchar(50) DEFAULT NULL,
  `AssignedSince` date NOT NULL,
  PRIMARY KEY (`DoctorID`),
  UNIQUE KEY `Identifier` (`Identifier`),
  KEY `UserID` (`UserID`)
) ENGINE=MyISAM AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `doctor`
--

INSERT INTO `doctor` (`DoctorID`, `UserID`, `Name`, `Identifier`, `Status`, `Location`, `Contact`, `Specialty`, `AssignedSince`) VALUES
(1, 2, 'Dr. Jane Smith', 'DOC123', 'active', 'Clinic c', '987-654-3210', 'General Medicine', '2020-01-01');

-- --------------------------------------------------------

--
-- Table structure for table `doctorschedule`
--

DROP TABLE IF EXISTS `doctorschedule`;
CREATE TABLE IF NOT EXISTS `doctorschedule` (
  `ScheduleID` int NOT NULL AUTO_INCREMENT,
  `DoctorID` int NOT NULL,
  `DayOfWeek` enum('Monday','Tuesday','Wednesday','Thursday','Friday','Saturday','Sunday') NOT NULL,
  `StartTime` time NOT NULL,
  `EndTime` time NOT NULL,
  `IsAvailable` tinyint(1) DEFAULT '1',
  PRIMARY KEY (`ScheduleID`),
  UNIQUE KEY `DoctorID` (`DoctorID`,`DayOfWeek`,`StartTime`),
  KEY `idx_schedule_doctor` (`DoctorID`)
) ENGINE=MyISAM AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `doctorschedule`
--

INSERT INTO `doctorschedule` (`ScheduleID`, `DoctorID`, `DayOfWeek`, `StartTime`, `EndTime`, `IsAvailable`) VALUES
(2, 1, 'Saturday', '09:00:00', '17:00:00', 1);

-- --------------------------------------------------------

--
-- Table structure for table `insurance`
--

DROP TABLE IF EXISTS `insurance`;
CREATE TABLE IF NOT EXISTS `insurance` (
  `InsuranceID` int NOT NULL AUTO_INCREMENT,
  `PatientID` int NOT NULL,
  `ProviderName` varchar(100) NOT NULL,
  `PolicyNumber` varchar(50) NOT NULL,
  `CoverageStartDate` date NOT NULL,
  `CoverageEndDate` date DEFAULT NULL,
  `Deductible` decimal(10,2) DEFAULT '0.00',
  `Notes` text,
  PRIMARY KEY (`InsuranceID`),
  UNIQUE KEY `PolicyNumber` (`PolicyNumber`),
  KEY `idx_insurance_patient` (`PatientID`)
) ENGINE=MyISAM AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `insurance`
--

INSERT INTO `insurance` (`InsuranceID`, `PatientID`, `ProviderName`, `PolicyNumber`, `CoverageStartDate`, `CoverageEndDate`, `Deductible`, `Notes`) VALUES
(1, 1, 'HealthInsure', 'POL123', '2025-01-01', '2025-12-31', 500.00, 'Basic coverage');

-- --------------------------------------------------------

--
-- Table structure for table `labresult`
--

DROP TABLE IF EXISTS `labresult`;
CREATE TABLE IF NOT EXISTS `labresult` (
  `LabResultID` int NOT NULL AUTO_INCREMENT,
  `AppointmentID` int DEFAULT NULL,
  `MedicalRecordID` int NOT NULL,
  `TestName` varchar(100) NOT NULL,
  `Result` text,
  `ReferenceRange` varchar(100) DEFAULT NULL,
  `AbnormalFlag` tinyint(1) DEFAULT '0',
  `PerformedDate` date NOT NULL,
  PRIMARY KEY (`LabResultID`),
  KEY `AppointmentID` (`AppointmentID`),
  KEY `idx_lab_medicalrecord` (`MedicalRecordID`)
) ENGINE=MyISAM AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `labresult`
--

INSERT INTO `labresult` (`LabResultID`, `AppointmentID`, `MedicalRecordID`, `TestName`, `Result`, `ReferenceRange`, `AbnormalFlag`, `PerformedDate`) VALUES
(1, 1, 1, 'Blood Test', 'Normal', 'Normal range', 0, '2025-11-15');

-- --------------------------------------------------------

--
-- Table structure for table `medicalrecord`
--

DROP TABLE IF EXISTS `medicalrecord`;
CREATE TABLE IF NOT EXISTS `medicalrecord` (
  `MedicalRecordID` int NOT NULL AUTO_INCREMENT,
  `PatientID` int NOT NULL,
  `AppointmentID` int DEFAULT NULL,
  `Diagnosis` varchar(255) NOT NULL,
  `Symptoms` text,
  `TreatmentNotes` text,
  `CreatedAt` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`MedicalRecordID`),
  KEY `AppointmentID` (`AppointmentID`),
  KEY `idx_medicalrecord_patient` (`PatientID`)
) ENGINE=MyISAM AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `medicalrecord`
--

INSERT INTO `medicalrecord` (`MedicalRecordID`, `PatientID`, `AppointmentID`, `Diagnosis`, `Symptoms`, `TreatmentNotes`, `CreatedAt`) VALUES
(1, 1, 1, 'Mild headache', 'Pain in temples', 'Rest and medication', '2025-11-11 01:06:10');

-- --------------------------------------------------------

--
-- Table structure for table `medication`
--

DROP TABLE IF EXISTS `medication`;
CREATE TABLE IF NOT EXISTS `medication` (
  `MedicationID` int NOT NULL AUTO_INCREMENT,
  `Name` varchar(100) NOT NULL,
  `GenericName` varchar(100) DEFAULT NULL,
  `Strength` varchar(50) DEFAULT NULL,
  `Form` enum('tablet','capsule','liquid','injection','other') DEFAULT 'tablet',
  `Description` text,
  PRIMARY KEY (`MedicationID`),
  UNIQUE KEY `Name` (`Name`)
) ENGINE=MyISAM AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `medication`
--

INSERT INTO `medication` (`MedicationID`, `Name`, `GenericName`, `Strength`, `Form`, `Description`) VALUES
(1, 'Aspirin', 'Acetylsalicylic Acid', '500mg', 'tablet', 'Pain reliever'),
(2, 'Amoxicillin', 'Amoxicillin', '250mg', 'capsule', 'Antibiotic');

-- --------------------------------------------------------

--
-- Table structure for table `patient`
--

DROP TABLE IF EXISTS `patient`;
CREATE TABLE IF NOT EXISTS `patient` (
  `PatientID` int NOT NULL AUTO_INCREMENT,
  `UserID` int NOT NULL,
  `FullName` varchar(100) NOT NULL,
  `DateOfBirth` date DEFAULT NULL,
  `Phone` varchar(20) DEFAULT NULL,
  `Address` varchar(255) DEFAULT NULL,
  `CreatedAt` datetime DEFAULT CURRENT_TIMESTAMP,
  `LastLogin` datetime DEFAULT NULL,
  PRIMARY KEY (`PatientID`),
  KEY `UserID` (`UserID`)
) ENGINE=MyISAM AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `patient`
--

INSERT INTO `patient` (`PatientID`, `UserID`, `FullName`, `DateOfBirth`, `Phone`, `Address`, `CreatedAt`, `LastLogin`) VALUES
(1, 1, 'John Doe', '1990-01-01', '123-456-7890', '123 Main St, Anytown', '2025-11-11 01:06:10', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `payment`
--

DROP TABLE IF EXISTS `payment`;
CREATE TABLE IF NOT EXISTS `payment` (
  `PaymentID` int NOT NULL AUTO_INCREMENT,
  `BillingID` int NOT NULL,
  `Amount` decimal(10,2) NOT NULL,
  `PaymentDate` datetime DEFAULT CURRENT_TIMESTAMP,
  `Method` enum('cash','card','insurance','online','check') NOT NULL,
  `TransactionID` varchar(50) DEFAULT NULL,
  `Status` enum('successful','failed','pending') DEFAULT 'successful',
  PRIMARY KEY (`PaymentID`),
  UNIQUE KEY `TransactionID` (`TransactionID`),
  KEY `idx_payment_billing` (`BillingID`)
) ENGINE=MyISAM AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `payment`
--

INSERT INTO `payment` (`PaymentID`, `BillingID`, `Amount`, `PaymentDate`, `Method`, `TransactionID`, `Status`) VALUES
(1, 1, 50.00, '2025-11-11 01:06:10', 'card', 'TXN001', 'successful'),
(2, 2, 20.00, '2025-12-15 17:14:53', 'cash', '123456789', 'successful');

-- --------------------------------------------------------

--
-- Table structure for table `prescription`
--

DROP TABLE IF EXISTS `prescription`;
CREATE TABLE IF NOT EXISTS `prescription` (
  `PrescriptionID` int NOT NULL AUTO_INCREMENT,
  `MedicationID` int DEFAULT NULL,
  `AppointmentID` int NOT NULL,
  `Dosage` varchar(50) NOT NULL,
  `Instructions` text,
  `Refills` int DEFAULT '0',
  `CreatedAt` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`PrescriptionID`),
  KEY `MedicationID` (`MedicationID`),
  KEY `idx_prescription_appointment` (`AppointmentID`)
) ENGINE=MyISAM AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `prescription`
--

INSERT INTO `prescription` (`PrescriptionID`, `MedicationID`, `AppointmentID`, `Dosage`, `Instructions`, `Refills`, `CreatedAt`) VALUES
(1, 1, 1, '1 tablet daily', 'Take with water', 2, '2025-11-11 01:06:10');

-- --------------------------------------------------------

--
-- Table structure for table `prescriptionmedicalrecord`
--

DROP TABLE IF EXISTS `prescriptionmedicalrecord`;
CREATE TABLE IF NOT EXISTS `prescriptionmedicalrecord` (
  `PrescriptionID` int NOT NULL,
  `MedicalRecordID` int NOT NULL,
  PRIMARY KEY (`PrescriptionID`,`MedicalRecordID`),
  KEY `MedicalRecordID` (`MedicalRecordID`)
) ENGINE=MyISAM DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `prescriptionmedicalrecord`
--

INSERT INTO `prescriptionmedicalrecord` (`PrescriptionID`, `MedicalRecordID`) VALUES
(1, 1);

-- --------------------------------------------------------

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
CREATE TABLE IF NOT EXISTS `user` (
  `UserID` int NOT NULL AUTO_INCREMENT,
  `Username` varchar(50) NOT NULL,
  `PasswordHash` varchar(255) NOT NULL,
  `Email` varchar(100) NOT NULL,
  `Role` enum('patient','doctor','admin','staff') NOT NULL,
  `CreatedAt` datetime DEFAULT CURRENT_TIMESTAMP,
  `LastLogin` datetime DEFAULT NULL,
  PRIMARY KEY (`UserID`),
  UNIQUE KEY `Username` (`Username`),
  UNIQUE KEY `Email` (`Email`)
) ENGINE=MyISAM AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `user`
--

INSERT INTO `user` (`UserID`, `Username`, `PasswordHash`, `Email`, `Role`, `CreatedAt`, `LastLogin`) VALUES
(1, 'p', '123456', 'patient1@example.com', 'patient', '2025-11-11 01:06:10', NULL),
(2, 'd', '123456', 'doctor1@example.com', 'doctor', '2025-11-11 01:06:10', NULL),
(3, 'a', '123456', 'admin@example.com', 'admin', '2025-11-11 01:06:10', NULL),
(4, 'rukundo', '123456', 'q@g.com', 'staff', '2025-11-26 13:45:14', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `vitalsign`
--

DROP TABLE IF EXISTS `vitalsign`;
CREATE TABLE IF NOT EXISTS `vitalsign` (
  `VitalSignID` int NOT NULL AUTO_INCREMENT,
  `AppointmentID` int DEFAULT NULL,
  `MedicalRecordID` int DEFAULT NULL,
  `PatientID` int NOT NULL,
  `BloodPressure` varchar(20) DEFAULT NULL,
  `HeartRate` int DEFAULT NULL,
  `Temperature` decimal(5,2) DEFAULT NULL,
  `Weight` decimal(5,2) DEFAULT NULL,
  `Height` decimal(5,2) DEFAULT NULL,
  `RecordedAt` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`VitalSignID`),
  KEY `AppointmentID` (`AppointmentID`),
  KEY `MedicalRecordID` (`MedicalRecordID`),
  KEY `idx_vitals_patient` (`PatientID`)
) ENGINE=MyISAM AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `vitalsign`
--

INSERT INTO `vitalsign` (`VitalSignID`, `AppointmentID`, `MedicalRecordID`, `PatientID`, `BloodPressure`, `HeartRate`, `Temperature`, `Weight`, `Height`, `RecordedAt`) VALUES
(1, 1, 1, 1, '120/80', 72, 36.60, 70.50, 175.00, '2025-11-11 01:06:10');
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
