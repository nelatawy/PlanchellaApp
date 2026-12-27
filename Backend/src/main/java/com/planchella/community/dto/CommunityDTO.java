package com.planchella.community.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CommunityDTO {
    public Long id;
    public String name;
    public String description;
    public Long memberCount;
    public String createdAt;

    public CommunityDTO() {
    }
}
