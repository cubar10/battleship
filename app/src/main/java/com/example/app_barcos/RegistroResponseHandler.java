package com.example.app_barcos;


import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;
import com.loopj.android.http.AsyncHttpResponseHandler;

import org.json.JSONException;
import org.json.JSONObject;

import cz.msebera.android.httpclient.Header;

public class RegistroResponseHandler extends AsyncHttpResponseHandler {

    private Context context;


    public RegistroResponseHandler(Context context) {
        this.context = context;
    }

    @Override
    public void onSuccess(int httpCode, Header[] headers, byte[] responseBody) {

        String response = new String(responseBody);


        SessionManager sessionManager = new SessionManager(context);
        sessionManager.saveSessionToken(response);





        Toast.makeText(context, "Registro exitoso", Toast.LENGTH_SHORT).show();


        Intent intent = new Intent(context, GameActivity.class);
        context.startActivity(intent);


        if (context instanceof RegistroActivity) {
            ((RegistroActivity) context).finish();
        }
    }

    @Override
    public void onFailure(int httpCode, Header[] headers, byte[] responseBody, Throwable error) {

        String response = responseBody != null ? new String(responseBody) : "Error desconocido";
        Log.e("RegisterResponse", "HTTP " + httpCode + ": " + response, error);


        String errorMessage = "Fallo en el registro: ";


        if (httpCode == 400 && responseBody != null) {
            try {

                JSONObject jsonResponse = new JSONObject(new String(responseBody));
                String errorCode = jsonResponse.optString("code", "UNKNOWN_ERROR");


                switch (errorCode) {
                    case "INVALID_USERNAME":
                        errorMessage += "Usuario no válido.";
                        break;
                    case "INVALID_PASSWORD":
                        errorMessage += "Contraseña no válida.";
                        break;
                    case "USERNAME_NOT_AVAILABLE":
                        errorMessage += "Nombre de usuario ya existente.";
                        break;
                    default:
                        errorMessage += "Error desconocido.";
                        break;
                }
            } catch (JSONException e) {
                Log.e("RegisterResponse", "Error al parsear la respuesta JSON.", e);
                errorMessage += "Error inesperado.";
            }
        } else {
            errorMessage += "Código HTTP " + httpCode;
        }


        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show();
    }

}

