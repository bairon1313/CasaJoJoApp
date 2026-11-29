package com.casajojo.pedido.client;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.casajojo.pedido.dto.external.MenuDetalleDto;
import com.casajojo.pedido.dto.external.MenuDiarioDto;
import com.casajojo.pedido.exception.BusinessException;
import com.casajojo.pedido.exception.ServicioExternoException;

@Component
public class MenuClient {

    private final RestClient restClient;

    public MenuClient(
            @Qualifier("menuRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    // Consulta el menu publicado para una fecha determinada.
    public MenuDiarioDto obtenerMenuPublicado(LocalDate fechaMenu) {

        MenuDiarioDto menu;

        try {
            menu = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/menus/publicado")
                            .queryParam("fechaMenu", fechaMenu)
                            .build())
                    .retrieve()
                    .body(MenuDiarioDto.class);

        } catch (HttpClientErrorException.NotFound e) {
            throw new BusinessException(
                    "No existe un menú publicado para la fecha indicada");

        } catch (RestClientException e) {
            throw new ServicioExternoException(
                    "No fue posible consultar el menú diario", e);
        }

        if (menu == null) {
            throw new ServicioExternoException(
                    "ms-menu devolvió una respuesta vacía");
        }

        return menu;
    }

    // Consulta los platos disponibles de un menu publicado.
    public List<MenuDetalleDto> obtenerDetallesDisponibles(
            Integer idMenu) {

        List<MenuDetalleDto> detalles;

        try {
            detalles = restClient.get()
                    .uri(
                            "/api/menu-detalles/menu/{idMenu}/disponibles",
                            idMenu)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<MenuDetalleDto>>() {
                    });

        } catch (HttpClientErrorException.NotFound e) {
            throw new BusinessException(
                    "El menú seleccionado no existe");

        } catch (HttpClientErrorException.BadRequest e) {
            throw new BusinessException(
                    "El menú seleccionado no se encuentra disponible");

        } catch (RestClientException e) {
            throw new ServicioExternoException(
                    "No fue posible consultar los platos disponibles", e);
        }

        if (detalles == null) {
            throw new ServicioExternoException(
                    "ms-menu devolvió una respuesta vacía");
        }

        return detalles;
    }

}