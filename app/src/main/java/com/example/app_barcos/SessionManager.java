package com.example.app_barcos;


import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SessionManager {
    private static final String PREF_NAME = "SessionPrefs";
    private static final String KEY_LOGIN_DATE = "login_date";
    private static final String KEY_TOKEN = "session_token";
    private final SharedPreferences sharedPreferences;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }


    public void saveSessionToken(String token) {

        editor.putString(KEY_TOKEN, token);


        String currentDateTime = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        editor.putString(KEY_LOGIN_DATE, currentDateTime);


        editor.commit();
    }


    public String getLoginDate() {
        return sharedPreferences.getString(KEY_LOGIN_DATE, null);
    }


    public String getSession() {
        return sharedPreferences.getString(KEY_TOKEN, null);
    }


    public void clearSession() {
        editor.remove(KEY_TOKEN);
        editor.commit();
    }


    public boolean isSessionActive() {
        return getSession() != null;
    }


    public String extractUserIdFromSession(String sessionToken) {
        try {

            JSONObject jsonResponse = new JSONObject(sessionToken);

            JSONObject user = jsonResponse.getJSONObject("user");
            return user.getString("id");
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }


    public String extractUsernameFromSession(String sessionToken) {
        try {

            JSONObject jsonResponse = new JSONObject(sessionToken);

            JSONObject user = jsonResponse.getJSONObject("user");
            return user.getString("username");
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }


    public String extractTokenFromSession(String sessionToken) {
        try {

            JSONObject jsonResponse = new JSONObject(sessionToken);

            JSONObject session = jsonResponse.getJSONObject("session");
            return session.getString("token");
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }


    public String extractValidUntilFromSession(String sessionToken) {
        try {

            JSONObject jsonResponse = new JSONObject(sessionToken);

            JSONObject session = jsonResponse.getJSONObject("session");
            return session.getString("valid_until");
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }

}
