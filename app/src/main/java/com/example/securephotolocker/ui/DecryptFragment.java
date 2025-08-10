package com.example.securephotolocker.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.securephotolocker.AESUtil;
import com.example.securephotolocker.R;

import java.io.FileInputStream;

public class DecryptFragment extends Fragment {

    private ImageView decryptedImageView;
    private EditText keyInput;
    private Button decryptButton;
    private Spinner fileSpinner;

    private String[] encryptedFiles;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_decrypt, container, false);

        decryptedImageView = root.findViewById(R.id.decryptedImageView);
        keyInput = root.findViewById(R.id.keyInputDecrypt);
        decryptButton = root.findViewById(R.id.decryptButton);
        fileSpinner = root.findViewById(R.id.fileSpinner);

        // Load list of encrypted files from internal storage
        encryptedFiles = requireContext().fileList();

        if (encryptedFiles.length == 0) {
            Toast.makeText(getContext(), "No encrypted images found", Toast.LENGTH_SHORT).show();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, encryptedFiles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        fileSpinner.setAdapter(adapter);

        decryptButton.setOnClickListener(v -> {
            if (encryptedFiles.length == 0) {
                Toast.makeText(getContext(), "No encrypted files available", Toast.LENGTH_SHORT).show();
                return;
            }

            String key = keyInput.getText().toString();
            if (key.length() != 16) {
                Toast.makeText(getContext(), "Enter a 16-character key", Toast.LENGTH_SHORT).show();
                return;
            }

            String selectedFile = (String) fileSpinner.getSelectedItem();
            if (selectedFile == null || selectedFile.isEmpty()) {
                Toast.makeText(getContext(), "Select a file", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                FileInputStream fis = requireContext().openFileInput(selectedFile);
                byte[] encryptedData = new byte[fis.available()];
                fis.read(encryptedData);
                fis.close();

                byte[] decryptedBytes = AESUtil.decrypt(encryptedData, key);

                Bitmap bitmap = BitmapFactory.decodeByteArray(decryptedBytes, 0, decryptedBytes.length);
                if (bitmap != null) {
                    decryptedImageView.setImageBitmap(bitmap);
                    Toast.makeText(getContext(), "Decryption successful", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Failed to decode decrypted image. Wrong key?", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(getContext(), "Decryption failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        });

        return root;
    }
}
