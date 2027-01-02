package io.github.yacol87.myorganizer;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialException;

import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private FirebaseAuth auth;
    private CredentialManager credentialManager;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        auth = FirebaseAuth.getInstance();
        credentialManager = CredentialManager.create(this);
        statusText = findViewById(R.id.statusText);

        Button signInButton = findViewById(R.id.signInButton);
        signInButton.setOnClickListener(view -> signIn());
        showUser();
    }

    // Step 1: show the Google account picker
    private void signIn() {
        GetSignInWithGoogleOption googleOption = new GetSignInWithGoogleOption.Builder(
                getString(R.string.default_web_client_id)).build();

        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build();

        credentialManager.getCredentialAsync(this, request, null,
                ContextCompat.getMainExecutor(this),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse response) {
                        signInToFirebase(response.getCredential());
                    }

                    @Override
                    public void onError(@NonNull GetCredentialException e) {
                        showError(e);
                    }
                });
    }

    // Step 2: exchange Google's token for a Firebase sign-in
    private void signInToFirebase(Credential credential) {
        if (!GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(credential.getType())) {
            statusText.setText("Unexpected sign-in type");
            return;
        }
        String googleToken = GoogleIdTokenCredential.createFrom(credential.getData()).getIdToken();
        AuthCredential firebaseCredential = GoogleAuthProvider.getCredential(googleToken, null);

        auth.signInWithCredential(firebaseCredential)
                .addOnSuccessListener(this, result -> showUser())
                .addOnFailureListener(this, e -> showError(e));
    }

    private void showUser() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            statusText.setText("Not signed in");
        } else {
            statusText.setText("Signed in as " + user.getEmail());
        }
    }

    private void showError(Exception e) {
        Log.e(TAG, "Sign-in failed", e);
        statusText.setText("Sign-in failed: " + e.getMessage());
    }
}