package io.github.andreipiatrou.sut.loan;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/loans")
@Tag(name = "Loans", description = "Borrow & return books")
public class LoanController {

    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @Operation(summary = "Borrow a book")
    @PostMapping
    public ResponseEntity<LoanResponse> borrow(@RequestBody @Valid LoanRequest req) {
        LoanResponse created = service.borrow(req);
        return ResponseEntity
                .created(UriComponentsBuilder.fromPath("/api/v1/loans/{id}").buildAndExpand(created.id()).toUri())
                .body(created);
    }

    @Operation(summary = "Return a previously borrowed book")
    @PostMapping("/{id}/return")
    @ResponseStatus(HttpStatus.OK)
    public LoanResponse returnLoan(@PathVariable Long id) {
        return service.returnLoan(id);
    }

    @Operation(summary = "List loans, optionally filtered to active only")
    @GetMapping
    public Page<LoanResponse> list(@RequestParam(defaultValue = "false") boolean activeOnly, Pageable pageable) {
        return service.list(activeOnly, pageable);
    }
}
