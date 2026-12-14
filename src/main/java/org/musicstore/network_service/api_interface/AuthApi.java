package org.musicstore.network_service.api_interface;

import org.musicstore.network_service.dto.AuthenticationResponseDto;
import org.musicstore.network_service.dto.LogInRequestDto;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthApi {

    @POST("/login")
    Call<AuthenticationResponseDto> loginUser(@Body LogInRequestDto request);
}
