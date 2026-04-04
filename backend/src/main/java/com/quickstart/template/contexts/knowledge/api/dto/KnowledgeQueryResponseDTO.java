package com.quickstart.template.contexts.knowledge.api.dto;

import java.util.ArrayList;
import java.util.List;

public class KnowledgeQueryResponseDTO {
    private String query;
    private String answer;
    private List<KnowledgeMatchDTO> matches = new ArrayList<>();

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public List<KnowledgeMatchDTO> getMatches() {
        return matches;
    }

    public void setMatches(List<KnowledgeMatchDTO> matches) {
        this.matches = matches;
    }
}
