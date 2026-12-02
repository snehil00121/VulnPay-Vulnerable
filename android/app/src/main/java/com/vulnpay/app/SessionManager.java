package com.vulnpay.app;
import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREFS_NAME = "vulnpay_prefs";
    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    
    private final SharedPreferences prefs;

    public SessionManager(Context context){
        this.prefs = context.getApplicationContext()
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(String token,long userId,String username){
        prefs.edit()
            .putString(KEY_TOKEN,token)
            .putLong(KEY_USER_ID,userId)
            .putString(KEY_USERNAME,username)
            .apply();
    }

    public String getToken(){
        return prefs.getString(KEY_TOKEN,null);
    }

    public long getUserId(){
        return prefs.getLong(KEY_USER_ID,-1L);
    }

    public String getUsername(){
        return prefs.getString(KEY_USERNAME,null);
    }

    public boolean isLoggedIn(){
        String token = getToken();
        return token!= null && !token.trim().isEmpty();
    }

    public void clearSession(){
        prefs.edit().clear().apply();
    }
}
