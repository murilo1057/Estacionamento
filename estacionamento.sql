-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Tempo de geração: 28/11/2026 às 23:13
-- Versão do servidor: 10.4.32-MariaDB
-- Versão do PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Banco de dados: `estacionamento`
--

-- --------------------------------------------------------

--
-- Estrutura para tabela `tarifas`
--

CREATE TABLE IF NOT EXISTS `tarifas` (
  `tipo` varchar(15) NOT NULL,
  `valor_fracao` decimal(10,2) NOT NULL,
  `minutos_fracao` int(11) NOT NULL,
  `valor_diaria` decimal(10,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `tarifas`
--

INSERT INTO `tarifas` (`tipo`, `valor_fracao`, `minutos_fracao`, `valor_diaria`) VALUES
('CAMINHAO', 20.00, 60, 100.00),
('CAMINHONETE', 15.00, 60, 75.00),
('CARRO', 10.00, 60, 50.00),
('MOTO', 8.00, 60, 40.00)
ON DUPLICATE KEY UPDATE
  `valor_fracao` = VALUES(`valor_fracao`),
  `minutos_fracao` = VALUES(`minutos_fracao`),
  `valor_diaria` = VALUES(`valor_diaria`);

-- --------------------------------------------------------

--
-- Estrutura para tabela `tickets`
--

CREATE TABLE IF NOT EXISTS `tickets` (
  `id` bigint(20) NOT NULL,
  `codigo` varchar(32) NOT NULL,
  `placa` varchar(7) NOT NULL,
  `tipo` varchar(15) NOT NULL,
  `modelo` varchar(60) NOT NULL,
  `foto` varchar(255) NOT NULL,
  `entrada` datetime NOT NULL,
  `saida` datetime DEFAULT NULL,
  `valor_pago` decimal(10,2) DEFAULT NULL,
  `forma_pagamento` varchar(10) DEFAULT NULL,
  `status` varchar(10) NOT NULL,
  `versao` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `tickets`
--

INSERT INTO `tickets` (`id`, `codigo`, `placa`, `tipo`, `modelo`, `foto`, `entrada`, `saida`, `valor_pago`, `forma_pagamento`, `status`, `versao`) VALUES
(1, 'dba191323e424f2ab171d82b87411bdd', 'EJG2B29', 'CARRO', 'Renault Duster', '/images/carro_padrao.PNG', '2026-11-28 19:06:13', '2026-11-28 19:08:55', 4.00, 'CREDITO', 'PAGO', 1)
ON DUPLICATE KEY UPDATE
  `placa` = VALUES(`placa`),
  `tipo` = VALUES(`tipo`),
  `modelo` = VALUES(`modelo`),
  `entrada` = VALUES(`entrada`),
  `saida` = VALUES(`saida`),
  `valor_pago` = VALUES(`valor_pago`),
  `forma_pagamento` = VALUES(`forma_pagamento`),
  `status` = VALUES(`status`),
  `versao` = VALUES(`versao`);

--
-- Atualiza fotos padrão de tickets antigos que não têm foto em /uploads/tickets/
--
UPDATE `tickets`
SET `foto` = CASE `tipo`
  WHEN 'MOTO' THEN '/images/moto_padrao.PNG'
  WHEN 'CARRO' THEN '/images/carro_padrao.PNG'
  WHEN 'CAMINHONETE' THEN '/images/caminhonete_padrao.PNG'
  WHEN 'CAMINHAO' THEN '/images/caminhao_padrao.PNG'
  ELSE `foto`
END
WHERE `foto` NOT LIKE '/uploads/tickets/%';

--
-- Índices para tabelas despejadas
--

--
-- Índices de tabela `tarifas`
--
ALTER TABLE `tarifas`
  ADD PRIMARY KEY (`tipo`);

--
-- Índices de tabela `tickets`
--
ALTER TABLE `tickets`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `codigo` (`codigo`),
  ADD KEY `tipo` (`tipo`);

--
-- AUTO_INCREMENT para tabelas despejadas
--

--
-- AUTO_INCREMENT de tabela `tickets`
--
ALTER TABLE `tickets`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- Restrições para tabelas despejadas
--

--
-- Restrições para tabelas `tickets`
--
ALTER TABLE `tickets`
  ADD CONSTRAINT `tickets_ibfk_1` FOREIGN KEY (`tipo`) REFERENCES `tarifas` (`tipo`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;