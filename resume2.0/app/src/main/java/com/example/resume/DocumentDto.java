package com.example.resume;

import com.google.gson.annotations.SerializedName;

public class DocumentDto {

    private int id;
    private String filename;
    private String description;

    @SerializedName("supabase_url")
    private String supabaseUrl;

    public int getId() {
        return id;
    }

    public String getFilename() {
        return filename != null ? filename : "";
    }

    public String getDescription() {
        return description != null ? description : "";
    }

    public String getSupabaseUrl() {
        return supabaseUrl;
    }
}
