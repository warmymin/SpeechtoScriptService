package com.example.demo.controller;

import com.example.demo.dto.AudioFileResponse;
import com.example.demo.service.AudioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/audio-files")
@CrossOrigin(origins = "*")
public class AudioController {

    private final AudioService audioService;

    public AudioController(AudioService audioService) {
        this.audioService = audioService;
    }

    @GetMapping("/{audioId}")
    public ResponseEntity<?> getAudioFile(@PathVariable String audioId) {
        try {
            // Blob Storage에서 파일 존재 여부 확인
            if (!audioService.audioFileExists(audioId)) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "AUDIO_NOT_FOUND");
                errorResponse.put("message", "해당 audioId에 대한 음성 파일을 찾을 수 없습니다.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }

            // SAS URL 생성
            String audioUrl = audioService.getAudioFileUrl(audioId);
            
            // 응답 생성
            AudioFileResponse response = new AudioFileResponse(
                audioId, 
                audioUrl, 
                "testUser",  // 실제로는 메타데이터에서 가져와야 함
                audioService.getCurrentTimestamp()
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "INTERNAL_ERROR");
            errorResponse.put("message", "서버 내부 오류가 발생했습니다.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
