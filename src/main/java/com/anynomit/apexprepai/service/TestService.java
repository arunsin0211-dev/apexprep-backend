package com.anynomit.apexprepai.service;

import com.anynomit.apexprepai.dto.request.TestRequest;
import com.anynomit.apexprepai.dto.request.TestSubmitReq;
import com.anynomit.apexprepai.dto.response.TestDetails;
import com.anynomit.apexprepai.enums.JobStatus;

import java.util.Map;

public interface TestService {
    Map<String, String> startTest(TestRequest reqTest);
    TestDetails getTestDetails (String testId, String VerificationCode);
    void validateUserAnswers(String testId, TestSubmitReq submitReq, String code);

}
