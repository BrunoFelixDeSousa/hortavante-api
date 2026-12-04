package br.com.hortavante.identity.domain.model;

import br.com.hortavante.identity.domain.enums.EmailVerificationStatus;
import br.com.hortavante.identity.domain.enums.UserStatus;
import br.com.hortavante.identity.domain.valueobject.Email;
import br.com.hortavante.identity.domain.valueobject.PasswordHash;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class User {

  private final UUID id;
  private final Email email;
  private final Instant createdAt;

  private PasswordHash passwordHash;
  private UserStatus status;
  private EmailVerificationStatus emailVerificationStatus;
  private Instant lastLoginAt;
  private Instant updatedAt;

  private User(
      final UUID id,
      final Email email,
      final PasswordHash passwordHash,
      final UserStatus status,
      final EmailVerificationStatus emailVerificationStatus,
      final Instant lastLoginAt,
      final Instant createdAt,
      final Instant updatedAt) {
    this.id = Objects.requireNonNull(id, "ID obrigatório");
    this.email = Objects.requireNonNull(email, "Email obrigatório");
    this.passwordHash = Objects.requireNonNull(passwordHash, "Hash da senha obrigatório");
    this.status = Objects.requireNonNull(status, "Status obrigatório");
    this.emailVerificationStatus =
        Objects.requireNonNull(emailVerificationStatus, "Status de verificação obrigatório");
    this.createdAt = Objects.requireNonNull(createdAt, "Data de criação obrigatória");
    this.updatedAt = Objects.requireNonNull(updatedAt, "Data de atualização obrigatória");
    this.lastLoginAt = lastLoginAt;

    validateTimestamps();
  }

  public static User create(
      final UUID id, final Email email, final PasswordHash passwordHash, final Instant now) {
    return new User(
        id,
        email,
        passwordHash,
        UserStatus.ACTIVE,
        EmailVerificationStatus.PENDING,
        null,
        now,
        now);
  }

  public static User restore(
      final UUID id,
      final Email email,
      final PasswordHash passwordHash,
      final UserStatus status,
      final EmailVerificationStatus emailVerificationStatus,
      final Instant lastLoginAt,
      final Instant createdAt,
      final Instant updatedAt) {
    return new User(
        id,
        email,
        passwordHash,
        status,
        emailVerificationStatus,
        lastLoginAt,
        createdAt,
        updatedAt);
  }

  private void validateTimestamps() {
    if (updatedAt.isBefore(createdAt)) {
      throw new IllegalArgumentException(
          "Data de atualização não pode ser anterior à data de criação");
    }
    if (lastLoginAt != null
        && (lastLoginAt.isBefore(createdAt) || lastLoginAt.isAfter(updatedAt))) {

      throw new IllegalArgumentException("Data do último login inválida");
    }
  }

  public UUID id() {
    return id;
  }

  public Email email() {
    return email;
  }

  public PasswordHash passwordHash() {
    return passwordHash;
  }

  public UserStatus status() {
    return status;
  }

  public EmailVerificationStatus emailVerificationStatus() {
    return emailVerificationStatus;
  }

  public Instant lastLoginAt() {
    return lastLoginAt;
  }

  public Instant createdAt() {
    return createdAt;
  }

  public Instant updatedAt() {
    return updatedAt;
  }
}
