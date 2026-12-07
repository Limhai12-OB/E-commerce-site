package app.commerce.shared.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.commerce.PostgresIntegrationTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** RFC 9457 problem responses (docs/07-api/API_SPECIFICATION.md Section 3.6). */
class ProblemDetailsIT extends PostgresIntegrationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void validationFailureListsFieldErrorsWithStableCodes() throws Exception {
        mvc.perform(post(ProblemTestFixtures.BASE + "/validated").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Request-Id", "req-validation-0001")
                .content("{\"name\":\"  \",\"quantity\":0}"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
            .andExpect(jsonPath("$.type").value("urn:commerce:problem:validation-failed"))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.instance").value(ProblemTestFixtures.BASE + "/validated"))
            .andExpect(jsonPath("$.correlationId").value("req-validation-0001"))
            .andExpect(header().string("X-Request-Id", "req-validation-0001"))
            .andExpect(jsonPath("$.errors.length()").value(2))
            .andExpect(jsonPath("$.errors[?(@.field == 'name')].code").value("NOT_BLANK"))
            .andExpect(jsonPath("$.errors[?(@.field == 'quantity')].code").value("MIN"));
    }

    @Test
    void malformedJsonIsAMalformedRequest() throws Exception {
        mvc.perform(post(ProblemTestFixtures.BASE + "/validated").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"))
            .andExpect(content().string(not(containsString("JsonParse"))));
    }

    @Test
    void unexpectedErrorRevealsNoInternalDetails() throws Exception {
        mvc.perform(get(ProblemTestFixtures.BASE + "/unexpected"))
            .andExpect(status().isInternalServerError())
            .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
            .andExpect(jsonPath("$.correlationId").isNotEmpty())
            .andExpect(content().string(not(containsString("db-internal"))))
            .andExpect(content().string(not(containsString("secret-user"))))
            .andExpect(content().string(not(containsString("IllegalStateException"))))
            .andExpect(content().string(not(containsString("at app.commerce"))));
    }

    @Test
    void domainProblemKeepsItsCodeAndExtraMembers() throws Exception {
        mvc.perform(get(ProblemTestFixtures.BASE + "/conflict"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("INVALID_STATE"))
            .andExpect(jsonPath("$.type").value("urn:commerce:problem:invalid-state"))
            .andExpect(jsonPath("$.detail").value("The order was already dispatched."))
            .andExpect(jsonPath("$.currentState").value("OUT_FOR_DELIVERY"));
    }

    @Test
    void unknownRouteIsNotFoundProblem() throws Exception {
        mvc.perform(get(ProblemTestFixtures.BASE + "/does-not-exist"))
            .andExpect(status().isNotFound())
            .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void wrongMethodIsMethodNotAllowedProblem() throws Exception {
        mvc.perform(get(ProblemTestFixtures.BASE + "/validated"))
            .andExpect(status().isMethodNotAllowed())
            .andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
    }

    @Test
    void malformedIncomingRequestIdIsReplaced() throws Exception {
        mvc.perform(get(ProblemTestFixtures.BASE + "/conflict").header("X-Request-Id", "bad id\r\ninjected"))
            .andExpect(header().string("X-Request-Id", not(containsString("injected"))))
            .andExpect(jsonPath("$.correlationId").value(not(containsString("injected"))));
    }
}
