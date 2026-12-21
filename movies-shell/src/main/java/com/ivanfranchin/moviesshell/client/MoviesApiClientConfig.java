package com.ivanfranchin.moviesshell.client;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.HttpServiceGroup;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration
@ImportHttpServices(
    group = "movies-api",
    types = MoviesApiClient.class,
    clientType = HttpServiceGroup.ClientType.REST_CLIENT)
public class MoviesApiClientConfig {}
