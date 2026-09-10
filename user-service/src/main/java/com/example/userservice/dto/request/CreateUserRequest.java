package com.example.userservice.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateUserRequest(

        @NotBlank(message = "Name is required!")
        String name,

        @NotBlank(message = "Email is required!")
        @Email(message = "Invalid email")
        String email,

        @NotBlank(message = "Phone is required")
        @Pattern(
                regexp = "^[0-9]{10}$",
                message = "Phone must contain exactly 10 digits"
        )
        String phone

) {

}


//  Your CreateUserRequest is the Java object that represents that incoming data.
//  The DTO is specifically designed for data coming into your API.
//  Entity Class : The Entity is designed for representing data in your database.

//  The main purpose of this file
//
//  Remember these 3 main purposes:
//
//        ① Receive request data
//
//  becomes:
//
//        ② Validate incoming data
//
//  ③ Prevent API request and database entity from being tightly coupled
//
//  That's an important design principle.