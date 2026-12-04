package top.niunaijun.blackbox.utils;

import java.io.File;

/**
 * Remote log upload has been disabled in this build: no data is sent to any
 * third-party server. The class is kept only so existing call sites compile.
 */
public class LogSender {
    public static String send(String chatId, File logFile, String caption) {
        return "Log upload is disabled in this build";
    }
}
