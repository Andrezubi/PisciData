namespace PisciDataBackend.Application.DTOs
{
    public class RecoverPasswordDto
    {
        public string Phone { get; set; } = string.Empty;
        public string FirstName { get; set; } = string.Empty;
        public string NewPassword { get; set; } = string.Empty;
    }

    public class TeamMemberDto
    {
        public int Id { get; set; }
        public string FirstName { get; set; } = string.Empty;
        public string LastName { get; set; } = string.Empty;
        public string Phone { get; set; } = string.Empty;
        public string Role { get; set; } = "Operador";
        public bool IsActive { get; set; } = true;
    }

    public class CreateTeamMemberDto
    {
        public string FirstName { get; set; } = string.Empty;
        public string LastName { get; set; } = string.Empty;
        public string Phone { get; set; } = string.Empty;
        public string Password { get; set; } = string.Empty;
        public string Role { get; set; } = "Operador";
    }

    public class UpdateUserRoleDto
    {
        public string Role { get; set; } = "Operador";
    }

    public class UpdateUserStatusDto
    {
        public bool IsActive { get; set; }
    }
}

