package com.example.bicipucp;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bicipucp.api.OrquestadorApi;
import com.example.bicipucp.api.RetrofitClient;
import com.example.bicipucp.databinding.ActivityMainBinding;
import com.example.bicipucp.dto.RespuestaAprobada;
import com.example.bicipucp.dto.SolicitudDesbloqueo;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private OrquestadorApi orquestadorApi;

    private CountDownTimer countDownTimer;
    private String codigoPUCP; // Para guardarlo localmente y re-enviar
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        orquestadorApi = RetrofitClient.getRetrofitInstance().create(OrquestadorApi.class);

        setTitle("BiciPUCP");

        binding.btnNuevoDesbloqueo.setOnClickListener(v -> solicitarNuevoDesbloqueo());

        leerEstadoFirebase();
    }

    private void leerEstadoFirebase() {
        if (mAuth.getCurrentUser() == null) return;
        
        db.collection("usuarios_bicipucp").document(mAuth.getCurrentUser().getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Long timestampMillis = documentSnapshot.getLong("timestamp_millis");
                        codigoPUCP = documentSnapshot.getString("codigo");

                        if (timestampMillis != null && timestampMillis > 0) {
                            long segundosPasados = (System.currentTimeMillis() - timestampMillis) / 1000;
                            long segundosRestantes = 120 - segundosPasados;
                            if (segundosRestantes > 0) {
                                iniciarEstadoActivo(segundosRestantes);
                            } else {
                                iniciarEstadoExpirado();
                            }
                        } else {
                            iniciarEstadoExpirado();
                        }
                    }
                });
    }

    private void iniciarEstadoActivo(long segundosRestantes) {
        binding.cardActivo.setVisibility(View.VISIBLE);
        binding.cardExpirado.setVisibility(View.GONE);

        if (countDownTimer != null) countDownTimer.cancel();

        countDownTimer = new CountDownTimer(segundosRestantes * 1000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                binding.tvCountdownActivo.setText((millisUntilFinished / 1000) + "s");
            }

            @Override
            public void onFinish() {
                iniciarEstadoExpirado();
            }
        }.start();
    }

    private void iniciarEstadoExpirado() {
        if (countDownTimer != null) countDownTimer.cancel();
        binding.cardActivo.setVisibility(View.GONE);
        binding.cardExpirado.setVisibility(View.VISIBLE);
    }

    private void solicitarNuevoDesbloqueo() {
        // Pedir PIN mediante un AlertDialog
        EditText etPin = new EditText(this);
        etPin.setHint("Ingrese PIN de 4 dígitos");
        etPin.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Solicitar Desbloqueo")
                .setMessage("Ingrese su PIN de candado IoT:")
                .setView(etPin)
                .setPositiveButton("Enviar", (dialog, which) -> {
                    String pin = etPin.getText().toString();
                    if(pin.length() == 4) {
                        ejecutarLlamadaHttp(pin);
                    } else {
                        Toast.makeText(this, "PIN inválido", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void ejecutarLlamadaHttp(String pin) {
        SolicitudDesbloqueo solicitud = new SolicitudDesbloqueo(codigoPUCP, pin);
        orquestadorApi.solicitarDesbloqueo(solicitud).enqueue(new Callback<RespuestaAprobada>() {
            @Override
            public void onResponse(Call<RespuestaAprobada> call, Response<RespuestaAprobada> response) {
                if (response.isSuccessful() && response.body() != null) {
                    RespuestaAprobada r = response.body();
                    // Actualizar Firestore con timestamp del celular
                    db.collection("usuarios_bicipucp").document(mAuth.getCurrentUser().getUid())
                            .update("timestamp_millis", System.currentTimeMillis(),
                                    "iot_auth_token", r.getIot_auth_token())
                            .addOnSuccessListener(aVoid -> leerEstadoFirebase());
                } else {
                    Toast.makeText(MainActivity.this, "Rechazado por servidor", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<RespuestaAprobada> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error de red", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_carne) {
            startActivity(new Intent(this, CarneIoTActivity.class));
            return true;
        } else if (item.getItemId() == R.id.menu_logout) {
            mAuth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}
