package io.github.drugjangsu.engcard.member;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/me")
    public MemberResponse me(@AuthenticationPrincipal Long memberId) {
        Member member = memberService.getMember(memberId);
        return new MemberResponse(member.getId(), member.getEmail(), member.getNickname(), member.getCreatedAt());
    }
}
