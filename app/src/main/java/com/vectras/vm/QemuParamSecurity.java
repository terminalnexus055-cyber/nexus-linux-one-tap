package com.vectras.vm;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Restricts free-form QEMU parameters passed through the shell launcher. */
public final class QemuParamSecurity {
    private static final Pattern OPTION = Pattern.compile("(?<![\\w-])--?([a-zA-Z0-9-]+)(?=\\s|=|$)");
    private QemuParamSecurity() {}

    public static boolean isSafeCustomParameters(String parameters) {
        if (parameters == null) return false;
        if (parameters.indexOf(';') >= 0 || parameters.indexOf('|') >= 0 ||
                parameters.indexOf('&') >= 0 || parameters.indexOf('\0') >= 0 ||
                parameters.indexOf('\n') >= 0 || parameters.indexOf('\r') >= 0 ||
                parameters.indexOf('`') >= 0 || parameters.indexOf('$') >= 0 ||
                parameters.indexOf('\'') >= 0 || parameters.indexOf('"') >= 0 ||
                parameters.indexOf('<') >= 0 || parameters.indexOf('>') >= 0 ||
                parameters.indexOf('\\') >= 0) return false;

        Matcher matcher = OPTION.matcher(parameters);
        while (matcher.find()) {
            String option = matcher.group(1).toLowerCase(Locale.ROOT);
            switch (option) {
                case "drive": case "blockdev": case "fsdev": case "virtfs":
                case "chardev": case "usb-host": case "monitor": case "qmp":
                case "serial": case "parallel": case "debugcon": case "gdb":
                case "incoming":
                    return false;
            }
        }
        return true;
    }
}
