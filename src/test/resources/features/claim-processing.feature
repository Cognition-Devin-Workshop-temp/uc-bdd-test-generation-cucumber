Feature: Claim processing api tests

  Background:
    Given http baseUri is /api/
    And I set Accept-Language http header to en-US
    And I set http headers to:
    | Accept        | application/json  |
    | Content-Type  | application/json  |

  # ── Authentication ──────────────────────────────────────────────────

  Scenario: TC-AUTH-01 — Unauthenticated access should be rejected
    When I HEAD claims/authenticated
    Then http response code should be 401

  Scenario: TC-AUTH-02 — Authenticated user can access claims
    When I authenticate with login/password claimsadmin/password123
    And I HEAD /claims/authenticated
    Then http response code should be 200
    And I store the value of http response header Authorization as authToken in scenario scope

  # ── Claim Submission ────────────────────────────────────────────────

  Scenario: TC-SUB-01 — Submit a valid medical claim
    When I authenticate with login/password claimsadmin/password123
    And I set http body to {"id":"CLM-1001","claimantName":"Jane Doe","policyNumber":"POL-5001","claimType":"medical","amount":15000.00,"dateOfLoss":"2025-11-20","status":"submitted","description":"Emergency room visit"}
    And I POST /claims
    Then http response code should be 201
    And http response header Content-Type should not be application/xml
    And http response body should be valid json
    And http response body path $.id should be CLM-1001
    And http response body path $.claimantName should be Jane Doe
    And http response body path $.policyNumber should be POL-5001
    And http response body path $.claimType should be medical
    And http response body path $.status should be submitted
    And I store the value of http body path $.id as claimId in scenario scope

  Scenario: TC-SUB-02 — Submit a valid auto claim
    And I set http body to {"id":"CLM-1002","claimantName":"John Smith","policyNumber":"POL-5002","claimType":"auto","amount":8500.00,"dateOfLoss":"2025-12-01","status":"submitted","description":"Rear-end collision"}
    And I POST /claims
    Then http response code should be 201
    And http response body path $.id should be CLM-1002
    And http response body path $.claimType should be auto
    And http response body path $.claimantName should be John Smith

  Scenario: TC-SUB-03 — Submit claim from fixture file
    And I set http body with file fixtures/claim-medical.json
    And I POST /claims
    Then http response code should be 201
    And http response body path $.id should be CLM-1003
    And http response body path $.claimantName should be Bruce Banner
    And http response body path $.claimType should be medical

  Scenario: TC-SUB-04 — Reject claim with missing required fields
    And I set http body to {"id":"CLM-BAD","claimType":"medical"}
    And I POST /claims
    Then http response code should be 400

  Scenario: TC-SUB-05 — Reject duplicate claim ID
    And I set http body to {"id":"CLM-1001","claimantName":"Jane Doe","policyNumber":"POL-5001","claimType":"medical","amount":15000.00,"dateOfLoss":"2025-11-20","status":"submitted"}
    And I POST /claims
    Then http response code should be 409

  Scenario: TC-SUB-06 — Reject claim with invalid claim type
    And I set http body to {"id":"CLM-NEG3","claimantName":"Test User","policyNumber":"POL-0001","claimType":"unknown","amount":1000,"dateOfLoss":"2025-01-01","status":"submitted"}
    And I POST /claims
    Then http response code should be 400

  Scenario: TC-SUB-07 — Reject claim with negative amount
    And I set http body to {"id":"CLM-NEG1","claimantName":"Test User","policyNumber":"POL-0001","claimType":"medical","amount":-500,"dateOfLoss":"2025-01-01","status":"submitted"}
    And I POST /claims
    Then http response code should be 400

  # ── Claim Retrieval ─────────────────────────────────────────────────

  Scenario: TC-GET-01 — Retrieve all claims
    When I GET /claims
    Then http response code should be 200
    And http response body should be valid json
    And http response body is typed as array for path $
    And http response body is typed as array using path $ with length 3
    And http response body path $.[0].id should be CLM-1001
    And http response body should contain Jane Doe
    And http response body should contain John Smith

  Scenario: TC-GET-02 — Retrieve claim by ID
    When I GET /claims/CLM-1001
    Then http response code should be 200
    And http response header Content-Type should be application/json
    And http response body path $.id should be CLM-1001
    And http response body path $.claimantName should be Jane Doe
    And http response body path $.claimType should be medical
    And http response body path $.status should be submitted
    And I store the value of http response header Content-Type as httpContentType in scenario scope
    And http value of scenario variable httpContentType should be application/json

  Scenario: TC-GET-03 — Retrieve non-existent claim returns 404
    When I GET /claims/CLM-NOTFOUND
    Then http response code should be 404
    And http response body path $ should not have content

  # ── Claim Search & Filtering ────────────────────────────────────────

  Scenario: TC-SRCH-01 — Search claims by claimant name
    And I set http query parameter claimantName to smith
    When I GET /claims
    Then http response code should be 200
    And http response body should be valid json
    And http response body is typed as array using path $ with length 1
    And http response body path $.[0].id should be CLM-1002
    And http response body path $.[0].claimantName should be John Smith

  Scenario: TC-SRCH-02 — Search with no matches returns empty
    And I set http query parameter claimantName to nonexistent
    When I GET /claims
    Then http response code should be 200
    And http response body is typed as array using path $ with length 0
    And http response body path $ should not have content

  # ── Claim Update ────────────────────────────────────────────────────

  Scenario: TC-UPD-01 — Full update (PUT) of a claim
    When I set http body to {"id":"CLM-1001","claimantName":"Jane Doe","policyNumber":"POL-5001","claimType":"medical","amount":18000.00,"dateOfLoss":"2025-11-20","status":"under_review","description":"Updated estimate after review"}
    And I PUT /claims/CLM-1001
    Then http response code should be 200
    And http response body path $.status should be under_review
    When I GET /claims/CLM-1001
    Then http response code should be 200
    And http response body path $.status should be under_review

  Scenario: TC-UPD-02 — Partial update (PATCH) claim status to approved
    When I set http body to {"status":"approved"}
    And I PATCH /claims/CLM-1001
    Then http response code should be 200
    And http response body path $.status should be approved
    When I GET /claims/CLM-1001
    Then http response code should be 200
    And http response body path $.status should be approved

  Scenario: TC-UPD-03 — Update with mocked third-party policy verification
    When I mock third party api call GET /policies/POL-5002 with return code 200, content type: application/json and file: fixtures/policy-verification.fixture.json
    And I set http body to {"status":"under_review"}
    And I PATCH /claims/CLM-1002
    Then http response code should be 200
    And http response body path $.status should be under_review

  # ── Claim Status Workflow ───────────────────────────────────────────

  Scenario: TC-WF-01 — Claim lifecycle from submission to settlement
    When I set http body to {"id":"CLM-2001","claimantName":"Alice Brown","policyNumber":"POL-6001","claimType":"property","amount":25000.00,"dateOfLoss":"2025-10-15","status":"submitted"}
    And I POST /claims
    Then http response code should be 201
    And http response body path $.status should be submitted
    When I set http body to {"status":"under_review"}
    And I PATCH /claims/CLM-2001
    Then http response code should be 200
    And http response body path $.status should be under_review
    When I set http body to {"status":"approved"}
    And I PATCH /claims/CLM-2001
    Then http response code should be 200
    And http response body path $.status should be approved
    When I set http body to {"status":"settled","settlementAmount":22000.00}
    And I PATCH /claims/CLM-2001
    Then http response code should be 200
    And http response body path $.status should be settled

  Scenario: TC-WF-02 — Reject a claim
    When I set http body to {"status":"rejected","rejectionReason":"Insufficient documentation"}
    And I PATCH /claims/CLM-1002
    Then http response code should be 200
    And http response body path $.status should be rejected
    And http response body path $.rejectionReason should be Insufficient documentation

  Scenario: TC-WF-03 — Cannot update a settled claim
    When I set http body to {"status":"under_review"}
    And I PATCH /claims/CLM-2001
    Then http response code should be 409

  Scenario: TC-WF-04 — Cannot update a rejected claim
    When I set http body to {"status":"under_review"}
    And I PATCH /claims/CLM-1002
    Then http response code should be 409

  # ── Bulk Claim Import ───────────────────────────────────────────────

  Scenario: TC-IMP-01 — Bulk import claims from CSV
    When I send a multipart POST request to /claims/import with:
      | Name  | Filepath               | Content-Type |
      | file  | upload/claims-bulk.csv  | text/csv     |
    Then http response code should be 200
    And http response body is typed as array using path $ with length 3
    And http response body path $.[0].claimantName should be Alice Brown
    And http response body path $.[1].claimantName should be Bob Green
    And http response body path $.[2].claimantName should be Carol White

  # ── Claim Deletion ─────────────────────────────────────────────────

  Scenario: TC-DEL-01 — Delete a non-existent claim returns 404
    When I DELETE /claims/CLM-NOTFOUND
    Then http response code should be 404
    And http response body path $ should not have content

  Scenario: TC-DEL-02 — Delete an existing claim
    When I DELETE /claims/CLM-1001
    Then http response code should be 200

  Scenario: TC-DEL-03 — Verify deleted claim is no longer retrievable
    When I GET /claims/CLM-1001
    Then http response code should be 404
    And http response body path $ should not have content

  Scenario: TC-DEL-04 — Cleanup remaining claims
    When I DELETE /claims/CLM-1003
    Then http response code should be 200
    And I DELETE /claims/CLM-2001
    Then http response code should be 200
    And I DELETE /claims/CLM-1002
    Then http response code should be 200
    And I DELETE /claims/CLM-3001
    Then http response code should be 200
    And I DELETE /claims/CLM-3002
    Then http response code should be 200
    And I DELETE /claims/CLM-3003
    Then http response code should be 200
    And I GET /claims
    And http response body is typed as array using path $ with length 0
    And http response body path $ should not have content
