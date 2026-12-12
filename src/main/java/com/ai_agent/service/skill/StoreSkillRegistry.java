
package com.ai_agent.service.skill;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class StoreSkillRegistry {

    private final List<StoreSkill> skills = List.of(
            new StoreSkill(
                    "order_overview",
                    "Use when the user asks about order status, order details, shipping, or customer info."
            ),
            new StoreSkill(
                    "order_reply_draft",
                    "Use when the user asks to draft or write a support reply for an order."
            )
    );

    public List<Map<String, Object>> getDefinitions() {

        return skills.stream()
                .map(skill -> Map.<String, Object>of(
                        "name", skill.name(),
                        "description", skill.description()
                ))
                .toList();
    }

    public Optional<StoreSkill> findSkill(String name) {

        if (name == null || name.isBlank()) {
            return Optional.empty();
        }

        return skills.stream()
                .filter(skill -> skill.name().equalsIgnoreCase(name.trim()))
                .findFirst();
    }

    public String loadInstructions(String skillName) {
        Optional<StoreSkill> found = findSkill(skillName);
        if (found.isEmpty()) {
            return "";
        }

        String resourcePath = "skills/" + found.get().name() + "/skill.md";
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IllegalStateException("Skill resource not found: " + resourcePath);
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read skill resource: " + resourcePath, ex);
        }
    }
}
