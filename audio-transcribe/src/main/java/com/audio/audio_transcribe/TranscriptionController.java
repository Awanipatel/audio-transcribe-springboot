package com.audio.audio_transcribe;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.openai.OpenAiAudioTranscriptionOptions;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/api/transcribe")
public class TranscriptionController {

    private final OpenAiAudioTranscriptionModel transcriptionModel;

    // ✅ Spring will inject this automatically
    public TranscriptionController(OpenAiAudioTranscriptionModel transcriptionModel) {
        this.transcriptionModel = transcriptionModel;
    }

    @PostMapping
    public ResponseEntity<String> transcribeAudio(
            @RequestParam("file") MultipartFile file) throws IOException {

        File tempFile = File.createTempFile("audio", ".wav");
        file.transferTo(tempFile);

        FileSystemResource audioFile = new FileSystemResource(tempFile);

        AudioTranscriptionPrompt prompt =
                new AudioTranscriptionPrompt(audioFile);

        AudioTranscriptionResponse response =
                transcriptionModel.call(prompt);

        tempFile.delete();

        return ResponseEntity.ok(response.getResult().getOutput());
    }
}
