package com.attendiq.app;

import android.content.Context;
import android.content.SharedPreferences;

/** Simulated authentication. Replace the internals with Firebase/REST later. */
public class SessionManager {
    private static final String PREF = "attendiq_session";
    private static final String DEMO_EMAIL = "demo@attendiq.com";
    private static final String DEMO_PASS = "123456";

    private final SharedPreferences sp;

    public SessionManager(Context context) {
        sp = context.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public void register(String name, String email, String password) {
        sp.edit().putString("name", name).putString("email", email).putString("password", password).apply();
    }

    public boolean login(String email, String password) {
        boolean demo = DEMO_EMAIL.equalsIgnoreCase(email) && DEMO_PASS.equals(password);
        boolean user = email.equalsIgnoreCase(sp.getString("email", "")) && password.equals(sp.getString("password", null));
        if (demo && !sp.contains("email")) {
            sp.edit().putString("name", "Demo Student").putString("email", DEMO_EMAIL).apply();
        }
        if (demo || user) {
            sp.edit().putBoolean("loggedIn", true).apply();
            return true;
        }
        return false;
    }

    public boolean resetPassword(String email, String newPassword) {
        if (email.equalsIgnoreCase(sp.getString("email", ""))) {
            sp.edit().putString("password", newPassword).apply();
            return true;
        }
        return false;
    }

    public boolean isLoggedIn() { return sp.getBoolean("loggedIn", false); }

    public void logout() { sp.edit().putBoolean("loggedIn", false).apply(); }

    public String getName() { return sp.getString("name", "Student"); }

    public String getEmail() { return sp.getString("email", ""); }
}
