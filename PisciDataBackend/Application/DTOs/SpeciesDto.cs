namespace PisciDataBackend.Application.DTOs
{
    public class SpeciesDetailDto
    {
        public int Id { get; set; }
        public string CommonName { get; set; } = string.Empty;
        public string? ScientificName { get; set; }
        public string? Description { get; set; }
    }

    public class CreateSpeciesDto
    {
        public string CommonName { get; set; } = string.Empty;
        public string? ScientificName { get; set; }
        public string? Description { get; set; }
    }
}

