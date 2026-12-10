package io.github.luizfernandofonseca.igadvocacia;

import io.github.luizfernandofonseca.igadvocacia.web.dtos.user.UserCreateDTO;
import io.github.luizfernandofonseca.igadvocacia.web.dtos.user.UserResponseDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@Sql(scripts = "/sql/user/user-insert.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/sql/user/user-delete.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
public class UserIT {

    @Autowired
    WebTestClient webClient;

    @Test
    public void createUserValid(){
        UserResponseDTO responseBody = webClient
                .post()
                .uri("api/v1/users/create-acount")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new UserCreateDTO("Roberto","Carlos Teste", "roberto@gmali.com.br", "tes@tes", null))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(UserResponseDTO.class)
                .returnResult().getResponseBody();

        org.assertj.core.api.Assertions.assertThat(responseBody).isNotNull();
        org.assertj.core.api.Assertions.assertThat(responseBody.idUser()).isNotNull();
        org.assertj.core.api.Assertions.assertThat(responseBody.emailUser()).isEqualTo("roberto@gmali.com.br");
        org.assertj.core.api.Assertions.assertThat(responseBody.role()).isEqualTo("ADV");
    }

    @Test
    public void createUserInvalid(){
        ProblemDetail responseBody = webClient
                .post()
                .uri("api/v1/users/create-acount")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new UserCreateDTO("Roberto","Carlos Teste", "", "tes@tes", null))
                .exchange()
                .expectStatus().isEqualTo(422)
                .expectBody(ProblemDetail.class)
                .returnResult().getResponseBody();

        org.assertj.core.api.Assertions.assertThat(responseBody).isNotNull();
        org.assertj.core.api.Assertions.assertThat(responseBody.getStatus()).isEqualTo(422);
    }

    @Test
    public void createUserPasswordInvalid(){
        ProblemDetail responseBody = webClient
                .post()
                .uri("api/v1/users/create-acount")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new UserCreateDTO("Roberto","Carlos Teste", "lf@teste.com.br", "", null))
                .exchange()
                .expectStatus().isEqualTo(422)
                .expectBody(ProblemDetail.class)
                .returnResult().getResponseBody();

        org.assertj.core.api.Assertions.assertThat(responseBody).isNotNull();
        org.assertj.core.api.Assertions.assertThat(responseBody.getStatus()).isEqualTo(422);
    }
}
