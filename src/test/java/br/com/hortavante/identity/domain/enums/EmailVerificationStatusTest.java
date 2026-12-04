package br.com.hortavante.identity.domain.enums;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@DisplayName("EmailVerificationStatusTest")
class EmailVerificationStatusTest {

  @Nested
  @DisplayName("When checking verified")
  class WhenCheckingVerified {

    @ParameterizedTest(name = "[{index}] {0} should not be verified")
    @EnumSource(
        value = EmailVerificationStatus.class,
        names = {"PENDING", "FAILED"})
    void shouldNotBeVerified(EmailVerificationStatus status) {
      // When
      boolean verified = status.isVerified();

      // Then
      assertThat(verified).isFalse();
    }

    @ParameterizedTest(name = "[{index}] {0} should be verified")
    @EnumSource(
        value = EmailVerificationStatus.class,
        names = {"VERIFIED"})
    void shouldBeVerified(EmailVerificationStatus status) {
      // When
      boolean verified = status.isVerified();

      // Then
      assertThat(verified).isTrue();
    }
  }
}
