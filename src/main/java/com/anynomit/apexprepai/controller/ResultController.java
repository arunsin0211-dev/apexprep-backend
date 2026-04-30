package com.anynomit.apexprepai.controller;

import com.anynomit.apexprepai.dto.response.Result;
import com.anynomit.apexprepai.dto.response.TestDetails;
import com.anynomit.apexprepai.service.ResultService;
import com.anynomit.apexprepai.util.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/result")
public class ResultController {

    private final RedisUtils redisUtils;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getResult(@RequestParam("testId") String testId){

        TestDetails testDetails = redisUtils.getTestDetails(testId);

        Result result = redisUtils.getTestScore(testId);

        return new ResponseEntity<>(Map.of("meta",testDetails,"result",result), HttpStatus.OK);
    }


}
