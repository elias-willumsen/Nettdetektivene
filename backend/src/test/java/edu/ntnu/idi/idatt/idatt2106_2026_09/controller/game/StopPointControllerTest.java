package edu.ntnu.idi.idatt.idatt2106_2026_09.controller.game;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.ntnu.idi.idatt.idatt2106_2026_09.controller.ControllerTestSecurityConfig;
import edu.ntnu.idi.idatt.idatt2106_2026_09.dto.stopPoint.StopPointResponseStripped;
import edu.ntnu.idi.idatt.idatt2106_2026_09.exception.GlobalExceptionHandler;
import edu.ntnu.idi.idatt.idatt2106_2026_09.model.management.User;
import edu.ntnu.idi.idatt.idatt2106_2026_09.repository.managment.UserRepository;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.AuthenticatedUserResolver;
import edu.ntnu.idi.idatt.idatt2106_2026_09.security.SecurityConfig;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.auth.JwtService;
import edu.ntnu.idi.idatt.idatt2106_2026_09.service.game.StopPointService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StopPointController.class)
@Import({SecurityConfig.class, ControllerTestSecurityConfig.class, GlobalExceptionHandler.class})
class StopPointControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StopPointService stopPointService;

    @MockitoBean
    private AuthenticatedUserResolver authenticatedUserResolver;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void availableStops_shouldReturnStopsForAuthenticatedUser() throws Exception {
        User authenticatedUser = new User();
        authenticatedUser.setUsername("actual-user");
        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
                authenticatedUser,
                null,
                List.of()
        );

        List<StopPointResponseStripped> stops = List.of(
                new StopPointResponseStripped("Stop 1", "/assets/stop-1.png", false),
                new StopPointResponseStripped("Stop 2", "/assets/stop-2.png", true)
        );

        when(authenticatedUserResolver.resolve(authentication)).thenReturn(authenticatedUser);
        when(stopPointService.getPathStops(authenticatedUser)).thenReturn(stops);

        mockMvc.perform(post("/stop/available")
                        .with(csrf())
                        .with(authentication(authentication))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                java.util.Map.of("username", "posted-user")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Stop 1"))
                .andExpect(jsonPath("$[0].assetUrl").value("/assets/stop-1.png"))
                .andExpect(jsonPath("$[0].locked").value(false))
                .andExpect(jsonPath("$[1].title").value("Stop 2"))
                .andExpect(jsonPath("$[1].assetUrl").value("/assets/stop-2.png"))
                .andExpect(jsonPath("$[1].locked").value(true));

        verify(stopPointService).getPathStops(argThat(user ->
                user != null && "actual-user".equals(user.getUsername())
        ));
    }

    @Test
    void availableStops_shouldReturnEmptyArrayWhenUserHasNoStops() throws Exception {
        User authenticatedUser = new User();
        authenticatedUser.setUsername("actual-user");
        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
                authenticatedUser,
                null,
                List.of()
        );

        when(authenticatedUserResolver.resolve(authentication)).thenReturn(authenticatedUser);
        when(stopPointService.getPathStops(authenticatedUser)).thenReturn(List.of());

        mockMvc.perform(post("/stop/available")
                        .with(csrf())
                        .with(authentication(authentication))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                java.util.Map.of("username", "posted-user")
                        )))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(stopPointService).getPathStops(argThat(user ->
                user != null && "actual-user".equals(user.getUsername())
        ));
    }

    @Test
    void availableStops_shouldRequireAuthentication() throws Exception {
        mockMvc.perform(post("/stop/available")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "posted-user"
                                }
                                """))
                .andExpect(status().isForbidden());

        verify(stopPointService, never()).getPathStops(any());
    }

    @Test
    void availableStops_shouldRejectInvalidPayload() throws Exception {
        User authenticatedUser = new User();
        authenticatedUser.setUsername("actual-user");
        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
                authenticatedUser,
                null,
                List.of()
        );

        mockMvc.perform(post("/stop/available")
                        .with(csrf())
                        .with(authentication(authentication))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": ""
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(stopPointService, never()).getPathStops(any());
    }
}
