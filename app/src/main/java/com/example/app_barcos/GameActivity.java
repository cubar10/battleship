package com.example.app_barcos;


import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color; // Importado para colores
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ListView;
import android.widget.Toast;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout; // IMPORTANTE: Nuevo import

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.JsonHttpResponseHandler;
import org.json.JSONArray;
import org.json.JSONObject;
import cz.msebera.android.httpclient.Header;


import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GameActivity extends AppCompatActivity {

    private EditText editText, editText1;
    private String userInput, userInput1;
    private GameAdapter gameAdapter, inactiveGameAdapter;
    private Rechazar rechazarinvitacion;
    private Aceptar aceptarinvitacion;

    // NUEVO: Variable para el SwipeRefreshLayout
    private SwipeRefreshLayout swipeRefreshLayout;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        // Configurar el Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Usar SessionManager para obtener el token y el username
        SessionManager sessionManager = new SessionManager(this);
        String sesion = sessionManager.getSession();
        String userid = sessionManager.extractUserIdFromSession(sesion);
        String token = sessionManager.extractTokenFromSession(sesion);

        // Inicializar las vistas
        editText = findViewById(R.id.editText);
        editText1 = findViewById(R.id.editText1);
        Button btnInvite = findViewById(R.id.btn_invite);
        Button btnPerfil = findViewById(R.id.btn_perfil);
        Button btnBuscar = findViewById(R.id.buscar);
        ListView listViewActiveGames = findViewById(R.id.listViewActiveGames);
        ListView listViewInactiveGames = findViewById(R.id.listViewInactiveGames);

        // Inicializar lógica de aceptar/rechazar
        rechazarinvitacion = new Rechazar();
        aceptarinvitacion = new Aceptar();

        // ---------------------------------------------------------------
        // NUEVO: Configuración del SwipeRefreshLayout
        // ---------------------------------------------------------------
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);

        // (Opcional) Color de la ruedita de carga (Azul oscuro para combinar)
        swipeRefreshLayout.setColorSchemeColors(Color.parseColor("#191970"));

        swipeRefreshLayout.setOnRefreshListener(() -> {
            // 1. Llamar a las funciones de cargar datos
            getActiveGames();
            getInactiveGames();

            // 2. Detener la animación después de un tiempo prudencial
            // (Simulamos 1.5 segundos para que de tiempo a que lleguen los datos)
            new Handler().postDelayed(() -> {
                if (swipeRefreshLayout.isRefreshing()) {
                    swipeRefreshLayout.setRefreshing(false);
                    Toast.makeText(GameActivity.this, "Listas actualizadas", Toast.LENGTH_SHORT).show();
                }
            }, 1500);
        });
        // ---------------------------------------------------------------


        // Configurar el adaptador para las partidas activas
        List<Game> initialGameList = new ArrayList<>();
        gameAdapter = new GameAdapter(this, initialGameList);
        listViewActiveGames.setAdapter(gameAdapter);

        List<Game> initialGameList1 = new ArrayList<>();
        inactiveGameAdapter = new GameAdapter(this, initialGameList1);
        listViewInactiveGames.setAdapter(inactiveGameAdapter);


        // Configurar el botón de invitar
        btnInvite.setOnClickListener(v -> {
            userInput = editText.getText().toString();
            if (userInput.isEmpty()) {
                Toast.makeText(GameActivity.this, "Por favor, ingresa un nombre de usuario", Toast.LENGTH_SHORT).show();
                return;
            }

            ChallengePlayer challengePlayer = new ChallengePlayer();
            challengePlayer.sendChallenge(GameActivity.this, userInput);

            // Actualizar listas tras invitar
            new Handler().postDelayed(() -> {
                getActiveGames();
                getInactiveGames();
            }, 500);

            Toast.makeText(GameActivity.this, "Desafío enviado a: " + userInput, Toast.LENGTH_SHORT).show();
        });

        // Configuración el botón de Mostrar perfil
        btnPerfil.setOnClickListener(v -> {
            RespuestaPerfil respuestaPerfil = new RespuestaPerfil();
            respuestaPerfil.RespuestaMiPerfil(GameActivity.this, userid, token);
        });

        // Para buscar por nombre de usuario
        btnBuscar.setOnClickListener(v ->{
            userInput1 = editText1.getText().toString();
            if (userInput1.isEmpty()) {
                Toast.makeText(GameActivity.this, "Por favor, ingresa un nombre de usuario", Toast.LENGTH_SHORT).show();
                return;
            }
            getActiveGames1();
        });

        // Cargar las partidas al iniciar la actividad
        getActiveGames();
        getInactiveGames();

        // --- EL BOTÓN BTNACTUALIZAR HA SIDO ELIMINADO ---
        // Toda su lógica ahora está arriba en swipeRefreshLayout.setOnRefreshListener


        // Cuando tocas algo de la lista activa:
        listViewActiveGames.setOnItemClickListener((parent, view, position, id) -> {
            Game selectedGame = gameAdapter.getItem(position);
            if (selectedGame != null) {
                switch (selectedGame.getState()) {
                    case "waiting":
                        if (selectedGame.isYourTurn()) {
                            String gameIdAsString = String.valueOf(selectedGame.getId());
                            new AlertDialog.Builder(this)
                                    .setTitle(selectedGame.getEnemy().getUsername() + " te ha invitado a jugar.")
                                    .setMessage("¿Quieres Aceptarla o Rechazar?")
                                    .setPositiveButton("Aceptarla", (dialog, which) -> {
                                        aceptarinvitacion.AceptarInvitacion(this, gameIdAsString, token);
                                        new Handler().postDelayed(() -> {
                                            getActiveGames();
                                            getInactiveGames();
                                        }, 1000);
                                    })
                                    .setNegativeButton("Rechazar", (dialog, which) -> {
                                        rechazarinvitacion.rechazarJuego(this, gameIdAsString, token);
                                        new Handler().postDelayed(() -> {
                                            getActiveGames();
                                            getInactiveGames();
                                        }, 1000);
                                    })
                                    .show();
                        }
                        else{
                            Toast.makeText(this, "Tienes que esperar que acepte tu rival", Toast.LENGTH_SHORT).show();
                        }
                        break;
                    case "placing":
                        if(selectedGame.isYourTurn()){
                            String gameIdAsString = String.valueOf(selectedGame.getId());
                            Intent intent = new Intent(GameActivity.this, MainActivityBarcos.class);
                            intent.putExtra("GAME_ID", gameIdAsString);
                            startActivity(intent);
                            new Handler().postDelayed(() -> {
                                getActiveGames();
                                getInactiveGames();
                            }, 500);
                        }
                        else{
                            Toast.makeText(this, "Ya has colocado tus barcos espera a que tu rival los coloque para empezar la partida.", Toast.LENGTH_SHORT).show();
                        }
                        break;
                    case "started":
                        String Enemy = String.valueOf(selectedGame.getEnemy().getId());
                        String gameID = String.valueOf(selectedGame.getId());
                        Intent intent1 = new Intent(GameActivity.this, Tablero.class);

                        if(!selectedGame.isYourTurn()){
                            String disparo = "Y";
                            intent1.putExtra("EnemyID", Enemy);
                            intent1.putExtra("token", token);
                            intent1.putExtra("gameid", gameID);
                            intent1.putExtra("disparo", disparo);
                            startActivity(intent1);
                        }
                        else{
                            String disparo = "Y";
                            intent1.putExtra("disparo", disparo);
                            intent1.putExtra("EnemyID", Enemy);
                            intent1.putExtra("token", token);
                            intent1.putExtra("gameid", gameID);
                            startActivity(intent1);
                        }

                        new Handler().postDelayed(() -> {
                            getActiveGames();
                            getInactiveGames();
                        }, 500);
                        break;
                    default:
                        Toast.makeText(this, "No has seleccionado una casilla correcta.", Toast.LENGTH_SHORT).show();
                        break;
                }
            }
        });

        listViewInactiveGames.setOnItemClickListener((parent, view, position, id) -> {
            Game selectedGame1 = inactiveGameAdapter.getItem(position);
            if (selectedGame1 != null) {
                switch (selectedGame1.getState()) {
                    case "cancelled":
                        Toast.makeText(this, "No puedes ver la partida ya que no se ha jugado, está cancelada", Toast.LENGTH_SHORT).show();
                        break;
                    case "finished":
                        String Enemy = String.valueOf(selectedGame1.getEnemy().getId());
                        String gameID = String.valueOf(selectedGame1.getId());
                        Intent intent1 = new Intent(GameActivity.this, Tablero.class);
                        String disparo = "N";
                        intent1.putExtra("EnemyID", Enemy);
                        intent1.putExtra("token", token);
                        intent1.putExtra("gameid", gameID);
                        intent1.putExtra("disparo", disparo);
                        startActivity(intent1);
                        new Handler().postDelayed(() -> {
                            getActiveGames();
                            getInactiveGames();
                        }, 500);
                    default:
                        break;
                }
            }
        });
    }

    private void getActiveGames() {
        SessionManager sessionManager = new SessionManager(this);
        String sessionToken = sessionManager.getSession();
        String token = sessionManager.extractTokenFromSession(sessionToken);

        if (token == null) {
            Toast.makeText(this, "Token no válido", Toast.LENGTH_SHORT).show();
            // Si el token falla, asegurarnos de detener el refresh si está activo
            if(swipeRefreshLayout != null && swipeRefreshLayout.isRefreshing()) {
                swipeRefreshLayout.setRefreshing(false);
            }
            return;
        }

        AsyncHttpClient client = new AsyncHttpClient();
        client.addHeader("X-Authentication", token);

        client.get(this, "https://api.battleship.tatai.es/v2/game/active", new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                super.onSuccess(statusCode, headers, response);
                try {
                    JSONArray gamesArray = response.getJSONArray("games");
                    Log.d("ActiveGames", "Juegos Activos: " + gamesArray);

                    Gson gson = new Gson();
                    Type gameListType = new TypeToken<List<Game>>() {}.getType();
                    List<Game> gamesList_Active = gson.fromJson(gamesArray.toString(), gameListType);

                    SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    String gamesJsonStringActive = gson.toJson(gamesList_Active);
                    editor.putString("activeGamesArray", gamesJsonStringActive);
                    editor.apply();

                    gameAdapter.updateGames(gamesList_Active);

                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(GameActivity.this, "Error al procesar los juegos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                Toast.makeText(GameActivity.this, "Error al obtener las partidas activas", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void getActiveGames1() {
        SessionManager sessionManager = new SessionManager(this);
        String sessionToken = sessionManager.getSession();
        String token = sessionManager.extractTokenFromSession(sessionToken);

        if (token == null) {
            Toast.makeText(this, "Token no válido", Toast.LENGTH_SHORT).show();
            return;
        }

        AsyncHttpClient client = new AsyncHttpClient();
        client.addHeader("X-Authentication", token);

        client.get(this, "https://api.battleship.tatai.es/v2/game/active", new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                super.onSuccess(statusCode, headers, response);
                try {
                    JSONArray gamesArray = response.getJSONArray("games");
                    Gson gson = new Gson();
                    Type gameListType = new TypeToken<List<Game>>() {}.getType();
                    List<Game> gamesList_Active = gson.fromJson(gamesArray.toString(), gameListType);
                    List<Game> List = new ArrayList<>();
                    for(Game games : gamesList_Active){
                        if (Objects.equals(games.getEnemy().getUsername(), userInput1)){
                            List.add(games);
                        }
                    }
                    gameAdapter.updateGames(List);

                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(GameActivity.this, "Error al procesar los juegos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                Toast.makeText(GameActivity.this, "Error al obtener las partidas activas", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void getInactiveGames() {
        SessionManager sessionManager = new SessionManager(this);
        String sessionToken = sessionManager.getSession();
        String token = sessionManager.extractTokenFromSession(sessionToken);

        if (token == null) {
            Toast.makeText(this, "Token no válido", Toast.LENGTH_SHORT).show();
            // Si falla, detener animación
            if(swipeRefreshLayout != null && swipeRefreshLayout.isRefreshing()) {
                swipeRefreshLayout.setRefreshing(false);
            }
            return;
        }

        AsyncHttpClient client = new AsyncHttpClient();
        client.addHeader("X-Authentication", token);

        client.get(this, "https://api.battleship.tatai.es/v2/game/inactive", new JsonHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                super.onSuccess(statusCode, headers, response);
                try {
                    JSONArray gamesArray = response.getJSONArray("games");
                    Log.d("InActiveGames", "Juegos Inactivos: " + gamesArray);

                    Gson gson = new Gson();
                    Type gameListType = new TypeToken<List<Game>>() {}.getType();
                    List<Game> gamesList_Inactive = gson.fromJson(gamesArray.toString(), gameListType);

                    SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    String gamesJsonStringInactive = gson.toJson(gamesList_Inactive);
                    editor.putString("inactiveGamesArray", gamesJsonStringInactive);
                    editor.apply();

                    inactiveGameAdapter.updateGames(gamesList_Inactive);
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(GameActivity.this, "Error al procesar los juegos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                super.onFailure(statusCode, headers, throwable, errorResponse);
                Toast.makeText(GameActivity.this, "Error al obtener las partidas inactivas", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_game, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        LogoutResponseHandler logoutHandler = new LogoutResponseHandler(this);
        logoutHandler.logout();
        SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove("activeGamesArray");
        editor.remove("inactiveGamesArray");
        editor.remove("sessionToken");
        editor.apply();
        finish();
    }
}
