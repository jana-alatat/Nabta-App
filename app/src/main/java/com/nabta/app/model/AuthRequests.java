package com.nabta.app.model;

// Simple request-body POJOs for the auth endpoints.
public class AuthRequests {

    public static class RegisterBody {
        public String name;
        public String email;
        public String password;

        public RegisterBody(String name, String email, String password) {
            this.name = name;
            this.email = email;
            this.password = password;
        }
    }

    public static class LoginBody {
        public String email;
        public String password;

        public LoginBody(String email, String password) {
            this.email = email;
            this.password = password;
        }
    }

    public static class ForgotPasswordBody {
        public String email;

        public ForgotPasswordBody(String email) {
            this.email = email;
        }
    }

    public static class ResetPasswordBody {
        public String password;

        public ResetPasswordBody(String password) {
            this.password = password;
        }
    }
}
