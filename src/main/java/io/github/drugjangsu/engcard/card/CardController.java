package io.github.drugjangsu.engcard.card;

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
    public List<Card> findAll() {
        return cardService.findAll();
    }

    @PostMapping
    public Card create(@RequestBody CardCreateRequest request) {
        return cardService.create(request.categoryId(), request.expression(), request.meaning(), request.example(), request.memo());
    }

}