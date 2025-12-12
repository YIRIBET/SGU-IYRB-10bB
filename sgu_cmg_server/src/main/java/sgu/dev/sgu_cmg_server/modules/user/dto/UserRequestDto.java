package sgu.dev.sgu_cmg_server.modules.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
// ELIMINADAS: importaciones de lombok

public class UserRequestDto {

    public static final String NO_ANGLE_BRACKETS_MESSAGE = "No se permiten los caracteres < o >";
    public static final String NO_ANGLE_BRACKETS_REGEX = "^[^<>]*$";
    public static final String NOT_NULL_MESSAGE = "Este campo es obligatorio";

    public static final String PHONE_MESSAGE = "Teléfono inválido. Sólo dígitos (opcional '+' al inicio), 7-15 caracteres, sin < ni >";
    public static final String PHONE_REGEX = "^(?!.*[<>])[+]?[0-9]{7,15}$";

    @NotNull(message = NOT_NULL_MESSAGE)
    @Pattern(regexp = NO_ANGLE_BRACKETS_REGEX, message = NO_ANGLE_BRACKETS_MESSAGE)
    private String fullName;

    @Email(message = "El formato del correo electrónico es inválido")
    @NotNull(message = NOT_NULL_MESSAGE)
    @Pattern(regexp = NO_ANGLE_BRACKETS_REGEX, message = NO_ANGLE_BRACKETS_MESSAGE)
    private String email;

    @NotNull(message = NOT_NULL_MESSAGE)
    @Pattern(regexp = PHONE_REGEX, message = PHONE_MESSAGE)
    private String phone;

    // CONSTRUCTOR POR DEFECTO (REEMPLAZA @NoArgsConstructor)
    public UserRequestDto() {
    }

    // CONSTRUCTOR COMPLETO (REEMPLAZA @AllArgsConstructor)
    public UserRequestDto(String fullName, String email, String phone) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }

    // GETTERS (REEMPLAZAN @Getter)
    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    // SETTERS (Existían en tu código, se mantienen)
    public void setFullName(String fullName) {
        this.fullName = fullName != null ? fullName.trim() : null;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim() : null;
    }

    public void setPhone(String phone) {
        this.phone = phone != null ? phone.trim() : null;
    }

}