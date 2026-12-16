using MySqlConnector;

namespace PisciDataBackend.Infraestructure.Persistence
{
    public static class DatabaseInitializer
    {
        private const string CreateHealthTreatmentsSql = @"
CREATE TABLE IF NOT EXISTS healthtreatments (
    Id INT NOT NULL AUTO_INCREMENT,
    ProductionCycleId INT NOT NULL,
    EventDate DATE NOT NULL,
    ProblemTitle VARCHAR(200) NOT NULL,
    Symptoms VARCHAR(600) NOT NULL,
    TreatmentName VARCHAR(200) NULL,
    Medication VARCHAR(150) NULL,
    Dosage VARCHAR(120) NULL,
    Severity VARCHAR(30) NOT NULL DEFAULT 'Media',
    Status VARCHAR(40) NOT NULL DEFAULT 'En tratamiento',
    Notes VARCHAR(600) NULL,
    IsActive TINYINT(1) NOT NULL DEFAULT 1,
    CreatedAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (Id),
    KEY IX_HealthTreatment_Cycle (ProductionCycleId),
    CONSTRAINT FK_HealthTreatment_ProductionCycle FOREIGN KEY (ProductionCycleId) REFERENCES productioncycle (Id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";

        public static async Task EnsureSeededAsync(string connectionString, string contentRootPath, ILogger logger)
        {
            try
            {
                var builder = new MySqlConnectionStringBuilder(connectionString)
                {
                    AllowUserVariables = true
                };
                await using var conn = new MySqlConnection(builder.ConnectionString);
                await conn.OpenAsync();

                await EnsureSeedTablesAsync(conn, contentRootPath, logger);
                await EnsureHealthTreatmentsTableAsync(conn, logger);
            }
            catch (Exception ex)
            {
                logger.LogError(ex, "Error al inicializar automáticamente la base de datos.");
            }
        }

        private static async Task EnsureSeedTablesAsync(MySqlConnection conn, string contentRootPath, ILogger logger)
        {
            var seedPath = Path.Combine(contentRootPath, "SqlInit", "piscidatadb_seed.sql");
            if (!File.Exists(seedPath))
            {
                logger.LogInformation("Seed SQL no encontrado en {Path}; se omite inicialización base.", seedPath);
                return;
            }

            await using (var checkCmd = new MySqlCommand("SHOW TABLES LIKE 'user';", conn))
            {
                if (await checkCmd.ExecuteScalarAsync() != null)
                {
                    logger.LogInformation("La base de datos ya está inicializada (tabla 'user' existe).");
                    return;
                }
            }

            logger.LogInformation("Inicializando esquema y datos de PisciData desde {Path}...", seedPath);
            var sql = await File.ReadAllTextAsync(seedPath);
            await using var seedCmd = new MySqlCommand(sql, conn) { CommandTimeout = 120 };
            await seedCmd.ExecuteNonQueryAsync();
            logger.LogInformation("Base de datos PisciData inicializada correctamente.");
        }

        private static async Task EnsureHealthTreatmentsTableAsync(MySqlConnection conn, ILogger logger)
        {
            await using var cmd = new MySqlCommand(CreateHealthTreatmentsSql, conn);
            await cmd.ExecuteNonQueryAsync();
            logger.LogInformation("Tabla 'healthtreatments' verificada correctamente.");
        }
    }
}
