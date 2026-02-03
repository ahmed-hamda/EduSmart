package com.example.resume;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private EditText edtName, edtEmail, edtPassword, edtConfirm;
    private Button btnRegister;
    private ProgressBar progressBar;
    private TextView txtGoLogin;

    private ApiService apiService;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        edtName = findViewById(R.id.edtRegName);
        edtEmail = findViewById(R.id.edtRegEmail);
        edtPassword = findViewById(R.id.edtRegPassword);
        edtConfirm = findViewById(R.id.edtRegConfirm);
        btnRegister = findViewById(R.id.btnRegister);
        progressBar = findViewById(R.id.progressReg);
        txtGoLogin = findViewById(R.id.txtGoLogin);

        apiService = ApiClient.getClient(this).create(ApiService.class);
        tokenManager = new TokenManager(this);

        btnRegister.setOnClickListener(v -> doRegister());
        txtGoLogin.setOnClickListener(v -> finish()); // revient au login
    }

    private void doRegister() {
        String nom = edtName.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String confirm = edtConfirm.getText().toString().trim();

        if (nom.isEmpty()) {
            edtName.setError("Nom obligatoire");
            return;
        }
        if (email.isEmpty()) {
            edtEmail.setError("Email obligatoire");
            return;
        }
        if (password.isEmpty()) {
            edtPassword.setError("Mot de passe obligatoire");
            return;
        }
        if (!password.equals(confirm)) {
            edtConfirm.setError("Les mots de passe ne correspondent pas");
            return;
        }

        setLoading(true);

        RegisterRequest req = new RegisterRequest(nom, email, password, "etudiant");
        apiService.register(req).enqueue(new Callback<RegisterResponse>() {
            @Override
            public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                setLoading(false);

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(RegisterActivity.this,
                            "Erreur inscription (" + response.code() + ")",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                RegisterResponse body = response.body();
                // Option : stocker directement le token si tu veux être connecté automatiquement
                if (body.getAccessToken() != null && !body.getAccessToken().isEmpty()) {
                    tokenManager.saveToken(body.getAccessToken());
                }

                Toast.makeText(RegisterActivity.this,
                        "Compte créé, vous pouvez vous connecter",
                        Toast.LENGTH_LONG).show();

                // Retour à l'écran de login
                finish();
            }

            @Override
            public void onFailure(Call<RegisterResponse> call, Throwable t) {
                setLoading(false);
                Toast.makeText(RegisterActivity.this,
                        "Erreur réseau : " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!loading);
        edtName.setEnabled(!loading);
        edtEmail.setEnabled(!loading);
        edtPassword.setEnabled(!loading);
        edtConfirm.setEnabled(!loading);
    }
}
