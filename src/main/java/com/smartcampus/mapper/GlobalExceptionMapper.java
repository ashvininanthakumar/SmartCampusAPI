package com.smartcampus.mapper;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable e) {
        return Response.status(500)
                .type(MediaType.APPLICATION_JSON)
                .entity("{\"error\":\"An unexpected error occurred. Please try again later.\"}")
                .build();
    }
}