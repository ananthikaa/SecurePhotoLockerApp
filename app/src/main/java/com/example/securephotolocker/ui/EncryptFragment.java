package com.example.securephotolocker.ui;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.securephotolocker.AESUtil;
import com.example.securephotolocker.R;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class EncryptFragment extends Fragment {

    private Spinner imageSpinner;
    private EditText keyInput;
    private Button encryptButton;
    private ImageView previewImage;

    // Image resource names in drawable folder
    private final String[] imageNames = {"img1", "img2", "img3", "img4", "img5", "img6"};

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_encrypt, container, false);

        imageSpinner = root.findViewById(R.id.imageSpinner);
        keyInput = root.findViewById(R.id.keyInput);
        encryptButton = root.findViewById(R.id.encryptButton);

        // Set Spinner adapter with custom layout
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.spinner_item,
                imageNames);
        adapter.setDropDownViewResource(R.layout.spinner_item);
        imageSpinner.setAdapter(adapter);

        encryptButton.setOnClickListener(v -> {
            String key = keyInput.getText().toString().trim();
            if (key.length() != 16) {
                Toast.makeText(getContext(), "Key must be exactly 16 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            String selectedImageName = (String) imageSpinner.getSelectedItem();
            int resId = getResources().getIdentifier(selectedImageName, "drawable", requireContext().getPackageName());

            if (resId == 0) {
                Toast.makeText(getContext(), "Image not found", Toast.LENGTH_SHORT).show();
                return;
            }

            // Load image as byte[]
            byte[] imageBytes = bitmapToBytes(BitmapFactory.decodeResource(getResources(), resId));

            try {
                byte[] encrypted = AESUtil.encrypt(imageBytes, key);

                // Save encrypted file to internal storage
                String fileName = selectedImageName + "_" + System.currentTimeMillis() + ".enc";
                try (var fos = requireContext().openFileOutput(fileName, Context.MODE_PRIVATE)) {
                    fos.write(encrypted);
                }

                Toast.makeText(getContext(), "Image encrypted and saved", Toast.LENGTH_SHORT).show();
                keyInput.setText("");
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(getContext(), "Encryption failed", Toast.LENGTH_SHORT).show();
            }
        });

        return root;
    }

    private byte[] bitmapToBytes(Bitmap bmp) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.PNG, 100, baos);
        return baos.toByteArray();
    }
}
