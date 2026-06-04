package fr.redfroggy.bdd.restapi.claim;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class PolicyVerificationService {

    @Value("${claims.policy.api.host}")
    private String apiHost;

    private final TestRestTemplate restTemplate;

    public PolicyVerificationService(TestRestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public ResponseEntity<PolicyDetailsDTO> verifyPolicy(String policyNumber) {
        String url = apiHost + "/policies/" + policyNumber;
        return this.restTemplate.getForEntity(url, PolicyDetailsDTO.class);
    }
}
