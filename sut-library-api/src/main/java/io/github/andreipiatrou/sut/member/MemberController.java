package io.github.andreipiatrou.sut.member;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/members")
@Tag(name = "Members", description = "Library member operations")
public class MemberController {

    private final MemberService service;

    public MemberController(MemberService service) {
        this.service = service;
    }

    @Operation(summary = "Register a new library member")
    @PostMapping
    public ResponseEntity<MemberResponse> create(@RequestBody @Valid MemberRequest req) {
        MemberResponse created = service.create(req);
        return ResponseEntity
                .created(UriComponentsBuilder.fromPath("/api/v1/members/{id}").buildAndExpand(created.id()).toUri())
                .body(created);
    }

    @Operation(summary = "Get a member by id")
    @GetMapping("/{id}")
    public MemberResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @Operation(summary = "List all members (paged)")
    @GetMapping
    public Page<MemberResponse> list(Pageable pageable) {
        return service.list(pageable);
    }
}
