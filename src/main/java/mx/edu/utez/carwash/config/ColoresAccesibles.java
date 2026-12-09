package mx.edu.utez.carwash.config;

import java.util.regex.Pattern;

/** Utilidades para el color de botones elegido por el usuario. */
public final class ColoresAccesibles {

    private static final Pattern HEX = Pattern.compile("^#[0-9a-fA-F]{6}$");
    private static final String TEXTO_CLARO = "#ffffff";
    private static final String TEXTO_OSCURO = "#0b0f1a";

    private ColoresAccesibles() {
    }

    /** Solo acepta #rrggbb. Importante: el valor se escribe dentro de un bloque CSS. */
    public static boolean esValido(String color) {
        return color != null && HEX.matcher(color).matches();
    }

    /** Variables CSS del acento: color, hover y color de texto con mejor contraste. */
    public static String estilo(String color) {
        String hex = color.toLowerCase();
        return "--acento:" + hex
                + ";--acento-hover:" + hover(hex)
                + ";--texto-acento:" + textoSobre(hex) + ";";
    }

    /** Texto blanco u oscuro, el que tenga mayor contraste con el color del boton. */
    public static String textoSobre(String hex) {
        double l = luminancia(hex);
        double contrasteBlanco = 1.05 / (l + 0.05);
        double contrasteOscuro = (l + 0.05) / (luminancia(TEXTO_OSCURO) + 0.05);
        return contrasteBlanco >= contrasteOscuro ? TEXTO_CLARO : TEXTO_OSCURO;
    }

    /** Un poco mas oscuro (o mas claro si el color ya es muy oscuro). */
    public static String hover(String hex) {
        boolean muyOscuro = luminancia(hex) < 0.08;
        return mezclar(hex, muyOscuro ? 255 : 0, muyOscuro ? 0.25 : 0.15);
    }

    private static String mezclar(String hex, int destino, double cantidad) {
        int[] rgb = rgb(hex);
        StringBuilder sb = new StringBuilder("#");
        for (int c : rgb) {
            int mezclado = (int) Math.round(c + (destino - c) * cantidad);
            sb.append(String.format("%02x", mezclado));
        }
        return sb.toString();
    }

    private static int[] rgb(String hex) {
        return new int[]{
                Integer.parseInt(hex.substring(1, 3), 16),
                Integer.parseInt(hex.substring(3, 5), 16),
                Integer.parseInt(hex.substring(5, 7), 16)
        };
    }

    private static double luminancia(String hex) {
        int[] rgb = rgb(hex);
        double[] c = new double[3];
        for (int i = 0; i < 3; i++) {
            double v = rgb[i] / 255.0;
            c[i] = v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
        }
        return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2];
    }
}
