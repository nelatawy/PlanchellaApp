package com.planchella.user.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
public class UserDTO {

    public Long id;
    public String name;
    public String email;
    public String picUrl;
    public String accountUrl;

    public UserDTO() {}
}
