package tn.fss.uniride.util;

import java.io.InputStream;
import java.util.Properties;

/** Lit uniride.properties. Une propriété système (-Dcle=valeur) est prioritaire. */
public final class Config {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("uniride.properties")) {
            if (in != null) {
                PROPS.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de lire uniride.properties", e);
        }
    }

    private Config() { }

    public static String get(String cle) {
        return System.getProperty(cle, PROPS.getProperty(cle, ""));
    }

    public static int getInt(String cle, int defaut) {
        try {
            return Integer.parseInt(get(cle).trim());
        } catch (NumberFormatException e) {
            return defaut;
        }
    }
}
