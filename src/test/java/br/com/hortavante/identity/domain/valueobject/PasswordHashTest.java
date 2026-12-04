package br.com.hortavante.identity.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("PasswordHashTest")
class PasswordHashTest {

  @Test
  @DisplayName("should normalize and protect hash")
  void shouldNormalizeAndProtectHash() {
    PasswordHash hash = PasswordHash.of("  $argon2id$hash  ");

    assertThat(hash.value()).isEqualTo("$argon2id$hash");
    assertThat(hash).hasToString("********");
  }

  @Test
  @DisplayName("should reject null hash")
  void shouldRejectNullHash() {
    assertThatNullPointerException()
        .isThrownBy(() -> PasswordHash.of(null))
        .withMessage("O hash da senha não pode ser nulo");
  }

  @Test
  @DisplayName("should reject blank hash")
  void shouldRejectBlankHash() {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> PasswordHash.of("   "))
        .withMessage("O hash da senha não pode ser vazio");
  }
}
