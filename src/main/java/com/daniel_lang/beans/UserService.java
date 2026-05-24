package com.daniel_lang.beans;

import com.daniel_lang.model.User;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;

import jakarta.persistence.PersistenceContext;
import jakarta.inject.Inject;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;

@Stateless
public class UserService {

    @PersistenceContext(unitName = "myPU")
    private EntityManager em;

    @Inject
    private Pbkdf2PasswordHash passwordHash;

    public User findByUsername(String username) {
        return em.createNamedQuery("User.findByUsername", User.class)
                .setParameter("username", username)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public void create(User user) {
        user.setPassword(passwordHash.generate(user.getPassword().toCharArray()));
        em.persist(user);
    }

    public boolean validatePassword(String rawPassword, String hashedPassword) {
        return passwordHash.verify(rawPassword.toCharArray(), hashedPassword);
    }
}
