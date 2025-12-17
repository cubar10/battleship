package com.example.app_barcos;


import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;
import com.loopj.android.http.AsyncHttpResponseHandler;

import org.json.JSONException;
import org.json.JSONObject;

import cz.msebera.android.httpclient.Header;

public class LoginResponseHandler extends AsyncHttpResponseHandler {
    private final Context context;

    public LoginResponseHandler(Context context) {
        this.context = context;
    }

    @Override
    public void onSuccess(int httpCode, Header[] headers, byte[] responseBody) {

        String response = new String(responseBody);
        Log.d("LoginResponse", "HTTP " + httpCode + ": " + response);


        SessionManager sessionManager = new SessionManager(context);
        sessionManager.saveSessionToken(response);


        String loginDate = sessionManager.getLoginDate();



        Intent intent = new Intent(context, GameActivity.class);
        context.startActivity(intent);
        ((LoginActivity) context).finish();
    }

    @Override
    public void onFailure(int httpCode, Header[] headers, byte[] responseBody, Throwable error) {

        String response = responseBody != null ? new String(responseBody) : "No response";
        Log.e("LoginResponse", "HTTP " + httpCode + ": " + response, error);


        String errorMessage = "Error al iniciar sesión: ";


        if (httpCode == 400 && responseBody != null) {
            try {

                JSONObject jsonResponse = new JSONObject(new String(responseBody));
                String errorCode = jsonResponse.optString("code", "UNKNOWN_ERROR");


                switch (errorCode) {
                    case "INVALID_USERNAME":
                        errorMessage += "Usuario no válido.";
                        break;
                    case "INVALID_PASSWORD":
                        errorMessage += "Contraseña no valida.";
                        break;
                    case "INVALID_CREDENTIALS":
                        errorMessage += "Usuario o contraseña incorrectas.";
                        break;
                    default:
                        errorMessage += "Error desconocido.";
                        break;
                }
            } catch (JSONException e) {
                Log.e("LoginResponse", "Error al parsear la respuesta JSON.", e);
                errorMessage += "Error inesperado.";
            }
        } else {
            errorMessage += "Código HTTP " + httpCode;
        }


        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show();
    }

}

