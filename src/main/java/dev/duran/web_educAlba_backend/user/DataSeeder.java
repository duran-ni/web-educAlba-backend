package dev.duran.web_educAlba_backend.user;

import dev.duran.web_educAlba_backend.user.core.RoleEntity;
import dev.duran.web_educAlba_backend.user.core.RoleNames;
import dev.duran.web_educAlba_backend.user.core.RoleService;
import dev.duran.web_educAlba_backend.user.core.UserEntity;
import dev.duran.web_educAlba_backend.user.core.UserRepository;

import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import dev.duran.web_educAlba_backend.facade.encrypt.IEncryptFacade;

// Se ejecuta automaticamente al arrancar la aplicacion, antes de aceptar peticiones
@Component
public class DataSeeder implements CommandLineRunner {

    private final RoleService roleService;
    private final UserRepository userRepository;
    private final IEncryptFacade encryptFacade;
    private final String initialAdminEmail;
    private final String initialAdminPassword;

    public DataSeeder(
            RoleService roleService,
            UserRepository userRepository,
            IEncryptFacade encryptFacade,
            @Value("${app.admin.initial-email}") String initialAdminEmail,
            @Value("${app.admin.initial-password}") String initialAdminPassword) {
        this.roleService = roleService;
        this.userRepository = userRepository;
        this.encryptFacade = encryptFacade;
        this.initialAdminEmail = initialAdminEmail;
        this.initialAdminPassword = initialAdminPassword;
    }

    @Override
    public void run(String... args) {
        RoleEntity adminRole = roleService.getOrCreateRole(RoleNames.ADMIN);
        roleService.getOrCreateRole(RoleNames.FAMILY);

        seedInitialAdmin(adminRole);
    }

    private void seedInitialAdmin(RoleEntity adminRole) {
        if (userRepository.existsByEmail(initialAdminEmail)) {
            return;
        }

        UserEntity admin = UserEntity.builder()
            .email(initialAdminEmail)
            .password(encryptFacade.encode("bcrypt", initialAdminPassword))
            .roles(Set.of(adminRole))
            .build();

        userRepository.save(admin);
    }
}
