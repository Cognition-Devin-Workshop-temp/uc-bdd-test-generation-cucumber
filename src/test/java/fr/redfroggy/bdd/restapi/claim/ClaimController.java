package fr.redfroggy.bdd.restapi.claim;

import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import org.junit.Assert;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import wiremock.org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public final class ClaimController {

    private static final Set<String> VALID_CLAIM_TYPES = Set.of("medical", "auto", "property");
    private static final Set<String> TERMINAL_STATUSES = Set.of("settled", "rejected");

    private final PolicyVerificationService policyVerificationService;

    public ClaimController(PolicyVerificationService policyVerificationService) {
        this.policyVerificationService = policyVerificationService;
    }

    public static List<ClaimDTO> claims = new ArrayList<>();

    @GetMapping("/claims")
    public List<ClaimDTO> getAll(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "claimantName", required = false) String claimantName) {

        List<ClaimDTO> result = claims;

        if (StringUtils.isNotBlank(status)) {
            result = result.stream()
                    .filter(c -> status.equalsIgnoreCase(c.getStatus()))
                    .collect(Collectors.toList());
        }

        if (StringUtils.isNotBlank(claimantName)) {
            result = result.stream()
                    .filter(c -> c.getClaimantName().toLowerCase().contains(claimantName.toLowerCase()))
                    .collect(Collectors.toList());
        }

        return result;
    }

    @GetMapping("/claims/{id}")
    public ResponseEntity<ClaimDTO> get(@PathVariable("id") String id) {
        ClaimDTO claim = claims.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (claim == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(claim);
    }

    @PostMapping(value = "/claims")
    public ResponseEntity<ClaimDTO> addClaim(@RequestBody ClaimDTO claim) {

        if (StringUtils.isBlank(claim.getClaimantName())
                || StringUtils.isBlank(claim.getPolicyNumber())
                || StringUtils.isBlank(claim.getClaimType())) {
            return ResponseEntity.badRequest().build();
        }

        if (!VALID_CLAIM_TYPES.contains(claim.getClaimType())) {
            return ResponseEntity.badRequest().build();
        }

        if (claim.getAmount() < 0) {
            return ResponseEntity.badRequest().build();
        }

        ClaimDTO existing = claims.stream()
                .filter(c -> c.getId().equals(claim.getId()))
                .findFirst()
                .orElse(null);

        if (existing != null) {
            return ResponseEntity.status(409).build();
        }

        claims.add(claim);
        return ResponseEntity.status(201).body(claim);
    }

    @PostMapping(value = "/claims/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<ClaimDTO>> importClaims(@RequestParam(name = "file") MultipartFile file) throws IOException {

        CsvToBean<ClaimCsvLine> csvBean = new CsvToBeanBuilder<ClaimCsvLine>(new InputStreamReader(file.getInputStream()))
                .withType(ClaimCsvLine.class)
                .withIgnoreLeadingWhiteSpace(true)
                .withSeparator(';')
                .build();

        Assert.assertNotNull(csvBean);

        List<ClaimDTO> csvClaims = csvBean.parse()
                .stream()
                .map(line -> {
                    ClaimDTO dto = new ClaimDTO();
                    dto.setId(line.getId());
                    dto.setClaimantName(line.getClaimantName());
                    dto.setPolicyNumber(line.getPolicyNumber());
                    dto.setClaimType(line.getClaimType());
                    dto.setAmount(line.getAmount());
                    dto.setDateOfLoss(line.getDateOfLoss());
                    dto.setStatus(line.getStatus());
                    return dto;
                })
                .collect(Collectors.toList());

        claims.addAll(csvClaims);
        return ResponseEntity.ok(csvClaims);
    }

    @PutMapping(value = "/claims/{id}")
    public ResponseEntity<ClaimDTO> updateClaim(@RequestBody ClaimDTO claim, @PathVariable String id) {

        ClaimDTO current = claims.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (current == null) {
            return ResponseEntity.notFound().build();
        }

        if (TERMINAL_STATUSES.contains(current.getStatus())) {
            return ResponseEntity.status(409).build();
        }

        claims.stream().filter(c -> id.equals(c.getId())).forEach(c -> {
            c.setClaimantName(claim.getClaimantName());
            c.setPolicyNumber(claim.getPolicyNumber());
            c.setClaimType(claim.getClaimType());
            c.setAmount(claim.getAmount());
            c.setDateOfLoss(claim.getDateOfLoss());
            c.setStatus(claim.getStatus());
            c.setDescription(claim.getDescription());
        });

        return ResponseEntity.ok(claim);
    }

    @PatchMapping(value = "/claims/{id}")
    public ResponseEntity<ClaimDTO> patchClaim(@RequestBody PartialClaimDTO patch, @PathVariable String id) {

        ClaimDTO current = claims.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (current == null) {
            return ResponseEntity.notFound().build();
        }

        if (TERMINAL_STATUSES.contains(current.getStatus())) {
            return ResponseEntity.status(409).build();
        }

        if (StringUtils.isNotBlank(patch.getStatus())) {
            current.setStatus(patch.getStatus());
        }

        if (StringUtils.isNotBlank(patch.getRejectionReason())) {
            current.setRejectionReason(patch.getRejectionReason());
        }

        if (patch.getSettlementAmount() > 0) {
            current.setSettlementAmount(patch.getSettlementAmount());
        }

        return ResponseEntity.ok(current);
    }

    @DeleteMapping(value = "/claims/{id}")
    public ResponseEntity<ClaimDTO> deleteClaim(@PathVariable("id") String id) {

        ClaimDTO current = claims.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (current == null) {
            return ResponseEntity.notFound().build();
        }

        claims = claims.stream()
                .filter(c -> !current.equals(c))
                .collect(Collectors.toList());

        return ResponseEntity.ok().build();
    }

    @RequestMapping(value = "/claims/authenticated", method = RequestMethod.HEAD)
    public ResponseEntity<Void> authenticated(HttpServletRequest request) {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        boolean isAuthenticated = StringUtils.isNotBlank(authHeader);
        if (isAuthenticated) {
            return ResponseEntity.ok()
                    .header(HttpHeaders.AUTHORIZATION, authHeader)
                    .build();
        }
        return ResponseEntity.status(401).build();
    }
}
