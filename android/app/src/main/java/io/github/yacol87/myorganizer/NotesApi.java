package io.github.yacol87.myorganizer;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;

public interface NotesApi {

    @GET("notes")
    Call<List<Note>> getNotes(@Header("Authorization") String authorization);
}
