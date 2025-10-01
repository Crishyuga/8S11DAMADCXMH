package com.example.a8s11damadcxmh;
import android.app.Activity;
import android.content.Context;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;

public class txt {

    private final String NomArch = "Datos.txt";
    private final String[] CABECERAS = {"Nombre", "Edad", "Correo"};


    public ArrayList<String> LeerArchivo(Context ctx) {
        ArrayList<String> datos = new ArrayList<>();


        for (String cabecera : CABECERAS) {
            datos.add(cabecera);
        }

        try {
            InputStreamReader archivo = new InputStreamReader(ctx.openFileInput(NomArch));
            BufferedReader br = new BufferedReader(archivo);

            String linea;
            while ((linea = br.readLine()) != null) {
                datos.add(linea);
            }

            br.close();
            archivo.close();

        } catch (IOException ex) {

            return datos;
        }

        return datos;
    }


    public boolean EscribeArchivo(Context ctx, ArrayList<String> Datos) {
        try {
            OutputStreamWriter archivo = new OutputStreamWriter(
                    ctx.openFileOutput(NomArch, Activity.MODE_PRIVATE)
            );

            for (String dato : Datos) {

                if (dato.equals("Nombre") || dato.equals("Edad") || dato.equals("Correo")) {
                    continue;
                }
                archivo.write(dato + "\n");
            }

            archivo.flush();
            archivo.close();

        } catch (IOException ex) {
            ex.printStackTrace();
            return false;
        }
        return true;
    }
}