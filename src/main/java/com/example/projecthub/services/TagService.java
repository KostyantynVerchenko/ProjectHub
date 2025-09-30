package com.example.projecthub.services;

import com.example.projecthub.entities.Tag;
import com.example.projecthub.entities.Task;
import com.example.projecthub.repositories.TagRepository;
import org.springframework.stereotype.Service;

@Service
public class TagService {

    private TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    public Tag getTagById(Long id) {
        return tagRepository.findById(id).get();
    }

    public Tag updateTag(Tag tag, String name, String slug, String colorHex) {
        tag.setName(name);
        tag.setSlug(slug);
        tag.setColorHex(colorHex);

        return tagRepository.save(tag);
    }

    public void deleteTagById(Long id) {
        tagRepository.deleteById(id);
    }

    public Tag createTag(Task task, String name, String slug, String colorHex) {
        Tag tag = new Tag();
        tag.setName(name);
        tag.setSlug(slug);
        tag.setColorHex(colorHex);
        tag.addTask(task);
        return tagRepository.save(tag);
    }
}
