package org.zerock.board.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.zerock.board.dto.MemberDTO;
import org.zerock.board.entity.Member;
import org.zerock.board.repository.MemberRepository;

import javax.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Log4j2
public class MemberServiceImpl implements MemberService {

    private final MemberRepository memberRepository;

    @Override
    public List<MemberDTO> getList() {
        log.info("Getting all members...");

        return memberRepository.findAll().stream()
                .map(this::entityToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public String register(MemberDTO dto) {
        log.info("Registering member: " + dto);

        Member member = dtoToEntity(dto);
        memberRepository.save(member);

        return member.getEmail();
    }

    @Override
    public MemberDTO get(String email) {
        log.info("Getting member: " + email);

        Member member = memberRepository.findById(email)
                .orElseThrow(() -> new RuntimeException("Member not found: " + email));

        return entityToDTO(member);
    }

    @Transactional
    @Override
    public void modify(MemberDTO dto) {
        log.info("Modifying member: " + dto);

        Member member = memberRepository.findById(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("Member not found: " + dto.getEmail()));

        // Member 엔티티에는 변경 메서드가 없으므로 새로운 엔티티를 생성하여 저장
        Member updatedMember = Member.builder()
                .email(member.getEmail()) // 이메일은 PK이므로 변경 불가
                .pwd(dto.getPwd())
                .name(dto.getName())
                .build();

        memberRepository.save(updatedMember);
    }

    @Override
    public void remove(String email) {
        log.info("Removing member: " + email);
        memberRepository.deleteById(email);
    }
}
