package com.example.bankcards.util;

import com.example.bankcards.dto.request.UserCreateRequest;
import com.example.bankcards.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring"
)
public interface UserMapper {

    @Mapping(target = "role", ignore = true)
    User requestToEntity(UserCreateRequest createRequest);
}
