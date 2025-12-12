package sgu.dev.sgu_cmg_server.modules.user.dto;

import java.time.LocalDate;
import java.util.UUID;


public class UserResponseDto {

    private UUID uuid;
    private String fullName;
    private String email;
    private String phone;
    private LocalDate createdAt;

    public UserResponseDto(UUID uuid, String fullName, String email, String phone, LocalDate createdAt) {
        this.uuid = uuid;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.createdAt = createdAt;
    }
    public UserResponseDto() {
    }

    // GETTERS (Asegúrate de que todos existan)
    public UUID getUuid() { return uuid; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public LocalDate getCreatedAt() { return createdAt; }
}
