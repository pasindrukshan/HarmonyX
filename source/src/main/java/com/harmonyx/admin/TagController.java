package com.harmonyx.admin;

import com.harmonyx.catalog.Tag;
import com.harmonyx.catalog.TagRepository;
import com.harmonyx.catalog.TagType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** PBI-16 Genre & Mood Tag Management (Rukshan's part). */
@Controller
@RequiredArgsConstructor
public class TagController {

    private final TagRepository tagRepository;

    @GetMapping("/admin/tags")
    public String list(Model model) {
        model.addAttribute("tags", tagRepository.findAll());
        model.addAttribute("types", TagType.values());
        return "admin/tags";
    }

    @PostMapping("/admin/tags")
    public String create(@RequestParam String name, @RequestParam TagType type) {
        tagRepository.save(Tag.builder().name(name).type(type).build());
        return "redirect:/admin/tags";
    }

    @PostMapping("/admin/tags/{id}/delete")
    public String delete(@PathVariable Long id) {
        tagRepository.deleteById(id);
        return "redirect:/admin/tags";
    }
}
