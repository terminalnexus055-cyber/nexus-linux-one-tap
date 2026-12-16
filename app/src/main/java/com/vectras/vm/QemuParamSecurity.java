package com.vectras.vm;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Restricts free-form QEMU options from reaching the host through shell assembly. */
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
                // App-managed options only: custom arguments cannot add host
                // files, devices, sockets, host networking or display servers.
                case "drive": case "blockdev": case "fsdev": case "virtfs":
                case "chardev": case "device": case "object": case "netdev":
                case "usb": case "usbdevice": case "add-fd": case "fd":
                case "bios": case "kernel": case "initrd": case "dtb":
                case "l": case "loadvm": case "incoming":
                case "monitor": case "qmp": case "serial": case "parallel":
                case "debugcon": case "gdb": case "vnc": case "spice":
                case "display": case "daemonize": case "pidfile": case "runas":
                case "sandbox": case "trace": case "d": case "plugin":\n                case "run-with": case "chroot": case "net": case "nic":
                    return false;
            }
        }
        return true;
    }
}
