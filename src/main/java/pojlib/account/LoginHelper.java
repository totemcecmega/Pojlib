package pojlib.account;

import android.app.Activity;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import pojlib.API;
import pojlib.util.GsonUtils;
import pojlib.util.Logger;

public class LoginHelper {

    public static final String OFFLINE_USERNAME = "totemcec";
    public static final String OFFLINE_ACCESS_TOKEN = "0";

    public static String generateOfflineUUID(String username) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes(StandardCharsets.UTF_8)).toString();
    }

    public static MinecraftAccount createOfflineAccount(Activity activity, String username) {
        String resolvedName = (username == null || username.isEmpty()) ? OFFLINE_USERNAME : username;
        MinecraftAccount acc = new MinecraftAccount();
        acc.username = resolvedName;
        acc.uuid = generateOfflineUUID(resolvedName);
        acc.accessToken = OFFLINE_ACCESS_TOKEN;
        acc.isDemoMode = false;
        acc.expiresOn = Long.MAX_VALUE;

        try {
            if (activity != null) {
                GsonUtils.objectToJsonFile(activity.getFilesDir() + "/accounts/" + acc.uuid + ".json", acc);
            }
        } catch (Exception e) {
            Logger.getInstance().appendToLog("Could not save offline account json: " + e);
        }

        return acc;
    }

    public static MinecraftAccount refreshAccount(Activity activity, String uuid) {
        MinecraftAccount acc = createOfflineAccount(activity, OFFLINE_USERNAME);
        if (uuid != null && !uuid.isEmpty()) {
            acc.uuid = uuid;
        }
        return acc;
    }

    public static void login(Activity activity) {
        Thread loginThread = new Thread(() -> {
            API.msaMessage = "";
            MinecraftAccount acc = createOfflineAccount(activity, OFFLINE_USERNAME);
            API.currentAcc = acc;
            API.profileName = acc.username;
            API.profileUUID = acc.uuid;
            API.isDemoMode = false;
            API.profileImage = null;
        });
        loginThread.start();
    }
}
