package org.zerock.board.service;

import org.zerock.board.dto.MemberDTO;
import org.zerock.board.entity.Member;

import java.util.List;
import java.util.stream.Collectors;

public interface MemberService {

    List<MemberDTO> getList();

    String register(MemberDTO dto);

    MemberDTO get(String email);

    void modify(MemberDTO dto);

    void remove(String email);

    default MemberDTO entityToDTO(Member member) {
        return MemberDTO.builder()
                .email(member.getEmail())
                .pwd(member.getPwd())
                .name(member.getName())
                .regDate(member.getRegDate())
                .modDate(member.getModDate())
                .build();
    }

    default Member dtoToEntity(MemberDTO dto) {
        return Member.builder()
                .email(dto.getEmail())
                .pwd(dto.getPwd())
                .name(dto.getName())
                .build();
    }
}
