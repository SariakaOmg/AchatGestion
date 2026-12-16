package com.achat.controller;

import com.achat.model.Article;
import com.achat.service.ArticleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("articles", articleService.getAll());
        return "articles/list";
    }

    @GetMapping("/nouveau")
    public String form(Model model) {
        model.addAttribute("article", new Article());
        return "articles/form";
    }

    @PostMapping("/enregistrer")
    public String save(@ModelAttribute Article article) {
        articleService.save(article);
        return "redirect:/articles";
    }

    @GetMapping("/modifier/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Article article = articleService.getById(id);
        if (article == null) {
            return "redirect:/articles";
        }
        model.addAttribute("article", article);
        return "articles/form";
    }

    @GetMapping("/supprimer/{id}")
    public String delete(@PathVariable Long id) {
        articleService.delete(id);
        return "redirect:/articles";
    }
}
