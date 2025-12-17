package com.example.app_barcos;


import android.content.Context;
import android.content.Intent;
import android.widget.Toast;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;
import cz.msebera.android.httpclient.Header;
import cz.msebera.android.httpclient.entity.StringEntity;

public class LogoutResponseHandler extends AsyncHttpResponseHandler {

    private Context context;

    public LogoutResponseHandler(Context context) {
        this.context = context;
    }


    public void logout() {


        SessionManager sessionManager = new SessionManager(context);
        String sessionToken = sessionManager.getSession();

        if (sessionToken == null) {
            Toast.makeText(context, "No hay token de sesión", Toast.LENGTH_SHORT).show();
            return;
        }


        String token = sessionManager.extractTokenFromSession(sessionToken);

        if (token == null) {
            Toast.makeText(context, "Token no válido", Toast.LENGTH_SHORT).show();
            return;
        }


        AsyncHttpClient client = new AsyncHttpClient();
        client.addHeader("X-Authentication", token);


        StringEntity entity = new StringEntity("", "UTF-8");


        client.delete(context, "https://api.battleship.tatai.es/v2/session", entity, "application/json", this);


        sessionManager.clearSession();
    }

    @Override
    public void onSuccess(int httpCode, Header[] headers, byte[] responseBody) {

        Toast.makeText(context, "Sesión cerrada correctamente", Toast.LENGTH_SHORT).show();


        Intent intent = new Intent(context, MainActivity.class);
        context.startActivity(intent);
    }

    @Override
    public void onFailure(int httpCode, Header[] headers, byte[] responseBody, Throwable error) {

        Toast.makeText(context, "Error al cerrar sesión", Toast.LENGTH_SHORT).show();
    }
}

