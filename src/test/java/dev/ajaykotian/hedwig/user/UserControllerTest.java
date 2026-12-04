package dev.ajaykotian.hedwig.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** The web layer only: URLs, headers, JSON, validation and error bodies. The service is a mock. */
@WebMvcTest(UserController.class)
class UserControllerTest {

    private static final UUID ME = UUID.randomUUID();

    @Autowired
    MockMvc mvc;

    @MockitoBean
    UserService userService;

    @Test
    void getMeReturnsTheCallersProfile() throws Exception {
        when(userService.getMe(ME)).thenReturn(new UserResponse(ME, "+919999999999", "Ajay", "Busy"));

        mvc.perform(get("/api/me").header("X-User-Id", ME))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ME.toString()))
                .andExpect(jsonPath("$.name").value("Ajay"))
                .andExpect(jsonPath("$.about").value("Busy"));
    }

    @Test
    void patchMePassesTheCleanedRequestToTheService() throws Exception {
        when(userService.updateProfile(eq(ME), any()))
                .thenReturn(new UserResponse(ME, "+919999999999", "Ajay K", "Busy"));

        mvc.perform(patch("/api/me").header("X-User-Id", ME)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "  Ajay K  "}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ajay K"));

        // Records compare by value: proves the compact constructor stripped the spaces.
        verify(userService).updateProfile(ME, new UpdateProfileRequest("Ajay K", null));
    }

    @Test
    void tooLongNameIsA400ThatNamesTheField() throws Exception {
        mvc.perform(patch("/api/me").header("X-User-Id", ME)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "abcdefghijklmnopqrstuvwxyz"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors.name").value("must be 1 to 25 characters"));

        verifyNoInteractions(userService);   // invalid input never reaches the service
    }

    @Test
    void unknownUserIsA404() throws Exception {
        when(userService.getMe(ME)).thenThrow(new UserNotFoundException(ME));

        mvc.perform(get("/api/me").header("X-User-Id", ME))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("User " + ME + " not found"));
    }

    @Test
    void missingUserIdHeaderIsA400() throws Exception {
        mvc.perform(get("/api/me"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Required header 'X-User-Id' is not present."));

        verifyNoInteractions(userService);
    }
}