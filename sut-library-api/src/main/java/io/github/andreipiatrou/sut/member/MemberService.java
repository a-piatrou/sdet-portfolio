package io.github.andreipiatrou.sut.member;

import io.github.andreipiatrou.sut.common.ConflictException;
import io.github.andreipiatrou.sut.common.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MemberService {

    private final MemberRepository repository;

    public MemberService(MemberRepository repository) {
        this.repository = repository;
    }

    public MemberResponse create(MemberRequest req) {
        repository.findByEmail(req.email()).ifPresent(existing -> {
            throw new ConflictException("Member with email=" + req.email() + " already exists");
        });
        return MemberResponse.from(repository.save(new Member(req.name(), req.email())));
    }

    @Transactional(readOnly = true)
    public MemberResponse get(Long id) {
        return MemberResponse.from(loadOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Page<MemberResponse> list(Pageable pageable) {
        return repository.findAll(pageable).map(MemberResponse::from);
    }

    Member loadOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Member id=" + id + " not found"));
    }
}
