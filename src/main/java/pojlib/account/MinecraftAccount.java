package pojlib.account;

import android.app.Activity;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import pojlib.util.Constants;
import pojlib.util.GsonUtils;
import pojlib.util.Logger;

public class MinecraftAccount {
    public String accessToken = "0";
    public String uuid;
    public String username = "totemcec";
    public boolean isDemoMode = false;
    public long expiresOn = Long.MAX_VALUE;
    public String userType = "legacy";

    public static MinecraftAccount login(Activity activity, String gameDir, String msToken) throws IOException {
        String name = (msToken != null && !msToken.isEmpty() && !msToken.equals("0")) ? msToken : "totemcec";
        MinecraftAccount account = new MinecraftAccount();
        account.username = name;
        account.uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8)).toString();
        account.accessToken = "0";
        account.isDemoMode = false;
        account.expiresOn = Long.MAX_VALUE;

        if (gameDir != null && !gameDir.isEmpty()) {
            GsonUtils.objectToJsonFile(gameDir + "/" + account.uuid + ".json", account);
        }
        return account;
    }

    public static boolean removeAccount(Activity activity, String uuid) {
        File accountFile = new File(activity.getFilesDir() + "/accounts/" + uuid + ".json");
        File accountCache = new File(Constants.USER_HOME + "/cache_data");

        return accountFile.delete() && accountCache.delete();
    }

    //Try this before using login - the account will have been saved to disk if previously logged in
    public static MinecraftAccount load(String path, String uuid) {
        return GsonUtils.jsonFileToObject(path + "/" + uuid + ".json", MinecraftAccount.class);
    }

    public static String getSkinFaceUrl(MinecraftAccount account) {
        if (account.isDemoMode) {
            return Constants.MINOTAR_URL + "/helm/MHF_Steve";
        } else {
            try {
                return Constants.MINOTAR_URL + "/helm/" + account.uuid;
            } catch (NullPointerException e) {
                Logger.getInstance().appendToLog("Username likely not set! Please set your username at Minecraft.net and try again. | " + e);
                return null;
            }
        }
    }
}
