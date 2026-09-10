package com.example.userservice.dto.response;

public record UserResponse(

        Long id,
        String name,
        String email,
        String phone

) {

}
