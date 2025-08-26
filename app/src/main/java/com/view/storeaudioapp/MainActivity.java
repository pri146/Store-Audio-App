package com.view.storeaudioapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.File;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    Button btnRecord, btnStop, btnUpload;
    MediaRecorder mediaRecorder;
    String audioPath;

    StorageReference storageReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnRecord = findViewById(R.id.btn_record);
        btnStop = findViewById(R.id.btn_stop);
        btnUpload = findViewById(R.id.btn_upload);

        storageReference = FirebaseStorage.getInstance().getReference();

        // Request permission
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
                || checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
            }, 1000);
        }

        btnRecord.setOnClickListener(v -> startRecording());

        btnStop.setOnClickListener(v -> stopRecording());

        btnUpload.setOnClickListener(v -> uploadAudio());
    }

    private void startRecording(){
        audioPath = getExternalFilesDir(Environment.DIRECTORY_MUSIC) + "/mynote.3gp";

        mediaRecorder = new MediaRecorder();
        mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        mediaRecorder.setOutputFile(audioPath);
        mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);

        try{
            mediaRecorder.prepare();
            mediaRecorder.start();
            Toast.makeText(this, "Recording started", Toast.LENGTH_SHORT).show();
            btnRecord.setEnabled(false);
            btnStop.setEnabled(true);
        } catch (IOException e){
            e.printStackTrace();
        }
    }

    private void stopRecording(){
        mediaRecorder.stop();
        mediaRecorder.release();
        mediaRecorder = null;
        Toast.makeText(this, "Recording stopped", Toast.LENGTH_SHORT).show();
        btnStop.setEnabled(false);
        btnUpload.setEnabled(true);
    }

    private void uploadAudio(){
        Uri file = Uri.fromFile(new File(audioPath));
        StorageReference audioRef = storageReference.child("audios/" + file.getLastPathSegment());

        audioRef.putFile(file)
                .addOnSuccessListener(taskSnapshot -> Toast.makeText(MainActivity.this, "Audio uploaded!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(MainActivity.this, "Upload failed", Toast.LENGTH_SHORT).show());
    }
}
