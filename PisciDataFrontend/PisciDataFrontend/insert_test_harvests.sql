-- ============================================================
-- SCRIPT DE DATOS DE PRUEBA - MODULO DE COSECHA (PisciDataDB)
-- Ejecuta este script en tu base de datos MySQL para insertar
-- registros de prueba y poder visualizarlos en la app.
-- ============================================================

USE PisciDataDB;

-- Insertar registros de cosecha de prueba asociados al ProductionCycleId = 1
INSERT INTO Harvest (ProductionCycleId, HarvestDate, FishCount, TotalWeightKg, AverageWeightGrams, HarvestType, Observations, IsActive)
VALUES
(1, '2026-11-28', 1500, 520.500, 347.00, 'Total', 'Cosecha de prueba principal registrada en BD', TRUE),
(1, '2026-11-25', 800, 272.000, 340.00, 'Parcial', 'Cosecha parcial de prueba registrada en BD', TRUE);
