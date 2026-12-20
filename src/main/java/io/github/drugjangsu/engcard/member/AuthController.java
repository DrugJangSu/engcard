package io.github.drugjangsu.engcard.member;

import io.github.drugjangsu.engcard.common.JwtProvider;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final MemberService memberService;
    private final JwtProvider jwtProvider;

    public AuthController(MemberService memberService, JwtProvider jwtProvider) {
        this.memberService = memberService;
        this.jwtProvider = jwtProvider;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse signup(@Valid @RequestBody SignupRequest request) {
        Member member = memberService.signup(request.email(), request.password(), request.nickname());
        return new MemberResponse(member.getId(), member.getEmail(), member.getNickname(), member.getCreatedAt());
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        Member member = memberService.login(request.email(), request.password());
        String token = jwtProvider.createToken(member.getId());
        return new LoginResponse(token);
    }
}