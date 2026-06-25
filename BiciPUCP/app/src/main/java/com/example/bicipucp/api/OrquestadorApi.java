package com.example.bicipucp.api;

import com.example.bicipucp.dto.RespuestaAprobada;
import com.example.bicipucp.dto.SolicitudDesbloqueo;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface OrquestadorApi {
    @POST("/bici/solicitar-desbloqueo")
    Call<RespuestaAprobada> solicitarDesbloqueo(@Body SolicitudDesbloqueo solicitud);
}
