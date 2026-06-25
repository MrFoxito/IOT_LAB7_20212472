package com.example.bicipucp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bicipucp.api.OrquestadorApi;
import com.example.bicipucp.api.RetrofitClient;
import com.example.bicipucp.databinding.ActivityRegisterBinding;
import com.example.bicipucp.dto.RespuestaAprobada;
import com.example.bicipucp.dto.RespuestaError;
import com.example.bicipucp.dto.SolicitudDesbloqueo;
import com.example.bicipucp.dto.UsuarioBici;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private OrquestadorApi orquestadorApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        orquestadorApi = RetrofitClient.getRetrofitInstance().create(OrquestadorApi.class);

        binding.btnRegistrar.setOnClickListener(v -> realizarRegistro());
    }

    private void realizarRegistro() {
        String nombre = binding.etNombre.getText().toString().trim();
        String correo = binding.etCorreo.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String codigo = binding.etCodigo.getText().toString().trim();
        String pin = binding.etPin.getText().toString().trim();

        if (correo.isEmpty() || password.isEmpty() || codigo.isEmpty() || pin.isEmpty()) {
            Toast.makeText(this, "Debe completar los campos obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!correo.endsWith("@pucp.edu.pe") && !correo.endsWith("@pucp.pe")) {
            Toast.makeText(this, "Debe usar un correo institucional (@pucp.edu.pe o @pucp.pe)", Toast.LENGTH_SHORT).show();
            return;
        }

        // Mostrar progress bar y deshabilitar boton
        binding.btnRegistrar.setEnabled(false);
        binding.layoutLoading.setVisibility(View.VISIBLE);

        SolicitudDesbloqueo solicitud = new SolicitudDesbloqueo(codigo, pin);

        orquestadorApi.solicitarDesbloqueo(solicitud).enqueue(new Callback<RespuestaAprobada>() {
            @Override
            public void onResponse(Call<RespuestaAprobada> call, Response<RespuestaAprobada> response) {
                if (response.isSuccessful() && response.body() != null) {
                    RespuestaAprobada r = response.body();
                    // Registro exitoso en Spring Boot -> Registrar en Firebase
                    registrarEnFirebase(nombre, correo, password, codigo, pin, r);
                } else {
                    binding.btnRegistrar.setEnabled(true);
                    binding.layoutLoading.setVisibility(View.GONE);
                    try {
                        String errorBody = response.errorBody().string();
                        RespuestaError error = new Gson().fromJson(errorBody, RespuestaError.class);
                        Toast.makeText(RegisterActivity.this, error.getMensaje(), Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        Toast.makeText(RegisterActivity.this, "Error de validación", Toast.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<RespuestaAprobada> call, Throwable t) {
                binding.btnRegistrar.setEnabled(true);
                binding.layoutLoading.setVisibility(View.GONE);
                Toast.makeText(RegisterActivity.this, "Error de red al conectar con el servidor", Toast.LENGTH_LONG).show();
                Log.e("msg-test", "Error HTTP", t);
            }
        });
    }

    private void registrarEnFirebase(String nombre, String correo, String password, String codigo, String pin, RespuestaAprobada r) {
        mAuth.createUserWithEmailAndPassword(correo, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        String uid = mAuth.getCurrentUser().getUid();
                        UsuarioBici usuario = new UsuarioBici(
                                nombre, correo, codigo, pin, r.getStatus(),
                                r.getIot_auth_token(), r.getDesbloqueo_expira_en(), System.currentTimeMillis()
                        );

                        db.collection("usuarios_bicipucp").document(uid)
                                .set(usuario)
                                .addOnSuccessListener(aVoid -> {
                                    binding.layoutLoading.setVisibility(View.GONE);
                                    startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    binding.btnRegistrar.setEnabled(true);
                                    binding.layoutLoading.setVisibility(View.GONE);
                                    Toast.makeText(this, "Error al guardar perfil", Toast.LENGTH_SHORT).show();
                                });
                    } else {
                        binding.btnRegistrar.setEnabled(true);
                        binding.layoutLoading.setVisibility(View.GONE);
                        Toast.makeText(this, "Fallo al registrar usuario en Firebase", Toast.LENGTH_LONG).show();
                    }
                });
    }
}
