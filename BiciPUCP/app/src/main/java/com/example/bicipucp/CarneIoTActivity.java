package com.example.bicipucp;

import android.net.Uri;
import android.os.Bundle;
import android.webkit.MimeTypeMap;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.bicipucp.databinding.ActivityCarneIotBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.io.File;
import java.security.MessageDigest;

public class CarneIoTActivity extends AppCompatActivity {

    private ActivityCarneIotBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    
    private String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCarneIotBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Mi Carné IoT");
        }

        if (mAuth.getCurrentUser() != null) {
            uid = mAuth.getCurrentUser().getUid();
            cargarDatosUsuario();
        }

        ActivityResultLauncher<PickVisualMediaRequest> pickMedia =
                registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                    if (uri != null) {
                        subirFoto(uri);
                    }
                });

        binding.btnSubirFoto.setOnClickListener(v -> {
            pickMedia.launch(new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build());
        });
    }

    private void cargarDatosUsuario() {
        db.collection("usuarios_bicipucp").document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String nombre = documentSnapshot.getString("nombre");
                        String codigo = documentSnapshot.getString("codigo");
                        String fotoUrl = documentSnapshot.getString("foto_url");

                        binding.tvNombre.setText(nombre != null ? nombre : "N/A");
                        binding.tvCodigo.setText(codigo != null ? codigo : "N/A");

                        if (fotoUrl != null && !fotoUrl.isEmpty()) {
                            binding.tvUrlStorage.setText(fotoUrl);
                            Glide.with(this).load(fotoUrl).into(binding.imgFoto);
                        }
                    }
                });
    }

    private void subirFoto(Uri uri) {
        Toast.makeText(this, "Subiendo foto...", Toast.LENGTH_SHORT).show();
        binding.btnSubirFoto.setEnabled(false);

        StorageReference credencialesRef = storage.getReference().child("credenciales_bicipucp/" + uid + ".jpg");

        credencialesRef.putFile(uri)
                .addOnSuccessListener(taskSnapshot -> {
                    credencialesRef.getDownloadUrl().addOnSuccessListener(downloadUri -> {
                        String url = downloadUri.toString();
                        
                        // Guardar en Firestore
                        db.collection("usuarios_bicipucp").document(uid)
                                .update("foto_url", url)
                                .addOnSuccessListener(aVoid -> {
                                    binding.tvUrlStorage.setText(url);
                                    Glide.with(this).load(url).into(binding.imgFoto);
                                    Toast.makeText(this, "Foto actualizada correctamente", Toast.LENGTH_LONG).show();
                                    binding.btnSubirFoto.setEnabled(true);
                                });
                    });
                })
                .addOnFailureListener(e -> {
                    e.printStackTrace();
                    Toast.makeText(this, "Error al subir la foto", Toast.LENGTH_SHORT).show();
                    binding.btnSubirFoto.setEnabled(true);
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
