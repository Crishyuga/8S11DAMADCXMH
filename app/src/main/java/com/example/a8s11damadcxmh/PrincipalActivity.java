package com.example.a8s11damadcxmh;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class PrincipalActivity extends AppCompatActivity {

    ArrayList<String> datos;
    EditText txtnombre, txtedad, txtcorreo;
    GridView gvDatos;
    ArrayAdapter<String> adapter;
    int posicionSeleccionada = -1;


    private Handler handler = new Handler();
    private Runnable bloqueoCamposRunnable;
    private static final int TIEMPO_INACTIVIDAD = 30000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_principal);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        txtnombre = findViewById(R.id.txtnombre);
        txtedad = findViewById(R.id.txtedad);
        txtcorreo = findViewById(R.id.txtcorreo);
        gvDatos = findViewById(R.id.Gdatos);


        habilitarCampos(false);


        txt info = new txt();
        datos = info.LeerArchivo(this);

        if (datos.size() > 0) {
            Toast.makeText(this, "Hay" + " " + (datos.size() / 4) + " registros", Toast.LENGTH_SHORT).show();
        } else {
            datos = new ArrayList<>();
            Toast.makeText(this, "No hay datos", Toast.LENGTH_SHORT).show();
        }


        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, datos);
        gvDatos.setAdapter(adapter);


        gvDatos.setOnItemClickListener((parent, view, position, id) -> {
            reiniciarContadorInactividad();

            if (position < 3) {
                Toast.makeText(PrincipalActivity.this, "Opcion invalida", Toast.LENGTH_SHORT).show();
                return;
            }

            if (position % 3 == 0) {
                posicionSeleccionada = position;
                txtnombre.setText(datos.get(position));
                txtedad.setText(datos.get(position + 1));
                txtcorreo.setText(datos.get(position + 2));
            } else {
                Toast.makeText(this, "Selecciona un nombre", Toast.LENGTH_SHORT).show();
            }
        });


        bloqueoCamposRunnable = () -> {
            habilitarCampos(false);
            limpiarCampos();
            Toast.makeText(this, "Demasiado tiempo de espera", Toast.LENGTH_SHORT).show();
        };


        reiniciarContadorInactividad();
    }


    public void btnnuevo(View v) {
        reiniciarContadorInactividad();
        limpiarCampos();
        posicionSeleccionada = -1;

        habilitarCampos(true);
        txtnombre.requestFocus();
    }


    public void btnguardar(View v) {
        reiniciarContadorInactividad();

        String nombre = txtnombre.getText().toString().trim();
        String edad = txtedad.getText().toString().trim();
        String correo = txtcorreo.getText().toString().trim();


        if (nombre.isEmpty() || edad.isEmpty() || correo.isEmpty()) {
            Toast.makeText(this, "Porfavor llena todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }


        try {
            Integer.parseInt(edad);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Dato invalido", Toast.LENGTH_SHORT).show();
            return;
        }


        if (!(correo.endsWith("@gmail.com") || correo.endsWith("@hotmail.com") ||
                correo.endsWith("@yahoo.com") || correo.endsWith("@outlook.com") || correo.endsWith(" "))) {
            Toast.makeText(this, "Ingrese un correo valido", Toast.LENGTH_SHORT).show();
            return;
        }

        if (posicionSeleccionada >= 0) {

            datos.set(posicionSeleccionada, nombre);
            datos.set(posicionSeleccionada + 1, edad);
            datos.set(posicionSeleccionada + 2, correo);

            actualizarArchivo();
            actualizarGrid();
            Toast.makeText(this, "Datos actualizados", Toast.LENGTH_SHORT).show();

        } else {

            datos.add(nombre);
            datos.add(edad);
            datos.add(correo);

            actualizarArchivo();
            actualizarGrid();
            Toast.makeText(this, "Datos Guardados", Toast.LENGTH_SHORT).show();
        }

        habilitarCampos(false);
        limpiarCampos();
        posicionSeleccionada = -1;
    }


    public void btnedita(View v) {
        reiniciarContadorInactividad();

        if (posicionSeleccionada >= 0) {
            habilitarCampos(true);
            txtnombre.requestFocus();
        } else {
            Toast.makeText(this, "Selecciona un nombre", Toast.LENGTH_SHORT).show();
        }
    }


    public void btnborrar(View v) {
        reiniciarContadorInactividad();

        if (posicionSeleccionada >= 0) {
            datos.remove(posicionSeleccionada);
            datos.remove(posicionSeleccionada);
            datos.remove(posicionSeleccionada);

            actualizarArchivo();
            actualizarGrid();

            limpiarCampos();
            posicionSeleccionada = -1;

            Toast.makeText(this, "Datos Eliminados", Toast.LENGTH_SHORT).show();

            habilitarCampos(false);
        } else {
            Toast.makeText(this, "Selecciona un nombre", Toast.LENGTH_SHORT).show();
        }
    }


    private void habilitarCampos(boolean estado) {
        txtnombre.setEnabled(estado);
        txtedad.setEnabled(estado);
        txtcorreo.setEnabled(estado);
    }

        private void limpiarCampos() {
        txtnombre.setText("");
        txtedad.setText("");
        txtcorreo.setText("");
    }

    private void actualizarArchivo() {
        txt info = new txt();
        info.EscribeArchivo(this, datos);
    }

    private void actualizarGrid() {
        adapter.notifyDataSetChanged();
    }


    private void reiniciarContadorInactividad() {
        handler.removeCallbacks(bloqueoCamposRunnable);
        handler.postDelayed(bloqueoCamposRunnable, TIEMPO_INACTIVIDAD);
    }
};