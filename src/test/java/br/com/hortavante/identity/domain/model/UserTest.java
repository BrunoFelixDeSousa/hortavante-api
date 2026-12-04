package br.com.hortavante.identity.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.hortavante.identity.domain.enums.EmailVerificationStatus;
import br.com.hortavante.identity.domain.enums.UserStatus;
import br.com.hortavante.identity.domain.valueobject.Email;
import br.com.hortavante.identity.domain.valueobject.PasswordHash;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("UserTest")
class UserTest {

  private static final UUID id = UUID.fromString("12345678-1234-1234-1234-123456789012");
  private static final Email email = Email.of("john.doe@example.com");
  private static final PasswordHash passwordHash = PasswordHash.of("password123");
  private static final Instant now = Instant.now();

  @Nested
  @DisplayName("When creating a new user")
  class WhenCreatingNewUser {

    @Test
    @DisplayName("should create user with default values")
    void shouldCreateUserWithDefaultValues() {
      // Given

      // When
      var user = User.create(id, email, passwordHash, now);
      // Then
      assertThat(user).isNotNull();
      assertThat(user.id()).isEqualTo(id);
      assertThat(user.email()).isEqualTo(email);
      assertThat(user.passwordHash()).isEqualTo(passwordHash);
      assertThat(user.status()).isEqualTo(UserStatus.ACTIVE);
      assertThat(user.emailVerificationStatus()).isEqualTo(EmailVerificationStatus.PENDING);
      assertThat(user.createdAt()).isEqualTo(now);
      assertThat(user.updatedAt()).isEqualTo(now);
      assertThat(user.lastLoginAt()).isNull();
    }
  }

  @Nested
  @DisplayName("When restoring a user")
  class WhenRestoringUser {

    void shouldRestoreUserWithGivenValues() {
      // Given
      var lastLoginAt = now.minusSeconds(3600);
      var updatedAt = now.minusSeconds(1800);

      // When
      var user =
          User.restore(
              id,
              email,
              passwordHash,
              UserStatus.BLOCKED,
              EmailVerificationStatus.VERIFIED,
              lastLoginAt,
              now,
              updatedAt);

      // Then
      assertThat(user).isNotNull();
      assertThat(user.id()).isEqualTo(id);
      assertThat(user.email()).isEqualTo(email);
      assertThat(user.passwordHash()).isEqualTo(passwordHash);
      assertThat(user.status()).isEqualTo(UserStatus.BLOCKED);
      assertThat(user.emailVerificationStatus()).isEqualTo(EmailVerificationStatus.VERIFIED);
      assertThat(user.createdAt()).isEqualTo(now);
      assertThat(user.updatedAt()).isEqualTo(updatedAt);
      assertThat(user.lastLoginAt()).isEqualTo(lastLoginAt);
    }
  }
}
