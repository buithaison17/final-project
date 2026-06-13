package com.example.project.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.project.exception.ImageExtentionInvalidExeption;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UploadImageService {
    private final Cloudinary cloudinary;

    public Boolean verify(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return false;
        }
        String fileName = file.getOriginalFilename();
        String fileExtension = fileName.substring(fileName.lastIndexOf("."));
        if (!fileExtension.equals(".jpg") && !fileExtension.equals(".png") && !fileExtension.equals(".jpeg")) {
            throw new ImageExtentionInvalidExeption("Ảnh không đúng định dạng");
        }
        return true;
    }

    public List<String> uploadImages(List<MultipartFile> files) {
        List<String> images = new ArrayList<>();
        for (MultipartFile file : files) {
            if (verify(file)) {
                String url = null;
                try {
                    url = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                            "folder", "images",
                            "resource_type", "auto"
                    )).get("secure_url").toString();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                images.add(url);
            }
        }
        return images;
    }
}
