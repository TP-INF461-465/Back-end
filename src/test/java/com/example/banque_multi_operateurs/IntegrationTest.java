package com.example.banque_multi_operateurs;

import com.example.banque_multi_operateurs.auth.application.ports.out.JWTService;
import com.example.banque_multi_operateurs.user.application.ports.in.UserRepository;
import com.example.banque_multi_operateurs.user.application.ports.out.PasswordHasher;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

// No Twilio key in the tests: they must never send a real SMS
@SpringBootTest(properties = "twilio.account-sid=")
@AutoConfigureMockMvc
@Import(PostgreSQLTestConfiguration.class)
@Transactional
public abstract class IntegrationTest {

    protected static final String CLIENT_EMAIL = "client@example.com";
    protected static final String ADMIN_EMAIL = "admin@example.com";
    protected static final String PASSWORD = "password";

    @Autowired
    protected JWTService jwtService;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected PasswordHasher passwordHasher;

    @Autowired
    protected EntityManager entityManager;

    /** Authorization header of a normal user. */
    protected String createClientJWT() {
        return this.createJWT("client-id", CLIENT_EMAIL, Role.CLIENT);
    }

    /** Authorization header of an administrator. */
    protected String createAdminJWT() {
        return this.createJWT("admin-id", ADMIN_EMAIL, Role.ADMIN);
    }

    private String createJWT(String id, String email, Role role) {
        var user = this.userRepository.findByEmail(new Email(email)).orElse(null);
        if (user == null) {
            user = new User(id, "John", "Doe", new Email(email), "+237600000000",
                    this.passwordHasher.hash(PASSWORD), role);
            this.userRepository.save(user);
        }
        return "Bearer " + this.jwtService.tokenize(user);
    }

    /** Sends pending changes to the database, then forces the next reads to come from it. */
    protected void clearDatabase() {
        this.entityManager.flush();
        this.entityManager.clear();
    }
}
