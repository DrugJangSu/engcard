package io.github.drugjangsu.engcard.card;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/cards")
public class CardController {
    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping
    public Page<Card> findAll(@RequestParam(required = false) Long categoryId, Pageable pageable) {
        return cardService.findAll(categoryId, pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Card create(@AuthenticationPrincipal Long memberId, @Valid @RequestBody CardCreateRequest request) {
        return cardService.create(memberId, request.categoryId(), request.expression(), request.meaning(), request.example(), request.memo());
    }

    @GetMapping("/{id}")
    public Card findById(@PathVariable Long id) {
        return cardService.findById(id);
    }

    @PutMapping("/{id}")
    public Card update(@PathVariable Long id, @Valid @RequestBody CardUpdateRequest request) {
        return cardService.update(id, request.categoryId(), request.expression(), request.meaning(), request.example(), request.memo());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        cardService.delete(id);
    }

}