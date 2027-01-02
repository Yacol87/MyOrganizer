package io.github.yacol87.myorganizer;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private FirebaseAuth auth;
    private CredentialManager credentialManager;
    private TextView statusText;
    private NotesApi notesApi;
    private Button signInButton;
    private NoteAdapter noteAdapter;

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

        signInButton = findViewById(R.id.signInButton);
        signInButton.setOnClickListener(view -> signIn());

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://myorganizer-api-83257510279.europe-west1.run.app/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        notesApi = retrofit.create(NotesApi.class);
        noteAdapter = new NoteAdapter();
        RecyclerView notesList = findViewById(R.id.notesList);
        notesList.setLayoutManager(new LinearLayoutManager(this));
        notesList.setAdapter(noteAdapter);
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

    // Step3: get a fresh token from Firebase
    private void loadNotes(FirebaseUser user) {
        statusText.setText("Loading notes...");
        user.getIdToken(false)
                .addOnSuccessListener(this, result -> requestNotes(result.getToken()))
                .addOnFailureListener(this, e -> showError(e));
    }

    // Step 4: call the API with that token
    private void requestNotes(String token) {
        notesApi.getNotes("Bearer " + token).enqueue(new Callback<List<Note>>() {
            @Override
            public void onResponse(@NonNull Call<List<Note>> call, @NonNull Response<List<Note>> response) {
                List<Note> notes = response.body();
                if (!response.isSuccessful() || notes == null) {
                    statusText.setText("Server error: " + response.code());
                    return;
                }
                statusText.setText(notes.size() + " notes");
                noteAdapter.setNotes(notes);
            }

            @Override
            public void onFailure(@NonNull Call<List<Note>> call, @NonNull Throwable t) {
                showError(t);
            }
        });
    }

    private void showUser() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            statusText.setText("Not signed in");
        } else {
            signInButton.setVisibility(View.GONE);
            loadNotes(user);
        }
    }

    private void showError(Throwable e) {
        Log.e(TAG, "Something failed", e);
        statusText.setText("Error: " + e.getMessage());
    }
}