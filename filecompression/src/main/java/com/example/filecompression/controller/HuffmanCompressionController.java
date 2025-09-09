package com.example.filecompression.controller;

import com.example.filecompression.service.Huffman;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Controller;

import java.io.*;

@Controller
public class HuffmanCompressionController {

    @PostMapping("/compress")
    public ResponseEntity<byte[]> compressFile(@RequestParam("file") MultipartFile file) {
        try {
            byte[] data = file.getBytes();

            Huffman huffman = new Huffman();
            byte[] compressedData = huffman.compress(data);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentDispositionFormData("attachment", "compressed.huff");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(compressedData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(("Compression Error: " + e.getMessage()).getBytes());
        }
    }

    @PostMapping("/reconstruct")
    public ResponseEntity<byte[]> reconstructFile(@RequestParam("file") MultipartFile file) {
        try {
            byte[] compressedData = file.getBytes();

            Huffman huffman = new Huffman();
            byte[] reconstructedData = huffman.decompress(compressedData);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentDispositionFormData("attachment", "reconstructed_file.txt");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(reconstructedData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(("Reconstruction Error: " + e.getMessage()).getBytes());
        }
    }
}
