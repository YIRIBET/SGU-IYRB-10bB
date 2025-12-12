package sgu.dev.sgu_cmg_server.modules.user;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// ELIMINADA importación de lombok.RequiredArgsConstructor

import sgu.dev.sgu_cmg_server.modules.user.dto.UserRequestDto;
import sgu.dev.sgu_cmg_server.modules.user.dto.UserResponseDto;
import sgu.dev.sgu_cmg_server.modules.user.dto.UserUpdateDto;
import sgu.dev.sgu_cmg_server.utils.Utilities;

@Service
// ELIMINADA @RequiredArgsConstructor y reemplazada por constructor manual
public class UserService {

    private final IUserRepository userRepository;

    // CONSTRUCTOR MANUAL REQUERIDO:
    public UserService(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Object> getAllUsers() {
        List<UserModel> users = userRepository.findAll();
        List<UserResponseDto> userResponse = users.stream()
                .map(user -> new UserResponseDto(
                        user.getUuid(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getPhone(),
                        user.getCreatedAt()))
                .toList();
        return Utilities.generateResponse(HttpStatus.OK, "Consulta exitosa", userResponse);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<Object> getUserByUuid(UUID uuid) {
        return userRepository.findByUuid(uuid)
                .map(user -> {
                    // CORREGIDO: Usando constructor de DTO
                    UserResponseDto userResponse = new UserResponseDto(
                            user.getUuid(),
                            user.getFullName(),
                            user.getEmail(),
                            user.getPhone(),
                            user.getCreatedAt());
                    return Utilities.generateResponse(HttpStatus.OK, "Consulta exitosa", userResponse);
                })
                .orElseGet(() -> Utilities.simpleResponse(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    @Transactional
    public ResponseEntity<Object> createUser(UserRequestDto request) {
        try {
            String email = request.getEmail();
            String phone = request.getPhone();

            if (email != null && userRepository.findByEmail(email).isPresent()) {
                return Utilities.simpleResponse(HttpStatus.CONFLICT, "Ya existe un registro con este correo electrónico");
            }

            if (phone != null && userRepository.findByPhone(phone).isPresent()) {
                return Utilities.simpleResponse(HttpStatus.CONFLICT, "Ya existe un registro con este número de teléfono");
            }

            // CORREGIDO: Creando UserModel con seters o un constructor
            UserModel user = new UserModel();
            user.setUuid(UUID.randomUUID());
            user.setFullName(request.getFullName());
            user.setEmail(request.getEmail());
            user.setPhone(request.getPhone());
            user.setCreatedAt(LocalDateTime.now().toLocalDate()); // Usando LocalDateTime para precisión

            // Nota: Si UserModel tiene un constructor completo, úsalo en lugar de setters:
            // UserModel user = new UserModel(UUID.randomUUID(), request.getFullName(), request.getEmail(), request.getPhone(), LocalDateTime.now());

            userRepository.save(user);
            return Utilities.simpleResponse(HttpStatus.CREATED, "Usuario registrado exitosamente");
        } catch (Exception e) {
            return Utilities.simpleResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado durante la creación");
        }
    }

    @Transactional
    public ResponseEntity<Object> updateUser(UUID uuid, UserUpdateDto dto) {
        return userRepository.findByUuid(uuid)
                .map(existingUser -> {
                    // Validar y actualizar FullName
                    Optional.ofNullable(dto.getFullName())
                            .filter(fullName -> !fullName.equals(existingUser.getFullName()))
                            .ifPresent(existingUser::setFullName);

                    // Validar y actualizar Email
                    if (dto.getEmail() != null && !dto.getEmail().equals(existingUser.getEmail())) {
                        if (userRepository.findByEmail(dto.getEmail())
                                .filter(u -> !u.getUuid().equals(existingUser.getUuid()))
                                .isPresent()) {
                            return Utilities.simpleResponse(HttpStatus.CONFLICT,
                                    "Ya hay un usuario registrado con este correo electrónico");
                        }
                        existingUser.setEmail(dto.getEmail());
                    }

                    // Validar y actualizar Phone
                    if (dto.getPhone() != null && !dto.getPhone().equals(existingUser.getPhone())) {
                        if (userRepository.findByPhone(dto.getPhone())
                                .filter(u -> !u.getUuid().equals(existingUser.getUuid()))
                                .isPresent()) {
                            return Utilities.simpleResponse(HttpStatus.CONFLICT,
                                    "Ya hay un usuario registrado con este número de teléfono");
                        }
                        existingUser.setPhone(dto.getPhone());
                    }

                    userRepository.save(existingUser);
                    return Utilities.simpleResponse(HttpStatus.OK, "El usuario se actualizó correctamente");
                })
                .orElseGet(() -> Utilities.simpleResponse(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    @Transactional
    public ResponseEntity<Object> deleteUser(UUID uuid) {
        return userRepository.findByUuid(uuid)
                .map(user -> {
                    userRepository.delete(user);
                    return Utilities.simpleResponse(HttpStatus.OK, "El usuario se eliminó correctamente");
                })
                .orElseGet(() -> Utilities.simpleResponse(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }
}