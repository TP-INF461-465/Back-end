package com.example.banque_multi_operateurs.auth.infrastructure.service;

public final class AuthConfigurationManager {

    private static final String INITIAL_METHOD = AuthenticationMethodFactory.PASSWORD;

    private static AuthConfigurationManager instance;

    private String defaultMethod = INITIAL_METHOD;

    private AuthConfigurationManager() {
    }

    public static synchronized AuthConfigurationManager getInstance() {
        if (instance == null) {
            instance = new AuthConfigurationManager();
        }
        return instance;
    }

    public synchronized String getDefaultMethod() {
        return this.defaultMethod;
    }

    public synchronized void setDefaultMethod(String defaultMethod) {
        this.defaultMethod = defaultMethod;
    }

    /** Called when the application stops: back to the initial setting. */
    public synchronized void close() {
        this.defaultMethod = INITIAL_METHOD;
    }
}
