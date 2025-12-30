-- --------------------------------------------------------
-- Host:                         127.0.0.1
-- Server version:               8.0.35 - MySQL Community Server - GPL
-- Server OS:                    Win64
-- HeidiSQL Version:             12.6.0.6765
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;


-- Dumping database structure for catelier
CREATE DATABASE IF NOT EXISTS `catelier` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `catelier`;

-- Dumping structure for table catelier.address
CREATE TABLE IF NOT EXISTS `address` (
  `id` int NOT NULL AUTO_INCREMENT,
  `line_1` text NOT NULL,
  `line_2` text,
  `postal_code` varchar(10) NOT NULL,
  `city_id` int NOT NULL,
  `user_id` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `city_id` (`city_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `address_ibfk_1` FOREIGN KEY (`city_id`) REFERENCES `city` (`id`),
  CONSTRAINT `address_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table catelier.address: ~15 rows (approximately)
INSERT INTO `address` (`id`, `line_1`, `line_2`, `postal_code`, `city_id`, `user_id`) VALUES
	(1, '181/1 Abc', 'Pqr', '11630', 1, 21),
	(2, '181/1 Abc', 'Pqr', '11630', 1, 21),
	(3, 'test 1', 'test 2', '11256', 1, 23),
	(4, 'test 1', 'test 2', '11256', 1, 23),
	(5, 'test 1', 'test 2', '11256', 1, 23),
	(6, 'test 2', 'test 3', '11254', 2, 23),
	(10, '181/1 Abc', '181/1 Abc', '11630', 2, 22),
	(11, '181/1 Abc', 'Pqr', '11630', 1, 21),
	(12, 'Pattiwila', 'Gonawala', '11111', 3, 21),
	(13, 'Pattiwila', 'Gonawala', '11111', 3, 21),
	(14, '181/1 ', '181/1 ', '11633', 3, 22),
	(15, '181/1 Abc', '181/1 Abc', '11630', 1, 24),
	(16, '181/1 Abc', '181/1 Abc', '11630', 1, 24),
	(17, '210 renald street', 'colombo', '10350', 1, 27),
	(18, '210 Roald dahl street', 'colombo', '10350', 1, 27),
	(19, 'jafons place', 'colombo', '10350', 1, 28),
	(20, 'jafons place', 'colombo', '10350', 1, 28);

-- Dumping structure for table catelier.brands
CREATE TABLE IF NOT EXISTS `brands` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table catelier.brands: ~2 rows (approximately)
INSERT INTO `brands` (`id`, `name`) VALUES
	(1, 'Whiskers'),
	(2, 'updatenamenew');

-- Dumping structure for table catelier.cart
CREATE TABLE IF NOT EXISTS `cart` (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `product_id` int NOT NULL,
  `qty` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `cart_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `cart_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=193 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table catelier.cart: ~12 rows (approximately)
INSERT INTO `cart` (`id`, `user_id`, `product_id`, `qty`) VALUES
	(151, 25, 45, 1),
	(152, 25, 11, 2),
	(153, 25, 36, 1),
	(154, 25, 37, 2),
	(155, 25, 38, 3),
	(156, 25, 46, 3),
	(157, 25, 11, 3),
	(159, 26, 32, 2),
	(160, 21, 42, 2),
	(161, 21, 40, 2),
	(190, 28, 34, 2),
	(192, 27, 40, 2);

-- Dumping structure for table catelier.category
CREATE TABLE IF NOT EXISTS `category` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table catelier.category: ~4 rows (approximately)
INSERT INTO `category` (`id`, `name`) VALUES
	(1, 'Food'),
	(2, 'Toys'),
	(3, 'Litter'),
	(4, 'Grooming');

-- Dumping structure for table catelier.city
CREATE TABLE IF NOT EXISTS `city` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table catelier.city: ~3 rows (approximately)
INSERT INTO `city` (`id`, `name`) VALUES
	(1, 'Colombo'),
	(2, 'Kandy'),
	(3, 'Galle');

-- Dumping structure for table catelier.delivery_type
CREATE TABLE IF NOT EXISTS `delivery_type` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  `price` double NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table catelier.delivery_type: ~2 rows (approximately)
INSERT INTO `delivery_type` (`id`, `name`, `price`) VALUES
	(1, 'Standard', 250),
	(2, 'Express', 500);

-- Dumping structure for table catelier.orders
CREATE TABLE IF NOT EXISTS `orders` (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `address_id` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `order_status_id` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `order_ibfk_1` (`user_id`),
  KEY `order_ibfk_2` (`address_id`),
  KEY `order_status_fk` (`order_status_id`),
  CONSTRAINT `order_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `order_ibfk_2` FOREIGN KEY (`address_id`) REFERENCES `address` (`id`),
  CONSTRAINT `order_status_fk` FOREIGN KEY (`order_status_id`) REFERENCES `order_status` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table catelier.orders: ~12 rows (approximately)
INSERT INTO `orders` (`id`, `user_id`, `address_id`, `created_at`, `order_status_id`) VALUES
	(2, 21, 1, '2025-07-04 15:27:05', 3),
	(3, 21, 1, '2025-05-04 16:35:12', 3),
	(4, 21, 1, '2025-08-04 17:06:18', 3),
	(5, 21, 1, '2025-08-04 18:52:09', 2),
	(6, 23, 3, '2025-08-04 19:47:51', 2),
	(7, 21, 12, '2025-08-04 20:58:39', 1),
	(8, 21, 1, '2025-08-05 18:53:50', 1),
	(14, 21, 1, '2025-08-06 14:01:39', 1),
	(15, 27, 17, '2025-08-07 07:16:44', 1),
	(19, 27, 17, '2025-08-07 07:23:44', 1),
	(20, 28, 20, '2025-08-10 14:31:44', 1),
	(21, 27, 18, '2025-08-10 19:43:23', 1);

-- Dumping structure for table catelier.order_item
CREATE TABLE IF NOT EXISTS `order_item` (
  `id` int NOT NULL AUTO_INCREMENT,
  `orders_id` int NOT NULL,
  `product_id` int NOT NULL,
  `qty` int NOT NULL,
  `delivery_type_id` int NOT NULL,
  `rating` int DEFAULT NULL,
  `review` text,
  PRIMARY KEY (`id`),
  KEY `product_id` (`product_id`),
  KEY `delivery_type_id` (`delivery_type_id`),
  KEY `order_id` (`orders_id`) USING BTREE,
  CONSTRAINT `order_item_ibfk_1` FOREIGN KEY (`orders_id`) REFERENCES `orders` (`id`),
  CONSTRAINT `order_item_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`),
  CONSTRAINT `order_item_ibfk_4` FOREIGN KEY (`delivery_type_id`) REFERENCES `delivery_type` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=40 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table catelier.order_item: ~23 rows (approximately)
INSERT INTO `order_item` (`id`, `orders_id`, `product_id`, `qty`, `delivery_type_id`, `rating`, `review`) VALUES
	(1, 2, 35, 2, 1, 0, NULL),
	(2, 2, 42, 4, 1, 0, NULL),
	(3, 3, 34, 1, 1, 0, NULL),
	(4, 3, 43, 1, 1, 0, NULL),
	(5, 4, 39, 3, 1, 0, NULL),
	(6, 5, 34, 5, 2, 0, NULL),
	(7, 5, 44, 2, 2, 0, NULL),
	(8, 6, 38, 7, 1, 0, NULL),
	(9, 6, 44, 11, 1, 0, NULL),
	(10, 6, 41, 4, 1, 0, NULL),
	(11, 7, 39, 3, 1, 0, NULL),
	(12, 8, 34, 4, 1, 0, NULL),
	(13, 8, 40, 3, 1, 0, NULL),
	(23, 14, 32, 49, 1, 0, NULL),
	(24, 14, 42, 19, 1, 0, NULL),
	(25, 14, 11, 6, 1, 0, NULL),
	(26, 14, 39, 3, 1, 0, NULL),
	(27, 14, 43, 5, 1, 0, NULL),
	(28, 15, 46, 2, 1, 0, NULL),
	(29, 15, 40, 1, 1, 0, NULL),
	(36, 19, 44, 2, 1, 0, NULL),
	(37, 20, 40, 1, 1, 0, NULL),
	(38, 21, 37, 1, 1, 0, NULL),
	(39, 21, 42, 5, 1, 0, NULL);

-- Dumping structure for table catelier.order_status
CREATE TABLE IF NOT EXISTS `order_status` (
  `id` int NOT NULL AUTO_INCREMENT,
  `value` varchar(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table catelier.order_status: ~3 rows (approximately)
INSERT INTO `order_status` (`id`, `value`) VALUES
	(1, 'Pending'),
	(2, 'Shipped'),
	(3, 'Delivered');

-- Dumping structure for table catelier.product
CREATE TABLE IF NOT EXISTS `product` (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(100) NOT NULL,
  `description` text NOT NULL,
  `price` double NOT NULL,
  `qty` int NOT NULL,
  `category_id` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `category_id` (`category_id`),
  CONSTRAINT `product_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=48 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table catelier.product: ~18 rows (approximately)
INSERT INTO `product` (`id`, `title`, `description`, `price`, `qty`, `category_id`, `created_at`) VALUES
	(1, 'cat care package', 'including cat scarf , cat scratch post and treats', 5000, 10, 4, '2025-07-15 03:04:56'),
	(11, 'cat scratch post mini', 'smaller sized scratch posts', 1200, 30, 4, '2025-07-15 03:04:56'),
	(32, 'self rolling toy', 'self rolling toy for your cat to play alone', 1300, 50, 2, '2025-08-07 04:29:39'),
	(33, 'cat feeder', 'cat feeder to feed your cat\r\n\r\n\r\n.', 1400, 23, 4, '2025-08-07 04:30:40'),
	(34, 'Cat Feather Toy', 'Interactive feather teaser for active play.', 1500, 20, 2, '2025-08-07 04:43:44'),
	(35, 'Cat Feather Toys', 'Interactive feather teaser for active play', 1400, 20, 2, '2025-08-07 05:35:01'),
	(36, 'Catnip Mouse', 'Toy Soft mouse toy infused with premium catnip', 1200, 30, 2, '2025-08-07 05:37:14'),
	(37, 'Cat Scratching Post', 'Durable scratching post for claw maintenance.', 2000, 49, 4, '2025-08-07 05:38:45'),
	(38, 'Gourmet Tuna Treat', 'Tasty tuna-based treats for cats.', 800, 40, 1, '2025-08-07 05:40:16'),
	(39, 'Cat Tunnel Tube,', 'Collapsible play tunnel for active cats.', 3000, 15, 2, '2025-08-07 05:41:52'),
	(40, 'Anti-Hairball Cat Food', 'Nutritious food to prevent hairballs.', 400, 28, 1, '2025-08-07 05:44:05'),
	(41, 'Plush Cat Bed', 'Cozy and soft bed for peaceful naps.', 4000, 10, 4, '2025-08-07 05:45:39'),
	(42, 'Cat Collar with Bell', 'Adjustable collar with safety bell.', 600, 45, 4, '2025-08-07 05:48:21'),
	(43, 'Laser Pointer Toy', 'Interactive laser toy for exercise and fun.', 500, 30, 2, '2025-08-07 05:58:38'),
	(44, 'Cat Water Fountain', 'Filtered water fountain to encourage hydration.', 2000, 18, 4, '2025-08-07 06:00:46'),
	(45, 'cat litter box', 'techy robust litter holder and dispenser', 10000, 10, 3, '2025-08-07 06:14:33'),
	(46, 'Cat earphone holder', 'white cat holding earphone accessory', 1200, 18, 2, '2025-08-07 06:16:33'),
	(47, 'Cat Tiny Treat', 'a small sized treat for your hungry feline friend', 500, 20, 1, '2025-08-10 20:07:58');

-- Dumping structure for table catelier.requested_product
CREATE TABLE IF NOT EXISTS `requested_product` (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` text,
  `status` enum('pending','added','denied') NOT NULL DEFAULT 'pending',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `requested_product_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table catelier.requested_product: ~0 rows (approximately)

-- Dumping structure for table catelier.shipping_details
CREATE TABLE IF NOT EXISTS `shipping_details` (
  `id` int NOT NULL AUTO_INCREMENT,
  `first_name` varchar(50) NOT NULL,
  `last_name` varchar(50) NOT NULL,
  `mobile` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `line_1` varchar(50) NOT NULL,
  `line_2` varchar(50) NOT NULL,
  `city_id` int NOT NULL,
  `postalcode` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `order_id` int NOT NULL,
  `total` double NOT NULL,
  `shipping_cost` double NOT NULL,
  `gross_amount` double NOT NULL,
  PRIMARY KEY (`id`),
  KEY `cityfk` (`city_id`),
  KEY `orderfk` (`order_id`),
  CONSTRAINT `cityfk` FOREIGN KEY (`city_id`) REFERENCES `city` (`id`),
  CONSTRAINT `orderfk` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table catelier.shipping_details: ~12 rows (approximately)
INSERT INTO `shipping_details` (`id`, `first_name`, `last_name`, `mobile`, `line_1`, `line_2`, `city_id`, `postalcode`, `order_id`, `total`, `shipping_cost`, `gross_amount`) VALUES
	(1, 'Maalik', 'Hassan', '0776787890', '181/1 Abc', 'Pqr', 1, '11630', 2, 4300, 300, 4600),
	(2, 'Maalik', 'Hassan', '0772779386', '181/1 Abc', 'Pqr', 1, '11630', 3, 1450, 300, 1750),
	(3, 'Maalik', 'Hassan', '0772779386', '181/1 Abc', 'Pqr', 1, '11630', 4, 2850, 300, 3150),
	(4, 'Maalik', 'Hassan', '', '181/1 Abc', 'Pqr', 1, '11630', 5, 4900, 400, 5300),
	(5, 'Klm', 'Xyz', NULL, 'test 1', 'test 2', 1, '11256', 6, 16000, 300, 16300),
	(6, 'Maalik1', 'Hassan2', NULL, 'Pattiwila', 'Gonawala', 3, '11111', 7, 750, 300, 1050),
	(7, 'Maalik1', 'Hassan2', NULL, '181/1 Abc', 'Pqr', 1, '11630', 8, 68, 300, 368),
	(9, 'Maalik1', 'Hassan2', NULL, '181/1 Abc', 'Pqr', 1, '11630', 14, 7089, 300, 7389),
	(10, 'maalik', 'hassan', NULL, '210 renald street', 'colombo', 1, '10350', 15, 2800, 300, 3100),
	(14, 'maalik', 'hassan', NULL, '210 renald street', 'colombo', 1, '10350', 19, 4000, 300, 4300),
	(15, 'jafon', 'john', NULL, 'jafons place', 'colombo', 1, '10350', 20, 400, 300, 700),
	(16, 'maalik', 'hassan', NULL, '210 Roald dahl street', 'colombo', 1, '10350', 21, 5000, 300, 5300);

-- Dumping structure for table catelier.user
CREATE TABLE IF NOT EXISTS `user` (
  `id` int NOT NULL AUTO_INCREMENT,
  `first_name` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `last_name` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `email` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `password` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `verification` varchar(10) NOT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dumping data for table catelier.user: ~8 rows (approximately)
INSERT INTO `user` (`id`, `first_name`, `last_name`, `email`, `password`, `verification`, `created_at`) VALUES
	(21, 'Maalik1', 'Hassan2', 'maalik99@gmial.com', 'maalikHassan12@', 'Verified', '2025-07-25 06:26:26'),
	(22, 'verif', 'checker', 'gowidoj302@coursora.com', 'verifCHECKer12&*', 'Verified', '2025-07-31 05:43:57'),
	(23, 'Klm', 'Xyz', 'xokiso8845@coursora.com', 'abc', 'Verified', '2025-07-31 17:44:59'),
	(24, 'Dew', 'Navod', 'Navod991@gmail.com', 'maalikHassan12@', 'Verified', '2025-08-05 18:34:30'),
	(25, 'Kav', 'Navod', 'dew@gmail.com', '#@KavSql12', 'Verified', '2025-08-06 18:22:54'),
	(26, 'Kav', 'Navod', 'ishop83@gmail.com', '#@KavDeeSql12', 'Verified', '2025-08-06 18:55:49'),
	(27, 'maalik', 'hassan', 'maalikhassan1@gmail.com', 'maalikHASSAN12345*&', 'Verified', '2025-08-07 01:05:57'),
	(28, 'jafon', 'john', 'jafon38308@elobits.com', 'jafonJOE123*&', 'Verified', '2025-08-10 14:25:28');

/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
