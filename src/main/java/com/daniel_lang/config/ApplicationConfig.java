package com.daniel_lang.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.identitystore.DatabaseIdentityStoreDefinition;

/**
 * Security configuration - provides Pbkdf2PasswordHash bean for password validation.
 * Authentication is handled manually in LoginBean (no container-managed form auth).
 */
@ApplicationScoped
@DatabaseIdentityStoreDefinition(
    dataSourceLookup = "java:/MySqlDS",
    callerQuery = "SELECT password FROM users WHERE username = ?",
    groupsQuery = "SELECT 'USER' FROM users WHERE username = ?",
    hashAlgorithm = jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash.class,
    priority = 10
)
public class ApplicationConfig {
}
