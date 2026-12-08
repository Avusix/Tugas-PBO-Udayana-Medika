package config;

import model.AkunPengguna;

public class Session {
    private static AkunPengguna userAktif;

    public static void setUserAktif(AkunPengguna user) {
        userAktif = user;
    }

    public static AkunPengguna getUserAktif() {
        return userAktif;
    }

    public static void clearSession() {
        userAktif = null;
    }

    public static void logout() {
        userAktif = null;
    }
}
