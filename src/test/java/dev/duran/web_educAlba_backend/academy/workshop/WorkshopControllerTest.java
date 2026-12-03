package dev.duran.web_educAlba_backend.academy.workshop;

import dev.duran.web_educAlba_backend.academy.enrollment.EnrollmentRequest;
import dev.duran.web_educAlba_backend.academy.student.EducationalStage;
import dev.duran.web_educAlba_backend.academy.student.StudentRequest;
import dev.duran.web_educAlba_backend.academy.student.StudentResponse;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import dev.duran.web_educAlba_backend.TestcontainersConfiguration;
import tools.jackson.databind.ObjectMapper;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class WorkshopControllerTest {

    private static final String ADMIN_EMAIL = "admin@educalba.com";
    private static final String ADMIN_PASSWORD = "AdminEducAlba123";

    @Autowired
    WebApplicationContext context;

    @Autowired
    ObjectMapper mapper;

    MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    @DisplayName("A new workshop can be created")
    void testCreate_ReturnsCreated() throws Exception {
        WorkshopRequest request = new WorkshopRequest("Robotics", "Introduction to robotics",
                LocalDate.now().plusDays(10), LocalTime.of(10, 0), "8-12", "Room A", true, BigDecimal.valueOf(25));

        mockMvc.perform(post("/api/admin/workshops")
                .with(httpBasic(ADMIN_EMAIL, ADMIN_PASSWORD))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Robotics"))
                .andExpect(jsonPath("$.time").value("10:00:00"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.price").value(25));
    }

    @Test
    @DisplayName("All workshops can be listed")
    void testGetAll_ReturnsOk() throws Exception {
        WorkshopRequest request = new WorkshopRequest("Painting", "Watercolor basics", LocalDate.now().plusDays(5),
                LocalTime.of(17, 30), "6-10", "Room B", true, BigDecimal.valueOf(12));

        mockMvc.perform(post("/api/admin/workshops")
                .with(httpBasic(ADMIN_EMAIL, ADMIN_PASSWORD))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/admin/workshops")
                .with(httpBasic(ADMIN_EMAIL, ADMIN_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("An existing workshop can be updated")
    void testUpdate_ReturnsOk() throws Exception {
        WorkshopRequest createRequest = new WorkshopRequest("Music", "Guitar for beginners",
                LocalDate.now().plusDays(15), LocalTime.of(16, 0), "10-14", "Room C", true, BigDecimal.valueOf(18));

        String createBody = mockMvc.perform(post("/api/admin/workshops")
                .with(httpBasic(ADMIN_EMAIL, ADMIN_PASSWORD))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        WorkshopResponse created = mapper.readValue(createBody, WorkshopResponse.class);
        WorkshopRequest updateRequest = new WorkshopRequest("Music", "Guitar and ukulele for beginners",
                LocalDate.now().plusDays(15), LocalTime.of(17, 0), "10-14", "Room D", false, BigDecimal.valueOf(22));

        mockMvc.perform(put("/api/admin/workshops/" + created.id())
                .with(httpBasic(ADMIN_EMAIL, ADMIN_PASSWORD))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.room").value("Room D"))
                .andExpect(jsonPath("$.time").value("17:00:00"))
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.price").value(22));
    }

    @Test
    @DisplayName("A deleted workshop can no longer be found")
    void testDelete_ThenGetReturnsNotFound() throws Exception {
        WorkshopRequest createRequest = new WorkshopRequest("Theatre", "Improv workshop", LocalDate.now().plusDays(20),
                LocalTime.of(11, 0), "12-16", "Room E", true, BigDecimal.valueOf(8));

        String createBody = mockMvc.perform(post("/api/admin/workshops")
                .with(httpBasic(ADMIN_EMAIL, ADMIN_PASSWORD))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        WorkshopResponse created = mapper.readValue(createBody, WorkshopResponse.class);

        mockMvc.perform(delete("/api/admin/workshops/" + created.id())
                .with(httpBasic(ADMIN_EMAIL, ADMIN_PASSWORD)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/admin/workshops/" + created.id())
                .with(httpBasic(ADMIN_EMAIL, ADMIN_PASSWORD)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Creating a workshop with a missing required field is rejected")
    void testCreate_MissingRequiredField_ReturnsBadRequest() throws Exception {
        String invalidJson = "{\"description\": \"Missing name and date\", \"room\": \"Room F\", \"active\": true}";

        mockMvc.perform(post("/api/admin/workshops")
                .with(httpBasic(ADMIN_EMAIL, ADMIN_PASSWORD))
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Creating a workshop with a negative price is rejected")
    void testCreate_NegativePrice_ReturnsBadRequest() throws Exception {
        WorkshopRequest request = new WorkshopRequest("Dance", "Intro to dance", LocalDate.now().plusDays(6),
                LocalTime.of(18, 0), "6-10", "Room F", true, BigDecimal.valueOf(-5));

        mockMvc.perform(post("/api/admin/workshops")
                .with(httpBasic(ADMIN_EMAIL, ADMIN_PASSWORD))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("A workshop with active enrollments cannot be deleted")
    void testDelete_WorkshopWithEnrollments_ReturnsConflict() throws Exception {
        WorkshopRequest workshopRequest = new WorkshopRequest("Pottery", "Clay basics", LocalDate.now().plusDays(12),
                LocalTime.of(10, 0), "6-10", "Room G", true, BigDecimal.valueOf(14));

        String workshopBody = mockMvc.perform(post("/api/admin/workshops")
                .with(httpBasic(ADMIN_EMAIL, ADMIN_PASSWORD))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(workshopRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        WorkshopResponse workshop = mapper.readValue(workshopBody, WorkshopResponse.class);

        StudentRequest studentRequest = new StudentRequest("Sofia", "Diaz", "Talleres", EducationalStage.PRIMARIA, null, null);

        String studentBody = mockMvc.perform(post("/api/admin/students")
                .with(httpBasic(ADMIN_EMAIL, ADMIN_PASSWORD))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(studentRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        StudentResponse student = mapper.readValue(studentBody, StudentResponse.class);

        EnrollmentRequest enrollmentRequest = new EnrollmentRequest(student.id(), workshop.id(), LocalDate.now(), "");

        mockMvc.perform(post("/api/admin/enrollments")
                .with(httpBasic(ADMIN_EMAIL, ADMIN_PASSWORD))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(enrollmentRequest)))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/admin/workshops/" + workshop.id())
                .with(httpBasic(ADMIN_EMAIL, ADMIN_PASSWORD)))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/admin/workshops/" + workshop.id())
                .with(httpBasic(ADMIN_EMAIL, ADMIN_PASSWORD)))
                .andExpect(status().isOk());
    }
}
