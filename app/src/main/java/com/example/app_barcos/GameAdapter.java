package com.example.app_barcos;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;


public class GameAdapter extends ArrayAdapter<Game> {
    public GameAdapter(Context context, List<Game> games) {
        super(context, 0, games);
    }

    public void updateGames(List<Game> games) {
        clear();
        addAll(games);
        notifyDataSetChanged();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_game, parent, false);
        }

        // Obtener el objeto Game en la posición actual
        Game game = getItem(position);


        // Referenciar los elementos del layout
        TextView textViewChallenge = convertView.findViewById(R.id.textViewChallenge);
        TextView textViewStatus = convertView.findViewById(R.id.textViewStatus);

        // Asignar valores a los elementos del layout
        String challenge =game.getEnemy().getUsername();
        String status = game.getState();
        if(game.getState().equals("placing")){
            if (game.isYourTurn()){
                status = "Coloca tus barcos";
            }
            else{
                status = "Tu rival debe colocar los barocs";
            }

        } else if (game.getState().equals("started")) {
            if (game.isYourTurn()){
                status = "Tu turno";
            }
            else{
                status = "Tu rival debe disparar";
            }

        } else if (game.getState().equals("waiting")) {
            if (game.isYourTurn()){
                status = "Invitacion de tu rival ";
            }
            else{
                status = "Esperando que tu rival acepte";
            }
        } else if (game.getState().equals("cancelled")) {
            status = "Invitacion cancelada";
        }else{
            status = "Partida acabada";

        }


        textViewChallenge.setText(challenge);
        textViewStatus.setText(status);


        return convertView;
    }
}

