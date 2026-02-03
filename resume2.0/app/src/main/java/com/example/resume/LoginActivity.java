package com.example.resume;

import android.content.Intent;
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

public class LoginActivity extends AppCompatActivity {

    private EditText edtEmail, edtPassword;
    private Button btnLogin;
    private TextView txtRegister;
    private ProgressBar progressBar;

    private ApiService apiService;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        txtRegister = findViewById(R.id.txtRegister);
        progressBar = findViewById(R.id.progressBarLogin);

        tokenManager = new TokenManager(this);
        apiService = ApiClient.getClient(this).create(ApiService.class);

        // Si déjà connecté → aller direct à MainActivity
        if (tokenManager.hasToken()) {
            goToMain();
            return;
        }

        btnLogin.setOnClickListener(v -> doLogin());

        txtRegister.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void doLogin() {
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (email.isEmpty()) {
            edtEmail.setError("Email obligatoire");
            return;
        }
        if (password.isEmpty()) {
            edtPassword.setError("Mot de passe obligatoire");
            return;
        }

        setLoading(true);

        LoginRequest request = new LoginRequest(email, password);
        apiService.login(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                setLoading(false);

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(LoginActivity.this,
                            "Échec de connexion (" + response.code() + ")",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                LoginResponse body = response.body();
                String token = body.getAccessToken();
                if (token == null || token.isEmpty()) {
                    Toast.makeText(LoginActivity.this,
                            "Token absent dans la réponse",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                tokenManager.saveToken(token);

                String nom = (body.getUser() != null) ? body.getUser().getNom() : "";
                Toast.makeText(LoginActivity.this,
                        "Bienvenue " + nom,
                        Toast.LENGTH_SHORT).show();

                goToMain();
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                setLoading(false);
                Toast.makeText(LoginActivity.this,
                        "Erreur réseau : " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        if (progressBar != null) {
            progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        }
        btnLogin.setEnabled(!loading);
        edtEmail.setEnabled(!loading);
        edtPassword.setEnabled(!loading);
    }

    private void goToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
