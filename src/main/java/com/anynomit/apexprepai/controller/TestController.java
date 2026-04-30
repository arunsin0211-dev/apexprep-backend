package com.anynomit.apexprepai.controller;

import com.anynomit.apexprepai.dto.request.TestRequest;
import com.anynomit.apexprepai.dto.request.TestSubmitReq;
import com.anynomit.apexprepai.dto.response.TestDetails;
import com.anynomit.apexprepai.enums.JobStatus;
import com.anynomit.apexprepai.service.TestService;

import com.anynomit.apexprepai.util.RedisUtils;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Slf4j
@RestController
@RequiredArgsConstructor
public class TestController {

    private final TestService testService;
    private final RedisUtils redisUtils;

    @PostMapping("/startest")
    public ResponseEntity<?> startTest(@RequestBody TestRequest testReq, HttpServletResponse response){
        
        Map<String,String> result = testService.startTest(testReq);
        String verificationCode = result.get("verificationCode");

        Cookie cookie = new Cookie("test-verification", verificationCode);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(60 * 60 * 5);

        response.addCookie(cookie);

        return ResponseEntity.ok(Map.of("testId", result.get("testId")));
    };

    @GetMapping("/test/{testId}")
    public ResponseEntity<?> fetchTest(@PathVariable("testId") String testId, HttpServletRequest request){

        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No cookies present");
        }

        String verificationCode = Arrays.stream(cookies).filter(c-> "test-verification".equals(c.getName()) ).map(Cookie::getValue).findFirst().orElse(null);
        if (verificationCode == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Verification cookie missing");
        }

        TestDetails testDetails = testService.getTestDetails(testId, verificationCode);

        return ResponseEntity.ok(testDetails);

    }

    @PostMapping("test/{testId}/submit")
    public ResponseEntity<?> submitTest(@PathVariable("testId") String testId, @RequestBody TestSubmitReq submitReq, HttpServletRequest request){

        Cookie[]  cookies = request.getCookies();

        if (cookies == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No cookies present");
        }

        String verificationCode = Arrays.stream(cookies).filter(c-> "test-verification".equals(c.getName()) ).map(Cookie::getValue).findFirst().orElse(null);
        if (verificationCode == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Verification cookie missing");
        }

        String storedCode = redisUtils.deleteVerificationCode(testId);
        if(!verificationCode.equals(storedCode)) {
            log.info("debugging line 84");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Test Verification failed");
        }

        testService.validateUserAnswers(testId, submitReq, verificationCode);


        return ResponseEntity.ok("Test Submitted Successfully");
    }

}
