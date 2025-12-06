package org.zerock.board.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MemberDTO {

    private String email;

    private String pwd;

    private String name;

    private LocalDateTime regDate;

    private LocalDateTime modDate;
}
