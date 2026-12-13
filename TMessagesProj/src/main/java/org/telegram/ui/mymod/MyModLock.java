package org.telegram.ui.mymod;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.Set;

/**
 * Local per-chat lock. The pin hash and the list of locked dialogs live in the
 * app preferences; a chat stays unlocked for the session once the pin was entered.
 */
public class MyModLock {

    private static final Set<Long> unlockedThisSession = new HashSet<>();

    private MyModLock() {
    }

    public static boolean hasPin() {
        final String hash = MyModSettings.lockPinHash();
        return hash != null && !hash.isEmpty();
    }

    public static void setPin(String pin) {
        MyModSettings.setLockPinHash(hash(pin));
        unlockedThisSession.clear();
    }

    public static boolean checkPin(String pin) {
        final String stored = MyModSettings.lockPinHash();
        return stored != null && !stored.isEmpty() && stored.equals(hash(pin));
    }

    private static String hash(String value) {
        try {
            final MessageDigest digest = MessageDigest.getInstance("SHA-256");
            final byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            final StringBuilder builder = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (Throwable e) {
            return String.valueOf(value.hashCode());
        }
    }

    public static boolean isLocked(long dialogId) {
        if (dialogId == 0 || !hasPin()) {
            return false;
        }
        for (String part : MyModSettings.lockedChats().split(",")) {
            if (part.isEmpty()) {
                continue;
            }
            try {
                if (Long.parseLong(part) == dialogId) {
                    return true;
                }
            } catch (NumberFormatException ignore) {
            }
        }
        return false;
    }

    public static void setLocked(long dialogId, boolean locked) {
        final StringBuilder builder = new StringBuilder();
        for (String part : MyModSettings.lockedChats().split(",")) {
            if (part.isEmpty()) {
                continue;
            }
            try {
                final long id = Long.parseLong(part);
                if (id == dialogId) {
                    continue;
                }
                if (builder.length() > 0) {
                    builder.append(',');
                }
                builder.append(id);
            } catch (NumberFormatException ignore) {
            }
        }
        if (locked) {
            if (builder.length() > 0) {
                builder.append(',');
            }
            builder.append(dialogId);
        }
        MyModSettings.setLockedChats(builder.toString());
        if (!locked) {
            unlockedThisSession.remove(dialogId);
        }
    }

    public static boolean isUnlockedThisSession(long dialogId) {
        return unlockedThisSession.contains(dialogId);
    }

    public static void markUnlocked(long dialogId) {
        unlockedThisSession.add(dialogId);
    }
}
