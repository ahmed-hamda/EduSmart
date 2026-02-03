package com.example.resume;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private ImageView imgAvatar;
    private TextView txtChangePhoto;

    private TextInputEditText edtProfileName;
    private TextInputEditText edtProfileEmail;
    private TextInputEditText edtProfileNewPassword;
    private TextInputEditText edtProfileConfirmPassword;

    private MaterialButton btnSaveProfile;
    private MaterialButton btnCancelProfile;
    private MaterialButton btnLogout;

    // valeurs originales (pour Annuler)
    private String originalName = "";
    private String originalEmail = "";
    private String originalImageUrl = null;

    // image choisie localement
    private Uri selectedAvatarUri = null;

    private ActivityResultLauncher<Intent> pickImageLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            selectedAvatarUri = uri;
                            imgAvatar.setImageURI(uri); // affichage immédiat
                        }
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        imgAvatar = view.findViewById(R.id.imgAvatar);
        txtChangePhoto = view.findViewById(R.id.txtChangePhoto);

        edtProfileName = view.findViewById(R.id.edtProfileName);
        edtProfileEmail = view.findViewById(R.id.edtProfileEmail);
        edtProfileNewPassword = view.findViewById(R.id.edtProfileNewPassword);
        edtProfileConfirmPassword = view.findViewById(R.id.edtProfileConfirmPassword);

        btnSaveProfile = view.findViewById(R.id.btnSaveProfile);
        btnCancelProfile = view.findViewById(R.id.btnCancelProfile);
        btnLogout = view.findViewById(R.id.btnLogout);

        // clic pour changer la photo
        View.OnClickListener photoClickListener = v -> openImagePicker();
        imgAvatar.setOnClickListener(photoClickListener);
        txtChangePhoto.setOnClickListener(photoClickListener);

        // enregistrer
        btnSaveProfile.setOnClickListener(v -> onSaveProfile());

        // annuler
        btnCancelProfile.setOnClickListener(v -> restoreOriginalValues());

        // logout
        btnLogout.setOnClickListener(v -> performLogout());

        // charger profil au démarrage
        loadProfile();

        return view;
    }

    // ------------------------------------------------------------
    // Choisir une image dans la galerie
    // ------------------------------------------------------------
    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        pickImageLauncher.launch(intent);
    }

    // ------------------------------------------------------------
    // GET /api/profile
    // ------------------------------------------------------------
    private void loadProfile() {
        ApiService api = ApiClient.getApiService(requireContext());
        api.getProfile().enqueue(new Callback<UserDto>() {
            @Override
            public void onResponse(Call<UserDto> call, Response<UserDto> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(getContext(),
                            "Erreur profil (" + response.code() + ")",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                UserDto user = response.body();
                originalName = user.getNom();
                originalEmail = user.getEmail();
                originalImageUrl = user.getImageUrl();

                edtProfileName.setText(originalName);
                edtProfileEmail.setText(originalEmail);

                // Avatar : si image_url existe → Glide, sinon icône par défaut
                if (originalImageUrl != null && !originalImageUrl.trim().isEmpty()) {
                    Glide.with(requireContext())
                            .load(originalImageUrl)
                            .placeholder(R.drawable.user_icon)
                            .error(R.drawable.user_icon)
                            .into(imgAvatar);
                } else {
                    imgAvatar.setImageResource(R.drawable.user_icon);
                }
            }

            @Override
            public void onFailure(Call<UserDto> call, Throwable t) {
                Toast.makeText(getContext(),
                        "Erreur réseau profil : " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ------------------------------------------------------------
    // Enregistrer : JSON si pas d'image, Multipart si image
    // ------------------------------------------------------------
    private void onSaveProfile() {
        String nom = getTextSafe(edtProfileName);
        String email = getTextSafe(edtProfileEmail);
        String newPwd = getTextSafe(edtProfileNewPassword);
        String confirmPwd = getTextSafe(edtProfileConfirmPassword);

        if (nom.isEmpty()) {
            edtProfileName.setError("Nom obligatoire");
            return;
        }
        if (email.isEmpty()) {
            edtProfileEmail.setError("Email obligatoire");
            return;
        }

        if (!newPwd.isEmpty() || !confirmPwd.isEmpty()) {
            if (!newPwd.equals(confirmPwd)) {
                edtProfileConfirmPassword.setError("Les mots de passe ne correspondent pas");
                return;
            }
        } else {
            newPwd = null; // pas de changement
        }

        btnSaveProfile.setEnabled(false);
        btnSaveProfile.setText("Enregistrement...");

        if (selectedAvatarUri == null) {
            // pas de nouvelle image → JSON simple
            updateProfileJson(nom, email, newPwd);
        } else {
            // image choisie → multipart
            updateProfileWithImage(nom, email, newPwd);
        }
    }

    // ------------------------------------------------------------
    // PUT /api/profile (JSON) — sans image
    // ------------------------------------------------------------
    private void updateProfileJson(String nom, String email, String newPwd) {
        ApiService api = ApiClient.getApiService(requireContext());

        UpdateProfileRequest req = new UpdateProfileRequest(
                nom,
                email,
                newPwd
        );

        api.updateProfileJson(req).enqueue(new Callback<SimpleResponse>() {
            @Override
            public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                btnSaveProfile.setEnabled(true);
                btnSaveProfile.setText("Enregistrer");

                if (!response.isSuccessful()) {
                    Toast.makeText(getContext(),
                            "Erreur mise à jour (" + response.code() + ")",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                edtProfileNewPassword.setText("");
                edtProfileConfirmPassword.setText("");
                selectedAvatarUri = null;
                loadProfile();
                Toast.makeText(getContext(), "Profil mis à jour", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(Call<SimpleResponse> call, Throwable t) {
                btnSaveProfile.setEnabled(true);
                btnSaveProfile.setText("Enregistrer");
                Toast.makeText(getContext(),
                        "Erreur réseau mise à jour : " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ------------------------------------------------------------
    // PUT /api/profile (Multipart) — avec image (champ "file")
    // ------------------------------------------------------------
    private void updateProfileWithImage(String nom, String email, String newPwd) {
        if (selectedAvatarUri == null) {
            updateProfileJson(nom, email, newPwd);
            return;
        }

        try {
            InputStream is = requireContext().getContentResolver().openInputStream(selectedAvatarUri);
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] data = new byte[4096];
            int nRead;
            while ((nRead = is.read(data, 0, data.length)) != -1) {
                buffer.write(data, 0, nRead);
            }
            buffer.flush();
            byte[] bytes = buffer.toByteArray();

            RequestBody fileBody = RequestBody.create(MediaType.parse("image/*"), bytes);
            MultipartBody.Part filePart =
                    MultipartBody.Part.createFormData("file", "avatar.jpg", fileBody);

            RequestBody nomBody = RequestBody.create(MediaType.parse("text/plain"), nom);
            RequestBody emailBody = RequestBody.create(MediaType.parse("text/plain"), email);
            String pwdToSend = (newPwd != null) ? newPwd : "";
            RequestBody pwdBody = RequestBody.create(MediaType.parse("text/plain"), pwdToSend);

            ApiService api = ApiClient.getApiService(requireContext());
            api.updateProfileWithImage(nomBody, emailBody, pwdBody, filePart)
                    .enqueue(new Callback<SimpleResponse>() {
                        @Override
                        public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                            btnSaveProfile.setEnabled(true);
                            btnSaveProfile.setText("Enregistrer");

                            if (!response.isSuccessful()) {
                                Toast.makeText(getContext(),
                                        "Erreur mise à jour (" + response.code() + ")",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }

                            edtProfileNewPassword.setText("");
                            edtProfileConfirmPassword.setText("");
                            selectedAvatarUri = null;
                            loadProfile();
                            Toast.makeText(getContext(), "Profil + photo mis à jour", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onFailure(Call<SimpleResponse> call, Throwable t) {
                            btnSaveProfile.setEnabled(true);
                            btnSaveProfile.setText("Enregistrer");
                            Toast.makeText(getContext(),
                                    "Erreur réseau upload : " + t.getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });

        } catch (Exception e) {
            btnSaveProfile.setEnabled(true);
            btnSaveProfile.setText("Enregistrer");
            Toast.makeText(getContext(),
                    "Erreur lecture image : " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        }
    }

    // ------------------------------------------------------------
    // Annuler → revenir aux valeurs initiales
    // ------------------------------------------------------------
    private void restoreOriginalValues() {
        edtProfileName.setText(originalName);
        edtProfileEmail.setText(originalEmail);
        edtProfileNewPassword.setText("");
        edtProfileConfirmPassword.setText("");
        selectedAvatarUri = null;

        // remettre l’avatar original
        if (originalImageUrl != null && !originalImageUrl.trim().isEmpty()) {
            Glide.with(requireContext())
                    .load(originalImageUrl)
                    .placeholder(R.drawable.user_icon)
                    .error(R.drawable.user_icon)
                    .into(imgAvatar);
        } else {
            imgAvatar.setImageResource(R.drawable.user_icon);
        }
    }

    // ------------------------------------------------------------
    // Logout → clear token + redirection LoginActivity
    // ------------------------------------------------------------
    private void performLogout() {
        TokenManager tokenManager = new TokenManager(requireContext());
        tokenManager.clearToken();

        Toast.makeText(getContext(), "Déconnexion", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        // on vide la back stack pour ne pas revenir sur MainActivity
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        requireActivity().finish();
    }

    private String getTextSafe(TextInputEditText edt) {
        return (edt != null && edt.getText() != null)
                ? edt.getText().toString().trim()
                : "";
    }
}
