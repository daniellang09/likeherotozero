package com.daniel_lang.beans;

import com.daniel_lang.model.User;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.faces.context.FacesContext;
import jakarta.faces.application.FacesMessage;
import jakarta.servlet.http.HttpSession;

import java.io.Serializable;
import java.util.ResourceBundle;

@Named
@SessionScoped
public class LoginBean implements Serializable {

    @Inject
    private UserService userService;

    private String username;
    private String password;
    private User currentUser;

    public String login() {
        FacesContext context = FacesContext.getCurrentInstance();

        // Find user in database
        User user = userService.findByUsername(username);

        if (user != null && userService.validatePassword(password, user.getPassword())) {
            // Login successful
            currentUser = user;

            // Store user in session
            HttpSession session = (HttpSession) context.getExternalContext().getSession(true);
            session.setAttribute("currentUser", currentUser);

            return "/secured/add_data?faces-redirect=true";
        } else {
            // Login failed
            ResourceBundle bundle = context.getApplication().getResourceBundle(context, "msg");
            String summary = bundle != null ? bundle.getString("login.error.summary") : "Ungültige Anmeldedaten";
            String detail = bundle != null ? bundle.getString("login.error.detail") : "Bitte überprüfen Sie Benutzername und Passwort.";

            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, summary, detail));
            return null;
        }
    }

    public String logout() {
        FacesContext context = FacesContext.getCurrentInstance();
        HttpSession session = (HttpSession) context.getExternalContext().getSession(false);
        if (session != null) {
            session.invalidate();
        }
        currentUser = null;
        return "/index?faces-redirect=true";
    }

    public boolean isLoggedIn() {
        if (currentUser != null) {
            return true;
        }
        // Check session
        FacesContext context = FacesContext.getCurrentInstance();
        HttpSession session = (HttpSession) context.getExternalContext().getSession(false);
        if (session != null) {
            currentUser = (User) session.getAttribute("currentUser");
            return currentUser != null;
        }
        return false;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public User getCurrentUser() {
        return currentUser;
    }
}
